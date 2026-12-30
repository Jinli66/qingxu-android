package com.qingxu.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class DateLogicTest {
    @Test
    fun sundayAndMondayStartsProduceCompleteWeeks() {
        val month = YearMonth.of(2026, 12)
        val sunday = buildMonthGrid(month, WeekStart.SUNDAY)
        val monday = buildMonthGrid(month, WeekStart.MONDAY)

        assertEquals(35, sunday.size)
        assertEquals(LocalDate.of(2026, 11, 29), sunday.first().date)
        assertEquals(LocalDate.of(2027, 1, 2), sunday.last().date)

        assertEquals(35, monday.size)
        assertEquals(LocalDate.of(2026, 11, 30), monday.first().date)
        assertEquals(LocalDate.of(2027, 1, 3), monday.last().date)
        assertEquals(listOf("一", "二", "三", "四", "五", "六", "日"), WeekStart.MONDAY.weekdayLabels())
        assertEquals(listOf("日", "一", "二", "三", "四", "五", "六"), WeekStart.SUNDAY.weekdayLabels())
    }

    @Test
    fun sixWeekMonthKeepsFinalWeek() {
        // 2026-05-01 is Friday: Sunday-start needs six rows.
        val cells = buildMonthGrid(YearMonth.of(2026, 5), WeekStart.SUNDAY)
        assertEquals(42, cells.size)
        assertEquals(6, cells.chunked(7).size)
        val lastDay = cells.first { it.date == LocalDate.of(2026, 5, 31) }
        assertTrue(lastDay.inCurrentMonth)
        assertEquals(LocalDate.of(2026, 6, 6), cells.last().date)
    }

    @Test
    fun fourWeekMonthAndLeapYearAreHandled() {
        val fourWeeks = buildMonthGrid(YearMonth.of(2026, 2), WeekStart.SUNDAY)
        assertEquals(28, fourWeeks.size)
        assertEquals(4, fourWeeks.chunked(7).size)

        val leap = buildMonthGrid(YearMonth.of(2024, 2), WeekStart.SUNDAY)
        assertTrue(leap.any { it.date == LocalDate.of(2024, 2, 29) && it.inCurrentMonth })
        assertEquals(29, leap.count { it.inCurrentMonth })
    }

    @Test
    fun crossYearGridContainsBothYears() {
        val cells = buildMonthGrid(YearMonth.of(2025, 12), WeekStart.SUNDAY)
        assertEquals(LocalDate.of(2025, 11, 30), cells.first().date)
        assertEquals(LocalDate.of(2026, 1, 3), cells.last().date)
        assertTrue(cells.any { it.date == LocalDate.of(2025, 12, 31) && it.inCurrentMonth })
        assertTrue(cells.any { it.date == LocalDate.of(2026, 1, 1) && !it.inCurrentMonth })
    }

    @Test
    fun hiddenOutsideMonthDatesBecomeBlankCellsWithoutChangingRows() {
        val visible = buildMonthGrid(YearMonth.of(2026, 5), WeekStart.SUNDAY, showOutside = true)
        val hidden = buildMonthGrid(YearMonth.of(2026, 5), WeekStart.SUNDAY, showOutside = false)
        assertEquals(visible.size, hidden.size)
        assertEquals(42, hidden.size)
        hidden.filter { !it.inCurrentMonth }.forEach { cell ->
            assertNull(cell.date)
        }
        assertEquals(31, hidden.count { it.date != null })
    }

    @Test
    fun nextDutyCountdownAndUpcomingDaysUseLocalDate() {
        val today = LocalDate.of(2026, 12, 30)
        val schedules = listOf(
            ScheduleItem(1, today.minusDays(1), ScheduleType.DUTY),
            ScheduleItem(2, today.plusDays(2), ScheduleType.DUTY),
            ScheduleItem(3, today.plusDays(1), ScheduleType.DUTY),
            ScheduleItem(4, today, ScheduleType.REST),
        )
        assertEquals(today.plusDays(1), nextDutyDate(today, schedules))
        assertEquals(1L, daysUntil(today, today.plusDays(1)))
        assertEquals(0L, daysUntil(today, today.minusDays(5)))

        val beforeAnyDuty = nextDutyDate(today, schedules.filter { it.type != ScheduleType.DUTY })
        assertNull(beforeAnyDuty)

        val days = upcomingDays(today, 3, schedules + ScheduleItem(5, today, ScheduleType.REST))
        assertEquals(listOf(today, today.plusDays(1), today.plusDays(2)), days.map { it.date })
        assertEquals(listOf(ScheduleType.REST), days[0].types)
        assertEquals(listOf(ScheduleType.DUTY), days[1].types)
        assertEquals("今天", relativeDayLabel(today, today))
        assertEquals("明天", relativeDayLabel(today, today.plusDays(1)))
        assertEquals("后天", relativeDayLabel(today, today.plusDays(2)))
    }

    @Test
    fun schedulesOnSameDayKeepDeterministicTypeOrder() {
        val date = LocalDate.of(2026, 12, 22)
        val all = listOf(
            ScheduleItem(1, date, ScheduleType.REST),
            ScheduleItem(2, date, ScheduleType.WEEK_DUTY),
            ScheduleItem(3, date, ScheduleType.DUTY),
        )
        assertEquals(
            listOf(ScheduleType.DUTY, ScheduleType.WEEK_DUTY, ScheduleType.REST),
            scheduleTypesForDate(all, date),
        )
        assertEquals(
            listOf(ScheduleType.DUTY, ScheduleType.WEEK_DUTY, ScheduleType.REST),
            typesByDate(all)[date],
        )
    }
}
