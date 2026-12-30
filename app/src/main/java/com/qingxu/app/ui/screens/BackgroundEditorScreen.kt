package com.qingxu.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.CalendarCell
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.domain.WeekStart
import com.qingxu.app.domain.buildMonthGrid
import com.qingxu.app.domain.monthTitle
import com.qingxu.app.domain.scheduleTypesForDate
import com.qingxu.app.domain.typesByDate
import com.qingxu.app.domain.weekdayLabel
import com.qingxu.app.domain.weekdayLabels
import com.qingxu.app.ui.MainViewModel
import com.qingxu.app.ui.components.ScreenHeader
import com.qingxu.app.ui.components.SegmentedControl
import com.qingxu.app.ui.components.SoftCard
import com.qingxu.app.ui.components.ToneButton
import com.qingxu.app.ui.components.BrandSlider
import com.qingxu.app.ui.components.displayNameOf
import com.qingxu.app.ui.components.rememberFileImage
import com.qingxu.app.util.HolidayCalendar
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

private enum class BackgroundInputMode { LOCAL, NETWORK }

private data class WidgetPreviewColors(
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val outside: Color,
    val onSelected: Color,
    val duty: Color,
    val week: Color,
    val rest: Color,
    val holiday: Color,
)

@Composable
private fun widgetPreviewColors(): WidgetPreviewColors = if (isSystemInDarkTheme()) {
    WidgetPreviewColors(
        surface = Color(0xFF101B31),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFCBD5E1),
        primary = Color(0xFF60A5FA),
        outside = Color(0xFF64748B),
        onSelected = Color.White,
        duty = Color(0xFF3B82F6),
        week = Color(0xFFF59E0B),
        rest = Color(0xFF22C55E),
        holiday = Color(0xFF22C55E),
    )
} else {
    WidgetPreviewColors(
        surface = Color.White,
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF64748B),
        primary = Color(0xFF2563EB),
        outside = Color(0xFFA0AABA),
        onSelected = Color.White,
        duty = Color(0xFF3B82F6),
        week = Color(0xFFF59E0B),
        rest = Color(0xFF22C55E),
        holiday = Color(0xFF22C55E),
    )
}

@Composable
fun BackgroundEditorScreen(vm: MainViewModel) {
    val state by vm.backgroundEditor.collectAsStateWithLifecycle()
    val current = state ?: return
    val appSettings by vm.settings.collectAsStateWithLifecycle()
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val today by vm.today.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val target = current.target
    val initialConfig = remember(target) { vm.backgroundConfig(target) }
    var imageAlpha by remember(target) { mutableFloatStateOf(initialConfig.imageAlpha) }
    var cropMode by remember(target) { mutableStateOf(initialConfig.cropMode) }
    var inputMode by remember(target) { mutableStateOf(BackgroundInputMode.LOCAL) }
    var url by remember(target) { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            vm.pickLocalBackground(uri, displayNameOf(context, uri))
        }
    }

    val previewBitmap = rememberFileImage(
        path = current.previewPath.takeIf { !current.usingDefaultPreview },
        version = current.version,
        maxEdge = 1400,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (target == BackgroundTarget.WIDGET) "小部件背景" else target.label,
            onBack = vm::cancelBackgroundEditor,
            trailing = {
                TextButton(
                    onClick = vm::previewDefaultBackground,
                    enabled = !current.usingDefaultPreview && !current.working,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        "恢复默认",
                        color = if (!current.usingDefaultPreview) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (target) {
                BackgroundTarget.WIDGET -> {
                    WidgetBackgroundPreview(
                        previewBitmap = previewBitmap.takeIf { !current.usingDefaultPreview },
                        imageAlpha = imageAlpha,
                        cropMode = cropMode,
                        usingDefault = current.usingDefaultPreview,
                        schedules = schedules,
                        today = today,
                        weekStart = appSettings.weekStart,
                        markerStyle = appSettings.markerStyle,
                        showOutside = appSettings.showOutsideMonth,
                    )
                }

                BackgroundTarget.LAUNCH -> {
                    val launchDark = when (appSettings.themeMode) {
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                    }
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LaunchVisual(
                            bitmap = previewBitmap.takeIf { !current.usingDefaultPreview },
                            imageAlpha = imageAlpha,
                            cropMode = cropMode,
                            darkTheme = launchDark,
                            modifier = Modifier
                                .height(380.dp)
                                .aspectRatio(0.62f)
                                .clip(RoundedCornerShape(20.dp)),
                            preview = true,
                        )
                    }
                }

                BackgroundTarget.APP -> Unit
            }

            if (current.error != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        current.error,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (current.working) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("处理中…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("选择图片", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    SegmentedControl(
                        options = listOf(
                            BackgroundInputMode.LOCAL to "本地图片",
                            BackgroundInputMode.NETWORK to "网络链接",
                        ),
                        selected = inputMode,
                        onSelect = { inputMode = it },
                        enabled = !current.working,
                    )
                    when (inputMode) {
                        BackgroundInputMode.LOCAL -> {
                            ToneButton(
                                text = "选择图片",
                                onClick = { filePicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.PhotoLibrary,
                                enabled = !current.working,
                            )
                            if (current.label != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        Icons.Outlined.Image,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        current.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        BackgroundInputMode.NETWORK -> {
                            OutlinedTextField(
                                value = url,
                                onValueChange = { url = it },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !current.working,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                placeholder = { Text("https:// 图片链接") },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(19.dp))
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go,
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        if (!current.working && url.isNotBlank()) vm.loadNetworkBackground(url)
                                    },
                                ),
                            )
                            ToneButton(
                                text = "加载预览",
                                onClick = { vm.loadNetworkBackground(url) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.Link,
                                enabled = !current.working && url.isNotBlank(),
                            )
                        }
                    }
                }
            }

            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "图片透明度",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "${(imageAlpha * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BrandSlider(
                        value = imageAlpha,
                        onValueChange = { imageAlpha = it },
                        valueRange = if (target == BackgroundTarget.WIDGET) 0f..1f else 0.05f..1f,
                        enabled = !current.usingDefaultPreview,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("裁切方式", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    SegmentedControl(
                        options = listOf(
                            CropMode.CROP to "裁切填满",
                            CropMode.FIT to "完整显示",
                        ),
                        selected = cropMode,
                        onSelect = { cropMode = it },
                        enabled = !current.usingDefaultPreview && !current.working,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
        }
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 3.dp,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = vm::cancelBackgroundEditor,
                    enabled = !current.working,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                ) {
                    Text("取消", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { vm.applyBackground(imageAlpha, cropMode) },
                    enabled = !current.working,
                    modifier = Modifier.weight(1.35f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(if (current.working) "处理中…" else "应用背景", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WidgetBackgroundPreview(
    previewBitmap: ImageBitmap?,
    imageAlpha: Float,
    cropMode: CropMode,
    usingDefault: Boolean,
    schedules: List<ScheduleItem>,
    today: LocalDate,
    weekStart: WeekStart,
    markerStyle: MarkerStyle,
    showOutside: Boolean,
) {
    val colors = widgetPreviewColors()
    val month = remember(today) { YearMonth.from(today) }
    val grid = remember(month, weekStart, showOutside) { buildMonthGrid(month, weekStart, showOutside) }
    val byDate = remember(schedules) { typesByDate(schedules) }
    val selectedTypes = scheduleTypesForDate(schedules, today)
    val detail = "${today.monthValue}月${today.dayOfMonth}日 ${weekdayLabel(today)} · " +
        if (selectedTypes.isEmpty()) "未安排" else selectedTypes.joinToString(" / ") { it.label }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.86f)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface),
    ) {
        val rowHeight = ((maxHeight - 112.dp) / 6).coerceIn(34.dp, 44.dp)
        if (previewBitmap != null && !usingDefault && imageAlpha > 0f) {
            Image(
                bitmap = previewBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = if (cropMode == CropMode.CROP) ContentScale.Crop else ContentScale.Fit,
                alpha = imageAlpha,
            )
        }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(30.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("‹", color = colors.textSecondary, fontSize = 21.sp)
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text(monthTitle(month), color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.width(30.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("›", color = colors.textSecondary, fontSize = 21.sp)
                }
                Box(Modifier.width(40.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("今天", color = colors.primary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().height(18.dp), verticalAlignment = Alignment.CenterVertically) {
                weekStart.weekdayLabels().forEach { label ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                grid.chunked(7).forEach { week ->
                    val weekTypes = week.map { cell ->
                        if (cell.date != null && cell.inCurrentMonth) byDate[cell.date].orEmpty() else emptyList()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(rowHeight),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        week.forEachIndexed { col, cell ->
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                PreviewDayCell(
                                    cell = cell,
                                    today = today,
                                    types = weekTypes[col],
                                    prevTypes = if (col > 0) weekTypes[col - 1] else emptyList(),
                                    nextTypes = if (col < week.lastIndex) weekTypes[col + 1] else emptyList(),
                                    markerStyle = markerStyle,
                                    colors = colors,
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(30.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    detail,
                    modifier = Modifier.weight(1f),
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (markerStyle != MarkerStyle.TEXT) {
                    val symbol = "●"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ScheduleType.entries.forEach { type ->
                            Text(
                                symbol,
                                color = when (type) {
                                    ScheduleType.DUTY -> colors.duty
                                    ScheduleType.WEEK_DUTY -> colors.week
                                    ScheduleType.REST -> colors.rest
                                },
                                fontSize = 7.sp,
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(type.label, color = colors.textSecondary, fontSize = 9.sp)
                            Spacer(Modifier.width(4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewDayCell(
    cell: CalendarCell,
    today: LocalDate,
    types: List<ScheduleType>,
    prevTypes: List<ScheduleType>,
    nextTypes: List<ScheduleType>,
    markerStyle: MarkerStyle,
    colors: WidgetPreviewColors,
) {
    val date = cell.date ?: return
    val inMonth = cell.inCurrentMonth
    val selected = date == today
    val primaryType = if (inMonth) types.firstOrNull() else null
    val inBand = markerStyle == MarkerStyle.BAND && primaryType != null
    val dark = colors.surface == Color(0xFF101B31)
    val prevBand = inBand && primaryType != null && primaryType in prevTypes
    val nextBand = inBand && primaryType != null && primaryType in nextTypes
    val bandShape = RoundedCornerShape(
        topStart = if (prevBand) 0.dp else 14.dp,
        bottomStart = if (prevBand) 0.dp else 14.dp,
        topEnd = if (nextBand) 0.dp else 14.dp,
        bottomEnd = if (nextBand) 0.dp else 14.dp,
    )
    val bandColor = when (primaryType) {
        ScheduleType.DUTY -> colors.duty
        ScheduleType.WEEK_DUTY -> colors.week
        ScheduleType.REST -> colors.rest
        null -> Color.Transparent
    }
    val dayColor = when {
        selected -> colors.onSelected
        inBand && primaryType != null -> if (dark) {
            when (primaryType) {
                ScheduleType.DUTY -> Color(0xFF93C5FD)
                ScheduleType.WEEK_DUTY -> Color(0xFFFCD34D)
                ScheduleType.REST -> Color(0xFF86EFAC)
            }
        } else {
            when (primaryType) {
                ScheduleType.DUTY -> Color(0xFF1D4ED8)
                ScheduleType.WEEK_DUTY -> Color(0xFFB45309)
                ScheduleType.REST -> Color(0xFF15803D)
            }
        }
        inMonth -> colors.textPrimary
        else -> colors.outside
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    if (inMonth && HolidayCalendar.isStatutoryHoliday(date)) colors.holiday else Color.Transparent,
                ),
        )
        Spacer(Modifier.height(1.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (inBand) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(bandShape)
                        .background(bandColor.copy(alpha = if (dark) 0.26f else 0.18f)),
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primary else Color.Transparent)
                    .then(
                        if (date == today && !selected) Modifier.border(1.5.dp, colors.primary, CircleShape) else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    date.dayOfMonth.toString(),
                    color = dayColor,
                    fontSize = 13.sp,
                    fontWeight = if (selected || inBand) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = 14.sp,
                )
            }
        }
        if (markerStyle != MarkerStyle.BAND) {
            Row(
                modifier = Modifier.height(10.dp),
                horizontalArrangement = Arrangement.spacedBy(if (markerStyle == MarkerStyle.TEXT) 3.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScheduleType.entries.forEach { type ->
                    if (inMonth && type in types) {
                        val color = when (type) {
                            ScheduleType.DUTY -> colors.duty
                            ScheduleType.WEEK_DUTY -> colors.week
                            ScheduleType.REST -> colors.rest
                        }
                        if (markerStyle == MarkerStyle.TEXT) {
                            Text(type.shortLabel, color = color, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, lineHeight = 10.sp)
                        } else {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(color))
                        }
                    }
                }
            }
        }
    }
}
