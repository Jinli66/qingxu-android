package com.qingxu.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.widget.QingXuWidgetProvider
import com.qingxu.app.widget.WidgetRenderer
import com.qingxu.app.widget.WidgetSizeClass
import com.qingxu.app.widget.WidgetStateStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class WidgetInstrumentedTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun providerIsRegisteredAsResizableHomeWidgetWithoutPolling() {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, QingXuWidgetProvider::class.java)
        val info = manager.installedProviders.firstOrNull { it.provider == component }
        assertNotNull("QingXu widget provider must appear in installedProviders", info)
        requireNotNull(info)
        assertTrue(info.resizeMode and android.appwidget.AppWidgetProviderInfo.RESIZE_HORIZONTAL != 0)
        assertTrue(info.resizeMode and android.appwidget.AppWidgetProviderInfo.RESIZE_VERTICAL != 0)
        assertEquals(0, info.updatePeriodMillis)
        assertTrue(info.minWidth >= 110)
        assertTrue(info.minHeight >= 110)
        assertEquals("泰提斯·轻序", context.applicationInfo.loadLabel(context.packageManager).toString())
    }

    @Test
    fun rendererBuildsAllThreeSizesWithoutMissingViewIds() {
        val today = LocalDate.of(2026, 12, 30)
        val schedules = listOf(
            ScheduleItem(1, LocalDate.of(2026, 12, 30), ScheduleType.DUTY),
            ScheduleItem(2, LocalDate.of(2026, 12, 30), ScheduleType.REST),
            ScheduleItem(3, LocalDate.of(2027, 1, 2), ScheduleType.DUTY),
        )
        val settings = AppSettings()
        assertNotNull(
            WidgetRenderer.build(context, 501, 120, 120, schedules, settings, null, today),
        )
        assertNotNull(
            WidgetRenderer.build(context, 502, 260, 120, schedules, settings, null, today),
        )
        val full = WidgetRenderer.build(context, 503, 280, 300, schedules, settings, null, today)
        assertNotNull(full)
        // A tall 4x4 (including Xiaomi's large widget cell) uses the compact-rows layout.
        assertNotNull(WidgetRenderer.build(context, 504, 330, 440, schedules, settings, null, today))
        // Verify generated 4x4/4x2/2x2 child ids resolve in the packaged resources.
        val resources = context.resources
        val names = listOf(
            "widget_root", "widget_bg_image", "widget_month", "widget_prev", "widget_next",
            "widget_today", "widget_detail", "widget_cell_0", "widget_cell_41",
            "widget_date_0", "widget_date_41", "widget_duty_0", "widget_week_0",
            "widget_rest_41", "widget_row_0", "widget_row_5", "widget_title",
            "widget_today_status", "widget_next_status", "widget_upcoming_1",
            "widget_upcoming_2", "widget_small_title", "widget_small_today",
            "widget_small_next", "widget_holiday_0", "widget_holiday_41",
            "widget_markers_0", "widget_band_0", "widget_band_41", "widget_star_0",
            "widget_star_41", "widget_dates_module", "widget_footer",
            "widget_legend", "widget_legend_dot_duty", "widget_legend_text_rest",
        )
        names.forEach { name ->
            assertTrue("Missing resource id $name", resources.getIdentifier(name, "id", context.packageName) != 0)
        }
        assertEquals(WidgetSizeClass.SMALL_2X2, WidgetRenderer.classify(120, 120))
        assertEquals(WidgetSizeClass.MEDIUM_4X2, WidgetRenderer.classify(260, 120))
        assertEquals(WidgetSizeClass.FULL_4X4, WidgetRenderer.classify(280, 300))
    }

    @Test
    fun widgetStateIsIndependentPerWidgetIdAndSupportsMonthNavigation() {
        val today = LocalDate.of(2026, 12, 30)
        WidgetStateStore.remove(context, 801)
        WidgetStateStore.remove(context, 802)

        // First widget navigates to next month; second keeps following today.
        WidgetStateStore.navigate(context, 801, 1, today)
        val a = WidgetStateStore.resolve(context, 801, today)
        val b = WidgetStateStore.resolve(context, 802, today)
        assertEquals(YearMonth.of(2027, 1), a.month)
        assertEquals(LocalDate.of(2027, 1, 30), a.selected)
        assertEquals(YearMonth.of(2026, 12), b.month)
        assertEquals(today, b.selected)

        // A following widget rolls over to a new day/month, while the manually browsed one stays.
        val nextDay = LocalDate.of(2027, 1, 1)
        assertEquals(nextDay, WidgetStateStore.resolve(context, 802, nextDay).selected)
        assertEquals(YearMonth.of(2027, 1), WidgetStateStore.resolve(context, 801, nextDay).month)

        WidgetStateStore.goToday(context, 801, nextDay)
        assertEquals(YearMonth.of(2027, 1), WidgetStateStore.resolve(context, 801, nextDay).month)
        assertTrue(WidgetStateStore.resolve(context, 801, nextDay).followToday)

        WidgetStateStore.remove(context, 801)
        WidgetStateStore.remove(context, 802)
    }
}
