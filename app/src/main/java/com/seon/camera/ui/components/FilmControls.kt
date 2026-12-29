package com.seon.camera.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.seon.camera.core.model.FilmRecipe
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.ui.theme.BlushSeoul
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

/**
 * Color-block retro film profile card with geometric stepped ribbon stripes
 * and bold ISO typography. Contains plain descriptive text only — no logos or artwork.
 */
@Composable
fun FilmProfileCard(
    recipe: FilmRecipe,
    selected: Boolean,
    isFavorite: Boolean = false,
    cardWidth: Dp = 86.dp,
    cardHeight: Dp = 108.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(recipe.swatchPrimaryHex)
    val inkColor = Color(recipe.cardTextHex)
    val stripeColor = Color(recipe.stripeAccentHex)
    val borderColor = when {
        selected -> WarmIvory
        isFavorite -> BlushSeoul.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    Box(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
    ) {
        // Pure vector stepped diagonal racing stripe across the middle of the card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val leftY = h * 0.62f
            val rightY = h * 0.45f
            val bend1 = w * 0.24f
            val bend2 = w * 0.56f

            fun drawSteppedBand(yOffset: Float, strokeWidth: Float, color: Color) {
                val p = Path().apply {
                    moveTo(-4f, leftY + yOffset)
                    lineTo(bend1, leftY + yOffset)
                    lineTo(bend2, rightY + yOffset)
                    lineTo(w + 4f, rightY + yOffset)
                }
                drawPath(p, color = color, style = Stroke(width = strokeWidth))
            }

            // 3 crisp parallel bands: dark charcoal shadow, warm ivory divider, accent stripe
            drawSteppedBand(yOffset = -5.dp.toPx(), strokeWidth = 3.dp.toPx(), color = Color(0xCC121214))
            drawSteppedBand(yOffset = 0f, strokeWidth = 5.5.dp.toPx(), color = Color(0xFFF6F2EA))
            drawSteppedBand(yOffset = 5.5.dp.toPx(), strokeWidth = 4.5.dp.toPx(), color = stripeColor)
        }

        // Top typography: Display Name + subtle monospace process spec
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = recipe.name,
                    fontSize = 10.5.sp,
                    lineHeight = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isFavorite) {
                    Box(
                        modifier = Modifier
                            .padding(start = 2.dp, top = 2.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(BlushSeoul)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (!recipe.params.lutId.isNullOrBlank()) "3D · CUBE" else recipe.processCode,
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp,
                lineHeight = 8.sp,
                letterSpacing = 0.2.sp,
                color = inkColor.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = recipe.processing.substringBefore("→").trim().uppercase().take(12),
                fontFamily = FontFamily.Monospace,
                fontSize = 6.2.sp,
                lineHeight = 7.5.sp,
                color = inkColor.copy(alpha = 0.62f),
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }

        // Custom recipe / 3D LUT marker badge
        if (!recipe.isBuiltIn) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 7.dp, bottom = 7.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (!recipe.params.lutId.isNullOrBlank()) "LUT" else "USR",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (!recipe.params.lutId.isNullOrBlank()) MintCcd else FilmAmber
                )
            }
        } else if (recipe.defaultFrame != PolaroidFrameStyle.NONE) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 7.dp, bottom = 9.dp)
                    .size(11.dp)
            ) {
                drawRect(color = inkColor.copy(alpha = 0.65f), style = Stroke(width = 1.3f))
                drawLine(
                    color = inkColor.copy(alpha = 0.65f),
                    start = Offset(0f, size.height * 0.76f),
                    end = Offset(size.width, size.height * 0.76f),
                    strokeWidth = 2.0f
                )
            }
        }

        // Bottom-right oversized bold ISO rating
        Text(
            text = recipe.displayIsoNumber,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (recipe.displayIsoNumber.length >= 3) 20.sp else 22.sp,
            letterSpacing = (-0.8).sp,
            color = inkColor,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 4.dp)
        )
    }
}

/**
 * Dashed "+ NEW" slot at the beginning of the film profile tray.
 */
@Composable
fun NewRecipeDashedCard(
    onClick: () -> Unit,
    cardWidth: Dp = 68.dp,
    cardHeight: Dp = 94.dp
) {
    Box(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF141416))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color(0xFF3E3E44),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Add, contentDescription = "Manage or create recipe", tint = MutedSilver, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(3.dp))
            Text(
                text = "NEW",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                letterSpacing = 0.8.sp,
                color = MutedSilver
            )
        }
    }
}

/**
 * Centered film profile display badge matching the clean viewfinder format:
 *   Portra 400     (warm peach italic serif)
 *    ISO 400       (crisp white uppercase label)
 */
@Composable
fun FilmProfileCenterBadge(
    recipe: FilmRecipe,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = recipe.name,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = Color(0xFFE09F70),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = recipe.displayIsoLabel,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            letterSpacing = 1.0.sp,
            color = WarmIvory,
            maxLines = 1
        )
    }
}

/**
 * Swipeable 35mm film canister selector replacing plain film name text.
 * Features pure-Compose cylindrical cartridges (plain descriptive labels, no logos),
 * a 200 ms load/elevation transition, amber active indicator dot, monospace ISO readout,
 * and haptic feedback on snap/selection.
 */
@Composable
fun FilmCanisterSelector(
    recipes: List<FilmRecipe>,
    activeRecipeId: String,
    hapticsEnabled: Boolean,
    onSelect: (FilmRecipe) -> Unit,
    onInfoClick: (FilmRecipe) -> Unit,
    modifier: Modifier = Modifier
) {
    if (recipes.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val activeIdx = remember(recipes, activeRecipeId) {
        recipes.indexOfFirst { it.id == activeRecipeId }.coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = activeIdx)
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState)

    // Scroll smoothly when active recipe changes externally (e.g. swipe viewfinder or filter bar)
    LaunchedEffect(activeIdx) {
        if (listState.firstVisibleItemIndex != activeIdx && !listState.isScrollInProgress) {
            listState.animateScrollToItem(activeIdx)
        }
    }

    // Track the canister centered in the viewport and snap-load it after scroll settles
    val centeredIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2) - center) }?.index ?: activeIdx
        }
    }
    LaunchedEffect(listState.isScrollInProgress, centeredIndex) {
        if (!listState.isScrollInProgress) {
            val target = recipes.getOrNull(centeredIndex)
            if (target != null && target.id != activeRecipeId) {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelect(target)
            }
        }
    }

    val activeRecipe = recipes.getOrNull(activeIdx) ?: recipes.first()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val itemSlotWidth = 68.dp
            val sidePadding = ((maxWidth - itemSlotWidth) / 2f).coerceAtLeast(16.dp)
            LazyRow(
                state = listState,
                flingBehavior = snapFling,
                contentPadding = PaddingValues(horizontal = sidePadding),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                itemsIndexed(recipes, key = { _, r -> r.id }) { idx, recipe ->
                    val isSelected = idx == activeIdx
                    FilmCanisterItem(
                        recipe = recipe,
                        selected = isSelected,
                        onClick = {
                            if (isSelected) {
                                onInfoClick(recipe)
                            } else {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(recipe)
                                scope.launch { listState.animateScrollToItem(idx) }
                            }
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(FilmAmber)
        )
        Spacer(Modifier.height(3.dp))
        AnimatedContent(
            targetState = activeRecipe,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "canisterReadout"
        ) { rec ->
            Text(
                text = "${rec.displayIsoLabel} · ${rec.processCode}",
                style = TabularStyle.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onInfoClick(rec) }
            )
        }
    }
}

@Composable
private fun FilmCanisterItem(
    recipe: FilmRecipe,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.0f else 0.78f,
        animationSpec = tween(durationMillis = 200),
        label = "canisterScale"
    )
    val lift by animateDpAsState(
        targetValue = if (selected) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "canisterLift"
    )
    val alpha by animateFloatAsState(
        targetValue = if (selected) 1.0f else 0.56f,
        animationSpec = tween(durationMillis = 200),
        label = "canisterAlpha"
    )

    val primary = Color(recipe.swatchPrimaryHex)
    val secondary = Color(recipe.swatchSecondaryHex)
    val labelInk = Color(recipe.cardTextHex)

    Box(
        modifier = Modifier
            .width(68.dp)
            .height(88.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(bottom = lift)
                .scale(scale)
                .alpha(alpha)
        ) {
            // Top film spool nub
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(7.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1E1E22), Color(0xFF4A4A50), Color(0xFF1A1A1D))
                        )
                    )
            )
            // Top metal crimp cap
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF232327), Color(0xFF56565D), Color(0xFF1F1F23))
                        )
                    )
            )
            // Matte cylindrical canister body with plain descriptive label
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .height(58.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                primary.copy(alpha = 0.85f),
                                primary,
                                secondary
                            )
                        )
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) FilmAmber else Color.Transparent,
                        shape = RoundedCornerShape(1.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Subtle color-block upper band
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(secondary.copy(alpha = 0.55f))
                )
                // Plain descriptive film name rotated vertically on the cartridge
                Text(
                    text = recipe.name.take(12),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                    color = labelInk,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .rotate(-90f)
                        .width(52.dp)
                )
            }
            // Bottom metal rim cap
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1F1F23), Color(0xFF4F4F56), Color(0xFF1B1B1F))
                        )
                    )
            )
        }
    }
}

/**
 * Horizontal retro film profile card tray (with optional "+ NEW" card and header metadata).
 */
@Composable
fun RecipeStrip(
    recipes: List<FilmRecipe>,
    activeRecipeId: String,
    onSelect: (FilmRecipe) -> Unit,
    favoriteRecipeIds: Set<String> = emptySet(),
    onAddNewClick: (() -> Unit)? = null,
    showHeader: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeRecipe = recipes.find { it.id == activeRecipeId }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FILM PROFILES · ${recipes.size}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.1.sp,
                    color = MutedSilver
                )
                activeRecipe?.let {
                    Text(
                        text = it.processing.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        letterSpacing = 0.7.sp,
                        color = Color(0xFFE09F70),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Bottom,
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            if (onAddNewClick != null) {
                item(key = "_add_new") {
                    NewRecipeDashedCard(onClick = onAddNewClick)
                }
            }
            items(recipes, key = { it.id }) { recipe ->
                val selected = recipe.id == activeRecipeId
                val w by animateDpAsState(if (selected) 88.dp else 72.dp, tween(160), label = "cardW")
                val h by animateDpAsState(if (selected) 110.dp else 92.dp, tween(160), label = "cardH")
                FilmProfileCard(
                    recipe = recipe,
                    selected = selected,
                    isFavorite = recipe.id in favoriteRecipeIds,
                    cardWidth = w,
                    cardHeight = h,
                    onClick = { onSelect(recipe) }
                )
            }
        }
    }
}

/**
 * Compact dark-card ticked slider matching the bottom drawer control styling.
 */
@Composable
fun FilmSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF151518))
            .border(1.dp, HairlineDark, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSilver
            )
            Text(
                text = displayValue,
                style = TabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = WarmIvory
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = FilmAmber,
                activeTrackColor = Color(0xFFE07A48),
                inactiveTrackColor = Color(0xFF333338)
            ),
            modifier = Modifier.height(26.dp)
        )
    }
}

@Composable
fun SeonChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = FilmAmber,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accentColor.copy(alpha = 0.22f) else SurfaceElevated.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = if (selected) accentColor else HairlineDark,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = if (selected) accentColor else WarmIvory.copy(alpha = 0.86f),
            maxLines = 1
        )
    }
}

/**
 * Clean segmented pill selector used in Settings (Engine, Colour space, Volume shutter key).
 */
@Composable
fun <T> SegmentedPillControl(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF101012))
            .border(1.dp, HairlineDark, RoundedCornerShape(50))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { item ->
            val active = item == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) Color(0xFF7CA4B8) else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(item),
                    fontSize = 12.5.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) Color(0xFF0E1418) else MutedSilver,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Dialog displaying full structured film profile metadata + trademark disclaimer.
 */
@Composable
fun FilmProfileInfoDialog(
    recipe: FilmRecipe,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilmProfileCard(
                    recipe = recipe,
                    selected = false,
                    cardWidth = 54.dp,
                    cardHeight = 68.dp,
                    onClick = {}
                )
                Column {
                    Text(
                        text = recipe.name,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 20.sp,
                        color = Color(0xFFE09F70)
                    )
                    Text(
                        text = recipe.displayIsoLabel,
                        style = TabularStyle.copy(fontSize = 12.sp),
                        color = WarmIvory
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileSpecRow("Display Name", recipe.name)
                ProfileSpecRow("Full Film Name", recipe.displayFullName)
                ProfileSpecRow("Processing", recipe.processing)
                ProfileSpecRow("Process Code", recipe.processCode)
                ProfileSpecRow("Category", recipe.category)
                Spacer(Modifier.height(4.dp))
                Text(recipe.description, fontSize = 12.sp, color = MutedSilver)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Film and paper names are plain descriptive labels. Their trademarks belong to their respective owners. No logos or packaging artwork are used.",
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = DimSlate
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = FilmAmber)
            }
        }
    )
}

@Composable
private fun ProfileSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 11.5.sp, color = MutedSilver)
        Spacer(Modifier.width(12.dp))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = WarmIvory)
    }
}

@Composable
fun FrameStyleSelector(
    selectedStyle: PolaroidFrameStyle,
    onSelect: (PolaroidFrameStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(PolaroidFrameStyle.entries) { style ->
            val selected = style == selectedStyle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(style) }
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 46.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(style.bgHex))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) FilmAmber else DimSlate.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(5.dp)
                        ),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (style != PolaroidFrameStyle.NONE) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp, start = 4.dp, end = 4.dp)
                                .fillMaxWidth()
                                .height(29.dp)
                                .background(Obsidian.copy(alpha = 0.55f))
                        )
                    } else {
                        Box(modifier = Modifier.align(Alignment.Center)) {
                            Text("OFF", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = MutedSilver)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (selected) FilmAmber else MutedSilver
                )
            }
        }
    }
}
