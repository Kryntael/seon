package com.seon.camera.engine

import android.graphics.Bitmap
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import java.io.File
import java.util.LinkedHashMap
import java.util.UUID
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Pure-Kotlin 3D .cube LUT parser, trilinear interpolator, and bounded disk/memory store.
 * Preserves exact .cube color transformations during non-destructive rendering instead of
 * approximating them with tone sliders.
 */
object CubeLutParser {

    private const val MAX_CACHED_LUTS = 4
    private val safeIdRegex = Regex("[^a-zA-Z0-9_-]")

    @Volatile
    private var storageDir: File? = null

    private val lutCache: MutableMap<String, CubeLutData> =
        object : LinkedHashMap<String, CubeLutData>(MAX_CACHED_LUTS + 1, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CubeLutData>?): Boolean {
                return size > MAX_CACHED_LUTS
            }
        }

    data class CubeLutData(
        val title: String,
        val size: Int,
        val table: FloatArray,
        val domainMin: FloatArray = floatArrayOf(0f, 0f, 0f),
        val domainMax: FloatArray = floatArrayOf(1f, 1f, 1f)
    ) {
        val entryCount: Int get() = size * size * size

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is CubeLutData) return false
            return title == other.title && size == other.size && table.contentEquals(other.table)
        }

        override fun hashCode(): Int = 31 * title.hashCode() + size
    }

    data class ParsedLutStats(
        val title: String,
        val size: Int,
        val entryCount: Int,
        val blackLift: Float,
        val contrastSlope: Float,
        val warmthShift: Float,
        val tintShift: Float,
        val saturationScale: Float
    )

    fun initStore(lutsDirectory: File) {
        storageDir = lutsDirectory.apply { mkdirs() }
    }

    fun sanitizeId(raw: String): String = raw.replace(safeIdRegex, "_").take(48).ifEmpty { "lut" }

    fun saveLutRaw(lutId: String, rawText: String): Boolean {
        val dir = storageDir ?: return false
        val safe = sanitizeId(lutId)
        val parsed = parseCubeData(rawText).getOrNull() ?: return false
        return runCatching {
            val file = File(dir, "$safe.cube")
            val tmp = File(dir, "$safe.cube.tmp")
            tmp.writeText(rawText)
            if (!tmp.renameTo(file)) {
                file.writeText(rawText)
                tmp.delete()
            }
            synchronized(lutCache) { lutCache[safe] = parsed }
            true
        }.getOrDefault(false)
    }

    fun loadLut(lutId: String?): CubeLutData? {
        if (lutId.isNullOrBlank()) return null
        val safe = sanitizeId(lutId)
        synchronized(lutCache) {
            lutCache[safe]?.let { return it }
        }
        val dir = storageDir ?: return null
        val file = File(dir, "$safe.cube")
        if (!file.exists() || !file.canRead()) return null
        val parsed = runCatching { parseCubeData(file.readText()).getOrNull() }.getOrNull() ?: return null
        synchronized(lutCache) { lutCache[safe] = parsed }
        return parsed
    }

    fun deleteLut(lutId: String?) {
        if (lutId.isNullOrBlank()) return
        val safe = sanitizeId(lutId)
        synchronized(lutCache) { lutCache.remove(safe) }
        storageDir?.let { dir -> runCatching { File(dir, "$safe.cube").delete() } }
    }

    /**
     * Parses an Adobe/Iridas .cube 3D LUT file into exact packed RGB float data.
     */
    fun parseCubeData(rawText: String, fallbackName: String = "Imported LUT"): Result<CubeLutData> {
        return runCatching {
            var title = fallbackName.trim().ifEmpty { "Imported LUT" }
            var lutSize = 0
            val domainMin = floatArrayOf(0f, 0f, 0f)
            val domainMax = floatArrayOf(1f, 1f, 1f)
            var expected = 0
            var table: FloatArray? = null
            var writeIdx = 0
            val overflow = ArrayList<Float>()

            rawText.lineSequence().forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("#")) return@forEach
                when {
                    line.startsWith("TITLE", ignoreCase = true) -> {
                        val cleaned = line.substringAfter("TITLE", "").trim().trim('"')
                        if (cleaned.isNotEmpty()) title = cleaned.take(32)
                    }
                    line.startsWith("LUT_3D_SIZE", ignoreCase = true) -> {
                        val parsedSize = line.substringAfter("LUT_3D_SIZE", "").trim().toIntOrNull() ?: 0
                        require(parsedSize in 2..65) { "Unsupported LUT_3D_SIZE: $parsedSize (expected 2–65)" }
                        lutSize = parsedSize
                        expected = lutSize * lutSize * lutSize
                        table = FloatArray(expected * 3)
                    }
                    line.startsWith("DOMAIN_MIN", ignoreCase = true) -> {
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size >= 4) {
                            domainMin[0] = parts[1].toFloatOrNull() ?: 0f
                            domainMin[1] = parts[2].toFloatOrNull() ?: 0f
                            domainMin[2] = parts[3].toFloatOrNull() ?: 0f
                        }
                    }
                    line.startsWith("DOMAIN_MAX", ignoreCase = true) -> {
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size >= 4) {
                            domainMax[0] = parts[1].toFloatOrNull() ?: 1f
                            domainMax[1] = parts[2].toFloatOrNull() ?: 1f
                            domainMax[2] = parts[3].toFloatOrNull() ?: 1f
                        }
                    }
                    line.startsWith("LUT_1D_SIZE", ignoreCase = true) -> {
                        error("1D .cube LUTs are not supported; please import a 3D .cube LUT")
                    }
                    else -> {
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size >= 3) {
                            val r = parts[0].toFloatOrNull()
                            val g = parts[1].toFloatOrNull()
                            val b = parts[2].toFloatOrNull()
                            if (r != null && g != null && b != null) {
                                val cr = r.coerceIn(0f, 1f)
                                val cg = g.coerceIn(0f, 1f)
                                val cb = b.coerceIn(0f, 1f)
                                val arr = table
                                if (arr != null && writeIdx + 2 < arr.size) {
                                    arr[writeIdx++] = cr
                                    arr[writeIdx++] = cg
                                    arr[writeIdx++] = cb
                                } else if (arr == null) {
                                    overflow.add(cr)
                                    overflow.add(cg)
                                    overflow.add(cb)
                                }
                            }
                        }
                    }
                }
            }

            require(lutSize >= 2) { "Missing or invalid LUT_3D_SIZE header" }
            val finalTable = table ?: error("LUT table missing")
            if (writeIdx == 0 && overflow.size >= expected * 3) {
                for (i in 0 until expected * 3) finalTable[i] = overflow[i]
                writeIdx = expected * 3
            }
            require(writeIdx >= expected * 3) {
                "Incomplete .cube file: expected $expected RGB entries, found ${writeIdx / 3}"
            }

            CubeLutData(
                title = title,
                size = lutSize,
                table = finalTable,
                domainMin = domainMin,
                domainMax = domainMax
            )
        }
    }

    /**
     * Exact trilinear interpolation in 3D LUT space (red varies fastest per .cube spec).
     */
    fun applyTrilinear(lut: CubeLutData, r: Float, g: Float, b: Float, outRgb: FloatArray) {
        val n = lut.size
        val maxIdx = (n - 1).toFloat()
        val tbl = lut.table

        val nr = ((r - lut.domainMin[0]) / (lut.domainMax[0] - lut.domainMin[0]).coerceAtLeast(1e-5f)).coerceIn(0f, 1f) * maxIdx
        val ng = ((g - lut.domainMin[1]) / (lut.domainMax[1] - lut.domainMin[1]).coerceAtLeast(1e-5f)).coerceIn(0f, 1f) * maxIdx
        val nb = ((b - lut.domainMin[2]) / (lut.domainMax[2] - lut.domainMin[2]).coerceAtLeast(1e-5f)).coerceIn(0f, 1f) * maxIdx

        val r0 = floor(nr).toInt().coerceIn(0, n - 1)
        val g0 = floor(ng).toInt().coerceIn(0, n - 1)
        val b0 = floor(nb).toInt().coerceIn(0, n - 1)
        val r1 = min(r0 + 1, n - 1)
        val g1 = min(g0 + 1, n - 1)
        val b1 = min(b0 + 1, n - 1)

        val fr = nr - r0
        val fg = ng - g0
        val fb = nb - b0

        val n2 = n * n
        val i000 = (b0 * n2 + g0 * n + r0) * 3
        val i100 = (b0 * n2 + g0 * n + r1) * 3
        val i010 = (b0 * n2 + g1 * n + r0) * 3
        val i110 = (b0 * n2 + g1 * n + r1) * 3
        val i001 = (b1 * n2 + g0 * n + r0) * 3
        val i101 = (b1 * n2 + g0 * n + r1) * 3
        val i011 = (b1 * n2 + g1 * n + r0) * 3
        val i111 = (b1 * n2 + g1 * n + r1) * 3

        val ifr = 1f - fr
        val ifg = 1f - fg
        val ifb = 1f - fb

        for (c in 0..2) {
            val c00 = tbl[i000 + c] * ifr + tbl[i100 + c] * fr
            val c10 = tbl[i010 + c] * ifr + tbl[i110 + c] * fr
            val c01 = tbl[i001 + c] * ifr + tbl[i101 + c] * fr
            val c11 = tbl[i011 + c] * ifr + tbl[i111 + c] * fr
            val c0 = c00 * ifg + c10 * fg
            val c1 = c01 * ifg + c11 * fg
            outRgb[c] = (c0 * ifb + c1 * fb).coerceIn(0f, 1f)
        }
    }

    /**
     * Applies [lut] in-place to a mutable ARGB_8888 [bitmap] row-by-row with low memory overhead.
     */
    fun applyToBitmap(bitmap: Bitmap, lut: CubeLutData, intensity: Float = 1f) {
        val k = intensity.coerceIn(0f, 1f)
        if (k <= 0.001f || !bitmap.isMutable) return
        val w = bitmap.width
        val h = bitmap.height
        val row = IntArray(w)
        val outRgb = FloatArray(3)
        val inv255 = 1f / 255f
        val invK = 1f - k

        for (y in 0 until h) {
            bitmap.getPixels(row, 0, w, 0, y, w, 1)
            for (x in 0 until w) {
                val px = row[x]
                val a = px and 0xFF000000.toInt()
                val r = ((px ushr 16) and 0xFF) * inv255
                val g = ((px ushr 8) and 0xFF) * inv255
                val b = (px and 0xFF) * inv255
                applyTrilinear(lut, r, g, b, outRgb)
                val nr = ((r * invK + outRgb[0] * k) * 255f + 0.5f).toInt().coerceIn(0, 255)
                val ng = ((g * invK + outRgb[1] * k) * 255f + 0.5f).toInt().coerceIn(0, 255)
                val nb = ((b * invK + outRgb[2] * k) * 255f + 0.5f).toInt().coerceIn(0, 255)
                row[x] = a or (nr shl 16) or (ng shl 8) or nb
            }
            bitmap.setPixels(row, 0, w, 0, y, w, 1)
        }
    }

    fun computeStats(lut: CubeLutData): ParsedLutStats {
        fun sample(ri: Int, gi: Int, bi: Int): FloatArray {
            val idx = (bi * lut.size * lut.size + gi * lut.size + ri) * 3
            return floatArrayOf(lut.table[idx], lut.table[idx + 1], lut.table[idx + 2])
        }
        val last = lut.size - 1
        val mid = last / 2
        val black = sample(0, 0, 0)
        val white = sample(last, last, last)
        val midGrey = sample(mid, mid, mid)
        val blackLuma = luma(black)
        val whiteLuma = luma(white)
        val span = (whiteLuma - blackLuma).coerceIn(0.15f, 1.0f)
        val contrastSlope = ((1f / span) - 1f).coerceIn(-0.6f, 0.8f)
        val chromaAvg = (chroma(sample(last, 0, 0)) + chroma(sample(0, last, 0)) + chroma(sample(0, 0, last))) / 3f
        val satScale = (chromaAvg / 0.92f).coerceIn(0f, 1.6f)
        val warmth = ((midGrey[0] - midGrey[2]) * 2.4f).coerceIn(-0.9f, 0.9f)
        val tint = (((midGrey[0] + midGrey[2]) * 0.5f - midGrey[1]) * 2.4f).coerceIn(-0.8f, 0.8f)

        return ParsedLutStats(
            title = lut.title,
            size = lut.size,
            entryCount = lut.entryCount,
            blackLift = (blackLuma * 2.2f).coerceIn(0f, 0.85f),
            contrastSlope = contrastSlope,
            warmthShift = warmth,
            tintShift = tint,
            saturationScale = satScale
        )
    }

    fun parseCube(rawText: String, fallbackName: String = "Imported LUT"): Result<ParsedLutStats> {
        return parseCubeData(rawText, fallbackName).map { computeStats(it) }
    }

    fun toRecipeParams(stats: ParsedLutStats): FilmRecipeParams {
        val isMono = stats.saturationScale < 0.08f
        return FilmRecipeParams(
            contrast = stats.contrastSlope.coerceIn(-0.5f, 0.6f),
            fade = stats.blackLift.coerceIn(0f, 0.7f),
            temperature = stats.warmthShift.coerceIn(-0.8f, 0.8f),
            tint = stats.tintShift.coerceIn(-0.6f, 0.6f),
            saturation = if (isMono) 0f else stats.saturationScale.coerceIn(0.2f, 1.6f),
            grainAmount = 0.0f,
            isMonochrome = isMono
        )
    }

    /**
     * Imports a .cube file while storing the exact 3D lookup table on disk when storage is initialized.
     * The resulting recipe keeps neutral sliders so the exact 3D LUT colors render unmodified.
     */
    fun toRecipe(
        rawText: String,
        fallbackName: String = "Imported LUT",
        persistLut: Boolean = true
    ): Result<FilmRecipe> {
        return parseCubeData(rawText, fallbackName).map { data ->
            val stats = computeStats(data)
            val uniqueId = "lut_${sanitizeId(data.title.lowercase())}_${UUID.randomUUID().toString().take(6)}"
            val stored = if (persistLut) saveLutRaw(uniqueId, rawText) else false

            val params = if (stored) {
                FilmRecipeParams(
                    lutId = uniqueId,
                    intensity = 1.0f,
                    isMonochrome = stats.saturationScale < 0.08f
                )
            } else {
                toRecipeParams(stats)
            }

            FilmRecipe(
                id = if (stored) uniqueId else "lut_${abs(data.title.hashCode())}",
                name = data.title,
                shortName = data.title.uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifEmpty { "LUT" },
                category = "Custom",
                description = if (stored) {
                    "Exact ${data.size}³ 3D .cube LUT profile."
                } else {
                    "Imported ${data.size}³ .cube LUT profile."
                },
                swatchPrimaryHex = if (stats.warmthShift >= 0f) 0xFFE8B07E else 0xFF8FB8D6,
                swatchSecondaryHex = 0xFF424247,
                params = params,
                isBuiltIn = false,
                createdAtMillis = System.currentTimeMillis()
            )
        }
    }

    private fun luma(rgb: FloatArray): Float = 0.2126f * rgb[0] + 0.7152f * rgb[1] + 0.0722f * rgb[2]
    private fun chroma(rgb: FloatArray): Float = max(rgb[0], max(rgb[1], rgb[2])) - min(rgb[0], min(rgb[1], rgb[2]))
}
