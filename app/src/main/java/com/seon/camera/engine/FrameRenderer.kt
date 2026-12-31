package com.seon.camera.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.seon.camera.core.model.CaptionFontStyle
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.PolaroidFrameStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random

/**
 * Renders Polaroid, Instax, Pastel Seoul, Matte Noir, and 35mm film-strip frames
 * around an already graded bitmap.
 */
object FrameRenderer {

    fun applyFrame(
        photo: Bitmap,
        config: FrameConfig,
        recipeName: String,
        timestampMillis: Long
    ): Bitmap {
        val style = config.style
        if (style == PolaroidFrameStyle.NONE) return photo

        val pw = photo.width.toFloat()
        val ph = photo.height.toFloat()

        return if (style == PolaroidFrameStyle.FILM_35MM) {
            renderFilm35mmFrame(photo, config, recipeName, timestampMillis)
        } else {
            renderPolaroidFrame(photo, pw, ph, config, recipeName, timestampMillis)
        }
    }

    private fun renderPolaroidFrame(
        photo: Bitmap,
        pw: Float,
        ph: Float,
        config: FrameConfig,
        recipeName: String,
        timestampMillis: Long
    ): Bitmap {
        val style = config.style
        val sidePad = (pw * 0.068f).coerceAtLeast(16f)
        val topPad = sidePad
        val bottomChin = (pw * 0.25f).coerceAtLeast(58f)

        val outW = (pw + sidePad * 2f).toInt()
        val outH = (ph + topPad + bottomChin).toInt()
        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val bgColor = style.bgHex.toInt()
        val textColor = style.textHex.toInt()
        canvas.drawColor(bgColor)

        // Subtle tactile paper texture dots on the Polaroid border
        if (config.paperTexture > 0.01f) {
            val paperPaint = Paint().apply {
                color = if (style == PolaroidFrameStyle.MATTE_BLACK) {
                    Color.argb((config.paperTexture * 20).toInt(), 255, 255, 255)
                } else {
                    Color.argb((config.paperTexture * 22).toInt(), 110, 96, 82)
                }
            }
            val rng = Random(timestampMillis)
            val count = ((outW + outH) * 0.65f * config.paperTexture).toInt().coerceIn(80, 1800)
            for (i in 0 until count) {
                val px = rng.nextFloat() * outW
                val py = rng.nextFloat() * outH
                if (py < topPad || py > topPad + ph || px < sidePad || px > sidePad + pw) {
                    canvas.drawPoint(px, py, paperPaint)
                }
            }
        }

        // Photo window with optional soft inner radius & subtle inset border
        val innerRect = RectF(sidePad, topPad, sidePad + pw, topPad + ph)
        val cornerRadius = if (config.roundedInnerWindow) pw * 0.016f else 0f

        canvas.save()
        if (cornerRadius > 0f) {
            val clipPath = android.graphics.Path().apply {
                addRoundRect(innerRect, cornerRadius, cornerRadius, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
        }
        canvas.drawBitmap(photo, sidePad, topPad, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = (pw * 0.002f).coerceAtLeast(1f)
            color = if (style == PolaroidFrameStyle.MATTE_BLACK) {
                Color.argb(40, 255, 255, 255)
            } else {
                Color.argb(38, 40, 34, 28)
            }
        }
        canvas.drawRoundRect(innerRect, cornerRadius, cornerRadius, hairlinePaint)

        // Caption & metadata in bottom chin
        val chinTop = topPad + ph
        val chinCenterY = chinTop + bottomChin * 0.46f

        val captionTypeface = when (config.captionFont) {
            CaptionFontStyle.CLEAN -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            CaptionFontStyle.TYPEWRITER -> Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            CaptionFontStyle.SCRIPT -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }

        val captionText = config.caption.trim()
        if (captionText.isNotEmpty()) {
            val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                typeface = captionTypeface
                textSize = (pw * 0.044f).coerceIn(14f, 96f)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(captionText.take(44), outW * 0.5f, chinCenterY, captionPaint)
        }

        val metaSize = (pw * 0.025f).coerceIn(10f, 52f)
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = metaSize
            letterSpacing = 0.06f
        }
        val metaY = chinTop + bottomChin * (if (captionText.isNotEmpty()) 0.78f else 0.55f)

        if (config.showRecipeTag) {
            metaPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(recipeName.uppercase().take(18), sidePad, metaY, metaPaint)
        }
        if (config.showDateInFrame) {
            val dateStr = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(timestampMillis))
            metaPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(dateStr, sidePad + pw, metaY, metaPaint)
        }

        return result
    }

    private fun renderFilm35mmFrame(
        photo: Bitmap,
        config: FrameConfig,
        recipeName: String,
        timestampMillis: Long
    ): Bitmap {
        val pw = photo.width.toFloat()
        val ph = photo.height.toFloat()
        val sidePad = (pw * 0.032f).coerceAtLeast(10f)
        val rebateBand = (pw * 0.095f).coerceAtLeast(28f)

        val outW = (pw + sidePad * 2f).toInt()
        val outH = (ph + rebateBand * 2f).toInt()
        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.drawColor(Color.rgb(12, 11, 12))

        // Sprocket holes top and bottom
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(34, 33, 35) }
        val holeW = rebateBand * 0.34f
        val holeH = rebateBand * 0.44f
        val holeRadius = holeW * 0.22f
        val pitch = holeW * 1.95f
        val topHoleY = (rebateBand - holeH) * 0.32f
        val botHoleY = outH - topHoleY - holeH

        var hx = sidePad
        while (hx + holeW < outW - sidePad * 0.5f) {
            canvas.drawRoundRect(RectF(hx, topHoleY, hx + holeW, topHoleY + holeH), holeRadius, holeRadius, holePaint)
            canvas.drawRoundRect(RectF(hx, botHoleY, hx + holeW, botHoleY + holeH), holeRadius, holeRadius, holePaint)
            hx += pitch
        }

        // Photo center
        canvas.drawBitmap(photo, sidePad, rebateBand, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

        // Amber film rebate markings
        val baseMarkSize = (rebateBand * 0.24f).coerceIn(9f, 40f)
        val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(232, 176, 126)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = baseMarkSize
            letterSpacing = 0.08f
        }
        val frameNum = ((timestampMillis / 1000L) % 36L).toInt() + 1
        val frameLabel = "${frameNum}A"
        markPaint.textAlign = Paint.Align.RIGHT
        val frameLabelWidth = markPaint.measureText(frameLabel)
        canvas.drawText(frameLabel, outW - sidePad, rebateBand * 0.88f, markPaint)

        val leftLabel = resolveRebateLabel(recipeName)
        val maxLeftWidth = (outW - sidePad * 2f - frameLabelWidth - rebateBand * 0.5f).coerceAtLeast(40f)
        val measuredLeft = markPaint.measureText(leftLabel)
        if (measuredLeft > maxLeftWidth) {
            markPaint.textSize = (baseMarkSize * (maxLeftWidth / measuredLeft)).coerceAtLeast(8f)
        }
        markPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(leftLabel, sidePad, rebateBand * 0.88f, markPaint)
        markPaint.textSize = baseMarkSize

        val dateStr = if (config.showDateInFrame) {
            SimpleDateFormat("''yy MM dd", Locale.US).format(Date(timestampMillis))
        } else ""
        val botText = listOfNotNull(
            config.caption.trim().takeIf { it.isNotEmpty() },
            dateStr.takeIf { it.isNotEmpty() }
        ).joinToString("  ·  ")
        if (botText.isNotEmpty()) {
            markPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(botText.take(40), outW * 0.5f, outH - rebateBand * 0.62f, markPaint)
        }

        return result
    }

    /**
     * Builds the 35mm rebate text using the matching built-in profile's actual ISO rating
     * (never hardcoding 400 or truncating names like "EULJIRO NIGHT").
     */
    fun resolveRebateLabel(recipeName: String): String {
        val trimmed = recipeName.trim()
        val matchedIso = com.seon.camera.core.presets.BuiltInRecipes.all
            .firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
            ?.isoRating
        val prefix = if (matchedIso != null && matchedIso > 0) "SEON $matchedIso" else "SEON"
        return if (trimmed.isNotEmpty()) "$prefix  •  ${trimmed.uppercase(Locale.US)}" else prefix
    }

    /**
     * Generates a 2x2 vintage analog contact sheet from 1-4 photos with amber rebate markings.
     */
    fun renderContactSheet(
        photos: List<Bitmap>,
        labels: List<String>,
        title: String = "SEON CONTACT SHEET",
        timestampMillis: Long = System.currentTimeMillis()
    ): Bitmap {
        val cols = 2
        val rows = 2
        val cellW = 720
        val cellH = 900
        val pad = 36
        val headerH = 110
        val labelH = 44
        val footerH = 72

        val outW = pad + cols * cellW + (cols - 1) * pad + pad
        val outH = headerH + rows * (cellH + labelH) + (rows - 1) * pad + footerH

        val sheet = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.rgb(12, 12, 14))

        val amberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 184, 0)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 26f
            letterSpacing = 0.08f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(168, 162, 154)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = 20f
            letterSpacing = 0.05f
        }

        val dateStr = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(timestampMillis))
        canvas.drawText(title.uppercase(Locale.US), pad.toFloat(), 66f, amberPaint)
        mutedPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(dateStr, (outW - pad).toFloat(), 66f, mutedPaint)
        mutedPaint.textAlign = Paint.Align.LEFT

        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        for (i in 0 until minOf(photos.size, 4)) {
            val col = i % cols
            val row = i / cols
            val x = pad + col * (cellW + pad)
            val y = headerH + row * (cellH + labelH + pad)
            val src = photos[i]

            // Center-crop photo nicely into cell
            val srcRatio = src.width.toFloat() / src.height.toFloat().coerceAtLeast(1f)
            val dstRatio = cellW.toFloat() / cellH.toFloat()
            val cropRect = if (srcRatio > dstRatio) {
                val cw = (src.height * dstRatio).toInt()
                val left = ((src.width - cw) / 2).coerceAtLeast(0)
                android.graphics.Rect(left, 0, left + cw, src.height)
            } else {
                val ch = (src.width / dstRatio).toInt()
                val top = ((src.height - ch) / 2).coerceAtLeast(0)
                android.graphics.Rect(0, top, src.width, top + ch)
            }
            canvas.drawBitmap(src, cropRect, RectF(x.toFloat(), y.toFloat(), (x + cellW).toFloat(), (y + cellH).toFloat()), imgPaint)

            val caption = "${i + 1}A  ·  ${labels.getOrNull(i).orEmpty().uppercase(Locale.US).take(26)}"
            canvas.drawText(caption, x.toFloat(), (y + cellH + 30).toFloat(), mutedPaint)
        }

        mutedPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("SEON  •  DEVELOPED FROM ORIGINAL", outW * 0.5f, (outH - 28).toFloat(), mutedPaint)
        return sheet
    }
}
