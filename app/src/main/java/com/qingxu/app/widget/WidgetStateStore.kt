package com.qingxu.app.widget

import android.content.Context
import java.time.LocalDate
import java.time.YearMonth

data class WidgetInstanceState(
    val month: YearMonth,
    val selected: LocalDate,
    val followToday: Boolean,
)

/**
 * Per-widget-instance view state. Each widget id has an independent month and selected date.
 * Schedule and attendance data itself always comes from the shared Room database.
 */
object WidgetStateStore {
    private const val PREFS = "qingxu_widget_state"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(widgetId: Int) = "state_$widgetId"

    private fun default(today: LocalDate) = WidgetInstanceState(
        month = YearMonth.from(today),
        selected = today,
        followToday = true,
    )

    private fun read(context: Context, widgetId: Int): WidgetInstanceState? {
        val raw = prefs(context).getString(key(widgetId), null) ?: return null
        return runCatching {
            val parts = raw.split('|')
            WidgetInstanceState(
                month = YearMonth.parse(parts[0]),
                selected = LocalDate.ofEpochDay(parts[1].toLong()),
                followToday = parts[2].toBoolean(),
            )
        }.getOrNull()
    }

    private fun write(context: Context, widgetId: Int, state: WidgetInstanceState) {
        prefs(context).edit().putString(
            key(widgetId),
            "${state.month}|${state.selected.toEpochDay()}|${state.followToday}",
        ).apply()
    }

    fun resolve(context: Context, widgetId: Int, today: LocalDate): WidgetInstanceState {
        val stored = read(context, widgetId)
        return if (stored == null || stored.followToday) default(today) else stored
    }

    fun navigate(context: Context, widgetId: Int, deltaMonths: Long, today: LocalDate) {
        val current = resolve(context, widgetId, today)
        val month = current.month.plusMonths(deltaMonths)
        val selected = month.atDay(minOf(current.selected.dayOfMonth, month.lengthOfMonth()))
        val follow = month == YearMonth.from(today) && selected == today
        write(context, widgetId, WidgetInstanceState(month, selected, follow))
    }

    fun goToday(context: Context, widgetId: Int, today: LocalDate) {
        write(context, widgetId, default(today))
    }

    fun selectDate(context: Context, widgetId: Int, date: LocalDate, today: LocalDate) {
        write(
            context,
            widgetId,
            WidgetInstanceState(
                month = YearMonth.from(date),
                selected = date,
                followToday = date == today,
            ),
        )
    }

    fun remove(context: Context, widgetId: Int) {
        prefs(context).edit().remove(key(widgetId)).apply()
    }
}
