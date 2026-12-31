package com.seon.camera.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.core.model.DateStampPosition
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.GridOption
import com.seon.camera.core.model.HistogramData
import com.seon.camera.core.model.LightLeakStyle
import com.seon.camera.ui.theme.DateStampOrange
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.MintCcd
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.ProGold
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.WarmIvory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CompositionGridOverlay(
    grid: GridOption,
    modifier: Modifier = Modifier
) {
    if (grid == GridOption.OFF) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val stroke = 0.85.dp.toPx()
        val color = Color.White.copy(alpha = 0.30f)
        when (grid) {
            GridOption.OFF -> Unit
            GridOption.THIRDS -> {
                val x1 = size.width / 3f
                val x2 = x1 * 2f
                val y1 = size.height / 3f
                val y2 = y1 * 2f
                drawLine(color, Offset(x1, 0f), Offset(x1, size.height), stroke)
                drawLine(color, Offset(x2, 0f), Offset(x2, size.height), stroke)
                drawLine(color, Offset(0f, y1), Offset(size.width, y1), stroke)
                drawLine(color, Offset(0f, y2), Offset(size.width, y2), stroke)
            }
            GridOption.GRID_4X4 -> {
                for (i in 1..3) {
                    val x = size.width * (i / 4f)
                    val y = size.height * (i / 4f)
                    drawLine(color, Offset(x, 0f), Offset(x, size.height), stroke)
                    drawLine(color, Offset(0f, y), Offset(size.width, y), stroke)
                }
            }
            GridOption.DIAGONAL -> {
                drawLine(color, Offset(0f, 0f), Offset(size.width, size.height), stroke)
                drawLine(color, Offset(size.width, 0f), Offset(0f, size.height), stroke)
                drawLine(color.copy(alpha = 0.18f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), stroke)
                drawLine(color.copy(alpha = 0.18f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), stroke)
            }
            GridOption.GOLDEN_SPIRAL -> {
                // Fibonacci subdivision lines + smooth golden spiral curve
                var left = 0f
                var top = 0f
                var right = size.width
                var bottom = size.height
                val phi = 0.618034f
                val path = Path()
                var started = false
                for (step in 0 until 6) {
                    val w = right - left
                    val h = bottom - top
                    val arcRect: androidx.compose.ui.geometry.Rect
                    val startAngle: Float
                    when (step % 4) {
                        0 -> {
                            val split = left + w * phi
                            drawLine(color.copy(alpha = 0.22f), Offset(split, top), Offset(split, bottom), stroke)
                            arcRect = androidx.compose.ui.geometry.Rect(left, top, split, bottom)
                            startAngle = 180f
                            left = split
                        }
                        1 -> {
                            val split = top + h * phi
                            drawLine(color.copy(alpha = 0.22f), Offset(left, split), Offset(right, split), stroke)
                            arcRect = androidx.compose.ui.geometry.Rect(left, top, right, split)
                            startAngle = 270f
                            top = split
                        }
                        2 -> {
                            val split = right - w * phi
                            drawLine(color.copy(alpha = 0.22f), Offset(split, top), Offset(split, bottom), stroke)
                            arcRect = androidx.compose.ui.geometry.Rect(split, top, right, bottom)
                            startAngle = 0f
                            right = split
                        }
                        else -> {
                            val split = bottom - h * phi
                            drawLine(color.copy(alpha = 0.22f), Offset(left, split), Offset(right, split), stroke)
                            arcRect = androidx.compose.ui.geometry.Rect(left, split, right, bottom)
                            startAngle = 90f
                            bottom = split
                        }
                    }
                    if (!started) {
                        path.arcTo(arcRect, startAngle, 90f, forceMoveTo = true)
                        started = true
                    } else {
                        path.arcTo(arcRect, startAngle, 90f, forceMoveTo = false)
                    }
                }
                drawPath(path, color = color.copy(alpha = 0.45f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke * 1.3f))
            }
        }
    }
}

@Composable
fun SpiritLevelOverlay(
    rollDegrees: Float,
    modifier: Modifier = Modifier
) {
    val isTilted = abs(rollDegrees) > 1.0f
    val levelAlpha by animateFloatAsState(
        targetValue = if (isTilted) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "spiritLevelAlpha"
    )
    if (levelAlpha <= 0.01f) return

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .alpha(levelAlpha)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val halfSpan = 88.dp.toPx()
        val tickHalf = 6.dp.toPx()
        val rad = Math.toRadians(rollDegrees.coerceIn(-25f, 25f).toDouble())
        val dx = kotlin.math.cos(rad).toFloat()
        val dy = kotlin.math.sin(rad).toFloat()

        val start = Offset(cx - halfSpan * dx, cy - halfSpan * dy)
        val end = Offset(cx + halfSpan * dx, cy + halfSpan * dy)
        val brush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to Color.Transparent,
                0.22f to FilmAmber.copy(alpha = 0.85f),
                0.5f to FilmAmber,
                0.78f to FilmAmber.copy(alpha = 0.85f),
                1f to Color.Transparent
            ),
            start = start,
            end = end
        )
        drawLine(brush = brush, start = start, end = end, strokeWidth = 1.4.dp.toPx())
        // Subtle vertical center notch
        drawLine(
            color = FilmAmber.copy(alpha = 0.9f),
            start = Offset(cx, cy - tickHalf),
            end = Offset(cx, cy + tickHalf),
            strokeWidth = 1.2.dp.toPx()
        )
    }
}

@Composable
fun FocusReticleOverlay(
    position: Offset?,
    modifier: Modifier = Modifier
) {
    if (position == null) return
    val sizePx = 68.dp
    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    (position.x - sizePx.toPx() / 2f).roundToInt(),
                    (position.y - sizePx.toPx() / 2f).roundToInt()
                )
            }
            .size(sizePx)
            .border(1.5.dp, ProGold, RoundedCornerShape(6.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(4.dp)
                .clip(CircleShape)
                .background(ProGold)
        )
    }
}

@Composable
fun LiveLightLeakOverlay(
    style: LightLeakStyle,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    if (style == LightLeakStyle.NONE || intensity <= 0.01f) return
    val a = (intensity * 0.42f).coerceIn(0f, 0.65f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val brush = when (style) {
            LightLeakStyle.NONE -> return@Canvas
            LightLeakStyle.AMBER_EDGE -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF7634).copy(alpha = a),
                    Color(0xFFFFBC6C).copy(alpha = a * 0.45f),
                    Color.Transparent
                ),
                start = Offset.Zero,
                end = Offset(size.width * 0.48f, size.height * 0.30f)
            )
            LightLeakStyle.ROSE_CORNER -> Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF91B2).copy(alpha = a),
                    Color(0xFFFFCCB4).copy(alpha = a * 0.45f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.94f, size.height * 0.14f),
                radius = maxOf(size.width, size.height) * 0.58f
            )
            LightLeakStyle.PRISM_STREAK -> Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFF66A8).copy(alpha = a * 0.55f),
                    Color(0xFF70E8E0).copy(alpha = a * 0.6f),
                    Color.Transparent
                ),
                start = Offset(size.width * 0.15f, 0f),
                end = Offset(size.width * 0.72f, size.height)
            )
            LightLeakStyle.VINTAGE_BURN -> Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF4C26).copy(alpha = a),
                    Color(0xFFFF943E).copy(alpha = a * 0.5f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.05f, size.height * 0.86f),
                radius = maxOf(size.width, size.height) * 0.64f
            )
        }
        drawRect(brush = brush)
    }
}

@Composable
fun LiveDateStampOverlay(
    style: DateStampStyle,
    position: DateStampPosition,
    modifier: Modifier = Modifier
) {
    if (style == DateStampStyle.OFF) return
    val text = androidx.compose.runtime.remember(style) {
        val now = Date()
        when (style) {
            DateStampStyle.OFF -> ""
            DateStampStyle.CLASSIC_ORANGE -> SimpleDateFormat("''yy MM dd", Locale.US).format(now)
            DateStampStyle.CCD_MINT -> SimpleDateFormat("yyyy.MM.dd", Locale.US).format(now)
            DateStampStyle.FILM_WHITE -> SimpleDateFormat("yy.MM.dd  HH:mm", Locale.US).format(now)
            DateStampStyle.SEOUL_PASTEL -> SimpleDateFormat("''yy · MM · dd", Locale.US).format(now)
        }
    }
    val tint = when (style) {
        DateStampStyle.OFF -> return
        DateStampStyle.CLASSIC_ORANGE -> DateStampOrange
        DateStampStyle.CCD_MINT -> MintCcd
        DateStampStyle.FILM_WHITE -> WarmIvory
        DateStampStyle.SEOUL_PASTEL -> Color(0xFFFFD0C6)
    }
    val alignment = when (position) {
        DateStampPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
        DateStampPosition.BOTTOM_LEFT -> Alignment.BottomStart
        DateStampPosition.TOP_RIGHT -> Alignment.TopEnd
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                color = tint.copy(alpha = 0.94f),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.58f),
                    offset = Offset(1f, 1.5f),
                    blurRadius = 4f
                )
            ),
            modifier = Modifier.align(alignment)
        )
    }
}

@Composable
fun FocusPeakingOverlay(
    bitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    if (bitmap == null) return
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.None,
        modifier = modifier
            .fillMaxSize()
            .alpha(0.75f)
    )
}

@Composable
fun LiveHistogramWidget(
    data: HistogramData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(116.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceDark)
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val n = data.luma.size
            if (n < 2) return@Canvas

            fun drawChannel(values: FloatArray, color: Color, fillAlpha: Float) {
                val path = Path().apply {
                    moveTo(0f, h)
                    values.forEachIndexed { idx, v ->
                        val x = (idx.toFloat() / (n - 1)) * w
                        val y = h - (v.coerceIn(0f, 1f) * h * 0.92f)
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, color = color.copy(alpha = fillAlpha))
            }

            drawChannel(data.red, Color(0xFFFF6B6B), 0.30f)
            drawChannel(data.green, Color(0xFF7BE495), 0.28f)
            drawChannel(data.blue, Color(0xFF64B5F6), 0.30f)
            drawChannel(data.luma, WarmIvory, 0.42f)
        }

        // Clipping indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (data.shadowClipFraction > 0.04f) Color(0xFF64B5F6) else Color.Transparent)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (data.highlightClipFraction > 0.04f) DateStampOrange else Color.Transparent)
            )
        }
    }
}

@Composable
fun CountdownOverlay(
    secondsRemaining: Int,
    modifier: Modifier = Modifier
) {
    if (secondsRemaining <= 0) return
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(220),
        label = "countdown"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = secondsRemaining.toString(),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light,
            fontSize = (108 * scale).sp,
            color = WarmIvory.copy(alpha = 0.94f)
        )
    }
}

/**
 * Lightweight radial vignette preview matching final render framing without GPU shader overhead.
 */
@Composable
fun LiveVignetteOverlay(
    amount: Float,
    modifier: Modifier = Modifier
) {
    if (amount <= 0.02f) return
    val edgeAlpha = (amount.coerceIn(0f, 1f) * 0.56f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = maxOf(size.width, size.height) * 0.74f
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.46f to Color.Transparent,
                    0.78f to Color(0xFF0C0908).copy(alpha = edgeAlpha * 0.30f),
                    1.0f to Color(0xFF0C0908).copy(alpha = edgeAlpha)
                ),
                center = Offset(size.width * 0.5f, size.height * 0.5f),
                radius = radius
            )
        )
    }
}

/**
 * Warm italic film stock title over clean ISO readout (minimalist darkroom badge).
 */
@Composable
fun FilmWatermarkBanner(
    recipeName: String,
    isoLabel: String,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .background(Obsidian, RoundedCornerShape(10.dp))
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = recipeName,
            fontFamily = FontFamily.Serif,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = Color(0xFFE8B07E),
            maxLines = 1
        )
        Text(
            text = isoLabel,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            color = WarmIvory,
            maxLines = 1
        )
    }
}

