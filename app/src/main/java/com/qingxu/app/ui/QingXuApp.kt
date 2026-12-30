package com.qingxu.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.view.WindowCompat
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.ui.components.QingXuBackground
import com.qingxu.app.ui.screens.BackgroundEditorScreen
import com.qingxu.app.ui.screens.AboutScreen
import com.qingxu.app.ui.screens.AppearanceSettingsScreen
import com.qingxu.app.ui.screens.BackgroundSettingsScreen
import com.qingxu.app.ui.screens.CalendarSettingsScreen
import com.qingxu.app.ui.screens.DataScreen
import com.qingxu.app.ui.screens.HomeScreen
import com.qingxu.app.ui.screens.LaunchScreen
import com.qingxu.app.ui.screens.ScheduleEditorScreen
import com.qingxu.app.ui.screens.SettingsScreen
import com.qingxu.app.ui.theme.QingXuTheme
import kotlinx.coroutines.delay

@Composable
fun QingXuApp(vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val route by vm.route.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    var showLaunch by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(showLaunch, darkTheme, settings.launchBackground.present, settings.launchBackground.imageAlpha) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        val brightLaunchImage = showLaunch &&
            settings.launchBackground.present &&
            settings.launchBackground.imageAlpha >= 0.5f
        val darkBars = if (brightLaunchImage) true else darkTheme
        controller.isAppearanceLightStatusBars = !darkBars
        controller.isAppearanceLightNavigationBars = !darkBars
    }

    QingXuTheme(themeMode = settings.themeMode, contentOpacity = settings.contentOpacity) {
        QingXuBackground(settings = settings) {
            var toastText by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(message) {
                val text = message
                if (text != null) {
                    toastText = text
                    vm.consumeMessage()
                }
            }
            LaunchedEffect(toastText) {
                if (toastText != null) {
                    delay(1_900L)
                    toastText = null
                }
            }
            LaunchedEffect(Unit) {
                delay(900L)
                showLaunch = false
            }

            BackHandler(enabled = route != AppRoute.HOME && route != AppRoute.SCHEDULE_EDIT) {
                when (route) {
                    AppRoute.SETTINGS -> vm.goHome()
                    AppRoute.SETTINGS_APPEARANCE,
                    AppRoute.SETTINGS_CALENDAR,
                    AppRoute.SETTINGS_BACKGROUNDS,
                    AppRoute.DATA,
                    AppRoute.ABOUT,
                    -> vm.closeSettingsModule()
                    AppRoute.BACKGROUND -> vm.cancelBackgroundEditor()
                    AppRoute.HOME, AppRoute.SCHEDULE_EDIT -> Unit
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (route) {
                        AppRoute.HOME -> HomeScreen(vm = vm, settings = settings)
                        AppRoute.SCHEDULE_EDIT -> ScheduleEditorScreen(vm = vm, settings = settings)
                        AppRoute.SETTINGS -> SettingsScreen(vm = vm, settings = settings)
                        AppRoute.SETTINGS_APPEARANCE -> AppearanceSettingsScreen(vm = vm, settings = settings)
                        AppRoute.SETTINGS_CALENDAR -> CalendarSettingsScreen(vm = vm, settings = settings)
                        AppRoute.SETTINGS_BACKGROUNDS -> BackgroundSettingsScreen(vm = vm, settings = settings)
                        AppRoute.DATA -> DataScreen(vm = vm)
                        AppRoute.BACKGROUND -> BackgroundEditorScreen(vm = vm)
                        AppRoute.ABOUT -> AboutScreen(vm = vm)
                    }
                }
            }
            AnimatedVisibility(
                visible = showLaunch,
                exit = fadeOut(animationSpec = tween(260)),
            ) {
                LaunchScreen(settings = settings, modifier = Modifier.fillMaxSize())
            }
            AnimatedVisibility(
                visible = toastText != null,
                enter = fadeIn(tween(120)) + slideInVertically(tween(160)) { -it / 3 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 10.dp, start = 24.dp, end = 24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = toastText.orEmpty(),
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            }
        }
    }
}
