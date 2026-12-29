package com.seon.camera

import com.seon.camera.engine.ColorMath
import com.seon.camera.engine.CubeLutParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CubeLutAndFocalLengthTest {

    @Test
    fun focalLength35mm_computesRealisticEquivalents() {
        // Typical 1/1.56" smartphone sensor (~8.2x6.1mm, ~10.2mm diag) with 5.6mm lens -> ~24mm
        val mainEq = ColorMath.computeFocalLength35mm(5.6f, 8.2f, 6.1f)
        assertTrue("Expected ~24mm eq, got $mainEq", mainEq in 22..26)

        // Typical ultra-wide lens (~2.2mm on 1/2.55" ~5.6x4.2mm sensor) -> ~14mm
        val wideEq = ColorMath.computeFocalLength35mm(2.2f, 5.6f, 4.2f)
        assertTrue("Expected ~14mm eq, got $wideEq", wideEq in 12..16)
    }

    @Test
    fun cubeLutParser_parsesWarm2x2x2LutAndRejectsInvalid() {
        val sampleWarm = """
            TITLE "Seoul Cafe LUT"
            LUT_3D_SIZE 2
            0.05 0.04 0.03
            0.98 0.08 0.05
            0.05 0.90 0.04
            0.98 0.92 0.08
            0.08 0.06 0.85
            0.98 0.12 0.82
            0.10 0.92 0.82
            0.98 0.96 0.90
        """.trimIndent()

        val parsed = CubeLutParser.toRecipe(sampleWarm)
        assertTrue(parsed.isSuccess)
        val recipe = parsed.getOrThrow()
        assertEquals("Seoul Cafe LUT", recipe.name)
        assertTrue("Expected slight black lift fade", recipe.params.fade > 0.02f)

        val bad = CubeLutParser.parseCube("NOT A LUT")
        assertTrue(bad.isFailure)
    }
}
