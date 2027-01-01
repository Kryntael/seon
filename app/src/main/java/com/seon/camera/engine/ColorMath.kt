package com.seon.camera.engine

import com.seon.camera.core.model.FilmRecipeParams
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-JVM photographic math helpers for color matrices, Kelvin WB gains,
 * exposure/shutter/ISO formatting, and manual dial mappings.
 */
object ColorMath {

    /**
     * Converts a correlated color temperature (2000K..10000K) to normalized sRGB multipliers
     * using Tanner Helland's approximation.
     */
    fun kelvinToRgbMultipliers(kelvin: Int): Triple<Float, Float, Float> {
        val temp = (kelvin.coerceIn(2000, 10000)) / 100.0
        val r: Double
        val g: Double
        val b: Double

        if (temp <= 66.0) {
            r = 255.0
            g = 99.4708025861 * ln(temp) - 161.1195681661
            b = if (temp <= 19.0) 0.0 else 138.5177312231 * ln(temp - 10.0) - 305.0447927307
        } else {
            r = 329.698727446 * (temp - 60.0).pow(-0.1332047592)
            g = 288.1221695283 * (temp - 60.0).pow(-0.0755148492)
            b = 255.0
        }

        val rn = (r.coerceIn(1.0, 255.0) / 255.0).toFloat()
        val gn = (g.coerceIn(1.0, 255.0) / 255.0).toFloat()
        val bn = (b.coerceIn(1.0, 255.0) / 255.0).toFloat()

        // Relative to ~5500K neutral so Camera2 RGGB gains act symmetrically
        val neutralR = 1.0f
        val neutralG = 0.93f
        val neutralB = 0.88f

        // Invert tint for WB correction: warmer Kelvin boosts red and trims blue
        val invR = (neutralR / rn).coerceIn(0.6f, 2.2f)
        val invG = (neutralG / gn).coerceIn(0.75f, 1.5f)
        val invB = (neutralB / bn).coerceIn(0.6f, 2.4f)

        return Triple(invR, invG, invB)
    }

    /**
     * Converts Kelvin WB to Camera2 RggbChannelVector values [r, gEven, gOdd, b].
     */
    fun kelvinToRggbGains(kelvin: Int): FloatArray {
        val (rGain, gGain, bGain) = kelvinToRgbMultipliers(kelvin)
        // Normalize so greenEven/greenOdd remain near 1.0
        val norm = 1.0f / gGain.coerceAtLeast(0.01f)
        val r = (rGain * norm).coerceIn(0.8f, 3.0f)
        val g = 1.0f
        val b = (bGain * norm).coerceIn(0.8f, 3.0f)
        return floatArrayOf(r, g, g, b)
    }

    /**
     * Maps an arbitrary Kelvin color temperature (2500K..8500K) to the closest Android Camera2
     * AWB preset constant for devices without manual RGGB color correction support.
     */
    fun closestNativeAwbMode(kelvin: Int): Int = when {
        kelvin < 3600 -> 2 // CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT
        kelvin < 4600 -> 3 // CaptureRequest.CONTROL_AWB_MODE_FLUORESCENT
        kelvin < 6000 -> 5 // CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT
        kelvin < 7000 -> 6 // CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT
        else -> 8          // CaptureRequest.CONTROL_AWB_MODE_SHADE
    }

    /**
     * Builds a 4x5 Android-compatible ColorMatrix float array (20 floats)
     * reflecting exposure, contrast, fade/lift, temperature, tint, saturation,
     * pastel cafe wash, monochrome conversion, and overall filter intensity.
     */
    fun buildColorMatrixArray(params: FilmRecipeParams): FloatArray {
        val k = params.intensity.coerceIn(0f, 1f)
        if (k <= 0.001f) {
            return floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        }

        val exposureScale = 2.0f.pow(params.exposure * 0.65f)
        val contrastScale = (1f + params.contrast * 0.45f).coerceIn(0.45f, 1.85f)
        val fadeLift = (params.fade * 34f + params.pastelWash * 14f).coerceIn(0f, 64f)

        val contrastOffset = 128f * (1f - contrastScale)
        val baseOffset = contrastOffset + fadeLift + (params.shadows * 18f)

        val sat = if (params.isMonochrome) 0f else (params.saturation + params.vibrance * 0.25f).coerceIn(0f, 2.2f)
        val lumR = 0.2126f
        val lumG = 0.7152f
        val lumB = 0.0722f

        val sr = (1f - sat) * lumR
        val sg = (1f - sat) * lumG
        val sb = (1f - sat) * lumB

        val tempR = (1f + params.temperature * 0.14f).coerceIn(0.75f, 1.28f)
        val tempB = (1f - params.temperature * 0.15f).coerceIn(0.75f, 1.28f)
        val tintG = (1f - params.tint * 0.11f).coerceIn(0.80f, 1.22f)
        val tintRB = (1f + params.tint * 0.05f).coerceIn(0.88f, 1.15f)

        val pastelR = params.pastelWash * 8f
        val pastelG = params.pastelWash * 6f
        val pastelB = params.pastelWash * 9f

        val rGain = exposureScale * contrastScale * tempR * tintRB
        val gGain = exposureScale * contrastScale * tintG
        val bGain = exposureScale * contrastScale * tempB * tintRB

        val hlTrim = params.highlights * 0.05f

        val raw = floatArrayOf(
            rGain * (sr + sat) * (1f + hlTrim), rGain * sg, rGain * sb, 0f, baseOffset + pastelR,
            gGain * sr, gGain * (sg + sat) * (1f + hlTrim), gGain * sb, 0f, baseOffset + pastelG,
            bGain * sr, bGain * sg, bGain * (sb + sat) * (1f + hlTrim), 0f, baseOffset + pastelB,
            0f, 0f, 0f, 1f, 0f
        )

        // Prevent highlight overflow (> 255) on neutral white and sunlit highlight tones in
        // ColorMatrixColorFilter and GPU RenderEffect pipelines without over-penalizing saturated
        // profiles (summing only positive coefficients crushes white down to muddy gray).
        val highlightAnchors = arrayOf(
            floatArrayOf(255f, 255f, 255f),
            floatArrayOf(255f, 242f, 218f),
            floatArrayOf(239f, 227f, 204f),
            floatArrayOf(255f, 255f, 245f)
        )
        fun rowHighlightPeak(offsetIdx: Int): Float {
            val base = offsetIdx - 4
            var peak = Float.NEGATIVE_INFINITY
            for (s in highlightAnchors) {
                val v = raw[base] * s[0] + raw[base + 1] * s[1] + raw[base + 2] * s[2] + raw[offsetIdx]
                if (v > peak) peak = v
            }
            return peak
        }

        val maxPeak = maxOf(rowHighlightPeak(4), rowHighlightPeak(9), rowHighlightPeak(14))
        val full = if (maxPeak > 255f) {
            val maxOff = maxOf(raw[4], raw[9], raw[14]).coerceAtMost(240f)
            val denom = (maxPeak - maxOff).coerceAtLeast(1f)
            val scale = ((255f - maxOff) / denom).coerceIn(0.45f, 1f)
            FloatArray(20) { i ->
                val isRgbCoeff = (i in 0..2) || (i in 5..7) || (i in 10..12)
                if (isRgbCoeff) raw[i] * scale else raw[i]
            }
        } else {
            raw
        }

        if (k >= 0.999f) return full

        // Lerp between identity matrix and full matrix by intensity k
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        return FloatArray(20) { i -> identity[i] + (full[i] - identity[i]) * k }
    }

    val STANDARD_SHUTTER_NS: List<Long> = listOf(
        250_000L,       // 1/4000
        500_000L,       // 1/2000
        1_000_000L,     // 1/1000
        2_000_000L,     // 1/500
        4_000_000L,     // 1/250
        8_000_000L,     // 1/125
        16_666_667L,    // 1/60
        33_333_333L,    // 1/30
        66_666_667L,    // 1/15
        125_000_000L,   // 1/8
        250_000_000L,   // 1/4
        500_000_000L,   // 1/2
        1_000_000_000L  // 1s
    )

    val STANDARD_ISO_VALUES: List<Int> = listOf(50, 64, 100, 160, 200, 320, 400, 640, 800, 1250, 1600, 3200, 6400)

    fun formatShutterSpeed(ns: Long?): String {
        if (ns == null || ns <= 0L) return "AUTO"
        val sec = ns / 1_000_000_000.0
        return if (sec >= 0.6) {
            String.format(Locale.US, "%.1fs", sec).replace(".0s", "s")
        } else {
            val denom = (1.0 / sec).roundToInt().coerceAtLeast(1)
            "1/$denom"
        }
    }

    fun formatEv(evIndex: Int, step: Float): String {
        val value = evIndex * step
        return when {
            evIndex == 0 -> "0.0"
            value > 0f -> String.format(Locale.US, "+%.1f", value)
            else -> String.format(Locale.US, "%.1f", value)
        }
    }

    fun formatIso(iso: Int?): String = iso?.toString() ?: "AUTO"

    fun availableShutterValues(minNs: Long, maxNs: Long): List<Long> {
        val filtered = STANDARD_SHUTTER_NS.filter { it in minNs..maxNs }
        return if (filtered.isEmpty()) listOf(minNs.coerceAtLeast(1_000_000L)) else filtered
    }

    fun availableIsoValues(minIso: Int, maxIso: Int): List<Int> {
        val filtered = STANDARD_ISO_VALUES.filter { it in minIso..maxIso }
        return if (filtered.isEmpty()) listOf(minIso, maxIso).distinct() else filtered
    }

    /**
     * Computes 35mm full-frame equivalent focal length from real Camera2 sensor geometry.
     * Uses diagonal crop factor relative to a 36x24mm full-frame sensor (diagonal 43.2666mm).
     */
    fun computeFocalLength35mm(focalLengthMm: Float, sensorWidthMm: Float, sensorHeightMm: Float): Int {
        if (focalLengthMm <= 0f || sensorWidthMm <= 0f || sensorHeightMm <= 0f) return 24
        val sensorDiag = kotlin.math.sqrt(
            (sensorWidthMm * sensorWidthMm + sensorHeightMm * sensorHeightMm).toDouble()
        )
        val equiv = focalLengthMm * (43.266615 / sensorDiag)
        return equiv.roundToInt().coerceIn(10, 400)
    }
}
