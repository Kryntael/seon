package com.seon.camera.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.seon.camera.core.model.ExifMetadata
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.PhotoRecord
import com.seon.camera.core.storage.PhotoLibraryRepository
import com.seon.camera.core.storage.RecipeRepository
import com.seon.camera.engine.CubeLutParser
import com.seon.camera.engine.ExifHelper
import com.seon.camera.engine.FilmProcessor
import com.seon.camera.engine.FrameRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Handles atomic original preservation, preview caching, MediaStore Gallery export,
 * RAW/DNG saving, Photo Picker import, Sharesheet sharing, and offline ZIP backup/restore.
 *
 * Includes storage space checks, OOM retry fallback, and MediaStore orphan cleanup so
 * failures never leave corrupted 0-byte gallery entries or silent data loss.
 */
class MediaExporter(
    private val context: Context,
    private val library: PhotoLibraryRepository
) {
    private val backupJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun checkStorageSpace(requiredBytes: Long = 20L * 1024L * 1024L) {
        val stat = runCatching { StatFs(context.filesDir.absolutePath) }.getOrNull() ?: return
        val avail = stat.availableBytes
        if (avail < requiredBytes) {
            val mb = (avail / (1024L * 1024L)).coerceAtLeast(0L)
            throw IOException("Low storage ($mb MB free). Free up space and retry.")
        }
    }

    suspend fun importFromUri(uri: Uri): Result<PhotoRecord> = withContext(Dispatchers.IO) {
        var originalFile: File? = null
        var previewFile: File? = null
        runCatching {
            checkStorageSpace(15L * 1024L * 1024L)
            val id = "imp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val orig = File(library.originalsDir, "$id.jpg").also { originalFile = it }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(orig).use { output -> input.copyTo(output) }
            } ?: throw IOException("Unable to open selected image")

            if (!orig.exists() || orig.length() == 0L) {
                throw IOException("Imported file was empty")
            }

            val prev = File(library.previewsDir, "${id}_v1.jpg").also { previewFile = it }
            val thumb = ExifHelper.decodeOrientedBitmap(orig.absolutePath, 1080)
                ?: throw IOException("Unsupported or corrupted image format")
            try {
                FileOutputStream(prev).use { thumb.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            } finally {
                thumb.recycle()
            }

            val exif = ExifHelper.readMetadata(orig.absolutePath, lensFacing = "Import", captureMode = "IMPORT")
            val now = System.currentTimeMillis()
            val seed = now xor id.hashCode().toLong()
            val record = PhotoRecord(
                id = id,
                originalPath = orig.absolutePath,
                previewPath = prev.absolutePath,
                capturedAtMillis = now,
                updatedAtMillis = now,
                appliedRecipeId = "clean",
                appliedRecipeName = "Original",
                params = FilmRecipeParams(),
                frameConfig = FrameConfig(),
                exif = exif,
                renderSeed = seed,
                isImported = true,
                editVersion = 1
            )
            library.insert(record)
            record
        }.onFailure {
            runCatching { originalFile?.delete() }
            runCatching { previewFile?.delete() }
        }
    }

    /**
     * Renders a photo record non-destructively at preview resolution (matching export seed & grain).
     */
    suspend fun refreshPreview(record: PhotoRecord): String = withContext(Dispatchers.IO) {
        val base = ExifHelper.decodeOrientedBitmap(record.originalPath, 1080)
            ?: return@withContext record.previewPath
        val rendered = try {
            FilmProcessor.render(
                source = base,
                params = record.params,
                frameConfig = record.frameConfig,
                recipeName = record.appliedRecipeName,
                timestampMillis = record.capturedAtMillis,
                seed = record.renderSeed,
                rotationDegrees = record.rotationDegrees
            )
        } catch (t: Throwable) {
            base.recycle()
            throw t
        }
        val previewFile = File(library.previewsDir, "${record.id}_v${record.editVersion}.jpg")
        try {
            FileOutputStream(previewFile).use { out ->
                if (!rendered.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                    throw IOException("Failed to write preview image")
                }
            }
            if (record.previewPath != previewFile.absolutePath) {
                runCatching { File(record.previewPath).delete() }
            }
            previewFile.absolutePath
        } finally {
            if (rendered !== base) rendered.recycle()
            base.recycle()
        }
    }

    /**
     * Renders at full quality (up to [maxDim] px) and saves to device Gallery under Pictures/SEON.
     * Automatically retries once at lower memory cap if OutOfMemoryError occurs.
     */
    suspend fun exportToGallery(
        originalPath: String,
        params: FilmRecipeParams,
        frameConfig: FrameConfig,
        recipeName: String,
        timestampMillis: Long,
        seed: Long,
        maxDim: Int = 4096,
        jpegQuality: Int = 95,
        rotationDegrees: Int = 0,
        useDisplayP3: Boolean = false
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            checkStorageSpace(20L * 1024L * 1024L)
            renderAndSaveWithOomRetry(
                originalPath = originalPath,
                params = params,
                frameConfig = frameConfig,
                recipeName = recipeName,
                timestampMillis = timestampMillis,
                seed = seed,
                maxDim = maxDim,
                jpegQuality = jpegQuality,
                rotationDegrees = rotationDegrees,
                useDisplayP3 = useDisplayP3
            )
        }
    }

    private fun renderAndSaveWithOomRetry(
        originalPath: String,
        params: FilmRecipeParams,
        frameConfig: FrameConfig,
        recipeName: String,
        timestampMillis: Long,
        seed: Long,
        maxDim: Int,
        jpegQuality: Int,
        rotationDegrees: Int,
        useDisplayP3: Boolean
    ): Uri {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date(timestampMillis))
        val filename = "SEON_${stamp}.jpg"
        val caps = listOf(maxDim, (maxDim * 3 / 4).coerceAtLeast(1600)).distinct()
        var lastError: Throwable? = null

        for (dim in caps) {
            var base: Bitmap? = null
            var rendered: Bitmap? = null
            var p3Copy: Bitmap? = null
            try {
                base = ExifHelper.decodeOrientedBitmap(originalPath, dim)
                    ?: throw IOException("Could not decode original photo")
                rendered = FilmProcessor.render(
                    source = base,
                    params = params,
                    frameConfig = frameConfig,
                    recipeName = recipeName,
                    timestampMillis = timestampMillis,
                    seed = seed,
                    rotationDegrees = rotationDegrees
                )
                val toEncode = if (useDisplayP3) {
                    runCatching {
                        val p3 = android.graphics.ColorSpace.get(android.graphics.ColorSpace.Named.DISPLAY_P3)
                        val dst = Bitmap.createBitmap(rendered.width, rendered.height, Bitmap.Config.ARGB_8888, true, p3)
                        android.graphics.Canvas(dst).drawBitmap(rendered, 0f, 0f, null)
                        p3Copy = dst
                        dst
                    }.getOrDefault(rendered)
                } else {
                    rendered
                }
                return writeBitmapToMediaStore(toEncode, filename, originalPath, jpegQuality)
            } catch (oom: OutOfMemoryError) {
                lastError = IOException("Insufficient memory to export at ${dim}px", oom)
                System.gc()
            } finally {
                if (p3Copy != null && p3Copy !== rendered && !p3Copy!!.isRecycled) p3Copy!!.recycle()
                if (rendered != null && rendered !== base && !rendered.isRecycled) rendered.recycle()
                if (base != null && !base.isRecycled) base.recycle()
            }
        }
        throw lastError ?: IOException("Export failed")
    }

    suspend fun exportDngToGallery(rawFile: File, timestampMillis: Long): Result<Uri> =
        withContext(Dispatchers.IO) {
            var insertedUri: Uri? = null
            runCatching {
                checkStorageSpace(rawFile.length() + 10L * 1024L * 1024L)
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date(timestampMillis))
                val filename = "SEON_${stamp}.dng"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/x-adobe-dng")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SEON/RAW")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Failed to create RAW MediaStore entry")
                insertedUri = uri
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    rawFile.inputStream().use { it.copyTo(out) }
                } ?: throw IOException("Failed to open RAW MediaStore stream")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                }
                uri
            }.onFailure {
                // Clean up orphaned MediaStore row so Gallery never displays a broken 0-byte file
                insertedUri?.let { uri -> runCatching { context.contentResolver.delete(uri, null, null) } }
            }
        }

    suspend fun buildShareIntent(record: PhotoRecord): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            checkStorageSpace(12L * 1024L * 1024L)
            val base = ExifHelper.decodeOrientedBitmap(record.originalPath, 2560)
                ?: throw IOException("Original photo is missing")
            val rendered = try {
                FilmProcessor.render(
                    source = base,
                    params = record.params,
                    frameConfig = record.frameConfig,
                    recipeName = record.appliedRecipeName,
                    timestampMillis = record.capturedAtMillis,
                    seed = record.renderSeed,
                    rotationDegrees = record.rotationDegrees
                )
            } catch (t: Throwable) {
                base.recycle()
                throw t
            }
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "SEON_share_${record.id}.jpg")
            try {
                FileOutputStream(outFile).use {
                    if (!rendered.compress(Bitmap.CompressFormat.JPEG, 94, it)) {
                        throw IOException("Share JPEG compression failed")
                    }
                }
                runCatching { ExifHelper.copyExifMetadata(record.originalPath, ExifInterface(outFile.absolutePath)) }
            } finally {
                if (rendered !== base) rendered.recycle()
                base.recycle()
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    private fun writeBitmapToMediaStore(
        bitmap: Bitmap,
        filename: String,
        sourceExifPath: String? = null,
        jpegQuality: Int = 95
    ): Uri {
        val tempFile = File(context.cacheDir, "export_${System.nanoTime()}.jpg")
        var insertedUri: Uri? = null
        try {
            FileOutputStream(tempFile).use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(75, 100), stream)) {
                    throw IOException("JPEG compression failed")
                }
            }
            if (sourceExifPath != null) {
                runCatching {
                    ExifHelper.copyExifMetadata(sourceExifPath, ExifInterface(tempFile.absolutePath))
                }
            }

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SEON")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("MediaStore refused to create gallery entry")
            insertedUri = uri

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                tempFile.inputStream().use { it.copyTo(stream) }
            } ?: throw IOException("Unable to write to gallery output stream")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            return uri
        } catch (t: Throwable) {
            insertedUri?.let { uri -> runCatching { context.contentResolver.delete(uri, null, null) } }
            throw t
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    fun buildCapturedRecord(
        id: String,
        originalFile: File,
        rawDngFile: File?,
        mediaStoreUri: Uri?,
        recipeId: String,
        recipeName: String,
        params: FilmRecipeParams,
        frameConfig: FrameConfig,
        lensFacing: String,
        captureMode: String,
        timestampMillis: Long,
        renderSeed: Long,
        focalLength35mm: Int? = null
    ): PhotoRecord {
        val rawExif: ExifMetadata = ExifHelper.readMetadata(originalFile.absolutePath, lensFacing, captureMode)
        val exif = rawExif.copy(focalLength35mm = focalLength35mm)
        val previewFile = File(library.previewsDir, "${id}_v1.jpg")
        val thumb = ExifHelper.decodeOrientedBitmap(originalFile.absolutePath, 1080)
        if (thumb != null) {
            var rendered: Bitmap? = null
            try {
                rendered = FilmProcessor.render(
                    source = thumb,
                    params = params,
                    frameConfig = frameConfig,
                    recipeName = recipeName,
                    timestampMillis = timestampMillis,
                    seed = renderSeed
                )
                FileOutputStream(previewFile).use { rendered.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            } finally {
                if (rendered != null && rendered !== thumb && !rendered.isRecycled) rendered.recycle()
                if (!thumb.isRecycled) thumb.recycle()
            }
        }
        return PhotoRecord(
            id = id,
            originalPath = originalFile.absolutePath,
            previewPath = if (previewFile.exists()) previewFile.absolutePath else originalFile.absolutePath,
            rawDngPath = rawDngFile?.takeIf { it.exists() }?.absolutePath,
            mediaStoreUri = mediaStoreUri?.toString(),
            capturedAtMillis = timestampMillis,
            updatedAtMillis = timestampMillis,
            appliedRecipeId = recipeId,
            appliedRecipeName = recipeName,
            params = params,
            frameConfig = frameConfig,
            exif = exif,
            renderSeed = renderSeed,
            missingOriginal = !originalFile.exists(),
            editVersion = 1
        )
    }

    suspend fun exportContactSheet(records: List<PhotoRecord>): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            checkStorageSpace(16L * 1024L * 1024L)
            val picked = records.filterNot { it.missingOriginal }.take(4)
            require(picked.isNotEmpty()) { "No valid photos selected for contact sheet" }
            val bitmaps = ArrayList<Bitmap>(picked.size)
            try {
                picked.forEach { rec ->
                    val base = ExifHelper.decodeOrientedBitmap(rec.originalPath, 960) ?: return@forEach
                    val graded = try {
                        FilmProcessor.render(
                            source = base,
                            params = rec.params,
                            frameConfig = FrameConfig(),
                            recipeName = rec.appliedRecipeName,
                            timestampMillis = rec.capturedAtMillis,
                            seed = rec.renderSeed,
                            rotationDegrees = rec.rotationDegrees
                        )
                    } catch (t: Throwable) {
                        base.recycle()
                        throw t
                    }
                    if (graded !== base) base.recycle()
                    bitmaps.add(graded)
                }
                require(bitmaps.isNotEmpty()) { "Could not decode selected photos" }
                val labels = picked.map { rec ->
                    val mm = rec.exif.focalLength35mm?.let { " ${it}mm" } ?: ""
                    "${rec.appliedRecipeName}$mm"
                }
                val sheet = FrameRenderer.renderContactSheet(
                    photos = bitmaps,
                    labels = labels,
                    timestampMillis = System.currentTimeMillis()
                )
                try {
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                    writeBitmapToMediaStore(sheet, "SEON_SHEET_$stamp.jpg")
                } finally {
                    sheet.recycle()
                }
            } finally {
                bitmaps.forEach { if (!it.isRecycled) it.recycle() }
            }
        }
    }

    /**
     * Backs up untouched originals, photo metadata index, custom recipes, and .cube LUTs
     * to a user-chosen SAF ZIP URI (100% offline, zero external dependencies).
     */
    suspend fun createBackupZip(destUri: Uri, recipeRepo: RecipeRepository): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val outStream = context.contentResolver.openOutputStream(destUri)
                ?: throw IOException("Unable to open backup destination")
            var fileCount = 0
            outStream.use { rawOut ->
                ZipOutputStream(rawOut).use { zip ->
                    fun addFile(entryName: String, file: File) {
                        if (!file.exists() || !file.isFile) return
                        zip.putNextEntry(ZipEntry(entryName))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                        fileCount++
                    }

                    addFile("photo_records.json", library.getIndexFile())
                    addFile("custom_recipes.json", recipeRepo.getStorageFile())
                    library.originalsDir.listFiles()?.forEach { addFile("originals/${it.name}", it) }
                    library.rawDir.listFiles()?.forEach { addFile("raw/${it.name}", it) }
                    recipeRepo.lutsDir.listFiles()?.filter { it.extension.equals("cube", true) }?.forEach {
                        addFile("luts/${it.name}", it)
                    }
                }
            }
            fileCount
        }
    }

    /**
     * Restores originals, custom recipes, .cube LUTs, and metadata index from a SEON backup ZIP
     * with zip-slip path validation. Merges with existing records without deleting current shots.
     */
    suspend fun restoreBackupZip(srcUri: Uri, recipeRepo: RecipeRepository): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            checkStorageSpace(30L * 1024L * 1024L)
            val input = context.contentResolver.openInputStream(srcUri)
                ?: throw IOException("Unable to open backup archive")
            var restoredRecords: List<PhotoRecord> = emptyList()
            var restoredRecipes: List<FilmRecipe> = emptyList()
            var restoredFiles = 0

            input.use { rawIn ->
                ZipInputStream(rawIn).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory && !name.contains("..")) {
                            when {
                                name == "photo_records.json" -> {
                                    val text = zip.bufferedReader().readText()
                                    restoredRecords = runCatching {
                                        backupJson.decodeFromString<List<PhotoRecord>>(text)
                                    }.getOrDefault(emptyList())
                                }
                                name == "custom_recipes.json" -> {
                                    val text = zip.bufferedReader().readText()
                                    restoredRecipes = runCatching {
                                        backupJson.decodeFromString<List<FilmRecipe>>(text)
                                    }.getOrDefault(emptyList())
                                }
                                name.startsWith("originals/") -> {
                                    val safeName = File(name).name
                                    val dest = File(library.originalsDir, safeName)
                                    if (!dest.exists()) {
                                        FileOutputStream(dest).use { zip.copyTo(it) }
                                        restoredFiles++
                                    }
                                }
                                name.startsWith("raw/") -> {
                                    val safeName = File(name).name
                                    val dest = File(library.rawDir, safeName)
                                    if (!dest.exists()) {
                                        FileOutputStream(dest).use { zip.copyTo(it) }
                                        restoredFiles++
                                    }
                                }
                                name.startsWith("luts/") && name.endsWith(".cube", ignoreCase = true) -> {
                                    val safeName = File(name).name
                                    val dest = File(recipeRepo.lutsDir, safeName)
                                    FileOutputStream(dest).use { zip.copyTo(it) }
                                    restoredFiles++
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }

            if (restoredRecipes.isNotEmpty()) {
                recipeRepo.mergeFromRestore(restoredRecipes)
            }
            if (restoredRecords.isNotEmpty()) {
                // Rebase paths to current app's filesDir in case of reinstall
                val rebased = restoredRecords.map { rec ->
                    val orig = File(library.originalsDir, File(rec.originalPath).name)
                    val raw = rec.rawDngPath?.let { File(library.rawDir, File(it).name).takeIf { f -> f.exists() } }
                    rec.copy(
                        originalPath = orig.absolutePath,
                        rawDngPath = raw?.absolutePath,
                        missingOriginal = !orig.exists()
                    )
                }
                library.replaceAllFromRestore(rebased)
                rebased.filterNot { it.missingOriginal }.forEach { rec ->
                    if (!File(rec.previewPath).exists()) {
                        val rebuilt = runCatching { refreshPreview(rec) }.getOrNull()
                        if (rebuilt != null) library.update(rec.copy(previewPath = rebuilt))
                    }
                }
            }
            restoredRecords.size + restoredFiles
        }
    }

    suspend fun rebuildMissingPreviews(): Int = withContext(Dispatchers.IO) {
        var rebuilt = 0
        library.records.value.filterNot { it.missingOriginal }.forEach { rec ->
            if (!File(rec.previewPath).exists()) {
                val path = runCatching { refreshPreview(rec) }.getOrNull()
                if (path != null) {
                    library.update(rec.copy(previewPath = path))
                    rebuilt++
                }
            }
        }
        rebuilt
    }

    fun getVaultSizeBytes(): Long {
        fun dirSize(dir: File): Long = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        return dirSize(library.originalsDir) + dirSize(library.rawDir) + dirSize(library.previewsDir)
    }
}
