package com.seon.camera.ui.state

import android.app.Application
import android.content.Intent
import android.media.MediaActionSound
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seon.camera.SeonApplication
import com.seon.camera.camera.SeonCameraController
import com.seon.camera.core.model.AppSettings
import com.seon.camera.core.model.AspectRatioOption
import com.seon.camera.core.model.CaptureMode
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.ExportResolutionOption
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.FlashOption
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.GridOption
import com.seon.camera.core.model.PeakingColor
import com.seon.camera.core.model.PhotoRecord
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.core.model.ProControlsState
import com.seon.camera.core.model.ProDialType
import com.seon.camera.core.model.ProcessingJob
import com.seon.camera.core.model.ProcessingJobStatus
import com.seon.camera.core.model.TimerOption
import com.seon.camera.core.model.VolumeButtonAction
import com.seon.camera.core.model.WhiteBalancePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

sealed class SeonDestination {
    data object Camera : SeonDestination()
    data object Gallery : SeonDestination()
    data class Editor(val photoId: String) : SeonDestination()
    data object Recipes : SeonDestination()
    data object Settings : SeonDestination()
}

data class CameraUiState(
    val destination: SeonDestination = SeonDestination.Camera,
    val captureMode: CaptureMode = CaptureMode.PHOTO,
    val useFrontCamera: Boolean = false,
    val mirrorFrontCamera: Boolean = true,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val flashOption: FlashOption = FlashOption.OFF,
    val timerOption: TimerOption = TimerOption.OFF,
    val gridOption: GridOption = GridOption.THIRDS,
    val showLevel: Boolean = true,
    val autoHdrEnabled: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val liveFilterPreview: Boolean = true,
    val volumeButtonAction: VolumeButtonAction = VolumeButtonAction.SHUTTER,
    val exportResolution: ExportResolutionOption = ExportResolutionOption.BALANCED,
    val activeRecipe: FilmRecipe,
    val activeParams: FilmRecipeParams,
    val activeFrame: FrameConfig = FrameConfig(),
    val polaroidPreviewEnabled: Boolean = false,
    val defaultPolaroidStyle: PolaroidFrameStyle = PolaroidFrameStyle.CLASSIC_WHITE,
    val showQuickPanel: Boolean = false,
    val showMorePanel: Boolean = false,
    val showFilterBar: Boolean = false,
    val showRecipeDrawer: Boolean = false,
    val showEvBar: Boolean = false,
    val showQueueSheet: Boolean = false,
    val activeProDial: ProDialType? = null,
    val proState: ProControlsState = ProControlsState(),
    val countdownRemaining: Int = 0,
    val isCapturing: Boolean = false,
    val developingCount: Int = 0,
    val processingJobs: List<ProcessingJob> = emptyList(),
    val shutterFlashPulse: Long = 0L,
    val screenFlashActive: Boolean = false,
    val toastMessage: String? = null,
    val recipeBannerName: String? = null,
    val clipboardEdit: Pair<FilmRecipeParams, FrameConfig>? = null,
    val hapticFeedback: Boolean = true,
    val randomLightLeakPerShot: Boolean = true,
    val softScreenFlash: Boolean = false,
    val appSettings: AppSettings = AppSettings()
)

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SeonApplication
    val recipeRepo = app.recipeRepository
    val photoRepo = app.photoLibraryRepository
    val settingsRepo = app.settingsRepository
    val mediaExporter = app.mediaExporter

    val cameraController = SeonCameraController(application, app.cameraExecutor)

    private val shutterSound: MediaActionSound? = runCatching {
        MediaActionSound().apply { load(MediaActionSound.SHUTTER_CLICK) }
    }.getOrNull()

    private val _rollAngleDegrees = MutableStateFlow(0f)
    val rollAngleDegrees: StateFlow<Float> = _rollAngleDegrees.asStateFlow()

    private val initialSettings = settingsRepo.settings.value
    private val initialRecipe = if (initialSettings.saveSessionState && initialSettings.preserveRecipeAndEffects) {
        recipeRepo.findById(initialSettings.lastRecipeId)
    } else {
        recipeRepo.findById("portra_400")
    }
    private val initialMode = if (initialSettings.saveSessionState && initialSettings.preserveShootingMode) {
        runCatching { CaptureMode.valueOf(initialSettings.lastModeName) }.getOrDefault(CaptureMode.PHOTO)
    } else {
        CaptureMode.PHOTO
    }
    private val initialDefaultPolaroid = runCatching {
        PolaroidFrameStyle.valueOf(initialSettings.defaultPolaroidStyleName)
    }.getOrDefault(PolaroidFrameStyle.CLASSIC_WHITE)
    private val initialPolaroidOn = initialSettings.saveSessionState && initialSettings.preservePolaroidFrame && initialSettings.polaroidPreviewEnabled
    private val initialDateStamp = runCatching {
        DateStampStyle.valueOf(initialSettings.dateStampStyleName)
    }.getOrDefault(DateStampStyle.OFF)
    private val initialEv = if (initialSettings.saveSessionState && initialSettings.preserveExposure) initialSettings.lastEvIndex else 0
    private val initialFront = initialSettings.saveSessionState && initialSettings.lastUseFrontCamera

    private val _uiState = MutableStateFlow(
        CameraUiState(
            captureMode = initialMode,
            useFrontCamera = initialFront,
            aspectRatio = runCatching { AspectRatioOption.valueOf(initialSettings.aspectRatioName) }
                .getOrDefault(AspectRatioOption.RATIO_4_3),
            gridOption = runCatching { GridOption.valueOf(initialSettings.gridName) }
                .getOrDefault(GridOption.THIRDS),
            mirrorFrontCamera = initialSettings.mirrorFrontCamera,
            showLevel = initialSettings.showLevel,
            autoHdrEnabled = initialSettings.autoHdrEnabled,
            shutterSoundEnabled = initialSettings.shutterSoundEnabled,
            liveFilterPreview = initialSettings.liveFilterPreview,
            volumeButtonAction = runCatching { VolumeButtonAction.valueOf(initialSettings.volumeActionName) }
                .getOrDefault(VolumeButtonAction.SHUTTER),
            exportResolution = runCatching { ExportResolutionOption.valueOf(initialSettings.exportResolutionName) }
                .getOrDefault(ExportResolutionOption.BALANCED),
            hapticFeedback = initialSettings.hapticFeedback,
            randomLightLeakPerShot = initialSettings.randomLightLeakPerShot,
            softScreenFlash = initialSettings.softScreenFlash,
            activeRecipe = initialRecipe,
            activeParams = if (initialSettings.preserveRecipeAndEffects && initialDateStamp != DateStampStyle.OFF) {
                initialRecipe.params.copy(dateStampStyle = initialDateStamp)
            } else {
                initialRecipe.params
            },
            defaultPolaroidStyle = initialDefaultPolaroid,
            activeFrame = FrameConfig(
                style = if (initialPolaroidOn) {
                    if (initialRecipe.defaultFrame != PolaroidFrameStyle.NONE) initialRecipe.defaultFrame else initialDefaultPolaroid
                } else {
                    PolaroidFrameStyle.NONE
                }
            ),
            polaroidPreviewEnabled = initialPolaroidOn,
            proState = ProControlsState(
                evIndex = initialEv,
                rawDngEnabled = initialSettings.preserveProAssistance && initialSettings.rawDngEnabled,
                stabilizationEnabled = initialSettings.stabilizationEnabled,
                showHistogram = initialSettings.preserveProAssistance && initialSettings.showHistogramInPro,
                focusPeakingEnabled = initialSettings.preserveProAssistance && initialSettings.showPeakingInPro
            ),
            appSettings = initialSettings
        )
    )
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _shareIntentEvents = MutableSharedFlow<Intent>(extraBufferCapacity = 1)
    val shareIntentEvents = _shareIntentEvents.asSharedFlow()

    val allRecipes: StateFlow<List<FilmRecipe>> = recipeRepo.allRecipes
    val customRecipes: StateFlow<List<FilmRecipe>> = recipeRepo.customRecipes
    val photos: StateFlow<List<PhotoRecord>> = photoRepo.records
    val libraryLoadWarning: StateFlow<String?> = photoRepo.loadWarning

    private val retryActions = ConcurrentHashMap<String, () -> Unit>()
    private var timerJob: Job? = null
    private var zoomRestored = false

    init {
        syncAnalysisFlags()
        val savedZoom = initialSettings.lastZoomRatio.takeIf { initialSettings.saveSessionState && it.isFinite() && it > 0.5f } ?: 1f
        viewModelScope.launch {
            cameraController.isCameraReady.collect { ready ->
                if (ready && !zoomRestored) {
                    zoomRestored = true
                    if (initialSettings.saveSessionState && abs(savedZoom - 1f) > 0.05f) {
                        cameraController.setZoomRatio(savedZoom)
                    }
                }
            }
        }
        viewModelScope.launch {
            var lastSaved = initialSettings.lastZoomRatio
            cameraController.zoomRatio.collectLatest { ratio ->
                if (!zoomRestored) return@collectLatest
                delay(400L)
                if (_uiState.value.appSettings.saveSessionState && abs(ratio - lastSaved) > 0.05f) {
                    lastSaved = ratio
                    persistSetting { it.copy(lastZoomRatio = ratio) }
                }
            }
        }
    }

    fun toggleQueueSheet(open: Boolean? = null) {
        val next = open ?: !_uiState.value.showQueueSheet
        _uiState.value = _uiState.value.copy(showQueueSheet = next)
    }

    fun clearLibraryWarning() {
        photoRepo.clearLoadWarning()
    }

    fun navigate(destination: SeonDestination) {
        _uiState.value = _uiState.value.copy(
            destination = destination,
            showQuickPanel = false,
            showMorePanel = false,
            showRecipeDrawer = false,
            showEvBar = false,
            showQueueSheet = false
        )
    }

    fun closeOverlays() {
        _uiState.value = _uiState.value.copy(
            showQuickPanel = false,
            showMorePanel = false,
            showRecipeDrawer = false,
            showEvBar = false,
            showQueueSheet = false
        )
    }

    fun toggleQuickPanel(open: Boolean? = null) {
        val next = open ?: !_uiState.value.showQuickPanel
        _uiState.value = _uiState.value.copy(
            showQuickPanel = next,
            showMorePanel = false,
            showRecipeDrawer = false,
            showFilterBar = false,
            showEvBar = false
        )
    }

    fun toggleMorePanel(open: Boolean? = null) {
        val next = open ?: !_uiState.value.showMorePanel
        _uiState.value = _uiState.value.copy(
            showMorePanel = next,
            showQuickPanel = false,
            showRecipeDrawer = false,
            showFilterBar = false,
            showEvBar = false
        )
    }

    fun toggleFilterBar(open: Boolean? = null) {
        val next = open ?: !_uiState.value.showFilterBar
        _uiState.value = _uiState.value.copy(
            showFilterBar = next,
            showQuickPanel = false,
            showMorePanel = false,
            showRecipeDrawer = false
        )
    }

    fun toggleEvBar() {
        _uiState.value = _uiState.value.copy(
            showEvBar = !_uiState.value.showEvBar,
            showQuickPanel = false,
            showMorePanel = false
        )
    }

    fun toggleRecipeDrawer(show: Boolean? = null) {
        val next = show ?: !_uiState.value.showRecipeDrawer
        _uiState.value = _uiState.value.copy(
            showRecipeDrawer = next,
            showQuickPanel = false,
            showMorePanel = false,
            showFilterBar = false
        )
    }

    fun setCaptureMode(mode: CaptureMode) {
        val current = _uiState.value
        _uiState.value = current.copy(
            captureMode = mode,
            showMorePanel = false,
            activeProDial = if (mode == CaptureMode.PRO) current.activeProDial else null
        )
        persistSetting { it.copy(lastModeName = mode.name) }
        syncAnalysisFlags()
        cameraController.applyProControls(_uiState.value.proState, mode)
    }

    fun selectRecipe(recipe: FilmRecipe, showBanner: Boolean = false) {
        val current = _uiState.value
        val frameStyle = if (current.polaroidPreviewEnabled) {
            if (recipe.defaultFrame != PolaroidFrameStyle.NONE) recipe.defaultFrame else current.defaultPolaroidStyle
        } else {
            PolaroidFrameStyle.NONE
        }
        _uiState.value = current.copy(
            activeRecipe = recipe,
            activeParams = recipe.params,
            activeFrame = current.activeFrame.copy(style = frameStyle),
            recipeBannerName = if (showBanner) recipe.name else current.recipeBannerName
        )
        persistSetting { it.copy(lastRecipeId = recipe.id) }
    }

    fun activateModePreset(recipeId: String, enablePolaroid: Boolean = false, frameStyle: PolaroidFrameStyle? = null) {
        val recipe = recipeRepo.findById(recipeId)
        val style = when {
            frameStyle != null -> frameStyle
            enablePolaroid && recipe.defaultFrame != PolaroidFrameStyle.NONE -> recipe.defaultFrame
            enablePolaroid -> _uiState.value.defaultPolaroidStyle
            else -> PolaroidFrameStyle.NONE
        }
        _uiState.value = _uiState.value.copy(
            captureMode = CaptureMode.PHOTO,
            activeRecipe = recipe,
            activeParams = recipe.params,
            polaroidPreviewEnabled = enablePolaroid,
            activeFrame = _uiState.value.activeFrame.copy(style = style),
            showMorePanel = false,
            recipeBannerName = recipe.name
        )
        persistSetting {
            it.copy(
                lastRecipeId = recipe.id,
                polaroidPreviewEnabled = enablePolaroid
            )
        }
    }

    fun updateActiveParams(transform: (FilmRecipeParams) -> FilmRecipeParams) {
        _uiState.value = _uiState.value.copy(
            activeParams = transform(_uiState.value.activeParams)
        )
    }

    fun updateActiveFrame(transform: (FrameConfig) -> FrameConfig) {
        val next = transform(_uiState.value.activeFrame)
        val previewOn = next.style != PolaroidFrameStyle.NONE
        _uiState.value = _uiState.value.copy(
            activeFrame = next,
            polaroidPreviewEnabled = previewOn
        )
        persistSetting { it.copy(polaroidPreviewEnabled = previewOn) }
    }

    fun togglePolaroidPreview() {
        val current = _uiState.value
        val enable = !current.polaroidPreviewEnabled
        val nextStyle = if (enable) {
            if (current.activeRecipe.defaultFrame != PolaroidFrameStyle.NONE) {
                current.activeRecipe.defaultFrame
            } else {
                current.defaultPolaroidStyle
            }
        } else {
            PolaroidFrameStyle.NONE
        }
        _uiState.value = current.copy(
            polaroidPreviewEnabled = enable,
            activeFrame = current.activeFrame.copy(style = nextStyle)
        )
        persistSetting { it.copy(polaroidPreviewEnabled = enable) }
        showToast(if (enable) "Polaroid frame ON" else "Polaroid frame OFF")
    }

    fun toggleCameraFacing() {
        val nextFront = !_uiState.value.useFrontCamera
        _uiState.value = _uiState.value.copy(
            useFrontCamera = nextFront,
            flashOption = if (nextFront) FlashOption.OFF else _uiState.value.flashOption
        )
        persistSetting { it.copy(lastUseFrontCamera = nextFront) }
    }

    fun cycleFlash() {
        val options = FlashOption.entries
        val next = options[(options.indexOf(_uiState.value.flashOption) + 1) % options.size]
        _uiState.value = _uiState.value.copy(flashOption = next)
        cameraController.applyFlash(next)
    }

    fun cycleTimer() {
        val options = TimerOption.entries
        val next = options[(options.indexOf(_uiState.value.timerOption) + 1) % options.size]
        _uiState.value = _uiState.value.copy(timerOption = next)
        showToast(if (next.seconds > 0) "Timer ${next.label}" else "Timer off")
    }

    fun cycleAspectRatio() {
        val options = AspectRatioOption.entries
        val next = options[(options.indexOf(_uiState.value.aspectRatio) + 1) % options.size]
        setAspectRatio(next)
    }

    fun setAspectRatio(option: AspectRatioOption) {
        _uiState.value = _uiState.value.copy(aspectRatio = option)
        persistSetting { it.copy(aspectRatioName = option.name) }
    }

    fun setGridOption(option: GridOption) {
        _uiState.value = _uiState.value.copy(gridOption = option)
        persistSetting { it.copy(gridName = option.name) }
    }

    fun setDateStampStyle(style: DateStampStyle) {
        _uiState.value = _uiState.value.copy(
            activeParams = _uiState.value.activeParams.copy(dateStampStyle = style)
        )
        persistSetting { it.copy(dateStampStyleName = style.name) }
    }

    fun setDefaultPolaroidStyle(style: PolaroidFrameStyle) {
        _uiState.value = _uiState.value.copy(
            defaultPolaroidStyle = style,
            activeFrame = if (_uiState.value.polaroidPreviewEnabled) {
                _uiState.value.activeFrame.copy(style = style)
            } else {
                _uiState.value.activeFrame
            }
        )
        persistSetting { it.copy(defaultPolaroidStyleName = style.name) }
    }

    fun setVolumeButtonAction(action: VolumeButtonAction) {
        _uiState.value = _uiState.value.copy(volumeButtonAction = action)
        persistSetting { it.copy(volumeActionName = action.name) }
    }

    fun setExportResolution(option: ExportResolutionOption) {
        _uiState.value = _uiState.value.copy(exportResolution = option)
        persistSetting { it.copy(exportResolutionName = option.name) }
    }

    fun toggleAutoHdr() {
        val next = !_uiState.value.autoHdrEnabled
        _uiState.value = _uiState.value.copy(
            autoHdrEnabled = next,
            captureMode = if (next && _uiState.value.captureMode == CaptureMode.HDR) CaptureMode.PHOTO else _uiState.value.captureMode
        )
        persistSetting { it.copy(autoHdrEnabled = next) }
        showToast(if (next) "Auto HDR ON" else "Auto HDR OFF")
    }

    fun toggleMirrorFrontCamera() {
        val next = !_uiState.value.mirrorFrontCamera
        _uiState.value = _uiState.value.copy(mirrorFrontCamera = next)
        persistSetting { it.copy(mirrorFrontCamera = next) }
    }

    fun toggleShutterSound() {
        val next = !_uiState.value.shutterSoundEnabled
        _uiState.value = _uiState.value.copy(shutterSoundEnabled = next)
        persistSetting { it.copy(shutterSoundEnabled = next) }
    }

    fun toggleLiveFilterPreview() {
        val next = !_uiState.value.liveFilterPreview
        _uiState.value = _uiState.value.copy(liveFilterPreview = next)
        persistSetting { it.copy(liveFilterPreview = next) }
    }

    fun toggleHapticFeedback() {
        val next = !_uiState.value.hapticFeedback
        _uiState.value = _uiState.value.copy(hapticFeedback = next)
        persistSetting { it.copy(hapticFeedback = next) }
    }

    fun toggleLevel() {
        val next = !_uiState.value.showLevel
        _uiState.value = _uiState.value.copy(showLevel = next)
        persistSetting { it.copy(showLevel = next) }
    }

    fun toggleRandomLightLeak() {
        val next = !_uiState.value.randomLightLeakPerShot
        _uiState.value = _uiState.value.copy(randomLightLeakPerShot = next)
        persistSetting { it.copy(randomLightLeakPerShot = next) }
    }

    fun toggleSoftScreenFlash() {
        val next = !_uiState.value.softScreenFlash
        _uiState.value = _uiState.value.copy(softScreenFlash = next)
        persistSetting { it.copy(softScreenFlash = next) }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        settingsRepo.update(transform)
        _uiState.value = _uiState.value.copy(appSettings = settingsRepo.settings.value)
    }

    fun restoreDefaults() {
        settingsRepo.resetDefaults()
        val d = AppSettings()
        val clean = recipeRepo.findById("clean")
        _uiState.value = _uiState.value.copy(
            captureMode = CaptureMode.PHOTO,
            aspectRatio = AspectRatioOption.RATIO_4_3,
            gridOption = GridOption.THIRDS,
            mirrorFrontCamera = d.mirrorFrontCamera,
            showLevel = d.showLevel,
            autoHdrEnabled = d.autoHdrEnabled,
            shutterSoundEnabled = d.shutterSoundEnabled,
            liveFilterPreview = d.liveFilterPreview,
            volumeButtonAction = VolumeButtonAction.SHUTTER,
            exportResolution = ExportResolutionOption.BALANCED,
            activeRecipe = clean,
            activeParams = clean.params,
            activeFrame = FrameConfig(),
            polaroidPreviewEnabled = false,
            defaultPolaroidStyle = PolaroidFrameStyle.CLASSIC_WHITE,
            hapticFeedback = d.hapticFeedback,
            randomLightLeakPerShot = d.randomLightLeakPerShot,
            softScreenFlash = d.softScreenFlash,
            proState = ProControlsState(),
            appSettings = d
        )
        cameraController.applyProControls(ProControlsState(), CaptureMode.PHOTO)
        syncAnalysisFlags()
        showToast("Settings restored to defaults")
    }

    private fun persistSetting(transform: (AppSettings) -> AppSettings) {
        settingsRepo.update(transform)
        _uiState.value = _uiState.value.copy(appSettings = settingsRepo.settings.value)
    }

    fun updateRollAngle(deg: Float) {
        if (kotlin.math.abs(_rollAngleDegrees.value - deg) > 0.3f) {
            _rollAngleDegrees.value = deg
        }
    }

    fun selectProDial(dial: ProDialType?) {
        _uiState.value = _uiState.value.copy(
            activeProDial = if (_uiState.value.activeProDial == dial) null else dial
        )
    }

    fun updateProState(transform: (ProControlsState) -> ProControlsState) {
        val next = transform(_uiState.value.proState)
        _uiState.value = _uiState.value.copy(proState = next)
        cameraController.applyProControls(next, _uiState.value.captureMode)
        syncAnalysisFlags()
        persistSetting {
            it.copy(
                rawDngEnabled = next.rawDngEnabled,
                stabilizationEnabled = next.stabilizationEnabled,
                showHistogramInPro = next.showHistogram,
                showPeakingInPro = next.focusPeakingEnabled,
                lastEvIndex = next.evIndex
            )
        }
    }

    fun toggleAll3ALock() {
        val lock = !_uiState.value.proState.all3ALocked
        updateProState { it.copy(aeLocked = lock, afLocked = lock, awbLocked = lock) }
        showToast(if (lock) "3A Locked (AE/AF/AWB)" else "3A Unlocked")
    }

    fun resetManualPro() {
        updateProState {
            it.copy(
                iso = null,
                shutterSpeedNs = null,
                evIndex = 0,
                wbPreset = WhiteBalancePreset.AUTO,
                manualFocusNormalized = null,
                aeLocked = false,
                afLocked = false,
                awbLocked = false
            )
        }
        showToast("Pro controls reset")
    }

    fun cyclePeakingColor() {
        val colors = PeakingColor.entries
        val next = colors[(colors.indexOf(_uiState.value.proState.peakingColor) + 1) % colors.size]
        updateProState { it.copy(peakingColor = next) }
    }

    fun cycleRecipe(delta: Int) {
        val list = allRecipes.value
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _uiState.value.activeRecipe.id }.coerceAtLeast(0)
        val nextIdx = (currentIdx + delta + list.size) % list.size
        selectRecipe(list[nextIdx], showBanner = true)
    }

    fun clearRecipeBanner() {
        _uiState.value = _uiState.value.copy(recipeBannerName = null)
    }

    fun handleShortcut(key: String) {
        when (key) {
            "cafe" -> {
                navigate(SeonDestination.Camera)
                selectRecipe(recipeRepo.findById("seongsu_cafe"), showBanner = true)
            }
            "polaroid" -> activateModePreset("polaroid_600", enablePolaroid = true, frameStyle = PolaroidFrameStyle.CLASSIC_WHITE)
            "pro" -> {
                navigate(SeonDestination.Camera)
                setCaptureMode(CaptureMode.PRO)
            }
            "gallery" -> navigate(SeonDestination.Gallery)
        }
    }

    private fun syncAnalysisFlags() {
        val state = _uiState.value
        val showHist = state.proState.showHistogram && state.captureMode == CaptureMode.PRO
        val peaking = state.proState.focusPeakingEnabled && state.captureMode == CaptureMode.PRO
        cameraController.updateAnalysisFlags(showHist, peaking, state.proState.peakingColor)
    }

    fun handleVolumeZoom(zoomIn: Boolean) {
        cameraController.stepZoom(if (zoomIn) 0.25f else -0.25f)
    }

    private fun upsertJob(job: ProcessingJob) {
        val current = _uiState.value.processingJobs.filterNot { it.id == job.id }
        val next = (listOf(job) + current).take(12)
        val activeCount = next.count {
            it.status == ProcessingJobStatus.QUEUED || it.status == ProcessingJobStatus.PROCESSING
        }
        _uiState.value = _uiState.value.copy(
            processingJobs = next,
            developingCount = activeCount
        )
    }

    private fun updateJob(id: String, transform: (ProcessingJob) -> ProcessingJob) {
        val next = _uiState.value.processingJobs.map { if (it.id == id) transform(it) else it }
        val activeCount = next.count {
            it.status == ProcessingJobStatus.QUEUED || it.status == ProcessingJobStatus.PROCESSING
        }
        _uiState.value = _uiState.value.copy(
            processingJobs = next,
            developingCount = activeCount
        )
    }

    fun retryJob(jobId: String) {
        val action = retryActions[jobId] ?: return
        action()
    }

    fun dismissJob(jobId: String) {
        retryActions.remove(jobId)
        val next = _uiState.value.processingJobs.filterNot { it.id == jobId }
        val activeCount = next.count {
            it.status == ProcessingJobStatus.QUEUED || it.status == ProcessingJobStatus.PROCESSING
        }
        _uiState.value = _uiState.value.copy(processingJobs = next, developingCount = activeCount)
    }

    fun clearCompletedJobs() {
        val next = _uiState.value.processingJobs.filter { it.status != ProcessingJobStatus.DONE }
        val activeCount = next.count {
            it.status == ProcessingJobStatus.QUEUED || it.status == ProcessingJobStatus.PROCESSING
        }
        _uiState.value = _uiState.value.copy(processingJobs = next, developingCount = activeCount)
    }

    fun toggleVideoRecording() {
        if (cameraController.isRecordingVideo.value) {
            cameraController.stopVideoRecording()
            return
        }
        cameraController.startVideoRecording(withAudio = _uiState.value.appSettings.videoWithAudio) { result ->
            result.onSuccess {
                showToast("Video saved to Movies/SEON")
            }.onFailure { err ->
                showToast("Video failed: ${err.message ?: "try again"}")
            }
        }
    }

    fun togglePauseVideo() {
        cameraController.togglePauseVideoRecording()
    }

    fun triggerShutter() {
        val state = _uiState.value
        if (state.captureMode == CaptureMode.VIDEO) {
            toggleVideoRecording()
            return
        }
        if (state.isCapturing) return

        if (state.countdownRemaining > 0) {
            timerJob?.cancel()
            _uiState.value = state.copy(countdownRemaining = 0)
            return
        }

        val seconds = state.timerOption.seconds
        if (seconds > 0) {
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                for (rem in seconds downTo 1) {
                    _uiState.value = _uiState.value.copy(countdownRemaining = rem)
                    delay(1000L)
                }
                _uiState.value = _uiState.value.copy(countdownRemaining = 0)
                performCapture()
            }
        } else {
            performCapture()
        }
    }

    private fun performCapture() {
        val state = _uiState.value
        val useScreenFlash = state.useFrontCamera && state.softScreenFlash
        if (useScreenFlash) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(screenFlashActive = true)
                delay(160L)
                executeHardwareCapture(_uiState.value)
            }
        } else {
            executeHardwareCapture(state)
        }
    }

    private fun executeHardwareCapture(state: CameraUiState) {
        val id = "seon_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        val originalFile = File(photoRepo.originalsDir, "$id.jpg")
        val caps = cameraController.capabilities.value
        val rawFile = if (state.proState.rawDngEnabled && caps.supportsRawDng) {
            File(photoRepo.rawDir, "$id.dng")
        } else null

        val snapshotRecipe = state.activeRecipe
        val snapshotParams = state.activeParams
        val snapshotFrame = state.activeFrame
        val snapshotLens = if (state.useFrontCamera) "Front" else "Back"
        val snapshotMode = state.captureMode.label
        val snapshotMaxDim = state.exportResolution.maxDim
        val snapshotJpegQuality = if (state.appSettings.highQualityJpeg) 96 else 90
        val snapshotFocal35mm = (caps.focalLength35mmEquiv * cameraController.zoomRatio.value).toInt().coerceIn(10, 400)
        val timestamp = System.currentTimeMillis()
        val renderSeed = if (state.randomLightLeakPerShot) {
            timestamp xor id.hashCode().toLong()
        } else {
            20261227L
        }

        if (state.shutterSoundEnabled) {
            runCatching { shutterSound?.play(MediaActionSound.SHUTTER_CLICK) }
        }

        _uiState.value = _uiState.value.copy(
            isCapturing = true,
            shutterFlashPulse = timestamp
        )

        cameraController.capturePhoto(
            jpegFile = originalFile,
            rawFile = rawFile,
            mirrorFrontCamera = state.mirrorFrontCamera,
            prioritizeSharpFocus = state.appSettings.prioritizeSharpFocus,
            isManualFocus = state.proState.manualFocusNormalized != null,
            isAfLocked = state.proState.afLocked
        ) { result ->
            _uiState.value = _uiState.value.copy(
                isCapturing = false,
                screenFlashActive = false
            )
            result.onSuccess { files ->
                enqueueDevelopJob(
                    id = id,
                    jpegFile = files.jpegFile,
                    rawFile = files.rawDngFile,
                    recipeId = snapshotRecipe.id,
                    recipeName = snapshotRecipe.name,
                    params = snapshotParams,
                    frameConfig = snapshotFrame,
                    lensFacing = snapshotLens,
                    captureMode = snapshotMode,
                    timestamp = timestamp,
                    renderSeed = renderSeed,
                    maxDim = snapshotMaxDim,
                    jpegQuality = snapshotJpegQuality,
                    focal35mm = snapshotFocal35mm
                )
            }.onFailure { err ->
                showToast("Capture failed: ${err.message ?: "try again"}")
            }
        }
    }

    private fun enqueueDevelopJob(
        id: String,
        jpegFile: File,
        rawFile: File?,
        recipeId: String,
        recipeName: String,
        params: FilmRecipeParams,
        frameConfig: FrameConfig,
        lensFacing: String,
        captureMode: String,
        timestamp: Long,
        renderSeed: Long,
        maxDim: Int,
        jpegQuality: Int,
        focal35mm: Int
    ) {
        val jobId = "dev_$id"
        retryActions[jobId] = {
            enqueueDevelopJob(
                id, jpegFile, rawFile, recipeId, recipeName, params, frameConfig,
                lensFacing, captureMode, timestamp, renderSeed, maxDim, jpegQuality, focal35mm
            )
        }
        upsertJob(
            ProcessingJob(
                id = jobId,
                label = "Developing $recipeName",
                progress = 0.15f,
                status = ProcessingJobStatus.PROCESSING
            )
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val settingsNow = _uiState.value.appSettings
                val useP3 = settingsNow.outputColorSpaceName == com.seon.camera.core.model.OutputColorSpaceOption.DISPLAY_P3.name
                val engineParams = if (settingsNow.colorEngineName == com.seon.camera.core.model.ColorEngineOption.DIGITAL.name) {
                    params.copy(
                        grainAmount = params.grainAmount * 0.35f,
                        glowHalation = params.glowHalation * 0.45f,
                        chromaticAberration = params.chromaticAberration * 0.25f
                    )
                } else params

                val existing = photoRepo.getById(id)
                val record = existing ?: mediaExporter.buildCapturedRecord(
                    id = id,
                    originalFile = jpegFile,
                    rawDngFile = rawFile,
                    mediaStoreUri = null,
                    recipeId = recipeId,
                    recipeName = recipeName,
                    params = engineParams,
                    frameConfig = frameConfig,
                    lensFacing = lensFacing,
                    captureMode = captureMode,
                    timestampMillis = timestamp,
                    renderSeed = renderSeed,
                    focalLength35mm = focal35mm
                )
                if (existing == null) photoRepo.insert(record)
                updateJob(jobId) { it.copy(progress = 0.55f) }

                val exportResult = mediaExporter.exportToGallery(
                    originalPath = jpegFile.absolutePath,
                    params = engineParams,
                    frameConfig = frameConfig,
                    recipeName = recipeName,
                    timestampMillis = timestamp,
                    seed = renderSeed,
                    maxDim = maxDim,
                    jpegQuality = jpegQuality,
                    useDisplayP3 = useP3
                )

                val exportedUri = exportResult.getOrElse { err ->
                    throw IllegalStateException(err.message ?: "Gallery export failed", err)
                }
                photoRepo.update(record.copy(mediaStoreUri = exportedUri.toString()))
                updateJob(jobId) { it.copy(progress = 0.85f) }

                var savedRaw = false
                if (rawFile != null && rawFile.exists() && settingsNow.exportRawNextToPhoto) {
                    mediaExporter.exportDngToGallery(rawFile, timestamp)
                        .onSuccess { savedRaw = true }
                        .onFailure { err -> showToast("RAW export failed: ${err.message}") }
                }
                retryActions.remove(jobId)
                updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                if (savedRaw) showToast("Saved JPEG + RAW DNG")
            } catch (t: Throwable) {
                val msg = t.message ?: "Processing error"
                updateJob(jobId) {
                    it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg)
                }
                showToast("Save error: $msg")
            }
        }
    }

    fun markOnboardingSeen() {
        persistSetting { it.copy(onboardingSeen = true) }
    }

    fun toggleFavoriteRecipe(recipeId: String) {
        persistSetting { s ->
            val next = if (recipeId in s.favoriteRecipeIds) {
                s.favoriteRecipeIds - recipeId
            } else {
                listOf(recipeId) + s.favoriteRecipeIds
            }
            s.copy(favoriteRecipeIds = next)
        }
    }

    fun moveRecipeOrder(recipeId: String, direction: Int, allIds: List<String>) {
        persistSetting { s ->
            val base = (s.recipeOrderIds.filter { it in allIds } + allIds.filterNot { it in s.recipeOrderIds }).toMutableList()
            val idx = base.indexOf(recipeId)
            val target = idx + direction
            if (idx >= 0 && target in base.indices) {
                val item = base.removeAt(idx)
                base.add(target, item)
            }
            s.copy(recipeOrderIds = base)
        }
    }

    fun importCubeLut(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val text = app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read .cube file")
                val fallback = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "LUT"
                com.seon.camera.engine.CubeLutParser.toRecipe(text, fallback, persistLut = true).getOrThrow()
            }.onSuccess { parsed ->
                val saved = recipeRepo.saveNewRecipe(
                    name = parsed.name,
                    description = parsed.description,
                    params = parsed.params,
                    swatchPrimaryHex = parsed.swatchPrimaryHex,
                    swatchSecondaryHex = parsed.swatchSecondaryHex,
                    idOverride = parsed.id
                )
                selectRecipe(saved, showBanner = true)
                showToast("Imported 3D LUT \"${saved.name}\"")
            }.onFailure { err ->
                showToast("LUT import failed: ${err.message ?: "invalid .cube file"}")
            }
        }
    }

    fun exportContactSheet(records: List<PhotoRecord>) {
        if (records.isEmpty()) {
            showToast("No photos to create contact sheet")
            return
        }
        val jobId = "sheet_${System.currentTimeMillis()}"
        retryActions[jobId] = { exportContactSheet(records) }
        upsertJob(ProcessingJob(jobId, "Creating 2×2 contact sheet", 0.25f, ProcessingJobStatus.PROCESSING))
        viewModelScope.launch {
            mediaExporter.exportContactSheet(records)
                .onSuccess {
                    retryActions.remove(jobId)
                    updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                    showToast("Contact sheet saved to Pictures/SEON")
                }
                .onFailure { err ->
                    val msg = err.message ?: "Contact sheet failed"
                    updateJob(jobId) { it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg) }
                    showToast(msg)
                }
        }
    }

    fun importPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            mediaExporter.importFromUri(uri)
                .onSuccess { record ->
                    navigate(SeonDestination.Editor(record.id))
                    showToast("Imported original safely")
                }
                .onFailure { err ->
                    showToast("Import failed: ${err.message ?: "check storage & format"}")
                }
        }
    }

    fun batchApplyRecipe(
        ids: Set<String>,
        recipe: FilmRecipe,
        alsoExport: Boolean
    ) {
        if (ids.isEmpty()) return
        val targets = photoRepo.records.value.filter { it.id in ids && !it.missingOriginal }
        if (targets.isEmpty()) {
            showToast("No valid photos selected")
            return
        }
        val jobId = "batch_${System.currentTimeMillis()}"
        val batchTag = "Batch · ${recipe.shortName}"
        retryActions[jobId] = { batchApplyRecipe(ids, recipe, alsoExport) }
        upsertJob(ProcessingJob(jobId, "Batch editing ${targets.size} photos", 0.05f, ProcessingJobStatus.PROCESSING))

        viewModelScope.launch(Dispatchers.IO) {
            var completed = 0
            var failed = 0
            val maxDim = _uiState.value.exportResolution.maxDim
            val jpegQuality = if (_uiState.value.appSettings.highQualityJpeg) 96 else 90

            targets.forEach { current ->
                runCatching {
                    val bumped = current.copy(
                        appliedRecipeId = recipe.id,
                        appliedRecipeName = recipe.name,
                        params = recipe.params,
                        batchGroup = batchTag,
                        editVersion = current.editVersion + 1,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                    val previewPath = mediaExporter.refreshPreview(bumped)
                    photoRepo.update(bumped.copy(previewPath = previewPath))
                    if (alsoExport) {
                        mediaExporter.exportToGallery(
                            originalPath = bumped.originalPath,
                            params = bumped.params,
                            frameConfig = bumped.frameConfig,
                            recipeName = bumped.appliedRecipeName,
                            timestampMillis = bumped.capturedAtMillis,
                            seed = bumped.renderSeed,
                            maxDim = maxDim,
                            jpegQuality = jpegQuality,
                            rotationDegrees = bumped.rotationDegrees
                        ).getOrThrow()
                    }
                }.onFailure { failed++ }
                completed++
                val frac = completed.toFloat() / targets.size.coerceAtLeast(1)
                updateJob(jobId) { it.copy(progress = frac) }
            }

            if (failed == 0) {
                retryActions.remove(jobId)
                updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                showToast("Updated ${targets.size} photos with ${recipe.name}")
            } else {
                updateJob(jobId) {
                    it.copy(
                        status = ProcessingJobStatus.FAILED,
                        errorMessage = "$failed of ${targets.size} failed"
                    )
                }
                showToast("Batch done: $failed failed")
            }
        }
    }

    fun deletePhotos(ids: Set<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val count = photoRepo.deleteMany(ids)
            showToast("Deleted $count photo${if (count == 1) "" else "s"}")
        }
    }

    fun setFavoritePhotos(ids: Set<String>, favorite: Boolean) {
        viewModelScope.launch {
            photoRepo.setFavoriteMany(ids, favorite)
            showToast(if (favorite) "Added to favorites" else "Removed from favorites")
        }
    }

    fun pruneMissingPhotos() {
        viewModelScope.launch {
            val removed = photoRepo.pruneMissingRecords()
            showToast(if (removed > 0) "Cleaned $removed missing entr${if (removed == 1) "y" else "ies"}" else "No missing entries found")
        }
    }

    fun rebuildMissingPreviews() {
        viewModelScope.launch {
            val rebuilt = mediaExporter.rebuildMissingPreviews()
            showToast(if (rebuilt > 0) "Repaired $rebuilt previews" else "All previews are healthy")
        }
    }

    fun backupVault(destUri: Uri) {
        val jobId = "backup_${System.currentTimeMillis()}"
        upsertJob(ProcessingJob(jobId, "Backing up originals & recipes", 0.25f, ProcessingJobStatus.PROCESSING))
        viewModelScope.launch {
            mediaExporter.createBackupZip(destUri, recipeRepo)
                .onSuccess { count ->
                    persistSetting { it.copy(lastBackupMillis = System.currentTimeMillis()) }
                    updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                    showToast("Backup complete ($count files saved)")
                }
                .onFailure { err ->
                    val msg = err.message ?: "Backup failed"
                    updateJob(jobId) { it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg) }
                    showToast("Backup failed: $msg")
                }
        }
    }

    fun restoreVault(srcUri: Uri) {
        val jobId = "restore_${System.currentTimeMillis()}"
        upsertJob(ProcessingJob(jobId, "Restoring backup archive", 0.25f, ProcessingJobStatus.PROCESSING))
        viewModelScope.launch {
            mediaExporter.restoreBackupZip(srcUri, recipeRepo)
                .onSuccess { count ->
                    updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                    showToast("Restore complete ($count items recovered)")
                }
                .onFailure { err ->
                    val msg = err.message ?: "Restore failed"
                    updateJob(jobId) { it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg) }
                    showToast("Restore failed: $msg")
                }
        }
    }

    fun saveNonDestructiveEdit(
        photoId: String,
        recipeId: String?,
        recipeName: String,
        params: FilmRecipeParams,
        frameConfig: FrameConfig,
        rotationDegrees: Int = 0,
        alsoExportToGallery: Boolean
    ) {
        val jobId = "edit_${photoId}_${System.currentTimeMillis()}"
        retryActions[jobId] = {
            saveNonDestructiveEdit(photoId, recipeId, recipeName, params, frameConfig, rotationDegrees, alsoExportToGallery)
        }
        viewModelScope.launch {
            val current = photoRepo.getById(photoId) ?: return@launch
            if (alsoExportToGallery) {
                upsertJob(ProcessingJob(jobId, "Exporting $recipeName", 0.25f, ProcessingJobStatus.PROCESSING))
            }
            try {
                val bumped = current.copy(
                    appliedRecipeId = recipeId,
                    appliedRecipeName = recipeName,
                    params = params,
                    frameConfig = frameConfig,
                    rotationDegrees = rotationDegrees,
                    editVersion = current.editVersion + 1,
                    updatedAtMillis = System.currentTimeMillis()
                )
                val newPreviewPath = mediaExporter.refreshPreview(bumped)
                val finalRecord = bumped.copy(previewPath = newPreviewPath)
                photoRepo.update(finalRecord)

                if (alsoExportToGallery) {
                    val useP3 = _uiState.value.appSettings.outputColorSpaceName == com.seon.camera.core.model.OutputColorSpaceOption.DISPLAY_P3.name
                    mediaExporter.exportToGallery(
                        originalPath = finalRecord.originalPath,
                        params = params,
                        frameConfig = frameConfig,
                        recipeName = recipeName,
                        timestampMillis = finalRecord.capturedAtMillis,
                        seed = finalRecord.renderSeed,
                        maxDim = _uiState.value.exportResolution.maxDim,
                        jpegQuality = if (_uiState.value.appSettings.highQualityJpeg) 96 else 90,
                        rotationDegrees = rotationDegrees,
                        useDisplayP3 = useP3
                    ).onSuccess {
                        retryActions.remove(jobId)
                        updateJob(jobId) { it.copy(progress = 1f, status = ProcessingJobStatus.DONE) }
                        showToast("Exported to Pictures/SEON")
                    }.onFailure { err ->
                        val msg = err.message ?: "Export failed"
                        updateJob(jobId) { it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg) }
                        showToast("Export failed: $msg")
                    }
                } else {
                    retryActions.remove(jobId)
                    showToast("Edit saved (original preserved)")
                }
            } catch (t: Throwable) {
                val msg = t.message ?: "Edit save failed"
                if (alsoExportToGallery) {
                    updateJob(jobId) { it.copy(status = ProcessingJobStatus.FAILED, errorMessage = msg) }
                }
                showToast(msg)
            }
        }
    }

    fun revertToOriginal(photoId: String) {
        saveNonDestructiveEdit(
            photoId = photoId,
            recipeId = "clean",
            recipeName = "Original",
            params = FilmRecipeParams(),
            frameConfig = FrameConfig(),
            rotationDegrees = 0,
            alsoExportToGallery = false
        )
    }

    fun sharePhoto(record: PhotoRecord) {
        viewModelScope.launch {
            mediaExporter.buildShareIntent(record)
                .onSuccess { intent -> _shareIntentEvents.tryEmit(intent) }
                .onFailure { err -> showToast("Share failed: ${err.message ?: "original missing"}") }
        }
    }

    fun copyEdit(params: FilmRecipeParams, frameConfig: FrameConfig) {
        _uiState.value = _uiState.value.copy(clipboardEdit = params to frameConfig)
        showToast("Edit copied")
    }

    fun toggleFavorite(photoId: String) {
        viewModelScope.launch { photoRepo.toggleFavorite(photoId) }
    }

    fun deletePhoto(photoId: String) {
        viewModelScope.launch {
            photoRepo.delete(photoId)
            showToast("Photo deleted")
        }
    }

    fun saveCustomRecipe(
        name: String,
        description: String,
        params: FilmRecipeParams,
        defaultFrame: PolaroidFrameStyle
    ) {
        viewModelScope.launch {
            val saved = recipeRepo.saveNewRecipe(
                name = name,
                description = description,
                params = params,
                defaultFrame = defaultFrame
            )
            selectRecipe(saved)
            showToast("Saved \"${saved.name}\"")
        }
    }

    fun duplicateRecipe(recipe: FilmRecipe) {
        viewModelScope.launch {
            recipeRepo.duplicateRecipe(recipe)
            showToast("Duplicated \"${recipe.name}\"")
        }
    }

    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeRepo.deleteRecipe(recipeId)
            if (_uiState.value.activeRecipe.id == recipeId) {
                selectRecipe(recipeRepo.findById("clean"))
            }
            persistSetting { s ->
                s.copy(
                    favoriteRecipeIds = s.favoriteRecipeIds - recipeId,
                    recipeOrderIds = s.recipeOrderIds - recipeId
                )
            }
            showToast("Recipe deleted")
        }
    }

    fun importRecipeJson(rawJson: String) {
        viewModelScope.launch {
            recipeRepo.importRecipeJson(rawJson)
                .onSuccess { recipe ->
                    selectRecipe(recipe)
                    showToast("Imported \"${recipe.name}\"")
                }
                .onFailure { err -> showToast("Invalid recipe JSON: ${err.message}") }
        }
    }

    fun exportRecipeJson(recipe: FilmRecipe): String = recipeRepo.exportRecipeJson(recipe)

    fun showToast(message: String) {
        _uiState.value = _uiState.value.copy(toastMessage = message)
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(toastMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        runCatching { shutterSound?.release() }
        cameraController.release()
    }
}

