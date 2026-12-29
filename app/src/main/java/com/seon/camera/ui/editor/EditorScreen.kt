package com.seon.camera.ui.editor

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.core.model.CaptionFontStyle
import com.seon.camera.core.model.DateStampPosition
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.GrainSize
import com.seon.camera.core.model.LightLeakStyle
import com.seon.camera.core.model.PhotoRecord
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.engine.ColorMath
import com.seon.camera.engine.ExifHelper
import com.seon.camera.engine.FilmProcessor
import com.seon.camera.ui.camera.SaveRecipeDialog
import com.seon.camera.ui.components.FilmSlider
import com.seon.camera.ui.components.FilmWatermarkBanner
import com.seon.camera.ui.components.FrameStyleSelector
import com.seon.camera.ui.components.RecipeStrip
import com.seon.camera.ui.components.SeonChip
import com.seon.camera.ui.theme.BlushSeoul
import com.seon.camera.ui.theme.DangerCoral
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.ProGold
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.TabularStyle
import com.seon.camera.ui.theme.WarmIvory
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun EditorScreen(
    record: PhotoRecord,
    recipes: List<FilmRecipe>,
    favoriteRecipeIds: Set<String> = emptySet(),
    showWatermarkBanner: Boolean = false,
    clipboardEdit: Pair<FilmRecipeParams, FrameConfig>?,
    onBack: () -> Unit,
    onSaveEdit: (recipeId: String?, recipeName: String, params: FilmRecipeParams, frame: FrameConfig, rotationDegrees: Int, exportToGallery: Boolean) -> Unit,
    onRevertOriginal: () -> Unit,
    onCopyEdit: (FilmRecipeParams, FrameConfig) -> Unit,
    onSaveRecipe: (name: String, desc: String, params: FilmRecipeParams, frameStyle: PolaroidFrameStyle) -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var activeRecipeId by remember(record.id) { mutableStateOf(record.appliedRecipeId ?: "clean") }
    var activeRecipeName by remember(record.id) { mutableStateOf(record.appliedRecipeName) }
    var params by remember(record.id) { mutableStateOf(record.params) }
    var frame by remember(record.id) { mutableStateOf(record.frameConfig) }
    var rotationDegrees by remember(record.id) { mutableStateOf(record.rotationDegrees) }
    var previewScale by remember(record.id) { mutableStateOf(1f) }
    var undoSnapshot by remember(record.id) { mutableStateOf<Pair<FilmRecipeParams, FrameConfig>?>(null) }
    var activeTab by remember { mutableStateOf(0) }
    var showOriginalHold by remember { mutableStateOf(false) }
    var splitCompareEnabled by remember { mutableStateOf(false) }
    var splitFraction by remember { mutableFloatStateOf(0.5f) }
    var previewWidthPx by remember { mutableFloatStateOf(1f) }
    var showSaveRecipeDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var baseBitmap by remember(record.originalPath) { mutableStateOf<Bitmap?>(null) }
    var renderedBitmap by remember(record.id) { mutableStateOf<Bitmap?>(null) }
    var renderError by remember(record.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(record.originalPath) {
        baseBitmap = withContext(Dispatchers.IO) {
            runCatching { ExifHelper.decodeOrientedBitmap(record.originalPath, 1080) }.getOrNull()
        }
    }

    LaunchedEffect(baseBitmap, params, frame, activeRecipeName, rotationDegrees) {
        val src = baseBitmap ?: return@LaunchedEffect
        kotlinx.coroutines.delay(40L)
        val result = withContext(Dispatchers.Default) {
            runCatching {
                FilmProcessor.render(
                    source = src,
                    params = params,
                    frameConfig = frame,
                    recipeName = activeRecipeName,
                    timestampMillis = record.capturedAtMillis,
                    seed = record.renderSeed,
                    rotationDegrees = rotationDegrees
                )
            }
        }
        result.onSuccess {
            renderedBitmap = it
            renderError = null
        }.onFailure {
            renderError = it.message ?: "Preview render failed"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WarmIvory)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (undoSnapshot != null) {
                    IconButton(onClick = {
                        undoSnapshot?.let { (prevP, prevF) ->
                            params = prevP
                            frame = prevF
                        }
                        undoSnapshot = null
                    }) {
                        Icon(Icons.Outlined.History, contentDescription = "Undo last change", tint = ProGold, modifier = Modifier.size(19.dp))
                    }
                }
                IconButton(onClick = { splitCompareEnabled = !splitCompareEnabled }) {
                    Icon(
                        imageVector = Icons.Outlined.Compare,
                        contentDescription = "Split before/after",
                        tint = if (splitCompareEnabled) FilmAmber else MutedSilver,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = { rotationDegrees = (rotationDegrees + 90) % 360 }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                        contentDescription = "Rotate 90°",
                        tint = if (rotationDegrees != 0) FilmAmber else MutedSilver,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = { onCopyEdit(params, frame) }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Edit", tint = MutedSilver, modifier = Modifier.size(19.dp))
                }
                if (clipboardEdit != null) {
                    IconButton(onClick = {
                        undoSnapshot = params to frame
                        params = clipboardEdit.first
                        frame = clipboardEdit.second
                    }) {
                        Icon(Icons.Outlined.ContentPaste, contentDescription = "Paste Edit", tint = FilmAmber, modifier = Modifier.size(19.dp))
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (record.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (record.isFavorite) BlushSeoul else WarmIvory,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = { showSaveRecipeDialog = true }) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save as Recipe", tint = FilmAmber, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share", tint = WarmIvory, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = DangerCoral, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Photo Preview Canvas (hold to compare, double-tap to zoom, or split wipe compare)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(10.dp))
                .onSizeChanged { previewWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(splitCompareEnabled) {
                    if (splitCompareEnabled) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            splitFraction = (change.position.x / previewWidthPx).coerceIn(0.05f, 0.95f)
                        }
                    } else {
                        detectTapGestures(
                            onDoubleTap = { previewScale = if (previewScale > 1.2f) 1f else 2.2f },
                            onPress = {
                                showOriginalHold = true
                                tryAwaitRelease()
                                showOriginalHold = false
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val orig = baseBitmap
            val edited = renderedBitmap ?: baseBitmap

            if (splitCompareEnabled && orig != null && edited != null) {
                Image(
                    bitmap = edited.asImageBitmap(),
                    contentDescription = "Edited Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(
                            RectangleShape
                        )
                        .graphicsLayer {
                            clip = true
                            shape = object : androidx.compose.ui.graphics.Shape {
                                override fun createOutline(
                                    size: androidx.compose.ui.geometry.Size,
                                    layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                                    density: androidx.compose.ui.unit.Density
                                ): androidx.compose.ui.graphics.Outline {
                                    return androidx.compose.ui.graphics.Outline.Rectangle(
                                        androidx.compose.ui.geometry.Rect(0f, 0f, size.width * splitFraction, size.height)
                                    )
                                }
                            }
                        }
                ) {
                    Image(
                        bitmap = orig.asImageBitmap(),
                        contentDescription = "Original Photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // Draggable divider line
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset((previewWidthPx * splitFraction).roundToInt(), 0) }
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(FilmAmber)
                )
            } else {
                val display = if (showOriginalHold) orig else edited
                display?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Photo Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .graphicsLayer {
                                scaleX = previewScale
                                scaleY = previewScale
                            }
                    )
                }
            }

            if (renderError != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Obsidian.copy(alpha = 0.85f))
                        .padding(14.dp)
                ) {
                    Text(renderError.orEmpty(), fontSize = 12.sp, color = DangerCoral)
                }
            }

            // Before/After badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Obsidian.copy(alpha = 0.72f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .clickable { splitCompareEnabled = !splitCompareEnabled }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Compare, contentDescription = null, tint = if (showOriginalHold || splitCompareEnabled) ProGold else MutedSilver, modifier = Modifier.size(13.dp))
                    Text(
                        text = when {
                            splitCompareEnabled -> "SPLIT · ORIG | EDIT"
                            showOriginalHold -> "ORIGINAL"
                            previewScale > 1.2f -> "${String.format(Locale.US, "%.1f", previewScale)}× ZOOM"
                            else -> "HOLD COMPARE · SPLIT"
                        },
                        style = TabularStyle.copy(fontSize = 9.sp),
                        color = if (showOriginalHold || splitCompareEnabled) ProGold else WarmIvory
                    )
                }
            }

            if (showWatermarkBanner) {
                FilmWatermarkBanner(
                    recipeName = activeRecipeName,
                    isoLabel = record.exif.iso?.let { "ISO $it" } ?: "SEON",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 36.dp)
                )
            }

            val exifSummary = remember(record.exif, rotationDegrees, params.lutId) {
                buildList {
                    record.exif.focalLength35mm?.let { add("${it}mm") }
                    record.exif.iso?.let { add("ISO $it") }
                    record.exif.shutterSpeedNs?.let { add(ColorMath.formatShutterSpeed(it)) }
                    record.exif.aperture?.let { add(String.format(Locale.US, "f/%.1f", it)) }
                    if (record.rawDngPath != null) add("DNG")
                    if (!params.lutId.isNullOrBlank()) add("3D LUT")
                    if (rotationDegrees != 0) add("${rotationDegrees}°")
                }.joinToString(" · ")
            }
            if (exifSummary.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Obsidian.copy(alpha = 0.68f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(exifSummary, style = TabularStyle.copy(fontSize = 9.sp), color = MutedSilver)
                }
            }
        }

        // Editing Drawer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .border(width = 1.dp, color = HairlineDark)
                .padding(top = 10.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Recipes", "Tone", "Film", "Leak & Stamp", "Frame").forEachIndexed { idx, label ->
                    SeonChip(text = label, selected = activeTab == idx, onClick = { activeTab = idx })
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(vertical = 6.dp)
            ) {
                when (activeTab) {
                    0 -> Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                        RecipeStrip(
                            recipes = recipes,
                            activeRecipeId = activeRecipeId,
                            favoriteRecipeIds = favoriteRecipeIds,
                            showHeader = true,
                            onSelect = { recipe ->
                                undoSnapshot = params to frame
                                activeRecipeId = recipe.id
                                activeRecipeName = recipe.name
                                params = recipe.params
                                if (recipe.defaultFrame != PolaroidFrameStyle.NONE) {
                                    frame = frame.copy(style = recipe.defaultFrame)
                                }
                            }
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            FilmSlider(
                                label = "Intensity",
                                value = params.intensity,
                                valueRange = 0f..1f,
                                onValueChange = { params = params.copy(intensity = it) },
                                displayValue = "${(params.intensity * 100).toInt()}%"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "v${record.editVersion} · Non-destructive",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                            TextButton(onClick = {
                                activeRecipeId = "clean"
                                activeRecipeName = "Original"
                                params = FilmRecipeParams()
                                frame = FrameConfig()
                                rotationDegrees = 0
                                onRevertOriginal()
                            }) {
                                Icon(Icons.Outlined.History, contentDescription = null, tint = FilmAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Revert Original", color = FilmAmber, fontSize = 12.sp)
                            }
                        }
                    }
                    1 -> Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilmSlider("Filter Intensity", params.intensity, 0f..1f, { params = params.copy(intensity = it) }, "${(params.intensity * 100).toInt()}%")
                        FilmSlider("Exposure", params.exposure, -1.5f..1.5f, { params = params.copy(exposure = it) }, String.format(Locale.US, "%+.2f EV", params.exposure))
                        FilmSlider("Contrast", params.contrast, -1f..1f, { params = params.copy(contrast = it) }, "${(params.contrast * 100).toInt()}")
                        FilmSlider("Shadow Fade", params.fade, 0f..1f, { params = params.copy(fade = it) }, "${(params.fade * 100).toInt()}%")
                        FilmSlider("Warmth", params.temperature, -1f..1f, { params = params.copy(temperature = it) }, "${(params.temperature * 100).toInt()}")
                        FilmSlider("Tint", params.tint, -1f..1f, { params = params.copy(tint = it) }, "${(params.tint * 100).toInt()}")
                        FilmSlider("Saturation", params.saturation, 0f..1.8f, { params = params.copy(saturation = it) }, "${(params.saturation * 100).toInt()}%")
                    }
                    2 -> Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilmSlider("Pastel Wash", params.pastelWash, 0f..1f, { params = params.copy(pastelWash = it) }, "${(params.pastelWash * 100).toInt()}%")
                        FilmSlider("Glow / Halation", params.glowHalation, 0f..1f, { params = params.copy(glowHalation = it) }, "${(params.glowHalation * 100).toInt()}%")
                        FilmSlider("Film Grain", params.grainAmount, 0f..1f, { params = params.copy(grainAmount = it) }, "${(params.grainAmount * 100).toInt()}%")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GrainSize.entries.forEach { sz ->
                                SeonChip(sz.label, params.grainSize == sz, { params = params.copy(grainSize = sz) })
                            }
                        }
                        FilmSlider("CCD Fringe", params.chromaticAberration, 0f..1f, { params = params.copy(chromaticAberration = it) }, "${(params.chromaticAberration * 100).toInt()}%")
                        FilmSlider("Vignette", params.vignette, 0f..1f, { params = params.copy(vignette = it) }, "${(params.vignette * 100).toInt()}%")
                    }
                    3 -> Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LightLeakStyle.entries.forEach { lk ->
                                SeonChip(lk.label, params.lightLeakStyle == lk, { params = params.copy(lightLeakStyle = lk) })
                            }
                        }
                        if (params.lightLeakStyle != LightLeakStyle.NONE) {
                            FilmSlider("Leak Strength", params.lightLeakIntensity, 0f..1f, { params = params.copy(lightLeakIntensity = it) }, "${(params.lightLeakIntensity * 100).toInt()}%")
                        }
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DateStampStyle.entries.forEach { st ->
                                SeonChip(st.label, params.dateStampStyle == st, { params = params.copy(dateStampStyle = st) })
                            }
                        }
                        if (params.dateStampStyle != DateStampStyle.OFF) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DateStampPosition.entries.forEach { pos ->
                                    SeonChip(pos.label, params.dateStampPosition == pos, { params = params.copy(dateStampPosition = pos) })
                                }
                            }
                        }
                    }
                    4 -> Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FrameStyleSelector(
                            selectedStyle = frame.style,
                            onSelect = { style -> frame = frame.copy(style = style) }
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CaptionFontStyle.entries.forEach { f ->
                                SeonChip(f.label, frame.captionFont == f, { frame = frame.copy(captionFont = f) })
                            }
                        }
                        OutlinedTextField(
                            value = frame.caption,
                            onValueChange = { frame = frame.copy(caption = it.take(44)) },
                            label = { Text("Caption inside Polaroid") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSaveEdit(activeRecipeId, activeRecipeName, params, frame, rotationDegrees, false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Edit", color = WarmIvory)
                }
                Button(
                    onClick = { onSaveEdit(activeRecipeId, activeRecipeName, params, frame, rotationDegrees, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export Copy", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showSaveRecipeDialog) {
        SaveRecipeDialog(
            defaultName = "$activeRecipeName Edit",
            onDismiss = { showSaveRecipeDialog = false },
            onSave = { name, desc ->
                onSaveRecipe(name, desc, params, frame.style)
                showSaveRecipeDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Delete Photo?", color = WarmIvory) },
            text = { Text("This removes the vault original and edit history from SEON.", color = MutedSilver) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral, contentColor = Obsidian)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }
}
