package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BlueLockCatalog
import com.example.model.CardPack
import com.example.model.PackOpeningResult
import com.example.model.PlayerProfile
import com.example.ui.components.StrikerCardCompact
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

@Composable
fun PacksScreen(
    profile: PlayerProfile,
    isOpeningPack: Boolean,
    isClaimingEgo: Boolean,
    lastPackOpening: PackOpeningResult?,
    onClaimEgoPoints: () -> Unit,
    onOpenRandomPack: () -> Unit,
    onOpenPack: (CardPack) -> Unit,
    onDismissPackOpening: () -> Unit,
    onDraftPulledCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewPack by remember { mutableStateOf<CardPack?>(null) }
    val unlockedSet = remember(profile.unlockedCardIds) { profile.unlockedCardIds.toSet() }
    val totalCards = BlueLockCatalog.allCards.size
    val collectedCount = unlockedSet.size.coerceAtMost(totalCards)
    val collectionProgress = (collectedCount.toFloat() / totalCards.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner + Ego Points Claim
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_pitch),
                    contentDescription = "Blue Lock card vault stadium",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianPitch.copy(alpha = 0.30f),
                                    ObsidianPitch.copy(alpha = 0.78f),
                                    ObsidianPitch
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianPitch.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.7f))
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

                        Button(
                            onClick = onClaimEgoPoints,
                            enabled = !isClaimingEgo,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyanAura,
                                contentColor = ObsidianPitch
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("claim_ego_points_button")
                        ) {
                            if (isClaimingEgo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianPitch
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "CLAIM +200 EP",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "16 EGOIST PACKS",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "50 unique cards per pack • 800 total Blue Lock strikers",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "COLLECTION ARCHIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyanAura
                            )
                            Text(
                                text = "$collectedCount / $totalCards CARDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { collectionProgress },
                            color = NeonCyanAura,
                            trackColor = ElevatedSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        // Random Mystery Pack (picks 1 of 16 packs at random, draws 10 cards)
        item {
            RandomMysteryPackCard(
                canAfford = profile.egoPoints >= BlueLockCatalog.RANDOM_PACK_COST,
                isOpening = isOpeningPack,
                onOpenRandomClick = onOpenRandomPack,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("random_pack_card")
            )
        }

        // All 16 Packs
        items(BlueLockCatalog.packs, key = { it.id }) { pack ->
            val packCards = remember(pack.id) { BlueLockCatalog.getCardsForPack(pack.id) }
            val ownedInPack = remember(packCards, unlockedSet) {
                packCards.count { it.id in unlockedSet }
            }
            val canAfford = profile.egoPoints >= pack.cost

            PackItemCard(
                pack = pack,
                ownedCount = ownedInPack,
                totalInPack = packCards.size,
                canAfford = canAfford,
                isOpening = isOpeningPack,
                onOpenClick = { onOpenPack(pack) },
                onPreviewClick = { previewPack = pack },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("pack_card_${pack.id}")
            )
        }
    }

    if (lastPackOpening != null) {
        PackRevealDialog(
            opening = lastPackOpening,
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
}

@Composable
private fun RandomMysteryPackCard(
    canAfford: Boolean,
    isOpening: Boolean,
    onOpenRandomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedSlate,
        border = BorderStroke(1.5.dp, EgoGold.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianPitch.copy(alpha = 0.92f),
                            MidnightTurf,
                            EgoGold.copy(alpha = 0.16f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EgoGold.copy(alpha = 0.18f))
                        .border(1.2.dp, EgoGold, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Random Pack",
                        tint = EgoGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RANDOM PACK DRAW",
                        style = MaterialTheme.typography.titleLarge,
                        color = EgoGold
                    )
                    Text(
                        text = "Randomly rolls 1 of the 16 packs • Draws 10 striker cards",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Button(
                onClick = onOpenRandomClick,
                enabled = canAfford && !isOpening,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EgoGold,
                    contentColor = ObsidianPitch,
                    disabledContainerColor = ObsidianPitch,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("open_random_pack_button")
            ) {
                if (isOpening) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianPitch
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GET RANDOM PACK (10 CARDS) • ${BlueLockCatalog.RANDOM_PACK_COST} EP",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PackItemCard(
    pack: CardPack,
    ownedCount: Int,
    totalInPack: Int,
    canAfford: Boolean,
    isOpening: Boolean,
    onOpenClick: () -> Unit,
    onPreviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.2.dp, pack.accentColor.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(
                    id = if (pack.packNumber % 2 == 0) R.drawable.img_striker_crimson else R.drawable.img_striker_blue
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.18f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianPitch.copy(alpha = 0.94f),
                                MidnightTurf.copy(alpha = 0.86f),
                                pack.accentColor.copy(alpha = 0.14f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(pack.accentColor.copy(alpha = 0.16f))
                                .border(1.2.dp, pack.accentColor, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "#${pack.packNumber.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.titleLarge,
                                color = pack.accentColor
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = pack.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = pack.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = pack.accentColor
                            )
                        }
                    }

                    Surface(
                        color = ObsidianPitch.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CardBorderDim)
                    ) {
                        Text(
                            text = "$ownedCount/$totalInPack",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = pack.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = pack.accentColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = pack.guaranteedTierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = pack.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = pack.featuredStars,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPreviewClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CardBorderDim),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("preview_pack_${pack.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "50 CARDS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = onOpenClick,
                        enabled = canAfford && !isOpening,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCobalt,
                            contentColor = Color.White,
                            disabledContainerColor = ObsidianPitch,
                            disabledContentColor = TextMuted
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("open_pack_${pack.id}")
                    ) {
                        if (isOpening) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "OPEN PACK • ${pack.cost} EP",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackRevealDialog(
    opening: PackOpeningResult,
    onDismiss: () -> Unit,
    onDraftCard: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ElevatedSlate,
            border = BorderStroke(2.dp, opening.pack.accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("pack_reveal_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (opening.isRandomPackDraw) {
                        "RANDOM PACK: #${opening.pack.packNumber.toString().padStart(2, '0')} ${opening.pack.name.uppercase()}!"
                    } else {
                        "${opening.pack.name.uppercase()} OPENED!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyanAura
                )

                val newCount = opening.pulls.count { !it.isDuplicate }
                Text(
                    text = "${opening.pulls.size} Cards Drawn • $newCount New Strikers" +
                        if (opening.totalDupeRefundEp > 0) " • +${opening.totalDupeRefundEp} EP Dupe Bonus" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EgoGold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(opening.pulls, key = { _, pull -> pull.card.id }) { index, pull ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = if (pull.isDuplicate) EgoGold.copy(alpha = 0.2f) else PitchEmerald.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "#${index + 1}/${opening.pulls.size} " +
                                        if (pull.isDuplicate) "DUPE +${pull.refundEp} EP" else "NEW!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pull.isDuplicate) EgoGold else PitchEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            StrikerCardCompact(
                                card = pull.card,
                                isSelected = !pull.isDuplicate,
                                onClick = { onDraftCard(pull.card.id) },
                                modifier = Modifier
                                    .width(134.dp)
                                    .height(186.dp)
                            )

                            Text(
                                text = pull.card.rarity.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = pull.card.rarity.badgeColor
                            )
                        }
                    }
                }

                Text(
                    text = "Tap any pulled card to draft it straight into your 8-card Squad.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )

                Button(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCobalt,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("collect_pack_button")
                ) {
                    Text(
                        text = "COLLECT & CONTINUE",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PackContentsDialog(
    pack: CardPack,
    unlockedSet: Set<String>,
    onDismiss: () -> Unit
) {
    val packCards = remember(pack.id) {
        BlueLockCatalog.getCardsForPack(pack.id).sortedByDescending { it.ovr }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.5.dp, pack.accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = pack.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${packCards.size} Cards in Edition",
                        style = MaterialTheme.typography.labelMedium,
                        color = pack.accentColor
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(packCards, key = { it.id }) { card ->
                        val owned = card.id in unlockedSet
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianPitch.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                if (owned) PitchEmerald.copy(alpha = 0.6f) else CardBorderDim
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${card.jerseyNumber} ${card.name} • ${card.title}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${card.rarity.label} • ${card.playstyle.displayName} • ${card.weaponName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = card.rarity.badgeColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (owned) "OWNED (${card.ovr})" else "OVR ${card.ovr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (owned) PitchEmerald else TextMuted
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCobalt,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("CLOSE")
                }
            }
        }
    }
}
