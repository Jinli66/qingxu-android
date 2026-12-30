package com.qingxu.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingxu.app.domain.MarkerStyle
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.domain.ThemeMode

val BrandBlue = Color(0xFF2563EB)
val BrandBlueDark = Color(0xFF60A5FA)
val DutyBlue = Color(0xFF3B82F6)
val WeekOrange = Color(0xFFF59E0B)
val RestGreen = Color(0xFF22C55E)
val DangerRed = Color(0xFFEF4444)
val Slate900 = Color(0xFF0F172A)
val Slate700 = Color(0xFF334155)
val Slate500 = Color(0xFF64748B)
val Slate400 = Color(0xFFA0AABA)
val SlateLine = Color(0xFFE8EDF3)
val PaleBlue = Color(0xFFEFF6FF)

val LocalContentOpacity = staticCompositionLocalOf { 0.97f }

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = PaleBlue,
    onPrimaryContainer = Color(0xFF1D4ED8),
    secondary = Slate500,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8F0FF),
    onSecondaryContainer = Color(0xFF1E40AF),
    tertiary = Color(0xFF0EA5E9),
    background = Color(0xFFF5F8FD),
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Slate500,
    outline = Color(0xFFD7E0EC),
    outlineVariant = SlateLine,
    error = DangerRed,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
)

private val DarkColors = darkColorScheme(
    primary = BrandBlueDark,
    onPrimary = Color(0xFF0B1B36),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF27364B),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFF7DD3FC),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111B2E),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2940),
    onSurfaceVariant = Color(0xFFB6C2D4),
    outline = Color(0xFF39485F),
    outlineVariant = Color(0xFF263449),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF4A1D1D),
    onErrorContainer = Color(0xFFFECACA),
)

private val QingXuTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp,
    ),
)

private val QingXuShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(26.dp),
)

@Composable
fun QingXuTheme(
    themeMode: ThemeMode,
    contentOpacity: Float,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(LocalContentOpacity provides contentOpacity.coerceIn(0.70f, 1f)) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = QingXuTypography,
            shapes = QingXuShapes,
            content = content,
        )
    }
}

fun scheduleColor(type: ScheduleType): Color = when (type) {
    ScheduleType.DUTY -> DutyBlue
    ScheduleType.WEEK_DUTY -> WeekOrange
    ScheduleType.REST -> RestGreen
}

fun markerText(type: ScheduleType): String = when (type) {
    ScheduleType.DUTY -> type.shortLabel
    ScheduleType.WEEK_DUTY -> type.shortLabel
    ScheduleType.REST -> type.shortLabel
}

fun scheduleDisplayText(type: ScheduleType, style: MarkerStyle): String =
    if (style == MarkerStyle.TEXT) type.shortLabel else type.label
