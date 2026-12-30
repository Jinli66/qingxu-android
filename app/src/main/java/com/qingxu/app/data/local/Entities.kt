package com.qingxu.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "schedules",
    indices = [Index(value = ["epochDay", "type"], unique = true)],
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val epochDay: Long,
    val type: String,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["monthKey"], unique = true)],
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val monthKey: String,
    val checkInEpochDay: Long,
    val checkedInAt: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "day_notes")
data class DayNoteEntity(
    @PrimaryKey val epochDay: Long,
    val text: String,
    val updatedAt: Long,
)
