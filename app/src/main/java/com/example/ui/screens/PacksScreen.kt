package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BlueLockCatalog
import com.example.model.CardPack
import com.example.model.PackOpeningResult
import com.example.model.PackStamina
import com.example.model.PlayerProfile
import com.example.ui.components.BoosterPackPouch
import com.example.ui.components.PackContentsDialog
import com.example.ui.components.PackOpeningOverlay
import com.example.ui.components.RemainingCollectionCardsDialog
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
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private enum class PackSeriesFilter(val label: String) {
    ALL("ALL (24)"),
    WORLD_CUP("WORLD CUP (3)"),
    NEL("NEL (5)"),
    ORIGINALS("BLUE LOCK (16)")
}

@Composable
fun PacksScreen(
    profile: PlayerProfile,
    packCountdownMillis: Long,
    isOpeningPack: Boolean,
    lastPackOpening: PackOpeningResult?,
    onOpenMissions: () -> Unit,
    onOpenOnlineMode: () -> Unit = {},
    onOpenRandomPack: () -> Unit,
    onOpenPack: (CardPack) -> Unit,
    onDismissPackOpening: () -> Unit,
    onDraftPulledCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewPack by remember { mutableStateOf<CardPack?>(null) }
    var showCardsLeftDialog by remember { mutableStateOf(false) }
    var selectedSeries by remember { mutableStateOf(PackSeriesFilter.ALL) }
    val packs = remember(selectedSeries) {
        when (selectedSeries) {
            PackSeriesFilter.ALL -> BlueLockCatalog.packs
            PackSeriesFilter.WORLD_CUP -> BlueLockCatalog.packs.filter { it.packNumber >= 22 }
            PackSeriesFilter.NEL -> BlueLockCatalog.packs.filter { it.packNumber in 17..21 }
            PackSeriesFilter.ORIGINALS -> BlueLockCatalog.packs.filter { it.packNumber <= 16 }
        }
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { packs.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedSeries) {
        pagerState.scrollToPage(0)
    }

    val unlockedSet = remember(profile.unlockedCardIds) { profile.unlockedCardIds.toSet() }
    val totalCards = BlueLockCatalog.allCards.size
    val collectedCount = unlockedSet.size.coerceAtMost(totalCards)
    val collectionProgress = (collectedCount.toFloat() / totalCards.coerceAtLeast(1)).coerceIn(0f, 1f)

    val safePage = pagerState.currentPage.coerceIn(0, (packs.size - 1).coerceAtLeast(0))
    val activePack = packs[safePage]
    val activePackCards = remember(activePack.id) { BlueLockCatalog.getCardsForPack(activePack.id) }
    val activeOwnedCount = remember(activePackCards, unlockedSet) {
        activePackCards.count { it.id in unlockedSet }
    }
    val freeCharges = profile.freePackCharges.coerceIn(0, PackStamina.MAX_FREE_PACKS)
    val hasFreePack = freeCharges > 0
    val canOpenActive = hasFreePack || profile.egoPoints >= activePack.cost
    val canOpenRandom = hasFreePack || profile.egoPoints >= BlueLockCatalog.RANDOM_PACK_COST

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        activePack.accentColor.copy(alpha = 0.16f),
                        ObsidianPitch,
                        MidnightTurf
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Pocket-Style Status Header
        Surface(
            color = MidnightTurf.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, CardBorderDim),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ObsidianPitch.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.75f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Ego Points",
                                tint = EgoGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${profile.egoPoints} EP",
                                style = MaterialTheme.typography.labelLarge,
                                color = EgoGold
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenOnlineMode,
                            shape = RoundedCornerShape(999.dp),
                            color = ElectricCobalt.copy(alpha = 0.28f),
                            border = BorderStroke(1.2.dp, NeonCyanAura),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("packs_header_online_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = "Open Online 1v1 PvP",
                                    tint = NeonCyanAura,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ONLINE",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NeonCyanAura
                                )
                            }
                        }

                        Button(
                            onClick = onOpenMissions,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EgoGold,
                                contentColor = ObsidianPitch
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("go_to_missions_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TaskAlt,
                                contentDescription = "Earn EP from Missions",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MISSIONS",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }

                // 12-Hour Free Pack Stamina Banner (HARD CAP: 2 Packs Max)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianPitch.copy(alpha = 0.88f),
                    border = BorderStroke(
                        1.dp,
                        if (hasFreePack) PitchEmerald.copy(alpha = 0.7f) else CardBorderDim
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("free_pack_stamina_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "Free pack timer",
                                tint = if (hasFreePack) PitchEmerald else EgoGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "FREE PACKS: $freeCharges / ${PackStamina.MAX_FREE_PACKS} MAX",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (hasFreePack) PitchEmerald else TextPrimary
                                )
                                Text(
                                    text = if (freeCharges >= PackStamina.MAX_FREE_PACKS) {
                                        "Storage FULL (Max 2 packs held)"
                                    } else {
                                        "Next free pack in ${PackStamina.formatCountdown(packCountdownMillis)} (12h)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (freeCharges >= PackStamina.MAX_FREE_PACKS) NeonCyanAura else EgoGold
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(PackStamina.MAX_FREE_PACKS) { idx ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (idx < freeCharges) PitchEmerald else ElevatedSlate,
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx < freeCharges) Color.White.copy(alpha = 0.7f) else CardBorderDim
                                    ),
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(26.dp)
                                ) {}
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BOOSTER PACK VAULT",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "$collectedCount / $totalCards CARDS",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyanAura
                        )
                    }

                    Surface(
                        onClick = { showCardsLeftDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        color = ElectricCobalt.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cards_left_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Style,
                                contentDescription = "See cards left",
                                tint = NeonCyanAura,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "CARDS LEFT (${(totalCards - collectedCount).coerceAtLeast(0)})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyanAura
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { collectionProgress },
                    color = NeonCyanAura,
                    trackColor = ObsidianPitch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Pack Series Filter Strip (All 24 / World Cup / NEL / Blue Lock Originals)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(PackSeriesFilter.entries) { series ->
                val isSelected = selectedSeries == series
                val chipAccent = when (series) {
                    PackSeriesFilter.WORLD_CUP -> EgoGold
                    PackSeriesFilter.NEL -> Color(0xFFFF6E7F)
                    PackSeriesFilter.ORIGINALS -> NeonCyanAura
                    PackSeriesFilter.ALL -> NeonCyanAura
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) chipAccent.copy(alpha = 0.24f) else ElevatedSlate,
                    border = BorderStroke(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = if (isSelected) chipAccent else CardBorderDim
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedSeries = series }
                        .testTag("pack_series_${series.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 13.dp)
                    ) {
                        Text(
                            text = series.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) chipAccent else TextSecondary
                        )
                    }
                }
            }
        }

        // Quick-Jump Pack Strip within Selected Series
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(packs, key = { _, pack -> pack.id }) { index, pack ->
                val isSelected = safePage == index
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) pack.accentColor.copy(alpha = 0.24f) else CardSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) pack.accentColor else CardBorderDim
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                        .testTag("pack_chip_${pack.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "#${pack.packNumber.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) pack.accentColor else TextMuted
                        )
                        Text(
                            text = pack.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Pokémon TCG Pocket Style 3D Booster Pack Carousel
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 72.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(344.dp)
                .testTag("booster_pack_carousel")
        ) { page ->
            val pack = packs[page]
            val packCards = remember(pack.id) { BlueLockCatalog.getCardsForPack(pack.id) }
            val ownedInPack = remember(packCards, unlockedSet) {
                packCards.count { it.id in unlockedSet }
            }
            val signedOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val pageOffset = signedOffset.absoluteValue
            val scale = lerp(1f, 0.85f, pageOffset.coerceIn(0f, 1f))
            val alpha = lerp(1f, 0.58f, pageOffset.coerceIn(0f, 1f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        rotationY = (signedOffset.coerceIn(-1f, 1f) * -22f)
                        cameraDistance = 14f * density
                        this.alpha = alpha
                    }
            ) {
                BoosterPackPouch(
                    pack = pack,
                    ownedCount = ownedInPack,
                    totalInPack = packCards.size,
                    modifier = Modifier
                        .width(228.dp)
                        .height(332.dp)
                        .clickable {
                            if (pagerState.currentPage == page && canOpenActive && !isOpeningPack) {
                                onOpenPack(pack)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(page) }
                            }
                        }
                        .testTag("pack_card_${pack.id}")
                )
            }
        }

        // Focused Pack Action Dock (Open Selected Pack + View 50 Cards + Open Random Pack)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ElevatedSlate.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, activePack.accentColor.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePack.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activePack.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { previewPack = activePack },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorderDim),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("preview_pack_${activePack.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "OFFERING (${activePackCards.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = { onOpenPack(activePack) },
                        enabled = canOpenActive && !isOpeningPack,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasFreePack) PitchEmerald else ElectricCobalt,
                            contentColor = if (hasFreePack) ObsidianPitch else Color.White,
                            disabledContainerColor = ObsidianPitch,
                            disabledContentColor = TextMuted
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_pack_${activePack.id}")
                    ) {
                        if (isOpeningPack) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasFreePack) {
                                    "FREE PACK ($freeCharges/${PackStamina.MAX_FREE_PACKS})"
                                } else {
                                    "BUY • ${activePack.cost} EP"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Random Mystery Pack CTA
                Button(
                    onClick = onOpenRandomPack,
                    enabled = canOpenRandom && !isOpeningPack,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EgoGold,
                        contentColor = ObsidianPitch,
                        disabledContainerColor = ObsidianPitch,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_random_pack_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasFreePack) {
                            "MYSTERY RANDOM PACK (USE FREE $freeCharges/${PackStamina.MAX_FREE_PACKS})"
                        } else {
                            "MYSTERY RANDOM PACK • ${BlueLockCatalog.RANDOM_PACK_COST} EP"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    if (lastPackOpening != null) {
        val openedPackCards = remember(lastPackOpening.pack.id) {
            BlueLockCatalog.getCardsForPack(lastPackOpening.pack.id)
        }
        val openedOwnedCount = remember(openedPackCards, unlockedSet) {
            openedPackCards.count { it.id in unlockedSet }
        }
        PackOpeningOverlay(
            opening = lastPackOpening,
            ownedInPackCount = openedOwnedCount,
            totalInPackCount = openedPackCards.size,
            onDismiss = onDismissPackOpening,
            onDraftCard = onDraftPulledCard
        )
    }

    val inspectPack = previewPack
    if (inspectPack != null) {
        PackContentsDialog(
            pack = inspectPack,
            unlockedSet = unlockedSet,
            onDismiss = { previewPack = null }
        )
    }

    if (showCardsLeftDialog) {
        RemainingCollectionCardsDialog(
            activePack = activePack,
            unlockedSet = unlockedSet,
            onDismiss = { showCardsLeftDialog = false }
        )
    }
}
