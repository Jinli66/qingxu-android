package com.qingxu.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class CalendarCell(
    val date: LocalDate?,
    val inCurrentMonth: Boolean,
)

data class UpcomingDay(
    val date: LocalDate,
    val types: List<ScheduleType>,
)

val WeekdayLabels = listOf("日", "一", "二", "三", "四", "五", "六")

fun WeekStart.columnOrder(): List<DayOfWeek> =
    if (this == WeekStart.SUNDAY) {
        listOf(
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
        )
    } else {
        listOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY,
        )
    }

fun WeekStart.weekdayLabels(): List<String> =
    columnOrder().map { WeekdayLabels[it.value % 7] }

fun leadingOffset(firstDay: LocalDate, weekStart: WeekStart): Int {
    val sundayBased = firstDay.dayOfWeek.value % 7
    return if (weekStart == WeekStart.SUNDAY) sundayBased else (sundayBased + 6) % 7
}

/**
 * Returns complete weeks (4–6 rows) for the month. The final week is never dropped.
 */
fun buildMonthGrid(
    month: YearMonth,
    weekStart: WeekStart,
    showOutside: Boolean = true,
): List<CalendarCell> {
    val first = month.atDay(1)
    val offset = leadingOffset(first, weekStart)
    val occupied = offset + month.lengthOfMonth()
    val cellCount = ((occupied + 6) / 7) * 7
    val gridStart = first.minusDays(offset.toLong())
    return List(cellCount) { index ->
        val date = gridStart.plusDays(index.toLong())
        val inMonth = YearMonth.from(date) == month
        if (!inMonth && !showOutside) CalendarCell(null, false) else CalendarCell(date, inMonth)
    }
}

fun monthTitle(month: YearMonth): String = "${month.year}年${month.monthValue}月"

fun weekdayLabel(date: LocalDate): String = "周${WeekdayLabels[date.dayOfWeek.value % 7]}"

fun scheduleTypesForDate(all: List<ScheduleItem>, date: LocalDate): List<ScheduleType> =
    all.asSequence()
        .filter { it.date == date }
        .map { it.type }
        .distinct()
        .sortedBy { it.ordinal }
        .toList()

fun typesByDate(all: List<ScheduleItem>): Map<LocalDate, List<ScheduleType>> =
    all.groupBy { it.date }
        .mapValues { (_, items) ->
            items.map { it.type }.distinct().sortedBy { it.ordinal }
        }

fun nextDutyDate(today: LocalDate, all: List<ScheduleItem>): LocalDate? =
    all.asSequence()
        .filter { it.type == ScheduleType.DUTY && !it.date.isBefore(today) }
        .map { it.date }
        .minOrNull()

fun daysUntil(today: LocalDate, target: LocalDate): Long =
    ChronoUnit.DAYS.between(today, target).coerceAtLeast(0L)

fun upcomingDays(
    today: LocalDate,
    days: Int,
    all: List<ScheduleItem>,
): List<UpcomingDay> {
    require(days > 0) { "days must be positive" }
    val byDate = typesByDate(all)
    return (0 until days).map { offset ->
        val date = today.plusDays(offset.toLong())
        UpcomingDay(date = date, types = byDate[date].orEmpty())
    }
}

fun relativeDayLabel(today: LocalDate, date: LocalDate): String =
    when (ChronoUnit.DAYS.between(today, date)) {
        0L -> "今天"
        1L -> "明天"
        2L -> "后天"
        else -> "${date.monthValue}月${date.dayOfMonth}日"
    }
