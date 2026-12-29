package com.seon.camera

import com.seon.camera.engine.AnalysisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalysisEngineTest {

    @Test
    fun histogram_detectsPureHighlightAndShadowFrames() {
        val engine = AnalysisEngine(histBins = 16)
        val w = 32
        val h = 32
        val brightY = ByteArray(w * h) { 253.toByte() }
        val brightHist = engine.computeHistogramFromYuv(brightY, w, null, null, 0, 1, w, h, sampleStep = 1)
        assertEquals(1.0f, brightHist.highlightClipFraction, 0.001f)
        assertEquals(0.0f, brightHist.shadowClipFraction, 0.001f)
        assertEquals(1.0f, brightHist.luma[15], 0.001f)

        val darkY = ByteArray(w * h) { 2.toByte() }
        val darkHist = engine.computeHistogramFromYuv(darkY, w, null, null, 0, 1, w, h, sampleStep = 1)
        assertEquals(1.0f, darkHist.shadowClipFraction, 0.001f)
        assertEquals(1.0f, darkHist.luma[0], 0.001f)
    }

    @Test
    fun focusPeaking_detectsSharpVerticalEdgeAndIgnoresFlatFrame() {
        val engine = AnalysisEngine()
        val w = 64
        val h = 64
        val flat = ByteArray(w * h) { 120.toByte() }
        val out = ByteArray(32 * 32)
        engine.computeFocusPeakingMask(flat, w, w, h, 32, 32, edgeThreshold = 90, outMask = out)
        assertTrue("Flat frame should have zero peaking edges", out.all { it == 0.toByte() })

        val edge = ByteArray(w * h) { idx ->
            val x = idx % w
            if (x < w / 2) 20.toByte() else 230.toByte()
        }
        engine.computeFocusPeakingMask(edge, w, w, h, 32, 32, edgeThreshold = 90, outMask = out)
        assertTrue("Sharp vertical edge must trigger peaking pixels", out.any { (it.toInt() and 0xFF) > 100 })
    }
}
