package com.qingxu.app.data

import androidx.room.withTransaction
import com.qingxu.app.data.local.AttendanceEntity
import com.qingxu.app.data.local.DayNoteEntity
import com.qingxu.app.data.local.QingXuDatabase
import com.qingxu.app.data.local.ScheduleEntity
import com.qingxu.app.domain.AttendanceRecord
import com.qingxu.app.domain.BackupCounts
import com.qingxu.app.domain.BackupFormatException
import com.qingxu.app.domain.DayNote
import com.qingxu.app.domain.ImportSummary
import com.qingxu.app.domain.ParsedBackup
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class QingXuRepository(private val database: QingXuDatabase) {
    private val scheduleDao = database.scheduleDao()
    private val attendanceDao = database.attendanceDao()
    private val dayNoteDao = database.dayNoteDao()

    val schedules: Flow<List<ScheduleItem>> = scheduleDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    val attendances: Flow<List<AttendanceRecord>> = attendanceDao.observeAll().map { rows -> rows.map { it.toDomain() } }
    val dayNotes: Flow<List<DayNote>> = dayNoteDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun allSchedulesOnce(): List<ScheduleItem> = scheduleDao.getAll().map { it.toDomain() }

    suspend fun allAttendancesOnce(): List<AttendanceRecord> = attendanceDao.getAll().map { it.toDomain() }

    suspend fun allDayNotesOnce(): List<DayNote> = dayNoteDao.getAll().map { it.toDomain() }

    suspend fun saveDayNote(date: LocalDate, text: String, nowMillis: Long = System.currentTimeMillis()): DayNote? {
        val cleaned = text.trim().take(500)
        if (cleaned.isEmpty()) {
            dayNoteDao.deleteByDate(date.toEpochDay())
            return null
        }
        val entity = DayNoteEntity(epochDay = date.toEpochDay(), text = cleaned, updatedAt = nowMillis)
        dayNoteDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun clearDayNote(date: LocalDate): Int = dayNoteDao.deleteByDate(date.toEpochDay())

    /**
     * Adds [type] to each selected date. It never removes or rewrites another type on the same day.
     * Returns the number of newly inserted rows.
     */
    suspend fun applyScheduleType(
        type: ScheduleType,
        dates: Set<LocalDate>,
        nowMillis: Long = System.currentTimeMillis(),
    ): Int {
        if (dates.isEmpty()) return 0
        return database.withTransaction {
            var inserted = 0
            dates.sorted().forEach { date ->
                val existing = scheduleDao.find(date.toEpochDay(), type.wire)
                if (existing == null) {
                    scheduleDao.insert(
                        ScheduleEntity(
                            epochDay = date.toEpochDay(),
                            type = type.wire,
                            note = null,
                            createdAt = nowMillis,
                            updatedAt = nowMillis,
                        ),
                    )
                    inserted++
                }
            }
            inserted
        }
    }

    suspend fun deleteSchedule(id: Long): Int = scheduleDao.deleteById(id)

    suspend fun removeScheduleType(type: ScheduleType, dates: Set<LocalDate>): Int =
        database.withTransaction {
            dates.sumOf { date -> scheduleDao.delete(date.toEpochDay(), type.wire) }
        }

    /**
     * Saves every type's pending editor changes in one transaction.
     * [changes] maps each type to (current selection, saved baseline at editor open).
     */
    suspend fun applyScheduleDraft(
        changes: Map<ScheduleType, Pair<Set<LocalDate>, Set<LocalDate>>>,
        nowMillis: Long = System.currentTimeMillis(),
    ): Int = database.withTransaction {
        var changed = 0
        changes.forEach { (type, value) ->
            val (selected, baseline) = value
            (selected - baseline).sorted().forEach { date ->
                val existing = scheduleDao.find(date.toEpochDay(), type.wire)
                if (existing == null) {
                    scheduleDao.insert(
                        ScheduleEntity(
                            epochDay = date.toEpochDay(),
                            type = type.wire,
                            note = null,
                            createdAt = nowMillis,
                            updatedAt = nowMillis,
                        ),
                    )
                    changed++
                }
            }
            (baseline - selected).forEach { date ->
                changed += scheduleDao.delete(date.toEpochDay(), type.wire)
            }
        }
        changed
    }

    /** Removes every schedule type (duty, week duty, rest) inside [month]. */
    suspend fun clearMonthSchedules(month: YearMonth): Int = database.withTransaction {
        scheduleDao.deleteMonth(
            month.atDay(1).toEpochDay(),
            month.atEndOfMonth().toEpochDay(),
        )
    }

    suspend fun checkIn(
        month: YearMonth,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): AttendanceRecord = database.withTransaction {
        val key = month.toString()
        val existing = attendanceDao.findByMonth(key)
        if (existing != null) return@withTransaction existing.toDomain()
        val timestamp = now.toEpochMilli()
        val localDate = now.atZone(zone).toLocalDate()
        val entity = AttendanceEntity(
            monthKey = key,
            checkInEpochDay = localDate.toEpochDay(),
            checkedInAt = timestamp,
            note = null,
            createdAt = timestamp,
            updatedAt = timestamp,
        )
        val id = attendanceDao.insert(entity)
        entity.copy(id = id).toDomain()
    }

    suspend fun deleteAttendance(id: Long): Int = attendanceDao.deleteById(id)

    suspend fun counts(): BackupCounts = BackupCounts(
        scheduleCount = allSchedulesOnce().size,
        attendanceCount = allAttendancesOnce().size,
    )

    /**
     * Merge import in a single transaction. Same date+type and same attendance month are replaced;
     * unrelated local records are preserved. A failure rolls the entire import back.
     */
    suspend fun importBackup(parsed: ParsedBackup, nowMillis: Long = System.currentTimeMillis()): ImportSummary =
        database.withTransaction {
            parsed.schedules.forEach { item ->
                val existing = scheduleDao.find(item.date.toEpochDay(), item.type.wire)
                if (existing == null) {
                    scheduleDao.insert(
                        ScheduleEntity(
                            epochDay = item.date.toEpochDay(),
                            type = item.type.wire,
                            note = item.note,
                            createdAt = nowMillis,
                            updatedAt = nowMillis,
                        ),
                    )
                } else {
                    scheduleDao.updateNote(existing.id, item.note, nowMillis)
                }
            }
            parsed.attendances.forEach { item ->
                val existing = attendanceDao.findByMonth(item.month.toString())
                if (existing == null) {
                    attendanceDao.insert(
                        AttendanceEntity(
                            monthKey = item.month.toString(),
                            checkInEpochDay = item.checkInDate.toEpochDay(),
                            checkedInAt = item.checkedInAt,
                            note = item.note,
                            createdAt = item.checkedInAt,
                            updatedAt = nowMillis,
                        ),
                    )
                } else {
                    attendanceDao.update(
                        id = existing.id,
                        checkInEpochDay = item.checkInDate.toEpochDay(),
                        checkedInAt = item.checkedInAt,
                        note = item.note,
                        updatedAt = nowMillis,
                    )
                }
            }
            parsed.dayNotes.forEach { item ->
                dayNoteDao.upsert(
                    DayNoteEntity(
                        epochDay = item.date.toEpochDay(),
                        text = item.text.trim().take(500),
                        updatedAt = nowMillis,
                    ),
                )
            }
            ImportSummary(
                scheduleCount = parsed.schedules.size,
                attendanceCount = parsed.attendances.size,
            )
        }

    suspend fun clearAllData() {
        database.withTransaction {
            scheduleDao.clear()
            attendanceDao.clear()
            dayNoteDao.clear()
        }
    }
}

fun ScheduleEntity.toDomain(): ScheduleItem {
    val parsedType = ScheduleType.fromWire(this.type)
        ?: throw BackupFormatException("数据库中存在未知排班类型")
    return ScheduleItem(
        id = id,
        date = LocalDate.ofEpochDay(epochDay),
        type = parsedType,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun AttendanceEntity.toDomain(): AttendanceRecord = AttendanceRecord(
    id = id,
    month = YearMonth.parse(monthKey),
    checkInDate = LocalDate.ofEpochDay(checkInEpochDay),
    checkedInAt = checkedInAt,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun DayNoteEntity.toDomain(): DayNote = DayNote(
    date = LocalDate.ofEpochDay(epochDay),
    text = text,
    updatedAt = updatedAt,
)
