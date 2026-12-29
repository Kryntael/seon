package com.seon.camera

import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.PhotoRecord
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.core.presets.BuiltInRecipes
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilmRecipeSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun recipeRoundTripSerialization_preservesAllParameters() {
        val src = BuiltInRecipes.HONGDAE_35MM
        val encoded = json.encodeToString(src)
        val decoded = json.decodeFromString<FilmRecipe>(encoded)
        assertEquals(src.id, decoded.id)
        assertEquals(src.params, decoded.params)
        assertEquals(src.defaultFrame, decoded.defaultFrame)
        assertEquals(DateStampStyle.CLASSIC_ORANGE, decoded.params.dateStampStyle)
    }

    @Test
    fun photoRecordRoundTrip_preservesOriginalAndFrameConfig() {
        val record = PhotoRecord(
            id = "test_001",
            originalPath = "/vault/originals/test_001.jpg",
            previewPath = "/vault/previews/test_001_v2.jpg",
            rawDngPath = "/vault/raw/test_001.dng",
            capturedAtMillis = 1766836800000L,
            updatedAtMillis = 1766836900000L,
            appliedRecipeId = BuiltInRecipes.SEONGSU_CAFE.id,
            appliedRecipeName = BuiltInRecipes.SEONGSU_CAFE.name,
            params = BuiltInRecipes.SEONGSU_CAFE.params,
            frameConfig = FrameConfig(
                style = PolaroidFrameStyle.CLASSIC_WHITE,
                caption = "Seongsu iced latte"
            ),
            isFavorite = true,
            editVersion = 2
        )
        val decoded = json.decodeFromString<PhotoRecord>(json.encodeToString(record))
        assertEquals(record, decoded)
    }

    @Test
    fun builtInRecipes_haveUniqueIdsAndValidRanges() {
        val all = BuiltInRecipes.all
        assertTrue(all.size >= 10)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertTrue(BuiltInRecipes.CLEAN.params.isNeutral())
        assertFalse(BuiltInRecipes.SEONGSU_CAFE.params.isNeutral())
        all.forEach { r ->
            assertTrue("${r.id} grain out of range", r.params.grainAmount in 0f..1f)
            assertTrue("${r.id} pastel out of range", r.params.pastelWash in 0f..1f)
            assertTrue("${r.id} vignette out of range", r.params.vignette in 0f..1f)
        }
    }
}
