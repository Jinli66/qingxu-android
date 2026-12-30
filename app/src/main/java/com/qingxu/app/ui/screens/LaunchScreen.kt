package com.qingxu.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qingxu.app.AppInfo
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.ThemeMode
import com.qingxu.app.ui.components.BrandMark
import com.qingxu.app.ui.components.rememberFileImage
import java.io.File

@Composable
fun LaunchScreen(settings: AppSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val config = settings.launchBackground
    val path = remember(config.present, context) {
        if (config.present) {
            File(context.filesDir, "backgrounds/${BackgroundTarget.LAUNCH.key}_background.img").absolutePath
        } else {
            null
        }
    }
    val bitmap = rememberFileImage(path, config.revision, maxEdge = 2400)
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchVisual(
        bitmap = bitmap,
        imageAlpha = if (config.present) config.imageAlpha else 0f,
        cropMode = config.cropMode,
        darkTheme = darkTheme,
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .testTag("launch_screen"),
    )
}

/**
 * Shared launch-page artwork used both as the real launch screen and as the in-settings preview.
 */
@Composable
fun LaunchVisual(
    bitmap: ImageBitmap?,
    imageAlpha: Float,
    cropMode: CropMode,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
) {
    val hasImage = bitmap != null && imageAlpha > 0f
    val lightContent = hasImage && imageAlpha >= 0.5f
    val background = if (darkTheme) Color(0xFF0B1220) else Color(0xFFF5F8FD)
    val primary = if (darkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val topColor = lerp(background, primary, 0.12f)
    val bottomColor = lerp(background, primary, 0.03f)
    val contentColor = if (lightContent) Color.White else if (darkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryColor = if (lightContent) {
        Color.White.copy(alpha = 0.88f)
    } else {
        contentColor.copy(alpha = 0.68f)
    }
    val textShadow = if (lightContent) {
        Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(0f, 2f), blurRadius = 8f)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, bottomColor))),
    ) {
        if (hasImage && bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = if (cropMode == CropMode.CROP) ContentScale.Crop else ContentScale.Fit,
                alpha = imageAlpha,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = if (lightContent) 0.12f else 0.03f),
                                Color.Transparent,
                                Color.Black.copy(alpha = if (lightContent) 0.42f else 0.12f),
                            ),
                        ),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (preview) Modifier else Modifier.systemBarsPadding())
                .padding(horizontal = if (preview) 14.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            BrandMark(size = if (preview) 50.dp else 92.dp)
            Spacer(Modifier.height(if (preview) 10.dp else 18.dp))
            Text(
                text = AppInfo.NAME,
                color = contentColor,
                style = if (preview) {
                    MaterialTheme.typography.titleLarge.copy(shadow = textShadow)
                } else {
                    MaterialTheme.typography.headlineLarge.copy(shadow = textShadow)
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(Modifier.height(if (preview) 4.dp else 8.dp))
            Text(
                text = AppInfo.SUBTITLE,
                color = secondaryColor,
                style = if (preview) {
                    MaterialTheme.typography.bodySmall.copy(shadow = textShadow)
                } else {
                    MaterialTheme.typography.bodyLarge.copy(shadow = textShadow)
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = AppInfo.DEVELOPER,
                color = secondaryColor,
                style = if (preview) {
                    MaterialTheme.typography.labelSmall.copy(shadow = textShadow)
                } else {
                    MaterialTheme.typography.labelMedium.copy(shadow = textShadow)
                },
            )
            Spacer(Modifier.height(if (preview) 16.dp else 26.dp))
        }
    }
}
