package com.seon.camera

import android.app.Application
import com.seon.camera.core.storage.PhotoLibraryRepository
import com.seon.camera.core.storage.RecipeRepository
import com.seon.camera.core.storage.SettingsRepository
import com.seon.camera.media.MediaExporter
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Keeps lightweight singletons and a pre-warmed camera executor alive for instant cold start.
 */
class SeonApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.seon.camera.diagnostics.CrashReporter.install(this)
        com.seon.camera.engine.CubeLutParser.initStore(java.io.File(filesDir, "luts"))
    }

    val cameraExecutor: ExecutorService by lazy { Executors.newSingleThreadExecutor() }
    val recipeRepository: RecipeRepository by lazy { RecipeRepository(this) }
    val photoLibraryRepository: PhotoLibraryRepository by lazy { PhotoLibraryRepository(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val mediaExporter: MediaExporter by lazy { MediaExporter(this, photoLibraryRepository) }
}
