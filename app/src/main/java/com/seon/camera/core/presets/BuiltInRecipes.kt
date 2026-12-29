package com.seon.camera.core.presets

import com.seon.camera.core.model.DateStampPosition
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.GrainSize
import com.seon.camera.core.model.LightLeakStyle
import com.seon.camera.core.model.PolaroidFrameStyle

/**
 * Built-in film profiles using a unified metadata format.
 * Film and paper names are plain descriptive labels only; trademarks belong
 * to their respective owners. No logos or packaging artwork are used.
 */
object BuiltInRecipes {

    // ─── Existing Everyday & Seoul-Inspired Profiles (Unified Format) ───────────

    val CLEAN = FilmRecipe(
        id = "clean",
        name = "Clean Natural",
        shortName = "CLEAN",
        category = "Clean",
        description = "Faithful optical rendering for crisp everyday shooting.",
        swatchPrimaryHex = 0xFF3A3A3F,
        swatchSecondaryHex = 0xFF1F1F22,
        params = FilmRecipeParams(),
        isBuiltIn = true,
        fullFilmName = "SEON Standard Neutral",
        processing = "Digital capture",
        isoRating = 0,
        processCode = "RAW · STD",
        stripeAccentHex = 0xFFE8E4DC,
        cardTextHex = 0xFFF7F5F0
    )

    val SEONGSU_CAFE = FilmRecipe(
        id = "seongsu_cafe",
        name = "Seongsu Café",
        shortName = "CAFE",
        category = "Cafe",
        description = "Warm milk-tea highlights, airy lifted shadows, delicate film grain.",
        swatchPrimaryHex = 0xFFB08968,
        swatchSecondaryHex = 0xFF6B4F3A,
        params = FilmRecipeParams(
            exposure = 0.18f,
            contrast = -0.10f,
            fade = 0.24f,
            highlights = -0.18f,
            shadows = 0.22f,
            temperature = 0.26f,
            tint = 0.04f,
            saturation = 0.88f,
            pastelWash = 0.22f,
            glowHalation = 0.16f,
            grainAmount = 0.20f,
            grainSize = GrainSize.FINE,
            vignette = 0.14f,
            dateStampStyle = DateStampStyle.OFF
        ),
        defaultFrame = PolaroidFrameStyle.CREAM_INSTAX,
        isBuiltIn = true,
        fullFilmName = "SEON Seongsu Café 200",
        processing = "Negative → print",
        isoRating = 200,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF2CC8F,
        cardTextHex = 0xFFFFF8EE
    )

    val HANNAM_PASTEL = FilmRecipe(
        id = "hannam_pastel",
        name = "Hannam Pastel",
        shortName = "PASTEL",
        category = "Cafe",
        description = "Soft editorial peach skin tones with lifted airy shadows.",
        swatchPrimaryHex = 0xFFC88D94,
        swatchSecondaryHex = 0xFF7C5A62,
        params = FilmRecipeParams(
            exposure = 0.28f,
            contrast = -0.18f,
            fade = 0.32f,
            highlights = -0.22f,
            shadows = 0.28f,
            temperature = 0.10f,
            tint = 0.12f,
            saturation = 0.82f,
            vibrance = 0.12f,
            pastelWash = 0.38f,
            glowHalation = 0.26f,
            grainAmount = 0.14f,
            grainSize = GrainSize.FINE,
            vignette = 0.08f
        ),
        defaultFrame = PolaroidFrameStyle.BLUSH_SEOUL,
        isBuiltIn = true,
        fullFilmName = "SEON Hannam Pastel 160",
        processing = "Negative → print",
        isoRating = 160,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF5D8DC,
        cardTextHex = 0xFFFFF7F8
    )

    val YEONNAM_CCD = FilmRecipe(
        id = "yeonnam_ccd",
        name = "Yeonnam CCD '03",
        shortName = "CCD 03",
        category = "CCD",
        description = "2000s compact digicam flash vibe: cool cyan shadows, subtle bloom, crisp noise.",
        swatchPrimaryHex = 0xFF2E6F73,
        swatchSecondaryHex = 0xFF1D4347,
        params = FilmRecipeParams(
            exposure = 0.06f,
            contrast = 0.18f,
            fade = 0.14f,
            highlights = 0.12f,
            shadows = -0.05f,
            temperature = -0.16f,
            tint = -0.08f,
            saturation = 1.08f,
            vibrance = 0.18f,
            pastelWash = 0.10f,
            glowHalation = 0.32f,
            grainAmount = 0.34f,
            grainSize = GrainSize.COARSE,
            chromaticAberration = 0.28f,
            vignette = 0.26f,
            dateStampStyle = DateStampStyle.CCD_MINT,
            dateStampPosition = DateStampPosition.BOTTOM_RIGHT
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Compact CCD 2003",
        processing = "Digital CCD scan",
        isoRating = 400,
        processCode = "CCD · 2003",
        stripeAccentHex = 0xFF7BE4D8,
        cardTextHex = 0xFFF2FCFA
    )

    val BUSAN_FILM_400 = FilmRecipe(
        id = "busan_400",
        name = "Busan Film 400",
        shortName = "BUSAN",
        category = "35mm",
        description = "Coastal breeze blues and sunlit skin tones for candid seaside shots.",
        swatchPrimaryHex = 0xFF2C5F9E,
        swatchSecondaryHex = 0xFF1A3A63,
        params = FilmRecipeParams(
            exposure = 0.12f,
            contrast = 0.05f,
            fade = 0.20f,
            highlights = -0.12f,
            shadows = 0.16f,
            temperature = -0.12f,
            tint = 0.03f,
            saturation = 0.94f,
            vibrance = 0.16f,
            pastelWash = 0.16f,
            glowHalation = 0.12f,
            grainAmount = 0.28f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.18f,
            dateStampStyle = DateStampStyle.FILM_WHITE
        ),
        defaultFrame = PolaroidFrameStyle.SKY_BUSAN,
        isBuiltIn = true,
        fullFilmName = "SEON Busan Daylight 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFE8734A,
        cardTextHex = 0xFFF4F8FC
    )

    val EULJIRO_NIGHT = FilmRecipe(
        id = "euljiro_night",
        name = "Euljiro Night",
        shortName = "NIGHT",
        category = "35mm",
        description = "Neon alley glow with magenta-teal crossover and dreamy halation.",
        swatchPrimaryHex = 0xFF8B3A62,
        swatchSecondaryHex = 0xFF22424F,
        params = FilmRecipeParams(
            exposure = -0.06f,
            contrast = 0.22f,
            fade = 0.16f,
            highlights = 0.14f,
            shadows = 0.08f,
            temperature = -0.18f,
            tint = 0.24f,
            saturation = 1.12f,
            glowHalation = 0.45f,
            grainAmount = 0.42f,
            grainSize = GrainSize.MEDIUM,
            lightLeakStyle = LightLeakStyle.PRISM_STREAK,
            lightLeakIntensity = 0.35f,
            chromaticAberration = 0.22f,
            vignette = 0.38f,
            dateStampStyle = DateStampStyle.CLASSIC_ORANGE
        ),
        defaultFrame = PolaroidFrameStyle.MATTE_BLACK,
        isBuiltIn = true,
        fullFilmName = "SEON Euljiro Tungsten 800",
        processing = "Cine negative → 2383 print film",
        isoRating = 800,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFF6CD4CE,
        cardTextHex = 0xFFFFF4F8
    )

    val HONGDAE_35MM = FilmRecipe(
        id = "hongdae_35mm",
        name = "Hongdae 35mm",
        shortName = "35MM",
        category = "35mm",
        description = "Candid golden-hour snapshot with warm amber light leak and tactile grain.",
        swatchPrimaryHex = 0xFFC8522E,
        swatchSecondaryHex = 0xFF7D2E18,
        params = FilmRecipeParams(
            exposure = 0.10f,
            contrast = 0.12f,
            fade = 0.22f,
            highlights = -0.10f,
            shadows = 0.14f,
            temperature = 0.32f,
            tint = 0.06f,
            saturation = 1.04f,
            glowHalation = 0.22f,
            grainAmount = 0.36f,
            grainSize = GrainSize.MEDIUM,
            lightLeakStyle = LightLeakStyle.AMBER_EDGE,
            lightLeakIntensity = 0.48f,
            vignette = 0.24f,
            dateStampStyle = DateStampStyle.CLASSIC_ORANGE
        ),
        defaultFrame = PolaroidFrameStyle.FILM_35MM,
        isBuiltIn = true,
        fullFilmName = "SEON Hongdae Street 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF4A90D9,
        cardTextHex = 0xFFFFF5EE
    )

    val JEJU_MILK = FilmRecipe(
        id = "jeju_milk",
        name = "Jeju Milk",
        shortName = "JEJU",
        category = "Cafe",
        description = "Overexposed airy meadow tones, soft greens, and creamy milky shadows.",
        swatchPrimaryHex = 0xFF6F9473,
        swatchSecondaryHex = 0xFF446148,
        params = FilmRecipeParams(
            exposure = 0.34f,
            contrast = -0.22f,
            fade = 0.38f,
            highlights = -0.28f,
            shadows = 0.32f,
            temperature = 0.08f,
            tint = -0.06f,
            saturation = 0.78f,
            pastelWash = 0.46f,
            glowHalation = 0.20f,
            grainAmount = 0.16f,
            grainSize = GrainSize.FINE,
            vignette = 0.05f
        ),
        defaultFrame = PolaroidFrameStyle.SAGE_CAFE,
        isBuiltIn = true,
        fullFilmName = "SEON Jeju Pastel 100",
        processing = "Negative → print",
        isoRating = 100,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF2E8D5,
        cardTextHex = 0xFFF7FAF5
    )

    val POLAROID_600 = FilmRecipe(
        id = "polaroid_600",
        name = "Instant 600",
        shortName = "P600",
        category = "Instant",
        description = "Vintage instant film chemistry with warm fade, rose edge, and soft corner falloff.",
        swatchPrimaryHex = 0xFFD9C7A7,
        swatchSecondaryHex = 0xFF9C8468,
        params = FilmRecipeParams(
            exposure = 0.14f,
            contrast = 0.04f,
            fade = 0.36f,
            highlights = -0.18f,
            shadows = 0.20f,
            temperature = 0.24f,
            tint = 0.10f,
            saturation = 0.84f,
            pastelWash = 0.28f,
            glowHalation = 0.24f,
            grainAmount = 0.30f,
            grainSize = GrainSize.MEDIUM,
            lightLeakStyle = LightLeakStyle.ROSE_CORNER,
            lightLeakIntensity = 0.30f,
            vignette = 0.34f,
            dateStampStyle = DateStampStyle.SEOUL_PASTEL
        ),
        defaultFrame = PolaroidFrameStyle.CLASSIC_WHITE,
        isBuiltIn = true,
        fullFilmName = "SEON Instant Color 600",
        processing = "Instant integral print",
        isoRating = 600,
        processCode = "INST · 600",
        stripeAccentHex = 0xFFD94F4F,
        cardTextHex = 0xFF1F1B18
    )

    val INDIE_MONO = FilmRecipe(
        id = "indie_mono",
        name = "Seoul Mono 400",
        shortName = "MONO",
        category = "B&W",
        description = "Silver-gelatin monochrome crafted for quiet cinema stills.",
        swatchPrimaryHex = 0xFF525257,
        swatchSecondaryHex = 0xFF232326,
        params = FilmRecipeParams(
            exposure = 0.04f,
            contrast = 0.26f,
            fade = 0.18f,
            highlights = -0.10f,
            shadows = 0.10f,
            saturation = 0f,
            grainAmount = 0.38f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.30f,
            isMonochrome = true
        ),
        defaultFrame = PolaroidFrameStyle.CLASSIC_WHITE,
        isBuiltIn = true,
        fullFilmName = "SEON Silver Mono 400",
        processing = "B&W negative → print",
        isoRating = 400,
        processCode = "135 · B&W",
        stripeAccentHex = 0xFFE6E6EA,
        cardTextHex = 0xFFF5F5F7
    )

    // ─── Classic Color Negative Profiles ────────────────────────────────────────

    val PORTRA_400 = FilmRecipe(
        id = "portra_400",
        name = "Portra 400",
        shortName = "P400",
        category = "Classic",
        description = "Smooth pastel skin tones, soft shadow roll-off, golden daylight warmth.",
        swatchPrimaryHex = 0xFF33599A,
        swatchSecondaryHex = 0xFF1D3560,
        params = FilmRecipeParams(
            exposure = 0.16f,
            contrast = -0.06f,
            fade = 0.22f,
            highlights = -0.14f,
            shadows = 0.20f,
            temperature = 0.18f,
            tint = 0.05f,
            saturation = 0.90f,
            vibrance = 0.08f,
            pastelWash = 0.18f,
            glowHalation = 0.10f,
            grainAmount = 0.22f,
            grainSize = GrainSize.FINE,
            vignette = 0.12f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Portra 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFE86C4F,
        cardTextHex = 0xFFF7F5F0
    )

    val GOLD_200 = FilmRecipe(
        id = "gold_200",
        name = "Gold 200",
        shortName = "GOLD",
        category = "Classic",
        description = "Warm sunny nostalgia with amber highlights and lively consumer grain.",
        swatchPrimaryHex = 0xFFD9B236,
        swatchSecondaryHex = 0xFF9C7918,
        params = FilmRecipeParams(
            exposure = 0.08f,
            contrast = 0.10f,
            fade = 0.18f,
            highlights = -0.08f,
            shadows = 0.14f,
            temperature = 0.34f,
            tint = 0.02f,
            saturation = 1.06f,
            glowHalation = 0.14f,
            grainAmount = 0.28f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.18f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Gold 200",
        processing = "Negative → print",
        isoRating = 200,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFD63B2F,
        cardTextHex = 0xFF1A1610
    )

    val FUJI_C200 = FilmRecipe(
        id = "fuji_c200",
        name = "Fuji C200",
        shortName = "C200",
        category = "Classic",
        description = "Crisp everyday daylight negative with delicate cool greens and bright whites.",
        swatchPrimaryHex = 0xFF1F7A63,
        swatchSecondaryHex = 0xFF124D3F,
        params = FilmRecipeParams(
            exposure = 0.12f,
            contrast = 0.06f,
            fade = 0.16f,
            highlights = -0.10f,
            shadows = 0.12f,
            temperature = -0.08f,
            tint = -0.12f,
            saturation = 0.96f,
            vibrance = 0.10f,
            grainAmount = 0.24f,
            grainSize = GrainSize.FINE,
            vignette = 0.10f
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm C200",
        processing = "Negative → print",
        isoRating = 200,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF28F3B,
        cardTextHex = 0xFFF4FAF8
    )

    val EKTAR_100 = FilmRecipe(
        id = "ektar_100",
        name = "Ektar 100",
        shortName = "EKTAR",
        category = "Classic",
        description = "High-saturation travel negative with ultra-fine grain and punchy reds.",
        swatchPrimaryHex = 0xFFC8432E,
        swatchSecondaryHex = 0xFF7E2417,
        params = FilmRecipeParams(
            exposure = 0.02f,
            contrast = 0.22f,
            fade = 0.08f,
            highlights = -0.06f,
            shadows = 0.04f,
            temperature = 0.12f,
            tint = 0.04f,
            saturation = 1.24f,
            vibrance = 0.20f,
            grainAmount = 0.12f,
            grainSize = GrainSize.FINE,
            vignette = 0.16f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Ektar 100",
        processing = "Negative → print",
        isoRating = 100,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF3E7CB1,
        cardTextHex = 0xFFFFF5F2
    )

    val PORTRA_800 = FilmRecipe(
        id = "portra_800",
        name = "Portra 800",
        shortName = "P800",
        category = "Classic",
        description = "Rich golden low-light latitude with creamy skin highlights and fuller grain.",
        swatchPrimaryHex = 0xFFD9943A,
        swatchSecondaryHex = 0xFF8C5819,
        params = FilmRecipeParams(
            exposure = 0.22f,
            contrast = 0.02f,
            fade = 0.20f,
            highlights = -0.16f,
            shadows = 0.22f,
            temperature = 0.24f,
            tint = 0.05f,
            saturation = 0.98f,
            vibrance = 0.14f,
            pastelWash = 0.14f,
            glowHalation = 0.18f,
            grainAmount = 0.34f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.16f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Portra 800",
        processing = "Negative → print",
        isoRating = 800,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF284B7A,
        cardTextHex = 0xFF1A1510
    )

    val PRO_400H = FilmRecipe(
        id = "pro_400h",
        name = "Pro 400H",
        shortName = "400H",
        category = "Classic",
        description = "Airy cyan-mint shadows and luminous pastel highlights loved for portraits.",
        swatchPrimaryHex = 0xFF5FA6A0,
        swatchSecondaryHex = 0xFF366964,
        params = FilmRecipeParams(
            exposure = 0.24f,
            contrast = -0.12f,
            fade = 0.26f,
            highlights = -0.20f,
            shadows = 0.24f,
            temperature = -0.12f,
            tint = -0.08f,
            saturation = 0.86f,
            pastelWash = 0.28f,
            glowHalation = 0.16f,
            grainAmount = 0.18f,
            grainSize = GrainSize.FINE,
            vignette = 0.08f
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm Pro 400H",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF2D0A9,
        cardTextHex = 0xFFF4FAF9
    )

    val PORTRA_160 = FilmRecipe(
        id = "portra_160",
        name = "Portra 160",
        shortName = "P160",
        category = "Classic",
        description = "Ultra-fine studio portrait grain with delicate low-contrast pastel warmth.",
        swatchPrimaryHex = 0xFFD9C0A3,
        swatchSecondaryHex = 0xFF9C8368,
        params = FilmRecipeParams(
            exposure = 0.14f,
            contrast = -0.10f,
            fade = 0.24f,
            highlights = -0.16f,
            shadows = 0.18f,
            temperature = 0.14f,
            tint = 0.04f,
            saturation = 0.86f,
            pastelWash = 0.22f,
            grainAmount = 0.12f,
            grainSize = GrainSize.FINE,
            vignette = 0.08f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Portra 160",
        processing = "Negative → print",
        isoRating = 160,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF3A5F8A,
        cardTextHex = 0xFF1F1B18
    )

    val XTRA_400 = FilmRecipe(
        id = "xtra_400",
        name = "X-Tra 400",
        shortName = "XTRA",
        category = "Classic",
        description = "Everyday snapshot stock with cool emerald shadows and punchy contrast.",
        swatchPrimaryHex = 0xFF237A57,
        swatchSecondaryHex = 0xFF144B35,
        params = FilmRecipeParams(
            exposure = 0.06f,
            contrast = 0.14f,
            fade = 0.14f,
            highlights = -0.06f,
            shadows = 0.10f,
            temperature = -0.10f,
            tint = -0.10f,
            saturation = 1.04f,
            vibrance = 0.14f,
            grainAmount = 0.30f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.16f
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm X-Tra 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFE8734A,
        cardTextHex = 0xFFF2FAF5
    )

    val ULTRAMAX_400 = FilmRecipe(
        id = "ultramax_400",
        name = "Ultramax 400",
        shortName = "UMAX",
        category = "Classic",
        description = "Vibrant daylight blues and warm skin tones with classic punchy consumer grain.",
        swatchPrimaryHex = 0xFFE0B424,
        swatchSecondaryHex = 0xFFA17D0E,
        params = FilmRecipeParams(
            exposure = 0.06f,
            contrast = 0.18f,
            fade = 0.12f,
            highlights = -0.04f,
            shadows = 0.08f,
            temperature = 0.22f,
            tint = 0.03f,
            saturation = 1.14f,
            vibrance = 0.16f,
            grainAmount = 0.32f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.18f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Ultramax 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF28589E,
        cardTextHex = 0xFF1A1610
    )

    // ─── Positive Slide Scan Profiles ───────────────────────────────────────────

    val CLASSIC_CHROME = FilmRecipe(
        id = "classic_chrome",
        name = "Classic Chrome",
        shortName = "CHROME",
        category = "Classic",
        description = "Muted documentary tones, deep shadows, and restrained warm highlights.",
        swatchPrimaryHex = 0xFF5D6268,
        swatchSecondaryHex = 0xFF34383C,
        params = FilmRecipeParams(
            exposure = -0.04f,
            contrast = 0.20f,
            fade = 0.16f,
            highlights = -0.14f,
            shadows = -0.08f,
            temperature = 0.06f,
            tint = -0.04f,
            saturation = 0.72f,
            grainAmount = 0.22f,
            grainSize = GrainSize.FINE,
            vignette = 0.20f
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm Provia 100F (profile)",
        processing = "Positive scan",
        isoRating = 100,
        processCode = "135 · E-6",
        stripeAccentHex = 0xFFD99B52,
        cardTextHex = 0xFFF4F4F6
    )

    val VELVIA_100 = FilmRecipe(
        id = "velvia_100",
        name = "Velvia 100",
        shortName = "VELVIA",
        category = "Classic",
        description = "Vivid slide positive with rich greens, crisp micro-contrast, and deep blacks.",
        swatchPrimaryHex = 0xFF1E7E5A,
        swatchSecondaryHex = 0xFF114B36,
        params = FilmRecipeParams(
            exposure = -0.02f,
            contrast = 0.28f,
            fade = 0.02f,
            highlights = 0.06f,
            shadows = -0.10f,
            temperature = 0.04f,
            tint = 0.08f,
            saturation = 1.32f,
            vibrance = 0.22f,
            grainAmount = 0.10f,
            grainSize = GrainSize.FINE,
            vignette = 0.20f
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm Velvia 100",
        processing = "Positive scan",
        isoRating = 100,
        processCode = "135 · E-6",
        stripeAccentHex = 0xFFD94A76,
        cardTextHex = 0xFFF4FAF7
    )

    val KODACHROME_64 = FilmRecipe(
        id = "kodachrome_64",
        name = "Kodachrome 64",
        shortName = "K64",
        category = "Classic",
        description = "Archival slide clarity with crisp golden-red warmth and rich deep shadows.",
        swatchPrimaryHex = 0xFF1E7168,
        swatchSecondaryHex = 0xFF124640,
        params = FilmRecipeParams(
            exposure = -0.02f,
            contrast = 0.24f,
            fade = 0.06f,
            highlights = -0.08f,
            shadows = -0.06f,
            temperature = 0.22f,
            tint = 0.04f,
            saturation = 1.10f,
            vibrance = 0.16f,
            grainAmount = 0.12f,
            grainSize = GrainSize.FINE,
            vignette = 0.20f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Kodachrome 64",
        processing = "Positive scan",
        isoRating = 64,
        processCode = "135 · K-14",
        stripeAccentHex = 0xFFE8733C,
        cardTextHex = 0xFFF2FAF8
    )

    val EKTACHROME_100 = FilmRecipe(
        id = "ektachrome_100",
        name = "Ektachrome 100",
        shortName = "E100",
        category = "Classic",
        description = "Clean neutral-cool transparency look with crisp skies and fine grain.",
        swatchPrimaryHex = 0xFF285F9E,
        swatchSecondaryHex = 0xFF173A64,
        params = FilmRecipeParams(
            exposure = 0.02f,
            contrast = 0.20f,
            fade = 0.06f,
            highlights = -0.04f,
            shadows = -0.04f,
            temperature = -0.14f,
            tint = 0.02f,
            saturation = 1.12f,
            vibrance = 0.16f,
            grainAmount = 0.10f,
            grainSize = GrainSize.FINE,
            vignette = 0.14f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Ektachrome 100",
        processing = "Positive scan",
        isoRating = 100,
        processCode = "135 · E-6",
        stripeAccentHex = 0xFFE8C547,
        cardTextHex = 0xFFF2F7FC
    )

    // ─── Cinema Negative → 2383 Print Film Profiles ─────────────────────────────

    val VISION3_50D = FilmRecipe(
        id = "vision3_50d",
        name = "Vision3 50D",
        shortName = "50D",
        category = "Cine",
        description = "Bright daylight cinema stock: razor-fine grain and clean 2383 print contrast.",
        swatchPrimaryHex = 0xFF3E6E8A,
        swatchSecondaryHex = 0xFF244354,
        params = FilmRecipeParams(
            exposure = 0.04f,
            contrast = 0.16f,
            fade = 0.12f,
            highlights = -0.10f,
            shadows = 0.08f,
            temperature = 0.08f,
            tint = 0.0f,
            saturation = 1.00f,
            vibrance = 0.10f,
            glowHalation = 0.18f,
            grainAmount = 0.10f,
            grainSize = GrainSize.FINE,
            vignette = 0.16f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Vision3 50D",
        processing = "Cine negative → 2383 print film",
        isoRating = 50,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFFF2B138,
        cardTextHex = 0xFFF4F8FA
    )

    val VISION3_250D = FilmRecipe(
        id = "vision3_250d",
        name = "Vision3 250D",
        shortName = "250D",
        category = "Cine",
        description = "Versatile daylight motion-picture negative with natural skin and warm print roll-off.",
        swatchPrimaryHex = 0xFFC77D3B,
        swatchSecondaryHex = 0xFF7D491B,
        params = FilmRecipeParams(
            exposure = 0.08f,
            contrast = 0.14f,
            fade = 0.16f,
            highlights = -0.12f,
            shadows = 0.14f,
            temperature = 0.16f,
            tint = 0.02f,
            saturation = 0.96f,
            glowHalation = 0.24f,
            grainAmount = 0.22f,
            grainSize = GrainSize.FINE,
            vignette = 0.18f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Vision3 250D",
        processing = "Cine negative → 2383 print film",
        isoRating = 250,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFF3A7CA5,
        cardTextHex = 0xFFFFF8F0
    )

    val VISION3_200T = FilmRecipe(
        id = "vision3_200t",
        name = "Vision3 200T",
        shortName = "200T",
        category = "Cine",
        description = "Balanced tungsten cinema stock with crisp teal shadows and restrained halation.",
        swatchPrimaryHex = 0xFF2B607A,
        swatchSecondaryHex = 0xFF19394A,
        params = FilmRecipeParams(
            exposure = -0.02f,
            contrast = 0.16f,
            fade = 0.16f,
            highlights = -0.04f,
            shadows = 0.10f,
            temperature = -0.26f,
            tint = 0.03f,
            saturation = 0.96f,
            glowHalation = 0.30f,
            grainAmount = 0.22f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.22f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Vision3 200T",
        processing = "Cine negative → 2383 print film",
        isoRating = 200,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFFE88D56,
        cardTextHex = 0xFFF2F8FA
    )

    val VISION3_500T = FilmRecipe(
        id = "vision3_500t",
        name = "Vision3 500T",
        shortName = "500T",
        category = "Cine",
        description = "Tungsten cinema stock: cool slate-blue shadows with dreamy warm halation.",
        swatchPrimaryHex = 0xFF314D7A,
        swatchSecondaryHex = 0xFF1A2B48,
        params = FilmRecipeParams(
            exposure = -0.08f,
            contrast = 0.18f,
            fade = 0.20f,
            highlights = 0.08f,
            shadows = 0.12f,
            temperature = -0.34f,
            tint = 0.06f,
            saturation = 0.96f,
            glowHalation = 0.42f,
            grainAmount = 0.34f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.28f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Vision3 500T",
        processing = "Cine negative → 2383 print film",
        isoRating = 500,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFFE3784F,
        cardTextHex = 0xFFF2F5FA
    )

    val VERITA_200D = FilmRecipe(
        id = "verita_200d",
        name = "Verita 200D",
        shortName = "V200D",
        category = "Cine",
        description = "Warm narrative daylight print look with gentle amber skin and soft blacks.",
        swatchPrimaryHex = 0xFF9C5E44,
        swatchSecondaryHex = 0xFF5C3424,
        params = FilmRecipeParams(
            exposure = 0.10f,
            contrast = 0.12f,
            fade = 0.20f,
            highlights = -0.14f,
            shadows = 0.16f,
            temperature = 0.20f,
            tint = 0.04f,
            saturation = 0.92f,
            pastelWash = 0.12f,
            glowHalation = 0.22f,
            grainAmount = 0.22f,
            grainSize = GrainSize.FINE,
            vignette = 0.18f
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Verita 200D",
        processing = "Cine negative → 2383 print film",
        isoRating = 200,
        processCode = "ECN-2 · 2383",
        stripeAccentHex = 0xFFDFB87A,
        cardTextHex = 0xFFFFF6F0
    )

    val all: List<FilmRecipe> = listOf(
        // Classic color negative & positive slide stocks
        PORTRA_400,
        GOLD_200,
        FUJI_C200,
        EKTAR_100,
        PORTRA_800,
        PRO_400H,
        CLASSIC_CHROME,
        VELVIA_100,
        KODACHROME_64,
        PORTRA_160,
        XTRA_400,
        ULTRAMAX_400,
        EKTACHROME_100,
        // Cinema negative → 2383 print film stocks
        VISION3_50D,
        VISION3_250D,
        VISION3_200T,
        VISION3_500T,
        VERITA_200D,
        // Existing SEON curated profiles (same unified format)
        CLEAN,
        SEONGSU_CAFE,
        HANNAM_PASTEL,
        YEONNAM_CCD,
        BUSAN_FILM_400,
        EULJIRO_NIGHT,
        HONGDAE_35MM,
        JEJU_MILK,
        POLAROID_600,
        INDIE_MONO
    )

    fun byId(id: String?): FilmRecipe = all.find { it.id == id } ?: PORTRA_400
}
