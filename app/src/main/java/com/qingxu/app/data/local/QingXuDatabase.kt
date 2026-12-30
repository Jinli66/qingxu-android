package com.qingxu.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ScheduleEntity::class, AttendanceEntity::class, DayNoteEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class QingXuDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun dayNoteDao(): DayNoteDao

    companion object {
        const val DATABASE_NAME = "qingxu.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS day_notes (" +
                        "epochDay INTEGER NOT NULL, text TEXT NOT NULL, updatedAt INTEGER NOT NULL, " +
                        "PRIMARY KEY(epochDay))",
                )
            }
        }

        fun create(context: Context): QingXuDatabase =
            Room.databaseBuilder(context, QingXuDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
