package com.qingxu.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingxu.app.AppInfo
import com.qingxu.app.R
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.AttendanceRecord
import com.qingxu.app.domain.CalendarCell
import com.qingxu.app.domain.DayNote
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.buildMonthGrid
import com.qingxu.app.domain.monthTitle
import com.qingxu.app.domain.scheduleTypesForDate
import com.qingxu.app.domain.weekdayLabel
import com.qingxu.app.domain.weekdayLabels
import com.qingxu.app.ui.HomeTab
import com.qingxu.app.ui.MainViewModel
import com.qingxu.app.ui.components.AppIconButton
import com.qingxu.app.ui.components.BrandMark
import com.qingxu.app.ui.components.EmptyHint
import com.qingxu.app.ui.components.MonthYearPickerDialog
import com.qingxu.app.ui.components.ScheduleMarker
import com.qingxu.app.ui.components.ScheduleTag
import com.qingxu.app.ui.components.SegmentedControl
import com.qingxu.app.ui.components.SettingsDivider
import com.qingxu.app.ui.components.SoftCard
import com.qingxu.app.ui.theme.RestGreen
import com.qingxu.app.ui.theme.scheduleColor
import com.qingxu.app.util.LunarCalendar
import com.qingxu.app.util.HolidayCalendar
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(vm: MainViewModel, settings: AppSettings) {
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val today by vm.today.collectAsStateWithLifecycle()
    val tab by vm.homeTab.collectAsStateWithLifecycle()
    val month by vm.displayedMonth.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
    val legendFilter by vm.legendFilter.collectAsStateWithLifecycle()
    val dayNotes by vm.dayNotes.collectAsStateWithLifecycle()
    var noteDate by remember { mutableStateOf<LocalDate?>(null) }
    var showMonthPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        HomeHeader(onSettings = vm::openSettings)
        Spacer(Modifier.height(16.dp))
        SegmentedControl(
            options = listOf(HomeTab.ATTENDANCE to "工时打卡", HomeTab.SCHEDULE to "值班排班"),
            selected = tab,
            onSelect = vm::selectTab,
        )
        Spacer(Modifier.height(16.dp))
        when (tab) {
            HomeTab.SCHEDULE -> ScheduleTab(
                vm = vm,
                today = today,
                month = month,
                selectedDate = selectedDate,
                schedules = schedules,
                settings = settings,
                legendFilter = legendFilter,
                dayNotes = dayNotes,
                onEditNote = { noteDate = it },
                onMonthClick = { showMonthPicker = true },
            )

            HomeTab.ATTENDANCE -> AttendanceTab(
                vm = vm,
                today = today,
                attendance = attendance,
            )
        }
        Spacer(Modifier.height(28.dp))
    }
    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth = month,
            onDismiss = { showMonthPicker = false },
            onSelect = { target ->
                showMonthPicker = false
                vm.selectMonth(target)
            },
        )
    }
    noteDate?.let { date ->
        DayNoteDialog(
            date = date,
            initialText = dayNotes.firstOrNull { it.date == date }?.text.orEmpty(),
            onDismiss = { noteDate = null },
            onSave = { text ->
                vm.saveDayNote(date, text)
                noteDate = null
            },
            onClear = {
                vm.clearDayNote(date)
                noteDate = null
            },
        )
    }
}

@Composable
private fun HomeHeader(onSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = AppInfo.NAME,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = AppInfo.SUBTITLE,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        AppIconButton(Icons.Outlined.Settings, contentDescription = "设置", onClick = onSettings)
    }
}

@Composable
private fun ScheduleTab(
    vm: MainViewModel,
    today: LocalDate,
    month: YearMonth,
    selectedDate: LocalDate,
    schedules: List<com.qingxu.app.domain.ScheduleItem>,
    settings: AppSettings,
    legendFilter: ScheduleType?,
    dayNotes: List<DayNote>,
    onEditNote: (LocalDate) -> Unit,
    onMonthClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MonthToolbar(
            month = month,
            onPrev = vm::previousMonth,
            onNext = vm::nextMonth,
            onToday = vm::goToday,
            onEdit = { vm.openScheduleEditor() },
            onMonthClick = onMonthClick,
        )
        MonthCalendarCard(
            today = today,
            month = month,
            selectedDate = selectedDate,
            schedules = schedules,
            settings = settings,
            legendFilter = legendFilter,
            notedDates = dayNotes.map { it.date }.toSet(),
            onSelectDate = vm::selectDate,
        )
        LegendRow(
            markerStyle = settings.markerStyle,
            activeFilter = legendFilter,
            onClick = vm::toggleLegendFilter,
        )
        SelectedDateCard(
            date = selectedDate,
            note = dayNotes.firstOrNull { it.date == selectedDate },
            onClick = { onEditNote(selectedDate) },
        )
    }
}

@Composable
private fun MonthToolbar(
    month: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onEdit: () -> Unit,
    onMonthClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onMonthClick)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthTitle(month),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Icon(
                Icons.Outlined.ExpandMore,
                contentDescription = "选择月份",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        AppIconButton(Icons.Outlined.KeyboardArrowLeft, "上个月", onPrev, size = 32.dp, iconSize = 23.dp)
        AppIconButton(Icons.Outlined.KeyboardArrowRight, "下个月", onNext, size = 32.dp, iconSize = 23.dp)
        Spacer(Modifier.width(4.dp))
        OutlinedButton(
            onClick = onToday,
            modifier = Modifier.height(36.dp),
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 0.dp),
        ) {
            Text("今天", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(7.dp))
        Button(
            onClick = onEdit,
            modifier = Modifier.height(38.dp),
            shape = RoundedCornerShape(11.dp),
            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text("排班", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MonthCalendarCard(
    today: LocalDate,
    month: YearMonth,
    selectedDate: LocalDate,
    schedules: List<com.qingxu.app.domain.ScheduleItem>,
    settings: AppSettings,
    legendFilter: ScheduleType?,
    notedDates: Set<LocalDate>,
    onSelectDate: (LocalDate) -> Unit,
) {
    val auxEnabled = settings.showLunarInMonth || settings.showFestivalInMonth
    val cells = remember(month, settings.weekStart, settings.showOutsideMonth) {
        buildMonthGrid(month, settings.weekStart, settings.showOutsideMonth)
    }
    val filtered = remember(schedules, legendFilter) {
        if (legendFilter == null) schedules else schedules.filter { it.type == legendFilter }
    }
    val rowHeight = when {
        settings.markerStyle == MarkerStyle.BAND && auxEnabled -> 56.dp
        settings.markerStyle == MarkerStyle.BAND -> 43.dp
        auxEnabled -> 67.dp
        else -> 54.dp
    }

    SoftCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
                settings.weekStart.weekdayLabels().forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            cells.chunked(7).forEach { week ->
                val weekTypes = week.map { cell ->
                    if (cell.date != null && cell.inCurrentMonth) {
                        scheduleTypesForDate(filtered, cell.date)
                    } else {
                        emptyList()
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(rowHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    week.forEachIndexed { col, cell ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            DayCell(
                                cell = cell,
                                today = today,
                                selectedDate = selectedDate,
                                types = weekTypes[col],
                                prevTypes = if (col > 0) weekTypes[col - 1] else emptyList(),
                                nextTypes = if (col < week.lastIndex) weekTypes[col + 1] else emptyList(),
                                showLunar = settings.showLunarInMonth,
                                showFestival = settings.showFestivalInMonth,
                                markerStyle = settings.markerStyle,
                                reserveAuxLine = auxEnabled,
                                hasNote = cell.date in notedDates,
                                onClick = onSelectDate,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: CalendarCell,
    today: LocalDate,
    selectedDate: LocalDate,
    types: List<ScheduleType>,
    prevTypes: List<ScheduleType>,
    nextTypes: List<ScheduleType>,
    showLunar: Boolean,
    showFestival: Boolean,
    markerStyle: MarkerStyle,
    reserveAuxLine: Boolean,
    hasNote: Boolean,
    onClick: (LocalDate) -> Unit,
) {
    val date = cell.date ?: return
    val isToday = date == today
    val isSelected = date == selectedDate
    val inMonth = cell.inCurrentMonth
    val primary = MaterialTheme.colorScheme.primary
    val primaryType = if (inMonth) types.firstOrNull() else null
    val inBand = markerStyle == MarkerStyle.BAND && primaryType != null
    val selectedInBand = isSelected && inBand
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val prevBand = inBand && primaryType != null && primaryType in prevTypes
    val nextBand = inBand && primaryType != null && primaryType in nextTypes
    val bandShape = RoundedCornerShape(
        topStart = if (prevBand) 0.dp else 16.dp,
        bottomStart = if (prevBand) 0.dp else 16.dp,
        topEnd = if (nextBand) 0.dp else 16.dp,
        bottomEnd = if (nextBand) 0.dp else 16.dp,
    )
    val bandFill: Brush = if (primaryType != null) {
        bandBrush(types, dark, emphasized = isSelected)
    } else {
        SolidColor(Color.Transparent)
    }
    val background = when {
        selectedInBand -> Color.Transparent
        isSelected && isToday -> primary
        isSelected -> primary.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val textColor = when {
        selectedInBand -> bandTextTone(primaryType!!, dark)
        isSelected && isToday -> MaterialTheme.colorScheme.onPrimary
        isSelected -> primary
        isToday -> primary
        !inMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        inBand -> bandTextTone(primaryType!!, dark)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val aux = if (inMonth) LunarCalendar.monthCellLabel(date, showLunar, showFestival) else null
    val isHoliday = HolidayCalendar.isStatutoryHoliday(date)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(role = Role.Button) { onClick(date) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    if (isHoliday) {
                        RestGreen.copy(alpha = if (inMonth) 0.82f else 0.46f)
                    } else {
                        Color.Transparent
                    },
                ),
        )
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (inBand) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(bandShape)
                        .background(bandFill)
                        .then(
                            if (isSelected) {
                                Modifier.border(1.5.dp, scheduleColor(primaryType!!), bandShape)
                            } else {
                                Modifier
                            },
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(background)
                    .then(
                        if (isToday && !isSelected) Modifier.border(1.4.dp, primary, CircleShape) else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (hasNote) {
                    Image(
                        painter = painterResource(R.drawable.widget_note_star),
                        contentDescription = "有备注",
                        modifier = Modifier.size(if (isSelected || isToday) 25.dp else 22.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = textColor,
                        fontSize = 16.sp,
                        fontWeight = if (selectedInBand || isToday || isSelected) FontWeight.Bold else if (inBand) FontWeight.SemiBold else FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        lineHeight = 18.sp,
                    )
                }
            }
        }
        if (markerStyle != MarkerStyle.BAND) {
            Row(
                modifier = Modifier.height(11.dp),
                horizontalArrangement = Arrangement.spacedBy(if (markerStyle == MarkerStyle.TEXT) 3.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScheduleType.entries.forEach { type ->
                    if (inMonth && type in types) {
                        ScheduleMarker(type = type, textMode = markerStyle == MarkerStyle.TEXT)
                    }
                }
            }
        }
        if (reserveAuxLine) {
            Text(
                text = aux.orEmpty(),
                modifier = Modifier.height(13.dp),
                color = if (inMonth) MaterialTheme.colorScheme.onSurfaceVariant else Color.Transparent,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LegendRow(
    markerStyle: MarkerStyle,
    activeFilter: ScheduleType?,
    onClick: (ScheduleType) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScheduleType.entries.forEach { type ->
            val active = activeFilter == type
            val shape = RoundedCornerShape(9.dp)
            Row(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .clip(shape)
                    .background(
                        if (active) scheduleColor(type).copy(alpha = 0.12f) else Color.Transparent,
                        shape,
                    )
                    .clickable(role = Role.Button) { onClick(type) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (markerStyle == MarkerStyle.TEXT) {
                    Text(
                        type.shortLabel,
                        color = scheduleColor(type),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(scheduleColor(type)),
                    )
                }
                Text(
                    type.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (active) scheduleColor(type) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

private fun bandBrush(types: List<ScheduleType>, dark: Boolean, emphasized: Boolean = false): Brush {
    val alpha = when {
        emphasized && dark -> 0.42f
        emphasized -> 0.30f
        dark -> 0.26f
        else -> 0.18f
    }
    if (types.size == 1) return SolidColor(scheduleColor(types.first()).copy(alpha = alpha))
    val stops = ArrayList<Pair<Float, Color>>()
    types.forEachIndexed { index, type ->
        val color = scheduleColor(type).copy(alpha = alpha)
        val start = index.toFloat() / types.size
        val end = (index + 1).toFloat() / types.size
        stops += start to color
        stops += end to color
    }
    return Brush.verticalGradient(*stops.toTypedArray())
}

private fun bandTextTone(type: ScheduleType, dark: Boolean): Color = if (dark) {
    when (type) {
        ScheduleType.DUTY -> Color(0xFF93C5FD)
        ScheduleType.WEEK_DUTY -> Color(0xFFFCD34D)
        ScheduleType.REST -> Color(0xFF86EFAC)
    }
} else {
    when (type) {
        ScheduleType.DUTY -> Color(0xFF1D4ED8)
        ScheduleType.WEEK_DUTY -> Color(0xFFB45309)
        ScheduleType.REST -> Color(0xFF15803D)
    }
}

@Composable
private fun SelectedDateCard(
    date: LocalDate,
    note: DayNote?,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.075f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${date.monthValue}月${date.dayOfMonth}日 ${weekdayLabel(date)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = note?.text?.takeIf { it.isNotBlank() } ?: "添加备注、日程",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (note != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = "编辑当天备注",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun AttendanceTab(
    vm: MainViewModel,
    today: LocalDate,
    attendance: List<AttendanceRecord>,
) {
    val currentMonth = YearMonth.from(today)
    val current = attendance.firstOrNull { it.month == currentMonth }
    var deleteTarget by remember { mutableStateOf<AttendanceRecord?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (current == null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.075f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(46.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("本月尚未打卡", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${currentMonth.year}年${currentMonth.monthValue}月",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = vm::checkInCurrentMonth,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 10.dp),
                    ) {
                        Text("立即打卡", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RestGreen.copy(alpha = 0.11f),
                border = BorderStroke(1.dp, RestGreen.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = RestGreen,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("本月已打卡", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatFullTime(current.checkedInAt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("历史打卡记录", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Text(
                "${attendance.size} 条",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (attendance.isEmpty()) {
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                EmptyHint("还没有历史记录\n完成本月打卡后会显示在这里")
            }
        } else {
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                attendance.forEachIndexed { index, record ->
                    AttendanceRow(record = record, onDelete = { deleteTarget = record })
                    if (index != attendance.lastIndex) SettingsDivider()
                }
            }
        }

    }

    val target = deleteTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除打卡记录？") },
            text = {
                Text(
                    "将删除 ${target.month.year}年${target.month.monthValue}月 的打卡记录（${formatShortTime(target.checkedInAt)}）。此操作无法撤销。",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTarget = null
                        vm.deleteAttendance(target)
                    },
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun AttendanceRow(record: AttendanceRecord, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.085f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "${record.month.year}年${record.month.monthValue}月",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                formatShortTime(record.checkedInAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            AppIconButton(
                Icons.Outlined.MoreVert,
                contentDescription = "更多操作",
                onClick = { expanded = true },
                size = 38.dp,
                iconSize = 20.dp,
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("删除记录", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = {
                        expanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

private fun formatFullTime(millis: Long): String {
    val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    return "${time.year}年${time.monthValue}月${time.dayOfMonth}日 " +
        "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
}

private fun formatShortTime(millis: Long): String {
    val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    return "${time.monthValue}月${time.dayOfMonth}日 " +
        "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
}
