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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardRarity
import com.example.model.Playstyle
import com.example.model.PocketAttackOption
import com.example.model.PocketStrikerSlot
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PocketPointOrbs(
    points: Int,
    maxPoints: Int,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxPoints) { idx ->
            val earned = idx < points
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(if (earned) activeColor else ObsidianPitch.copy(alpha = 0.7f))
                    .border(
                        width = 1.4.dp,
                        color = if (earned) Color.White.copy(alpha = 0.85f) else activeColor.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
fun PocketActiveSlotCard(
    slot: PocketStrikerSlot?,
    isRival: Boolean,
    canReceiveEnergy: Boolean = false,
    onTapCard: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (slot == null) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ObsidianPitch.copy(alpha = 0.55f),
            border = BorderStroke(1.5.dp, EgoGold.copy(alpha = 0.65f)),
            modifier = modifier
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(8.dp)) {
                Text(
                    text = if (isRival) "RIVAL KO'D" else "CHOOSE BENCH\nSTRIKER",
                    style = MaterialTheme.typography.labelMedium,
                    color = EgoGold
                )
            }
        }
        return
    }

    val card = slot.card
    val accent = card.playstyle.accentColor
    val hpColor = when {
        slot.hpFraction > 0.5f -> PitchEmerald
        slot.hpFraction > 0.25f -> EgoGold
        else -> RivalCrimson
    }
    val weaknessStyle = Playstyle.entries.firstOrNull { it.beats(card.playstyle) }
    val borderColor = when {
        canReceiveEnergy && !isRival -> NeonCyanAura
        isRival -> RivalCrimson.copy(alpha = 0.85f)
        else -> accent.copy(alpha = 0.85f)
    }

    Card3DFrame(
        accentColor = borderColor,
        rarity = card.rarity,
        rotationX = if (isRival) 10f else -8f,
        rotationY = if (isRival) -3f else 3f,
        depthDp = 4.5.dp,
        cornerRadius = 14.dp,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(if (canReceiveEnergy && !isRival) 2.2.dp else 1.5.dp, borderColor),
            modifier = Modifier
                .fillMaxSize()
                .then(if (onTapCard != null) Modifier.clickable(onClick = onTapCard) else Modifier)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CardArtworkImage(
                    resId = CardArtResolver.artworkForCard(card, isRival = isRival),
                    contentDescription = "${card.name} active striker",
                    alpha = 0.85f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianPitch.copy(alpha = 0.44f),
                                    MidnightTurf.copy(alpha = 0.62f),
                                    ObsidianPitch.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header: Playstyle + HP
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = "${card.playstyle.shortCode} #${card.jerseyNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = "HP ${slot.currentHp}/${slot.maxHp}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = hpColor
                        )
                    }

                    // HP Bar + Energy Zone
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        LinearProgressIndicator(
                            progress = { slot.hpFraction },
                            color = hpColor,
                            trackColor = ObsidianPitch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Text(
                            text = card.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnergyPipRow(
                                count = slot.attachedEnergy,
                                accentColor = if (isRival) RivalCrimson else NeonCyanAura
                            )

                            if (canReceiveEnergy && !isRival) {
                                Surface(
                                    color = NeonCyanAura.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, NeonCyanAura)
                                ) {
                                    Text(
                                        text = "+⚡ TAP",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonCyanAura,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (weaknessStyle != null) {
                                Text(
                                    text = "WK:${weaknessStyle.shortCode}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PocketBenchSlotCard(
    slot: PocketStrikerSlot?,
    isRival: Boolean,
    isHighlighted: Boolean = false,
    highlightBadge: String? = null,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (slot == null) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ObsidianPitch.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, CardBorderDim.copy(alpha = 0.5f)),
            modifier = modifier.height(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "BENCH",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextMuted.copy(alpha = 0.65f)
                )
            }
        }
        return
    }

    val card = slot.card
    val accent = card.playstyle.accentColor
    val hpColor = when {
        slot.hpFraction > 0.5f -> PitchEmerald
        slot.hpFraction > 0.25f -> EgoGold
        else -> RivalCrimson
    }
    val borderColor = when {
        isHighlighted -> EgoGold
        isRival -> RivalCrimson.copy(alpha = 0.55f)
        else -> accent.copy(alpha = 0.65f)
    }

    Card3DFrame(
        accentColor = borderColor,
        rarity = card.rarity,
        rotationX = if (isRival) 6f else -5f,
        depthDp = 2.5.dp,
        cornerRadius = 10.dp,
        enableAmbientShimmer = false,
        modifier = modifier.height(68.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ElevatedSlate,
            border = BorderStroke(if (isHighlighted) 1.8.dp else 1.dp, borderColor),
            modifier = Modifier
                .fillMaxSize()
                .then(if (onTap != null) Modifier.clickable(onClick = onTap) else Modifier)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CardArtworkImage(
                    resId = CardArtResolver.artworkForCard(card, isRival = isRival),
                    contentDescription = "${card.name} bench art",
                    alpha = 0.36f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianPitch.copy(alpha = 0.58f),
                                    ObsidianPitch.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.playstyle.shortCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = accent
                    )
                    if (highlightBadge != null) {
                        Text(
                            text = highlightBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = EgoGold
                        )
                    } else {
                        Text(
                            text = "${slot.currentHp}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = hpColor
                        )
                    }
                }

                Text(
                    text = card.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    LinearProgressIndicator(
                        progress = { slot.hpFraction },
                        color = hpColor,
                        trackColor = ObsidianPitch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                    EnergyPipRow(
                        count = slot.attachedEnergy,
                        accentColor = if (isRival) RivalCrimson else NeonCyanAura,
                        maxShown = 4
                    )
                }
                }
            }
        }
    }
}

@Composable
fun PocketAttackButton(
    attack: PocketAttackOption,
    totalDamage: Int,
    isWeaknessHit: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    val container = when {
        !canAfford -> ElevatedSlate.copy(alpha = 0.65f)
        attack.isSignatureWeapon -> ElectricCobalt
        else -> MidnightTurf
    }
    val border = when {
        !canAfford -> CardBorderDim.copy(alpha = 0.45f)
        attack.isSignatureWeapon -> NeonCyanAura.copy(alpha = 0.85f)
        else -> PitchEmerald.copy(alpha = 0.7f)
    }

    Surface(
        onClick = onClick,
        enabled = canAfford,
        shape = RoundedCornerShape(12.dp),
        color = container,
        border = BorderStroke(1.2.dp, border),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EnergyPipRow(
                        count = attack.energyCost,
                        accentColor = if (canAfford) EgoGold else TextMuted,
                        maxShown = 4
                    )
                    if (attack.isSignatureWeapon) {
                        Text(
                            text = "WEAPON",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (canAfford) EgoGold else TextMuted
                        )
                    }
                }
                Text(
                    text = attack.name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (canAfford) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$totalDamage",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = when {
                        !canAfford -> TextMuted
                        isWeaknessHit -> PitchEmerald
                        else -> Color.White
                    }
                )
                if (isWeaknessHit) {
                    Text(
                        text = "+20 WK",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = PitchEmerald
                    )
                }
            }
        }
    }
}

@Composable
fun EnergyPipRow(
    count: Int,
    accentColor: Color,
    maxShown: Int = 5,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (count == 0) {
            Text(
                text = "0 ⚡",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted
            )
        } else {
            repeat(count.coerceAtMost(maxShown)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.24f))
                        .border(1.dp, accentColor, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
            if (count > maxShown) {
                Text(
                    text = "+${count - maxShown}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = accentColor
                )
            }
        }
    }
}
