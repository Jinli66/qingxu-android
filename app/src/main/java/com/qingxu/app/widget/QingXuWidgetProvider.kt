package com.qingxu.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.qingxu.app.QingXuApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class QingXuWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        launchUpdate(context) { updateIds(appWidgetIds) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        launchUpdate(context) { updateWidget(appWidgetId) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { WidgetStateStore.remove(context, it) }
    }

    override fun onEnabled(context: Context) {
        launchUpdate(context) { updateAll() }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val today = LocalDate.now()
        when (val action = intent.action) {
            ACTION_PREV, ACTION_NEXT -> {
                val id = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    WidgetStateStore.navigate(context, id, if (action == ACTION_NEXT) 1 else -1, today)
                    launchUpdate(context) { updateWidget(id) }
                }
            }

            ACTION_TODAY -> {
                val id = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    WidgetStateStore.goToday(context, id, today)
                    launchUpdate(context) { updateWidget(id) }
                }
            }

            ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> launchUpdate(context) { updateAll() }
        }
    }

    private fun launchUpdate(context: Context, block: suspend QingXuWidgetUpdater.() -> Unit) {
        val app = context.applicationContext as? QingXuApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                app.container.widgetUpdater.block()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_WIDGET_ID = "widget_id"
        const val ACTION_PREV = "com.qingxu.app.widget.ACTION_PREV"
        const val ACTION_NEXT = "com.qingxu.app.widget.ACTION_NEXT"
        const val ACTION_TODAY = "com.qingxu.app.widget.ACTION_TODAY"
        const val ACTION_REFRESH = "com.qingxu.app.widget.ACTION_REFRESH"
    }
}
