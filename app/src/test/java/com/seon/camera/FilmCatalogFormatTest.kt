package com.seon.camera

import com.seon.camera.core.presets.BuiltInRecipes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilmCatalogFormatTest {

    @Test
    fun allBuiltInProfiles_haveUnifiedMetadataFormat() {
        assertEquals(43, BuiltInRecipes.all.size)
        val ids = BuiltInRecipes.all.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        val names = BuiltInRecipes.all.map { it.name }
        assertEquals(names.size, names.distinct().size)

        BuiltInRecipes.all.forEach { recipe ->
            assertTrue("Missing fullFilmName for ${recipe.id}", recipe.fullFilmName.isNotBlank())
            assertTrue("Missing processing for ${recipe.id}", recipe.processing.isNotBlank())
            assertTrue("Missing processCode for ${recipe.id}", recipe.processCode.isNotBlank())
            assertTrue("Missing shortName for ${recipe.id}", recipe.shortName.isNotBlank())
        }
    }

    @Test
    fun requestedEighteenStocks_matchExactDisplayFullAndProcessingLabels() {
        val expected = listOf(
            Triple("Portra 400", "Kodak Portra 400", "Negative → print"),
            Triple("Gold 200", "Kodak Gold 200", "Negative → print"),
            Triple("Fuji C200", "Fujifilm C200", "Negative → print"),
            Triple("Ektar 100", "Kodak Ektar 100", "Negative → print"),
            Triple("Portra 800", "Kodak Portra 800", "Negative → print"),
            Triple("Pro 400H", "Fujifilm Pro 400H", "Negative → print"),
            Triple("Classic Chrome", "Fujifilm Provia 100F (profile)", "Positive scan"),
            Triple("Velvia 100", "Fujifilm Velvia 100", "Positive scan"),
            Triple("Kodachrome 64", "Kodak Kodachrome 64", "Positive scan"),
            Triple("Portra 160", "Kodak Portra 160", "Negative → print"),
            Triple("X-Tra 400", "Fujifilm X-Tra 400", "Negative → print"),
            Triple("Ultramax 400", "Kodak Ultramax 400", "Negative → print"),
            Triple("Ektachrome 100", "Kodak Ektachrome 100", "Positive scan"),
            Triple("Vision3 50D", "Kodak Vision3 50D", "Cine negative → 2383 print film"),
            Triple("Vision3 250D", "Kodak Vision3 250D", "Cine negative → 2383 print film"),
            Triple("Vision3 200T", "Kodak Vision3 200T", "Cine negative → 2383 print film"),
            Triple("Vision3 500T", "Kodak Vision3 500T", "Cine negative → 2383 print film"),
            Triple("Verita 200D", "Kodak Verita 200D", "Cine negative → 2383 print film")
        )

        expected.forEach { (display, full, processing) ->
            val match = BuiltInRecipes.all.find { it.name == display }
            assertTrue("Missing stock: $display", match != null)
            assertEquals("Full name mismatch for $display", full, match!!.fullFilmName)
            assertEquals("Processing mismatch for $display", processing, match.processing)
        }
    }
}
