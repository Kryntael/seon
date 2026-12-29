package com.seon.camera.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CameraEnhance
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CropPortrait
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FilterVintage
import androidx.compose.material.icons.outlined.FlashAuto
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.HdrOn
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Portrait
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.RawOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seon.camera.camera.OrientationSensor
import com.seon.camera.core.model.AspectRatioOption
import com.seon.camera.core.model.CameraCapabilities
import com.seon.camera.core.model.CaptureMode
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FlashOption
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.core.model.ProControlsState
import com.seon.camera.core.model.ProDialType
import com.seon.camera.core.model.WhiteBalancePreset
import com.seon.camera.engine.ColorMath
import com.seon.camera.engine.LivePreviewShader
import com.seon.camera.ui.components.CompositionGridOverlay
import com.seon.camera.ui.components.CountdownOverlay
import com.seon.camera.ui.components.FocusPeakingOverlay
import com.seon.camera.ui.components.FocusReticleOverlay
import com.seon.camera.ui.components.LiveDateStampOverlay
import com.seon.camera.ui.components.LiveHistogramWidget
import com.seon.camera.ui.components.LiveLightLeakOverlay
import com.seon.camera.ui.components.ModeSwitcherStrip
import com.seon.camera.ui.components.RecipeStrip
import com.seon.camera.ui.components.SeonChip
import com.seon.camera.ui.components.ShutterBar
import com.seon.camera.ui.components.SpiritLevelOverlay
import com.seon.camera.ui.components.ZoomPillRow
import com.seon.camera.ui.state.CameraUiState
import com.seon.camera.ui.state.CameraViewModel
import com.seon.camera.ui.state.SeonDestination
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MintCcd
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.PeakingCyan
import com.seon.camera.ui.theme.ProGold
import com.seon.camera.ui.theme.SurfaceControl
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.TabularStyle
import com.seon.camera.ui.theme.WarmIvory
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    state: CameraUiState,
    recipes: List<FilmRecipe>,
    favoriteRecipeIds: Set<String> = emptySet(),
    latestThumbPath: String?
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(state.showLevel) {
        val sensor = if (state.showLevel) {
            OrientationSensor(context) { angle -> viewModel.updateRollAngle(angle) }.also { it.start() }
        } else null
        onDispose { sensor?.stop() }
    }

    val capabilities by viewModel.cameraController.capabilities.collectAsState()
    val zoomRatio by viewModel.cameraController.zoomRatio.collectAsState()
    val histogram by viewModel.cameraController.histogram.collectAsState()
    val peakingBitmap by viewModel.cameraController.peakingBitmap.collectAsState()
    val extNotice by viewModel.cameraController.extensionFallbackNotice.collectAsState()
    val cameraError by viewModel.cameraController.cameraError.collectAsState()
    val isRecordingVideo by viewModel.cameraController.isRecordingVideo.collectAsState()
    val isVideoPaused by viewModel.cameraController.isVideoPaused.collectAsState()
    val recordingDurationMs by viewModel.cameraController.recordingDurationMs.collectAsState()

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* audio records silently if denied */ }

    val isCameraReady by viewModel.cameraController.isCameraReady.collectAsState()
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var focusTimeoutTick by remember { mutableStateOf(0) }
    var showShutterFlash by remember { mutableStateOf(false) }
    var retryBindNonce by remember { mutableStateOf(0) }
    var disabledExtensionModes by remember { mutableStateOf(emptySet<CaptureMode>()) }

    LaunchedEffect(focusPoint, focusTimeoutTick) {
        if (focusPoint != null) {
            delay(2000L)
            focusPoint = null
        }
    }

    LaunchedEffect(state.shutterFlashPulse) {
        if (state.shutterFlashPulse > 0L) {
            showShutterFlash = true
            if (state.hapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(85L)
            showShutterFlash = false
        }
    }

    if (!hasCameraPermission) {
        PermissionGateScreen(
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
        )
        return
    }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // Reliably re-attach PreviewView surface or rebind whenever returning from Settings/background
    DisposableEffect(lifecycleOwner, previewView) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val reattached = viewModel.cameraController.reattachPreviewSurface(previewView, lifecycleOwner)
                if (!reattached) {
                    retryBindNonce++
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Rebind CameraX only when structural session config changes (0ms instant switch for PHOTO<->PRO & 4:3<->3:2<->1:1)
    val isWide16x9 = state.aspectRatio == AspectRatioOption.RATIO_16_9
    val isExtOrHiRes = when (state.captureMode) {
        CaptureMode.HDR, CaptureMode.NIGHT, CaptureMode.PORTRAIT, CaptureMode.HI_RES, CaptureMode.VIDEO -> state.captureMode
        else -> CaptureMode.PHOTO
    }
    val disableCurrentExtension = isExtOrHiRes in disabledExtensionModes
    LaunchedEffect(
        state.useFrontCamera,
        isExtOrHiRes,
        disableCurrentExtension,
        isWide16x9,
        state.proState.rawDngEnabled,
        state.proState.stabilizationEnabled,
        state.exportResolution,
        state.appSettings.highQualityJpeg,
        state.appSettings.prioritizeSharpFocus,
        retryBindNonce
    ) {
        if (isExtOrHiRes == CaptureMode.VIDEO && state.appSettings.videoWithAudio) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (!granted) audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        viewModel.cameraController.bindCamera(
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            useFrontCamera = state.useFrontCamera,
            captureMode = state.captureMode,
            aspectRatio = state.aspectRatio,
            flashOption = state.flashOption,
            proState = state.proState,
            exportResolution = state.exportResolution,
            highQualityJpeg = state.appSettings.highQualityJpeg,
            prioritizeSharpFocus = state.appSettings.prioritizeSharpFocus,
            forceRebind = retryBindNonce > 0,
            disableExtensions = disableCurrentExtension
        )
    }

    // Auto-fallback if a vendor extension (especially PORTRAIT/BOKEH) binds without throwing
    // but leaves PreviewView stuck in IDLE (black screen) for > 2.5s.
    val isExtensionMode = isExtOrHiRes == CaptureMode.PORTRAIT || isExtOrHiRes == CaptureMode.HDR || isExtOrHiRes == CaptureMode.NIGHT
    LaunchedEffect(isExtensionMode, isExtOrHiRes, isCameraReady, disableCurrentExtension, state.useFrontCamera) {
        if (isExtensionMode && isCameraReady && !disableCurrentExtension) {
            delay(2500L)
            if (previewView.previewStreamState.value != PreviewView.StreamState.STREAMING) {
                disabledExtensionModes = disabledExtensionModes + isExtOrHiRes
            }
        }
    }

    // Sync Pro controls instantly when toggling PHOTO <-> PRO without rebinding
    LaunchedEffect(state.captureMode) {
        viewModel.cameraController.applyProControls(state.proState, state.captureMode)
    }

    // Apply hardware-safe ColorMatrix RenderEffect cleanly (zero shader compile glitches on any GPU)
    val currentParamsState = rememberUpdatedState(state.activeParams)
    val liveFilterEnabledState = rememberUpdatedState(state.liveFilterPreview)
    DisposableEffect(previewView) {
        val listener = View.OnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && v.width > 0 && v.height > 0) {
                val p = currentParamsState.value
                v.setRenderEffect(
                    if (!liveFilterEnabledState.value || p.isNeutral()) null
                    else LivePreviewShader.buildRenderEffect(p, v.width.toFloat(), v.height.toFloat())
                )
            }
        }
        previewView.addOnLayoutChangeListener(listener)
        onDispose { previewView.removeOnLayoutChangeListener(listener) }
    }

    LaunchedEffect(state.activeParams, state.liveFilterPreview) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            previewView.setRenderEffect(
                if (!state.liveFilterPreview || state.activeParams.isNeutral()) null
                else LivePreviewShader.buildRenderEffect(
                    state.activeParams,
                    previewView.width.toFloat().coerceAtLeast(1f),
                    previewView.height.toFloat().coerceAtLeast(1f)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // === TOP BAR ===
            FlagshipTopBar(
                state = state,
                evStep = capabilities.evStep,
                onFlashClick = { viewModel.cycleFlash() },
                onPolaroidClick = { viewModel.togglePolaroidPreview() },
                onEvClick = { viewModel.toggleEvBar() },
                onResetEv = {
                    viewModel.updateProState { p -> p.copy(evIndex = 0) }
                    viewModel.showToast("EV reset to 0.0")
                },
                onFocusLockClick = { viewModel.toggleAll3ALock() },
                onQuickMenuClick = { viewModel.toggleQuickPanel() }
            )

            Spacer(Modifier.height(6.dp))

            // === FIXED VIEWFINDER STAGE (constant position & size in every mode) ===
            val frameRatio = when (state.aspectRatio) {
                AspectRatioOption.RATIO_4_3 -> 3f / 4f
                AspectRatioOption.RATIO_3_2 -> 2f / 3f
                AspectRatioOption.RATIO_16_9 -> 9f / 16f
                AspectRatioOption.RATIO_1_1 -> 1f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Obsidian),
                contentAlignment = Alignment.Center
            ) {
                val frameStyle = state.activeFrame.style
                val showPolaroidBorder = frameStyle != PolaroidFrameStyle.NONE

                Box(
                    modifier = Modifier
                        .padding(horizontal = if (showPolaroidBorder) 10.dp else 0.dp, vertical = if (showPolaroidBorder) 6.dp else 0.dp)
                        .clip(RoundedCornerShape(if (showPolaroidBorder) 6.dp else 0.dp))
                        .background(if (showPolaroidBorder) Color(frameStyle.bgHex) else Obsidian)
                        .padding(
                            start = if (showPolaroidBorder) 10.dp else 0.dp,
                            end = if (showPolaroidBorder) 10.dp else 0.dp,
                            top = if (showPolaroidBorder) 10.dp else 0.dp,
                            bottom = if (showPolaroidBorder) 38.dp else 0.dp
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .aspectRatio(frameRatio)
                            .clip(RoundedCornerShape(if (showPolaroidBorder) 3.dp else 0.dp))
                    ) {
                        val currentAfLocked by rememberUpdatedState(state.proState.afLocked)
                        val anyPanelOpen by rememberUpdatedState(
                            state.showQuickPanel || state.showMorePanel || state.showRecipeDrawer || state.showFilterBar || state.showEvBar
                        )

                        val scaleDetector = remember {
                            ScaleGestureDetector(
                                context,
                                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                                        val liveZoom = viewModel.cameraController.zoomRatio.value
                                        viewModel.cameraController.setZoomRatio(liveZoom * detector.scaleFactor)
                                        return true
                                    }
                                }
                            )
                        }

                        val gestureDetector = remember {
                            GestureDetector(
                                context,
                                object : GestureDetector.SimpleOnGestureListener() {
                                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                                        if (anyPanelOpen) {
                                            viewModel.closeOverlays()
                                            return true
                                        }
                                        focusPoint = Offset(e.x, e.y)
                                        focusTimeoutTick++
                                        viewModel.cameraController.tapToFocus(
                                            e.x,
                                            e.y,
                                            previewView,
                                            lockAf = currentAfLocked
                                        )
                                        return true
                                    }

                                    override fun onDoubleTap(e: MotionEvent): Boolean {
                                        viewModel.toggleCameraFacing()
                                        return true
                                    }

                                    override fun onFling(
                                        e1: MotionEvent?,
                                        e2: MotionEvent,
                                        velocityX: Float,
                                        velocityY: Float
                                    ): Boolean {
                                        if (anyPanelOpen) return false
                                        val dx = e2.x - (e1?.x ?: e2.x)
                                        val dy = e2.y - (e1?.y ?: e2.y)
                                        if (abs(dx) > abs(dy) * 1.4f && abs(dx) > 90f) {
                                            viewModel.cycleRecipe(if (dx < 0) 1 else -1)
                                            return true
                                        }
                                        return false
                                    }
                                }
                            )
                        }

                        AndroidView(
                            factory = {
                                previewView.apply {
                                    setOnTouchListener { v, event ->
                                        scaleDetector.onTouchEvent(event)
                                        if (!scaleDetector.isInProgress) {
                                            gestureDetector.onTouchEvent(event)
                                        }
                                        if (event.action == MotionEvent.ACTION_UP) v.performClick()
                                        true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Lightweight tint fallback for API 26–30 without RenderEffect
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && state.liveFilterPreview && !state.activeParams.isNeutral()) {
                            val tintAlpha = (0.06f + state.activeParams.pastelWash * 0.14f + state.activeParams.fade * 0.08f)
                                .coerceIn(0f, 0.24f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(state.activeRecipe.swatchPrimaryHex).copy(alpha = tintAlpha))
                            )
                        }

                        if (state.liveFilterPreview) {
                            LiveLightLeakOverlay(
                                style = state.activeParams.lightLeakStyle,
                                intensity = state.activeParams.lightLeakIntensity * state.activeParams.intensity
                            )
                            com.seon.camera.ui.components.LiveVignetteOverlay(
                                amount = state.activeParams.vignette * state.activeParams.intensity
                            )
                        }

                        if (state.captureMode == CaptureMode.PRO && state.proState.focusPeakingEnabled) {
                            FocusPeakingOverlay(bitmap = peakingBitmap)
                        }

                        CompositionGridOverlay(grid = state.gridOption)

                        if (state.showLevel && !state.showQuickPanel && !state.showMorePanel) {
                            SpiritLevelOverlayHost(rollAngleFlow = viewModel.rollAngleDegrees)
                        }

                        LiveDateStampOverlay(
                            style = state.activeParams.dateStampStyle,
                            position = state.activeParams.dateStampPosition
                        )

                        FocusReticleOverlay(position = focusPoint)

                        // Recipe swipe name banner
                        LaunchedEffect(state.recipeBannerName) {
                            if (state.recipeBannerName != null) {
                                delay(950L)
                                viewModel.clearRecipeBanner()
                            }
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.recipeBannerName != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Obsidian.copy(alpha = 0.72f))
                                    .border(0.8.dp, FilmAmber.copy(alpha = 0.75f), RoundedCornerShape(50))
                                    .padding(horizontal = 16.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = state.recipeBannerName.orEmpty().uppercase(),
                                    style = TabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                    color = WarmIvory
                                )
                            }
                        }

                        // Active status & recording badges
                        val failedJobsCount = state.processingJobs.count {
                            it.status == com.seon.camera.core.model.ProcessingJobStatus.FAILED
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isRecordingVideo) {
                                val totalSec = (recordingDurationMs / 1000L).toInt()
                                val mm = totalSec / 60
                                val ss = totalSec % 60
                                MiniBadge(
                                    text = if (isVideoPaused) String.format(Locale.US, "PAUSED %02d:%02d", mm, ss) else String.format(Locale.US, "● REC %02d:%02d", mm, ss),
                                    color = Color(0xFFEF4444)
                                )
                            }
                            if (state.proState.rawDngEnabled && capabilities.supportsRawDng && state.captureMode != CaptureMode.VIDEO) {
                                MiniBadge("RAW", ProGold)
                            }
                            if (state.proState.all3ALocked) {
                                MiniBadge("3A LOCK", ProGold)
                            }
                            if (capabilities.supportsZsl && state.captureMode == CaptureMode.PHOTO && !state.appSettings.prioritizeSharpFocus) {
                                MiniBadge("ZSL", MintCcd.copy(alpha = 0.8f))
                            }
                            if (state.developingCount > 0 || failedJobsCount > 0) {
                                Box(modifier = Modifier.clickable { viewModel.toggleQueueSheet(true) }) {
                                    MiniBadge(
                                        text = if (failedJobsCount > 0) "$failedJobsCount FAILED · TAP" else "DEVELOPING ${state.developingCount}…",
                                        color = if (failedJobsCount > 0) Color(0xFFEF6B63) else FilmAmber
                                    )
                                }
                            }
                            extNotice?.let { MiniBadge(it.uppercase(), FilmAmber) }
                        }

                        // Live Histogram in PRO mode
                        if (state.captureMode == CaptureMode.PRO && state.proState.showHistogram) {
                            LiveHistogramWidget(
                                data = histogram,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                        }

                        // Viewfinder bottom controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x99202022))
                                    .border(
                                        width = if (state.showRecipeDrawer) 1.5.dp else 0.dp,
                                        color = if (state.showRecipeDrawer) FilmAmber else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.toggleRecipeDrawer() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixHigh,
                                    contentDescription = "Tune film & Polaroid",
                                    tint = if (state.showRecipeDrawer) FilmAmber else Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            ZoomPillRow(
                                currentZoom = zoomRatio,
                                minZoom = capabilities.minZoomRatio,
                                maxZoom = capabilities.maxZoomRatio,
                                hasUltraWide = capabilities.hasUltraWide,
                                focalLength35mmEquiv = capabilities.focalLength35mmEquiv,
                                useFocalLengthLabels = state.appSettings.useFocalLengthLabels,
                                onSelectZoom = { viewModel.cameraController.setZoomRatio(it) }
                            )

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x99202022))
                                    .border(
                                        width = if (state.showFilterBar || !state.activeParams.isNeutral()) 1.2.dp else 0.dp,
                                        color = if (state.showFilterBar || !state.activeParams.isNeutral()) FilmAmber else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.toggleFilterBar() },
                                contentAlignment = Alignment.Center
                            ) {
                                TriCircleFilterIcon(
                                    tint = if (state.showFilterBar || !state.activeParams.isNeutral()) FilmAmber else Color.White
                                )
                            }
                        }

                        // Camera error fallback card
                        if (cameraError != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Obsidian.copy(alpha = 0.88f))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = cameraError.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmIvory,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { retryBindNonce++ },
                                        colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                                    ) {
                                        Text("Retry Camera", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        CountdownOverlay(secondsRemaining = state.countdownRemaining)

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showShutterFlash,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White.copy(alpha = 0.65f))
                            )
                        }
                    }

                    if (showPolaroidBorder) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.activeRecipe.name.uppercase(),
                                style = TabularStyle.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                                color = Color(frameStyle.textHex).copy(alpha = 0.68f)
                            )
                            Text(
                                text = state.activeFrame.caption.ifBlank { "tap magic icon to caption" },
                                fontSize = 10.sp,
                                color = Color(frameStyle.textHex).copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }

            // === LOWER CONTROL DECK (all expandable panels overlay here, never shifting the viewfinder) ===
            var showProfileInfo by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    com.seon.camera.ui.components.FilmCanisterSelector(
                        recipes = recipes,
                        activeRecipeId = state.activeRecipe.id,
                        hapticsEnabled = state.hapticFeedback,
                        onSelect = { viewModel.selectRecipe(it) },
                        onInfoClick = { showProfileInfo = true }
                    )

                    ShutterBar(
                        latestThumbPath = latestThumbPath,
                        isCapturing = state.isCapturing,
                        countdownActive = state.countdownRemaining > 0,
                        isVideoMode = state.captureMode == CaptureMode.VIDEO,
                        isRecording = isRecordingVideo,
                        isVideoPaused = isVideoPaused,
                        onGalleryClick = { viewModel.navigate(SeonDestination.Gallery) },
                        onShutterClick = { viewModel.triggerShutter() },
                        onPauseVideo = { viewModel.togglePauseVideo() },
                        onFlipCamera = { viewModel.toggleCameraFacing() }
                    )
                }

                // EV slider overlay (lower area)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showEvBar && !state.showQuickPanel && !state.showMorePanel,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceDark)
                            .border(1.dp, HairlineDark, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EV", style = TabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = FilmAmber)
                        Spacer(Modifier.width(8.dp))
                        Slider(
                            value = state.proState.evIndex.toFloat(),
                            onValueChange = {
                                val next = it.toInt()
                                if (next != state.proState.evIndex) {
                                    if (state.hapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.updateProState { p -> p.copy(evIndex = next) }
                                }
                            },
                            valueRange = capabilities.evRangeMin.toFloat()..capabilities.evRangeMax.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = FilmAmber,
                                activeTrackColor = FilmAmber,
                                inactiveTrackColor = HairlineDark
                            ),
                            modifier = Modifier.weight(1f).height(26.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            ColorMath.formatEv(state.proState.evIndex, capabilities.evStep),
                            style = TabularStyle.copy(fontSize = 11.sp),
                            color = WarmIvory
                        )
                    }
                }

                // PRO control deck overlay (anchored in lower area, leaving viewfinder locked)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.captureMode == CaptureMode.PRO && !state.showMorePanel && !state.showQuickPanel && !state.showFilterBar,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    ProControlDeck(
                        state = state,
                        capabilities = capabilities,
                        onSelectDial = { viewModel.selectProDial(it) },
                        onUpdatePro = { viewModel.updateProState(it) },
                        onToggle3ALock = { viewModel.toggleAll3ALock() },
                        onResetPro = { viewModel.resetManualPro() },
                        onCyclePeakingColor = { viewModel.cyclePeakingColor() }
                    )
                }

                // Filter tray overlay (lower area)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showFilterBar && !state.showMorePanel && !state.showQuickPanel,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(SurfaceDark)
                        .padding(vertical = 8.dp)
                ) {
                    RecipeStrip(
                        recipes = recipes,
                        activeRecipeId = state.activeRecipe.id,
                        favoriteRecipeIds = favoriteRecipeIds,
                        showHeader = true,
                        onAddNewClick = { viewModel.navigate(SeonDestination.Recipes) },
                        onSelect = { viewModel.selectRecipe(it) }
                    )
                }

                // Quick options overlay (lower area)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showQuickPanel,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    QuickOptionsCard(
                        state = state,
                        supportsRaw = capabilities.supportsRawDng,
                        onAspectClick = { viewModel.cycleAspectRatio() },
                        onSoftLightClick = { viewModel.toggleSoftScreenFlash() },
                        onAutoHdrClick = { viewModel.toggleAutoHdr() },
                        onTimerClick = { viewModel.cycleTimer() },
                        onRawClick = {
                            if (capabilities.supportsRawDng) {
                                viewModel.updateProState { p -> p.copy(rawDngEnabled = !p.rawDngEnabled) }
                            } else {
                                viewModel.showToast("RAW not supported on this lens")
                            }
                        },
                        onPolaroidClick = { viewModel.togglePolaroidPreview() },
                        onDateStampClick = {
                            val styles = DateStampStyle.entries
                            val next = styles[(styles.indexOf(state.activeParams.dateStampStyle) + 1) % styles.size]
                            viewModel.setDateStampStyle(next)
                        },
                        onSettingsClick = { viewModel.navigate(SeonDestination.Settings) }
                    )
                }

                // More modes overlay (lower area)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showMorePanel,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    MoreModesCard(
                        activeMode = state.captureMode,
                        onSelectMode = { viewModel.setCaptureMode(it) },
                        onSelectFilmPreset = { id, polaroid -> viewModel.activateModePreset(id, polaroid) },
                        onOpenRecipes = { viewModel.navigate(SeonDestination.Recipes) },
                        onOpenGallery = { viewModel.navigate(SeonDestination.Gallery) }
                    )
                }
            }

            ModeSwitcherStrip(
                activeMode = state.captureMode,
                morePanelOpen = state.showMorePanel,
                onSelectMode = { viewModel.setCaptureMode(it) },
                onToggleMore = { viewModel.toggleMorePanel() },
                onQuickPanelFromActive = { viewModel.toggleQuickPanel() },
                onOpenRecipes = { viewModel.navigate(SeonDestination.Recipes) }
            )

            Spacer(Modifier.height(10.dp))

            if (showProfileInfo) {
                com.seon.camera.ui.components.FilmProfileInfoDialog(
                    recipe = state.activeRecipe,
                    onDismiss = { showProfileInfo = false }
                )
            }
        }

        // Slide-up Processing Queue panel (progress, failures, retry)
        if (state.showQueueSheet) {
            ProcessingQueueDialog(
                jobs = state.processingJobs,
                onRetry = { viewModel.retryJob(it) },
                onDismissJob = { viewModel.dismissJob(it) },
                onClearDone = { viewModel.clearCompletedJobs() },
                onDismiss = { viewModel.toggleQueueSheet(false) }
            )
        }

        // Slide-up Film & Polaroid Tuner Sheet
        AnimatedVisibility(
            visible = state.showRecipeDrawer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            QuickRecipeSheet(
                state = state,
                onUpdateParams = { viewModel.updateActiveParams(it) },
                onUpdateFrame = { viewModel.updateActiveFrame(it) },
                onSaveAsRecipe = { name, desc ->
                    viewModel.saveCustomRecipe(name, desc, state.activeParams, state.activeFrame.style)
                    viewModel.toggleRecipeDrawer(false)
                },
                onResetToPreset = { viewModel.selectRecipe(state.activeRecipe) },
                onDismiss = { viewModel.toggleRecipeDrawer(false) }
            )
        }

        // Warm soft screen-flash ring light for dim café CCD selfies
        AnimatedVisibility(
            visible = state.screenFlashActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFF5E6).copy(alpha = 0.42f))
                    .border(34.dp, Color(0xFFFFF8EE))
            )
        }

        // One-time welcome onboarding card
        if (!state.appSettings.onboardingSeen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Obsidian.copy(alpha = 0.88f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(SurfaceDark)
                        .border(1.dp, HairlineDark, RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0E0E10))
                            .border(1.dp, FilmAmber.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.seon.camera.R.drawable.ic_launcher_foreground),
                            contentDescription = "SEON Logo",
                            modifier = Modifier.size(58.dp)
                        )
                    }
                    Text("Welcome to SEON", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = WarmIvory)
                    Text(
                        "18 analog film, CCD & Seoul café looks, Polaroid frames, real 35mm focal lengths, RAW+DNG Pro controls, and a non-destructive vault that always preserves your originals.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MutedSilver,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Tip: Swipe viewfinder to switch film · Double-tap EV to reset · Hold photo in editor to compare Original.",
                        fontSize = 11.sp,
                        color = FilmAmber,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.markOnboardingSeen() },
                        colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Shooting", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}

/**
 * Primary top camera control bar:
 * Left capsule: [Flash] [Polaroid/Glow] [EV +0.0]    Right: [3A Lock] [6-dots Quick Menu]
 */
@Composable
private fun FlagshipTopBar(
    state: CameraUiState,
    evStep: Float,
    onFlashClick: () -> Unit,
    onPolaroidClick: () -> Unit,
    onEvClick: () -> Unit,
    onResetEv: () -> Unit,
    onFocusLockClick: () -> Unit,
    onQuickMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left grouped capsule pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(SurfaceDark)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onFlashClick),
                contentAlignment = Alignment.Center
            ) {
                val (icon, tint) = when (state.flashOption) {
                    FlashOption.OFF -> Icons.Outlined.FlashOff to WarmIvory.copy(alpha = 0.85f)
                    FlashOption.AUTO -> Icons.Outlined.FlashAuto to WarmIvory
                    FlashOption.ON -> Icons.Outlined.FlashOn to FilmAmber
                    FlashOption.TORCH -> Icons.Outlined.Highlight to FilmAmber
                }
                Icon(icon, contentDescription = "Flash", tint = tint, modifier = Modifier.size(19.dp))
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPolaroidClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CropPortrait,
                    contentDescription = "Polaroid frame preview",
                    tint = if (state.polaroidPreviewEnabled) FilmAmber else WarmIvory.copy(alpha = 0.85f),
                    modifier = Modifier.size(19.dp)
                )
            }

            // EV amber pill (tap to toggle slider, double-tap to reset to 0.0)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .combinedClickable(
                        onClick = onEvClick,
                        onDoubleClick = onResetEv
                    )
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EV",
                    style = TabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = if (state.proState.evIndex != 0 || state.showEvBar) FilmAmber else MutedSilver
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = ColorMath.formatEv(state.proState.evIndex, evStep),
                    style = TabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = if (state.proState.evIndex != 0 || state.showEvBar) FilmAmber else WarmIvory
                )
            }
        }

        // Right floating circle buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (state.proState.all3ALocked) FilmAmber else SurfaceDark)
                    .clickable(onClick = onFocusLockClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CenterFocusStrong,
                    contentDescription = "3A Lock",
                    tint = if (state.proState.all3ALocked) Obsidian else WarmIvory,
                    modifier = Modifier.size(19.dp)
                )
            }

            // Quick options menu button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (state.showQuickPanel) Color.White else SurfaceDark)
                    .clickable(onClick = onQuickMenuClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = "Quick options",
                    tint = if (state.showQuickPanel) Obsidian else WarmIvory,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * Floating Quick Options card.
 */
@Composable
private fun QuickOptionsCard(
    state: CameraUiState,
    supportsRaw: Boolean,
    onAspectClick: () -> Unit,
    onSoftLightClick: () -> Unit,
    onAutoHdrClick: () -> Unit,
    onTimerClick: () -> Unit,
    onRawClick: () -> Unit,
    onPolaroidClick: () -> Unit,
    onDateStampClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xEB1A1A1C))
            .padding(horizontal = 16.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            QuickCircleTile("Aspect ratio", state.aspectRatio.label, false, onAspectClick) {
                Icon(Icons.Outlined.CropPortrait, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(22.dp))
            }
            QuickCircleTile("Soft light", null, state.softScreenFlash, onSoftLightClick) {
                Icon(
                    Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (state.softScreenFlash) Obsidian else WarmIvory,
                    modifier = Modifier.size(22.dp)
                )
            }
            QuickCircleTile("Auto HDR", null, state.autoHdrEnabled, onAutoHdrClick) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "HDR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.autoHdrEnabled) Obsidian else WarmIvory
                    )
                    Text(
                        if (state.autoHdrEnabled) "AUTO" else "OFF",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.autoHdrEnabled) Obsidian else MutedSilver
                    )
                }
            }
            QuickCircleTile(
                "Timer",
                if (state.timerOption.seconds > 0) state.timerOption.label else null,
                state.timerOption.seconds > 0,
                onTimerClick
            ) {
                Icon(
                    Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = if (state.timerOption.seconds > 0) Obsidian else WarmIvory,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            QuickCircleTile(
                "RAW DNG",
                null,
                state.proState.rawDngEnabled && supportsRaw,
                onRawClick
            ) {
                Icon(
                    Icons.Outlined.RawOn,
                    contentDescription = null,
                    tint = if (state.proState.rawDngEnabled && supportsRaw) Obsidian else WarmIvory.copy(alpha = if (supportsRaw) 1f else 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }
            QuickCircleTile("Polaroid", null, state.polaroidPreviewEnabled, onPolaroidClick) {
                Icon(
                    Icons.Outlined.CropPortrait,
                    contentDescription = null,
                    tint = if (state.polaroidPreviewEnabled) Obsidian else WarmIvory,
                    modifier = Modifier.size(22.dp)
                )
            }
            QuickCircleTile(
                "Date stamp",
                if (state.activeParams.dateStampStyle != DateStampStyle.OFF) state.activeParams.dateStampStyle.label else null,
                state.activeParams.dateStampStyle != DateStampStyle.OFF,
                onDateStampClick
            ) {
                Icon(
                    Icons.Outlined.DateRange,
                    contentDescription = null,
                    tint = if (state.activeParams.dateStampStyle != DateStampStyle.OFF) Obsidian else WarmIvory,
                    modifier = Modifier.size(21.dp)
                )
            }
            QuickCircleTile("Settings", null, false, onSettingsClick) {
                Icon(Icons.Outlined.Settings, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun QuickCircleTile(
    label: String,
    badge: String?,
    active: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (active) FilmAmber else SurfaceControl),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = badge ?: label,
            fontSize = 11.sp,
            color = WarmIvory,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Floating More Modes card.
 */
@Composable
private fun MoreModesCard(
    activeMode: CaptureMode,
    onSelectMode: (CaptureMode) -> Unit,
    onSelectFilmPreset: (recipeId: String, polaroid: Boolean) -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenGallery: () -> Unit
) {
    data class MoreTile(val label: String, val icon: ImageVector, val active: Boolean, val onClick: () -> Unit)

    val row1 = listOf(
        MoreTile("NIGHT", Icons.Outlined.Nightlight, activeMode == CaptureMode.NIGHT) { onSelectMode(CaptureMode.NIGHT) },
        MoreTile("HI-RES", Icons.Outlined.HighQuality, activeMode == CaptureMode.HI_RES) { onSelectMode(CaptureMode.HI_RES) },
        MoreTile("HDR", Icons.Outlined.HdrOn, activeMode == CaptureMode.HDR) { onSelectMode(CaptureMode.HDR) },
        MoreTile("PORTRAIT", Icons.Outlined.Portrait, activeMode == CaptureMode.PORTRAIT) { onSelectMode(CaptureMode.PORTRAIT) }
    )
    val row2 = listOf(
        MoreTile("POLAROID", Icons.Outlined.CropPortrait, false) { onSelectFilmPreset("polaroid_600", true) },
        MoreTile("35MM", Icons.Outlined.FilterVintage, false) { onSelectFilmPreset("hongdae_35mm", false) },
        MoreTile("CCD '03", Icons.Outlined.CameraEnhance, false) { onSelectFilmPreset("yeonnam_ccd", false) },
        MoreTile("CAFE", Icons.Outlined.AutoAwesome, false) { onSelectFilmPreset("seongsu_cafe", false) }
    )
    val row3 = listOf(
        MoreTile("VIDEO", androidx.compose.material.icons.Icons.Outlined.Videocam, activeMode == CaptureMode.VIDEO) { onSelectMode(CaptureMode.VIDEO) },
        MoreTile("RECIPES", Icons.Outlined.Tune, false, onOpenRecipes),
        MoreTile("FILM ROLL", Icons.Outlined.PhotoLibrary, false, onOpenGallery),
        MoreTile("RAW PRO", Icons.Outlined.RawOn, activeMode == CaptureMode.PRO) { onSelectMode(CaptureMode.PRO) }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xEB1A1A1C))
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        listOf(row1, row2, row3).forEach { tiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                tiles.forEach { tile ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = tile.onClick)
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = tile.icon,
                            contentDescription = tile.label,
                            tint = if (tile.active) FilmAmber else WarmIvory,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = tile.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp,
                            color = if (tile.active) FilmAmber else WarmIvory,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                repeat(4 - tiles.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Tri-circle filter icon.
 */
@Composable
private fun TriCircleFilterIcon(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val r = size.minDimension * 0.28f
        val stroke = Stroke(width = 1.4.dp.toPx())
        drawCircle(tint, radius = r, center = Offset(size.width * 0.50f, size.height * 0.34f), style = stroke)
        drawCircle(tint, radius = r, center = Offset(size.width * 0.33f, size.height * 0.64f), style = stroke)
        drawCircle(tint, radius = r, center = Offset(size.width * 0.67f, size.height * 0.64f), style = stroke)
    }
}

@Composable
private fun ProControlDeck(
    state: CameraUiState,
    capabilities: CameraCapabilities,
    onSelectDial: (ProDialType) -> Unit,
    onUpdatePro: ((ProControlsState) -> ProControlsState) -> Unit,
    onToggle3ALock: () -> Unit,
    onResetPro: () -> Unit,
    onCyclePeakingColor: () -> Unit
) {
    val pro = state.proState
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Obsidian)
            .padding(top = 8.dp, bottom = 2.dp)
    ) {
        val activeDial = state.activeProDial
        if (activeDial != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                when (activeDial) {
                    ProDialType.ISO -> {
                        val stops = remember(capabilities.isoMin, capabilities.isoMax) {
                            listOf<Int?>(null) + ColorMath.availableIsoValues(capabilities.isoMin, capabilities.isoMax)
                        }
                        val idx = stops.indexOf(pro.iso).coerceAtLeast(0)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("ISO", style = MaterialTheme.typography.labelSmall, color = MutedSilver, modifier = Modifier.width(34.dp))
                            Slider(
                                value = idx.toFloat(),
                                onValueChange = { onUpdatePro { p -> p.copy(iso = stops[it.toInt().coerceIn(0, stops.lastIndex)]) } },
                                valueRange = 0f..(stops.lastIndex.coerceAtLeast(1)).toFloat(),
                                steps = (stops.size - 2).coerceAtLeast(0),
                                colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ProGold),
                                modifier = Modifier.weight(1f).height(26.dp)
                            )
                            Text(ColorMath.formatIso(pro.iso), style = TabularStyle.copy(fontSize = 11.sp), color = ProGold, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
                        }
                    }
                    ProDialType.SHUTTER -> {
                        val stops = remember(capabilities.shutterMinNs, capabilities.shutterMaxNs) {
                            listOf<Long?>(null) + ColorMath.availableShutterValues(capabilities.shutterMinNs, capabilities.shutterMaxNs)
                        }
                        val idx = stops.indexOf(pro.shutterSpeedNs).coerceAtLeast(0)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("SS", style = MaterialTheme.typography.labelSmall, color = MutedSilver, modifier = Modifier.width(34.dp))
                            Slider(
                                value = idx.toFloat(),
                                onValueChange = { onUpdatePro { p -> p.copy(shutterSpeedNs = stops[it.toInt().coerceIn(0, stops.lastIndex)]) } },
                                valueRange = 0f..(stops.lastIndex.coerceAtLeast(1)).toFloat(),
                                steps = (stops.size - 2).coerceAtLeast(0),
                                colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ProGold),
                                modifier = Modifier.weight(1f).height(26.dp)
                            )
                            Text(ColorMath.formatShutterSpeed(pro.shutterSpeedNs), style = TabularStyle.copy(fontSize = 11.sp), color = ProGold, modifier = Modifier.width(46.dp), textAlign = TextAlign.End)
                        }
                    }
                    ProDialType.EV -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("EV", style = MaterialTheme.typography.labelSmall, color = MutedSilver, modifier = Modifier.width(34.dp))
                            Slider(
                                value = pro.evIndex.toFloat(),
                                onValueChange = { onUpdatePro { p -> p.copy(evIndex = it.toInt()) } },
                                valueRange = capabilities.evRangeMin.toFloat()..capabilities.evRangeMax.toFloat(),
                                colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ProGold),
                                modifier = Modifier.weight(1f).height(26.dp)
                            )
                            Text(ColorMath.formatEv(pro.evIndex, capabilities.evStep), style = TabularStyle.copy(fontSize = 11.sp), color = ProGold, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
                        }
                    }
                    ProDialType.WB -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WhiteBalancePreset.entries.forEach { preset ->
                                    SeonChip(
                                        text = if (preset == WhiteBalancePreset.KELVIN) "${pro.wbKelvin}K" else preset.label,
                                        selected = pro.wbPreset == preset,
                                        accentColor = ProGold,
                                        onClick = {
                                            onUpdatePro { p ->
                                                p.copy(
                                                    wbPreset = preset,
                                                    wbKelvin = when (preset) {
                                                        WhiteBalancePreset.AUTO -> 5500
                                                        WhiteBalancePreset.KELVIN -> p.wbKelvin
                                                        else -> preset.kelvin
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                            if (pro.wbPreset == WhiteBalancePreset.KELVIN) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = if (capabilities.supportsManualPostProcessing) "K" else "K*",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Slider(
                                        value = pro.wbKelvin.toFloat(),
                                        onValueChange = { k ->
                                            val snapped = ((k / 100f).toInt() * 100).coerceIn(2500, 8500)
                                            onUpdatePro { p -> p.copy(wbPreset = WhiteBalancePreset.KELVIN, wbKelvin = snapped) }
                                        },
                                        valueRange = 2500f..8500f,
                                        colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ProGold),
                                        modifier = Modifier.weight(1f).height(26.dp)
                                    )
                                    Text(
                                        text = "${pro.wbKelvin}K",
                                        style = TabularStyle.copy(fontSize = 11.sp),
                                        color = ProGold,
                                        modifier = Modifier.width(52.dp),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                    ProDialType.FOCUS -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            SeonChip(
                                text = if (pro.manualFocusNormalized == null) "AF" else "MF",
                                selected = pro.manualFocusNormalized != null,
                                accentColor = ProGold,
                                onClick = {
                                    onUpdatePro { p ->
                                        p.copy(manualFocusNormalized = if (p.manualFocusNormalized == null) 0.5f else null)
                                    }
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = pro.manualFocusNormalized ?: 0.5f,
                                onValueChange = { onUpdatePro { p -> p.copy(manualFocusNormalized = it) } },
                                valueRange = 0f..1f,
                                enabled = capabilities.minFocusDistance > 0f,
                                colors = SliderDefaults.colors(thumbColor = PeakingCyan, activeTrackColor = PeakingCyan),
                                modifier = Modifier.weight(1f).height(26.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProDialPill("ISO", ColorMath.formatIso(pro.iso), state.activeProDial == ProDialType.ISO) { onSelectDial(ProDialType.ISO) }
            ProDialPill("SS", ColorMath.formatShutterSpeed(pro.shutterSpeedNs), state.activeProDial == ProDialType.SHUTTER) { onSelectDial(ProDialType.SHUTTER) }
            ProDialPill("EV", ColorMath.formatEv(pro.evIndex, capabilities.evStep), state.activeProDial == ProDialType.EV) { onSelectDial(ProDialType.EV) }
            ProDialPill(
                "WB",
                if (pro.wbPreset == WhiteBalancePreset.KELVIN) "${pro.wbKelvin}K" else pro.wbPreset.label,
                state.activeProDial == ProDialType.WB
            ) { onSelectDial(ProDialType.WB) }
            ProDialPill("MF", if (pro.manualFocusNormalized == null) "AF" else "MAN", state.activeProDial == ProDialType.FOCUS) { onSelectDial(ProDialType.FOCUS) }
            SeonChip(if (pro.all3ALocked) "3A LOCK" else "3A", pro.all3ALocked, onToggle3ALock, accentColor = ProGold)
            SeonChip(
                "RAW",
                pro.rawDngEnabled && capabilities.supportsRawDng,
                { if (capabilities.supportsRawDng) onUpdatePro { it.copy(rawDngEnabled = !it.rawDngEnabled) } },
                accentColor = ProGold
            )
            SeonChip("HIST", pro.showHistogram, { onUpdatePro { it.copy(showHistogram = !it.showHistogram) } }, accentColor = MintCcd)
            SeonChip(
                if (pro.focusPeakingEnabled) "PEAK·${pro.peakingColor.label}" else "PEAK",
                pro.focusPeakingEnabled,
                { if (!pro.focusPeakingEnabled) onUpdatePro { it.copy(focusPeakingEnabled = true) } else onCyclePeakingColor() },
                accentColor = PeakingCyan
            )
            IconButton(onClick = onResetPro, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset Pro", tint = MutedSilver, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ProDialPill(label: String, value: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) FilmAmber.copy(alpha = 0.2f) else SurfaceDark)
            .border(1.dp, if (selected) FilmAmber else HairlineDark, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = MutedSilver)
        Text(value, style = TabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold), color = if (selected) FilmAmber else WarmIvory)
    }
}

@Composable
private fun MiniBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Obsidian.copy(alpha = 0.65f))
            .border(0.7.dp, color.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(text, style = TabularStyle.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold), color = color)
    }
}

@Composable
private fun SpiritLevelOverlayHost(rollAngleFlow: StateFlow<Float>) {
    val rollAngle by rollAngleFlow.collectAsState()
    SpiritLevelOverlay(rollDegrees = rollAngle)
}

@Composable
private fun PermissionGateScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SurfaceDark)
                    .border(1.5.dp, FilmAmber, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = FilmAmber, modifier = Modifier.size(34.dp))
            }
            Text("SEON Camera", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Allow camera access to capture 35mm film, CCD, Polaroid, and Pro RAW photos directly on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian),
                shape = RoundedCornerShape(50)
            ) {
                Text("Allow Camera", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun ProcessingQueueDialog(
    jobs: List<com.seon.camera.core.model.ProcessingJob>,
    onRetry: (String) -> Unit,
    onDismissJob: (String) -> Unit,
    onClearDone: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Processing Queue", color = WarmIvory, fontSize = 18.sp)
                if (jobs.any { it.status == com.seon.camera.core.model.ProcessingJobStatus.DONE }) {
                    androidx.compose.material3.TextButton(onClick = onClearDone) {
                        Text("Clear Done", color = FilmAmber, fontSize = 11.sp)
                    }
                }
            }
        },
        text = {
            if (jobs.isEmpty()) {
                Text("No active or failed tasks.", color = MutedSilver, fontSize = 13.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    jobs.take(8).forEach { job ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(job.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = WarmIvory, maxLines = 1, modifier = Modifier.weight(1f))
                                val statusColor = when (job.status) {
                                    com.seon.camera.core.model.ProcessingJobStatus.DONE -> MintCcd
                                    com.seon.camera.core.model.ProcessingJobStatus.FAILED -> Color(0xFFEF6B63)
                                    else -> FilmAmber
                                }
                                Text(job.status.name, style = TabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = statusColor)
                            }
                            if (job.status == com.seon.camera.core.model.ProcessingJobStatus.PROCESSING ||
                                job.status == com.seon.camera.core.model.ProcessingJobStatus.QUEUED
                            ) {
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { job.progress.coerceIn(0f, 1f) },
                                    color = FilmAmber,
                                    trackColor = HairlineDark,
                                    modifier = Modifier.fillMaxWidth().height(3.dp)
                                )
                            }
                            job.errorMessage?.let { err ->
                                Text(err, fontSize = 11.sp, color = Color(0xFFEF6B63))
                            }
                            if (job.status == com.seon.camera.core.model.ProcessingJobStatus.FAILED) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    androidx.compose.material3.TextButton(onClick = { onRetry(job.id) }) {
                                        Text("Retry", color = FilmAmber, fontSize = 11.sp)
                                    }
                                    androidx.compose.material3.TextButton(onClick = { onDismissJob(job.id) }) {
                                        Text("Dismiss", color = MutedSilver, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Close", color = FilmAmber)
            }
        }
    )
}

