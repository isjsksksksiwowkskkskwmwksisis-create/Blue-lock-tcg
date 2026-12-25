package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BlueLockCatalog
import com.example.model.CardPack
import com.example.model.StrikerCard
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RemainingCollectionCardsDialog(
    activePack: CardPack,
    unlockedSet: Set<String>,
    onDismiss: () -> Unit
) {
    var showAllPacks by remember { mutableStateOf(false) }
    var inspectCard by remember { mutableStateOf<StrikerCard?>(null) }

    val activePackMissing = remember(activePack.id, unlockedSet) {
        BlueLockCatalog.getCardsForPack(activePack.id)
            .filter { it.id !in unlockedSet }
            .sortedByDescending { it.ovr }
    }
    val allVaultMissing = remember(unlockedSet) {
        BlueLockCatalog.allCards
            .filter { it.id !in unlockedSet }
            .sortedByDescending { it.ovr }
    }

    val displayedCards = if (showAllPacks) allVaultMissing else activePackMissing

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.5.dp, NeonCyanAura.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("cards_left_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CARDS LEFT TO COLLECT",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = if (showAllPacks) {
                                "${allVaultMissing.size} of ${BlueLockCatalog.allCards.size} total cards missing"
                            } else {
                                "${activePackMissing.size} missing in ${activePack.name}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showAllPacks) NeonCyanAura else activePack.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_cards_left_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close cards left",
                            tint = TextSecondary
                        )
                    }
                }

                // Scope Toggle Chips: This Pack vs All Packs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showAllPacks,
                        onClick = { showAllPacks = false },
                        label = { Text("THIS PACK (${activePackMissing.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activePack.accentColor.copy(alpha = 0.24f),
                            selectedLabelColor = activePack.accentColor
                        ),
                        modifier = Modifier.testTag("cards_left_pack_tab")
                    )
                    FilterChip(
                        selected = showAllPacks,
                        onClick = { showAllPacks = true },
                        label = { Text("ALL VAULT (${allVaultMissing.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyanAura.copy(alpha = 0.22f),
                            selectedLabelColor = NeonCyanAura
                        ),
                        modifier = Modifier.testTag("cards_left_all_tab")
                    )
                }

                if (displayedCards.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianPitch.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = if (showAllPacks) {
                                    "COMPLETE ARCHIVE!\nYou collected all ${BlueLockCatalog.allCards.size} strikers!"
                                } else {
                                    "PACK COMPLETE!\nYou already own all 50 cards in ${activePack.name}!"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = PitchEmerald,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayedCards, key = { it.id }) { card ->
                            val cardTheme = CardThemeResolver.forCard(card)
                            val artRes = CardArtResolver.artworkForCard(card)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cardTheme.baseTint.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, cardTheme.primaryColor.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inspectCard = card }
                                    .testTag("missing_card_${card.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(56.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .border(1.2.dp, card.rarity.badgeColor, RoundedCornerShape(7.dp))
                                    ) {
                                        CardArtworkImage(
                                            resId = artRes,
                                            contentDescription = "${card.name} card art",
                                            tintFallback = cardTheme.baseTint,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "${card.ovr}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black
                                            ),
                                            color = EgoGold,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 2.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "#${card.jerseyNumber} ${card.name} • ${card.title}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${cardTheme.badgeTag} • ${card.rarity.label} • ${card.playstyle.shortCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = card.rarity.badgeColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "OVR ${card.ovr}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = EgoGold
                                        )
                                        Text(
                                            text = "TAP 3D",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = NeonCyanAura
                                        )
                                    }
                                }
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
                        .height(48.dp)
                ) {
                    Text("CLOSE")
                }
            }
        }
    }

    val previewCard = inspectCard
    if (previewCard != null) {
        Card3DInspectDialog(
            card = previewCard,
            onDismiss = { inspectCard = null }
        )
    }
}

@Composable
fun RemainingBattleDeckDialog(
    deckCards: List<StrikerCard>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ElevatedSlate,
            border = BorderStroke(1.5.dp, NeonCyanAura.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("battle_deck_left_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            tint = NeonCyanAura,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "CARDS LEFT IN DECK",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${deckCards.size} striker${if (deckCards.size == 1) "" else "s"} remaining to draw",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyanAura
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_battle_deck_left_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close deck preview",
                            tint = TextSecondary
                        )
                    }
                }

                if (deckCards.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianPitch.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, CardBorderDim),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "No cards left in your draw deck.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    ) {
                        itemsIndexed(deckCards, key = { idx, c -> "${c.id}_$idx" }) { idx, card ->
                            StrikerCardCompact(
                                card = card,
                                tiltX = -4f,
                                tiltY = if (idx % 2 == 0) 4f else -4f,
                                depthDp = 3.5.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(164.dp)
                            )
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
                        .height(48.dp)
                ) {
                    Text("BACK TO MATCH")
                }
            }
        }
    }
}

@Composable
fun PackContentsDialog(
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
                        text = "Offering Rates Pool • ${packCards.size} Strikers",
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
                        val cardTheme = CardThemeResolver.forCard(card)
                        val artRes = CardArtResolver.artworkForCard(card)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cardTheme.baseTint.copy(alpha = 0.9f),
                            border = BorderStroke(
                                1.dp,
                                if (owned) PitchEmerald.copy(alpha = 0.72f) else cardTheme.primaryColor.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(38.dp)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(1.dp, card.rarity.badgeColor, RoundedCornerShape(6.dp))
                                ) {
                                    CardArtworkImage(
                                        resId = artRes,
                                        contentDescription = "${card.name} offering art",
                                        tintFallback = cardTheme.baseTint,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${card.jerseyNumber} ${card.name} • ${card.title}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${card.rarity.label} • ${card.playstyle.shortCode} • ${card.weaponName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = card.rarity.badgeColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (owned) "OWNED\n${card.ovr}" else "OVR\n${card.ovr}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (owned) PitchEmerald else EgoGold,
                                    textAlign = TextAlign.End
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
                        .height(48.dp)
                ) {
                    Text("CLOSE")
                }
            }
        }
    }
}
