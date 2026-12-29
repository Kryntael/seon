package com.seon.camera.ui.recipes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.ui.components.FilmProfileCard
import com.seon.camera.ui.components.FilmProfileInfoDialog
import com.seon.camera.ui.components.SeonChip
import com.seon.camera.ui.theme.BlushSeoul
import com.seon.camera.ui.theme.DangerCoral
import com.seon.camera.ui.theme.DimSlate
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MintCcd
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.TabularStyle
import com.seon.camera.ui.theme.WarmIvory

@Composable
fun RecipesScreen(
    allRecipes: List<FilmRecipe>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onUseRecipe: (FilmRecipe) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoveOrder: (recipeId: String, direction: Int) -> Unit,
    onDuplicate: (FilmRecipe) -> Unit,
    onDelete: (FilmRecipe) -> Unit,
    onExportJson: (FilmRecipe) -> String,
    onImportJson: (String) -> Unit,
    onImportCubeLutUri: (android.net.Uri) -> Unit
) {
    val context = LocalContext.current
    var showImportDialog by remember { mutableStateOf(false) }
    var exportPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    var infoRecipe by remember { mutableStateOf<FilmRecipe?>(null) }
    var selectedCategory by remember { mutableStateOf("All") }

    val lutPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportCubeLutUri(uri)
    }

    val categories = listOf("All", "Favorites", "Classic", "Cine", "Cafe", "CCD", "35mm", "Instant", "B&W", "Custom")
    val customCount = remember(allRecipes) { allRecipes.count { !it.isBuiltIn } }
    val builtInCount = allRecipes.size - customCount

    val filtered = remember(allRecipes, favoriteIds, selectedCategory) {
        when (selectedCategory) {
            "All" -> allRecipes
            "Favorites" -> allRecipes.filter { it.id in favoriteIds }
            "Custom" -> allRecipes.filter { !it.isBuiltIn }
            else -> allRecipes.filter { it.isBuiltIn && it.category.equals(selectedCategory, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                }
                Column {
                    Text("Film Profiles", style = MaterialTheme.typography.titleLarge)
                    Text("$builtInCount stocks · $customCount custom · ${favoriteIds.size} fav", style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { lutPicker.launch(arrayOf("*/*")) }) {
                    Text(".CUBE", color = MintCcd, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                TextButton(onClick = { showImportDialog = true }) {
                    Icon(Icons.Outlined.FileDownload, contentDescription = null, tint = FilmAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("JSON", color = FilmAmber, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                SeonChip(
                    text = cat,
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(filtered, key = { _, r -> r.id }) { index, recipe ->
                RecipeCard(
                    recipe = recipe,
                    isFavorite = recipe.id in favoriteIds,
                    canMoveUp = selectedCategory == "All" && index > 0,
                    canMoveDown = selectedCategory == "All" && index < filtered.lastIndex,
                    onUse = { onUseRecipe(recipe) },
                    onInfo = { infoRecipe = recipe },
                    onToggleFavorite = { onToggleFavorite(recipe.id) },
                    onMoveUp = { onMoveOrder(recipe.id, -1) },
                    onMoveDown = { onMoveOrder(recipe.id, 1) },
                    onDuplicate = { onDuplicate(recipe) },
                    onExport = { exportPreview = recipe.name to onExportJson(recipe) },
                    onDelete = if (!recipe.isBuiltIn) ({ onDelete(recipe) }) else null
                )
            }
            item {
                Text(
                    "Film and paper names are plain descriptive labels. Their trademarks belong to their respective owners. No logos or packaging artwork are used.",
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = DimSlate,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }
        }
    }

    infoRecipe?.let { recipe ->
        FilmProfileInfoDialog(recipe = recipe, onDismiss = { infoRecipe = null })
    }

    if (showImportDialog) {
        var jsonText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Import Recipe JSON", color = WarmIvory) },
            text = {
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = { Text("Paste recipe JSON code") },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJson(jsonText)
                        showImportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }

    exportPreview?.let { (name, code) ->
        AlertDialog(
            onDismissRequest = { exportPreview = null },
            containerColor = SurfaceDark,
            title = { Text("Share \"$name\"", color = WarmIvory) },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("SEON Recipe", code))
                        exportPreview = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                ) { Text("Copy JSON") }
            },
            dismissButton = {
                TextButton(onClick = { exportPreview = null }) { Text("Close", color = MutedSilver) }
            }
        )
    }
}

@Composable
private fun RecipeCard(
    recipe: FilmRecipe,
    isFavorite: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onUse: () -> Unit,
    onInfo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, if (isFavorite) BlushSeoul.copy(alpha = 0.45f) else HairlineDark, RoundedCornerShape(14.dp))
            .clickable(onClick = onUse)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Unified retro stepped-ribbon film profile card
        FilmProfileCard(
            recipe = recipe,
            selected = false,
            isFavorite = isFavorite,
            cardWidth = 64.dp,
            cardHeight = 82.dp,
            onClick = onUse
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SurfaceElevated)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (!recipe.params.lutId.isNullOrBlank()) "3D LUT" else recipe.category.uppercase(),
                        style = TabularStyle.copy(fontSize = 8.sp),
                        color = if (!recipe.params.lutId.isNullOrBlank()) MintCcd else FilmAmber
                    )
                }
            }
            Text(
                text = recipe.displayFullName,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.5.sp,
                color = WarmIvory.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = recipe.processing,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.5.sp,
                color = androidx.compose.ui.graphics.Color(0xFFE09F70),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onInfo, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = "Profile details", tint = MutedSilver, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite recipe",
                        tint = if (isFavorite) BlushSeoul else MutedSilver,
                        modifier = Modifier.size(15.dp)
                    )
                }
                if (canMoveUp) {
                    IconButton(onClick = onMoveUp, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = MutedSilver, modifier = Modifier.size(14.dp))
                    }
                }
                if (canMoveDown) {
                    IconButton(onClick = onMoveDown, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = MutedSilver, modifier = Modifier.size(14.dp))
                    }
                }
                IconButton(onClick = onDuplicate, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate", tint = MutedSilver, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onExport, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Share, contentDescription = "Export JSON", tint = FilmAmber, modifier = Modifier.size(15.dp))
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = DangerCoral, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}
