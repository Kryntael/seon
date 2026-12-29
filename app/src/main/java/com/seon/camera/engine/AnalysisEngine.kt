package com.seon.camera.engine

import com.seon.camera.core.model.HistogramData
import kotlin.math.abs

/**
 * Pure-JVM frame analyzer computing normalized RGB/luma histograms and
 * downsampled Sobel focus-peaking edge masks from YUV plane buffers.
 */
class AnalysisEngine(
    private val histBins: Int = 64
) {
    private val lumaCounts = IntArray(256)
    private val redCounts = IntArray(256)
    private val greenCounts = IntArray(256)
    private val blueCounts = IntArray(256)

    /**
     * Computes a compact 64-bin normalized luma + RGB histogram from raw YUV_420_888 plane bytes.
     */
    fun computeHistogramFromYuv(
        yBytes: ByteArray,
        yRowStride: Int,
        uBytes: ByteArray?,
        vBytes: ByteArray?,
        uvRowStride: Int,
        uvPixelStride: Int,
        width: Int,
        height: Int,
        sampleStep: Int = 4
    ): HistogramData {
        lumaCounts.fill(0)
        redCounts.fill(0)
        greenCounts.fill(0)
        blueCounts.fill(0)

        var totalSamples = 0
        var highlightClip = 0
        var shadowClip = 0
        val step = sampleStep.coerceAtLeast(1)

        var y = 0
        while (y < height) {
            val yRowOffset = y * yRowStride
            val uvRowOffset = (y / 2) * uvRowStride
            var x = 0
            while (x < width) {
                val yIdx = yRowOffset + x
                if (yIdx >= yBytes.size) break
                val luma = yBytes[yIdx].toInt() and 0xFF
                lumaCounts[luma]++
                if (luma >= 250) highlightClip++
                if (luma <= 5) shadowClip++

                if (uBytes != null && vBytes != null) {
                    val uvIdx = uvRowOffset + (x / 2) * uvPixelStride
                    if (uvIdx < uBytes.size && uvIdx < vBytes.size) {
                        val u = (uBytes[uvIdx].toInt() and 0xFF) - 128
                        val v = (vBytes[uvIdx].toInt() and 0xFF) - 128
                        val r = (luma + (1.370705f * v).toInt()).coerceIn(0, 255)
                        val g = (luma - (0.337633f * u).toInt() - (0.698001f * v).toInt()).coerceIn(0, 255)
                        val b = (luma + (1.732446f * u).toInt()).coerceIn(0, 255)
                        redCounts[r]++
                        greenCounts[g]++
                        blueCounts[b]++
                    }
                } else {
                    redCounts[luma]++
                    greenCounts[luma]++
                    blueCounts[luma]++
                }

                totalSamples++
                x += step
            }
            y += step
        }

        if (totalSamples == 0) return HistogramData()

        val lumaOut = downsampleAndNormalize(lumaCounts, histBins)
        val redOut = downsampleAndNormalize(redCounts, histBins)
        val greenOut = downsampleAndNormalize(greenCounts, histBins)
        val blueOut = downsampleAndNormalize(blueCounts, histBins)

        return HistogramData(
            luma = lumaOut,
            red = redOut,
            green = greenOut,
            blue = blueOut,
            highlightClipFraction = highlightClip.toFloat() / totalSamples,
            shadowClipFraction = shadowClip.toFloat() / totalSamples
        )
    }

    private fun downsampleAndNormalize(src: IntArray, targetBins: Int): FloatArray {
        val dst = FloatArray(targetBins)
        val groupSize = src.size / targetBins
        var maxVal = 1
        for (bin in 0 until targetBins) {
            var sum = 0
            val start = bin * groupSize
            val end = if (bin == targetBins - 1) src.size else start + groupSize
            for (i in start until end) sum += src[i]
            dst[bin] = sum.toFloat()
            if (sum > maxVal) maxVal = sum
        }
        val inv = 1f / maxVal.toFloat()
        for (i in dst.indices) {
            // Slight gamma lift so subtle shadow/highlight distribution remains readable
            dst[i] = (dst[i] * inv).coerceIn(0f, 1f)
        }
        return dst
    }

    /**
     * Generates a compact Sobel edge intensity byte mask (0 or 255) suitable for real-time
     * focus peaking overlay on a viewfinder canvas.
     *
     * @param outMask preallocated array of size [outWidth] * [outHeight]
     */
    fun computeFocusPeakingMask(
        yBytes: ByteArray,
        yRowStride: Int,
        srcWidth: Int,
        srcHeight: Int,
        outWidth: Int,
        outHeight: Int,
        edgeThreshold: Int = 92,
        outMask: ByteArray
    ) {
        if (outWidth < 4 || outHeight < 4 || srcWidth < 4 || srcHeight < 4) return
        val xStep = srcWidth.toFloat() / outWidth
        val yStep = srcHeight.toFloat() / outHeight

        outMask.fill(0)
        for (oy in 1 until outHeight - 1) {
            val sy = (oy * yStep).toInt().coerceIn(1, srcHeight - 2)
            val rowTop = (sy - 1) * yRowStride
            val rowMid = sy * yRowStride
            val rowBot = (sy + 1) * yRowStride
            val outRow = oy * outWidth

            for (ox in 1 until outWidth - 1) {
                val sx = (ox * xStep).toInt().coerceIn(1, srcWidth - 2)
                if (rowBot + sx + 1 >= yBytes.size) continue

                val tl = yBytes[rowTop + sx - 1].toInt() and 0xFF
                val tc = yBytes[rowTop + sx].toInt() and 0xFF
                val tr = yBytes[rowTop + sx + 1].toInt() and 0xFF
                val ml = yBytes[rowMid + sx - 1].toInt() and 0xFF
                val mr = yBytes[rowMid + sx + 1].toInt() and 0xFF
                val bl = yBytes[rowBot + sx - 1].toInt() and 0xFF
                val bc = yBytes[rowBot + sx].toInt() and 0xFF
                val br = yBytes[rowBot + sx + 1].toInt() and 0xFF

                val gx = -tl + tr - 2 * ml + 2 * mr - bl + br
                val gy = -tl - 2 * tc - tr + bl + 2 * bc + br
                val mag = abs(gx) + abs(gy)
                if (mag > edgeThreshold) {
                    outMask[outRow + ox] = (mag.coerceAtMost(255)).toByte()
                }
            }
        }
    }
}
