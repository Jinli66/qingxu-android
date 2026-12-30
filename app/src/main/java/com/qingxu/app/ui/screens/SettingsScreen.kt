package com.qingxu.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qingxu.app.AppInfo
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.domain.WeekStart
import com.qingxu.app.ui.MainViewModel
import com.qingxu.app.ui.components.ScreenHeader
import com.qingxu.app.ui.components.SegmentedControl
import com.qingxu.app.ui.components.SettingToggleRow
import com.qingxu.app.ui.components.SettingsDivider
import com.qingxu.app.ui.components.SoftCard
import com.qingxu.app.ui.components.BrandSlider
import com.qingxu.app.ui.components.rememberFileImage
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: MainViewModel, settings: AppSettings) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "设置", onBack = vm::goHome)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            SettingsModuleCard(
                icon = Icons.Outlined.Palette,
                title = "外观",
                summary = when (settings.themeMode) {
                    ThemeMode.SYSTEM -> "跟随系统"
                    ThemeMode.LIGHT -> "浅色模式"
                    ThemeMode.DARK -> "深色模式"
                },
                onClick = vm::openAppearanceSettings,
            )
            SettingsModuleCard(
                icon = Icons.Outlined.DateRange,
                title = "日历",
                summary = "${settings.markerStyle.label} · ${if (settings.weekStart == WeekStart.MONDAY) "周一起始" else "周日起始"}",
                onClick = vm::openCalendarSettings,
            )
            SettingsModuleCard(
                icon = Icons.Outlined.Image,
                title = "背景",
                summary = backgroundSummary(settings),
                onClick = vm::openBackgroundSettings,
            )
            SettingsModuleCard(
                icon = Icons.Outlined.FolderOpen,
                title = "数据与备份",
                summary = "JSON 导出与恢复",
                onClick = vm::openData,
            )
            SettingsModuleCard(
                icon = Icons.Outlined.Info,
                title = "关于",
                summary = "版本 ${AppInfo.VERSION}",
                onClick = vm::openAbout,
            )

            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "仅本机",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "排班与打卡只保存在这台设备",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}

private fun backgroundSummary(settings: AppSettings): String {
    val active = buildList {
        if (settings.appBackground.present) add("APP")
        if (settings.widgetBackground.present) add("小部件")
        if (settings.launchBackground.present) add("启动页")
    }
    return if (active.isEmpty()) "默认" else "已自定义 · ${active.joinToString(" / ")}"
}

@Composable
private fun SettingsModuleCard(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    SoftCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 70.dp)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
fun AppearanceSettingsScreen(vm: MainViewModel, settings: AppSettings) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "外观", onBack = vm::closeSettingsModule)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("深色模式", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    SegmentedControl(
                        options = listOf(
                            ThemeMode.SYSTEM to "跟随系统",
                            ThemeMode.LIGHT to "浅色",
                            ThemeMode.DARK to "深色",
                        ),
                        selected = settings.themeMode,
                        onSelect = vm::setThemeMode,
                    )
                    Text(
                        "仅影响 APP；桌面小部件跟随系统深浅色",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SettingsDivider()
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "内容卡片不透明度",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "${(settings.contentOpacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BrandSlider(
                        value = settings.contentOpacity,
                        onValueChange = vm::setContentOpacity,
                        valueRange = 0.70f..1f,
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarSettingsScreen(vm: MainViewModel, settings: AppSettings) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "日历", onBack = vm::closeSettingsModule)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("每周起始日", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    SegmentedControl(
                        options = listOf(
                            WeekStart.SUNDAY to "星期日",
                            WeekStart.MONDAY to "星期一",
                        ),
                        selected = settings.weekStart,
                        onSelect = vm::setWeekStart,
                    )
                }
                SettingsDivider()
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("排班标记显示方式", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    SegmentedControl(
                        options = listOf(
                            MarkerStyle.DOTS to "圆点",
                            MarkerStyle.TEXT to "文字",
                            MarkerStyle.BAND to "连接条",
                        ),
                        selected = settings.markerStyle,
                        onSelect = vm::setMarkerStyle,
                    )
                    Text(
                        when (settings.markerStyle) {
                            MarkerStyle.DOTS -> "每个班次显示彩色圆点"
                            MarkerStyle.TEXT -> "直接显示班 / 周 / 休"
                            MarkerStyle.BAND -> "连续班次以彩色底条连接"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SettingsDivider()
                SettingToggleRow(
                    title = "显示非当月日期",
                    checked = settings.showOutsideMonth,
                    onCheckedChange = vm::setShowOutsideMonth,
                )
                SettingsDivider()
                SettingToggleRow(
                    title = "月历显示农历",
                    checked = settings.showLunarInMonth,
                    onCheckedChange = vm::setShowLunarInMonth,
                )
                SettingsDivider()
                SettingToggleRow(
                    title = "月历显示节日",
                    checked = settings.showFestivalInMonth,
                    onCheckedChange = vm::setShowFestivalInMonth,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF22C55E)),
                )
                Text(
                    "日期顶部的绿线表示法定节假日",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun BackgroundSettingsScreen(vm: MainViewModel, settings: AppSettings) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "背景", onBack = vm::closeSettingsModule)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                BackgroundSettingRow(
                    target = BackgroundTarget.APP,
                    settings = settings,
                    onClick = { vm.openBackgroundEditor(BackgroundTarget.APP) },
                )
                SettingsDivider()
                BackgroundSettingRow(
                    target = BackgroundTarget.WIDGET,
                    settings = settings,
                    onClick = { vm.openBackgroundEditor(BackgroundTarget.WIDGET) },
                )
                SettingsDivider()
                BackgroundSettingRow(
                    target = BackgroundTarget.LAUNCH,
                    settings = settings,
                    onClick = { vm.openBackgroundEditor(BackgroundTarget.LAUNCH) },
                )
            }
            Text(
                "三处独立保存，仅保存在本机。",
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun BackgroundSettingRow(
    target: BackgroundTarget,
    settings: AppSettings,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val config = when (target) {
        BackgroundTarget.APP -> settings.appBackground
        BackgroundTarget.WIDGET -> settings.widgetBackground
        BackgroundTarget.LAUNCH -> settings.launchBackground
    }
    val path = if (config.present) {
        File(context.filesDir, "backgrounds/${target.key}_background.img").absolutePath
    } else {
        null
    }
    val bitmap = rememberFileImage(path, config.revision, maxEdge = 320)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 70.dp)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 58.dp, height = 42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFD9E9FF), Color(0xFFEAF4FF), Color(0xFFD2E6FF)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    Icons.Outlined.Image,
                    contentDescription = null,
                    tint = Color(0xFF5B8FD9),
                    modifier = Modifier.size(21.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                target.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                if (config.present) "已自定义" else "默认",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp),
        )
    }
}
