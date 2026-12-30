package com.qingxu.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingxu.app.R
import com.qingxu.app.domain.AppSettings
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.CropMode
import com.qingxu.app.domain.ScheduleType
import com.qingxu.app.ui.theme.LocalContentOpacity
import com.qingxu.app.ui.theme.scheduleColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun rememberFileImage(path: String?, version: Int, maxEdge: Int = 1600): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path, version) {
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) { decodeSampled(path, maxEdge)?.asImageBitmap() }
        }
    }
    return bitmap
}

private fun decodeSampled(path: String, maxEdge: Int): android.graphics.Bitmap? = runCatching {
    val file = File(path)
    if (!file.isFile) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxEdge || bounds.outHeight / sample > maxEdge) sample *= 2
    BitmapFactory.decodeFile(
        path,
        BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
        },
    )
}.getOrNull()

@Composable
fun QingXuBackground(settings: AppSettings, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val config = settings.appBackground
    val path = if (config.present) {
        File(context.filesDir, "backgrounds/app_background.img").absolutePath
    } else {
        null
    }
    val bitmap = rememberFileImage(path, config.revision, maxEdge = 1920)
    val background = MaterialTheme.colorScheme.background
    val topColor = lerp(background, MaterialTheme.colorScheme.primary, 0.065f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(topColor, background, background),
                ),
            ),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = if (config.cropMode == CropMode.CROP) ContentScale.Crop else ContentScale.Fit,
                alpha = config.imageAlpha,
            )
        }
        content()
    }
}

@Composable
fun softCardColor(): Color = MaterialTheme.colorScheme.surface.copy(alpha = LocalContentOpacity.current)

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val color = softCardColor()
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = color,
            border = border,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            border = border,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Image(
        painter = painterResource(id = R.drawable.app_mark),
        contentDescription = null,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f)),
        contentScale = ContentScale.Crop,
    )
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun <T> SegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            val itemShape = RoundedCornerShape(9.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp)
                    .then(
                        if (active) {
                            Modifier
                                .shadow(1.5.dp, itemShape, clip = false)
                                .background(MaterialTheme.colorScheme.surface, itemShape)
                        } else {
                            Modifier
                        },
                    )
                    .clip(itemShape)
                    .clickable(enabled = enabled, role = Role.Tab) { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun ScheduleTag(type: ScheduleType, modifier: Modifier = Modifier) {
    val color = scheduleColor(type)
    val shape = RoundedCornerShape(7.dp)
    Surface(
        modifier = modifier,
        shape = shape,
        color = color.copy(alpha = 0.13f),
    ) {
        Text(
            text = type.label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun ScheduleMarker(
    type: ScheduleType,
    textMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = scheduleColor(type)
    if (textMode) {
        Text(
            text = type.shortLabel,
            modifier = modifier,
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 11.sp,
        )
    } else {
        Box(
            modifier = modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    filled: Boolean = true,
) {
    val shape = RoundedCornerShape(12.dp)
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
    if (filled) {
        androidx.compose.material3.Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 42.dp),
            enabled = enabled,
            shape = shape,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            content = content,
        )
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 42.dp),
            enabled = enabled,
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            content = content,
        )
    }
}

@Composable
fun ToneButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun EmptyHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(24.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}

/**
 * Brand slider with a clear white circular thumb. Built locally instead of relying on
 * Material3's expressive slider, whose newer default thumb renders as a vertical handle.
 */
@Composable
fun BrandSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
) {
    val primary = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.outlineVariant
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val density = LocalDensity.current
    val thumbRadiusPx = with(density) { 11.dp.toPx() }
    val trackHeightPx = with(density) { 6.dp.toPx() }
    val strokeWidthPx = with(density) { 1.dp.toPx() }
    var widthPx by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentRange by rememberUpdatedState(valueRange)
    val currentEnabled by rememberUpdatedState(enabled)

    fun updateFromX(x: Float) {
        if (!currentEnabled || widthPx <= thumbRadiusPx * 2f) return
        val usable = widthPx - thumbRadiusPx * 2f
        val newFraction = ((x - thumbRadiusPx) / usable).coerceIn(0f, 1f)
        currentOnChange(currentRange.start + newFraction * (currentRange.endInclusive - currentRange.start))
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .pointerInput(Unit) {
                detectTapGestures { offset -> updateFromX(offset.x) }
            }
            .then(
                if (enabled) {
                    Modifier.pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset -> updateFromX(offset.x) },
                        ) { change, _ ->
                            updateFromX(change.position.x)
                            change.consume()
                        }
                    }
                } else {
                    Modifier
                },
            )
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                if (enabled) {
                    setProgress { target ->
                        val bounded = target.coerceIn(0f, 1f)
                        currentOnChange(currentRange.start + bounded * (currentRange.endInclusive - currentRange.start))
                        true
                    }
                }
            },
    ) {
        val cy = center.y
        val startX = thumbRadiusPx
        val endX = size.width - thumbRadiusPx
        val thumbX = startX + (endX - startX) * fraction
        val alpha = if (enabled) 1f else 0.45f
        val trackY = cy - trackHeightPx / 2f
        val radius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)

        drawRoundRect(
            color = inactive.copy(alpha = alpha),
            topLeft = Offset(startX, trackY),
            size = Size((endX - startX).coerceAtLeast(0f), trackHeightPx),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = primary.copy(alpha = alpha),
            topLeft = Offset(startX, trackY),
            size = Size((thumbX - startX).coerceAtLeast(0f), trackHeightPx),
            cornerRadius = radius,
        )
        // Soft drop shadow under the thumb.
        drawCircle(
            color = Color.Black.copy(alpha = 0.16f * alpha),
            radius = thumbRadiusPx + strokeWidthPx,
            center = Offset(thumbX, cy + strokeWidthPx * 1.6f),
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = thumbRadiusPx,
            center = Offset(thumbX, cy),
        )
        drawCircle(
            color = primary.copy(alpha = 0.28f * alpha),
            radius = thumbRadiusPx,
            center = Offset(thumbX, cy),
            style = Stroke(width = strokeWidthPx),
        )
    }
}
