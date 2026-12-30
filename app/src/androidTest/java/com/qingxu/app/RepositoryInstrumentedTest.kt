package com.qingxu.app

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qingxu.app.data.QingXuRepository
import com.qingxu.app.data.local.QingXuDatabase
import com.qingxu.app.data.local.ScheduleEntity
import com.qingxu.app.domain.AttendanceRecord
import com.qingxu.app.domain.ParsedBackup
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class RepositoryInstrumentedTest {
    private lateinit var database: QingXuDatabase
    private lateinit var repository: QingXuRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, QingXuDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = QingXuRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun multipleTypesCanCoexistAndBatchOnlyTouchesItsOwnType() = runBlocking {
        val date = LocalDate.of(2026, 12, 22)
        val range = (22..26).map { LocalDate.of(2026, 12, it) }.toSet()

        repository.applyScheduleType(ScheduleType.REST, setOf(date), 1000)
        repository.applyScheduleType(ScheduleType.WEEK_DUTY, range, 1000)
        val dutyAdded = repository.applyScheduleType(ScheduleType.DUTY, setOf(date), 1000)
        assertEquals(1, dutyAdded)

        val all = repository.allSchedulesOnce()
        val on22 = all.filter { it.date == date }.map { it.type }
        assertEquals(
            listOf(ScheduleType.DUTY, ScheduleType.WEEK_DUTY, ScheduleType.REST),
            on22,
        )
        assertEquals(1, all.count { it.date == LocalDate.of(2026, 12, 23) && it.type == ScheduleType.WEEK_DUTY })
        assertEquals(0, all.count { it.date == LocalDate.of(2026, 12, 23) && it.type == ScheduleType.DUTY })

        // Re-applying the same type is idempotent.
        val again = repository.applyScheduleType(ScheduleType.WEEK_DUTY, range, 2000)
        assertEquals(0, again)
        assertEquals(7, repository.allSchedulesOnce().size)

        // Removing rest leaves duty and week-duty on the same date untouched.
        repository.removeScheduleType(ScheduleType.REST, setOf(date))
        val afterRemove = repository.allSchedulesOnce().filter { it.date == date }.map { it.type }
        assertEquals(listOf(ScheduleType.DUTY, ScheduleType.WEEK_DUTY), afterRemove)
    }

    @Test
    fun failedTransactionRollsBackEarlierInsertInSameTransaction() = runBlocking {
        val dao = database.scheduleDao()
        dao.insert(ScheduleEntity(epochDay = 20000, type = "DUTY", note = null, createdAt = 1, updatedAt = 1))
        val duplicate = ScheduleEntity(epochDay = 20000, type = "DUTY", note = null, createdAt = 2, updatedAt = 2)
        val failed = runCatching {
            database.withTransaction {
                dao.insert(ScheduleEntity(epochDay = 20001, type = "REST", note = null, createdAt = 2, updatedAt = 2))
                dao.insert(duplicate)
            }
        }.isFailure
        assertTrue(failed)
        // The inserted 20001 row from the failed transaction must also be rolled back.
        assertEquals(listOf(20000L), dao.getAll().map { it.epochDay })
    }

    @Test
    fun monthlyCheckInIsIdempotentAndUsesActualInjectedTime() = runBlocking {
        val zone = ZoneId.of("Asia/Shanghai")
        val instant = Instant.parse("2026-12-22T04:11:00Z")
        val first = repository.checkIn(YearMonth.of(2026, 12), instant, zone)
        assertEquals(instant.toEpochMilli(), first.checkedInAt)
        assertEquals(LocalDate.of(2026, 12, 22), first.checkInDate)
        assertEquals(YearMonth.of(2026, 12), first.month)

        val second = repository.checkIn(
            YearMonth.of(2026, 12),
            Instant.parse("2026-12-25T01:00:00Z"),
            zone,
        )
        assertEquals(first.id, second.id)
        assertEquals(first.checkedInAt, second.checkedInAt)
        assertEquals(1, repository.allAttendancesOnce().size)

        repository.checkIn(YearMonth.of(2027, 1), Instant.parse("2027-01-04T01:00:00Z"), zone)
        assertEquals(2, repository.allAttendancesOnce().size)
        repository.deleteAttendance(first.id)
        assertEquals(listOf(YearMonth.of(2027, 1)), repository.allAttendancesOnce().map { it.month })
    }

    @Test
    fun backupImportMergesByKeysAndPreservesUnrelatedLocalRecords() = runBlocking {
        val date = LocalDate.of(2026, 12, 22)
        repository.applyScheduleType(ScheduleType.WEEK_DUTY, setOf(date), 1000)
        repository.applyScheduleType(ScheduleType.DUTY, setOf(date), 1000)
        val originalDuty = repository.allSchedulesOnce().first { it.type == ScheduleType.DUTY }

        val localAttendance = repository.checkIn(
            YearMonth.of(2026, 10),
            Instant.parse("2026-10-21T02:05:00Z"),
            ZoneId.of("Asia/Shanghai"),
        )
        repository.checkIn(
            YearMonth.of(2026, 12),
            Instant.parse("2026-12-20T01:00:00Z"),
            ZoneId.of("Asia/Shanghai"),
        )

        val backupDutyTime = 1797912660000L
        val parsed = ParsedBackup(
            schemaVersion = 1,
            exportedAt = "2026-12-30T20:00:00+08:00",
            schedules = listOf(
                ScheduleItem(0, date, ScheduleType.DUTY, "来自备份", 0, 0),
                ScheduleItem(0, date, ScheduleType.REST, null, 0, 0),
                ScheduleItem(0, LocalDate.of(2027, 1, 2), ScheduleType.DUTY, null, 0, 0),
            ),
            attendances = listOf(
                AttendanceRecord(0, YearMonth.of(2026, 12), LocalDate.of(2026, 12, 22), backupDutyTime, null, 0, 0),
                AttendanceRecord(0, YearMonth.of(2026, 11), LocalDate.of(2026, 11, 20), 1796000000000L, null, 0, 0),
            ),
        )
        val summary = repository.importBackup(parsed, 5000)
        assertEquals(3, summary.scheduleCount)
        assertEquals(2, summary.attendanceCount)

        val all = repository.allSchedulesOnce()
        // Week duty was not in the backup and must remain.
        assertNotNull(all.firstOrNull { it.date == date && it.type == ScheduleType.WEEK_DUTY })
        val mergedDuty = all.first { it.date == date && it.type == ScheduleType.DUTY }
        assertEquals(originalDuty.id, mergedDuty.id)
        assertEquals("来自备份", mergedDuty.note)
        assertEquals(1, all.count { it.date == date && it.type == ScheduleType.DUTY })
        assertNotNull(all.firstOrNull { it.date == date && it.type == ScheduleType.REST })
        assertEquals(4, all.size)

        val attendance = repository.allAttendancesOnce()
        assertEquals(3, attendance.size)
        assertEquals(backupDutyTime, attendance.first { it.month == YearMonth.of(2026, 12) }.checkedInAt)
        assertNotNull(attendance.firstOrNull { it.month == YearMonth.of(2026, 10) })
        assertEquals(localAttendance.checkedInAt, attendance.first { it.month == YearMonth.of(2026, 10) }.checkedInAt)
    }

    @Test
    fun clearAllRemovesBothTables() = runBlocking {
        repository.applyScheduleType(ScheduleType.DUTY, setOf(LocalDate.of(2026, 12, 22)), 1)
        repository.checkIn(YearMonth.of(2026, 12), Instant.parse("2026-12-22T04:11:00Z"), ZoneId.of("Asia/Shanghai"))
        repository.clearAllData()
        assertTrue(repository.allSchedulesOnce().isEmpty())
        assertTrue(repository.allAttendancesOnce().isEmpty())
    }
}
