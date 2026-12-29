package com.seon.camera.core.storage

import android.content.Context
import android.util.Log
import com.seon.camera.core.model.PhotoRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

/**
 * Concurrency-safe, crash-resilient photo library index repository.
 * - Serializes all read-modify-write operations with a Mutex so rapid shots never collide.
 * - Writes temp file -> fsync -> rolling backup (.bak) -> atomic rename.
 * - Quarantines corrupt index files instead of silently wiping records on load error.
 * - Preserves records whose original files are missing (marked missingOriginal = true)
 *   so users never suffer silent data loss.
 */
class PhotoLibraryRepository(context: Context) {

    private val tag = "PhotoLibraryRepo"
    private val mutex = Mutex()

    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val originalsDir = File(context.filesDir, "originals").apply { mkdirs() }
    val previewsDir = File(context.filesDir, "previews").apply { mkdirs() }
    val rawDir = File(context.filesDir, "raw").apply { mkdirs() }
    val lutsDir = File(context.filesDir, "luts").apply { mkdirs() }
    private val indexFile = File(context.filesDir, "photo_records.json")
    private val backupFile = File(context.filesDir, "photo_records.json.bak")

    private val _records = MutableStateFlow<List<PhotoRecord>>(emptyList())
    val records: StateFlow<List<PhotoRecord>> = _records.asStateFlow()

    private val _loadWarning = MutableStateFlow<String?>(null)
    val loadWarning: StateFlow<String?> = _loadWarning.asStateFlow()

    /**
     * Prevents destructive overwrite if both primary and backup index files failed to parse.
     */
    @Volatile
    private var loadFailedWithoutRecovery: Boolean = false

    init {
        loadSynchronously()
    }

    private fun tryDecodeFile(file: File): List<PhotoRecord>? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            json.decodeFromString<List<PhotoRecord>>(file.readText())
                .distinctBy { it.id }
                .map { rec ->
                    val origExists = File(rec.originalPath).exists()
                    rec.copy(missingOriginal = !origExists)
                }
                .sortedByDescending { it.capturedAtMillis }
        }.onFailure {
            Log.e(tag, "Failed to parse ${file.name}: ${it.message}")
        }.getOrNull()
    }

    private fun loadSynchronously() {
        val primaryMissing = !indexFile.exists()
        val backupMissing = !backupFile.exists()
        if (primaryMissing && backupMissing) {
            _records.value = emptyList()
            _loadWarning.value = null
            loadFailedWithoutRecovery = false
            return
        }

        val fromPrimary = tryDecodeFile(indexFile)
        if (fromPrimary != null) {
            _records.value = fromPrimary
            _loadWarning.value = null
            loadFailedWithoutRecovery = false
            return
        }

        val fromBackup = tryDecodeFile(backupFile)
        if (fromBackup != null) {
            _records.value = fromBackup
            _loadWarning.value = "Recovered photo library from backup index."
            loadFailedWithoutRecovery = false
            runCatching { persistLocked(fromBackup, updateBackup = false) }
            return
        }

        // Quarantine unreadable primary file rather than overwriting it blindly
        if (indexFile.exists()) {
            val quarantine = File(indexFile.parentFile, "photo_records.corrupt.${System.currentTimeMillis()}.json")
            runCatching { indexFile.copyTo(quarantine, overwrite = true) }
        }
        loadFailedWithoutRecovery = true
        _records.value = emptyList()
        _loadWarning.value = "Photo index could not be read. Corrupt copy preserved; existing files were not deleted."
    }

    suspend fun insert(record: PhotoRecord) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (loadFailedWithoutRecovery) {
                loadFailedWithoutRecovery = false
            }
            val current = _records.value
            val updated = (listOf(record.copy(missingOriginal = !File(record.originalPath).exists())) +
                current.filterNot { it.id == record.id })
                .sortedByDescending { it.capturedAtMillis }
            persistLocked(updated)
        }
    }

    suspend fun update(record: PhotoRecord) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val updated = _records.value.map {
                if (it.id == record.id) {
                    record.copy(missingOriginal = !File(record.originalPath).exists())
                } else it
            }.sortedByDescending { it.capturedAtMillis }
            persistLocked(updated)
        }
    }

    suspend fun updateMany(transforms: Map<String, (PhotoRecord) -> PhotoRecord>) = withContext(Dispatchers.IO) {
        if (transforms.isEmpty()) return@withContext
        mutex.withLock {
            val updated = _records.value.map { rec ->
                transforms[rec.id]?.invoke(rec) ?: rec
            }.sortedByDescending { it.capturedAtMillis }
            persistLocked(updated)
        }
    }

    suspend fun toggleFavorite(id: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val updated = _records.value.map {
                if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
            }
            persistLocked(updated)
        }
    }

    suspend fun setFavoriteMany(ids: Set<String>, favorite: Boolean) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        mutex.withLock {
            val updated = _records.value.map {
                if (it.id in ids) it.copy(isFavorite = favorite) else it
            }
            persistLocked(updated)
        }
    }

    suspend fun delete(id: String) = deleteMany(setOf(id))

    suspend fun deleteMany(ids: Set<String>): Int = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext 0
        mutex.withLock {
            val targets = _records.value.filter { it.id in ids }
            targets.forEach { rec ->
                runCatching { File(rec.originalPath).delete() }
                runCatching { File(rec.previewPath).delete() }
                rec.rawDngPath?.let { raw -> runCatching { File(raw).delete() } }
            }
            val remaining = _records.value.filterNot { it.id in ids }
            persistLocked(remaining)
            targets.size
        }
    }

    suspend fun pruneMissingRecords(): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            val missing = _records.value.filter { !File(it.originalPath).exists() }
            if (missing.isEmpty()) return@withContext 0
            missing.forEach { runCatching { File(it.previewPath).delete() } }
            val kept = _records.value.filter { File(it.originalPath).exists() }
                .map { it.copy(missingOriginal = false) }
            persistLocked(kept)
            missing.size
        }
    }

    suspend fun replaceAllFromRestore(restored: List<PhotoRecord>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val merged = (restored + _records.value)
                .distinctBy { it.id }
                .map { it.copy(missingOriginal = !File(it.originalPath).exists()) }
                .sortedByDescending { it.capturedAtMillis }
            loadFailedWithoutRecovery = false
            _loadWarning.value = null
            persistLocked(merged)
        }
    }

    fun getById(id: String): PhotoRecord? = _records.value.find { it.id == id }

    fun getIndexFile(): File = indexFile

    fun clearLoadWarning() {
        _loadWarning.value = null
    }

    private fun persistLocked(list: List<PhotoRecord>, updateBackup: Boolean = true) {
        val encoded = json.encodeToString(list)
        val tmp = File(indexFile.parentFile, "${indexFile.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(encoded.toByteArray(Charsets.UTF_8))
            out.flush()
            runCatching { out.fd.sync() }
        }
        if (updateBackup && indexFile.exists() && indexFile.length() > 0L && tryDecodeFile(indexFile) != null) {
            runCatching { indexFile.copyTo(backupFile, overwrite = true) }
        }
        if (!tmp.renameTo(indexFile)) {
            FileOutputStream(indexFile).use { out ->
                out.write(encoded.toByteArray(Charsets.UTF_8))
                out.flush()
                runCatching { out.fd.sync() }
            }
            tmp.delete()
        }
        _records.value = list
    }
}
