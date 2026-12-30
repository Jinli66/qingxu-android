package com.qingxu.app.util

import android.icu.util.ChineseCalendar
import java.time.LocalDate
import java.time.ZoneId

/**
 * Fully offline lunar/festival labels based on Android's built-in ICU ChineseCalendar.
 * No third-party data source and no network access are used.
 */
object LunarCalendar {
    private val monthNames = listOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月",
    )

    private val dayNames = listOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十",
    )

    private val solarFestivals = mapOf(
        1 to 1 to "元旦",
        3 to 8 to "妇女节",
        5 to 1 to "劳动节",
        5 to 4 to "青年节",
        6 to 1 to "儿童节",
        7 to 1 to "建党节",
        8 to 1 to "建军节",
        9 to 10 to "教师节",
        10 to 1 to "国庆节",
        12 to 25 to "圣诞节",
    )

    private val lunarFestivals = mapOf(
        1 to 1 to "春节",
        1 to 15 to "元宵节",
        5 to 5 to "端午节",
        7 to 7 to "七夕",
        8 to 15 to "中秋节",
        9 to 9 to "重阳节",
        12 to 8 to "腊八节",
    )

    data class LunarDate(
        val month: Int,
        val day: Int,
        val isLeapMonth: Boolean,
        val shortLabel: String,
        val fullLabel: String,
    )

    fun lunarFor(date: LocalDate): LunarDate? = runCatching {
        val zone = ZoneId.systemDefault()
        val millis = date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val calendar = ChineseCalendar().apply { timeInMillis = millis }
        val month = calendar.get(ChineseCalendar.MONTH) + 1
        val day = calendar.get(ChineseCalendar.DAY_OF_MONTH)
        val leap = calendar.get(ChineseCalendar.IS_LEAP_MONTH) == 1
        if (month !in 1..12 || day !in 1..30) return null
        val monthName = monthNames[month - 1]
        val dayName = dayNames[day - 1]
        val prefix = if (leap) "闰" else ""
        val short = if (day == 1) "闰$monthName".takeIf { leap } ?: monthName else dayName
        LunarDate(
            month = month,
            day = day,
            isLeapMonth = leap,
            shortLabel = short,
            fullLabel = "农历$prefix$monthName$dayName",
        )
    }.getOrNull()

    fun festivalFor(date: LocalDate): String? {
        solarFestivals[date.monthValue to date.dayOfMonth]?.let { return it }
        val lunar = lunarFor(date) ?: return null
        if (lunar.isLeapMonth) return null
        return lunarFestivals[lunar.month to lunar.day]
    }

    fun monthCellLabel(
        date: LocalDate,
        showLunar: Boolean,
        showFestival: Boolean,
    ): String? {
        val festival = festivalFor(date)
        if (showFestival && festival != null) return festival
        if (showLunar) return lunarFor(date)?.shortLabel
        return null
    }

    fun detailLabel(date: LocalDate): String? {
        val lunar = lunarFor(date)?.fullLabel
        val festival = festivalFor(date)
        return when {
            lunar != null && festival != null -> "$lunar · $festival"
            lunar != null -> lunar
            else -> festival
        }
    }
}
