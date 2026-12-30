package com.qingxu.app.domain

import java.time.LocalDate
import java.time.YearMonth

enum class ScheduleType(
    val wire: String,
    val label: String,
    val shortLabel: String,
    val colorArgb: Long,
) {
    DUTY("DUTY", "值班", "班", 0xFF3B82F6),
    WEEK_DUTY("WEEK_DUTY", "值周", "周", 0xFFF59E0B),
    REST("REST", "休息", "休", 0xFF22C55E);

    companion object {
        fun fromWire(value: String): ScheduleType? = entries.firstOrNull { it.wire == value }
    }
}

enum class WeekStart { SUNDAY, MONDAY }

enum class MarkerStyle(val label: String) {
    DOTS("圆点"),
    TEXT("文字"),
    BAND("连接条"),
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class BackgroundTarget(val key: String, val label: String) {
    APP("app", "APP 背景"),
    WIDGET("widget", "桌面小部件背景"),
    LAUNCH("launch", "启动页背景"),
}

enum class CropMode(val key: String, val label: String) {
    CROP("crop", "居中裁切填满"),
    FIT("fit", "完整显示适应"),
    ;

    companion object {
        fun fromKey(value: String?): CropMode = entries.firstOrNull { it.key == value } ?: CROP
    }
}

data class BackgroundConfig(
    val present: Boolean = false,
    val revision: Int = 0,
    val imageAlpha: Float = 1f,
    val cropMode: CropMode = CropMode.CROP,
)

data class AppSettings(
    val weekStart: WeekStart = WeekStart.SUNDAY,
    val markerStyle: MarkerStyle = MarkerStyle.DOTS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showOutsideMonth: Boolean = true,
    val showLunarInMonth: Boolean = false,
    val showFestivalInMonth: Boolean = false,
    val contentOpacity: Float = 0.97f,
    val appBackground: BackgroundConfig = BackgroundConfig(imageAlpha = 1f),
    val widgetBackground: BackgroundConfig = BackgroundConfig(imageAlpha = 0.32f),
    val launchBackground: BackgroundConfig = BackgroundConfig(imageAlpha = 1f),
)

data class ScheduleItem(
    val id: Long,
    val date: LocalDate,
    val type: ScheduleType,
    val note: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

data class AttendanceRecord(
    val id: Long,
    val month: YearMonth,
    val checkInDate: LocalDate,
    val checkedInAt: Long,
    val note: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

data class DayNote(
    val date: LocalDate,
    val text: String,
    val updatedAt: Long = 0L,
)

data class ImportSummary(
    val scheduleCount: Int,
    val attendanceCount: Int,
)

data class BackupCounts(
    val scheduleCount: Int,
    val attendanceCount: Int,
)
