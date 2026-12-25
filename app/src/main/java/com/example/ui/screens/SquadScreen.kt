package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BlueLockCatalog
import com.example.model.CardRarity
import com.example.model.PlayerProfile
import com.example.model.Playstyle
import com.example.model.StrikerCard
import com.example.ui.components.Card3DInspectDialog
import com.example.ui.components.StrikerCardCompact
import com.example.ui.components.StrikerRosterCard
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
fun SquadScreen(
    profile: PlayerProfile,
    onUnlockCard: (StrikerCard) -> Unit,
    onSwapDeckSlot: (slotIndex: Int, replacementCardId: String) -> Unit,
    onDraftCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<Playstyle?>(null) }
    var selectedPackId by remember { mutableStateOf<String?>(null) }
    var ownedOnly by remember { mutableStateOf(false) }
    var missingOnly by remember { mutableStateOf(false) }
    var apex99Only by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSlotIndex by remember { mutableStateOf<Int?>(null) }
    var inspectCard by remember { mutableStateOf<StrikerCard?>(null) }

    val unlockedSet = remember(profile.unlockedCardIds) { profile.unlockedCardIds.toSet() }
    val activeDeckSet = remember(profile.activeDeckIds) { profile.activeDeckIds.toSet() }
    val activeDeckCards = remember(profile.activeDeckIds) {
        profile.activeDeckIds.map { BlueLockCatalog.getCard(it) }
    }
    val apexCount = remember { BlueLockCatalog.allCards.count { it.rarity == CardRarity.APEX_99 } }

    val filteredRoster = remember(selectedFilter, selectedPackId, ownedOnly, missingOnly, apex99Only, searchQuery, unlockedSet) {
        val q = searchQuery.trim().lowercase()
        BlueLockCatalog.allCards.filter { card ->
            (selectedFilter == null || card.playstyle == selectedFilter) &&
                (selectedPackId == null || card.packId == selectedPackId) &&
                (!ownedOnly || card.id in unlockedSet) &&
                (!missingOnly || card.id !in unlockedSet) &&
                (!apex99Only || card.rarity == CardRarity.APEX_99) &&
                (q.isEmpty() ||
                    card.name.lowercase().contains(q) ||
                    card.title.lowercase().contains(q) ||
                    card.weaponName.lowercase().contains(q) ||
                    card.edition.lowercase().contains(q))
        }.sortedWith(
            compareByDescending<StrikerCard> { it.id in unlockedSet }
                .thenByDescending { it.ovr }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SQUAD & ${BlueLockCatalog.allCards.size}-CARD ARCHIVE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${unlockedSet.size} / ${BlueLockCatalog.allCards.size} Strikers • $apexCount APEX 99 Cards",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Ego Points",
                            tint = EgoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile.egoPoints} EP",
                            style = MaterialTheme.typography.labelLarge,
                            color = EgoGold
                        )
                    }
                }
            }
        }

        // Active 8-Card Deck Slots
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate.copy(alpha = 0.7f),
                border = BorderStroke(
                    1.dp,
                    if (selectedSlotIndex != null) NeonCyanAura else CardBorderDim
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = NeonCyanAura,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedSlotIndex != null) {
                                    "SLOT #${selectedSlotIndex!! + 1} SELECTED — TAP ROSTER CARD TO SWAP"
                                } else {
                                    "ACTIVE 8-CARD DECK (TAP SLOT TO SWAP)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedSlotIndex != null) NeonCyanAura else TextPrimary
                            )
                        }
                        if (selectedSlotIndex != null) {
                            Text(
                                text = "CANCEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = EgoGold,
                                modifier = Modifier
                                    .clickable { selectedSlotIndex = null }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(activeDeckCards) { index, card ->
                            StrikerCardCompact(
                                card = card,
                                isSelected = selectedSlotIndex == index,
                                onClick = {
                                    selectedSlotIndex = if (selectedSlotIndex == index) null else index
                                },
                                modifier = Modifier
                                    .width(114.dp)
                                    .height(156.dp)
                                    .testTag("deck_slot_$index")
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${BlueLockCatalog.allCards.size} strikers, weapons, or packs...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search strikers",
                        tint = NeonCyanAura
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = TextMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyanAura,
                    unfocusedBorderColor = CardBorderDim,
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("squad_search_input")
            )
        }

        // Playstyle + Owned Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = apex99Only,
                        onClick = { apex99Only = !apex99Only },
                        label = { Text("APEX 99 ($apexCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = EgoGold.copy(alpha = 0.12f),
                            labelColor = EgoGold,
                            selectedContainerColor = EgoGold.copy(alpha = 0.34f),
                            selectedLabelColor = EgoGold
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = apex99Only,
                            borderColor = EgoGold.copy(alpha = 0.65f),
                            selectedBorderColor = EgoGold
                        ),
                        modifier = Modifier.testTag("squad_apex99_filter_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = ownedOnly,
                        onClick = {
                            ownedOnly = !ownedOnly
                            if (ownedOnly) missingOnly = false
                        },
                        label = { Text("OWNED (${unlockedSet.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PitchEmerald.copy(alpha = 0.25f),
                            selectedLabelColor = PitchEmerald
                        )
                    )
                }
                item {
                    val missingCount = (BlueLockCatalog.allCards.size - unlockedSet.size).coerceAtLeast(0)
                    FilterChip(
                        selected = missingOnly,
                        onClick = {
                            missingOnly = !missingOnly
                            if (missingOnly) ownedOnly = false
                        },
                        label = { Text("LEFT ($missingCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EgoGold.copy(alpha = 0.25f),
                            selectedLabelColor = EgoGold
                        ),
                        modifier = Modifier.testTag("squad_missing_filter_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("ALL STYLES") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCobalt,
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
                items(Playstyle.entries) { style ->
                    FilterChip(
                        selected = selectedFilter == style,
                        onClick = {
                            selectedFilter = if (selectedFilter == style) null else style
                        },
                        label = { Text(style.displayName.uppercase()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = style.accentColor.copy(alpha = 0.25f),
                            selectedLabelColor = style.accentColor
                        )
                    )
                }
            }
        }

        // Pack Series Filter Row (All 24 Packs)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedPackId == null,
                        onClick = { selectedPackId = null },
                        label = { Text("ALL ${BlueLockCatalog.packs.size} PACKS") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyanAura.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyanAura
                        )
                    )
                }
                items(BlueLockCatalog.packs, key = { it.id }) { pack ->
                    FilterChip(
                        selected = selectedPackId == pack.id,
                        onClick = {
                            selectedPackId = if (selectedPackId == pack.id) null else pack.id
                        },
                        label = { Text("#${pack.packNumber} ${pack.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = pack.accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = pack.accentColor
                        )
                    )
                }
            }
        }

        // Results Count Label
        item {
            Text(
                text = "SHOWING ${filteredRoster.size} OF ${BlueLockCatalog.allCards.size} STRIKERS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Virtualized 1,200-card Roster List
        items(filteredRoster, key = { it.id }) { card ->
            val isUnlocked = card.id in unlockedSet
            val isInDeck = card.id in activeDeckSet
            val performCardAction = {
                if (!isUnlocked) {
                    onUnlockCard(card)
                } else if (selectedSlotIndex != null) {
                    onSwapDeckSlot(selectedSlotIndex!!, card.id)
                    selectedSlotIndex = null
                } else {
                    onDraftCard(card.id)
                }
            }
            StrikerRosterCard(
                card = card,
                isUnlocked = isUnlocked,
                isInActiveDeck = isInDeck,
                onActionClick = performCardAction,
                onInspect3D = { inspectCard = card },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("roster_card_${card.id}")
            )
        }
    }

    val cardToInspect = inspectCard
    if (cardToInspect != null) {
        val isUnlocked = cardToInspect.id in unlockedSet
        val isInDeck = cardToInspect.id in activeDeckSet
        val actionLabel = when {
            !isUnlocked -> "SCOUT (${cardToInspect.unlockCost} EP)"
            selectedSlotIndex != null -> "PLACE IN SLOT #${selectedSlotIndex!! + 1}"
            isInDeck -> null
            else -> "EQUIP TO DECK"
        }
        Card3DInspectDialog(
            card = cardToInspect,
            actionLabel = actionLabel,
            onActionClick = if (actionLabel != null) {
                {
                    if (!isUnlocked) {
                        onUnlockCard(cardToInspect)
                    } else if (selectedSlotIndex != null) {
                        onSwapDeckSlot(selectedSlotIndex!!, cardToInspect.id)
                        selectedSlotIndex = null
                    } else {
                        onDraftCard(cardToInspect.id)
                    }
                }
            } else {
                null
            },
            onDismiss = { inspectCard = null }
        )
    }
}
