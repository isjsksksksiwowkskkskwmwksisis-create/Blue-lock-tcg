package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CardRarity
import com.example.model.StrikerCard
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StrikerCardCompact(
    card: StrikerCard,
    isPlayable: Boolean = true,
    isSelected: Boolean = false,
    isRival: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = card.playstyle.accentColor
    val borderColor = when {
        isSelected -> NeonCyanAura
        isRival -> card.playstyle.accentColor.copy(alpha = 0.8f)
        !isPlayable -> CardBorderDim.copy(alpha = 0.45f)
        card.rarity == CardRarity.GENIUS || card.rarity == CardRarity.WORLD_CLASS -> EgoGold.copy(alpha = 0.75f)
        else -> accent.copy(alpha = 0.65f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(if (isSelected) 2.dp else 1.2.dp, borderColor),
        modifier = modifier
            .alpha(if (isPlayable) 1f else 0.48f)
            .then(
                if (onClick != null && isPlayable) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Card Background Art
            Image(
                painter = painterResource(
                    id = if (card.useCrimsonArt || isRival) R.drawable.img_striker_crimson else R.drawable.img_striker_blue
                ),
                contentDescription = "${card.name} card art",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.38f)
            )

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianPitch.copy(alpha = 0.55f),
                                MidnightTurf.copy(alpha = 0.85f),
                                ObsidianPitch.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Jersey Watermark
            Text(
                text = "#${card.jerseyNumber}",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 6.dp, top = 18.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: OVR + Ego Cost
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${card.ovr}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (card.rarity == CardRarity.WORLD_CLASS || card.rarity == CardRarity.GENIUS) EgoGold else TextPrimary
                        )
                        Surface(
                            color = accent.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = card.playstyle.shortCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Ego Cost Pill
                    Surface(
                        color = ObsidianPitch.copy(alpha = 0.85f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Ego cost",
                                tint = NeonCyanAura,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${card.egoCost}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyanAura
                            )
                        }
                    }
                }

                // Bottom Info: Name, Weapon, Stats
                Column {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.weaponName,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianPitch.copy(alpha = 0.75f))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniStat("SHT", card.shoot)
                        MiniStat("DRB", card.dribble)
                        MiniStat("IQ", card.iq)
                    }
                }
            }
        }
    }
}

@Composable
fun StrikerRosterCard(
    card: StrikerCard,
    isUnlocked: Boolean,
    isInActiveDeck: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = card.playstyle.accentColor
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(
            width = if (isInActiveDeck) 1.5.dp else 1.dp,
            color = when {
                isInActiveDeck -> NeonCyanAura
                isUnlocked -> accent.copy(alpha = 0.5f)
                else -> CardBorderDim
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(
                    id = if (card.useCrimsonArt) R.drawable.img_striker_crimson else R.drawable.img_striker_blue
                ),
                contentDescription = "${card.name} illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isUnlocked) 0.24f else 0.10f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianPitch.copy(alpha = 0.94f),
                                MidnightTurf.copy(alpha = 0.85f),
                                ObsidianPitch.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.15f))
                                .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "${card.ovr}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (card.rarity == CardRarity.WORLD_CLASS || card.rarity == CardRarity.GENIUS) EgoGold else TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "#${card.jerseyNumber} ${card.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${card.title} • ${card.edition}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = accent.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = card.playstyle.displayName.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = card.rarity.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = card.rarity.badgeColor
                                )
                            }
                        }
                    }

                    // Action Badge / Button
                    Surface(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isInActiveDeck -> NeonCyanAura.copy(alpha = 0.18f)
                            isUnlocked -> ElevatedSlate
                            else -> EgoGold.copy(alpha = 0.18f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isInActiveDeck -> NeonCyanAura
                                isUnlocked -> PitchEmerald.copy(alpha = 0.6f)
                                else -> EgoGold
                            }
                        ),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    isInActiveDeck -> Icons.Filled.CheckCircle
                                    isUnlocked -> Icons.Filled.Bolt
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    isInActiveDeck -> NeonCyanAura
                                    isUnlocked -> PitchEmerald
                                    else -> EgoGold
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when {
                                    isInActiveDeck -> "IN DECK"
                                    isUnlocked -> "EQUIP"
                                    else -> "${card.unlockCost} EP"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    isInActiveDeck -> NeonCyanAura
                                    isUnlocked -> PitchEmerald
                                    else -> EgoGold
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "WEAPON: ${card.weaponName} — ${card.weaponDesc}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadge("SHOOT", card.shoot, Modifier.weight(1f))
                    StatBadge("DRIBBLE", card.dribble, Modifier.weight(1f))
                    StatBadge("METAVISION", card.iq, Modifier.weight(1f))
                    StatBadge("EGO COST", card.egoCost, Modifier.weight(1f), highlightColor = NeonCyanAura)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = TextMuted)
        Text(text = "$value", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    highlightColor: Color = TextPrimary
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianPitch.copy(alpha = 0.72f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextMuted)
            Text(text = "$value", style = MaterialTheme.typography.labelLarge, color = highlightColor)
        }
    }
}
