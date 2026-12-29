package com.seon.camera.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seon.camera.core.model.DateStampPosition
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FilmRecipeParams
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.GrainSize
import com.seon.camera.core.model.LightLeakStyle
import com.seon.camera.ui.components.FilmSlider
import com.seon.camera.ui.components.FrameStyleSelector
import com.seon.camera.ui.components.SeonChip
import com.seon.camera.ui.state.CameraUiState
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.WarmIvory
import java.util.Locale

@Composable
fun QuickRecipeSheet(
    state: CameraUiState,
    onUpdateParams: ((FilmRecipeParams) -> FilmRecipeParams) -> Unit,
    onUpdateFrame: ((FrameConfig) -> FrameConfig) -> Unit,
    onSaveAsRecipe: (name: String, description: String) -> Unit,
    onResetToPreset: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = state.activeParams
    val frame = state.activeFrame
    var selectedTab by remember { mutableStateOf(0) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(SurfaceDark.copy(alpha = 0.96f))
            .border(1.dp, HairlineDark, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(top = 12.dp, bottom = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Tune · ${state.activeRecipe.name}", style = MaterialTheme.typography.titleMedium)
                Text("Live film look & frame adjustments", style = MaterialTheme.typography.bodySmall)
            }
            Row {
                IconButton(onClick = onResetToPreset) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = MutedSilver)
                }
                IconButton(onClick = { showSaveDialog = true }) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save as Recipe", tint = FilmAmber)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = WarmIvory)
                }
            }
        }

        // Category pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Tone", "Film & Glow", "Leak & Stamp", "Polaroid Frame").forEachIndexed { idx, label ->
                SeonChip(text = label, selected = selectedTab == idx, onClick = { selectedTab = idx })
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    FilmSlider("Filter Intensity", p.intensity, 0f..1f, { v -> onUpdateParams { it.copy(intensity = v) } }, "${(p.intensity * 100).toInt()}%")
                    FilmSlider("Exposure", p.exposure, -1.5f..1.5f, { v -> onUpdateParams { it.copy(exposure = v) } }, String.format(Locale.US, "%+.2f EV", p.exposure))
                    FilmSlider("Contrast", p.contrast, -1f..1f, { v -> onUpdateParams { it.copy(contrast = v) } }, "${(p.contrast * 100).toInt()}")
                    FilmSlider("Shadow Fade", p.fade, 0f..1f, { v -> onUpdateParams { it.copy(fade = v) } }, "${(p.fade * 100).toInt()}%")
                    FilmSlider("Warmth", p.temperature, -1f..1f, { v -> onUpdateParams { it.copy(temperature = v) } }, "${(p.temperature * 100).toInt()}")
                    FilmSlider("Tint (Green ↔ Rose)", p.tint, -1f..1f, { v -> onUpdateParams { it.copy(tint = v) } }, "${(p.tint * 100).toInt()}")
                    FilmSlider("Saturation", p.saturation, 0f..1.8f, { v -> onUpdateParams { it.copy(saturation = v) } }, "${(p.saturation * 100).toInt()}%")
                }
                1 -> {
                    FilmSlider("Pastel Café Wash", p.pastelWash, 0f..1f, { v -> onUpdateParams { it.copy(pastelWash = v) } }, "${(p.pastelWash * 100).toInt()}%")
                    FilmSlider("Glow / Halation", p.glowHalation, 0f..1f, { v -> onUpdateParams { it.copy(glowHalation = v) } }, "${(p.glowHalation * 100).toInt()}%")
                    FilmSlider("Film Grain", p.grainAmount, 0f..1f, { v -> onUpdateParams { it.copy(grainAmount = v) } }, "${(p.grainAmount * 100).toInt()}%")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GrainSize.entries.forEach { size ->
                            SeonChip(text = size.label, selected = p.grainSize == size, onClick = { onUpdateParams { it.copy(grainSize = size) } })
                        }
                    }
                    FilmSlider("CCD Edge Fringe", p.chromaticAberration, 0f..1f, { v -> onUpdateParams { it.copy(chromaticAberration = v) } }, "${(p.chromaticAberration * 100).toInt()}%")
                    FilmSlider("Vignette", p.vignette, 0f..1f, { v -> onUpdateParams { it.copy(vignette = v) } }, "${(p.vignette * 100).toInt()}%")
                }
                2 -> {
                    Text("Light Leak", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LightLeakStyle.entries.forEach { leak ->
                            SeonChip(text = leak.label, selected = p.lightLeakStyle == leak, onClick = { onUpdateParams { it.copy(lightLeakStyle = leak) } })
                        }
                    }
                    if (p.lightLeakStyle != LightLeakStyle.NONE) {
                        FilmSlider("Leak Intensity", p.lightLeakIntensity, 0f..1f, { v -> onUpdateParams { it.copy(lightLeakIntensity = v) } }, "${(p.lightLeakIntensity * 100).toInt()}%")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Date Stamp", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DateStampStyle.entries.forEach { stamp ->
                            SeonChip(text = stamp.label, selected = p.dateStampStyle == stamp, onClick = { onUpdateParams { it.copy(dateStampStyle = stamp) } })
                        }
                    }
                    if (p.dateStampStyle != DateStampStyle.OFF) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DateStampPosition.entries.forEach { pos ->
                                SeonChip(text = pos.label, selected = p.dateStampPosition == pos, onClick = { onUpdateParams { it.copy(dateStampPosition = pos) } })
                            }
                        }
                    }
                }
                3 -> {
                    FrameStyleSelector(
                        selectedStyle = frame.style,
                        onSelect = { style -> onUpdateFrame { it.copy(style = style) } }
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = frame.caption,
                        onValueChange = { txt -> onUpdateFrame { it.copy(caption = txt.take(44)) } },
                        label = { Text("Polaroid caption (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveRecipeDialog(
            defaultName = "${state.activeRecipe.name} Mix",
            onDismiss = { showSaveDialog = false },
            onSave = { name, desc ->
                onSaveAsRecipe(name, desc)
                showSaveDialog = false
            }
        )
    }
}

@Composable
fun SaveRecipeDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String) -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var desc by remember { mutableStateOf("Warm candid look saved from viewfinder") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Save Custom Recipe", color = WarmIvory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(28) },
                    label = { Text("Recipe Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it.take(80) },
                    label = { Text("Notes / Lighting") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, desc) },
                colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
            ) {
                Text("Save Recipe", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSilver) }
        }
    )
}
