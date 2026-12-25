package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CardRarity
import com.example.model.PackOpeningResult
import com.example.model.StrikerCard
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class OpeningStage {
    TEAR_PACK,
    CARD_STACK,
    SUMMARY_GRID
}

@Composable
fun PackOpeningOverlay(
    opening: PackOpeningResult,
    ownedInPackCount: Int,
    totalInPackCount: Int,
    onDismiss: () -> Unit,
    onDraftCard: (String) -> Unit
) {
    var stage by remember(opening) { mutableStateOf(OpeningStage.TEAR_PACK) }
    var inspectCard by remember { mutableStateOf<StrikerCard?>(null) }

    Dialog(
        onDismissRequest = {
            if (stage == OpeningStage.SUMMARY_GRID) onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = stage == OpeningStage.SUMMARY_GRID,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            opening.pack.accentColor.copy(alpha = 0.24f),
                            MidnightTurf,
                            ObsidianPitch
                        )
                    )
                )
                .testTag("pack_reveal_dialog")
        ) {
            AnimatedContent(
                targetState = stage,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(180))
                },
                label = "pack_opening_stage"
            ) { currentStage ->
                when (currentStage) {
                    OpeningStage.TEAR_PACK -> {
                        TearPackStage(
                            opening = opening,
                            ownedInPackCount = ownedInPackCount,
                            totalInPackCount = totalInPackCount,
                            onPackTorn = { stage = OpeningStage.CARD_STACK },
                            onSkipToSummary = { stage = OpeningStage.SUMMARY_GRID }
                        )
                    }
                    OpeningStage.CARD_STACK -> {
                        CardStackRevealStage(
                            opening = opening,
                            onInspect3D = { inspectCard = it },
                            onCompleteAll = { stage = OpeningStage.SUMMARY_GRID },
                            onSkipToSummary = { stage = OpeningStage.SUMMARY_GRID }
                        )
                    }
                    OpeningStage.SUMMARY_GRID -> {
                        SummaryGridStage(
                            opening = opening,
                            onInspect3D = { inspectCard = it },
                            onDismiss = onDismiss
                        )
                    }
                }
            }
        }
    }

    val cardToInspect = inspectCard
    if (cardToInspect != null) {
        Card3DInspectDialog(
            card = cardToInspect,
            actionLabel = "DRAFT TO SQUAD",
            onActionClick = { onDraftCard(cardToInspect.id) },
            onDismiss = { inspectCard = null }
        )
    }
}

@Composable
private fun TearPackStage(
    opening: PackOpeningResult,
    ownedInPackCount: Int,
    totalInPackCount: Int,
    onPackTorn: () -> Unit,
    onSkipToSummary: () -> Unit
) {
    var tearProgress by remember { mutableFloatStateOf(0f) }
    var isBursting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val animatedTear by animateFloatAsState(
        targetValue = if (isBursting) 1f else tearProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "animated_tear"
    )
    val packScale by animateFloatAsState(
        targetValue = if (isBursting) 1.12f else 1f - (tearProgress * 0.03f),
        animationSpec = spring(dampingRatio = 0.6f),
        label = "pack_scale"
    )
    val packAlpha by animateFloatAsState(
        targetValue = if (isBursting) 0f else 1f,
        animationSpec = tween(260),
        label = "pack_alpha"
    )

    fun triggerOpen() {
        if (isBursting) return
        isBursting = true
        scope.launch {
            delay(280)
            onPackTorn()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ElevatedSlate.copy(alpha = 0.9f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, opening.pack.accentColor.copy(alpha = 0.7f))
            ) {
                Text(
                    text = buildString {
                        if (opening.usedFreeCharge) append("FREE 12H PACK • ")
                        else if (opening.isRandomPackDraw) append("MYSTERY ROLL • ")
                        else append("BOOSTER • ")
                        append("PACK #${opening.pack.packNumber.toString().padStart(2, '0')}")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (opening.usedFreeCharge) PitchEmerald else opening.pack.accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            OutlinedButton(
                onClick = onSkipToSummary,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, CardBorderDim),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("skip_pack_reveal_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Skip animation",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SKIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Swipe,
                    contentDescription = null,
                    tint = NeonCyanAura,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "SLIDE ACROSS SEAL TO RIP OPEN",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyanAura
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(254.dp)
                    .height(378.dp)
                    .graphicsLayer {
                        scaleX = packScale
                        scaleY = packScale
                        alpha = packAlpha
                        rotationZ = (animatedTear - 0.5f) * 2.5f
                    }
                    .pointerInput(Unit) {
                        var dragAccum = 0f
                        val thresholdPx = size.width * 0.55f
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onDragEnd = {
                                if (tearProgress >= 0.65f) {
                                    triggerOpen()
                                } else {
                                    tearProgress = 0f
                                }
                            },
                            onDragCancel = { tearProgress = 0f }
                        ) { _, dragAmount ->
                            dragAccum += abs(dragAmount)
                            tearProgress = (dragAccum / thresholdPx).coerceIn(0f, 1f)
                            if (tearProgress >= 0.88f) {
                                triggerOpen()
                            }
                        }
                    }
                    .testTag("tear_pack_pouch")
            ) {
                BoosterPackPouch(
                    pack = opening.pack,
                    ownedCount = ownedInPackCount,
                    totalInPack = totalInPackCount,
                    tearProgress = animatedTear,
                    showTearLine = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Button(
            onClick = { triggerOpen() },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCobalt,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("tap_open_pack_button")
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TAP TO RIP OPEN (${opening.pulls.size} CARDS)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun CardStackRevealStage(
    opening: PackOpeningResult,
    onInspect3D: (StrikerCard) -> Unit,
    onCompleteAll: () -> Unit,
    onSkipToSummary: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentPull = opening.pulls[currentIndex]
    val nextPull = opening.pulls.getOrNull(currentIndex + 1)

    val swipeOffsetX = remember { Animatable(0f) }
    val cardPopScale = remember { Animatable(0.86f) }
    val cardPopTiltY = remember { Animatable(-24f) }
    val scope = rememberCoroutineScope()
    var isAdvancing by remember { mutableStateOf(false) }

    LaunchedEffect(currentIndex) {
        swipeOffsetX.snapTo(0f)
        cardPopScale.snapTo(0.86f)
        cardPopTiltY.snapTo(-24f)
        launch {
            cardPopScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            cardPopTiltY.animateTo(
                targetValue = 6f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    fun advanceCard(direction: Float = -1f) {
        if (isAdvancing) return
        isAdvancing = true
        scope.launch {
            swipeOffsetX.animateTo(
                targetValue = direction * 900f,
                animationSpec = tween(durationMillis = 190)
            )
            if (currentIndex + 1 < opening.pulls.size) {
                currentIndex += 1
            } else {
                onCompleteAll()
            }
            isAdvancing = false
        }
    }

    val remaining = opening.pulls.size - currentIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Stack Counter + 3D Inspect + Skip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "CARD ${currentIndex + 1} / ${opening.pulls.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyanAura,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onInspect3D(currentPull.card) },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("inspect_reveal_3d_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flip,
                        contentDescription = "Inspect card in 3D",
                        tint = NeonCyanAura,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3D",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyanAura
                    )
                }

                OutlinedButton(
                    onClick = onSkipToSummary,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, CardBorderDim),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("skip_pack_reveal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Skip to all 10 cards",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ALL 10",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Center Stacked Deck
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pull Status Banner
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (currentPull.isDuplicate) ElevatedSlate else PitchEmerald.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (currentPull.isDuplicate) CardBorderDim else PitchEmerald
                    )
                ) {
                    Text(
                        text = if (currentPull.isDuplicate) "DUPLICATE" else "NEW UNLOCK!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (currentPull.isDuplicate) TextSecondary else PitchEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = currentPull.card.rarity.badgeColor.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, currentPull.card.rarity.badgeColor.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = currentPull.card.rarity.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = currentPull.card.rarity.badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(268.dp)
                    .height(338.dp)
            ) {
                // Visual stack depth behind the active card (with Pocket-style rarity edge glow if next card is high tier)
                val stackLayers = (remaining - 1).coerceIn(0, 3)
                for (layer in stackLayers downTo 1) {
                    val isImmediateNextHigh = layer == 1 && nextPull != null &&
                        (nextPull.card.rarity == CardRarity.APEX_99 || nextPull.card.rarity == CardRarity.WORLD_CLASS || nextPull.card.rarity == CardRarity.GENIUS)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedSlate,
                        border = BorderStroke(
                            width = if (isImmediateNextHigh) 2.dp else 1.dp,
                            color = if (isImmediateNextHigh) nextPull!!.card.rarity.badgeColor else CardBorderDim
                        ),
                        modifier = Modifier
                            .width(234.dp)
                            .height(318.dp)
                            .offset(x = (layer * 6).dp, y = (layer * 5).dp)
                            .alpha(0.85f - layer * 0.15f)
                    ) {}
                }

                // Active Top Card (3D perspective entrance + tilt on swipe)
                val liveTiltY = cardPopTiltY.value + (swipeOffsetX.value / 15f).coerceIn(-22f, 22f)
                HoloStrikerCardFrame(
                    card = currentPull.card,
                    isSelected = currentPull.card.rarity == CardRarity.APEX_99 ||
                        currentPull.card.rarity == CardRarity.GENIUS ||
                        currentPull.card.rarity == CardRarity.WORLD_CLASS,
                    tiltX = -6f,
                    tiltY = liveTiltY,
                    depthDp = if (currentPull.card.rarity == CardRarity.APEX_99) 7.dp else 6.dp,
                    onClick = { advanceCard(-1f) },
                    modifier = Modifier
                        .width(234.dp)
                        .height(318.dp)
                        .offset { IntOffset(swipeOffsetX.value.roundToInt(), 0) }
                        .graphicsLayer {
                            scaleX = cardPopScale.value
                            scaleY = cardPopScale.value
                            rotationZ = (swipeOffsetX.value / 35f).coerceIn(-16f, 16f)
                            cameraDistance = 14f * density
                        }
                        .pointerInput(currentIndex) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (abs(swipeOffsetX.value) > 120f) {
                                        advanceCard(if (swipeOffsetX.value >= 0f) 1f else -1f)
                                    } else {
                                        scope.launch {
                                            swipeOffsetX.animateTo(0f, spring())
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { swipeOffsetX.animateTo(0f, spring()) }
                                }
                            ) { _, dragAmount ->
                                scope.launch {
                                    swipeOffsetX.snapTo(swipeOffsetX.value + dragAmount)
                                }
                            }
                        }
                        .testTag("revealed_stack_card")
                )
            }

            // Weapon & Title Lore
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "#${currentPull.card.jerseyNumber} ${currentPull.card.name} — ${currentPull.card.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${currentPull.card.weaponName}: ${currentPull.card.weaponDesc}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Next Card CTA
        Button(
            onClick = { advanceCard(-1f) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCobalt,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("next_revealed_card_button")
        ) {
            Text(
                text = if (currentIndex + 1 < opening.pulls.size) {
                    "SWIPE OR TAP FOR NEXT CARD (${remaining - 1} LEFT)"
                } else {
                    "VIEW ALL 10 CARDS"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SummaryGridStage(
    opening: PackOpeningResult,
    onInspect3D: (StrikerCard) -> Unit,
    onDismiss: () -> Unit
) {
    val newCount = opening.pulls.count { !it.isDuplicate }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (opening.isRandomPackDraw) {
                    "RANDOM PACK • ${opening.pack.name.uppercase()}"
                } else {
                    "${opening.pack.name.uppercase()} RESULTS"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = NeonCyanAura,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${opening.pulls.size} Cards Pulled • $newCount New" +
                    if (opening.usedFreeCharge) " • Free 12h Pack" else " • ${opening.paidCostEp} EP",
                style = MaterialTheme.typography.bodyMedium,
                color = if (opening.usedFreeCharge) PitchEmerald else EgoGold
            )
            Text(
                text = "Tap any 3D card to inspect 360° & draft into your 8-Card Squad.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        // Responsive Grid of all 10 cards (2 columns on compact phones, 3-5 on wider screens)
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val cols = when {
                maxWidth >= 700.dp -> 5
                maxWidth >= 480.dp -> 3
                else -> 2
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(opening.pulls, key = { idx, pull -> "${pull.card.id}_$idx" }) { index, pull ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Surface(
                                color = if (pull.isDuplicate) ElevatedSlate else PitchEmerald.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (pull.isDuplicate) "DUPE" else "NEW!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pull.isDuplicate) TextMuted else PitchEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        HoloStrikerCardFrame(
                            card = pull.card,
                            isSelected = !pull.isDuplicate,
                            tiltX = -5f,
                            tiltY = if (index % 2 == 0) 4f else -4f,
                            depthDp = 4.dp,
                            onClick = { onInspect3D(pull.card) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(188.dp)
                        )

                        Text(
                            text = pull.card.rarity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = pull.card.rarity.badgeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Button(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCobalt,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("collect_pack_button")
        ) {
            Text(
                text = "COLLECT & CONTINUE",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
