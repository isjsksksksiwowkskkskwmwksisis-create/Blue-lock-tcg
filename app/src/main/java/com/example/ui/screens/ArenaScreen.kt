package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BlueLockCatalog
import com.example.model.BotTactic
import com.example.model.BotTier
import com.example.model.PlayerProfile
import com.example.model.RivalStratum
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PredatorColor
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.SpatialColor
import com.example.ui.theme.SpeedsterColor
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TricksterColor
import kotlin.random.Random

@Composable
fun ArenaScreen(
    profile: PlayerProfile,
    onStartBattle: (RivalStratum) -> Unit,
    onOpenOnlineMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val squadAvgOvr = remember(profile.activeDeckIds) {
        val cards = profile.activeDeckIds.map { BlueLockCatalog.getCard(it) }
        if (cards.isEmpty()) 80 else (cards.sumOf { it.ovr } / cards.size)
    }

    var selectedTier by remember { mutableStateOf<BotTier?>(null) }

    val filteredBots = remember(selectedTier) {
        if (selectedTier == null) {
            BlueLockCatalog.rivals
        } else {
            BlueLockCatalog.rivals.filter { it.tier == selectedTier }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Arena Stadium Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_pitch),
                    contentDescription = "Blue Lock battle pitch",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianPitch.copy(alpha = 0.25f),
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
                            shape = RoundedCornerShape(999.dp),
                            color = ObsidianPitch.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Blue Lock Rank",
                                    tint = NeonCyanAura,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "RANK #${profile.blueLockRank}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyanAura
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ObsidianPitch.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Ego Points",
                                    tint = EgoGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${profile.egoPoints} EP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EgoGold
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "STRIKER PITCH ARENA",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ArenaStatPill("SQUAD OVR", "$squadAvgOvr", NeonCyanAura, Modifier.weight(1f))
                            ArenaStatPill("RECORD", "${profile.wins}W - ${profile.losses}L", PitchEmerald, Modifier.weight(1f))
                            ArenaStatPill("GOALS", "${profile.goalsScored}", EgoGold, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Online 1v1 PvP & Global Leaderboard Banner
        item {
            Surface(
                onClick = onOpenOnlineMode,
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.4.dp, NeonCyanAura.copy(alpha = 0.78f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("open_online_mode_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ElectricCobalt.copy(alpha = 0.34f),
                                    MidnightTurf.copy(alpha = 0.92f),
                                    NeonCyanAura.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NeonCyanAura.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, NeonCyanAura),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = "Online PvP mode",
                                    tint = NeonCyanAura,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ONLINE 1v1 PvP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = PitchEmerald.copy(alpha = 0.22f),
                                    border = BorderStroke(0.8.dp, PitchEmerald)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = PitchEmerald,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Live matches • Global Elo • 0 EP (Missions only)",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyanAura
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonCyanAura
                    ) {
                        Text(
                            text = "ENTER",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ObsidianPitch,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Playstyle Counter Guide Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, CardBorderDim),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsSoccer,
                            contentDescription = null,
                            tint = NeonCyanAura,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "POCKET CLASH • FIRST TO 3 POINTS (KOs)",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyanAura
                        )
                    }
                    Text(
                        text = "Active + 3 Bench • Attach 1 ⚡ Energy/turn • Retreat (1 ⚡) • Weakness (+20 DMG): Spatial > Trickster > Godspeed > Predator > Spatial.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StyleTag("SPT", SpatialColor, Modifier.weight(1f))
                        StyleTag("TRK", TricksterColor, Modifier.weight(1f))
                        StyleTag("SPD", SpeedsterColor, Modifier.weight(1f))
                        StyleTag("PRD", PredatorColor, Modifier.weight(1f))
                    }
                }
            }
        }

        // AI Bots Header + Quick Random Bot Match + Tier Filter Chips
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = "AI Bots",
                            tint = NeonCyanAura,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "AI RIVAL BOTS (${BlueLockCatalog.rivals.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${BotTier.entries.size} Tiers • Includes WORLD CUP 99 GOD AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val pool = filteredBots.ifEmpty { BlueLockCatalog.rivals }
                            val chosen = pool[Random.nextInt(pool.size)]
                            onStartBattle(chosen)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.75f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("random_bot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = "Battle random AI bot",
                            tint = EgoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RANDOM BOT",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EgoGold
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        BotTierChip(
                            label = "ALL (${BlueLockCatalog.rivals.size})",
                            isSelected = selectedTier == null,
                            onClick = { selectedTier = null },
                            modifier = Modifier.testTag("bot_tier_all")
                        )
                    }
                    val orderedTiers = listOf(BotTier.GOD_TIER) + BotTier.entries.filter { it != BotTier.GOD_TIER }
                    items(orderedTiers) { tier ->
                        val count = remember(tier) {
                            BlueLockCatalog.rivals.count { it.tier == tier }
                        }
                        BotTierChip(
                            label = "${tier.label} ($count)",
                            isSelected = selectedTier == tier,
                            accentColor = if (tier == BotTier.GOD_TIER) EgoGold else NeonCyanAura,
                            onClick = { selectedTier = tier },
                            modifier = Modifier.testTag("bot_tier_${tier.name}")
                        )
                    }
                }
            }
        }

        // Rival Bots List
        items(filteredBots, key = { it.id }) { rival ->
            RivalStratumCard(
                rival = rival,
                squadAvgOvr = squadAvgOvr,
                onChallengeClick = { onStartBattle(rival) },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("rival_card_${rival.id}")
            )
        }
    }
}

@Composable
private fun BotTierChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = NeonCyanAura,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.24f) else ElevatedSlate,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) accentColor else if (accentColor == EgoGold) EgoGold.copy(alpha = 0.5f) else CardBorderDim
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected || accentColor == EgoGold) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (isSelected) accentColor else if (accentColor == EgoGold) EgoGold else TextSecondary
            )
        }
    }
}

@Composable
private fun RivalStratumCard(
    rival: RivalStratum,
    squadAvgOvr: Int,
    onChallengeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewCards = remember(rival.id) {
        rival.lineupCardIds.distinct().take(3).map { BlueLockCatalog.getCard(it) }
    }
    val powerDiff = squadAvgOvr - rival.recommendedOvr
    val tacticColor = when (rival.tactic) {
        BotTactic.AGGRESSIVE -> RivalCrimson
        BotTactic.TACTICAL -> NeonCyanAura
        BotTactic.WALL -> PitchEmerald
        BotTactic.OVERDRIVE -> EgoGold
        BotTactic.GOD_MODE -> Color(0xFFFFD54F)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.2.dp, rival.accentColor.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianPitch.copy(alpha = 0.92f),
                            MidnightTurf.copy(alpha = 0.88f),
                            rival.accentColor.copy(alpha = 0.14f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rival.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = rival.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = rival.accentColor
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = rival.accentColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, rival.accentColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "${rival.difficultyLabel} • OVR ${rival.recommendedOvr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = rival.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = tacticColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, tacticColor.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = null,
                                tint = tacticColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "AI: ${rival.tactic.shortBadge}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = tacticColor
                            )
                        }
                    }
                }
            }

            Text(
                text = rival.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = rival.botQuote,
                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Featured Bot Lineup Preview Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                previewCards.forEach { card ->
                    Surface(
                        color = ObsidianPitch.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, card.playstyle.accentColor.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(card.playstyle.accentColor)
                            )
                            Text(
                                text = "#${card.jerseyNumber} ${card.name.substringAfterLast(" ")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${rival.lineupCardIds.size}-Card Bot Deck • ${rival.tactic.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = "-${rival.rankClimbOnWin} RANK • MISSIONS PROGRESS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (rival.tier == BotTier.GOD_TIER) EgoGold else NeonCyanAura
                )
            }

            Button(
                onClick = onChallengeClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCobalt,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("battle_rival_${rival.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (powerDiff >= 0) "CHALLENGE BOT (FAVORED)" else "CHALLENGE BOT (HARD)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun ArenaStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianPitch.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CardBorderDim),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = valueColor)
        }
    }
}

@Composable
private fun StyleTag(code: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(text = code, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}
