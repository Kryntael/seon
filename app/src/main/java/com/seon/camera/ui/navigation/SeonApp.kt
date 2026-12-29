package com.seon.camera.ui.navigation

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seon.camera.ui.camera.CameraScreen
import com.seon.camera.ui.editor.EditorScreen
import com.seon.camera.ui.gallery.GalleryScreen
import com.seon.camera.ui.recipes.RecipesScreen
import com.seon.camera.ui.settings.SettingsScreen
import com.seon.camera.ui.state.CameraViewModel
import com.seon.camera.ui.state.SeonDestination
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.WarmIvory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun SeonApp(
    volumeShutterEvents: SharedFlow<Unit>,
    volumeZoomEvents: SharedFlow<Boolean>,
    shortcutEvents: SharedFlow<String>,
    onVolumeActionChanged: (com.seon.camera.core.model.VolumeButtonAction) -> Unit,
    onVolumeShutterKeyChanged: (com.seon.camera.core.model.VolumeShutterKey) -> Unit = {},
    onCameraScreenVisibilityChanged: (Boolean) -> Unit,
    viewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val rawRecipes by viewModel.allRecipes.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val loadWarning by viewModel.libraryLoadWarning.collectAsState()
    val capabilities by viewModel.cameraController.capabilities.collectAsState()

    val favoriteRecipeIds = remember(state.appSettings.favoriteRecipeIds) {
        state.appSettings.favoriteRecipeIds.toSet()
    }
    val orderedRecipes = remember(rawRecipes, state.appSettings.recipeOrderIds, favoriteRecipeIds) {
        val orderMap = state.appSettings.recipeOrderIds.withIndex().associate { it.value to it.index }
        rawRecipes.sortedWith(
            compareBy<com.seon.camera.core.model.FilmRecipe> { if (it.id in favoriteRecipeIds) 0 else 1 }
                .thenBy { orderMap[it.id] ?: Int.MAX_VALUE }
        )
    }

    LaunchedEffect(state.volumeButtonAction) {
        onVolumeActionChanged(state.volumeButtonAction)
    }

    LaunchedEffect(state.appSettings.volumeShutterKeyName) {
        val key = runCatching {
            com.seon.camera.core.model.VolumeShutterKey.valueOf(state.appSettings.volumeShutterKeyName)
        }.getOrDefault(com.seon.camera.core.model.VolumeShutterKey.VOLUME_UP)
        onVolumeShutterKeyChanged(key)
    }

    LaunchedEffect(state.destination) {
        onCameraScreenVisibilityChanged(state.destination is SeonDestination.Camera)
    }

    LaunchedEffect(volumeShutterEvents) {
        volumeShutterEvents.collect {
            if (state.destination is SeonDestination.Camera) {
                viewModel.triggerShutter()
            }
        }
    }

    LaunchedEffect(volumeZoomEvents) {
        volumeZoomEvents.collect { zoomIn ->
            if (state.destination is SeonDestination.Camera) {
                viewModel.handleVolumeZoom(zoomIn)
            }
        }
    }

    LaunchedEffect(shortcutEvents) {
        shortcutEvents.collect { key ->
            viewModel.handleShortcut(key)
        }
    }

    LaunchedEffect(viewModel.shareIntentEvents) {
        viewModel.shareIntentEvents.collect { shareIntent ->
            context.startActivity(Intent.createChooser(shareIntent, "Share SEON photo"))
        }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2300L)
            viewModel.clearToast()
        }
    }

    val hasCameraOverlay = state.destination is SeonDestination.Camera &&
        (state.showQuickPanel || state.showMorePanel || state.showRecipeDrawer || state.showEvBar || state.showFilterBar || state.showQueueSheet)
    BackHandler(enabled = state.destination !is SeonDestination.Camera || hasCameraOverlay) {
        when (state.destination) {
            SeonDestination.Camera -> {
                if (state.showFilterBar) viewModel.toggleFilterBar(false)
                viewModel.closeOverlays()
            }
            SeonDestination.Gallery,
            SeonDestination.Recipes,
            SeonDestination.Settings -> viewModel.navigate(SeonDestination.Camera)
            is SeonDestination.Editor -> viewModel.navigate(SeonDestination.Gallery)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        AnimatedContent(
            targetState = state.destination,
            transitionSpec = {
                fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(110))
            },
            label = "nav"
        ) { dest ->
            when (dest) {
                SeonDestination.Camera -> CameraScreen(
                    viewModel = viewModel,
                    state = state,
                    recipes = orderedRecipes,
                    favoriteRecipeIds = favoriteRecipeIds,
                    latestThumbPath = photos.firstOrNull { !it.missingOriginal }?.previewPath
                )
                SeonDestination.Gallery -> GalleryScreen(
                    photos = photos,
                    recipes = orderedRecipes,
                    loadWarning = loadWarning,
                    onDismissWarning = { viewModel.clearLibraryWarning() },
                    onBack = { viewModel.navigate(SeonDestination.Camera) },
                    onOpenPhoto = { id -> viewModel.navigate(SeonDestination.Editor(id)) },
                    onImportUri = { uri -> viewModel.importPhotoFromUri(uri) },
                    onExportContactSheet = { recs -> viewModel.exportContactSheet(recs) },
                    onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                    onSetFavoriteMany = { ids, fav -> viewModel.setFavoritePhotos(ids, fav) },
                    onDeletePhoto = { id -> viewModel.deletePhoto(id) },
                    onDeleteMany = { ids -> viewModel.deletePhotos(ids) },
                    onBatchApplyRecipe = { ids, r, exp -> viewModel.batchApplyRecipe(ids, r, exp) },
                    onPruneMissing = { viewModel.pruneMissingPhotos() }
                )
                is SeonDestination.Editor -> {
                    val record = photos.find { it.id == dest.photoId }
                    if (record != null) {
                        EditorScreen(
                            record = record,
                            recipes = orderedRecipes,
                            favoriteRecipeIds = favoriteRecipeIds,
                            showWatermarkBanner = state.appSettings.showFilmWatermarkBanner,
                            clipboardEdit = state.clipboardEdit,
                            onBack = { viewModel.navigate(SeonDestination.Gallery) },
                            onSaveEdit = { recipeId, recipeName, params, frame, rotation, export ->
                                viewModel.saveNonDestructiveEdit(record.id, recipeId, recipeName, params, frame, rotation, export)
                            },
                            onRevertOriginal = { viewModel.revertToOriginal(record.id) },
                            onCopyEdit = { p, f -> viewModel.copyEdit(p, f) },
                            onSaveRecipe = { name, desc, p, frameStyle ->
                                viewModel.saveCustomRecipe(name, desc, p, frameStyle)
                            },
                            onShare = { viewModel.sharePhoto(record) },
                            onToggleFavorite = { viewModel.toggleFavorite(record.id) },
                            onDelete = {
                                viewModel.deletePhoto(record.id)
                                viewModel.navigate(SeonDestination.Gallery)
                            }
                        )
                    } else {
                        GalleryScreen(
                            photos = photos,
                            recipes = orderedRecipes,
                            loadWarning = loadWarning,
                            onDismissWarning = { viewModel.clearLibraryWarning() },
                            onBack = { viewModel.navigate(SeonDestination.Camera) },
                            onOpenPhoto = { id -> viewModel.navigate(SeonDestination.Editor(id)) },
                            onImportUri = { uri -> viewModel.importPhotoFromUri(uri) },
                            onExportContactSheet = { recs -> viewModel.exportContactSheet(recs) },
                            onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                            onSetFavoriteMany = { ids, fav -> viewModel.setFavoritePhotos(ids, fav) },
                            onDeletePhoto = { id -> viewModel.deletePhoto(id) },
                            onDeleteMany = { ids -> viewModel.deletePhotos(ids) },
                            onBatchApplyRecipe = { ids, r, exp -> viewModel.batchApplyRecipe(ids, r, exp) },
                            onPruneMissing = { viewModel.pruneMissingPhotos() }
                        )
                    }
                }
                SeonDestination.Recipes -> RecipesScreen(
                    allRecipes = orderedRecipes,
                    favoriteIds = favoriteRecipeIds,
                    onBack = { viewModel.navigate(SeonDestination.Camera) },
                    onUseRecipe = { recipe ->
                        viewModel.selectRecipe(recipe, showBanner = true)
                        viewModel.navigate(SeonDestination.Camera)
                    },
                    onToggleFavorite = { viewModel.toggleFavoriteRecipe(it) },
                    onMoveOrder = { id, dir -> viewModel.moveRecipeOrder(id, dir, orderedRecipes.map { it.id }) },
                    onDuplicate = { viewModel.duplicateRecipe(it) },
                    onDelete = { viewModel.deleteRecipe(it.id) },
                    onExportJson = { viewModel.exportRecipeJson(it) },
                    onImportJson = { viewModel.importRecipeJson(it) },
                    onImportCubeLutUri = { uri -> viewModel.importCubeLut(uri) }
                )
                SeonDestination.Settings -> SettingsScreen(
                    state = state,
                    capabilities = capabilities,
                    vaultSizeBytes = viewModel.mediaExporter.getVaultSizeBytes(),
                    onBack = { viewModel.navigate(SeonDestination.Camera) },
                    onOpenRecipes = { viewModel.navigate(SeonDestination.Recipes) },
                    onSetDateStamp = { viewModel.setDateStampStyle(it) },
                    onSetGrid = { viewModel.setGridOption(it) },
                    onToggleLevel = { viewModel.toggleLevel() },
                    onToggleShutterSound = { viewModel.toggleShutterSound() },
                    onToggleMirror = { viewModel.toggleMirrorFrontCamera() },
                    onToggleSoftFlash = { viewModel.toggleSoftScreenFlash() },
                    onToggleHaptics = { viewModel.toggleHapticFeedback() },
                    onToggleRandomLeak = { viewModel.toggleRandomLightLeak() },
                    onToggleLiveFilter = { viewModel.toggleLiveFilterPreview() },
                    onToggleAutoHdr = { viewModel.toggleAutoHdr() },
                    onToggleStabilization = {
                        viewModel.updateProState { p -> p.copy(stabilizationEnabled = !p.stabilizationEnabled) }
                    },
                    onToggleRaw = {
                        viewModel.updateProState { p -> p.copy(rawDngEnabled = !p.rawDngEnabled) }
                    },
                    onSetAspectRatio = { viewModel.setAspectRatio(it) },
                    onSetDefaultPolaroid = { viewModel.setDefaultPolaroidStyle(it) },
                    onSetVolumeAction = { viewModel.setVolumeButtonAction(it) },
                    onSetExportResolution = { viewModel.setExportResolution(it) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onBackupVault = { viewModel.backupVault(it) },
                    onRestoreVault = { viewModel.restoreVault(it) },
                    onRebuildPreviews = { viewModel.rebuildMissingPreviews() },
                    onPruneMissing = { viewModel.pruneMissingPhotos() },
                    onRestoreDefaults = { viewModel.restoreDefaults() }
                )
            }
        }

        // Floating toast confirmation pill
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SurfaceElevated.copy(alpha = 0.94f))
                    .border(1.dp, FilmAmber.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = state.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmIvory
                )
            }
        }
    }
}
