package com.seon.camera.core.model

import kotlinx.serialization.Serializable

enum class CaptureMode(val label: String) {
    PRO("PRO"),
    PHOTO("PHOTO"),
    PORTRAIT("PORTRAIT"),
    VIDEO("VIDEO"),
    NIGHT("NIGHT"),
    HDR("HDR"),
    HI_RES("HI-RES")
}

enum class AspectRatioOption(val label: String, val ratioWidth: Int, val ratioHeight: Int) {
    RATIO_4_3("4:3", 4, 3),
    RATIO_3_2("3:2", 3, 2),
    RATIO_16_9("16:9", 16, 9),
    RATIO_1_1("1:1", 1, 1);

    fun portraitHeightOverWidth(): Float = ratioWidth.toFloat() / ratioHeight.toFloat()
}

enum class FlashOption(val label: String) {
    OFF("Off"),
    AUTO("Auto"),
    ON("On"),
    TORCH("Torch")
}

enum class TimerOption(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_5(5, "5s"),
    SEC_10(10, "10s")
}

enum class GridOption(val label: String) {
    OFF("None"),
    THIRDS("Grid"),
    GRID_4X4("4×4"),
    DIAGONAL("Diagonal lines"),
    GOLDEN_SPIRAL("Golden spiral")
}

enum class VolumeButtonAction(val label: String) {
    VOLUME("Volume"),
    SHUTTER("Shutter"),
    ZOOM("Zoom")
}

enum class ColorEngineOption(val label: String) {
    ANALOG("Analog"),
    DIGITAL("Digital")
}

enum class OutputColorSpaceOption(val label: String) {
    SRGB("sRGB"),
    DISPLAY_P3("Display P3")
}

enum class VolumeShutterKey(val label: String) {
    OFF("Off"),
    VOLUME_UP("Volume up"),
    VOLUME_DOWN("Volume down")
}

enum class PhotoFormatOption(val label: String) {
    JPEG("JPEG"),
    RAW_JPEG("RAW + JPEG")
}

enum class ExportResolutionOption(
    val label: String,
    val maxDim: Int,
    val captureTargetWidth: Int,
    val captureTargetHeight: Int
) {
    FULL("Hi-Res / Full (4096px)", 4096, 4032, 3024),
    BALANCED("Balanced (3072px)", 3072, 3072, 2304),
    COMPACT("Compact (2048px)", 2048, 2048, 1536)
}

enum class WhiteBalancePreset(val label: String, val kelvin: Int) {
    AUTO("AWB", 0),
    KELVIN("K", 5500),
    TUNGSTEN("3200K", 3200),
    FLUORESCENT("4000K", 4000),
    DAYLIGHT("5500K", 5500),
    CLOUDY("6500K", 6500),
    SHADE("7500K", 7500)
}

enum class PeakingColor(val label: String, val argb: Int) {
    CYAN("Cyan", 0xFF4FF2E2.toInt()),
    GOLD("Gold", 0xFFFFB800.toInt()),
    RED("Red", 0xFFFF5A5A.toInt()),
    WHITE("White", 0xFFFFFFFF.toInt())
}

enum class ProDialType(val label: String) {
    ISO("ISO"),
    SHUTTER("SS"),
    EV("EV"),
    WB("WB"),
    FOCUS("MF")
}

enum class GallerySortOrder(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    RECIPE("Recipe")
}

enum class ProcessingJobStatus {
    QUEUED,
    PROCESSING,
    DONE,
    FAILED
}

data class ProcessingJob(
    val id: String,
    val label: String,
    val progress: Float = 0f,
    val status: ProcessingJobStatus = ProcessingJobStatus.QUEUED,
    val errorMessage: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ProControlsState(
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val evIndex: Int = 0,
    val wbPreset: WhiteBalancePreset = WhiteBalancePreset.AUTO,
    val wbKelvin: Int = 5500,
    val manualFocusNormalized: Float? = null,
    val aeLocked: Boolean = false,
    val afLocked: Boolean = false,
    val awbLocked: Boolean = false,
    val rawDngEnabled: Boolean = false,
    val showHistogram: Boolean = true,
    val focusPeakingEnabled: Boolean = false,
    val peakingColor: PeakingColor = PeakingColor.CYAN,
    val stabilizationEnabled: Boolean = true
) {
    val all3ALocked: Boolean get() = aeLocked && afLocked && awbLocked
}

data class CameraCapabilities(
    val isoMin: Int = 50,
    val isoMax: Int = 3200,
    val shutterMinNs: Long = 250_000L,
    val shutterMaxNs: Long = 1_000_000_000L,
    val evRangeMin: Int = -6,
    val evRangeMax: Int = 6,
    val evStep: Float = 1f / 3f,
    val minFocusDistance: Float = 0f,
    val supportsManualSensor: Boolean = false,
    val supportsManualPostProcessing: Boolean = false,
    val supportsRawDng: Boolean = false,
    val supportsZsl: Boolean = false,
    val supportsPreviewStabilization: Boolean = false,
    val supportsHdrExtension: Boolean = false,
    val supportsNightExtension: Boolean = false,
    val supportsPortraitExtension: Boolean = false,
    val minZoomRatio: Float = 1f,
    val maxZoomRatio: Float = 8f,
    val hasUltraWide: Boolean = false,
    val hasFlash: Boolean = false,
    val focalLength35mmEquiv: Int = 24
)

data class HistogramData(
    val luma: FloatArray = FloatArray(64),
    val red: FloatArray = FloatArray(64),
    val green: FloatArray = FloatArray(64),
    val blue: FloatArray = FloatArray(64),
    val highlightClipFraction: Float = 0f,
    val shadowClipFraction: Float = 0f
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HistogramData) return false
        return luma.contentEquals(other.luma) &&
            red.contentEquals(other.red) &&
            green.contentEquals(other.green) &&
            blue.contentEquals(other.blue) &&
            highlightClipFraction == other.highlightClipFraction &&
            shadowClipFraction == other.shadowClipFraction
    }

    override fun hashCode(): Int = luma.contentHashCode()
}

@Serializable
data class AppSettings(
    val lastModeName: String = CaptureMode.PHOTO.name,
    val lastRecipeId: String = "clean",
    val lastEvIndex: Int = 0,
    val lastUseFrontCamera: Boolean = false,
    val lastZoomRatio: Float = 1f,
    val aspectRatioName: String = AspectRatioOption.RATIO_4_3.name,
    val gridName: String = GridOption.THIRDS.name,
    val volumeActionName: String = VolumeButtonAction.SHUTTER.name,
    val volumeShutterKeyName: String = VolumeShutterKey.VOLUME_UP.name,
    val colorEngineName: String = ColorEngineOption.ANALOG.name,
    val outputColorSpaceName: String = OutputColorSpaceOption.SRGB.name,
    val exportResolutionName: String = ExportResolutionOption.BALANCED.name,
    val exportRawNextToPhoto: Boolean = false,
    val saveSessionState: Boolean = true,
    val autoHdrEnabled: Boolean = true,
    val mirrorFrontCamera: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val showLevel: Boolean = true,
    val hapticFeedback: Boolean = true,
    val polaroidPreviewEnabled: Boolean = false,
    val defaultPolaroidStyleName: String = PolaroidFrameStyle.CLASSIC_WHITE.name,
    val dateStampStyleName: String = DateStampStyle.OFF.name,
    val liveFilterPreview: Boolean = true,
    val rawDngEnabled: Boolean = false,
    val stabilizationEnabled: Boolean = true,
    val showHistogramInPro: Boolean = true,
    val showPeakingInPro: Boolean = false,
    val randomLightLeakPerShot: Boolean = true,
    val softScreenFlash: Boolean = false,
    val highQualityJpeg: Boolean = true,
    val prioritizeSharpFocus: Boolean = true,
    val useFocalLengthLabels: Boolean = true,
    val showFilmWatermarkBanner: Boolean = true,
    val videoWithAudio: Boolean = true,
    val favoriteRecipeIds: List<String> = emptyList(),
    val recipeOrderIds: List<String> = emptyList(),
    val lastBackupMillis: Long = 0L,
    val onboardingSeen: Boolean = false,
    // Preserve settings toggles across app launches
    val preserveShootingMode: Boolean = false,
    val preserveRecipeAndEffects: Boolean = true,
    val preserveExposure: Boolean = false,
    val preservePolaroidFrame: Boolean = false,
    val preserveProAssistance: Boolean = true
)
