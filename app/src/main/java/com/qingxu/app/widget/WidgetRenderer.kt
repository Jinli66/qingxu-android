package com.qingxu.app.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.qingxu.app.MainActivity
import com.qingxu.app.R
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ScheduleItem
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.buildMonthGrid
import com.qingxu.app.domain.daysUntil
import com.qingxu.app.domain.monthTitle
import com.qingxu.app.domain.nextDutyDate
import com.qingxu.app.domain.relativeDayLabel
import com.qingxu.app.domain.scheduleTypesForDate
import com.qingxu.app.domain.typesByDate
import com.qingxu.app.domain.upcomingDays
import com.qingxu.app.domain.weekdayLabel
import com.qingxu.app.domain.weekdayLabels
import com.qingxu.app.util.HolidayCalendar
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.max

enum class WidgetSizeClass { SMALL_2X2, MEDIUM_4X2, FULL_4X4 }

data class WidgetPalette(
    val surface: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val primary: Int,
    val outside: Int,
    val onSelected: Int = 0xFFFFFFFF.toInt(),
)

object WidgetRenderer {
    fun classify(widthDp: Int, heightDp: Int): WidgetSizeClass = when {
        widthDp < 180 && heightDp < 180 -> WidgetSizeClass.SMALL_2X2
        heightDp < 220 -> WidgetSizeClass.MEDIUM_4X2
        else -> WidgetSizeClass.FULL_4X4
    }

    fun build(
        context: Context,
        widgetId: Int,
        widthDp: Int,
        heightDp: Int,
        schedules: List<ScheduleItem>,
        settings: AppSettings,
        backgroundBitmap: Bitmap?,
        today: LocalDate = LocalDate.now(),
        notedDates: Set<LocalDate> = emptySet(),
    ): RemoteViews {
        val sizeClass = classify(widthDp, heightDp)
        val layout = when (sizeClass) {
            WidgetSizeClass.SMALL_2X2 -> R.layout.widget_calendar_2x2
            WidgetSizeClass.MEDIUM_4X2 -> R.layout.widget_calendar_4x2
            WidgetSizeClass.FULL_4X4 ->
                if (heightDp >= 380) R.layout.widget_calendar_4x4_tall else R.layout.widget_calendar_4x4
        }
        val views = RemoteViews(context.packageName, layout)
        // The widget deliberately does not follow the in-app theme override; it follows system night mode.
        val palette = paletteFor(context)
        val night = palette.surface == DARK_SURFACE

        views.setInt(
            R.id.widget_root,
            "setBackgroundResource",
            if (night) R.drawable.widget_bg_panel_dark else R.drawable.widget_bg_panel_light,
        )

        if (backgroundBitmap != null && settings.widgetBackground.present && settings.widgetBackground.imageAlpha > 0f) {
            val prepared = prepareWidgetBackground(
                source = backgroundBitmap,
                widthDp = widthDp,
                heightDp = heightDp,
                cropMode = settings.widgetBackground.cropMode,
            )
            views.setImageViewBitmap(R.id.widget_bg_image, prepared)
            views.setViewVisibility(R.id.widget_bg_image, View.VISIBLE)
            views.setFloat(R.id.widget_bg_image, "setAlpha", settings.widgetBackground.imageAlpha)
        } else {
            views.setViewVisibility(R.id.widget_bg_image, View.GONE)
        }

        when (sizeClass) {
            WidgetSizeClass.FULL_4X4 -> bindFull(views, context, widgetId, schedules, notedDates, settings, palette, today)
            WidgetSizeClass.MEDIUM_4X2 -> bindMedium(views, context, widgetId, schedules, palette, today)
            WidgetSizeClass.SMALL_2X2 -> bindSmall(views, context, widgetId, schedules, palette, today)
        }
        return views
    }

    private const val DARK_SURFACE = 0xFF101B31.toInt()

    private fun paletteFor(context: Context): WidgetPalette {
        val systemNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val night = systemNight
        return if (night) {
            WidgetPalette(
                surface = DARK_SURFACE,
                textPrimary = 0xFFF8FAFC.toInt(),
                textSecondary = 0xFFCBD5E1.toInt(),
                primary = 0xFF60A5FA.toInt(),
                outside = 0xFF64748B.toInt(),
            )
        } else {
            WidgetPalette(
                surface = 0xFFFFFFFF.toInt(),
                textPrimary = 0xFF0F172A.toInt(),
                textSecondary = 0xFF64748B.toInt(),
                primary = 0xFF2563EB.toInt(),
                outside = 0xFFA0AABA.toInt(),
            )
        }
    }

    private fun bindFull(
        views: RemoteViews,
        context: Context,
        widgetId: Int,
        schedules: List<ScheduleItem>,
        notedDates: Set<LocalDate>,
        settings: AppSettings,
        palette: WidgetPalette,
        today: LocalDate,
    ) {
        val state = WidgetStateStore.resolve(context, widgetId, today)
        val byDate = typesByDate(schedules)
        val grid = buildMonthGrid(state.month, settings.weekStart, settings.showOutsideMonth)
        val rows = max(1, (grid.size + 6) / 7)

        views.setTextViewText(R.id.widget_month, monthTitle(state.month))
        views.setTextColor(R.id.widget_month, palette.textPrimary)
        views.setTextColor(R.id.widget_prev, palette.textSecondary)
        views.setTextColor(R.id.widget_next, palette.textSecondary)
        views.setTextColor(R.id.widget_today, palette.primary)
        views.setTextColor(R.id.widget_detail, palette.textPrimary)
        views.setInt(
            R.id.widget_dates_module,
            "setBackgroundResource",
            if (palette.surface == DARK_SURFACE) {
                R.drawable.widget_dates_module_dark
            } else {
                R.drawable.widget_dates_module_light
            },
        )

        views.setOnClickPendingIntent(
            R.id.widget_prev,
            WidgetIntents.monthAction(context, widgetId, QingXuWidgetProvider.ACTION_PREV),
        )
        views.setOnClickPendingIntent(
            R.id.widget_next,
            WidgetIntents.monthAction(context, widgetId, QingXuWidgetProvider.ACTION_NEXT),
        )
        views.setOnClickPendingIntent(
            R.id.widget_today,
            WidgetIntents.monthAction(context, widgetId, QingXuWidgetProvider.ACTION_TODAY),
        )
        views.setOnClickPendingIntent(
            R.id.widget_month,
            WidgetIntents.openDate(context, widgetId, today),
        )

        settings.weekStart.weekdayLabels().forEachIndexed { index, label ->
            val id = id(context, "widget_weekday_$index")
            views.setTextViewText(id, label)
            views.setTextColor(id, palette.textSecondary)
        }

        for (row in 0 until 6) {
            val rowId = id(context, "widget_row_$row")
            views.setViewVisibility(rowId, if (row < rows) View.VISIBLE else View.GONE)
        }

        // The widget always highlights today, independent of the date selected inside the app.
        val todayTypes = scheduleTypesForDate(schedules, today)
        val detailText = buildString {
            append("${today.monthValue}月${today.dayOfMonth}日 ")
            append(weekdayLabel(today))
            append(" · ")
            append(if (todayTypes.isEmpty()) "未安排" else todayTypes.joinToString(" / ") { it.label })
        }
        views.setTextViewText(R.id.widget_detail, detailText)
        views.setContentDescription(R.id.widget_footer, detailText)
        views.setOnClickPendingIntent(
            R.id.widget_detail,
            WidgetIntents.openDate(context, widgetId, today),
        )
        views.setOnClickPendingIntent(
            R.id.widget_footer,
            WidgetIntents.openDate(context, widgetId, today),
        )

        val showLegend = settings.markerStyle != MarkerStyle.TEXT
        views.setViewVisibility(R.id.widget_legend, if (showLegend) View.VISIBLE else View.GONE)
        if (showLegend) {
            val legendSymbol = "●"
            ScheduleType.entries.forEach { type ->
                val key = markerKey(type)
                val dotId = id(context, "widget_legend_dot_$key")
                val labelId = id(context, "widget_legend_text_$key")
                views.setTextViewText(dotId, legendSymbol)
                views.setTextColor(dotId, markerColor(type))
                views.setTextColor(labelId, palette.textSecondary)
            }
        }

        for (index in 0 until 42) {
            val cell = grid.getOrNull(index)
            val dateId = id(context, "widget_date_$index")
            val cellId = id(context, "widget_cell_$index")
            val holidayId = id(context, "widget_holiday_$index")
            val markersRowId = id(context, "widget_markers_$index")
            val bandId = id(context, "widget_band_$index")
            val starId = id(context, "widget_star_$index")
            val markerIds = mapOf(
                ScheduleType.DUTY to id(context, "widget_duty_$index"),
                ScheduleType.WEEK_DUTY to id(context, "widget_week_$index"),
                ScheduleType.REST to id(context, "widget_rest_$index"),
            )

            if (cell == null || cell.date == null) {
                views.setTextViewText(dateId, "")
                views.setInt(dateId, "setBackgroundResource", android.R.color.transparent)
                views.setViewVisibility(holidayId, View.INVISIBLE)
                views.setViewVisibility(markersRowId, View.GONE)
                views.setViewVisibility(bandId, View.GONE)
                views.setViewVisibility(starId, View.GONE)
                markerIds.values.forEach { clearMarker(views, it) }
                continue
            }
            val date = cell.date
            val hasNote = date in notedDates
            views.setTextViewText(dateId, if (hasNote) "" else date.dayOfMonth.toString())
            views.setViewVisibility(starId, if (hasNote) View.VISIBLE else View.GONE)
            if (HolidayCalendar.isStatutoryHoliday(date)) {
                views.setViewVisibility(holidayId, View.VISIBLE)
                views.setInt(
                    holidayId,
                    "setBackgroundResource",
                    if (cell.inCurrentMonth) R.drawable.widget_holiday_line else R.drawable.widget_holiday_line_muted,
                )
            } else {
                views.setViewVisibility(holidayId, View.INVISIBLE)
                views.setInt(holidayId, "setBackgroundResource", android.R.color.transparent)
            }
            val isToday = date == today && cell.inCurrentMonth
            val types = if (cell.inCurrentMonth) byDate[date].orEmpty() else emptyList()
            val primaryType = types.firstOrNull()
            val bandText = primaryType != null && settings.markerStyle == MarkerStyle.BAND
            when {
                isToday -> {
                    // Always a solid brand circle so today remains obvious even on a colored band.
                    views.setInt(dateId, "setBackgroundResource", R.drawable.widget_date_selected)
                    views.setTextColor(dateId, palette.onSelected)
                }

                bandText -> {
                    views.setInt(dateId, "setBackgroundResource", android.R.color.transparent)
                    views.setTextColor(
                        dateId,
                        bandTextColor(primaryType!!, night = palette.surface == DARK_SURFACE),
                    )
                }

                else -> {
                    views.setInt(dateId, "setBackgroundResource", android.R.color.transparent)
                    views.setTextColor(
                        dateId,
                        when {
                            !cell.inCurrentMonth -> palette.outside
                            bandText && primaryType != null -> bandTextColor(
                                primaryType,
                                night = palette.surface == DARK_SURFACE,
                            )
                            else -> palette.textPrimary
                        },
                    )
                }
            }
            if (settings.markerStyle == MarkerStyle.BAND) {
                views.setViewVisibility(markersRowId, View.GONE)
                val column = index % 7
                val prevDate = date.minusDays(1)
                val nextDate = date.plusDays(1)
                val prevInMonth = column > 0 && YearMonth.from(prevDate) == state.month
                val nextInMonth = column < 6 && YearMonth.from(nextDate) == state.month
                val prevPrimary = if (prevInMonth) byDate[prevDate].orEmpty().firstOrNull() else null
                val nextPrimary = if (nextInMonth) byDate[nextDate].orEmpty().firstOrNull() else null
                if (cell.inCurrentMonth && primaryType != null) {
                    views.setViewVisibility(bandId, View.VISIBLE)
                    views.setInt(
                        bandId,
                        "setBackgroundResource",
                        bandDrawable(
                            context,
                            primaryType,
                            prev = prevPrimary == primaryType,
                            next = nextPrimary == primaryType,
                            selected = isToday,
                        ),
                    )
                } else {
                    views.setViewVisibility(bandId, View.GONE)
                    views.setInt(bandId, "setBackgroundResource", android.R.color.transparent)
                }
            } else {
                views.setViewVisibility(bandId, View.GONE)
                views.setViewVisibility(markersRowId, View.VISIBLE)
                ScheduleType.entries.forEach { type ->
                    val markerId = markerIds.getValue(type)
                    if (cell.inCurrentMonth && type in types) {
                        views.setViewVisibility(markerId, View.VISIBLE)
                        if (settings.markerStyle == MarkerStyle.DOTS) {
                            views.setTextViewText(markerId, "")
                            views.setInt(markerId, "setBackgroundResource", dotDrawable(type))
                        } else {
                            views.setInt(markerId, "setBackgroundResource", android.R.color.transparent)
                            views.setTextColor(markerId, markerColor(type))
                            views.setTextViewText(markerId, type.shortLabel)
                        }
                    } else {
                        clearMarker(views, markerId)
                    }
                }
            }
            views.setOnClickPendingIntent(cellId, WidgetIntents.openDate(context, widgetId, date))
        }
    }

    private fun bindMedium(
        views: RemoteViews,
        context: Context,
        widgetId: Int,
        schedules: List<ScheduleItem>,
        palette: WidgetPalette,
        today: LocalDate,
    ) {
        val todayTypes = scheduleTypesForDate(schedules, today)
        val nextDuty = nextDutyDate(today, schedules)
        val upcoming = upcomingDays(today.plusDays(1), 2, schedules)

        views.setOnClickPendingIntent(R.id.widget_root, WidgetIntents.openDate(context, widgetId, today))
        applyStaticColors(views, palette, R.id.widget_title, R.id.widget_open)
        views.setTextColor(R.id.widget_open, palette.primary)
        views.setTextViewText(R.id.widget_title, "今天 · ${today.monthValue}月${today.dayOfMonth}日 ${weekdayLabel(today)}")
        views.setTextViewText(
            R.id.widget_today_status,
            if (todayTypes.isEmpty()) "今天 未安排" else "今天 ${todayTypes.joinToString(" · ") { it.label }}",
        )
        views.setTextColor(R.id.widget_today_status, if (todayTypes.isEmpty()) palette.textSecondary else palette.primary)
        views.setTextViewText(R.id.widget_next_status, nextDutyLine(today, nextDuty))
        views.setTextColor(R.id.widget_next_status, palette.textSecondary)

        val ids = listOf(R.id.widget_upcoming_1, R.id.widget_upcoming_2)
        upcoming.forEachIndexed { index, day ->
            val id = ids[index]
            views.setTextViewText(
                id,
                "${relativeDayLabel(today, day.date)} · " +
                    if (day.types.isEmpty()) "未安排" else day.types.joinToString(" · ") { it.label },
            )
            views.setTextColor(id, if (day.types.isEmpty()) palette.textSecondary else palette.textPrimary)
        }
    }

    private fun bindSmall(
        views: RemoteViews,
        context: Context,
        widgetId: Int,
        schedules: List<ScheduleItem>,
        palette: WidgetPalette,
        today: LocalDate,
    ) {
        val todayTypes = scheduleTypesForDate(schedules, today)
        val nextDuty = nextDutyDate(today, schedules)
        views.setOnClickPendingIntent(R.id.widget_root, WidgetIntents.openDate(context, widgetId, today))
        views.setTextViewText(R.id.widget_small_title, "${today.monthValue}月${today.dayOfMonth}日 ${weekdayLabel(today)}")
        views.setTextColor(R.id.widget_small_title, palette.textSecondary)
        views.setTextViewText(
            R.id.widget_small_today,
            if (todayTypes.isEmpty()) "今天 · 未安排" else "今天 · ${todayTypes.joinToString(" ") { it.label }}",
        )
        views.setTextColor(R.id.widget_small_today, if (todayTypes.isEmpty()) palette.textSecondary else palette.primary)
        views.setTextViewText(R.id.widget_small_next, nextDutyLine(today, nextDuty, compact = true))
        views.setTextColor(R.id.widget_small_next, palette.textSecondary)
    }

    private fun applyStaticColors(views: RemoteViews, palette: WidgetPalette, vararg ids: Int) {
        ids.forEach { views.setTextColor(it, palette.textPrimary) }
    }

    private fun nextDutyLine(today: LocalDate, next: LocalDate?, compact: Boolean = false): String {
        if (next == null) return "暂无下一次值班"
        if (next == today) return "下一次值班 · 今天"
        val days = daysUntil(today, next)
        val date = "${next.monthValue}月${next.dayOfMonth}日"
        return if (compact) {
            "下次值班 $date${if (days == 1L) " · 明天" else " · ${days}天后"}"
        } else {
            "下一次值班：$date（${if (days == 1L) "明天" else "${days}天后"}）"
        }
    }

    private fun clearMarker(views: RemoteViews, id: Int) {
        views.setViewVisibility(id, View.GONE)
        views.setTextViewText(id, "")
        views.setInt(id, "setBackgroundResource", android.R.color.transparent)
    }

    private fun markerKey(type: ScheduleType): String = when (type) {
        ScheduleType.DUTY -> "duty"
        ScheduleType.WEEK_DUTY -> "week"
        ScheduleType.REST -> "rest"
    }

    private fun bandTextColor(type: ScheduleType, night: Boolean): Int = if (night) {
        when (type) {
            ScheduleType.DUTY -> 0xFF93C5FD.toInt()
            ScheduleType.WEEK_DUTY -> 0xFFFCD34D.toInt()
            ScheduleType.REST -> 0xFF86EFAC.toInt()
        }
    } else {
        when (type) {
            ScheduleType.DUTY -> 0xFF1D4ED8.toInt()
            ScheduleType.WEEK_DUTY -> 0xFFB45309.toInt()
            ScheduleType.REST -> 0xFF15803D.toInt()
        }
    }

    private fun bandSelectedTextColor(type: ScheduleType, night: Boolean): Int = if (night) {
        when (type) {
            ScheduleType.DUTY -> 0xFFDBEAFE.toInt()
            ScheduleType.WEEK_DUTY -> 0xFFFEF3C7.toInt()
            ScheduleType.REST -> 0xFFDCFCE7.toInt()
        }
    } else {
        when (type) {
            ScheduleType.DUTY -> 0xFF1E3A8A.toInt()
            ScheduleType.WEEK_DUTY -> 0xFF92400E.toInt()
            ScheduleType.REST -> 0xFF166534.toInt()
        }
    }

    private fun bandDrawable(
        context: Context,
        type: ScheduleType,
        prev: Boolean,
        next: Boolean,
        selected: Boolean,
    ): Int {
        val key = markerKey(type)
        val suffix = when {
            prev && next -> "full"
            prev -> "end"
            next -> "start"
            else -> "single"
        }
        val name = buildString {
            append("widget_band_")
            append(key)
            append('_')
            if (selected) append("selected_")
            append(suffix)
        }
        return context.resources.getIdentifier(name, "drawable", context.packageName)
            .takeIf { it != 0 } ?: R.drawable.widget_band_duty_single
    }

    private fun markerColor(type: ScheduleType): Int = when (type) {
        ScheduleType.DUTY -> 0xFF3B82F6.toInt()
        ScheduleType.WEEK_DUTY -> 0xFFF59E0B.toInt()
        ScheduleType.REST -> 0xFF22C55E.toInt()
    }

    private fun dotDrawable(type: ScheduleType): Int = when (type) {
        ScheduleType.DUTY -> R.drawable.widget_dot_duty
        ScheduleType.WEEK_DUTY -> R.drawable.widget_dot_week
        ScheduleType.REST -> R.drawable.widget_dot_rest
    }

    private fun id(context: Context, name: String): Int =
        context.resources.getIdentifier(name, "id", context.packageName)

    internal fun prepareWidgetBackground(
        source: Bitmap,
        widthDp: Int,
        heightDp: Int,
        cropMode: CropMode,
    ): Bitmap {
        val aspect = (widthDp.toFloat() / heightDp.coerceAtLeast(1).toFloat()).coerceIn(0.55f, 2.4f)
        val maxEdge = 360
        val outW: Int
        val outH: Int
        if (aspect >= 1f) {
            outW = maxEdge
            outH = max(1, (maxEdge / aspect).toInt())
        } else {
            outH = maxEdge
            outW = max(1, (maxEdge * aspect).toInt())
        }
        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (cropMode == CropMode.CROP) {
            val srcAspect = source.width.toFloat() / source.height.toFloat()
            val dstAspect = outW.toFloat() / outH.toFloat()
            val src: Rect
            if (srcAspect > dstAspect) {
                val cropW = (source.height * dstAspect).toInt()
                val left = (source.width - cropW) / 2
                src = Rect(left, 0, left + cropW, source.height)
            } else {
                val cropH = (source.width / dstAspect).toInt()
                val top = (source.height - cropH) / 2
                src = Rect(0, top, source.width, top + cropH)
            }
            canvas.drawBitmap(source, src, Rect(0, 0, outW, outH), paint)
        } else {
            val scale = minOf(outW.toFloat() / source.width, outH.toFloat() / source.height)
            val drawW = (source.width * scale).toInt()
            val drawH = (source.height * scale).toInt()
            val left = (outW - drawW) / 2
            val top = (outH - drawH) / 2
            canvas.drawBitmap(source, null, Rect(left, top, left + drawW, top + drawH), paint)
        }
        return output
    }
}

object WidgetIntents {
    fun openDate(context: Context, widgetId: Int, date: LocalDate): PendingIntent {
        val epochDay = date.toEpochDay()
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("qingxu://open/widget/$widgetId/date/$epochDay")
            putExtra(MainActivity.EXTRA_WIDGET_ID, widgetId)
            putExtra(MainActivity.EXTRA_OPEN_EPOCH_DAY, epochDay)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }
        val requestCode = 1000 + ((widgetId * 31 + epochDay.toInt()) and 0x0FFFFFFF)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun monthAction(context: Context, widgetId: Int, action: String): PendingIntent {
        val intent = Intent(context, QingXuWidgetProvider::class.java).apply {
            this.action = action
            data = Uri.parse("qingxu://widget/$widgetId/$action")
            putExtra(QingXuWidgetProvider.EXTRA_WIDGET_ID, widgetId)
        }
        val requestCode = 2000 + ((widgetId * 17 + action.hashCode()) and 0x00FFFFFF)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
