package com.seon.camera.core.storage

import android.content.Context
import android.util.Log
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.core.presets.BuiltInRecipes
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
import java.util.UUID

/**
 * Concurrency-safe recipe repository with rolling backup and LUT file cleanup.
 */
class RecipeRepository(context: Context) {

    private val tag = "RecipeRepo"
    private val mutex = Mutex()

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val storageFile = File(context.filesDir, "custom_recipes.json")
    private val backupFile = File(context.filesDir, "custom_recipes.json.bak")
    val lutsDir = File(context.filesDir, "luts").apply { mkdirs() }

    private val _customRecipes = MutableStateFlow<List<FilmRecipe>>(emptyList())
    val customRecipes: StateFlow<List<FilmRecipe>> = _customRecipes.asStateFlow()

    private val _allRecipes = MutableStateFlow(BuiltInRecipes.all)
    val allRecipes: StateFlow<List<FilmRecipe>> = _allRecipes.asStateFlow()

    init {
        loadSynchronously()
    }

    private fun tryDecode(file: File): List<FilmRecipe>? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            json.decodeFromString<List<FilmRecipe>>(file.readText()).distinctBy { it.id }
        }.onFailure {
            Log.e(tag, "Failed to parse ${file.name}: ${it.message}")
        }.getOrNull()
    }

    private fun loadSynchronously() {
        val loaded = tryDecode(storageFile)
            ?: tryDecode(backupFile)
            ?: emptyList()
        _customRecipes.value = loaded
        _allRecipes.value = BuiltInRecipes.all + loaded
    }

    suspend fun saveNewRecipe(
        name: String,
        description: String,
        params: FilmRecipeParams,
        defaultFrame: PolaroidFrameStyle = PolaroidFrameStyle.NONE,
        swatchPrimaryHex: Long = 0xFFE8B07E,
        swatchSecondaryHex: Long = 0xFF6B5B4F,
        idOverride: String? = null
    ): FilmRecipe = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cleanName = name.trim().ifEmpty { "My Recipe" }
            val shortName = cleanName.uppercase().replace(Regex("[^A-Z0-9 ]"), "").take(6).ifEmpty { "CUST" }
            val recipe = FilmRecipe(
                id = idOverride ?: "custom_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                shortName = shortName,
                category = "Custom",
                description = description.trim().ifEmpty { "Saved custom film recipe." },
                swatchPrimaryHex = swatchPrimaryHex,
                swatchSecondaryHex = swatchSecondaryHex,
                params = params,
                defaultFrame = defaultFrame,
                isBuiltIn = false,
                createdAtMillis = System.currentTimeMillis()
            )
            val updated = (listOf(recipe) + _customRecipes.value.filterNot { it.id == recipe.id })
            persistLocked(updated)
            recipe
        }
    }

    suspend fun updateRecipe(recipe: FilmRecipe) = withContext(Dispatchers.IO) {
        if (recipe.isBuiltIn) return@withContext
        mutex.withLock {
            val updated = _customRecipes.value.map { if (it.id == recipe.id) recipe else it }
            persistLocked(updated)
        }
    }

    suspend fun duplicateRecipe(source: FilmRecipe): FilmRecipe = saveNewRecipe(
        name = "${source.name} Copy",
        description = source.description,
        params = source.params,
        defaultFrame = source.defaultFrame,
        swatchPrimaryHex = source.swatchPrimaryHex,
        swatchSecondaryHex = source.swatchSecondaryHex
    )

    suspend fun deleteRecipe(recipeId: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val target = _customRecipes.value.find { it.id == recipeId }
            val updated = _customRecipes.value.filterNot { it.id == recipeId }
            persistLocked(updated)
            // Remove orphan .cube LUT file only if no other recipe references it
            val lutId = target?.params?.lutId
            if (lutId != null && updated.none { it.params.lutId == lutId }) {
                runCatching { File(lutsDir, "$lutId.cube").delete() }
            }
        }
    }

    fun exportRecipeJson(recipe: FilmRecipe): String = json.encodeToString(recipe)

    suspend fun importRecipeJson(rawJson: String): Result<FilmRecipe> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = json.decodeFromString<FilmRecipe>(rawJson.trim())
            saveNewRecipe(
                name = parsed.name,
                description = parsed.description,
                params = parsed.params,
                defaultFrame = parsed.defaultFrame,
                swatchPrimaryHex = parsed.swatchPrimaryHex,
                swatchSecondaryHex = parsed.swatchSecondaryHex
            )
        }
    }

    fun getStorageFile(): File = storageFile

    suspend fun mergeFromRestore(restored: List<FilmRecipe>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val merged = (restored + _customRecipes.value).distinctBy { it.id }
            persistLocked(merged)
        }
    }

    private fun persistLocked(list: List<FilmRecipe>) {
        val encoded = json.encodeToString(list)
        val tmp = File(storageFile.parentFile, "${storageFile.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(encoded.toByteArray(Charsets.UTF_8))
            out.flush()
            runCatching { out.fd.sync() }
        }
        if (storageFile.exists() && storageFile.length() > 0L) {
            runCatching { storageFile.copyTo(backupFile, overwrite = true) }
        }
        if (!tmp.renameTo(storageFile)) {
            FileOutputStream(storageFile).use { out ->
                out.write(encoded.toByteArray(Charsets.UTF_8))
                out.flush()
                runCatching { out.fd.sync() }
            }
            tmp.delete()
        }
        _customRecipes.value = list
        _allRecipes.value = BuiltInRecipes.all + list
    }

    fun findById(id: String?): FilmRecipe {
        return _allRecipes.value.find { it.id == id } ?: BuiltInRecipes.SEONGSU_CAFE
    }
}
