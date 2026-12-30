package com.qingxu.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.qingxu.app.data.BackgroundRepository
import com.qingxu.app.data.QingXuRepository
import com.qingxu.app.data.SettingsStore
import com.qingxu.app.domain.BackgroundTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

class QingXuWidgetUpdater(
    private val context: Context,
    private val repository: QingXuRepository,
    private val settingsStore: SettingsStore,
    private val backgroundRepository: BackgroundRepository,
) {
    suspend fun updateAll() {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, QingXuWidgetProvider::class.java))
        updateIds(ids)
    }

    suspend fun updateWidget(widgetId: Int) = updateIds(intArrayOf(widgetId))

    suspend fun updateIds(ids: IntArray) {
        if (ids.isEmpty()) return
        val schedules = repository.allSchedulesOnce()
        val notedDates = repository.allDayNotesOnce().map { it.date }.toSet()
        val settings = settingsStore.settings.first()
        val background = if (settings.widgetBackground.present) {
            backgroundRepository.loadScaledBitmap(
                backgroundRepository.appliedFile(BackgroundTarget.WIDGET),
                maxEdge = 720,
            )
        } else {
            null
        }
        val manager = AppWidgetManager.getInstance(context)
        val today = LocalDate.now()
        withContext(Dispatchers.Default) {
            ids.forEach { widgetId ->
                val options = manager.getAppWidgetOptions(widgetId)
                val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
                val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
                val views = WidgetRenderer.build(
                    context = context,
                    widgetId = widgetId,
                    widthDp = width.coerceAtLeast(110),
                    heightDp = height.coerceAtLeast(110),
                    schedules = schedules,
                    notedDates = notedDates,
                    settings = settings,
                    backgroundBitmap = background,
                    today = today,
                )
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
