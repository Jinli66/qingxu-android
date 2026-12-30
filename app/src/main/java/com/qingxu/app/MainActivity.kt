package com.qingxu.app

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.qingxu.app.ui.MainViewModel
import com.qingxu.app.ui.QingXuApp
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleWidgetIntent(intent)
        setContent {
            QingXuApp(viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
    }

    private fun handleWidgetIntent(intent: Intent?) {
        if (intent == null) return
        val epochDay = intent.getLongExtra(EXTRA_OPEN_EPOCH_DAY, Long.MIN_VALUE)
        if (epochDay == Long.MIN_VALUE) return
        val date = runCatching { LocalDate.ofEpochDay(epochDay) }.getOrNull() ?: return
        val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        viewModel.openFromWidget(date, widgetId)
        intent.removeExtra(EXTRA_OPEN_EPOCH_DAY)
        intent.removeExtra(EXTRA_WIDGET_ID)
    }

    companion object {
        const val EXTRA_WIDGET_ID = "widget_id"
        const val EXTRA_OPEN_EPOCH_DAY = "open_epoch_day"
    }
}
