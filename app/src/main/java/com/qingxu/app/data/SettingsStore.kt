package com.qingxu.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.BackgroundConfig
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.domain.WeekStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "qingxu_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val weekStart = stringPreferencesKey("week_start")
        val markerStyle = stringPreferencesKey("marker_style")
        val themeMode = stringPreferencesKey("theme_mode")
        val showOutside = booleanPreferencesKey("show_outside_month")
        val showLunarInMonth = booleanPreferencesKey("show_lunar_in_month")
        val showFestivalInMonth = booleanPreferencesKey("show_festival_in_month")
        val contentOpacity = floatPreferencesKey("content_opacity")

        val appPresent = booleanPreferencesKey("app_bg_present")
        val appRevision = intPreferencesKey("app_bg_revision")
        val appAlpha = floatPreferencesKey("app_bg_alpha")
        val appCrop = stringPreferencesKey("app_bg_crop")

        val widgetPresent = booleanPreferencesKey("widget_bg_present")
        val widgetRevision = intPreferencesKey("widget_bg_revision")
        val widgetAlpha = floatPreferencesKey("widget_bg_alpha")
        val widgetCrop = stringPreferencesKey("widget_bg_crop")

        val launchPresent = booleanPreferencesKey("launch_bg_present")
        val launchRevision = intPreferencesKey("launch_bg_revision")
        val launchAlpha = floatPreferencesKey("launch_bg_alpha")
        val launchCrop = stringPreferencesKey("launch_bg_crop")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { pref ->
            AppSettings(
                weekStart = enumOr(pref[Keys.weekStart], WeekStart.SUNDAY, WeekStart::valueOf),
                markerStyle = enumOr(pref[Keys.markerStyle], MarkerStyle.DOTS, MarkerStyle::valueOf),
                themeMode = enumOr(pref[Keys.themeMode], ThemeMode.SYSTEM, ThemeMode::valueOf),
                showOutsideMonth = pref[Keys.showOutside] ?: true,
                showLunarInMonth = pref[Keys.showLunarInMonth] ?: false,
                showFestivalInMonth = pref[Keys.showFestivalInMonth] ?: false,
                contentOpacity = (pref[Keys.contentOpacity] ?: 0.97f).coerceIn(0.70f, 1f),
                appBackground = BackgroundConfig(
                    present = pref[Keys.appPresent] ?: false,
                    revision = pref[Keys.appRevision] ?: 0,
                    imageAlpha = (pref[Keys.appAlpha] ?: 1f).coerceIn(0.05f, 1f),
                    cropMode = CropMode.fromKey(pref[Keys.appCrop]),
                ),
                widgetBackground = BackgroundConfig(
                    present = pref[Keys.widgetPresent] ?: false,
                    revision = pref[Keys.widgetRevision] ?: 0,
                    imageAlpha = (pref[Keys.widgetAlpha] ?: 0.32f).coerceIn(0f, 1f),
                    cropMode = CropMode.fromKey(pref[Keys.widgetCrop]),
                ),
                launchBackground = BackgroundConfig(
                    present = pref[Keys.launchPresent] ?: false,
                    revision = pref[Keys.launchRevision] ?: 0,
                    imageAlpha = (pref[Keys.launchAlpha] ?: 1f).coerceIn(0.05f, 1f),
                    cropMode = CropMode.fromKey(pref[Keys.launchCrop]),
                ),
            )
        }

    suspend fun setWeekStart(value: WeekStart) = edit { it[Keys.weekStart] = value.name }

    suspend fun setMarkerStyle(value: MarkerStyle) = edit { it[Keys.markerStyle] = value.name }

    suspend fun setThemeMode(value: ThemeMode) = edit { it[Keys.themeMode] = value.name }

    suspend fun setShowOutsideMonth(value: Boolean) = edit { it[Keys.showOutside] = value }

    suspend fun setShowLunarInMonth(value: Boolean) = edit { it[Keys.showLunarInMonth] = value }

    suspend fun setShowFestivalInMonth(value: Boolean) = edit { it[Keys.showFestivalInMonth] = value }

    suspend fun setContentOpacity(value: Float) = edit { it[Keys.contentOpacity] = value.coerceIn(0.70f, 1f) }

    suspend fun setBackground(
        target: BackgroundTarget,
        present: Boolean,
        imageAlpha: Float,
        cropMode: CropMode,
    ) = edit { pref ->
        when (target) {
            BackgroundTarget.APP -> {
                pref[Keys.appPresent] = present
                pref[Keys.appAlpha] = imageAlpha.coerceIn(0.05f, 1f)
                pref[Keys.appCrop] = cropMode.key
                pref[Keys.appRevision] = (pref[Keys.appRevision] ?: 0) + 1
            }

            BackgroundTarget.WIDGET -> {
                pref[Keys.widgetPresent] = present
                pref[Keys.widgetAlpha] = imageAlpha.coerceIn(0f, 1f)
                pref[Keys.widgetCrop] = cropMode.key
                pref[Keys.widgetRevision] = (pref[Keys.widgetRevision] ?: 0) + 1
            }

            BackgroundTarget.LAUNCH -> {
                pref[Keys.launchPresent] = present
                pref[Keys.launchAlpha] = imageAlpha.coerceIn(0.05f, 1f)
                pref[Keys.launchCrop] = cropMode.key
                pref[Keys.launchRevision] = (pref[Keys.launchRevision] ?: 0) + 1
            }
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.settingsDataStore.edit { block(it) }
    }

    private fun <T> enumOr(raw: String?, default: T, parser: (String) -> T): T =
        raw?.let { runCatching { parser(it) }.getOrNull() } ?: default
}
