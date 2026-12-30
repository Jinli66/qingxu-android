package com.qingxu.app.util

import java.time.LocalDate

/**
 * National holiday rest days, including the 2025 expansion:
 * New Year holiday, Spring Festival (New Year's Eve + lunar 1/1–1/3), Qingming,
 * Labour Day 5/1–5/2, Dragon Boat, Mid-Autumn and National Day 10/1–10/3.
 *
 * New Year's holiday is a 3-day break in 2026 and 2027 (Jan 1–3, connected to the weekend);
 * other years fall back to Jan 1. Ordinary weekends are not marked, and the full annual
 * adjusted-workday schedule (调休) is out of scope.
 * All computation is local and offline; lunar dates come from Android's ICU calendar.
 */
object HolidayCalendar {
    fun isStatutoryHoliday(date: LocalDate): Boolean {
        if (date.monthValue == 1 && date.dayOfMonth == 1) return true
        if (date.monthValue == 1 && date.dayOfMonth in 2..3 && date.year in 2026..2027) return true
        if (date.monthValue == 5 && date.dayOfMonth in 1..2) return true
        if (date.monthValue == 10 && date.dayOfMonth in 1..3) return true
        if (date.monthValue == 4 && date.dayOfMonth == qingmingDay(date.year)) return true

        val lunar = LunarCalendar.lunarFor(date)
        if (lunar != null && !lunar.isLeapMonth) {
            if (lunar.month == 1 && lunar.day in 1..3) return true
            if (lunar.month == 5 && lunar.day == 5) return true
            if (lunar.month == 8 && lunar.day == 15) return true
        }

        // New Year's Eve: the next day is lunar 1/1 (non-leap month).
        val next = LunarCalendar.lunarFor(date.plusDays(1))
        return next != null && !next.isLeapMonth && next.month == 1 && next.day == 1
    }

    /** Qingming falls on the calculated solar-term day in April. */
    fun qingmingDay(year: Int): Int {
        val y = year % 100
        return ((y * 0.2422 + 4.81).toInt() - y / 4).coerceIn(3, 6)
    }
}
