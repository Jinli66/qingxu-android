package com.qingxu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query(
        """
        SELECT * FROM schedules
        ORDER BY epochDay,
            CASE type WHEN 'DUTY' THEN 0 WHEN 'WEEK_DUTY' THEN 1 WHEN 'REST' THEN 2 ELSE 99 END
        """,
    )
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Query(
        """
        SELECT * FROM schedules
        ORDER BY epochDay,
            CASE type WHEN 'DUTY' THEN 0 WHEN 'WEEK_DUTY' THEN 1 WHEN 'REST' THEN 2 ELSE 99 END
        """,
    )
    suspend fun getAll(): List<ScheduleEntity>

    @Query("SELECT * FROM schedules WHERE epochDay = :epochDay AND type = :type LIMIT 1")
    suspend fun find(epochDay: Long, type: String): ScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ScheduleEntity): Long

    @Query("UPDATE schedules SET note = :note, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateNote(id: Long, note: String?, updatedAt: Long): Int

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM schedules WHERE epochDay = :epochDay AND type = :type")
    suspend fun delete(epochDay: Long, type: String): Int

    @Query("DELETE FROM schedules WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay")
    suspend fun deleteMonth(startEpochDay: Long, endEpochDay: Long): Int

    @Query("DELETE FROM schedules")
    suspend fun clear(): Int
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY monthKey DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY monthKey DESC")
    suspend fun getAll(): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE monthKey = :monthKey LIMIT 1")
    suspend fun findByMonth(monthKey: String): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AttendanceEntity): Long

    @Query(
        """
        UPDATE attendance
        SET checkInEpochDay = :checkInEpochDay, checkedInAt = :checkedInAt,
            note = :note, updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun update(
        id: Long,
        checkInEpochDay: Long,
        checkedInAt: Long,
        note: String?,
        updatedAt: Long,
    ): Int

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM attendance")
    suspend fun clear(): Int
}

@Dao
interface DayNoteDao {
    @Query("SELECT * FROM day_notes ORDER BY epochDay")
    fun observeAll(): Flow<List<DayNoteEntity>>

    @Query("SELECT * FROM day_notes ORDER BY epochDay")
    suspend fun getAll(): List<DayNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DayNoteEntity)

    @Query("DELETE FROM day_notes WHERE epochDay = :epochDay")
    suspend fun deleteByDate(epochDay: Long): Int

    @Query("DELETE FROM day_notes")
    suspend fun clear(): Int
}
