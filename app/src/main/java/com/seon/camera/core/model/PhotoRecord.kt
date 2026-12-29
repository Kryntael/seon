package com.seon.camera.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ExifMetadata(
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val aperture: Float? = null,
    val focalLengthMm: Float? = null,
    val focalLength35mm: Int? = null,
    val lensFacing: String = "Back",
    val captureMode: String = "PHOTO",
    val width: Int = 0,
    val height: Int = 0
)

@Serializable
data class PhotoRecord(
    val id: String,
    val originalPath: String,
    val previewPath: String,
    val rawDngPath: String? = null,
    val mediaStoreUri: String? = null,
    val capturedAtMillis: Long,
    val updatedAtMillis: Long,
    val appliedRecipeId: String? = null,
    val appliedRecipeName: String = "Clean",
    val params: FilmRecipeParams = FilmRecipeParams(),
    val frameConfig: FrameConfig = FrameConfig(),
    val exif: ExifMetadata = ExifMetadata(),
    val rotationDegrees: Int = 0,
    val renderSeed: Long = 20261227L,
    val missingOriginal: Boolean = false,
    val batchGroup: String? = null,
    val isFavorite: Boolean = false,
    val isImported: Boolean = false,
    val editVersion: Int = 1
)
