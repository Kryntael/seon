package com.seon.camera

import com.seon.camera.core.model.ExportResolutionOption
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.engine.ColorMath
import com.seon.camera.engine.CubeLutParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReliabilityAndLutTest {

    @Test
    fun cubeLutTrilinear_interpolatesMidpointAndIdentityAccurately() {
        val identityCube = """
            TITLE "Identity"
            LUT_3D_SIZE 2
            0 0 0
            1 0 0
            0 1 0
            1 1 0
            0 0 1
            1 0 1
            0 1 1
            1 1 1
        """.trimIndent()

        val lut = CubeLutParser.parseCubeData(identityCube).getOrThrow()
        val out = FloatArray(3)

        CubeLutParser.applyTrilinear(lut, 0.25f, 0.5f, 0.75f, out)
        assertEquals(0.25f, out[0], 0.001f)
        assertEquals(0.50f, out[1], 0.001f)
        assertEquals(0.75f, out[2], 0.001f)
    }

    @Test
    fun cubeLutTrilinear_preservesChannelSwapExactly() {
        // Maps red -> blue, blue -> red to prove colors aren't approximated with sliders
        val swapCube = """
            TITLE "RB Swap"
            LUT_3D_SIZE 2
            0 0 0
            0 0 1
            0 1 0
            0 1 1
            1 0 0
            1 0 1
            1 1 0
            1 1 1
        """.trimIndent()

        val lut = CubeLutParser.parseCubeData(swapCube).getOrThrow()
        val out = FloatArray(3)
        CubeLutParser.applyTrilinear(lut, 1f, 0.2f, 0f, out)
        assertEquals(0f, out[0], 0.001f)
        assertEquals(0.2f, out[1], 0.001f)
        assertEquals(1f, out[2], 0.001f)
    }

    @Test
    fun cubeLutParser_rejects1dLutAndSanitizesIds() {
        val lut1d = "LUT_1D_SIZE 2\n0 0 0\n1 1 1"
        assertTrue(CubeLutParser.parseCubeData(lut1d).isFailure)
        assertEquals("my_lut__test", CubeLutParser.sanitizeId("my/lut..test"))
    }

    @Test
    fun colorMatrix_intensityZeroProducesIdentityAndMidpointBlends() {
        val styled = FilmRecipeParams(contrast = 0.6f, temperature = 0.8f, fade = 0.5f, saturation = 0.3f, intensity = 0f)
        val zeroMat = ColorMath.buildColorMatrixArray(styled)
        assertEquals(1f, zeroMat[0], 0.0001f)
        assertEquals(1f, zeroMat[6], 0.0001f)
        assertEquals(1f, zeroMat[12], 0.0001f)
        assertEquals(0f, zeroMat[4], 0.0001f)

        val fullMat = ColorMath.buildColorMatrixArray(styled.copy(intensity = 1f))
        val halfMat = ColorMath.buildColorMatrixArray(styled.copy(intensity = 0.5f))
        assertEquals((zeroMat[0] + fullMat[0]) * 0.5f, halfMat[0], 0.001f)
        assertEquals((zeroMat[4] + fullMat[4]) * 0.5f, halfMat[4], 0.001f)
    }

    @Test
    fun filmRecipeParams_neutralRespectsIntensityAndLutId() {
        assertTrue(FilmRecipeParams(contrast = 0.8f, intensity = 0f).isNeutral())
        assertFalse(FilmRecipeParams(lutId = "lut_custom_1").isNeutral())
    }

    @Test
    fun resolutionTargets_orderMonotonically() {
        assertTrue(ExportResolutionOption.FULL.maxDim > ExportResolutionOption.BALANCED.maxDim)
        assertTrue(ExportResolutionOption.BALANCED.maxDim > ExportResolutionOption.COMPACT.maxDim)
        assertTrue(ExportResolutionOption.FULL.captureTargetWidth > ExportResolutionOption.BALANCED.captureTargetWidth)
    }

    @Test
    fun closestNativeAwbMode_mapsKelvinRangesCorrectly() {
        assertEquals(2, ColorMath.closestNativeAwbMode(3000)) // Incandescent
        assertEquals(3, ColorMath.closestNativeAwbMode(4000)) // Fluorescent
        assertEquals(5, ColorMath.closestNativeAwbMode(5500)) // Daylight
        assertEquals(6, ColorMath.closestNativeAwbMode(6500)) // Cloudy
        assertEquals(8, ColorMath.closestNativeAwbMode(7800)) // Shade
    }
}
