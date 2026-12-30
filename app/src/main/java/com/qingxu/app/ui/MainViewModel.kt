package com.qingxu.app.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qingxu.app.QingXuApplication
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.AttendanceRecord
import com.qingxu.app.domain.BackgroundConfig
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.BackupCodec
import com.qingxu.app.domain.BackupFormatException
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.DayNote
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ParsedBackup
import com.qingxu.app.domain.ScheduleDraft
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.SelectionMode
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.domain.WeekStart
import com.qingxu.app.widget.WidgetStateStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class AppRoute {
    HOME,
    SCHEDULE_EDIT,
    SETTINGS,
    SETTINGS_APPEARANCE,
    SETTINGS_CALENDAR,
    SETTINGS_BACKGROUNDS,
    DATA,
    BACKGROUND,
    ABOUT,
}

enum class HomeTab { SCHEDULE, ATTENDANCE }

data class BackgroundEditorState(
    val target: BackgroundTarget,
    val previewPath: String?,
    val version: Int,
    val label: String?,
    val error: String?,
    val working: Boolean,
    val usingDefaultPreview: Boolean,
)

data class PendingImport(
    val parsed: ParsedBackup,
    val sourceName: String?,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as QingXuApplication
    private val container = app.container
    private val repository = container.repository
    private val settingsStore = container.settingsStore
    private val backgrounds = container.backgroundRepository
    private val widgetUpdater = container.widgetUpdater

    val schedules: StateFlow<List<ScheduleItem>> = repository.schedules.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList(),
    )
    val attendance: StateFlow<List<AttendanceRecord>> = repository.attendances.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList(),
    )
    val dayNotes: StateFlow<List<DayNote>> = repository.dayNotes.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList(),
    )
    val settings: StateFlow<AppSettings> = settingsStore.settings.stateIn(
        viewModelScope, SharingStarted.Eagerly, AppSettings(),
    )

    val today = MutableStateFlow(LocalDate.now())
    val route = MutableStateFlow(AppRoute.HOME)
    val homeTab = MutableStateFlow(HomeTab.SCHEDULE)
    val displayedMonth = MutableStateFlow(YearMonth.now())
    val selectedDate = MutableStateFlow(LocalDate.now())
    val legendFilter = MutableStateFlow<ScheduleType?>(null)
    val draft = MutableStateFlow<ScheduleDraft?>(null)
    val backgroundEditor = MutableStateFlow<BackgroundEditorState?>(null)
    val pendingImport = MutableStateFlow<PendingImport?>(null)
    val busy = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    private val existingByDate = mutableMapOf<LocalDate, Set<ScheduleType>>()

    fun consumeMessage() {
        message.value = null
    }

    fun refreshToday() {
        val now = LocalDate.now()
        val old = today.value
        if (now != old) {
            if (displayedMonth.value == YearMonth.from(old) && selectedDate.value == old) {
                displayedMonth.value = YearMonth.from(now)
                selectedDate.value = now
            }
            today.value = now
        }
    }

    // ---------- Home calendar ----------

    fun selectTab(tab: HomeTab) {
        homeTab.value = tab
        route.value = AppRoute.HOME
    }

    fun selectDate(date: LocalDate) {
        if (YearMonth.from(date) != displayedMonth.value) displayedMonth.value = YearMonth.from(date)
        selectedDate.value = date
    }

    fun previousMonth() = shiftMonth(-1)
    fun nextMonth() = shiftMonth(1)

    fun selectMonth(target: YearMonth) {
        if (target == displayedMonth.value) return
        displayedMonth.value = target
        val old = selectedDate.value
        if (YearMonth.from(old) != target) {
            selectedDate.value = target.atDay(minOf(old.dayOfMonth, target.lengthOfMonth()))
        }
    }

    private fun shiftMonth(delta: Long) {
        val next = displayedMonth.value.plusMonths(delta)
        displayedMonth.value = next
        val old = selectedDate.value
        if (YearMonth.from(old) != next) {
            selectedDate.value = next.atDay(minOf(old.dayOfMonth, next.lengthOfMonth()))
        }
    }

    fun goToday() {
        val now = LocalDate.now()
        today.value = now
        displayedMonth.value = YearMonth.from(now)
        selectedDate.value = now
        legendFilter.value = null
    }

    fun toggleLegendFilter(type: ScheduleType) {
        legendFilter.value = if (legendFilter.value == type) null else type
    }

    fun openSettings() {
        route.value = AppRoute.SETTINGS
    }

    fun openAppearanceSettings() {
        route.value = AppRoute.SETTINGS_APPEARANCE
    }

    fun openCalendarSettings() {
        route.value = AppRoute.SETTINGS_CALENDAR
    }

    fun openBackgroundSettings() {
        route.value = AppRoute.SETTINGS_BACKGROUNDS
    }

    fun closeSettingsModule() {
        route.value = AppRoute.SETTINGS
    }

    fun openData() {
        route.value = AppRoute.DATA
    }

    fun openAbout() {
        route.value = AppRoute.ABOUT
    }

    fun closeAbout() {
        route.value = AppRoute.SETTINGS
    }

    fun goHome() {
        route.value = AppRoute.HOME
    }

    // ---------- Batch schedule editor ----------

    fun openScheduleEditor(preselect: LocalDate? = null) {
        viewModelScope.launch {
            val all = runCatching { repository.allSchedulesOnce() }.getOrDefault(schedules.value)
            existingByDate.clear()
            all.forEach { item ->
                existingByDate[item.date] = existingByDate[item.date].orEmpty() + item.type
            }
            val month = YearMonth.from(displayedMonth.value)
            val preselectTypes = preselect?.let { date ->
                all.filter { it.date == date }.map { it.type }.sortedBy { it.ordinal }
            }.orEmpty()
            val initialType = preselectTypes.firstOrNull() ?: ScheduleType.DUTY
            val baselines = baselinesFor(month)
            var selections = baselines
            if (preselect != null && initialType !in preselectTypes) {
                selections = selections + (initialType to (baselines[initialType].orEmpty() + preselect))
            }
            draft.value = ScheduleDraft(
                month = month,
                type = initialType,
                mode = if (preselect != null) SelectionMode.SINGLE else SelectionMode.CONTINUOUS,
                selections = selections,
                baselines = baselines,
            )
            route.value = AppRoute.SCHEDULE_EDIT
        }
    }

    private fun baselinesFor(month: YearMonth): Map<ScheduleType, Set<LocalDate>> =
        ScheduleType.entries.associateWith { type -> existingDatesFor(month, type) }

    private fun existingDatesFor(month: YearMonth, type: ScheduleType): Set<LocalDate> =
        existingByDate.entries
            .filter { (date, types) -> YearMonth.from(date) == month && type in types }
            .map { it.key }
            .toSet()

    fun changeDraftType(type: ScheduleType) {
        // Keep pending edits for every type; only the paint target changes.
        draft.value = draft.value?.changeType(type)
    }

    fun changeDraftMonth(delta: Long) {
        val current = draft.value ?: return
        setDraftMonth(current.month.plusMonths(delta))
    }

    fun setDraftMonth(target: YearMonth) {
        val current = draft.value ?: return
        if (current.month == target) return
        val baselines = baselinesFor(target)
        draft.value = ScheduleDraft(
            month = target,
            type = current.type,
            mode = current.mode,
            selections = baselines,
            baselines = baselines,
        )
    }

    fun updateDraft(transform: (ScheduleDraft) -> ScheduleDraft) {
        draft.value = draft.value?.let(transform)
    }

    fun closeEditor() {
        draft.value = null
        route.value = AppRoute.HOME
    }

    fun saveDraft() {
        val current = draft.value ?: return
        if (!current.hasUnsavedChanges) return
        val changes = ScheduleType.entries.mapNotNull { type ->
            val selected = current.selectionFor(type)
            val baseline = current.baselines[type].orEmpty()
            if (selected != baseline) type to (selected to baseline) else null
        }.toMap()
        viewModelScope.launch {
            runCatching {
                repository.applyScheduleDraft(changes)
            }.onSuccess {
                displayedMonth.value = current.month
                val firstSelected = changes.values
                    .flatMap { it.first }
                    .filter { YearMonth.from(it) == current.month }
                    .minOrNull()
                if (firstSelected != null) selectedDate.value = firstSelected
                changes.forEach { (type, pair) ->
                    val (selected, baseline) = pair
                    (selected - baseline).forEach { existingByDate[it] = existingByDate[it].orEmpty() + type }
                    (baseline - selected).forEach { existingByDate[it] = existingByDate[it].orEmpty() - type }
                }
                homeTab.value = HomeTab.SCHEDULE
                draft.value = null
                route.value = AppRoute.HOME
                widgetUpdater.updateAll()
                val summary = changes.map { (type, pair) ->
                    val added = (pair.first - pair.second).size
                    val removed = (pair.second - pair.first).size
                    buildString {
                        append(type.label)
                        append(" ")
                        if (added > 0) append("新增 $added")
                        if (added > 0 && removed > 0) append("、")
                        if (removed > 0) append("移除 $removed")
                        append(" 天")
                    }
                }.joinToString("；")
                message.value = "排班已保存 · $summary"
            }.onFailure {
                message.value = "保存失败：${it.message ?: "未知错误"}"
            }
        }
    }

    /** Clears duty, week-duty and rest schedules for the month currently open in the editor. */
    fun clearMonthSchedules() {
        val current = draft.value ?: return
        viewModelScope.launch {
            runCatching { repository.clearMonthSchedules(current.month) }
                .onSuccess {
                    existingByDate.keys
                        .filter { YearMonth.from(it) == current.month }
                        .toList()
                        .forEach { existingByDate.remove(it) }
                    draft.value = ScheduleDraft.forMonth(
                        month = current.month,
                        existing = emptyMap(),
                        type = current.type,
                        mode = current.mode,
                    )
                    widgetUpdater.updateAll()
                    message.value = "已清空 ${current.month.year}年${current.month.monthValue}月全部排班"
                }
                .onFailure { message.value = "清空失败：${it.message ?: "未知错误"}" }
        }
    }

    // ---------- Day notes ----------

    fun saveDayNote(date: LocalDate, text: String, notify: Boolean = true) {
        viewModelScope.launch {
            runCatching { repository.saveDayNote(date, text) }
                .onSuccess { note ->
                    widgetUpdater.updateAll()
                    if (notify) message.value = if (note == null) "备注已清除" else "备注已保存"
                }
                .onFailure { message.value = "备注保存失败：${it.message ?: "未知错误"}" }
        }
    }

    fun clearDayNote(date: LocalDate) = saveDayNote(date, "")

    // ---------- Attendance ----------

    fun checkInCurrentMonth() {
        viewModelScope.launch {
            runCatching {
                repository.checkIn(YearMonth.now(), Instant.now(), ZoneId.systemDefault())
            }.onSuccess { record ->
                message.value = "打卡成功：${record.month.year}年${record.month.monthValue}月"
            }.onFailure {
                message.value = "打卡失败：${it.message ?: "未知错误"}"
            }
        }
    }

    fun deleteAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            runCatching { repository.deleteAttendance(record.id) }
                .onSuccess {
                    message.value = "已删除 ${record.month.year}年${record.month.monthValue}月 的打卡记录"
                }
                .onFailure { message.value = "删除失败：${it.message ?: "未知错误"}" }
        }
    }

    // ---------- Settings ----------

    fun setWeekStart(value: WeekStart) = updateSettings(updateWidgets = true) { settingsStore.setWeekStart(value) }
    fun setMarkerStyle(value: MarkerStyle) = updateSettings(updateWidgets = true) { settingsStore.setMarkerStyle(value) }
    fun setThemeMode(value: ThemeMode) = updateSettings(updateWidgets = true) { settingsStore.setThemeMode(value) }
    fun setShowOutsideMonth(value: Boolean) = updateSettings(updateWidgets = true) { settingsStore.setShowOutsideMonth(value) }
    fun setShowLunarInMonth(value: Boolean) = updateSettings(updateWidgets = true) { settingsStore.setShowLunarInMonth(value) }
    fun setShowFestivalInMonth(value: Boolean) = updateSettings(updateWidgets = true) { settingsStore.setShowFestivalInMonth(value) }
    fun setContentOpacity(value: Float) = updateSettings(updateWidgets = false) { settingsStore.setContentOpacity(value) }

    private fun updateSettings(updateWidgets: Boolean, block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block(); if (updateWidgets) widgetUpdater.updateAll() }
                .onFailure { message.value = "设置保存失败：${it.message ?: "未知错误"}" }
        }
    }

    // ---------- Background editor ----------

    fun backgroundConfig(target: BackgroundTarget): BackgroundConfig = when (target) {
        BackgroundTarget.APP -> settings.value.appBackground
        BackgroundTarget.WIDGET -> settings.value.widgetBackground
        BackgroundTarget.LAUNCH -> settings.value.launchBackground
    }

    fun appliedBackgroundPath(target: BackgroundTarget): String? =
        backgrounds.appliedFile(target).takeIf { it.isFile }?.absolutePath

    fun openBackgroundEditor(target: BackgroundTarget) {
        backgrounds.clearPreview(target)
        val config = backgroundConfig(target)
        val path = if (config.present) appliedBackgroundPath(target) else null
        backgroundEditor.value = BackgroundEditorState(
            target = target,
            previewPath = path,
            version = config.revision,
            label = if (path != null) "当前背景" else "默认背景",
            error = null,
            working = false,
            usingDefaultPreview = path == null,
        )
        route.value = AppRoute.BACKGROUND
    }

    fun cancelBackgroundEditor() {
        backgroundEditor.value?.let { backgrounds.clearPreview(it.target) }
        backgroundEditor.value = null
        route.value = AppRoute.SETTINGS_BACKGROUNDS
    }

    private fun updateEditor(
        target: BackgroundTarget,
        transform: (BackgroundEditorState) -> BackgroundEditorState,
    ) {
        val current = backgroundEditor.value ?: return
        if (current.target == target) backgroundEditor.value = transform(current)
    }

    fun pickLocalBackground(uri: Uri, displayName: String?) {
        val state = backgroundEditor.value ?: return
        val target = state.target
        backgroundEditor.value = state.copy(working = true, error = null)
        viewModelScope.launch {
            try {
                val bytes = backgrounds.readFromUri(uri).getOrThrow()
                backgrounds.stagePreview(target, bytes).getOrThrow()
                updateEditor(target) {
                    it.copy(
                        previewPath = backgrounds.previewFile(target).absolutePath,
                        version = it.version + 1,
                        label = "${displayName ?: "本地图片"} · ${formatBytes(bytes.size)}",
                        error = null,
                        working = false,
                        usingDefaultPreview = false,
                    )
                }
            } catch (error: Exception) {
                updateEditor(target) {
                    it.copy(
                        working = false,
                        error = error.message ?: "图片加载失败，请检查文件",
                    )
                }
            }
        }
    }

    fun loadNetworkBackground(rawUrl: String) {
        val state = backgroundEditor.value ?: return
        val target = state.target
        if (rawUrl.isBlank()) {
            backgroundEditor.value = state.copy(error = "请先粘贴图片链接")
            return
        }
        backgroundEditor.value = state.copy(working = true, error = null)
        viewModelScope.launch {
            try {
                val bytes = backgrounds.downloadFromUrl(rawUrl).getOrThrow()
                backgrounds.stagePreview(target, bytes).getOrThrow()
                updateEditor(target) {
                    it.copy(
                        previewPath = backgrounds.previewFile(target).absolutePath,
                        version = it.version + 1,
                        label = "网络图片 · ${formatBytes(bytes.size)}",
                        error = null,
                        working = false,
                        usingDefaultPreview = false,
                    )
                }
            } catch (error: Exception) {
                updateEditor(target) {
                    it.copy(
                        working = false,
                        error = error.message ?: "图片加载失败，请检查链接",
                    )
                }
            }
        }
    }

    fun previewDefaultBackground() {
        val state = backgroundEditor.value ?: return
        backgroundEditor.value = state.copy(
            previewPath = null,
            version = state.version + 1,
            label = "默认背景",
            error = null,
            usingDefaultPreview = true,
        )
    }

    fun applyBackground(imageAlpha: Float, cropMode: CropMode) {
        val state = backgroundEditor.value ?: return
        if (state.working) return
        val target = state.target
        backgroundEditor.value = state.copy(working = true, error = null)
        viewModelScope.launch {
            val result = backgrounds.commit(
                target = target,
                useDefault = state.usingDefaultPreview,
                imageAlpha = imageAlpha,
                cropMode = cropMode,
                preserveAppliedIfNoPreview = true,
                currentlyPresent = backgroundConfig(target).present,
            )
            result.onSuccess { present ->
                if (target == BackgroundTarget.WIDGET) widgetUpdater.updateAll()
                backgroundEditor.value = null
                route.value = AppRoute.SETTINGS_BACKGROUNDS
                message.value = when {
                    !present -> "已恢复默认背景"
                    target == BackgroundTarget.LAUNCH -> "启动页背景已应用"
                    else -> "背景已应用"
                }
            }.onFailure { error ->
                updateEditor(target) {
                    it.copy(working = false, error = error.message ?: "应用背景失败")
                }
            }
        }
    }

    // ---------- Backup / restore ----------

    fun exportBackupTo(uri: Uri) {
        viewModelScope.launch {
            busy.value = true
            try {
                val (schedulesSnapshot, attendanceSnapshot, dayNotesSnapshot) = withContext(Dispatchers.IO) {
                    Triple(
                        repository.allSchedulesOnce(),
                        repository.allAttendancesOnce(),
                        repository.allDayNotesOnce(),
                    )
                }
                val json = BackupCodec.encode(
                    schedules = schedulesSnapshot,
                    attendances = attendanceSnapshot,
                    exportedAt = Instant.now(),
                    zone = ZoneId.systemDefault(),
                    dayNotes = dayNotesSnapshot,
                )
                withContext(Dispatchers.IO) {
                    val output = app.contentResolver.openOutputStream(uri)
                        ?: error("无法打开导出文件")
                    output.use { stream -> stream.write(json.toByteArray(Charsets.UTF_8)) }
                }
                message.value = "已导出 ${schedulesSnapshot.size} 条排班、${attendanceSnapshot.size} 条打卡记录" +
                    if (dayNotesSnapshot.isEmpty()) "" else "、${dayNotesSnapshot.size} 条备注"
            } catch (error: Exception) {
                message.value = "导出失败：${error.message ?: "无法写入文件"}"
            } finally {
                busy.value = false
            }
        }
    }

    fun readBackupFrom(uri: Uri, sourceName: String?) {
        viewModelScope.launch {
            busy.value = true
            try {
                val text = withContext(Dispatchers.IO) {
                    val input = app.contentResolver.openInputStream(uri)
                        ?: error("无法读取备份文件")
                    input.use { stream ->
                        String(readLimited(stream, MAX_BACKUP_BYTES), Charsets.UTF_8)
                    }
                }
                val parsed = BackupCodec.decode(text)
                pendingImport.value = PendingImport(parsed, sourceName)
            } catch (error: Exception) {
                val reason = when (error) {
                    is BackupFormatException -> error.message
                    else -> error.message ?: "无法读取备份文件"
                }
                message.value = "导入失败：$reason"
            } finally {
                busy.value = false
            }
        }
    }

    fun cancelImport() {
        pendingImport.value = null
    }

    fun confirmImport() {
        val pending = pendingImport.value ?: return
        pendingImport.value = null
        viewModelScope.launch {
            busy.value = true
            runCatching { repository.importBackup(pending.parsed) }
                .onSuccess { summary ->
                    widgetUpdater.updateAll()
                    message.value = "导入完成：${summary.scheduleCount} 条排班、${summary.attendanceCount} 条打卡记录" +
                        if (pending.parsed.dayNotes.isEmpty()) "" else "、${pending.parsed.dayNotes.size} 条备注"
                }
                .onFailure { message.value = "导入失败：${it.message ?: "写入数据库失败"}" }
            busy.value = false
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            busy.value = true
            runCatching {
                repository.clearAllData()
                widgetUpdater.updateAll()
            }.onSuccess {
                legendFilter.value = null
                message.value = "已清空本机排班、打卡与备注"
            }.onFailure {
                message.value = "清空失败：${it.message ?: "未知错误"}"
            }
            busy.value = false
        }
    }

    private fun readLimited(input: InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > maxBytes) error("备份文件超过 5 MB，无法导入")
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun formatBytes(bytes: Int): String =
        if (bytes >= 1024 * 1024) {
            "%.2f MB".format(bytes / (1024.0 * 1024.0))
        } else {
            "%.1f KB".format(bytes / 1024.0)
        }

    // ---------- Entry from a widget tap ----------

    fun openFromWidget(date: LocalDate, widgetId: Int) {
        route.value = AppRoute.HOME
        homeTab.value = HomeTab.SCHEDULE
        displayedMonth.value = YearMonth.from(date)
        selectedDate.value = date
        today.value = LocalDate.now()
        legendFilter.value = null
        draft.value = null
        // Desktop widgets always highlight today; opening a date must not move the widget selection.
    }

    companion object {
        private const val MAX_BACKUP_BYTES = 5 * 1024 * 1024
    }
}
