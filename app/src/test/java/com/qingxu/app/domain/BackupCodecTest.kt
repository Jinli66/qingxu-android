package com.qingxu.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class BackupCodecTest {
    private val zone = ZoneId.of("Asia/Shanghai")
    private val exportedAt = Instant.parse("2026-12-30T12:00:00Z")

    @Test
    fun roundTripPreservesSchedulesAndAttendance() {
        val schedules = listOf(
            ScheduleItem(1, LocalDate.of(2026, 12, 22), ScheduleType.DUTY, null, 100, 100),
            ScheduleItem(2, LocalDate.of(2026, 12, 22), ScheduleType.WEEK_DUTY, "带班", 100, 100),
            ScheduleItem(3, LocalDate.of(2026, 12, 22), ScheduleType.REST, null, 100, 100),
            ScheduleItem(4, LocalDate.of(2027, 1, 3), ScheduleType.DUTY, null, 100, 100),
        )
        val attendance = listOf(
            AttendanceRecord(1, YearMonth.of(2026, 12), LocalDate.of(2026, 12, 22), 1797912660000L, null, 0, 0),
            AttendanceRecord(2, YearMonth.of(2026, 11), LocalDate.of(2026, 11, 20), 1796000000000L, "补卡", 0, 0),
        )

        val json = BackupCodec.encode(schedules, attendance, exportedAt, zone)
        assertTrue(json.contains("\"schemaVersion\": 1"))
        assertTrue(json.contains("2026-12-22"))
        assertTrue(json.contains("WEEK_DUTY"))
        assertTrue(json.contains("2026-12"))

        val parsed = BackupCodec.decode(json)
        assertEquals(1, parsed.schemaVersion)
        assertEquals(4, parsed.schedules.size)
        assertEquals(2, parsed.attendances.size)
        assertEquals("带班", parsed.schedules.first { it.type == ScheduleType.WEEK_DUTY }.note)
        assertEquals(LocalDate.of(2027, 1, 3), parsed.schedules.last().date)
        assertEquals(1797912660000L, parsed.attendances.first { it.month == YearMonth.of(2026, 12) }.checkedInAt)
        assertEquals("补卡", parsed.attendances.first { it.month == YearMonth.of(2026, 11) }.note)
    }

    @Test
    fun duplicateItemsUseLastOneWins() {
        val json = """
            {
              "schemaVersion": 1,
              "schedules": [
                {"date":"2026-12-22","type":"DUTY","note":"first"},
                {"date":"2026-12-22","type":"DUTY","note":"last"},
                {"date":"2026-12-22","type":"REST"}
              ],
              "attendances": [
                {"month":"2026-12","checkInDate":"2026-12-01","checkedInAtEpochMillis":1000},
                {"month":"2026-12","checkInDate":"2026-12-22","checkedInAtEpochMillis":2000,"note":"last"}
              ]
            }
        """.trimIndent()
        val parsed = BackupCodec.decode(json)
        assertEquals(2, parsed.schedules.size)
        assertEquals("last", parsed.schedules.first { it.type == ScheduleType.DUTY }.note)
        assertEquals(1, parsed.attendances.size)
        assertEquals(2000L, parsed.attendances.single().checkedInAt)
        assertEquals("last", parsed.attendances.single().note)
    }

    @Test
    fun emptyCollectionsAreValid() {
        val parsed = BackupCodec.decode("""{"schemaVersion":1,"schedules":[],"attendances":[]}""")
        assertEquals(0, parsed.schedules.size)
        assertEquals(0, parsed.attendances.size)
    }

    @Test(expected = BackupFormatException::class)
    fun invalidJsonIsRejected() {
        BackupCodec.decode("{not json")
    }

    @Test(expected = BackupFormatException::class)
    fun blankInputIsRejected() {
        BackupCodec.decode("   ")
    }

    @Test
    fun newerSchemaIsRejectedWithUsefulMessage() {
        val error = runCatching {
            BackupCodec.decode("""{"schemaVersion":2}""")
        }.exceptionOrNull()
        assertTrue(error is BackupFormatException)
        assertTrue(error!!.message!!.contains("较新"))
    }

    @Test
    fun invalidScheduleDateAndTypeAreRejected() {
        val badDate = runCatching {
            BackupCodec.decode("""{"schemaVersion":1,"schedules":[{"date":"2026-02-30","type":"DUTY"}]}""")
        }.exceptionOrNull()
        assertTrue(badDate is BackupFormatException)

        val badType = runCatching {
            BackupCodec.decode("""{"schemaVersion":1,"schedules":[{"date":"2026-02-28","type":"SALARY"}]}""")
        }.exceptionOrNull()
        assertTrue(badType is BackupFormatException)
    }

    @Test
    fun invalidAttendanceTimestampIsRejected() {
        val error = runCatching {
            BackupCodec.decode(
                """{"schemaVersion":1,"attendances":[{"month":"2026-12","checkInDate":"2026-12-22","checkedInAtEpochMillis":0}]}""",
            )
        }.exceptionOrNull()
        assertTrue(error is BackupFormatException)
    }
}
