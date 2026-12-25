package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MissionCatalog
import com.example.model.MissionCategory
import com.example.model.MissionStatus
import com.example.model.PlayerProfile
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
fun MissionsScreen(
    profile: PlayerProfile,
    claimingMissionId: String?,
    onClaimMission: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<MissionCategory?>(null) }

    val allStatuses = remember(profile) {
        MissionCatalog.evaluateAll(profile)
            .sortedWith(
                compareByDescending<MissionStatus> { it.canClaim }
                    .thenBy { it.isClaimed }
                    .thenByDescending { it.fraction }
            )
    }

    val claimableCount = remember(allStatuses) { allStatuses.count { it.canClaim } }
    val claimableEpTotal = remember(allStatuses) {
        allStatuses.filter { it.canClaim }.sumOf { it.definition.rewardEp }
    }
    val visibleMissions = remember(allStatuses, selectedCategory) {
        if (selectedCategory == null) allStatuses
        else allStatuses.filter { it.definition.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero EP Bank Banner — Missions are the ONLY source of EP
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightTurf,
                border = BorderStroke(1.2.dp, EgoGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    EgoGold.copy(alpha = 0.16f),
                                    MidnightTurf,
                                    ElectricCobalt.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EGOIST MISSIONS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Missions are the ONLY way to earn Ego Points (EP).",
                                style = MaterialTheme.typography.bodySmall,
                                color = EgoGold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ObsidianPitch.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, EgoGold)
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
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = EgoGold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MissionSummaryPill(
                            label = "READY TO CLAIM",
                            value = if (claimableCount > 0) "$claimableCount (+$claimableEpTotal EP)" else "0",
                            accent = if (claimableCount > 0) PitchEmerald else TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        MissionSummaryPill(
                            label = "COMPLETED",
                            value = "${allStatuses.count { it.isClaimed }} / ${allStatuses.size}",
                            accent = NeonCyanAura,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("ALL (${allStatuses.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCobalt,
                        selectedLabelColor = TextPrimary
                    ),
                    modifier = Modifier.testTag("mission_filter_all")
                )
                FilterChip(
                    selected = selectedCategory == MissionCategory.DAILY,
                    onClick = {
                        selectedCategory = if (selectedCategory == MissionCategory.DAILY) null else MissionCategory.DAILY
                    },
                    label = {
                        val dailyCount = allStatuses.count { it.definition.category == MissionCategory.DAILY }
                        Text("DAILY ($dailyCount)")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyanAura.copy(alpha = 0.24f),
                        selectedLabelColor = NeonCyanAura
                    ),
                    modifier = Modifier.testTag("mission_filter_daily")
                )
                FilterChip(
                    selected = selectedCategory == MissionCategory.CAREER,
                    onClick = {
                        selectedCategory = if (selectedCategory == MissionCategory.CAREER) null else MissionCategory.CAREER
                    },
                    label = {
                        val careerCount = allStatuses.count { it.definition.category == MissionCategory.CAREER }
                        Text("CAREER ($careerCount)")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EgoGold.copy(alpha = 0.24f),
                        selectedLabelColor = EgoGold
                    ),
                    modifier = Modifier.testTag("mission_filter_career")
                )
            }
        }

        // Mission Cards
        items(visibleMissions, key = { it.definition.id }) { status ->
            MissionRowCard(
                status = status,
                isClaiming = claimingMissionId == status.definition.id,
                onClaim = { onClaimMission(status.definition.id) }
            )
        }
    }
}

@Composable
private fun MissionSummaryPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianPitch.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

@Composable
private fun MissionRowCard(
    status: MissionStatus,
    isClaiming: Boolean,
    onClaim: () -> Unit
) {
    val def = status.definition
    val isDaily = def.category == MissionCategory.DAILY
    val catColor = if (isDaily) NeonCyanAura else EgoGold
    val borderColor = when {
        status.canClaim -> PitchEmerald
        status.isClaimed -> CardBorderDim.copy(alpha = 0.45f)
        else -> catColor.copy(alpha = 0.4f)
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = if (status.isClaimed) ObsidianPitch.copy(alpha = 0.75f) else CardSurface,
        border = BorderStroke(if (status.canClaim) 1.8.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${def.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = catColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = def.category.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = catColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (isDaily) {
                            Text(
                                text = "RESETS 24H",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    Text(
                        text = def.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (status.isClaimed) TextMuted else TextPrimary
                    )
                    Text(
                        text = def.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EgoGold.copy(alpha = if (status.isClaimed) 0.08f else 0.18f),
                    border = BorderStroke(1.dp, EgoGold.copy(alpha = if (status.isClaimed) 0.25f else 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (status.isClaimed) TextMuted else EgoGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "+${def.rewardEp}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (status.isClaimed) TextMuted else EgoGold
                        )
                    }
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${status.current.coerceAtMost(def.target)} / ${def.target}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (status.isCompleted) PitchEmerald else TextSecondary
                    )
                }
                LinearProgressIndicator(
                    progress = { status.fraction },
                    color = when {
                        status.isClaimed -> TextMuted
                        status.isCompleted -> PitchEmerald
                        else -> catColor
                    },
                    trackColor = ObsidianPitch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            // Claim CTA
            when {
                status.isClaimed -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Claimed",
                            tint = PitchEmerald.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CLAIMED",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PitchEmerald.copy(alpha = 0.7f)
                        )
                    }
                }
                status.canClaim -> {
                    Button(
                        onClick = onClaim,
                        enabled = !isClaiming,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PitchEmerald,
                            contentColor = ObsidianPitch
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_mission_${def.id}")
                    ) {
                        if (isClaiming) {
                            CircularProgressIndicator(
                                color = ObsidianPitch,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.TaskAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CLAIM +${def.rewardEp} EP",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedSlate.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${(def.target - status.current).coerceAtLeast(0)} MORE TO COMPLETE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
