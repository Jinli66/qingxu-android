package com.qingxu.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qingxu.app.util.HolidayCalendar
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class HolidayCalendarInstrumentedTest {
    @Test
    fun statutoryRestDays2026AreMarkedGreen() {
        val holidays = listOf(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 3),
            LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 2), LocalDate.of(2027, 1, 3),
            LocalDate.of(2026, 2, 16), LocalDate.of(2026, 2, 17),
            LocalDate.of(2026, 2, 18), LocalDate.of(2026, 2, 19),
            LocalDate.of(2026, 4, 5),
            LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 2),
            LocalDate.of(2026, 6, 19),
            LocalDate.of(2026, 9, 25),
            LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 3),
        )
        holidays.forEach { date ->
            assertTrue("$date should be a statutory rest day", HolidayCalendar.isStatutoryHoliday(date))
        }
    }

    @Test
    fun ordinaryDaysAreNotMarked() {
        val ordinary = listOf(
            LocalDate.of(2026, 1, 4),
            LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 20),
            LocalDate.of(2026, 4, 6),
            LocalDate.of(2026, 5, 3),
            LocalDate.of(2026, 6, 20),
            LocalDate.of(2026, 9, 26),
            LocalDate.of(2026, 10, 4),
            LocalDate.of(2026, 12, 25),
        )
        ordinary.forEach { date ->
            assertFalse("$date should not be a statutory rest day", HolidayCalendar.isStatutoryHoliday(date))
        }
        assertTrue(HolidayCalendar.qingmingDay(2025) == 4)
        assertTrue(HolidayCalendar.qingmingDay(2026) == 5)
        assertTrue(HolidayCalendar.qingmingDay(2027) == 5)
    }
}
