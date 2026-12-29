package com.seon.camera.ui.gallery

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.GallerySortOrder
import com.seon.camera.core.model.PhotoRecord
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.ui.components.SeonChip
import com.seon.camera.ui.theme.BlushSeoul
import com.seon.camera.ui.theme.DangerCoral
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.ProGold
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.TabularStyle
import com.seon.camera.ui.theme.WarmIvory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class FilmRollViewMode(val label: String) {
    ROLL("Roll"),
    GRID("Grid"),
    CONTACT_SHEET("Contact Sheet")
}

@Composable
fun GalleryScreen(
    photos: List<PhotoRecord>,
    recipes: List<FilmRecipe>,
    loadWarning: String?,
    onDismissWarning: () -> Unit,
    onBack: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    onImportUri: (android.net.Uri) -> Unit,
    onExportContactSheet: (List<PhotoRecord>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetFavoriteMany: (Set<String>, Boolean) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onDeleteMany: (Set<String>) -> Unit,
    onBatchApplyRecipe: (Set<String>, FilmRecipe, Boolean) -> Unit,
    onPruneMissing: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }
    var sortOrder by remember { mutableStateOf(GallerySortOrder.NEWEST) }
    var viewMode by remember { mutableStateOf(FilmRollViewMode.ROLL) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }
    var showBatchEditDialog by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    val missingCount = remember(photos) { photos.count { it.missingOriginal } }
    val recipeMap = remember(recipes) { recipes.associateBy { it.id } }

    val filtered = remember(photos, filter, sortOrder) {
        val base = when (filter) {
            "FAV" -> photos.filter { it.isFavorite }
            "IMPORTED" -> photos.filter { it.isImported }
            "RAW" -> photos.filter { it.rawDngPath != null }
            "POLAROID" -> photos.filter { it.frameConfig.style != PolaroidFrameStyle.NONE }
            "MISSING" -> photos.filter { it.missingOriginal }
            else -> photos
        }
        when (sortOrder) {
            GallerySortOrder.NEWEST -> base.sortedByDescending { it.capturedAtMillis }
            GallerySortOrder.OLDEST -> base.sortedBy { it.capturedAtMillis }
            GallerySortOrder.RECIPE -> base.sortedWith(compareBy({ it.appliedRecipeName }, { -it.capturedAtMillis }))
        }
    }

    fun toggleSelection(id: String) {
        val next = if (id in selectedIds) selectedIds - id else selectedIds + id
        selectedIds = next
        if (next.isEmpty()) selectionMode = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header / Selection Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectionMode = false; selectedIds = emptySet() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel selection", tint = WarmIvory)
                    }
                    Text("${selectedIds.size} selected", style = MaterialTheme.typography.titleMedium, color = FilmAmber)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        selectedIds = if (selectedIds.size == filtered.size) emptySet() else filtered.map { it.id }.toSet()
                    }) {
                        Icon(Icons.Outlined.SelectAll, contentDescription = "Select all", tint = WarmIvory, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { showBatchEditDialog = true }, enabled = selectedIds.isNotEmpty()) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Batch edit", tint = FilmAmber, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { onExportContactSheet(photos.filter { it.id in selectedIds }) }, enabled = selectedIds.isNotEmpty()) {
                        Icon(Icons.Outlined.AutoAwesomeMosaic, contentDescription = "Contact sheet", tint = WarmIvory, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { onSetFavoriteMany(selectedIds, true); selectionMode = false; selectedIds = emptySet() }, enabled = selectedIds.isNotEmpty()) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Favorite selected", tint = FilmAmber, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { showBulkDeleteDialog = true }, enabled = selectedIds.isNotEmpty()) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete selected", tint = DangerCoral, modifier = Modifier.size(20.dp))
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                    }
                    Column {
                        Text("Film Roll", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${photos.size} FRAMES · ${sortOrder.label.uppercase()}",
                            style = TabularStyle.copy(fontSize = 10.sp, letterSpacing = 0.8.sp),
                            color = MutedSilver
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (filtered.isNotEmpty()) {
                        IconButton(onClick = {
                            val values = GallerySortOrder.entries
                            sortOrder = values[(values.indexOf(sortOrder) + 1) % values.size]
                        }) {
                            Icon(Icons.Outlined.SwapVert, contentDescription = "Sort order", tint = WarmIvory, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { selectionMode = true }) {
                            Icon(Icons.Outlined.CheckBoxOutlineBlank, contentDescription = "Bulk select", tint = WarmIvory, modifier = Modifier.size(19.dp))
                        }
                    }
                    IconButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Import Photo", tint = FilmAmber)
                    }
                }
            }
        }

        // Solid labelled 3-segment view switcher: Roll | Grid | Contact Sheet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(50))
                .background(SurfaceDark)
                .border(1.dp, HairlineDark, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilmRollViewMode.entries.forEach { mode ->
                val selected = mode == viewMode
                val icon = when (mode) {
                    FilmRollViewMode.ROLL -> Icons.Outlined.ViewAgenda
                    FilmRollViewMode.GRID -> Icons.Outlined.GridView
                    FilmRollViewMode.CONTACT_SHEET -> Icons.Outlined.AutoAwesomeMosaic
                }
                Row(
                    modifier = Modifier
                        .weight(if (mode == FilmRollViewMode.CONTACT_SHEET) 1.35f else 1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) FilmAmber else Color.Transparent)
                        .clickable { viewMode = mode }
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = mode.label,
                        tint = if (selected) Obsidian else MutedSilver,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = mode.label,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Obsidian else MutedSilver,
                        maxLines = 1
                    )
                }
            }
        }

        // Index load recovery warning banner
        if (loadWarning != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, FilmAmber, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(loadWarning, fontSize = 11.sp, color = WarmIvory, modifier = Modifier.weight(1f))
                TextButton(onClick = onDismissWarning) { Text("OK", color = FilmAmber, fontSize = 11.sp) }
            }
        }

        // Filter strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SeonChip("All", filter == "ALL", { filter = "ALL" })
            SeonChip("Favorites", filter == "FAV", { filter = "FAV" })
            SeonChip("Imported", filter == "IMPORTED", { filter = "IMPORTED" })
            SeonChip("Polaroid", filter == "POLAROID", { filter = "POLAROID" })
            SeonChip("RAW", filter == "RAW", { filter = "RAW" }, accentColor = ProGold)
            if (missingCount > 0) {
                SeonChip("Missing ($missingCount)", filter == "MISSING", { filter = "MISSING" }, accentColor = DangerCoral)
            }
        }

        if (filter == "MISSING" && missingCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Entries whose original file is unavailable.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                TextButton(onClick = onPruneMissing) {
                    Text("Clean up", color = DangerCoral, fontSize = 12.sp)
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = MutedSilver, modifier = Modifier.size(44.dp))
                    Text("Your roll is empty", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Snap a photo with SEON or import existing pictures for batch & non-destructive editing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Button(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                    ) {
                        Text("Import Photo", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else when (viewMode) {
            FilmRollViewMode.ROLL -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { record ->
                        FilmRollCard(
                            record = record,
                            accentHex = recipeMap[record.appliedRecipeId]?.swatchPrimaryHex ?: 0xFFF5A623,
                            selectionMode = selectionMode,
                            selected = record.id in selectedIds,
                            onClick = {
                                if (selectionMode) toggleSelection(record.id) else onOpenPhoto(record.id)
                            },
                            onLongClickSelect = {
                                selectionMode = true
                                selectedIds = selectedIds + record.id
                            },
                            onToggleFavorite = { onToggleFavorite(record.id) },
                            onDelete = { onDeletePhoto(record.id) }
                        )
                    }
                }
            }
            FilmRollViewMode.GRID -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { record ->
                        GalleryCell(
                            record = record,
                            selectionMode = selectionMode,
                            selected = record.id in selectedIds,
                            onClick = {
                                if (selectionMode) toggleSelection(record.id) else onOpenPhoto(record.id)
                            },
                            onLongClickSelect = {
                                selectionMode = true
                                selectedIds = selectedIds + record.id
                            },
                            onToggleFavorite = { onToggleFavorite(record.id) },
                            onDelete = { onDeletePhoto(record.id) }
                        )
                    }
                }
            }
            FilmRollViewMode.CONTACT_SHEET -> {
                val sheets = remember(filtered) { filtered.chunked(4) }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sheets.size, key = { "sheet_$it" }) { sheetIdx ->
                        val group = sheets[sheetIdx]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceDark)
                                .border(1.dp, HairlineDark, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SHEET ${sheetIdx + 1} · ${group.size} FRAMES",
                                    style = TabularStyle.copy(fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                                    color = FilmAmber
                                )
                                Text(
                                    text = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(group.first().capturedAtMillis)),
                                    style = TabularStyle.copy(fontSize = 10.sp),
                                    color = MutedSilver
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                group.chunked(2).forEachIndexed { rowIdx, rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEachIndexed { colIdx, record ->
                                            val frameNum = rowIdx * 2 + colIdx + 1
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onOpenPhoto(record.id) }
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(4f / 5f)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Obsidian)
                                                ) {
                                                    GalleryCell(
                                                        record = record,
                                                        selectionMode = selectionMode,
                                                        selected = record.id in selectedIds,
                                                        onClick = {
                                                            if (selectionMode) toggleSelection(record.id) else onOpenPhoto(record.id)
                                                        },
                                                        onLongClickSelect = {
                                                            selectionMode = true
                                                            selectedIds = selectedIds + record.id
                                                        },
                                                        onToggleFavorite = { onToggleFavorite(record.id) },
                                                        onDelete = { onDeletePhoto(record.id) }
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "${frameNum}A · ${record.appliedRecipeName.uppercase().take(14)}",
                                                    style = TabularStyle.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                                                    color = MutedSilver,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            Button(
                                onClick = { onExportContactSheet(group) },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = FilmAmber),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, FilmAmber, RoundedCornerShape(50))
                            ) {
                                Icon(Icons.Outlined.AutoAwesomeMosaic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Export 2×2 Contact Sheet", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBulkDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Delete ${selectedIds.size} photos?", color = WarmIvory) },
            text = { Text("This permanently removes their vault originals and edit history from SEON.", color = MutedSilver) },
            confirmButton = {
                Button(
                    onClick = {
                        showBulkDeleteDialog = false
                        onDeleteMany(selectedIds)
                        selectedIds = emptySet()
                        selectionMode = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral, contentColor = Obsidian)
                ) { Text("Delete All", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }

    if (showBatchEditDialog) {
        var chosenRecipe by remember { mutableStateOf(recipes.firstOrNull()) }
        var exportAfter by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showBatchEditDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Batch edit ${selectedIds.size} photos", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Apply a film recipe to all selected originals non-destructively.", fontSize = 12.sp, color = MutedSilver)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recipes, key = { it.id }) { recipe ->
                            val isSelected = chosenRecipe?.id == recipe.id
                            com.seon.camera.ui.components.FilmProfileCard(
                                recipe = recipe,
                                selected = isSelected,
                                cardWidth = 68.dp,
                                cardHeight = 86.dp,
                                onClick = { chosenRecipe = recipe }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { exportAfter = !exportAfter }) {
                        Checkbox(checked = exportAfter, onCheckedChange = { exportAfter = it })
                        Text("Also export copies to Pictures/SEON", fontSize = 12.sp, color = WarmIvory)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        chosenRecipe?.let { r -> onBatchApplyRecipe(selectedIds, r, exportAfter) }
                        showBatchEditDialog = false
                        selectedIds = emptySet()
                        selectionMode = false
                    },
                    enabled = chosenRecipe != null,
                    colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                ) { Text("Apply Batch", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showBatchEditDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }
}

@Composable
private fun FilmRollCard(
    record: PhotoRecord,
    accentHex: Long,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClickSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val thumb by produceState<android.graphics.Bitmap?>(initialValue = null, record.previewPath, record.editVersion) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
                BitmapFactory.decodeFile(record.previewPath, opts)
                    ?: BitmapFactory.decodeFile(record.originalPath, opts)
            }.getOrNull()
        }
    }
    val recipeAccent = Color(accentHex)
    val dateLabel = remember(record.capturedAtMillis) {
        SimpleDateFormat("MMM dd · HH:mm", Locale.US).format(Date(record.capturedAtMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) FilmAmber else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = { if (selectionMode) onClick() else showMenu = true }
            )
    ) {
        val aspect = thumb?.let { (it.width.toFloat() / it.height.toFloat()).coerceIn(0.62f, 1.8f) } ?: 0.75f
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .background(Color(0xFF111113)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = thumb
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = record.appliedRecipeName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (record.missingOriginal) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = DangerCoral, modifier = Modifier.size(28.dp))
                    Text("Original file missing", fontSize = 11.sp, color = DangerCoral)
                }
            }

            if (selectionMode) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (selected) FilmAmber else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .size(24.dp)
                )
            }

            if (record.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = BlushSeoul, modifier = Modifier.size(14.dp))
                }
            }

            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(text = { Text("Open in Editor") }, onClick = { showMenu = false; onClick() })
                DropdownMenuItem(text = { Text("Select Multiple") }, onClick = { showMenu = false; onLongClickSelect() })
                DropdownMenuItem(
                    text = { Text(if (record.isFavorite) "Remove Favorite" else "Favorite") },
                    onClick = { showMenu = false; onToggleFavorite() }
                )
                DropdownMenuItem(text = { Text("Delete") }, onClick = { showMenu = false; onDelete() })
            }
        }

        // Minimal film metadata footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(recipeAccent)
                )
                Text(
                    text = record.appliedRecipeName.uppercase(),
                    style = TabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = WarmIvory
                )
                record.exif.focalLength35mm?.let { mm ->
                    Text("${mm}mm", style = TabularStyle.copy(fontSize = 10.sp), color = FilmAmber)
                }
                if (record.rawDngPath != null) {
                    Text("DNG", style = TabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = ProGold)
                }
                record.batchGroup?.let {
                    Text(it, style = TabularStyle.copy(fontSize = 8.sp), color = MutedSilver, maxLines = 1)
                }
            }
            Text(dateLabel, style = TabularStyle.copy(fontSize = 10.sp), color = MutedSilver)
        }
    }
}

@Composable
private fun GalleryCell(
    record: PhotoRecord,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClickSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val thumb by produceState<android.graphics.Bitmap?>(initialValue = null, record.previewPath, record.editVersion) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeFile(record.previewPath, opts)
                    ?: BitmapFactory.decodeFile(record.originalPath, opts)
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.82f)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceDark)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) FilmAmber else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = { if (selectionMode) onClick() else showMenu = true }
            )
    ) {
        val bmp = thumb
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = record.appliedRecipeName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (record.missingOriginal) {
            Icon(
                Icons.Rounded.WarningAmber,
                contentDescription = "Missing original",
                tint = DangerCoral,
                modifier = Modifier.align(Alignment.Center).size(22.dp)
            )
        }

        if (selectionMode) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (selected) FilmAmber else Color.White.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .size(18.dp)
            )
        }

        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(text = { Text("Open in Editor") }, onClick = { showMenu = false; onClick() })
            DropdownMenuItem(text = { Text("Select Multiple") }, onClick = { showMenu = false; onLongClickSelect() })
            DropdownMenuItem(
                text = { Text(if (record.isFavorite) "Remove Favorite" else "Favorite") },
                onClick = { showMenu = false; onToggleFavorite() }
            )
            DropdownMenuItem(text = { Text("Delete") }, onClick = { showMenu = false; onDelete() })
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (record.rawDngPath != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(SurfaceDark)
                        .border(0.6.dp, ProGold, RoundedCornerShape(3.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                ) {
                    Text("RAW", style = TabularStyle.copy(fontSize = 7.sp, fontWeight = FontWeight.Bold), color = ProGold)
                }
            }
            if (record.isFavorite) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = BlushSeoul, modifier = Modifier.size(10.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.48f))
                .padding(horizontal = 5.dp, vertical = 3.dp)
        ) {
            Text(
                text = buildString {
                    append(record.appliedRecipeName.uppercase())
                    record.exif.focalLength35mm?.let { append(" · ${it}mm") }
                },
                style = TabularStyle.copy(fontSize = 7.sp),
                color = WarmIvory,
                maxLines = 1
            )
        }
    }
}
