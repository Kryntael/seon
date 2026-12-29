package com.seon.camera.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seon.camera.BuildConfig
import com.seon.camera.core.model.AppSettings
import com.seon.camera.core.model.AspectRatioOption
import com.seon.camera.core.model.CameraCapabilities
import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.ExportResolutionOption
import com.seon.camera.core.model.GridOption
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.core.model.VolumeButtonAction
import com.seon.camera.ui.state.CameraUiState
import com.seon.camera.ui.theme.DangerCoral
import com.seon.camera.ui.theme.FilmAmber
import com.seon.camera.ui.theme.HairlineDark
import com.seon.camera.ui.theme.MutedSilver
import com.seon.camera.ui.theme.Obsidian
import com.seon.camera.ui.theme.SurfaceControl
import com.seon.camera.ui.theme.SurfaceDark
import com.seon.camera.ui.theme.SurfaceElevated
import com.seon.camera.ui.theme.WarmIvory
import java.util.Locale

private enum class SettingsPage {
    MAIN,
    COMPOSITION,
    FORMATS,
    PRESERVE,
    ABOUT
}

private enum class SettingsTab(val label: String) {
    GENERAL("General"),
    PHOTO("Photo"),
    FILM("Film")
}

@Composable
fun SettingsScreen(
    state: CameraUiState,
    capabilities: CameraCapabilities,
    vaultSizeBytes: Long = 0L,
    onBack: () -> Unit,
    onOpenRecipes: () -> Unit,
    onSetDateStamp: (DateStampStyle) -> Unit,
    onSetGrid: (GridOption) -> Unit,
    onToggleLevel: () -> Unit,
    onToggleShutterSound: () -> Unit,
    onToggleMirror: () -> Unit,
    onToggleSoftFlash: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleRandomLeak: () -> Unit,
    onToggleLiveFilter: () -> Unit,
    onToggleAutoHdr: () -> Unit,
    onToggleStabilization: () -> Unit,
    onToggleRaw: () -> Unit,
    onSetAspectRatio: (AspectRatioOption) -> Unit,
    onSetDefaultPolaroid: (PolaroidFrameStyle) -> Unit,
    onSetVolumeAction: (VolumeButtonAction) -> Unit,
    onSetExportResolution: (ExportResolutionOption) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBackupVault: (android.net.Uri) -> Unit = {},
    onRestoreVault: (android.net.Uri) -> Unit = {},
    onRebuildPreviews: () -> Unit = {},
    onPruneMissing: () -> Unit = {},
    onRestoreDefaults: () -> Unit
) {
    var page by remember { mutableStateOf(SettingsPage.MAIN) }
    var activeTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    val backupLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) onBackupVault(uri)
    }
    val restoreLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreVault(uri)
    }

    BackHandler {
        if (page != SettingsPage.MAIN) page = SettingsPage.MAIN else onBack()
    }

    AnimatedContent(targetState = page, label = "settingsPage") { currentPage ->
        when (currentPage) {
            SettingsPage.MAIN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SettingsTopBar(title = "Settings", onBack = onBack)

                    // Segmented Pill Tabs: General | Photo | Film
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceDark)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SettingsTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) Color(0xFF3A3A3D) else Color.Transparent)
                                    .clickable { activeTab = tab }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) WarmIvory else MutedSilver
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (activeTab) {
                            SettingsTab.GENERAL -> {
                                val currentEngine = runCatching {
                                    com.seon.camera.core.model.ColorEngineOption.valueOf(state.appSettings.colorEngineName)
                                }.getOrDefault(com.seon.camera.core.model.ColorEngineOption.ANALOG)
                                val currentColorSpace = runCatching {
                                    com.seon.camera.core.model.OutputColorSpaceOption.valueOf(state.appSettings.outputColorSpaceName)
                                }.getOrDefault(com.seon.camera.core.model.OutputColorSpaceOption.SRGB)
                                val currentShutterKey = runCatching {
                                    com.seon.camera.core.model.VolumeShutterKey.valueOf(state.appSettings.volumeShutterKeyName)
                                }.getOrDefault(com.seon.camera.core.model.VolumeShutterKey.VOLUME_UP)

                                SectionLabel("OUTPUT")
                                SettingsCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("Engine", fontSize = 15.sp, color = WarmIvory)
                                        com.seon.camera.ui.components.SegmentedPillControl(
                                            options = com.seon.camera.core.model.ColorEngineOption.entries,
                                            selected = currentEngine,
                                            label = { it.label },
                                            onSelect = { opt -> onUpdateSettings { it.copy(colorEngineName = opt.name) } }
                                        )
                                        Text(
                                            "Digital looks are independent simulations crafted inside SEON; not affiliated with any camera or film manufacturer.",
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp,
                                            color = MutedSilver
                                        )
                                    }
                                    SettingsDivider()
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("Colour space", fontSize = 15.sp, color = WarmIvory)
                                        com.seon.camera.ui.components.SegmentedPillControl(
                                            options = com.seon.camera.core.model.OutputColorSpaceOption.entries,
                                            selected = currentColorSpace,
                                            label = { it.label },
                                            onSelect = { opt -> onUpdateSettings { it.copy(outputColorSpaceName = opt.name) } }
                                        )
                                    }
                                    SettingsDivider()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 15.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Output format", fontSize = 15.sp, color = WarmIvory)
                                        Text(
                                            if (state.proState.rawDngEnabled && capabilities.supportsRawDng) "RAW + JPEG" else "JPEG",
                                            fontSize = 13.sp,
                                            color = MutedSilver
                                        )
                                    }
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Keep RAW (DNG)",
                                        if (capabilities.supportsRawDng) "Turn on before shooting to re-develop photos on another film later" else "Device lens reports JPEG-only output",
                                        state.proState.rawDngEnabled && capabilities.supportsRawDng,
                                        onToggleRaw,
                                        enabled = capabilities.supportsRawDng
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Export RAW next to photo",
                                        "Also copies the DNG next to the exported photo in Pictures/SEON/RAW",
                                        state.appSettings.exportRawNextToPhoto,
                                        { onUpdateSettings { it.copy(exportRawNextToPhoto = !it.exportRawNextToPhoto) } }
                                    )
                                }

                                SectionLabel("CAMERA")
                                SettingsCard {
                                    SettingsToggleRow(
                                        "Haptics",
                                        "Tactile shutter confirmation",
                                        state.hapticFeedback,
                                        onToggleHaptics
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Save state",
                                        "Next time, reopen with the same film, EV, lens and zoom as last time.",
                                        state.appSettings.saveSessionState,
                                        { onUpdateSettings { it.copy(saveSessionState = !it.saveSessionState) } }
                                    )
                                    SettingsDivider()
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("Shutter button", fontSize = 15.sp, color = WarmIvory)
                                        com.seon.camera.ui.components.SegmentedPillControl(
                                            options = com.seon.camera.core.model.VolumeShutterKey.entries,
                                            selected = currentShutterKey,
                                            label = { it.label },
                                            onSelect = { opt ->
                                                onUpdateSettings { it.copy(volumeShutterKeyName = opt.name) }
                                                if (opt != com.seon.camera.core.model.VolumeShutterKey.OFF) {
                                                    onSetVolumeAction(VolumeButtonAction.SHUTTER)
                                                }
                                            }
                                        )
                                        Text(
                                            "The chosen volume key takes a photo while the camera screen is open, without changing volume.",
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp,
                                            color = MutedSilver
                                        )
                                    }
                                    SettingsDivider()
                                    SettingsDropdownRow(
                                        title = "Volume button mode",
                                        valueLabel = state.volumeButtonAction.label,
                                        options = VolumeButtonAction.entries,
                                        selected = state.volumeButtonAction,
                                        optionLabel = { it.label },
                                        onSelect = onSetVolumeAction
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow("Shutter sound", null, state.shutterSoundEnabled, onToggleShutterSound)
                                    SettingsDivider()
                                    SettingsToggleRow("Mirror selfie", null, state.mirrorFrontCamera, onToggleMirror)
                                    SettingsDivider()
                                    SettingsToggleRow("Soft selfie flash", null, state.softScreenFlash, onToggleSoftFlash)
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Random light leaks",
                                        "Vary 35mm leak placement naturally on each shot",
                                        state.randomLightLeakPerShot,
                                        onToggleRandomLeak
                                    )
                                }

                                SectionLabel("VIEWFINDER")
                                SettingsCard {
                                    SettingsDropdownRow(
                                        title = "Grid",
                                        valueLabel = state.gridOption.label,
                                        options = GridOption.entries,
                                        selected = state.gridOption,
                                        optionLabel = { it.label },
                                        onSelect = onSetGrid
                                    )
                                    SettingsDivider()
                                    SettingsDropdownRow(
                                        title = "Watermark & date stamp",
                                        valueLabel = state.activeParams.dateStampStyle.label,
                                        options = DateStampStyle.entries,
                                        selected = state.activeParams.dateStampStyle,
                                        optionLabel = { it.label },
                                        onSelect = onSetDateStamp
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Composition assistance",
                                        subtitle = null,
                                        onClick = { page = SettingsPage.COMPOSITION }
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Formats",
                                        subtitle = null,
                                        onClick = { page = SettingsPage.FORMATS }
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Preserve settings",
                                        subtitle = null,
                                        onClick = { page = SettingsPage.PRESERVE }
                                    )
                                }

                                SectionLabel("Backup & Storage")
                                SettingsCard {
                                    val vaultMb = String.format(Locale.US, "%.1f MB", vaultSizeBytes / (1024f * 1024f))
                                    val lastBackupLabel = if (state.appSettings.lastBackupMillis > 0L) {
                                        java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US)
                                            .format(java.util.Date(state.appSettings.lastBackupMillis))
                                    } else "Never"
                                    SettingsNavRow(
                                        title = "Back up originals & recipes",
                                        subtitle = "Vault: $vaultMb · Last backup: $lastBackupLabel",
                                        onClick = {
                                            val stamp = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
                                            backupLauncher.launch("SEON_backup_$stamp.zip")
                                        }
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Restore from backup archive",
                                        subtitle = "Recover originals, recipes & 3D LUTs offline",
                                        onClick = { restoreLauncher.launch(arrayOf("application/zip", "*/*")) }
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Repair missing previews",
                                        subtitle = "Rebuild gallery thumbnails from originals",
                                        onClick = onRebuildPreviews
                                    )
                                    SettingsDivider()
                                    SettingsNavRow(
                                        title = "Clean broken entries",
                                        subtitle = "Remove records whose original file is missing",
                                        onClick = onPruneMissing
                                    )
                                }

                                SettingsCard {
                                    SettingsNavRow(
                                        title = "About Camera",
                                        subtitle = null,
                                        onClick = { page = SettingsPage.ABOUT }
                                    )
                                }

                                // Restore defaults card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(SurfaceDark)
                                        .clickable { showRestoreDialog = true }
                                        .padding(horizontal = 20.dp, vertical = 18.dp)
                                ) {
                                    Text(
                                        text = "Restore defaults",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DangerCoral
                                    )
                                }
                            }

                            SettingsTab.PHOTO -> {
                                SectionLabel("Capture")
                                SettingsCard {
                                    SettingsDropdownRow(
                                        title = "Aspect ratio",
                                        valueLabel = state.aspectRatio.label,
                                        options = AspectRatioOption.entries,
                                        selected = state.aspectRatio,
                                        optionLabel = { it.label },
                                        onSelect = onSetAspectRatio
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Prioritize sharp focus",
                                        "Confirm AF convergence before shutter fires to reduce blurry shots",
                                        state.appSettings.prioritizeSharpFocus,
                                        { onUpdateSettings { it.copy(prioritizeSharpFocus = !it.prioritizeSharpFocus) } }
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Auto HDR",
                                        "Balance bright highlights and shadows",
                                        state.autoHdrEnabled,
                                        onToggleAutoHdr
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Stabilization (OIS/EIS)",
                                        if (capabilities.supportsPreviewStabilization) "Supported on active lens" else "Applied when lens supports OIS",
                                        state.proState.stabilizationEnabled,
                                        onToggleStabilization
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Record video audio",
                                        "Include microphone audio in Video mode (silent if denied)",
                                        state.appSettings.videoWithAudio,
                                        { onUpdateSettings { it.copy(videoWithAudio = !it.videoWithAudio) } }
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "35mm focal length labels",
                                        "Show lens equivalents (e.g. 24mm, 48mm) instead of 1× / 2×",
                                        state.appSettings.useFocalLengthLabels,
                                        { onUpdateSettings { it.copy(useFocalLengthLabels = !it.useFocalLengthLabels) } }
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "RAW + JPEG (DNG)",
                                        if (capabilities.supportsRawDng) "Capture uncompressed .dng with original JPEG" else "Device lens reports JPEG-only output",
                                        state.proState.rawDngEnabled && capabilities.supportsRawDng,
                                        onToggleRaw,
                                        enabled = capabilities.supportsRawDng
                                    )
                                }

                                SectionLabel("Export & Originals")
                                SettingsCard {
                                    SettingsDropdownRow(
                                        title = "Capture & export resolution",
                                        valueLabel = state.exportResolution.label,
                                        options = ExportResolutionOption.entries,
                                        selected = state.exportResolution,
                                        optionLabel = { it.label },
                                        onSelect = onSetExportResolution
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "High-quality JPEG (96%)",
                                        "Larger files with minimal compression artifacts",
                                        state.appSettings.highQualityJpeg,
                                        { onUpdateSettings { it.copy(highQualityJpeg = !it.highQualityJpeg) } }
                                    )
                                    SettingsDivider()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Non-destructive vault", fontSize = 15.sp, color = WarmIvory)
                                            Text(
                                                "Untouched original JPEGs are always preserved locally and exports keep EXIF metadata.",
                                                fontSize = 12.sp,
                                                color = MutedSilver
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsTab.FILM -> {
                                SectionLabel("Film & Polaroid")
                                SettingsCard {
                                    SettingsNavRow(
                                        title = "Custom Film Recipes",
                                        subtitle = "Favorite, reorder, import .cube 3D LUT & JSON recipes",
                                        onClick = onOpenRecipes
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Live viewfinder grading",
                                        "Disable if you want maximum raw preview FPS",
                                        state.liveFilterPreview,
                                        onToggleLiveFilter
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Film watermark banner",
                                        "Show warm serif stock title & ISO badge in viewfinder & editor",
                                        state.appSettings.showFilmWatermarkBanner,
                                        { onUpdateSettings { it.copy(showFilmWatermarkBanner = !it.showFilmWatermarkBanner) } }
                                    )
                                    SettingsDivider()
                                    SettingsDropdownRow(
                                        title = "Default Polaroid frame",
                                        valueLabel = state.defaultPolaroidStyle.label,
                                        options = PolaroidFrameStyle.entries.filter { it != PolaroidFrameStyle.NONE },
                                        selected = state.defaultPolaroidStyle,
                                        optionLabel = { it.label },
                                        onSelect = onSetDefaultPolaroid
                                    )
                                    SettingsDivider()
                                    SettingsToggleRow(
                                        "Random light leaks",
                                        "Subtle unique leak shift on every shot",
                                        state.randomLightLeakPerShot,
                                        onToggleRandomLeak
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

            SettingsPage.COMPOSITION -> {
                // Composition assistance page
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SettingsTopBar(title = "Composition assistance", onBack = { page = SettingsPage.MAIN })
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsCard {
                            SettingsDropdownRow(
                                title = "Grid and guides",
                                valueLabel = state.gridOption.label,
                                options = GridOption.entries,
                                selected = state.gridOption,
                                optionLabel = { it.label },
                                onSelect = onSetGrid
                            )
                            SettingsDivider()
                            SettingsToggleRow("Level", null, state.showLevel, onToggleLevel)
                        }
                    }
                }
            }

            SettingsPage.FORMATS -> {
                // Formats page
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SettingsTopBar(title = "Formats", onBack = { page = SettingsPage.MAIN })
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionLabel("Photo")
                        SettingsCard {
                            SettingsToggleRow(
                                "RAW + JPEG (DNG)",
                                if (capabilities.supportsRawDng) {
                                    "Save an unprocessed Adobe DNG negative alongside your original JPEG for maximum editing latitude."
                                } else {
                                    "This camera lens reports JPEG-only output on your device."
                                },
                                state.proState.rawDngEnabled && capabilities.supportsRawDng,
                                onToggleRaw,
                                enabled = capabilities.supportsRawDng
                            )
                        }
                        SectionLabel("Export sizing")
                        SettingsCard {
                            SettingsDropdownRow(
                                title = "Output resolution",
                                valueLabel = state.exportResolution.label,
                                options = ExportResolutionOption.entries,
                                selected = state.exportResolution,
                                optionLabel = { it.label },
                                onSelect = onSetExportResolution
                            )
                        }
                    }
                }
            }

            SettingsPage.PRESERVE -> {
                // Preserve settings page
                val s = state.appSettings
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SettingsTopBar(title = "Preserve settings", onBack = { page = SettingsPage.MAIN })
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SettingsCard {
                            SettingsToggleRow(
                                "Shooting mode",
                                "Start Camera in the shooting mode used last time, for example, Portrait.",
                                s.preserveShootingMode,
                                { onUpdateSettings { it.copy(preserveShootingMode = !it.preserveShootingMode) } }
                            )
                            SettingsDivider()
                            SettingsToggleRow(
                                "Styles & effects",
                                "Keep the film recipe and date stamp applied last time.",
                                s.preserveRecipeAndEffects,
                                { onUpdateSettings { it.copy(preserveRecipeAndEffects = !it.preserveRecipeAndEffects) } }
                            )
                            SettingsDivider()
                            SettingsToggleRow(
                                "Exposure setting",
                                "Keep the last used exposure (EV) setting.",
                                s.preserveExposure,
                                { onUpdateSettings { it.copy(preserveExposure = !it.preserveExposure) } }
                            )
                            SettingsDivider()
                            SettingsToggleRow(
                                "Polaroid frame",
                                "Keep the Polaroid border preview enabled on next launch.",
                                s.preservePolaroidFrame,
                                { onUpdateSettings { it.copy(preservePolaroidFrame = !it.preservePolaroidFrame) } }
                            )
                        }

                        SectionLabel("Pro settings")
                        SettingsCard {
                            SettingsToggleRow(
                                "Pro assistance",
                                "Keep the last-used Pro mode settings, including histogram, focus peaking, and RAW format.",
                                s.preserveProAssistance,
                                { onUpdateSettings { it.copy(preserveProAssistance = !it.preserveProAssistance) } }
                            )
                        }
                    }
                }
            }

            SettingsPage.ABOUT -> {
                val context = androidx.compose.ui.platform.LocalContext.current
                var showCrashDialog by remember { mutableStateOf(false) }
                var crashText by remember { mutableStateOf<String?>(null) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SettingsTopBar(title = "About Camera", onBack = { page = SettingsPage.MAIN })
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // SEON app logo inside dark rounded adaptive icon container
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF0E0E10))
                                .border(1.2.dp, FilmAmber.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.seon.camera.R.drawable.ic_launcher_foreground),
                                contentDescription = "SEON Camera logo",
                                modifier = Modifier.size(76.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("SEON Camera", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = WarmIvory)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Version: ${BuildConfig.VERSION_NAME}",
                            fontSize = 13.sp,
                            color = MutedSilver
                        )
                        Spacer(Modifier.height(28.dp))
                        SettingsCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 15.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Version", fontSize = 15.sp, color = WarmIvory)
                                Text(BuildConfig.VERSION_NAME, fontSize = 13.sp, color = MutedSilver)
                            }
                            SettingsDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 15.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Developed by", fontSize = 15.sp, color = WarmIvory)
                                Text("Kryntael", fontSize = 13.sp, color = MutedSilver)
                            }
                            SettingsDivider()
                            SettingsNavRow(
                                title = "Open-source licences",
                                subtitle = null,
                                onClick = { showLicensesDialog = true }
                            )
                            SettingsDivider()
                            SettingsNavRow(
                                title = "Crash diagnostics",
                                subtitle = "Inspect or copy the last recorded error log",
                                onClick = {
                                    crashText = com.seon.camera.diagnostics.CrashReporter.readLastCrash(context)
                                    showCrashDialog = true
                                }
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "Film and paper names are plain descriptive labels. Their trademarks belong to their respective owners. No logos or packaging artwork are used.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MutedSilver,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }

                if (showCrashDialog) {
                    AlertDialog(
                        onDismissRequest = { showCrashDialog = false },
                        containerColor = SurfaceDark,
                        title = { Text("Crash Diagnostics", color = WarmIvory) },
                        text = {
                            Text(
                                text = crashText ?: "No crashes recorded on this device.",
                                fontSize = 11.sp,
                                color = MutedSilver,
                                modifier = Modifier
                                    .height(220.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        },
                        confirmButton = {
                            if (crashText != null) {
                                Button(
                                    onClick = {
                                        val cb = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        cb.setPrimaryClip(android.content.ClipData.newPlainText("SEON Crash Log", crashText))
                                        showCrashDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = FilmAmber, contentColor = Obsidian)
                                ) { Text("Copy Log", fontWeight = FontWeight.SemiBold) }
                            } else {
                                TextButton(onClick = { showCrashDialog = false }) { Text("OK", color = FilmAmber) }
                            }
                        },
                        dismissButton = {
                            if (crashText != null) {
                                TextButton(onClick = {
                                    com.seon.camera.diagnostics.CrashReporter.clear(context)
                                    crashText = null
                                    showCrashDialog = false
                                }) { Text("Clear", color = DangerCoral) }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Restore defaults?", color = WarmIvory) },
            text = {
                Text(
                    "Resets camera modes, grids, toggles, and Pro options to factory defaults. Your saved photos and custom film recipes are kept safe.",
                    color = MutedSilver
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreDialog = false
                        onRestoreDefaults()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral, contentColor = Obsidian)
                ) { Text("Restore", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Open source licences", color = WarmIvory) },
            text = {
                Text(
                    "SEON is licensed under the MIT License (Copyright © 2026 Kryntael).\n\n" +
                        "Built with Jetpack Compose, AndroidX CameraX (1.6.2), AndroidX ExifInterface, Kotlin Coroutines, and kotlinx.serialization (Apache License 2.0), plus JUnit 4 for testing (Eclipse Public License 1.0).\n\n" +
                        "See THIRD_PARTY_NOTICES.md for full version and license details.",
                    color = MutedSilver
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) { Text("OK", color = FilmAmber) }
            }
        )
    }
}

@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SurfaceElevated)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = WarmIvory,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = WarmIvory
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = MutedSilver,
        modifier = Modifier.padding(start = 12.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceDark),
        content = content
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = HairlineDark,
        thickness = 0.6.dp,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 17.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, fontSize = 16.sp, color = WarmIvory)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, fontSize = 12.sp, color = MutedSilver)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MutedSilver,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 14.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = if (enabled) WarmIvory else MutedSilver.copy(alpha = 0.5f)
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MutedSilver
                )
            }
        }
        AmberSwitch(checked = checked, enabled = enabled)
    }
}

/**
 * Custom pill switch with amber active track.
 */
@Composable
private fun AmberSwitch(checked: Boolean, enabled: Boolean = true) {
    val trackColor = when {
        !enabled -> SurfaceControl.copy(alpha = 0.45f)
        checked -> FilmAmber
        else -> Color(0xFF47474B)
    }
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (enabled) Color.White else Color.White.copy(alpha = 0.6f))
        )
    }
}

@Composable
private fun <T> SettingsDropdownRow(
    title: String,
    valueLabel: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 20.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 16.sp, color = WarmIvory)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(valueLabel, fontSize = 14.sp, color = MutedSilver)
                Icon(
                    imageVector = Icons.Rounded.UnfoldMore,
                    contentDescription = null,
                    tint = MutedSilver,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color(0xFF28282B))
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionLabel(option),
                                color = WarmIvory,
                                fontSize = 15.sp
                            )
                            if (option == selected) {
                                Spacer(Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = WarmIvory,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}
