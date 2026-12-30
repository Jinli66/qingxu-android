package com.qingxu.app.domain

import com.qingxu.app.AppInfo
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeParseException

const val BACKUP_SCHEMA_VERSION = 1

class BackupFormatException(message: String) : IllegalArgumentException(message)

@Serializable
data class BackupFile(
    val schemaVersion: Int,
    val appVersion: String = "",
    val exportedAt: String = "",
    val schedules: List<BackupSchedule> = emptyList(),
    val attendances: List<BackupAttendance> = emptyList(),
    val dayNotes: List<BackupDayNote> = emptyList(),
)

@Serializable
data class BackupSchedule(
    val date: String,
    val type: String,
    val note: String? = null,
)

@Serializable
data class BackupAttendance(
    val month: String,
    val checkInDate: String,
    val checkedInAtEpochMillis: Long,
    val checkedInAtIso: String = "",
    val timeZone: String = "",
    val note: String? = null,
)

@Serializable
data class BackupDayNote(
    val date: String,
    val text: String,
)

data class ParsedBackup(
    val schemaVersion: Int,
    val exportedAt: String,
    val schedules: List<ScheduleItem>,
    val attendances: List<AttendanceRecord>,
    val dayNotes: List<DayNote> = emptyList(),
)

object BackupCodec {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(
        schedules: List<ScheduleItem>,
        attendances: List<AttendanceRecord>,
        exportedAt: Instant,
        zone: ZoneId,
        dayNotes: List<DayNote> = emptyList(),
    ): String {
        val file = BackupFile(
            schemaVersion = BACKUP_SCHEMA_VERSION,
            appVersion = AppInfo.VERSION,
            exportedAt = exportedAt.atZone(zone).toOffsetDateTime().toString(),
            schedules = schedules.sortedWith(compareBy({ it.date }, { it.type.ordinal })).map {
                BackupSchedule(
                    date = it.date.toString(),
                    type = it.type.wire,
                    note = it.note,
                )
            },
            attendances = attendances.sortedByDescending { it.month }.map {
                BackupAttendance(
                    month = it.month.toString(),
                    checkInDate = it.checkInDate.toString(),
                    checkedInAtEpochMillis = it.checkedInAt,
                    checkedInAtIso = Instant.ofEpochMilli(it.checkedInAt).atZone(zone).toOffsetDateTime().toString(),
                    timeZone = zone.id,
                    note = it.note,
                )
            },
            dayNotes = dayNotes.sortedBy { it.date }.map {
                BackupDayNote(date = it.date.toString(), text = it.text)
            },
        )
        return json.encodeToString(file)
    }

    fun decode(text: String): ParsedBackup {
        if (text.isBlank()) throw BackupFormatException("备份文件为空")
        val file = try {
            json.decodeFromString<BackupFile>(text)
        } catch (_: Exception) {
            throw BackupFormatException("不是有效的轻序 JSON 备份")
        }
        when {
            file.schemaVersion == BACKUP_SCHEMA_VERSION -> Unit
            file.schemaVersion > BACKUP_SCHEMA_VERSION ->
                throw BackupFormatException("备份版本较新，请升级应用后再导入")
            else -> throw BackupFormatException("不支持的备份版本：${file.schemaVersion}")
        }

        // Duplicate schedules (same date + type) and attendances (same month) use last-one-wins.
        val schedules = LinkedHashMap<Pair<LocalDate, ScheduleType>, ScheduleItem>()
        file.schedules.forEachIndexed { index, item ->
            val row = index + 1
            val date = try {
                LocalDate.parse(item.date)
            } catch (_: DateTimeParseException) {
                throw BackupFormatException("第 $row 条排班日期无效")
            }
            val type = ScheduleType.fromWire(item.type)
                ?: throw BackupFormatException("第 $row 条排班类型无效")
            schedules[date to type] = ScheduleItem(
                id = 0L,
                date = date,
                type = type,
                note = item.note?.takeIf { it.isNotBlank() },
            )
        }

        val attendances = LinkedHashMap<YearMonth, AttendanceRecord>()
        file.attendances.forEachIndexed { index, item ->
            val row = index + 1
            val month = try {
                YearMonth.parse(item.month)
            } catch (_: DateTimeParseException) {
                throw BackupFormatException("第 $row 条打卡记录的月份无效")
            }
            val date = try {
                LocalDate.parse(item.checkInDate)
            } catch (_: DateTimeParseException) {
                throw BackupFormatException("第 $row 条打卡记录的日期无效")
            }
            if (item.checkedInAtEpochMillis <= 0L) {
                throw BackupFormatException("第 $row 条打卡时间无效")
            }
            attendances[month] = AttendanceRecord(
                id = 0L,
                month = month,
                checkInDate = date,
                checkedInAt = item.checkedInAtEpochMillis,
                note = item.note?.takeIf { it.isNotBlank() },
            )
        }

        val dayNotes = LinkedHashMap<LocalDate, DayNote>()
        file.dayNotes.forEachIndexed { index, item ->
            val row = index + 1
            val date = try {
                LocalDate.parse(item.date)
            } catch (_: DateTimeParseException) {
                throw BackupFormatException("第 $row 条日程日期无效")
            }
            if (item.text.isNotBlank()) {
                dayNotes[date] = DayNote(date = date, text = item.text)
            }
        }

        return ParsedBackup(
            schemaVersion = file.schemaVersion,
            exportedAt = file.exportedAt,
            schedules = schedules.values.sortedWith(compareBy({ it.date }, { it.type.ordinal })),
            attendances = attendances.values.sortedByDescending { it.month },
            dayNotes = dayNotes.values.sortedBy { it.date },
        )
    }
}
