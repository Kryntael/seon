package com.seon.camera.engine

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.seon.camera.core.model.DateStampPosition
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.GrainSize
import com.seon.camera.core.model.LightLeakStyle
import com.seon.camera.core.model.PolaroidFrameStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random

/**
 * Full-resolution non-destructive film & CCD rendering engine.
 * - Always renders from the untouched original bitmap.
 * - Supports exact 3D .cube LUTs with trilinear interpolation.
 * - Respects params.intensity (0f..1f) uniformly across color, LUT, and analog effects.
 * - Scales grain & light leaks proportionally to image dimensions so previews match exports.
 */
object FilmProcessor {

    fun render(
        source: Bitmap,
        params: FilmRecipeParams,
        frameConfig: FrameConfig = FrameConfig(),
        recipeName: String = "SEON",
        timestampMillis: Long = System.currentTimeMillis(),
        seed: Long = 20261227L,
        rotationDegrees: Int = 0
    ): Bitmap {
        val working = if ((rotationDegrees % 360) != 0) {
            val mat = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, mat, true)
        } else {
            source
        }
        val w = working.width
        val h = working.height
        val intensity = params.intensity.coerceIn(0f, 1f)

        val output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(output)

            // 1. Base color matrix pass (already scaled by intensity)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (intensity > 0.001f) {
                paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(ColorMath.buildColorMatrixArray(params)))
            }
            canvas.drawBitmap(working, 0f, 0f, paint)
            paint.colorFilter = null

            // 2. Exact 3D .cube LUT pass (when attached to recipe)
            if (intensity > 0.001f && !params.lutId.isNullOrBlank()) {
                val lut = CubeLutParser.loadLut(params.lutId)
                if (lut != null) {
                    CubeLutParser.applyToBitmap(output, lut, intensity)
                }
            }

            // 3. Soft dreamy pastel / CCD halation bloom pass
            if (intensity > 0.001f && params.glowHalation > 0.01f) {
                drawHalationGlow(canvas, output, w, h, params.glowHalation * intensity, params.pastelWash * intensity)
            }

            // 4. Subtle CCD chromatic aberration edge fringing
            if (intensity > 0.001f && params.chromaticAberration > 0.02f && w > 64 && h > 64) {
                drawChromaticFringing(canvas, output, w, h, params.chromaticAberration * intensity)
            }

            // 5. Pastel milky wash veil
            if (intensity > 0.001f && params.pastelWash > 0.02f) {
                val veilAlpha = (params.pastelWash * intensity * 36f).toInt().coerceIn(0, 60)
                val veilPaint = Paint().apply {
                    color = Color.argb(veilAlpha, 248, 236, 224)
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                }
                canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), veilPaint)
            }

            // 6. Light leak overlays (deterministic from seed for preview ↔ export parity)
            if (intensity > 0.001f && params.lightLeakStyle != LightLeakStyle.NONE && params.lightLeakIntensity > 0.01f) {
                drawLightLeak(canvas, w, h, params.lightLeakStyle, params.lightLeakIntensity * intensity, seed)
            }

            // 7. Optical vignette
            if (intensity > 0.001f && params.vignette > 0.01f) {
                drawVignette(canvas, w, h, params.vignette * intensity)
            }

            // 8. Organic film / CCD grain texture (proportional scaling so preview == export)
            if (intensity > 0.001f && params.grainAmount > 0.01f) {
                drawFilmGrain(canvas, w, h, params.grainAmount * intensity, params.grainSize, params.isMonochrome, seed)
            }

            // 9. Retro LED / film date stamp (skip when the frame border already prints the date)
            if (shouldDrawInPhotoDateStamp(params.dateStampStyle, frameConfig)) {
                drawDateStamp(canvas, w, h, params.dateStampStyle, params.dateStampPosition, timestampMillis)
            }
        } catch (t: Throwable) {
            if (working !== source && !working.isRecycled) working.recycle()
            if (!output.isRecycled) output.recycle()
            throw t
        } finally {
            if (working !== source && !working.isRecycled) working.recycle()
        }

        // 10. Optional Polaroid / 35mm film frame wrapper
        return if (frameConfig.style != PolaroidFrameStyle.NONE) {
            val framed = FrameRenderer.applyFrame(
                photo = output,
                config = frameConfig,
                recipeName = recipeName,
                timestampMillis = timestampMillis
            )
            if (framed !== output) output.recycle()
            framed
        } else {
            output
        }
    }

    private fun drawHalationGlow(
        canvas: Canvas,
        current: Bitmap,
        w: Int,
        h: Int,
        intensity: Float,
        pastelWash: Float
    ) {
        val scale = 8
        val sw = (w / scale).coerceAtLeast(16)
        val sh = (h / scale).coerceAtLeast(16)
        val small = Bitmap.createScaledBitmap(current, sw, sh, true)
        try {
            val rOff = (-18f + pastelWash * 14f).coerceIn(-24f, 0f)
            val gOff = (-22f + pastelWash * 12f).coerceIn(-28f, 0f)
            val bOff = (-26f + pastelWash * 12f).coerceIn(-32f, 0f)
            val bloomColorMatrix = ColorMatrix(
                floatArrayOf(
                    1.00f, 0f, 0f, 0f, rOff,
                    0f, 0.94f, 0f, 0f, gOff,
                    0f, 0f, 0.90f, 0f, bOff,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (intensity * 105f).toInt().coerceIn(0, 140)
                colorFilter = ColorMatrixColorFilter(bloomColorMatrix)
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
            }
            canvas.drawBitmap(small, null, RectF(0f, 0f, w.toFloat(), h.toFloat()), bloomPaint)
        } finally {
            small.recycle()
        }
    }

    private fun drawChromaticFringing(
        canvas: Canvas,
        current: Bitmap,
        w: Int,
        h: Int,
        amount: Float
    ) {
        val shift = (amount * minOf(w, h) * 0.0045f).coerceIn(1f, 12f)
        val fringePaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (amount * 48f).toInt().coerceIn(0, 64)
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
        }

        fringePaint.colorFilter = ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, 0f,
                    0f, 0f, 0f, 0f, 0f,
                    0f, 0f, 0f, 0f, 0f,
                    0f, 0f, 0f, 0.55f, 0f
                )
            )
        )
        canvas.drawBitmap(current, -shift, 0f, fringePaint)

        fringePaint.colorFilter = ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    0f, 0f, 0f, 0f, 0f,
                    0f, 0.3f, 0f, 0f, 0f,
                    0f, 0f, 1f, 0f, 0f,
                    0f, 0f, 0f, 0.55f, 0f
                )
            )
        )
        canvas.drawBitmap(current, shift, 0f, fringePaint)
    }

    private fun drawLightLeak(
        canvas: Canvas,
        w: Int,
        h: Int,
        style: LightLeakStyle,
        intensity: Float,
        seed: Long
    ) {
        val wf = w.toFloat()
        val hf = h.toFloat()
        val a = (intensity.coerceIn(0f, 1f) * 195f).toInt()
        val jitter = ((seed % 7) - 3) * 0.02f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
        }

        when (style) {
            LightLeakStyle.NONE -> return
            LightLeakStyle.AMBER_EDGE -> {
                paint.shader = LinearGradient(
                    0f, 0f, wf * (0.42f + jitter), hf * 0.25f,
                    intArrayOf(
                        Color.argb(a, 255, 118, 52),
                        Color.argb((a * 0.55f).toInt(), 255, 188, 108),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, wf, hf, paint)
            }
            LightLeakStyle.ROSE_CORNER -> {
                paint.shader = RadialGradient(
                    wf * (0.94f + jitter), hf * 0.12f, maxOf(wf, hf) * 0.58f,
                    intArrayOf(
                        Color.argb(a, 255, 145, 178),
                        Color.argb((a * 0.48f).toInt(), 255, 204, 180),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, wf, hf, paint)
            }
            LightLeakStyle.PRISM_STREAK -> {
                paint.shader = LinearGradient(
                    wf * 0.15f, 0f, wf * 0.72f, hf,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((a * 0.5f).toInt(), 255, 102, 168),
                        Color.argb((a * 0.6f).toInt(), 112, 232, 224),
                        Color.argb((a * 0.35f).toInt(), 255, 198, 128),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.35f, 0.52f, 0.68f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, wf, hf, paint)
            }
            LightLeakStyle.VINTAGE_BURN -> {
                paint.shader = RadialGradient(
                    wf * 0.04f, hf * 0.85f, maxOf(wf, hf) * 0.65f,
                    intArrayOf(
                        Color.argb(a, 255, 76, 38),
                        Color.argb((a * 0.6f).toInt(), 255, 148, 62),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.42f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, wf, hf, paint)
            }
        }
    }

    private fun drawVignette(canvas: Canvas, w: Int, h: Int, amount: Float) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = maxOf(w, h) * 0.74f
        val edgeAlpha = (amount.coerceIn(0f, 1f) * 165f).toInt()

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb((edgeAlpha * 0.25f).toInt(), 14, 10, 8),
                    Color.argb(edgeAlpha, 12, 9, 8)
                ),
                floatArrayOf(0.45f, 0.76f, 1.0f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }

    @Volatile
    private var cachedColorGrainTile: Bitmap? = null

    @Volatile
    private var cachedMonoGrainTile: Bitmap? = null

    private fun getOrCreateGrainTile(mono: Boolean): Bitmap {
        val existing = if (mono) cachedMonoGrainTile else cachedColorGrainTile
        if (existing != null && !existing.isRecycled) return existing

        val tileSide = 180
        val noise = Bitmap.createBitmap(tileSide, tileSide, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(tileSide * tileSide)
        val rng = Random(if (mono) 19980412L else 20030917L)
        val strength = 44f

        for (i in pixels.indices) {
            val base = 128 + ((rng.nextGaussian() * strength).toInt()).coerceIn(-115, 115)
            if (mono) {
                val g = base.coerceIn(0, 255)
                pixels[i] = Color.argb(128, g, g, g)
            } else {
                val r = (base + rng.nextInt(13) - 6).coerceIn(0, 255)
                val g = (base + rng.nextInt(9) - 4).coerceIn(0, 255)
                val b = (base + rng.nextInt(15) - 7).coerceIn(0, 255)
                pixels[i] = Color.argb(128, r, g, b)
            }
        }
        noise.setPixels(pixels, 0, tileSide, 0, 0, tileSide, tileSide)
        if (mono) cachedMonoGrainTile = noise else cachedColorGrainTile = noise
        return noise
    }

    private fun drawFilmGrain(
        canvas: Canvas,
        w: Int,
        h: Int,
        amount: Float,
        size: GrainSize,
        mono: Boolean,
        seed: Long
    ) {
        val noise = getOrCreateGrainTile(mono)
        val grainPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (amount.coerceIn(0f, 1f) * 145f).toInt()
            xfermode = PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
        }

        // Resolution-independent grain scaling: proportional to image dimensions so 1080px preview == 4096px export
        val minDim = minOf(w, h).toFloat()
        val step = (minDim * 0.145f * size.scaleFactor).toInt().coerceAtLeast(48)
        val ox = -(((seed ushr 3) % 100L).toFloat() / 100f * step * 0.35f).toInt()
        val oy = -(((seed ushr 9) % 100L).toFloat() / 100f * step * 0.35f).toInt()

        var y = oy
        while (y < h) {
            var x = ox
            while (x < w) {
                canvas.drawBitmap(
                    noise,
                    null,
                    RectF(x.toFloat(), y.toFloat(), (x + step).toFloat(), (y + step).toFloat()),
                    grainPaint
                )
                x += step
            }
            y += step
        }
    }

    private fun drawDateStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        style: DateStampStyle,
        position: DateStampPosition,
        timestampMillis: Long
    ) {
        val date = Date(timestampMillis)
        val text = when (style) {
            DateStampStyle.OFF -> return
            DateStampStyle.CLASSIC_ORANGE -> SimpleDateFormat("''yy MM dd", Locale.US).format(date)
            DateStampStyle.CCD_MINT -> SimpleDateFormat("yyyy.MM.dd", Locale.US).format(date)
            DateStampStyle.FILM_WHITE -> SimpleDateFormat("yy.MM.dd  HH:mm", Locale.US).format(date)
            DateStampStyle.SEOUL_PASTEL -> SimpleDateFormat("''yy · MM · dd", Locale.US).format(date)
        }

        val textColor = when (style) {
            DateStampStyle.OFF -> return
            DateStampStyle.CLASSIC_ORANGE -> Color.rgb(255, 118, 42)
            DateStampStyle.CCD_MINT -> Color.rgb(165, 248, 224)
            DateStampStyle.FILM_WHITE -> Color.rgb(248, 244, 232)
            DateStampStyle.SEOUL_PASTEL -> Color.rgb(255, 208, 198)
        }

        val minDim = minOf(w, h).toFloat()
        val fontSize = (minDim * 0.036f).coerceIn(16f, 160f)
        val padX = minDim * 0.055f
        val padY = minDim * 0.055f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = fontSize
            letterSpacing = 0.08f
            color = Color.argb(128, 10, 10, 12)
            maskFilter = BlurMaskFilter(fontSize * 0.22f, BlurMaskFilter.Blur.NORMAL)
        }

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = fontSize
            letterSpacing = 0.08f
            color = Color.argb(140, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
            maskFilter = BlurMaskFilter(fontSize * 0.28f, BlurMaskFilter.Blur.NORMAL)
        }

        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = fontSize
            letterSpacing = 0.08f
            color = textColor
        }

        val textWidth = corePaint.measureText(text)
        val x = when (position) {
            DateStampPosition.BOTTOM_RIGHT, DateStampPosition.TOP_RIGHT -> w - padX - textWidth
            DateStampPosition.BOTTOM_LEFT -> padX
        }
        val y = when (position) {
            DateStampPosition.BOTTOM_RIGHT, DateStampPosition.BOTTOM_LEFT -> h - padY
            DateStampPosition.TOP_RIGHT -> padY + fontSize
        }

        val shadowOffset = (fontSize * 0.055f).coerceAtLeast(1f)
        canvas.drawText(text, x + shadowOffset, y + shadowOffset, shadowPaint)
        canvas.drawText(text, x, y, glowPaint)
        canvas.drawText(text, x, y, corePaint)
    }

    /**
     * Suppresses the in-photo LED date stamp when a Polaroid or 35mm frame is already
     * printing the date in its border so the date never appears twice.
     */
    fun shouldDrawInPhotoDateStamp(style: DateStampStyle, frameConfig: FrameConfig): Boolean {
        if (style == DateStampStyle.OFF) return false
        val frameShowsDate = frameConfig.style != PolaroidFrameStyle.NONE && frameConfig.showDateInFrame
        return !frameShowsDate
    }
}
