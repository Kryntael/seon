package com.seon.camera.core.storage

import android.content.Context
import com.seon.camera.core.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

/**
 * Thread-safe settings repository with off-main-thread atomic persistence and backup recovery.
 */
class SettingsRepository(context: Context) {

    private val lock = Any()
    private val ioExecutor = Executors.newSingleThreadExecutor()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefsFile = File(context.filesDir, "seon_settings.json")
    private val backupFile = File(context.filesDir, "seon_settings.json.bak")

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun tryDecode(file: File): AppSettings? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching { json.decodeFromString<AppSettings>(file.readText()) }.getOrNull()
    }

    private fun load(): AppSettings {
        return tryDecode(prefsFile) ?: tryDecode(backupFile) ?: AppSettings()
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = synchronized(lock) {
            val updated = transform(_settings.value)
            _settings.value = updated
            updated
        }
        enqueuePersist(next)
    }

    fun resetDefaults() {
        val defaults = AppSettings()
        synchronized(lock) { _settings.value = defaults }
        enqueuePersist(defaults)
    }

    private fun enqueuePersist(next: AppSettings) {
        ioExecutor.execute {
            synchronized(lock) {
                runCatching {
                    val encoded = json.encodeToString(next)
                    val tmp = File(prefsFile.parentFile, "${prefsFile.name}.tmp")
                    FileOutputStream(tmp).use { out ->
                        out.write(encoded.toByteArray(Charsets.UTF_8))
                        out.flush()
                        runCatching { out.fd.sync() }
                    }
                    if (prefsFile.exists() && prefsFile.length() > 0L) {
                        runCatching { prefsFile.copyTo(backupFile, overwrite = true) }
                    }
                    if (!tmp.renameTo(prefsFile)) {
                        FileOutputStream(prefsFile).use { out ->
                            out.write(encoded.toByteArray(Charsets.UTF_8))
                            out.flush()
                            runCatching { out.fd.sync() }
                        }
                        tmp.delete()
                    }
                }
            }
        }
    }
}
