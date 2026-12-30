package com.qingxu.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.CalendarCell
import com.qingxu.app.domain.ScheduleDraft
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.SelectionMode
import com.qingxu.app.domain.buildMonthGrid
import com.qingxu.app.domain.monthTitle
import com.qingxu.app.domain.weekdayLabels
import com.qingxu.app.ui.MainViewModel
import com.qingxu.app.ui.components.AppIconButton
import com.qingxu.app.ui.components.MonthYearPickerDialog
import com.qingxu.app.ui.components.SegmentedControl
import com.qingxu.app.ui.components.SoftCard
import com.qingxu.app.ui.theme.scheduleColor
import com.qingxu.app.util.HolidayCalendar
import java.time.LocalDate

@Composable
fun ScheduleEditorScreen(vm: MainViewModel, settings: AppSettings) {
    val draft by vm.draft.collectAsStateWithLifecycle()
    val current = draft ?: return
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showClearMonthDialog by remember { mutableStateOf(false) }

    val requestExit: () -> Unit = {
        if (current.hasUnsavedChanges) showDiscardDialog = true else vm.closeEditor()
    }
    BackHandler(enabled = true, onBack = requestExit)

    Column(modifier = Modifier.fillMaxSize()) {
        EditorTopBar(
            canUndo = current.canUndo,
            onBack = requestExit,
            onUndo = { vm.updateDraft { it.undo() } },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            TypeSelector(
                selected = current.type,
                onSelect = vm::changeDraftType,
            )
            EditorMonthRow(
                draft = current,
                onPrev = { vm.changeDraftMonth(-1) },
                onNext = { vm.changeDraftMonth(1) },
                onMode = { mode -> vm.updateDraft { it.changeMode(mode) } },
                onMonthClick = { showMonthPicker = true },
            )
            EditorCalendar(
                draft = current,
                settings = settings,
                onDateClick = { date -> vm.updateDraft { it.onDateClick(date) } },
            )
            SelectionSummary(
                draft = current,
                onClear = { vm.updateDraft { it.clearSelection() } },
                onClearMonth = { showClearMonthDialog = true },
            )
            Spacer(Modifier.height(8.dp))
        }
        EditorBottomBar(
            canSave = current.canSave,
            onCancel = requestExit,
            onSave = vm::saveDraft,
        )
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth = current.month,
            onDismiss = { showMonthPicker = false },
            onSelect = { target ->
                showMonthPicker = false
                vm.setDraftMonth(target)
            },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("放弃未保存的修改？") },
            text = {
                Text("尚有未保存的排班修改，放弃后不会写入任何类型。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        vm.closeEditor()
                    },
                ) {
                    Text("放弃", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("继续编辑") }
            },
        )
    }
    if (showClearMonthDialog) {
        AlertDialog(
            onDismissRequest = { showClearMonthDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("清空当月全部排班？") },
            text = { Text("将移除 ${current.month.year}年${current.month.monthValue}月 的值班、值周和休息，无法撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearMonthDialog = false
                        vm.clearMonthSchedules()
                    },
                ) {
                    Text("清空本月", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearMonthDialog = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun EditorTopBar(canUndo: Boolean, onBack: () -> Unit, onUndo: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconButton(Icons.Outlined.ArrowBack, contentDescription = "返回", onClick = onBack)
        Text(
            "批量排班",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onUndo,
            enabled = canUndo,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                "撤销",
                color = if (canUndo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TypeSelector(selected: ScheduleType, onSelect: (ScheduleType) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScheduleType.entries.forEach { type ->
            val active = type == selected
            val color = scheduleColor(type)
            val shape = RoundedCornerShape(13.dp)
            Surface(
                onClick = { onSelect(type) },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = shape,
                color = if (active) color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(
                    if (active) 1.2.dp else 1.dp,
                    if (active) color.copy(alpha = 0.38f) else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (active) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = selectionTextColor(type),
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        type.label,
                        color = if (active) selectionTextColor(type) else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorMonthRow(
    draft: ScheduleDraft,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onMode: (SelectionMode) -> Unit,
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
                text = monthTitle(draft.month),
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
        AppIconButton(Icons.Outlined.KeyboardArrowLeft, "上个月", onPrev, size = 34.dp, iconSize = 23.dp)
        AppIconButton(Icons.Outlined.KeyboardArrowRight, "下个月", onNext, size = 34.dp, iconSize = 23.dp)
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.width(132.dp)) {
            SegmentedControl(
                options = listOf(
                    SelectionMode.CONTINUOUS to "连续",
                    SelectionMode.SINGLE to "单点",
                ),
                selected = draft.mode,
                onSelect = onMode,
            )
        }
    }
}

@Composable
private fun EditorCalendar(
    draft: ScheduleDraft,
    settings: AppSettings,
    onDateClick: (LocalDate) -> Unit,
) {
    val grid = remember(draft.month, settings.weekStart) {
        buildMonthGrid(draft.month, settings.weekStart, showOutside = true)
    }
    val color = selectionTextColor(draft.type)
    val bandColor = scheduleColor(draft.type).copy(alpha = 0.22f)
    val borderColor = color.copy(alpha = 0.38f)

    SoftCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
                settings.weekStart.weekdayLabels().forEach { label ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            grid.chunked(7).forEach { week ->
                val selectedFlags = week.map { cell ->
                    cell.date != null && cell.inCurrentMonth && cell.date in draft.selected
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .drawBehind {
                            val cellWidth = size.width / 7f
                            val pillHeight = 36.dp.toPx()
                            val top = (size.height - pillHeight) / 2f
                            val radius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                            if (draft.mode == SelectionMode.CONTINUOUS) {
                                var index = 0
                                while (index < 7) {
                                    if (!selectedFlags[index]) {
                                        index++
                                        continue
                                    }
                                    val start = index
                                    while (index < 7 && selectedFlags[index]) index++
                                    val end = index - 1
                                    val left = start * cellWidth
                                    drawRoundRect(
                                        color = bandColor,
                                        topLeft = Offset(left, top),
                                        size = Size((end - start + 1) * cellWidth, pillHeight),
                                        cornerRadius = radius,
                                    )
                                }
                            } else {
                                for (col in 0 until 7) {
                                    if (!selectedFlags[col]) continue
                                    val inset = 8.dp.toPx()
                                    drawRoundRect(
                                        color = bandColor,
                                        topLeft = Offset(col * cellWidth + inset, top),
                                        size = Size(cellWidth - inset * 2, pillHeight),
                                        cornerRadius = radius,
                                    )
                                    drawRoundRect(
                                        color = borderColor,
                                        topLeft = Offset(col * cellWidth + inset, top),
                                        size = Size(cellWidth - inset * 2, pillHeight),
                                        cornerRadius = radius,
                                        style = Stroke(width = 1.2.dp.toPx()),
                                    )
                                }
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    week.forEachIndexed { index, cell ->
                        val date = cell.date
                        val selected = selectedFlags[index]
                        val scheduledTypes = if (date != null && cell.inCurrentMonth) {
                            ScheduleType.entries.filter { type -> date in draft.selectionFor(type) }
                        } else {
                            emptyList()
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable(enabled = date != null && cell.inCurrentMonth, role = Role.Button) {
                                    if (date != null && cell.inCurrentMonth) onDateClick(date)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (date != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        color = when {
                                            selected -> color
                                            cell.inCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        },
                                        fontSize = 16.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                        lineHeight = 19.sp,
                                    )
                                    Row(
                                        modifier = Modifier.height(11.dp),
                                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        scheduledTypes.forEach { type ->
                                            Text(
                                                text = type.shortLabel,
                                                color = if (type == draft.type) color else scheduleColor(type),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = 10.sp,
                                            )
                                        }
                                    }
                                }
                            }
                            if (date != null && HolidayCalendar.isStatutoryHoliday(date)) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 2.dp)
                                        .width(18.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            Color(0xFF22C55E).copy(
                                                alpha = if (cell.inCurrentMonth) 0.78f else 0.46f,
                                            ),
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionSummary(
    draft: ScheduleDraft,
    onClear: () -> Unit,
    onClearMonth: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "已选 ${draft.selectedCount} 天",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onClearMonth,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    "清空本月",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(
                onClick = onClear,
                enabled = draft.selected.isNotEmpty(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    "清空选择",
                    color = if (draft.selected.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun EditorBottomBar(canSave: Boolean, onCancel: () -> Unit, onSave: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            ) {
                Text("取消", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onSave,
                enabled = canSave,
                modifier = Modifier.weight(1.35f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("保存排班", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun selectionTextColor(type: ScheduleType): Color = when (type) {
    ScheduleType.DUTY -> Color(0xFF1D4ED8)
    ScheduleType.WEEK_DUTY -> Color(0xFFB45309)
    ScheduleType.REST -> Color(0xFF15803D)
}
