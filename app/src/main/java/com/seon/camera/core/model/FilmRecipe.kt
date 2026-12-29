package com.seon.camera.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class GrainSize(val label: String, val scaleFactor: Float) {
    FINE("Fine", 1.0f),
    MEDIUM("35mm", 1.6f),
    COARSE("CCD", 2.2f)
}

@Serializable
enum class LightLeakStyle(val label: String) {
    NONE("Off"),
    AMBER_EDGE("Amber"),
    ROSE_CORNER("Rose"),
    PRISM_STREAK("Prism"),
    VINTAGE_BURN("Burn")
}

@Serializable
enum class DateStampStyle(val label: String) {
    OFF("Off"),
    CLASSIC_ORANGE("'26 Orange"),
    CCD_MINT("CCD Mint"),
    FILM_WHITE("35mm White"),
    SEOUL_PASTEL("Seoul Soft")
}

@Serializable
enum class DateStampPosition(val label: String) {
    BOTTOM_RIGHT("BR"),
    BOTTOM_LEFT("BL"),
    TOP_RIGHT("TR")
}

@Serializable
enum class PolaroidFrameStyle(val label: String, val bgHex: Long, val textHex: Long) {
    NONE("None", 0xFF0E0E10, 0xFFF5F1EA),
    CLASSIC_WHITE("Polaroid", 0xFFFAF8F4, 0xFF2B2825),
    CREAM_INSTAX("Cream", 0xFFF5EDE0, 0xFF3E352B),
    MATTE_BLACK("Noir", 0xFF161618, 0xFFEFECE6),
    FILM_35MM("35mm Strip", 0xFF0A0A0C, 0xFFE8B07E),
    BLUSH_SEOUL("Blush", 0xFFF5E6E4, 0xFF4A3736),
    SAGE_CAFE("Sage", 0xFFE7EDE6, 0xFF313B32),
    SKY_BUSAN("Sky", 0xFFE4ECF2, 0xFF2F3B45)
}

@Serializable
enum class CaptionFontStyle(val label: String) {
    CLEAN("Sans"),
    TYPEWRITER("Mono"),
    SCRIPT("Serif")
}

@Serializable
data class FrameConfig(
    val style: PolaroidFrameStyle = PolaroidFrameStyle.NONE,
    val caption: String = "",
    val captionFont: CaptionFontStyle = CaptionFontStyle.TYPEWRITER,
    val showDateInFrame: Boolean = true,
    val showRecipeTag: Boolean = true,
    val roundedInnerWindow: Boolean = true,
    val paperTexture: Float = 0.25f
)

@Serializable
data class FilmRecipeParams(
    val exposure: Float = 0f,           // -2.0f .. +2.0f EV
    val contrast: Float = 0f,           // -1.0f .. +1.0f
    val fade: Float = 0f,               // 0.0f .. 1.0f (lifted pastel shadows)
    val highlights: Float = 0f,         // -1.0f .. +1.0f
    val shadows: Float = 0f,            // -1.0f .. +1.0f
    val temperature: Float = 0f,        // -1.0f (cool) .. +1.0f (warm)
    val tint: Float = 0f,               // -1.0f (green) .. +1.0f (magenta)
    val saturation: Float = 1f,         // 0.0f .. 2.0f
    val vibrance: Float = 0f,           // -1.0f .. +1.0f
    val pastelWash: Float = 0f,         // 0.0f .. 1.0f (creamy Seoul cafe milky lift)
    val glowHalation: Float = 0f,       // 0.0f .. 1.0f (CCD bloom / film halation)
    val grainAmount: Float = 0f,        // 0.0f .. 1.0f
    val grainSize: GrainSize = GrainSize.MEDIUM,
    val lightLeakStyle: LightLeakStyle = LightLeakStyle.NONE,
    val lightLeakIntensity: Float = 0.55f,
    val vignette: Float = 0f,           // 0.0f .. 1.0f
    val chromaticAberration: Float = 0f,// 0.0f .. 1.0f (subtle vintage CCD edge fringe)
    val dateStampStyle: DateStampStyle = DateStampStyle.OFF,
    val dateStampPosition: DateStampPosition = DateStampPosition.BOTTOM_RIGHT,
    val isMonochrome: Boolean = false,
    val intensity: Float = 1.0f,        // 0.0f (original) .. 1.0f (full look)
    val lutId: String? = null           // Optional stored 3D .cube LUT ID in filesDir/luts
) {
    fun isNeutral(): Boolean {
        if (intensity <= 0.001f) return true
        return exposure == 0f &&
            contrast == 0f &&
            fade == 0f &&
            highlights == 0f &&
            shadows == 0f &&
            temperature == 0f &&
            tint == 0f &&
            saturation == 1f &&
            vibrance == 0f &&
            pastelWash == 0f &&
            glowHalation == 0f &&
            grainAmount == 0f &&
            lightLeakStyle == LightLeakStyle.NONE &&
            vignette == 0f &&
            chromaticAberration == 0f &&
            dateStampStyle == DateStampStyle.OFF &&
            !isMonochrome &&
            lutId == null
    }
}

@Serializable
data class FilmRecipe(
    val id: String,
    val name: String,
    val shortName: String,
    val category: String,               // "Classic", "Cine", "Cafe", "CCD", "35mm", "Instant", "B&W", "Clean", "Custom"
    val description: String,
    val swatchPrimaryHex: Long,
    val swatchSecondaryHex: Long,
    val params: FilmRecipeParams,
    val defaultFrame: PolaroidFrameStyle = PolaroidFrameStyle.NONE,
    val isBuiltIn: Boolean = false,
    val createdAtMillis: Long = 0L,
    // Unified film profile format (plain descriptive labels only; no logos or packaging art)
    val fullFilmName: String = "",
    val processing: String = "Digital profile",
    val isoRating: Int = 400,
    val processCode: String = "DIGITAL",
    val stripeAccentHex: Long = 0xFFE85D3F,
    val cardTextHex: Long = 0xFFF7F5F0
) {
    val displayFullName: String get() = fullFilmName.ifBlank { name }
    val displayIsoLabel: String get() = if (isoRating > 0) "ISO $isoRating" else "DIGITAL"
    val displayIsoNumber: String get() = if (isoRating > 0) isoRating.toString() else "STD"
}
