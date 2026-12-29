package com.seon.camera

import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.engine.ColorMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMathTest {

    @Test
    fun kelvinToRggbGains_keepsGreenNormalizedAndWarmHigherRed() {
        val warm = ColorMath.kelvinToRggbGains(3200)
        val cool = ColorMath.kelvinToRggbGains(7500)
        assertEquals(4, warm.size)
        assertEquals(1.0f, warm[1], 0.001f)
        assertEquals(1.0f, warm[2], 0.001f)
        assertTrue("Cool WB correction should boost red relative to warm WB", cool[0] > warm[0])
        assertTrue("Warm WB correction should boost blue relative to cool WB", warm[3] > cool[3])
    }

    @Test
    fun buildColorMatrix_neutralIsNearIdentity() {
        val m = ColorMath.buildColorMatrixArray(FilmRecipeParams())
        assertEquals(20, m.size)
        assertEquals(1f, m[0], 0.01f)
        assertEquals(1f, m[6], 0.01f)
        assertEquals(1f, m[12], 0.01f)
        assertEquals(0f, m[4], 0.01f)
        assertEquals(1f, m[18], 0.001f)
    }

    @Test
    fun buildColorMatrix_monochromeProducesEqualChannelWeights() {
        val m = ColorMath.buildColorMatrixArray(FilmRecipeParams(isMonochrome = true))
        assertEquals(m[0], m[5], 0.001f)
        assertEquals(m[1], m[6], 0.001f)
        assertEquals(m[2], m[7], 0.001f)
    }

    @Test
    fun shutterSpeedFormatting_coversFractionalAndLongExposures() {
        assertEquals("AUTO", ColorMath.formatShutterSpeed(null))
        assertEquals("1/1000", ColorMath.formatShutterSpeed(1_000_000L))
        assertEquals("1/125", ColorMath.formatShutterSpeed(8_000_000L))
        assertEquals("1s", ColorMath.formatShutterSpeed(1_000_000_000L))
    }

    @Test
    fun evFormatting_signsProperly() {
        assertEquals("0.0", ColorMath.formatEv(0, 1f / 3f))
        assertEquals("+1.0", ColorMath.formatEv(3, 1f / 3f))
        assertEquals("-0.7", ColorMath.formatEv(-2, 1f / 3f))
    }
}
