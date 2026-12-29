package com.seon.camera.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.RggbChannelVector
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.Surface
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalZeroShutterLag
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.ZoomState
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.seon.camera.core.model.AspectRatioOption
import com.seon.camera.core.model.CameraCapabilities
import com.seon.camera.core.model.CaptureMode
import com.seon.camera.core.model.ExportResolutionOption
import com.seon.camera.core.model.FlashOption
import com.seon.camera.core.model.HistogramData
import com.seon.camera.core.model.PeakingColor
import com.seon.camera.core.model.ProControlsState
import com.seon.camera.core.model.WhiteBalancePreset
import com.seon.camera.engine.AnalysisEngine
import com.seon.camera.engine.ColorMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class CaptureResultFiles(
    val jpegFile: File,
    val rawDngFile: File?
)

/**
 * Hardened CameraX + Camera2Interop + Extensions + Video controller:
 * - Re-attaches PreviewView.surfaceProvider whenever returning from Settings/Gallery/Recipes
 *   (fixes the black-screen bug without unnecessary unbind/rebind flashes).
 * - Serialized Mutex bindCamera() prevents rapid-switch crashes & race conditions.
 * - Sharpness-prioritized AF convergence option reduces blurry captures across Camera2 HALs.
 * - True resolution strategies for Full/Hi-Res, Balanced, and Compact modes + explicit JPEG quality.
 * - Kelvin WB via Camera2 RGGB gains when supported, with safe native AWB fallback.
 * - Built-in CameraX VideoCapture<Recorder> saving MP4 clips to Movies/SEON.
 */
@OptIn(ExperimentalCamera2Interop::class, ExperimentalZeroShutterLag::class)
class SeonCameraController(
    private val context: Context,
    private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
) {
    private val tag = "SeonCamera"
    private val bindMutex = Mutex()

    private var cameraProvider: ProcessCameraProvider? = null
    private var extensionsManager: ExtensionsManager? = null
    private var camera: Camera? = null
    private var previewUseCase: Preview? = null
    private var imageCaptureUseCase: ImageCapture? = null
    private var videoCaptureUseCase: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private var boundPreviewViewRef: WeakReference<PreviewView>? = null
    private var boundLifecycleOwnerRef: WeakReference<LifecycleOwner>? = null
    private var activeZoomLiveData: LiveData<ZoomState>? = null
    private val zoomObserver = Observer<ZoomState> { state ->
        _zoomRatio.value = state.zoomRatio
    }
    private var lastBoundSessionKey: String? = null
    private var lastTapFocusTimestampMs: Long = 0L

    private val analyzer = AnalysisEngine(histBins = 64)
    private var yBuffer = ByteArray(0)
    private var uBuffer = ByteArray(0)
    private var vBuffer = ByteArray(0)

    private val peakingShort = 96
    private val peakingLong = 128
    private var peakingMask = ByteArray(peakingShort * peakingLong)
    private var peakingPixels = IntArray(peakingShort * peakingLong)
    private var reusablePeakingA: Bitmap? = null
    private var reusablePeakingB: Bitmap? = null
    private var flipPeakingBuffer = false

    private var lastAnalysisMs = 0L

    private val _capabilities = MutableStateFlow(CameraCapabilities())
    val capabilities: StateFlow<CameraCapabilities> = _capabilities.asStateFlow()

    private val _zoomRatio = MutableStateFlow(1f)
    val zoomRatio: StateFlow<Float> = _zoomRatio.asStateFlow()

    private val _histogram = MutableStateFlow(HistogramData())
    val histogram: StateFlow<HistogramData> = _histogram.asStateFlow()

    private val _peakingBitmap = MutableStateFlow<Bitmap?>(null)
    val peakingBitmap: StateFlow<Bitmap?> = _peakingBitmap.asStateFlow()

    private val _isCameraReady = MutableStateFlow(false)
    val isCameraReady: StateFlow<Boolean> = _isCameraReady.asStateFlow()

    private val _cameraError = MutableStateFlow<String?>(null)
    val cameraError: StateFlow<String?> = _cameraError.asStateFlow()

    private val _extensionFallbackNotice = MutableStateFlow<String?>(null)
    val extensionFallbackNotice: StateFlow<String?> = _extensionFallbackNotice.asStateFlow()

    private val _isRecordingVideo = MutableStateFlow(false)
    val isRecordingVideo: StateFlow<Boolean> = _isRecordingVideo.asStateFlow()

    private val _isVideoPaused = MutableStateFlow(false)
    val isVideoPaused: StateFlow<Boolean> = _isVideoPaused.asStateFlow()

    private val _recordingDurationMs = MutableStateFlow(0L)
    val recordingDurationMs: StateFlow<Long> = _recordingDurationMs.asStateFlow()

    private val _isFocusing = MutableStateFlow(false)
    val isFocusing: StateFlow<Boolean> = _isFocusing.asStateFlow()

    @Volatile
    private var hasOisSupport: Boolean = false

    @Volatile
    private var hasManualPostProcessing: Boolean = false

    @Volatile
    private var analyzeHistogram: Boolean = false

    @Volatile
    private var analyzePeaking: Boolean = false

    @Volatile
    private var peakingColor: PeakingColor = PeakingColor.CYAN

    @Volatile
    private var isFrontLens: Boolean = false

    @Volatile
    private var currentTargetRotation: Int = Surface.ROTATION_0

    private suspend fun ensureProvider(): ProcessCameraProvider? = runCatching {
        cameraProvider ?: ProcessCameraProvider.getInstance(context).await().also {
            cameraProvider = it
        }
    }.getOrElse {
        Log.e(tag, "Camera provider unavailable", it)
        _cameraError.value = "Unable to initialize camera service"
        null
    }

    private suspend fun ensureExtensionsManager(provider: ProcessCameraProvider): ExtensionsManager? {
        return extensionsManager ?: runCatching {
            ExtensionsManager.getInstanceAsync(context, provider).await().also {
                extensionsManager = it
            }
        }.getOrElse {
            Log.w(tag, "Extensions unavailable on this device: ${it.message}")
            null
        }
    }

    fun updateAnalysisFlags(
        histogramEnabled: Boolean,
        focusPeakingEnabled: Boolean,
        peakingColor: PeakingColor
    ) {
        this.analyzeHistogram = histogramEnabled
        this.analyzePeaking = focusPeakingEnabled
        this.peakingColor = peakingColor
        if (!focusPeakingEnabled) {
            _peakingBitmap.value = null
        }
    }

    fun updateCaptureRotation(surfaceRotation: Int) {
        currentTargetRotation = surfaceRotation
        runCatching {
            imageCaptureUseCase?.targetRotation = surfaceRotation
            videoCaptureUseCase?.targetRotation = surfaceRotation
        }
    }

    /**
     * Ensures the current PreviewView receives frames when returning from another screen
     * or from background/system settings without forcing a full hardware teardown.
     */
    fun reattachPreviewSurface(previewView: PreviewView, lifecycleOwner: LifecycleOwner): Boolean {
        val provider = cameraProvider ?: return false
        val preview = previewUseCase ?: return false
        val sameOwner = boundLifecycleOwnerRef?.get() === lifecycleOwner
        if (!sameOwner) return false
        val stillBound = runCatching { provider.isBound(preview) }.getOrDefault(false)
        if (!stillBound) return false

        val currentView = boundPreviewViewRef?.get()
        if (currentView !== previewView || !_isCameraReady.value) {
            runCatching {
                preview.surfaceProvider = previewView.surfaceProvider
                boundPreviewViewRef = WeakReference(previewView)
            }.onFailure {
                Log.w(tag, "Surface reattach failed: ${it.message}")
                return false
            }
        }
        return true
    }

    @SuppressLint("MissingPermission")
    suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        useFrontCamera: Boolean,
        captureMode: CaptureMode,
        aspectRatio: AspectRatioOption,
        flashOption: FlashOption,
        proState: ProControlsState,
        exportResolution: ExportResolutionOption = ExportResolutionOption.BALANCED,
        highQualityJpeg: Boolean = true,
        prioritizeSharpFocus: Boolean = true,
        forceRebind: Boolean = false,
        disableExtensions: Boolean = false
    ) = bindMutex.withLock {
        isFrontLens = useFrontCamera
        _cameraError.value = null

        val provider = ensureProvider() ?: return@withLock
        val baseSelector = when {
            useFrontCamera && provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                CameraSelector.DEFAULT_FRONT_CAMERA
            provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                CameraSelector.DEFAULT_BACK_CAMERA
            else -> CameraSelector.Builder().build()
        }

        val isVideoMode = captureMode == CaptureMode.VIDEO
        val requestedExtMode = if (disableExtensions) {
            ExtensionMode.NONE
        } else {
            when (captureMode) {
                CaptureMode.HDR -> ExtensionMode.HDR
                CaptureMode.NIGHT -> ExtensionMode.NIGHT
                CaptureMode.PORTRAIT -> ExtensionMode.BOKEH
                else -> ExtensionMode.NONE
            }
        }

        val isWide16x9 = aspectRatio == AspectRatioOption.RATIO_16_9
        val desiredCaptureKey = when (captureMode) {
            CaptureMode.VIDEO -> "VIDEO_${exportResolution.name}"
            CaptureMode.HI_RES -> "HIRES"
            CaptureMode.NIGHT -> "NIGHT"
            else -> "STD_${exportResolution.name}_${highQualityJpeg}_${prioritizeSharpFocus}"
        }
        val sessionKey = "${useFrontCamera}_${requestedExtMode}_${disableExtensions}_${isWide16x9}_${proState.rawDngEnabled}_${proState.stabilizationEnabled}_${desiredCaptureKey}"

        val sameOwner = boundLifecycleOwnerRef?.get() === lifecycleOwner
        val preview = previewUseCase
        val stillBound = preview != null && runCatching { provider.isBound(preview) }.getOrDefault(false)

        if (
            !forceRebind &&
            sameOwner &&
            stillBound &&
            camera != null &&
            lastBoundSessionKey == sessionKey &&
            ((isVideoMode && videoCaptureUseCase != null) || (!isVideoMode && imageCaptureUseCase != null))
        ) {
            // Always re-bind surfaceProvider if Compose recreated PreviewView (e.g. returning from Settings)
            if (boundPreviewViewRef?.get() !== previewView) {
                runCatching {
                    preview!!.surfaceProvider = previewView.surfaceProvider
                    boundPreviewViewRef = WeakReference(previewView)
                }
            }
            applyFlash(flashOption)
            applyProControls(proState, captureMode)
            _isCameraReady.value = true
            return@withLock
        }

        // Stop active video cleanly if switching away from video session
        if (_isRecordingVideo.value && !isVideoMode) {
            stopVideoRecording()
        }

        val extManager = if (!isVideoMode && requestedExtMode != ExtensionMode.NONE) {
            ensureExtensionsManager(provider)
        } else {
            extensionsManager
        }

        val supportsHdr = extManager?.let {
            runCatching { it.isExtensionAvailable(baseSelector, ExtensionMode.HDR) }.getOrDefault(false)
        } ?: false
        val supportsNight = extManager?.let {
            runCatching { it.isExtensionAvailable(baseSelector, ExtensionMode.NIGHT) }.getOrDefault(false)
        } ?: false
        val supportsPortrait = extManager?.let {
            runCatching { it.isExtensionAvailable(baseSelector, ExtensionMode.BOKEH) }.getOrDefault(false)
        } ?: false

        val useExtension = !isVideoMode && extManager != null &&
            requestedExtMode != ExtensionMode.NONE &&
            runCatching { extManager.isExtensionAvailable(baseSelector, requestedExtMode) }.getOrDefault(false)

        val effectiveSelector = if (useExtension) {
            _extensionFallbackNotice.value = null
            runCatching {
                extManager!!.getExtensionEnabledCameraSelector(baseSelector, requestedExtMode)
            }.getOrDefault(baseSelector)
        } else {
            _extensionFallbackNotice.value = when {
                captureMode == CaptureMode.HDR -> "Software HDR tuning"
                captureMode == CaptureMode.NIGHT -> "Low-light mode"
                captureMode == CaptureMode.PORTRAIT -> "Soft portrait mode"
                else -> null
            }
            baseSelector
        }

        val aspectStrategy = when (aspectRatio) {
            AspectRatioOption.RATIO_16_9 -> AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
            else -> AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
        }

        val previewResSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(aspectStrategy)
            .build()

        // Match ImageCapture ResolutionStrategy strictly to user's chosen resolution / Hi-Res mode
        val captureResStrategy = when {
            captureMode == CaptureMode.HI_RES || exportResolution == ExportResolutionOption.FULL ->
                ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY
            else -> {
                val targetW = exportResolution.captureTargetWidth
                val targetH = if (isWide16x9) (targetW * 9) / 16 else exportResolution.captureTargetHeight
                ResolutionStrategy(Size(targetW, targetH), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)
            }
        }
        val captureResSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(aspectStrategy)
            .setResolutionStrategy(captureResStrategy)
            .build()

        val analysisSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(Size(320, 240), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)
            )
            .build()

        val rotation = previewView.display?.rotation ?: currentTargetRotation
        currentTargetRotation = rotation

        // Detach previous ZoomState observer before unbinding
        activeZoomLiveData?.removeObserver(zoomObserver)
        activeZoomLiveData = null

        val preInfo = runCatching { provider.getCameraInfo(effectiveSelector) }.getOrNull()
        val canStabilizePreview = runCatching {
            preInfo != null && Preview.getPreviewCapabilities(preInfo).isStabilizationSupported
        }.getOrDefault(false)
        val supportsZsl = runCatching { preInfo?.isZslSupported == true }.getOrDefault(false)
        val supportsRawJpeg = runCatching {
            preInfo != null &&
                ImageCapture.getImageCaptureCapabilities(preInfo)
                    .supportedOutputFormats
                    .contains(ImageCapture.OUTPUT_FORMAT_RAW_JPEG)
        }.getOrDefault(false)

        val useRawJpeg = !isVideoMode && proState.rawDngEnabled && supportsRawJpeg && !useExtension

        fun buildPreview(enableStab: Boolean): Preview {
            return Preview.Builder()
                .setResolutionSelector(previewResSelector)
                .apply {
                    if (enableStab) setPreviewStabilizationEnabled(true)
                }
                .build()
                .also { it.surfaceProvider = previewView.surfaceProvider }
        }

        fun buildCapture(modeFlag: Int, rawJpeg: Boolean, useSelector: ResolutionSelector = captureResSelector): ImageCapture {
            val quality = if (highQualityJpeg) 97 else 90
            return ImageCapture.Builder()
                .setCaptureMode(modeFlag)
                .setJpegQuality(quality)
                .setResolutionSelector(useSelector)
                .setFlashMode(mapFlashMode(flashOption))
                .setTargetRotation(rotation)
                .apply {
                    if (rawJpeg) setOutputFormat(ImageCapture.OUTPUT_FORMAT_RAW_JPEG)
                }
                .build()
        }

        fun buildVideoCapture(useHighRes: Boolean): VideoCapture<Recorder> {
            val orderedQualities = when {
                useHighRes -> listOf(Quality.UHD, Quality.FHD, Quality.HD)
                exportResolution == ExportResolutionOption.COMPACT -> listOf(Quality.HD, Quality.FHD)
                else -> listOf(Quality.FHD, Quality.HD)
            }
            val recorder = Recorder.Builder()
                .setQualitySelector(
                    QualitySelector.fromOrderedList(
                        orderedQualities,
                        FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
                    )
                )
                .build()
            return VideoCapture.withOutput(recorder).apply {
                targetRotation = rotation
            }
        }

        fun buildAnalysis(): ImageAnalysis {
            return ImageAnalysis.Builder()
                .setResolutionSelector(analysisSelector)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                .build()
                .also { it.setAnalyzer(cameraExecutor) { image -> processAnalysisFrame(image) } }
        }

        var boundCamera: Camera? = null
        var finalPreview: Preview? = null
        var finalCapture: ImageCapture? = null
        var finalVideo: VideoCapture<Recorder>? = null

        val desiredCaptureMode = when {
            captureMode == CaptureMode.NIGHT ||
                captureMode == CaptureMode.HI_RES ||
                useRawJpeg ||
                prioritizeSharpFocus ->
                ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
            supportsZsl && !useExtension -> ImageCapture.CAPTURE_MODE_ZERO_SHUTTER_LAG
            else -> ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }

        val attempts: List<() -> Triple<Camera, Preview, Pair<ImageCapture?, VideoCapture<Recorder>?>>> = if (isVideoMode) {
            listOf(
                {
                    provider.unbindAll()
                    val p = buildPreview(proState.stabilizationEnabled && canStabilizePreview)
                    val v = buildVideoCapture(exportResolution == ExportResolutionOption.FULL)
                    val cam = provider.bindToLifecycle(lifecycleOwner, baseSelector, p, v)
                    Triple(cam, p, null to v)
                },
                {
                    provider.unbindAll()
                    val p = buildPreview(false)
                    val v = buildVideoCapture(false)
                    val cam = provider.bindToLifecycle(lifecycleOwner, baseSelector, p, v)
                    Triple(cam, p, null to v)
                },
                {
                    provider.unbindAll()
                    val p = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    val c = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                    val cam = provider.bindToLifecycle(lifecycleOwner, baseSelector, p, c)
                    Triple(cam, p, c to null)
                }
            )
        } else {
            listOf(
                {
                    provider.unbindAll()
                    val p = buildPreview(proState.stabilizationEnabled && canStabilizePreview && !useExtension)
                    val c = buildCapture(desiredCaptureMode, useRawJpeg)
                    // Histogram & focus peaking are PRO-only; omit ImageAnalysis during vendor
                    // extensions (especially PORTRAIT/BOKEH) because many OEM HALs stall or render black.
                    val cam = if (useExtension) {
                        provider.bindToLifecycle(lifecycleOwner, effectiveSelector, p, c)
                    } else {
                        val a = buildAnalysis()
                        provider.bindToLifecycle(lifecycleOwner, effectiveSelector, p, c, a)
                    }
                    Triple(cam, p, c to null)
                },
                {
                    provider.unbindAll()
                    val p = buildPreview(false)
                    val c = buildCapture(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY, false, previewResSelector)
                    val a = buildAnalysis()
                    val cam = provider.bindToLifecycle(lifecycleOwner, baseSelector, p, c, a)
                    Triple(cam, p, c to null)
                },
                {
                    provider.unbindAll()
                    val p = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    val c = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setFlashMode(mapFlashMode(flashOption))
                        .build()
                    val cam = provider.bindToLifecycle(lifecycleOwner, baseSelector, p, c)
                    Triple(cam, p, c to null)
                }
            )
        }

        var lastError: Throwable? = null
        for ((tier, attempt) in attempts.withIndex()) {
            val result = runCatching { attempt() }
            if (result.isSuccess) {
                val (cam, prev, mediaPair) = result.getOrThrow()
                boundCamera = cam
                finalPreview = prev
                finalCapture = mediaPair.first
                finalVideo = mediaPair.second
                if (tier > 0) Log.w(tag, "Camera bound using fallback tier $tier")
                break
            } else {
                lastError = result.exceptionOrNull()
                Log.w(tag, "Bind attempt tier $tier failed: ${lastError?.message}")
            }
        }

        if (boundCamera == null || finalPreview == null) {
            Log.e(tag, "All camera bind attempts failed", lastError)
            _isCameraReady.value = false
            _cameraError.value = "Camera unavailable: ${lastError?.localizedMessage ?: "please retry"}"
            return@withLock
        }

        camera = boundCamera
        previewUseCase = finalPreview
        imageCaptureUseCase = finalCapture
        videoCaptureUseCase = finalVideo
        boundPreviewViewRef = WeakReference(previewView)
        boundLifecycleOwnerRef = WeakReference(lifecycleOwner)
        lastBoundSessionKey = sessionKey

        val zoomData = boundCamera.cameraInfo.zoomState
        activeZoomLiveData = zoomData
        zoomData.observe(lifecycleOwner, zoomObserver)

        readCapabilities(
            boundCamera = boundCamera,
            supportsHdr = supportsHdr,
            supportsNight = supportsNight,
            supportsPortrait = supportsPortrait,
            supportsRawDng = supportsRawJpeg,
            supportsZsl = supportsZsl,
            supportsStabilization = canStabilizePreview
        )

        applyFlash(flashOption)
        applyProControls(proState, captureMode)
        _isCameraReady.value = true
    }

    private fun readCapabilities(
        boundCamera: Camera,
        supportsHdr: Boolean,
        supportsNight: Boolean,
        supportsPortrait: Boolean,
        supportsRawDng: Boolean,
        supportsZsl: Boolean,
        supportsStabilization: Boolean
    ) {
        val info = boundCamera.cameraInfo
        val c2Info = runCatching { Camera2CameraInfo.from(info) }.getOrNull()

        val isoRange = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
        }.getOrNull()
        val expRange = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
        }.getOrNull()
        val minFocus = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE)
        }.getOrNull() ?: 0f
        val hwCaps = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
        }.getOrNull() ?: IntArray(0)
        val oisModes = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
        }.getOrNull() ?: IntArray(0)
        val focalLengths = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
        }.getOrNull()
        val physSize = runCatching {
            c2Info?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
        }.getOrNull()
        val focal35mm = if (focalLengths != null && focalLengths.isNotEmpty() && physSize != null) {
            ColorMath.computeFocalLength35mm(
                focalLengthMm = focalLengths[0],
                sensorWidthMm = physSize.width,
                sensorHeightMm = physSize.height
            )
        } else 24

        hasOisSupport = oisModes.contains(CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_ON)
        hasManualPostProcessing = hwCaps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING)
        val hasManualSensor = hwCaps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)
        val hasRaw = supportsRawDng && hwCaps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)

        val evState = info.exposureState
        val evRange = evState.exposureCompensationRange
        val evStep = evState.exposureCompensationStep.toFloat().takeIf { it > 0f } ?: (1f / 3f)

        val zState = info.zoomState.value
        val minZoom = zState?.minZoomRatio ?: 1f
        val maxZoom = zState?.maxZoomRatio ?: 8f

        _capabilities.value = CameraCapabilities(
            isoMin = isoRange?.lower ?: 50,
            isoMax = isoRange?.upper ?: 3200,
            shutterMinNs = expRange?.lower ?: 250_000L,
            shutterMaxNs = expRange?.upper ?: 1_000_000_000L,
            evRangeMin = evRange.lower,
            evRangeMax = evRange.upper,
            evStep = evStep,
            minFocusDistance = minFocus,
            supportsManualSensor = hasManualSensor,
            supportsManualPostProcessing = hasManualPostProcessing,
            supportsRawDng = hasRaw,
            supportsZsl = supportsZsl,
            supportsPreviewStabilization = supportsStabilization || hasOisSupport,
            supportsHdrExtension = supportsHdr,
            supportsNightExtension = supportsNight,
            supportsPortraitExtension = supportsPortrait,
            minZoomRatio = minZoom,
            maxZoomRatio = maxZoom,
            hasUltraWide = minZoom < 0.9f,
            hasFlash = info.hasFlashUnit(),
            focalLength35mmEquiv = focal35mm
        )
    }

    fun applyFlash(option: FlashOption) {
        runCatching {
            imageCaptureUseCase?.flashMode = mapFlashMode(option)
            if (_capabilities.value.hasFlash) {
                camera?.cameraControl?.enableTorch(option == FlashOption.TORCH)
            }
        }
    }

    private fun mapFlashMode(option: FlashOption): Int = when (option) {
        FlashOption.OFF, FlashOption.TORCH -> ImageCapture.FLASH_MODE_OFF
        FlashOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashOption.ON -> ImageCapture.FLASH_MODE_ON
    }

    fun setZoomRatio(ratio: Float) {
        val caps = _capabilities.value
        val clamped = ratio.coerceIn(caps.minZoomRatio, caps.maxZoomRatio)
        runCatching { camera?.cameraControl?.setZoomRatio(clamped) }
    }

    fun setExposureCompensation(evIndex: Int) {
        val caps = _capabilities.value
        val clamped = evIndex.coerceIn(caps.evRangeMin, caps.evRangeMax)
        runCatching { camera?.cameraControl?.setExposureCompensationIndex(clamped) }
    }

    fun tapToFocus(viewX: Float, viewY: Float, previewView: PreviewView, lockAf: Boolean = false) {
        val cam = camera ?: return
        runCatching {
            val factory = previewView.meteringPointFactory
            val point = factory.createPoint(viewX, viewY)
            val builder = FocusMeteringAction.Builder(
                point,
                FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
            )
            if (lockAf) {
                builder.disableAutoCancel()
            } else {
                builder.setAutoCancelDuration(5, TimeUnit.SECONDS)
            }
            lastTapFocusTimestampMs = System.currentTimeMillis()
            _isFocusing.value = true
            val future = cam.cameraControl.startFocusAndMetering(builder.build())
            future.addListener(
                { _isFocusing.value = false },
                ContextCompat.getMainExecutor(context)
            )
        }.onFailure {
            _isFocusing.value = false
        }
    }

    fun applyProControls(state: ProControlsState, captureMode: CaptureMode) {
        val boundCamera = camera ?: return
        val caps = _capabilities.value
        val c2Control = runCatching { Camera2CameraControl.from(boundCamera.cameraControl) }.getOrNull() ?: return

        runCatching {
            val builder = CaptureRequestOptions.Builder()

            if (hasOisSupport) {
                builder.setCaptureRequestOption(
                    CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE,
                    if (state.stabilizationEnabled) {
                        CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON
                    } else {
                        CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_OFF
                    }
                )
            }

            // Manual ISO / Shutter Speed when in PRO mode and supported
            val useManualAe = captureMode == CaptureMode.PRO &&
                caps.supportsManualSensor &&
                (state.iso != null || state.shutterSpeedNs != null)

            if (useManualAe) {
                builder.setCaptureRequestOption(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
                val iso = (state.iso ?: 200).coerceIn(caps.isoMin, caps.isoMax)
                val shutter = (state.shutterSpeedNs ?: 8_000_000L).coerceIn(caps.shutterMinNs, caps.shutterMaxNs)
                builder.setCaptureRequestOption(CaptureRequest.SENSOR_SENSITIVITY, iso)
                builder.setCaptureRequestOption(CaptureRequest.SENSOR_EXPOSURE_TIME, shutter)
            } else {
                builder.setCaptureRequestOption(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                builder.setCaptureRequestOption(CaptureRequest.CONTROL_AE_LOCK, state.aeLocked)
                setExposureCompensation(state.evIndex)
            }

            // Kelvin-based manual WB using RGGB gains when supported, else closest native AWB mode
            if (captureMode == CaptureMode.PRO && state.wbPreset == WhiteBalancePreset.KELVIN && hasManualPostProcessing) {
                val gains = ColorMath.kelvinToRggbGains(state.wbKelvin)
                builder.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_OFF)
                builder.setCaptureRequestOption(
                    CaptureRequest.COLOR_CORRECTION_MODE,
                    CaptureRequest.COLOR_CORRECTION_MODE_FAST
                )
                builder.setCaptureRequestOption(
                    CaptureRequest.COLOR_CORRECTION_GAINS,
                    RggbChannelVector(gains[0], gains[1], gains[2], gains[3])
                )
            } else {
                val awbMode = if (captureMode == CaptureMode.PRO) {
                    when (state.wbPreset) {
                        WhiteBalancePreset.AUTO -> CaptureRequest.CONTROL_AWB_MODE_AUTO
                        WhiteBalancePreset.KELVIN -> ColorMath.closestNativeAwbMode(state.wbKelvin)
                        WhiteBalancePreset.TUNGSTEN -> CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT
                        WhiteBalancePreset.FLUORESCENT -> CaptureRequest.CONTROL_AWB_MODE_FLUORESCENT
                        WhiteBalancePreset.DAYLIGHT -> CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT
                        WhiteBalancePreset.CLOUDY -> CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT
                        WhiteBalancePreset.SHADE -> CaptureRequest.CONTROL_AWB_MODE_SHADE
                    }
                } else {
                    CaptureRequest.CONTROL_AWB_MODE_AUTO
                }
                builder.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, awbMode)
                if (awbMode == CaptureRequest.CONTROL_AWB_MODE_AUTO) {
                    builder.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_LOCK, state.awbLocked)
                }
            }

            // Focus mode: respect manual focus, AF lock, and recent tap-to-focus lock
            val tapFocusRecent = (System.currentTimeMillis() - lastTapFocusTimestampMs) < 3500L
            when {
                captureMode == CaptureMode.PRO && state.manualFocusNormalized != null && caps.minFocusDistance > 0f -> {
                    builder.setCaptureRequestOption(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                    val diopters = (1f - state.manualFocusNormalized.coerceIn(0f, 1f)) * caps.minFocusDistance
                    builder.setCaptureRequestOption(CaptureRequest.LENS_FOCUS_DISTANCE, diopters)
                }
                state.afLocked -> {
                    builder.setCaptureRequestOption(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_AUTO)
                }
                !tapFocusRecent -> {
                    builder.setCaptureRequestOption(
                        CaptureRequest.CONTROL_AF_MODE,
                        if (captureMode == CaptureMode.VIDEO) {
                            CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO
                        } else {
                            CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
                        }
                    )
                }
            }

            c2Control.setCaptureRequestOptions(builder.build())
        }.onFailure {
            Log.w(tag, "Pro control apply skipped: ${it.message}")
        }
    }

    fun capturePhoto(
        jpegFile: File,
        rawFile: File?,
        mirrorFrontCamera: Boolean,
        prioritizeSharpFocus: Boolean = true,
        isManualFocus: Boolean = false,
        isAfLocked: Boolean = false,
        onCaptured: (Result<CaptureResultFiles>) -> Unit
    ) {
        val capture = imageCaptureUseCase ?: run {
            onCaptured(Result.failure(IllegalStateException("Camera is still warming up")))
            return
        }
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val previewView = boundPreviewViewRef?.get()
        val cam = camera

        // Always update targetRotation right before capture
        runCatching { capture.targetRotation = currentTargetRotation }

        val dispatched = AtomicBoolean(false)
        fun fireTakePicture() {
            if (!dispatched.compareAndSet(false, true)) return
            val metadata = ImageCapture.Metadata().apply {
                isReversedHorizontal = isFrontLens && mirrorFrontCamera
            }
            val jpegOptions = ImageCapture.OutputFileOptions.Builder(jpegFile)
                .setMetadata(metadata)
                .build()

            val shouldCaptureRaw = rawFile != null && capture.outputFormat == ImageCapture.OUTPUT_FORMAT_RAW_JPEG
            if (shouldCaptureRaw) {
                val rawOptions = ImageCapture.OutputFileOptions.Builder(rawFile!!).build()
                capture.takePicture(
                    rawOptions,
                    jpegOptions,
                    mainExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            onCaptured(Result.success(CaptureResultFiles(jpegFile, rawFile)))
                        }

                        override fun onError(exception: ImageCaptureException) {
                            runCatching { jpegFile.delete() }
                            runCatching { rawFile.delete() }
                            Log.e(tag, "RAW+JPEG capture failed", exception)
                            onCaptured(Result.failure(exception))
                        }
                    }
                )
            } else {
                capture.takePicture(
                    jpegOptions,
                    mainExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            onCaptured(Result.success(CaptureResultFiles(jpegFile, null)))
                        }

                        override fun onError(exception: ImageCaptureException) {
                            runCatching { jpegFile.delete() }
                            Log.e(tag, "JPEG capture failed", exception)
                            onCaptured(Result.failure(exception))
                        }
                    }
                )
            }
        }

        // Wait briefly for center AF convergence when sharpness priority is enabled (unless locked/manual)
        val shouldPreFocus = prioritizeSharpFocus &&
            !isManualFocus &&
            !isAfLocked &&
            cam != null &&
            previewView != null &&
            previewView.width > 0 &&
            previewView.height > 0 &&
            (System.currentTimeMillis() - lastTapFocusTimestampMs) > 2500L

        if (shouldPreFocus) {
            runCatching {
                val point = previewView!!.meteringPointFactory.createPoint(
                    previewView.width * 0.5f,
                    previewView.height * 0.5f
                )
                val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                    .setAutoCancelDuration(650, TimeUnit.MILLISECONDS)
                    .build()
                val future = cam!!.cameraControl.startFocusAndMetering(action)
                future.addListener({ fireTakePicture() }, mainExecutor)
                // Safety fallback timer so capture never stalls
                previewView.postDelayed({ fireTakePicture() }, 700L)
            }.onFailure {
                fireTakePicture()
            }
        } else {
            fireTakePicture()
        }
    }

    @SuppressLint("MissingPermission")
    fun startVideoRecording(
        withAudio: Boolean,
        onFinished: (Result<String>) -> Unit
    ) {
        val videoCap = videoCaptureUseCase ?: run {
            onFinished(Result.failure(IllegalStateException("Video mode is still warming up")))
            return
        }
        if (_isRecordingVideo.value) return

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "SEON_VID_$stamp.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SEON")
            }
        }
        val outputOptions = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(contentValues).build()

        val hasAudioPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        runCatching {
            val pending = videoCap.output.prepareRecording(context, outputOptions).apply {
                if (withAudio && hasAudioPerm) {
                    withAudioEnabled()
                }
            }
            activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> {
                        _isRecordingVideo.value = true
                        _isVideoPaused.value = false
                        _recordingDurationMs.value = 0L
                    }
                    is VideoRecordEvent.Status -> {
                        _recordingDurationMs.value = event.recordingStats.recordedDurationNanos / 1_000_000L
                    }
                    is VideoRecordEvent.Pause -> _isVideoPaused.value = true
                    is VideoRecordEvent.Resume -> _isVideoPaused.value = false
                    is VideoRecordEvent.Finalize -> {
                        _isRecordingVideo.value = false
                        _isVideoPaused.value = false
                        _recordingDurationMs.value = 0L
                        activeRecording = null
                        if (event.hasError()) {
                            onFinished(Result.failure(IllegalStateException("Recording error (${event.error})")))
                        } else {
                            onFinished(Result.success(event.outputResults.outputUri.toString()))
                        }
                    }
                }
            }
        }.onFailure { err ->
            _isRecordingVideo.value = false
            _isVideoPaused.value = false
            onFinished(Result.failure(err))
        }
    }

    fun togglePauseVideoRecording() {
        val rec = activeRecording ?: return
        runCatching {
            if (_isVideoPaused.value) rec.resume() else rec.pause()
        }
    }

    fun stopVideoRecording() {
        runCatching { activeRecording?.stop() }
        activeRecording = null
    }

    private fun processAnalysisFrame(image: ImageProxy) {
        try {
            val now = System.currentTimeMillis()
            if ((!analyzeHistogram && !analyzePeaking) || now - lastAnalysisMs < 95L) return
            lastAnalysisMs = now

            val yPlane = image.planes.getOrNull(0) ?: return
            val yCap = yPlane.buffer.remaining()
            if (yCap <= 0) return
            if (yBuffer.size < yCap) yBuffer = ByteArray(yCap)
            yPlane.buffer.rewind()
            yPlane.buffer.get(yBuffer, 0, yCap)

            if (analyzeHistogram) {
                val uPlane = image.planes.getOrNull(1)
                val vPlane = image.planes.getOrNull(2)
                var uArr: ByteArray? = null
                var vArr: ByteArray? = null
                var uvRowStride = 0
                var uvPixelStride = 1
                if (uPlane != null && vPlane != null) {
                    val uCap = uPlane.buffer.remaining()
                    val vCap = vPlane.buffer.remaining()
                    if (uCap > 0 && vCap > 0) {
                        if (uBuffer.size < uCap) uBuffer = ByteArray(uCap)
                        if (vBuffer.size < vCap) vBuffer = ByteArray(vCap)
                        uPlane.buffer.rewind()
                        uPlane.buffer.get(uBuffer, 0, uCap)
                        vPlane.buffer.rewind()
                        vPlane.buffer.get(vBuffer, 0, vCap)
                        uArr = uBuffer
                        vArr = vBuffer
                        uvRowStride = uPlane.rowStride
                        uvPixelStride = uPlane.pixelStride
                    }
                }
                _histogram.value = analyzer.computeHistogramFromYuv(
                    yBytes = yBuffer,
                    yRowStride = yPlane.rowStride,
                    uBytes = uArr,
                    vBytes = vArr,
                    uvRowStride = uvRowStride,
                    uvPixelStride = uvPixelStride,
                    width = image.width,
                    height = image.height,
                    sampleStep = 4
                )
            }

            if (analyzePeaking) {
                val rot = image.imageInfo.rotationDegrees
                val swap = rot == 90 || rot == 270
                val srcOutW = if (swap) peakingLong else peakingShort
                val srcOutH = if (swap) peakingShort else peakingLong
                val dstW = peakingShort
                val dstH = peakingLong

                if (peakingMask.size != srcOutW * srcOutH) {
                    peakingMask = ByteArray(srcOutW * srcOutH)
                }
                if (peakingPixels.size != dstW * dstH) {
                    peakingPixels = IntArray(dstW * dstH)
                }

                analyzer.computeFocusPeakingMask(
                    yBytes = yBuffer,
                    yRowStride = yPlane.rowStride,
                    srcWidth = image.width,
                    srcHeight = image.height,
                    outWidth = srcOutW,
                    outHeight = srcOutH,
                    edgeThreshold = 96,
                    outMask = peakingMask
                )

                val rgb = peakingColor.argb and 0x00FFFFFF
                for (sy in 0 until srcOutH) {
                    val srcRow = sy * srcOutW
                    for (sx in 0 until srcOutW) {
                        val intensity = peakingMask[srcRow + sx].toInt() and 0xFF
                        val dx: Int
                        val dy: Int
                        when (rot) {
                            90 -> {
                                dx = dstW - 1 - sy
                                dy = sx
                            }
                            270 -> {
                                dx = sy
                                dy = dstH - 1 - sx
                            }
                            180 -> {
                                dx = dstW - 1 - sx
                                dy = dstH - 1 - sy
                            }
                            else -> {
                                dx = sx
                                dy = sy
                            }
                        }
                        if (dx in 0 until dstW && dy in 0 until dstH) {
                            peakingPixels[dy * dstW + dx] = if (intensity > 0) {
                                val alpha = (intensity * 0.88f).toInt().coerceIn(80, 235)
                                (alpha shl 24) or rgb
                            } else {
                                Color.TRANSPARENT
                            }
                        }
                    }
                }

                flipPeakingBuffer = !flipPeakingBuffer
                val target = if (flipPeakingBuffer) {
                    reusablePeakingA?.takeIf { it.width == dstW && it.height == dstH }
                        ?: Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888).also { reusablePeakingA = it }
                } else {
                    reusablePeakingB?.takeIf { it.width == dstW && it.height == dstH }
                        ?: Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888).also { reusablePeakingB = it }
                }
                target.setPixels(peakingPixels, 0, dstW, 0, 0, dstW, dstH)
                _peakingBitmap.value = target
            }
        } catch (t: Throwable) {
            Log.w(tag, "Analysis frame skipped: ${t.message}")
        } finally {
            image.close()
        }
    }

    fun stepZoom(deltaRatio: Float) {
        setZoomRatio(_zoomRatio.value + deltaRatio)
    }

    fun release() {
        stopVideoRecording()
        activeZoomLiveData?.removeObserver(zoomObserver)
        activeZoomLiveData = null
        boundPreviewViewRef = null
        boundLifecycleOwnerRef = null
        previewUseCase = null
        imageCaptureUseCase = null
        videoCaptureUseCase = null
        lastBoundSessionKey = null
        runCatching { cameraProvider?.unbindAll() }
        reusablePeakingA?.recycle()
        reusablePeakingB?.recycle()
        reusablePeakingA = null
        reusablePeakingB = null
    }
}
