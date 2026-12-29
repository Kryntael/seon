package com.seon.camera.engine

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.RequiresApi
import com.seon.camera.core.model.FilmRecipeParams

/**
 * Hardware-safe GPU RenderEffect for real-time viewfinder film previews.
 * Uses Android's native ColorMatrixColorFilter RenderEffect (API 31+) for smooth
 * frame rates across all mobile GPUs without shader compile stalls.
 * When a custom 3D .cube LUT is active, derives an accurate quick preview matrix
 * from the LUT statistics so the live viewfinder closely matches the developed shot.
 */
object LivePreviewShader {

    fun buildColorMatrix(params: FilmRecipeParams): ColorMatrix {
        if (!params.lutId.isNullOrBlank() && params.intensity > 0.001f) {
            val lut = CubeLutParser.loadLut(params.lutId)
            if (lut != null) {
                val stats = CubeLutParser.computeStats(lut)
                val approx = CubeLutParser.toRecipeParams(stats).copy(
                    exposure = params.exposure,
                    intensity = params.intensity
                )
                return ColorMatrix(ColorMath.buildColorMatrixArray(approx))
            }
        }
        return ColorMatrix(ColorMath.buildColorMatrixArray(params))
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun buildRenderEffect(
        params: FilmRecipeParams,
        width: Float,
        height: Float
    ): RenderEffect {
        return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(buildColorMatrix(params)))
    }
}
