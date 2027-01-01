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

    // ─── Classic & Night Monochrome (B&W) Profiles ──────────────────────────────

    val HP5_400 = FilmRecipe(
        id = "hp5_400",
        name = "HP5 Plus 400",
        shortName = "HP5",
        category = "B&W",
        description = "Forgiving documentary monochrome with wide shadow latitude and medium silver grain.",
        swatchPrimaryHex = 0xFF4B4E52,
        swatchSecondaryHex = 0xFF222427,
        params = FilmRecipeParams(
            exposure = 0.06f,
            contrast = 0.14f,
            fade = 0.18f,
            highlights = -0.10f,
            shadows = 0.16f,
            saturation = 0f,
            grainAmount = 0.34f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.22f,
            isMonochrome = true
        ),
        isBuiltIn = true,
        fullFilmName = "Ilford HP5 Plus 400",
        processing = "B&W negative → print",
        isoRating = 400,
        processCode = "135 · B&W",
        stripeAccentHex = 0xFFD2D5DA,
        cardTextHex = 0xFFF5F6F8
    )

    val TRIX_400 = FilmRecipe(
        id = "trix_400",
        name = "Tri-X 400",
        shortName = "TX400",
        category = "B&W",
        description = "Punchy street photojournalism B&W with deep blacks and gritty classic grain.",
        swatchPrimaryHex = 0xFF2E2E30,
        swatchSecondaryHex = 0xFF121214,
        params = FilmRecipeParams(
            exposure = 0.02f,
            contrast = 0.38f,
            fade = 0.08f,
            highlights = 0.04f,
            shadows = -0.14f,
            saturation = 0f,
            grainAmount = 0.46f,
            grainSize = GrainSize.COARSE,
            vignette = 0.28f,
            isMonochrome = true
        ),
        isBuiltIn = true,
        fullFilmName = "Kodak Tri-X 400",
        processing = "B&W negative → print",
        isoRating = 400,
        processCode = "135 · B&W",
        stripeAccentHex = 0xFFE8C547,
        cardTextHex = 0xFFF8F6F0
    )

    val ACROS_100 = FilmRecipe(
        id = "acros_100",
        name = "Acros 100",
        shortName = "ACROS",
        category = "B&W",
        description = "Ultra-fine archival monochrome with crisp micro-contrast and clean highlights.",
        swatchPrimaryHex = 0xFF3E4448,
        swatchSecondaryHex = 0xFF1C2023,
        params = FilmRecipeParams(
            exposure = 0.02f,
            contrast = 0.22f,
            fade = 0.04f,
            highlights = -0.06f,
            shadows = 0.02f,
            saturation = 0f,
            grainAmount = 0.10f,
            grainSize = GrainSize.FINE,
            vignette = 0.14f,
            isMonochrome = true
        ),
        isBuiltIn = true,
        fullFilmName = "Fujifilm Neopan Acros 100",
        processing = "B&W negative → print",
        isoRating = 100,
        processCode = "135 · B&W",
        stripeAccentHex = 0xFF9AC5C2,
        cardTextHex = 0xFFF3F6F7
    )

    val DELTA_3200 = FilmRecipe(
        id = "delta_3200",
        name = "Delta 3200",
        shortName = "D3200",
        category = "B&W",
        description = "High-ISO night monochrome with expressive coarse grain and lifted charcoal blacks.",
        swatchPrimaryHex = 0xFF3A3634,
        swatchSecondaryHex = 0xFF191716,
        params = FilmRecipeParams(
            exposure = 0.24f,
            contrast = 0.24f,
            fade = 0.24f,
            highlights = -0.04f,
            shadows = 0.18f,
            saturation = 0f,
            glowHalation = 0.18f,
            grainAmount = 0.60f,
            grainSize = GrainSize.COARSE,
            vignette = 0.36f,
            isMonochrome = true
        ),
        isBuiltIn = true,
        fullFilmName = "Ilford Delta 3200",
        processing = "Pushed B&W negative",
        isoRating = 3200,
        processCode = "135 · B&W",
        stripeAccentHex = 0xFFA6A09B,
        cardTextHex = 0xFFF4F2EF
    )

    // ─── Y2K / 2000s CCD Digicam Profiles ───────────────────────────────────────

    val POCKET_CCD_04 = FilmRecipe(
        id = "pocket_ccd_04",
        name = "Pocket CCD '04",
        shortName = "CCD 04",
        category = "CCD",
        description = "Cool silver-era pocket digicam look with crisp flash contrast and edge fringing.",
        swatchPrimaryHex = 0xFF4F6B88,
        swatchSecondaryHex = 0xFF283747,
        params = FilmRecipeParams(
            exposure = 0.08f,
            contrast = 0.22f,
            fade = 0.12f,
            highlights = 0.08f,
            shadows = -0.02f,
            temperature = -0.18f,
            tint = -0.04f,
            saturation = 1.04f,
            vibrance = 0.14f,
            glowHalation = 0.20f,
            grainAmount = 0.26f,
            grainSize = GrainSize.MEDIUM,
            chromaticAberration = 0.22f,
            vignette = 0.22f,
            dateStampStyle = DateStampStyle.CCD_MINT,
            dateStampPosition = DateStampPosition.BOTTOM_RIGHT
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Pocket Digicam 2004",
        processing = "Digital CCD scan",
        isoRating = 200,
        processCode = "CCD · 2004",
        stripeAccentHex = 0xFFC5DCE8,
        cardTextHex = 0xFFF4F9FC
    )

    val WARM_CCD_06 = FilmRecipe(
        id = "warm_ccd_06",
        name = "Warm CCD '06",
        shortName = "CCD 06",
        category = "CCD",
        description = "Nostalgic warm-flash compact digicam with gentle bloom and creamy skin highlights.",
        swatchPrimaryHex = 0xFF8C6E52,
        swatchSecondaryHex = 0xFF4E3A28,
        params = FilmRecipeParams(
            exposure = 0.12f,
            contrast = 0.14f,
            fade = 0.18f,
            highlights = -0.06f,
            shadows = 0.12f,
            temperature = 0.22f,
            tint = 0.06f,
            saturation = 1.02f,
            vibrance = 0.12f,
            pastelWash = 0.12f,
            glowHalation = 0.28f,
            grainAmount = 0.28f,
            grainSize = GrainSize.MEDIUM,
            chromaticAberration = 0.18f,
            vignette = 0.24f,
            dateStampStyle = DateStampStyle.FILM_WHITE,
            dateStampPosition = DateStampPosition.BOTTOM_RIGHT
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Disposable CCD 2006",
        processing = "Digital CCD scan",
        isoRating = 100,
        processCode = "CCD · 2006",
        stripeAccentHex = 0xFFF4D19B,
        cardTextHex = 0xFFFFF8EE
    )

    val NIGHT_FLASH_02 = FilmRecipe(
        id = "night_flash_02",
        name = "Night Flash '02",
        shortName = "FLSH02",
        category = "CCD",
        description = "Direct-flash Y2K party digicam with punchy contrast, halation, and deep vignette.",
        swatchPrimaryHex = 0xFF2B3E52,
        swatchSecondaryHex = 0xFF131D28,
        params = FilmRecipeParams(
            exposure = 0.04f,
            contrast = 0.30f,
            fade = 0.10f,
            highlights = 0.16f,
            shadows = -0.08f,
            temperature = -0.12f,
            tint = -0.10f,
            saturation = 1.06f,
            vibrance = 0.16f,
            glowHalation = 0.38f,
            grainAmount = 0.44f,
            grainSize = GrainSize.COARSE,
            chromaticAberration = 0.26f,
            vignette = 0.40f,
            dateStampStyle = DateStampStyle.CLASSIC_ORANGE,
            dateStampPosition = DateStampPosition.BOTTOM_RIGHT
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Night Flash CCD 2002",
        processing = "Direct-flash CCD scan",
        isoRating = 800,
        processCode = "CCD · 2002",
        stripeAccentHex = 0xFFFF7A3D,
        cardTextHex = 0xFFF2F6FA
    )

    // ─── Night, Neon & Tungsten Profiles ────────────────────────────────────────

    val HALATION_800T = FilmRecipe(
        id = "halation_800t",
        name = "Halation 800T",
        shortName = "800T",
        category = "Cine",
        description = "Remjet-free tungsten night stock with dreamy halation around streetlamps and neon.",
        swatchPrimaryHex = 0xFF1F4B63,
        swatchSecondaryHex = 0xFF102735,
        params = FilmRecipeParams(
            exposure = -0.04f,
            contrast = 0.20f,
            fade = 0.16f,
            highlights = 0.10f,
            shadows = 0.10f,
            temperature = -0.30f,
            tint = 0.08f,
            saturation = 1.04f,
            glowHalation = 0.58f,
            grainAmount = 0.34f,
            grainSize = GrainSize.MEDIUM,
            lightLeakStyle = LightLeakStyle.AMBER_EDGE,
            lightLeakIntensity = 0.22f,
            chromaticAberration = 0.18f,
            vignette = 0.30f
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Tungsten Halation 800T",
        processing = "Cine negative → print",
        isoRating = 800,
        processCode = "ECN-2 · T",
        stripeAccentHex = 0xFFFF5F45,
        cardTextHex = 0xFFF2F8FC
    )

    val SODIUM_NIGHT = FilmRecipe(
        id = "sodium_night",
        name = "Sodium Night",
        shortName = "SODIUM",
        category = "35mm",
        description = "Warm streetlamp amber night film with lifted shadows and grainy atmospheric glow.",
        swatchPrimaryHex = 0xFFB06D22,
        swatchSecondaryHex = 0xFF5A340E,
        params = FilmRecipeParams(
            exposure = 0.04f,
            contrast = 0.18f,
            fade = 0.18f,
            highlights = 0.06f,
            shadows = 0.16f,
            temperature = 0.36f,
            tint = -0.06f,
            saturation = 0.96f,
            glowHalation = 0.34f,
            grainAmount = 0.44f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.34f
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Sodium Street 1600",
        processing = "Pushed night negative",
        isoRating = 1600,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFFFC145,
        cardTextHex = 0xFFFFF6E8
    )

    val MONSOON_BLUE = FilmRecipe(
        id = "monsoon_blue",
        name = "Monsoon Blue",
        shortName = "BLUE",
        category = "35mm",
        description = "Rainy twilight slate-blue tones with muted contrast and soft overcast bloom.",
        swatchPrimaryHex = 0xFF395670,
        swatchSecondaryHex = 0xFF1D2E3E,
        params = FilmRecipeParams(
            exposure = 0.02f,
            contrast = 0.08f,
            fade = 0.22f,
            highlights = -0.10f,
            shadows = 0.12f,
            temperature = -0.28f,
            tint = -0.06f,
            saturation = 0.84f,
            glowHalation = 0.26f,
            grainAmount = 0.30f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.26f
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Rainy Blue 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFF8FB8D8,
        cardTextHex = 0xFFF2F6FA
    )

    // ─── Festive, Golden-Hour & Café Profiles ───────────────────────────────────

    val GOLDEN_CHAI = FilmRecipe(
        id = "golden_chai",
        name = "Golden Chai",
        shortName = "CHAI",
        category = "Cafe",
        description = "Late-afternoon chai-and-sunlight warmth with creamy amber fade and soft grain.",
        swatchPrimaryHex = 0xFFC07F3E,
        swatchSecondaryHex = 0xFF6E431B,
        params = FilmRecipeParams(
            exposure = 0.16f,
            contrast = -0.04f,
            fade = 0.24f,
            highlights = -0.16f,
            shadows = 0.20f,
            temperature = 0.34f,
            tint = 0.05f,
            saturation = 0.94f,
            vibrance = 0.10f,
            pastelWash = 0.20f,
            glowHalation = 0.22f,
            grainAmount = 0.20f,
            grainSize = GrainSize.FINE,
            vignette = 0.14f
        ),
        defaultFrame = PolaroidFrameStyle.CREAM_INSTAX,
        isBuiltIn = true,
        fullFilmName = "SEON Golden Chai 200",
        processing = "Negative → print",
        isoRating = 200,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFF6D28B,
        cardTextHex = 0xFFFFF8EE
    )

    val DIWALI_AMBER = FilmRecipe(
        id = "diwali_amber",
        name = "Diwali Amber",
        shortName = "DIWALI",
        category = "Cafe",
        description = "Festive fairy lights and warm diya glow with rich golden highlights and halation.",
        swatchPrimaryHex = 0xFFA63E26,
        swatchSecondaryHex = 0xFF541C10,
        params = FilmRecipeParams(
            exposure = 0.06f,
            contrast = 0.14f,
            fade = 0.16f,
            highlights = 0.04f,
            shadows = 0.12f,
            temperature = 0.38f,
            tint = 0.08f,
            saturation = 1.08f,
            vibrance = 0.18f,
            glowHalation = 0.44f,
            grainAmount = 0.26f,
            grainSize = GrainSize.MEDIUM,
            lightLeakStyle = LightLeakStyle.AMBER_EDGE,
            lightLeakIntensity = 0.28f,
            vignette = 0.24f
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Festive Amber 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFFFB830,
        cardTextHex = 0xFFFFF5EA
    )

    val MONSOON_CAFE = FilmRecipe(
        id = "monsoon_cafe",
        name = "Monsoon Café",
        shortName = "MONSN",
        category = "Cafe",
        description = "Cozy overcast coffee-shop greens and wood tones with gentle muted fade.",
        swatchPrimaryHex = 0xFF556B57,
        swatchSecondaryHex = 0xFF2B382C,
        params = FilmRecipeParams(
            exposure = 0.10f,
            contrast = -0.06f,
            fade = 0.26f,
            highlights = -0.14f,
            shadows = 0.18f,
            temperature = -0.06f,
            tint = -0.10f,
            saturation = 0.84f,
            pastelWash = 0.16f,
            glowHalation = 0.16f,
            grainAmount = 0.24f,
            grainSize = GrainSize.MEDIUM,
            vignette = 0.16f
        ),
        defaultFrame = PolaroidFrameStyle.SAGE_CAFE,
        isBuiltIn = true,
        fullFilmName = "SEON Monsoon Café 400",
        processing = "Negative → print",
        isoRating = 400,
        processCode = "135 · C-41",
        stripeAccentHex = 0xFFD9C7A7,
        cardTextHex = 0xFFF4F7F3
    )

    // ─── Instant & Expired Retro Profiles ───────────────────────────────────────

    val INSTANT_SOFT = FilmRecipe(
        id = "instant_soft",
        name = "Instant Soft",
        shortName = "INSTA",
        category = "Instant",
        description = "Bright airy instant print look with milky shadows and delicate blush-cool tint.",
        swatchPrimaryHex = 0xFFCDB8BC,
        swatchSecondaryHex = 0xFF8C747A,
        params = FilmRecipeParams(
            exposure = 0.20f,
            contrast = -0.08f,
            fade = 0.30f,
            highlights = -0.18f,
            shadows = 0.24f,
            temperature = -0.04f,
            tint = 0.08f,
            saturation = 0.82f,
            pastelWash = 0.28f,
            glowHalation = 0.22f,
            grainAmount = 0.22f,
            grainSize = GrainSize.FINE,
            vignette = 0.18f
        ),
        defaultFrame = PolaroidFrameStyle.CREAM_INSTAX,
        isBuiltIn = true,
        fullFilmName = "SEON Instant Soft 800",
        processing = "Instant integral print",
        isoRating = 800,
        processCode = "INST · 800",
        stripeAccentHex = 0xFFF4E4E8,
        cardTextHex = 0xFF231C1E
    )

    val EXPIRED_200 = FilmRecipe(
        id = "expired_200",
        name = "Expired 200",
        shortName = "EXP200",
        category = "35mm",
        description = "Sun-stored expired roll with strong lifted fade, green-amber shift, and vintage burn.",
        swatchPrimaryHex = 0xFF7E7B4E,
        swatchSecondaryHex = 0xFF424026,
        params = FilmRecipeParams(
            exposure = 0.08f,
            contrast = -0.08f,
            fade = 0.34f,
            highlights = -0.12f,
            shadows = 0.22f,
            temperature = 0.20f,
            tint = -0.14f,
            saturation = 0.86f,
            glowHalation = 0.20f,
            grainAmount = 0.42f,
            grainSize = GrainSize.COARSE,
            lightLeakStyle = LightLeakStyle.VINTAGE_BURN,
            lightLeakIntensity = 0.32f,
            vignette = 0.28f,
            dateStampStyle = DateStampStyle.CLASSIC_ORANGE
        ),
        isBuiltIn = true,
        fullFilmName = "SEON Expired Color 200",
        processing = "Cross-shifted negative",
        isoRating = 200,
        processCode = "135 · EXP",
        stripeAccentHex = 0xFFE86C3C,
        cardTextHex = 0xFFF8F6EC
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
        HALATION_800T,
        // SEON curated café, festive & everyday profiles
        CLEAN,
        SEONGSU_CAFE,
        HANNAM_PASTEL,
        JEJU_MILK,
        GOLDEN_CHAI,
        DIWALI_AMBER,
        MONSOON_CAFE,
        // Y2K / 2000s CCD digicam profiles
        YEONNAM_CCD,
        POCKET_CCD_04,
        WARM_CCD_06,
        NIGHT_FLASH_02,
        // 35mm street, night & expired profiles
        BUSAN_FILM_400,
        EULJIRO_NIGHT,
        HONGDAE_35MM,
        SODIUM_NIGHT,
        MONSOON_BLUE,
        EXPIRED_200,
        // Instant integral print profiles
        POLAROID_600,
        INSTANT_SOFT,
        // Monochrome (B&W) profiles
        INDIE_MONO,
        HP5_400,
        TRIX_400,
        ACROS_100,
        DELTA_3200
    )

    fun byId(id: String?): FilmRecipe = all.find { it.id == id } ?: PORTRA_400
}
