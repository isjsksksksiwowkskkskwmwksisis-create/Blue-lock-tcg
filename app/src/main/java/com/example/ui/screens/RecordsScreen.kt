package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlueLockCatalog
import com.example.model.CardRarity
import com.example.model.PlayerProfile
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RecordsScreen(
    profile: PlayerProfile,
    modifier: Modifier = Modifier
) {
    val unlockedSet = remember(profile.unlockedCardIds) { profile.unlockedCardIds.toSet() }
    val allCards = BlueLockCatalog.allCards

    val rarityCounts = remember(unlockedSet) {
        CardRarity.entries.associateWith { rarity ->
            val inTier = allCards.filter { it.rarity == rarity }
            val owned = inTier.count { it.id in unlockedSet }
            owned to inTier.size
        }
    }

    val packCompletions = remember(unlockedSet) {
        BlueLockCatalog.packs.map { pack ->
            val packCards = BlueLockCatalog.getCardsForPack(pack.id)
            val owned = packCards.count { it.id in unlockedSet }
            Triple(pack, owned, packCards.size)
        }
    }

    val completedPacksCount = packCompletions.count { (_, owned, total) -> owned >= total }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Egoist Collector Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.2.dp, NeonCyanAura.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ego_emblem),
                                contentDescription = "Egoist profile emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "RANK #${profile.blueLockRank} • EGOIST VAULT",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyanAura
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArchiveStatCell(
                            label = "COLLECTED",
                            value = "${unlockedSet.size}/${allCards.size}",
                            modifier = Modifier.weight(1f),
                            valueColor = NeonCyanAura
                        )
                        ArchiveStatCell(
                            label = "PACKS DONE",
                            value = "$completedPacksCount/${BlueLockCatalog.packs.size}",
                            modifier = Modifier.weight(1f),
                            valueColor = PitchEmerald
                        )
                        ArchiveStatCell(
                            label = "EGO PTS",
                            value = "${profile.egoPoints}",
                            modifier = Modifier.weight(1f),
                            valueColor = EgoGold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArchiveStatCell(
                            label = "RANK",
                            value = "#${profile.blueLockRank}",
                            modifier = Modifier.weight(1f),
                            valueColor = NeonCyanAura
                        )
                        ArchiveStatCell(
                            label = "RECORD",
                            value = "${profile.wins}W-${profile.losses}L",
                            modifier = Modifier.weight(1f),
                            valueColor = PitchEmerald
                        )
                        ArchiveStatCell(
                            label = "GOALS",
                            value = "${profile.goalsScored}",
                            modifier = Modifier.weight(1f),
                            valueColor = EgoGold
                        )
                    }
                }
            }
        }

        // Rarity Breakdown
        item {
            Text(
                text = "RARITY BREAKDOWN",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CardRarity.entries.forEach { rarity ->
                        val (owned, total) = rarityCounts[rarity] ?: (0 to 1)
                        val pct = (owned.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = rarity.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = rarity.badgeColor
                                )
                                Text(
                                    text = "$owned / $total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { pct },
                                color = rarity.badgeColor,
                                trackColor = ObsidianPitch,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }

        // Pack Completion Tracker
        item {
            Text(
                text = "${BlueLockCatalog.packs.size} PACK COMPLETION",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        items(packCompletions, key = { it.first.id }) { (pack, owned, total) ->
            val pct = (owned.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, pack.accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${pack.packNumber.toString().padStart(2, '0')} ${pack.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "$owned / $total",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (owned >= total) PitchEmerald else pack.accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { pct },
                        color = pack.accentColor,
                        trackColor = ObsidianPitch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchiveStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianPitch.copy(alpha = 0.75f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = valueColor)
        }
    }
}
