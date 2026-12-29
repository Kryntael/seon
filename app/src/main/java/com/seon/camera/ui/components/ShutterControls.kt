package com.seon.camera.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.core.model.CaptureMode
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.SurfaceControl
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.TabularStyle
import com.seon.camera.ui.theme.WarmIvory
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Primary mode switcher strip:
 * PRO · PHOTO ▲ · PORTRAIT · MORE
 */
@Composable
fun ModeSwitcherStrip(
    activeMode: CaptureMode,
    morePanelOpen: Boolean,
    onSelectMode: (CaptureMode) -> Unit,
    onToggleMore: () -> Unit,
    onQuickPanelFromActive: () -> Unit,
    onOpenRecipes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryModes = listOf(CaptureMode.PRO, CaptureMode.PHOTO, CaptureMode.PORTRAIT)
    val isSecondaryModeActive = activeMode !in primaryModes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (morePanelOpen) {
            // Bottom bar when MORE panel is open
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PORTRAIT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp
                        ),
                        color = WarmIvory.copy(alpha = 0.85f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectMode(CaptureMode.PORTRAIT) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceElevated)
                            .clickable(onClick = onToggleMore)
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "MORE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = FilmAmber
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenRecipes),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Manage film recipes",
                        tint = WarmIvory,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        } else {
            primaryModes.forEach { mode ->
                val selected = mode == activeMode
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) SurfaceElevated else Color.Transparent)
                        .clickable {
                            if (selected) onQuickPanelFromActive() else onSelectMode(mode)
                        }
                        .padding(horizontal = if (selected) 14.dp else 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            ),
                            color = if (selected) FilmAmber else WarmIvory.copy(alpha = 0.72f)
                        )
                        if (selected) {
                            Spacer(Modifier.width(1.dp))
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropUp,
                                contentDescription = null,
                                tint = FilmAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // MORE pill (shows active secondary mode name like NIGHT / HDR / HI-RES when active)
            val moreLabel = if (isSecondaryModeActive) activeMode.label else "MORE"
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSecondaryModeActive) SurfaceElevated else Color.Transparent)
                    .clickable(onClick = onToggleMore)
                    .padding(horizontal = if (isSecondaryModeActive) 14.dp else 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = moreLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = if (isSecondaryModeActive) FontWeight.SemiBold else FontWeight.Medium,
                        letterSpacing = 0.6.sp
                    ),
                    color = if (isSecondaryModeActive) FilmAmber else WarmIvory.copy(alpha = 0.72f)
                )
            }
        }
    }
}

/**
 * Zoom and 35mm focal-length selector:
 *   0.6   ( 1× )   2
 */
@Composable
fun ZoomPillRow(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    hasUltraWide: Boolean,
    focalLength35mmEquiv: Int = 24,
    useFocalLengthLabels: Boolean = false,
    onSelectZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val stops = buildList {
        if (hasUltraWide) add(minZoom.coerceAtLeast(0.5f) to String.format(Locale.US, "%.1f", minZoom))
        add(1.0f to "1")
        if (maxZoom >= 2f) add(2.0f to "2")
        if (maxZoom >= 5f) add(5.0f to "5")
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stops.forEach { (ratio, label) ->
            val selected = if (ratio < 1f) {
                currentZoom < 0.92f
            } else {
                val closest = stops.minByOrNull { kotlin.math.abs(it.first - currentZoom) }?.first ?: 1f
                closest == ratio
            }
            val mm = (focalLength35mmEquiv * (if (selected) currentZoom else ratio)).toInt()
            val displayText = if (useFocalLengthLabels) {
                if (selected) "${mm}mm" else "${(focalLength35mmEquiv * ratio).toInt()}"
            } else {
                if (selected) {
                    if (kotlin.math.abs(currentZoom - ratio) > 0.14f) {
                        String.format(Locale.US, "%.1f×", currentZoom)
                    } else {
                        "${label}×"
                    }
                } else {
                    label
                }
            }

            Box(
                modifier = Modifier
                    .size(if (selected) (if (useFocalLengthLabels) 46.dp else 38.dp) else 32.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color(0xA628282B) else Color.Transparent)
                    .clickable { onSelectZoom(ratio) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayText,
                    style = TabularStyle.copy(
                        fontSize = if (selected && useFocalLengthLabels) 10.sp else 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) FilmAmber else Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

/**
 * Dual-ring flagship shutter bar supporting still photo capture and video recording.
 */
@Composable
fun ShutterBar(
    latestThumbPath: String?,
    isCapturing: Boolean,
    countdownActive: Boolean,
    isVideoMode: Boolean = false,
    isRecording: Boolean = false,
    isVideoPaused: Boolean = false,
    onGalleryClick: () -> Unit,
    onShutterClick: () -> Unit,
    onPauseVideo: () -> Unit = {},
    onFlipCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbBitmap by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        key1 = latestThumbPath
    ) {
        value = withContext(Dispatchers.IO) {
            latestThumbPath?.let { path ->
                runCatching {
                    android.graphics.BitmapFactory.decodeFile(
                        path,
                        android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                    )
                }.getOrNull()
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.89f
            isCapturing -> 0.93f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "shutterScale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 34.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Gallery thumbnail (or Pause/Resume while recording video)
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(SurfaceControl.copy(alpha = 0.85f))
                    .border(1.dp, if (isVideoPaused) FilmAmber else Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onPauseVideo),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isVideoPaused) "▶" else "❚❚",
                    fontSize = 16.sp,
                    color = if (isVideoPaused) FilmAmber else WarmIvory
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onGalleryClick),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumbBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Film Roll Gallery",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = "Film Roll Gallery",
                        tint = MutedSilver,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Center: Shutter / Video Record button
        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(scale)
                .clip(CircleShape)
                .border(3.5.dp, Color.White, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onShutterClick
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isRecording -> Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEF4444))
                )
                isVideoMode -> Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                )
                else -> Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(if (countdownActive) FilmAmber else Color.White)
                )
            }
        }

        // Right: Switch camera button
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(SurfaceControl.copy(alpha = 0.72f))
                .clickable(onClick = onFlipCamera),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Cached,
                contentDescription = "Switch camera",
                tint = WarmIvory,
                modifier = Modifier.size(25.dp)
            )
        }
    }
}

