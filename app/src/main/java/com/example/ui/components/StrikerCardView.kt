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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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

import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest

@Composable
internal fun CardArtworkImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    tintFallback: Color = MidnightTurf
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(id = resId)
    } else {
        null
    }
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(tintFallback, ObsidianPitch)
                )
            )
    ) {
        AsyncImage(
            model = if (LocalInspectionMode.current) {
                resId
            } else {
                ImageRequest.Builder(context)
                    .data(resId)
                    .crossfade(180)
                    .build()
            },
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha)
        )
    }
}

@Composable
fun StrikerCardCompact(
    card: StrikerCard,
    isPlayable: Boolean = true,
    isSelected: Boolean = false,
    isRival: Boolean = false,
    tiltX: Float = -4f,
    tiltY: Float = 0f,
    depthDp: Dp = 3.5.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isApex = card.rarity == CardRarity.APEX_99 || card.ovr >= 99
    val cardTheme = CardThemeResolver.forCard(card)
    val accent = if (isApex) EgoGold else cardTheme.primaryColor
    val secondaryAccent = cardTheme.secondaryColor
    val borderColor = when {
        isSelected -> NeonCyanAura
        isApex -> EgoGold
        isRival -> cardTheme.primaryColor.copy(alpha = 0.88f)
        !isPlayable -> CardBorderDim.copy(alpha = 0.45f)
        card.rarity == CardRarity.GENIUS || card.rarity == CardRarity.WORLD_CLASS -> EgoGold.copy(alpha = 0.85f)
        else -> accent.copy(alpha = 0.78f)
    }
    val artRes = CardArtResolver.artworkForCard(card, isRival = isRival)
    val parallaxX = (tiltY / 10f).coerceIn(-4f, 4f)
    val parallaxY = (-tiltX / 10f).coerceIn(-4f, 4f)

    Card3DFrame(
        accentColor = borderColor,
        rarity = card.rarity,
        rotationX = tiltX,
        rotationY = tiltY,
        depthDp = if (isApex) depthDp + 1.5.dp else depthDp,
        cornerRadius = 15.dp,
        modifier = modifier.alpha(if (isPlayable) 1f else 0.48f)
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            color = cardTheme.baseTint,
            border = BorderStroke(
                width = when {
                    isSelected -> 2.4.dp
                    isApex -> 2.3.dp
                    else -> 1.5.dp
                },
                brush = Brush.linearGradient(
                    colors = if (isApex) {
                        listOf(EgoGold, cardTheme.foilColor, secondaryAccent, EgoGold)
                    } else {
                        listOf(borderColor, secondaryAccent.copy(alpha = 0.75f), borderColor)
                    }
                )
            ),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (onClick != null && isPlayable) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Full-bleed crisp anime striker artwork with themed fallback wash
                CardArtworkImage(
                    resId = artRes,
                    contentDescription = "${card.name} card artwork",
                    alpha = 0.96f,
                    tintFallback = cardTheme.baseTint,
                    modifier = Modifier.fillMaxSize()
                )

                // Club/Arc color-grade wash so different packs look unmistakably distinct
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to cardTheme.baseTint.copy(alpha = 0.56f),
                                0.30f to cardTheme.primaryColor.copy(alpha = 0.14f),
                                0.58f to cardTheme.baseTint.copy(alpha = 0.58f),
                                0.80f to cardTheme.baseTint.copy(alpha = 0.92f),
                                1.0f to ObsidianPitch.copy(alpha = 0.98f)
                            )
                        )
                )

                // Distinct club/arc geometric motif overlay
                CardMotifOverlay(
                    theme = cardTheme,
                    alpha = if (isApex) 0.32f else 0.20f,
                    modifier = Modifier.fillMaxSize()
                )

                // Collector 2.0 top metallic accent ribbon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isApex) {
                                    listOf(EgoGold, Color.White, secondaryAccent, EgoGold)
                                } else {
                                    listOf(accent, cardTheme.foilColor.copy(alpha = 0.85f), secondaryAccent.copy(alpha = 0.55f))
                                }
                            )
                        )
                )

                // Subtle parallax jersey watermark
                Text(
                    text = "${card.jerseyNumber}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (parallaxX * 1.4f).dp, y = (parallaxY * 1.4f).dp)
                        .padding(end = 6.dp, top = 26.dp)
                )

                // Collector 2.0 HUD Overlay
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = (parallaxX * 0.4f).dp, y = (parallaxY * 0.4f).dp)
                        .padding(7.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Row: Angled OVR Crest + Edition Tag + Ego Cost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = ObsidianPitch.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(
                                topStart = 3.dp,
                                topEnd = 10.dp,
                                bottomStart = 10.dp,
                                bottomEnd = 3.dp
                            ),
                            border = BorderStroke(1.3.dp, if (isApex) EgoGold else accent.copy(alpha = 0.9f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (isApex) {
                                        Icon(
                                            imageVector = Icons.Filled.WorkspacePremium,
                                            contentDescription = "Apex 99",
                                            tint = EgoGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = "${card.ovr}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            lineHeight = 18.sp
                                        ),
                                        color = if (isApex || card.rarity == CardRarity.GENIUS || card.rarity == CardRarity.WORLD_CLASS) {
                                            EgoGold
                                        } else {
                                            TextPrimary
                                        }
                                    )
                                }
                                Text(
                                    text = card.playstyle.shortCode,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = if (isApex) cardTheme.foilColor else accent
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.85f))
                            ) {
                                Text(
                                    text = cardTheme.badgeTag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = if (isApex) EgoGold else TextPrimary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }

                            Surface(
                                color = ObsidianPitch.copy(alpha = 0.88f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, secondaryAccent.copy(alpha = 0.8f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = "Ego cost",
                                        tint = NeonCyanAura,
                                        modifier = Modifier.size(9.dp)
                                    )
                                    Text(
                                        text = "${card.egoCost}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = NeonCyanAura
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Glassmorphic Nameplate + Weapon Banner + Visual Stat Mini-Bars
                    Surface(
                        color = cardTheme.baseTint.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isApex) EgoGold.copy(alpha = 0.85f) else accent.copy(alpha = 0.58f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = card.name,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "#${card.jerseyNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = if (isApex) EgoGold else secondaryAccent
                                )
                            }

                            Text(
                                text = card.weaponName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (isApex) cardTheme.foilColor else accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MiniStatBar("SHT", card.shoot, if (isApex) EgoGold else accent, Modifier.weight(1f))
                                MiniStatBar("DRB", card.dribble, NeonCyanAura, Modifier.weight(1f))
                                MiniStatBar("IQ", card.iq, PitchEmerald, Modifier.weight(1f))
                            }
                        }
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
    onInspect3D: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isApex = card.rarity == CardRarity.APEX_99 || card.ovr >= 99
    val cardTheme = CardThemeResolver.forCard(card)
    val accent = if (isApex) EgoGold else cardTheme.primaryColor
    val artRes = CardArtResolver.artworkForCard(card)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardTheme.baseTint,
        border = BorderStroke(
            width = when {
                isInActiveDeck -> 2.dp
                isApex -> 1.9.dp
                else -> 1.1.dp
            },
            color = when {
                isInActiveDeck -> NeonCyanAura
                isApex -> EgoGold.copy(alpha = 0.95f)
                isUnlocked -> accent.copy(alpha = 0.65f)
                else -> accent.copy(alpha = 0.35f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onInspect3D != null) Modifier.clickable(onClick = onInspect3D) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CardArtworkImage(
                resId = artRes,
                contentDescription = "${card.name} illustration",
                alpha = if (isUnlocked) 0.46f else 0.24f,
                tintFallback = cardTheme.baseTint,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                cardTheme.baseTint.copy(alpha = 0.93f),
                                cardTheme.baseTint.copy(alpha = 0.78f),
                                cardTheme.primaryColor.copy(alpha = 0.16f)
                            )
                        )
                    )
            )
            CardMotifOverlay(
                theme = cardTheme,
                alpha = if (isApex) 0.22f else 0.14f,
                modifier = Modifier.matchParentSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Framed Portrait Slab Thumbnail
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(92.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.8.dp, if (isApex) EgoGold else accent, RoundedCornerShape(10.dp))
                ) {
                    CardArtworkImage(
                        resId = artRes,
                        contentDescription = "${card.name} portrait",
                        alpha = if (isUnlocked) 1f else 0.72f,
                        tintFallback = cardTheme.baseTint,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to cardTheme.baseTint.copy(alpha = 0.35f),
                                    0.55f to Color.Transparent,
                                    1.0f to ObsidianPitch.copy(alpha = 0.92f)
                                )
                            )
                    )
                    Surface(
                        color = ObsidianPitch.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(3.dp)
                    ) {
                        Text(
                            text = if (isApex) "99★" else cardTheme.badgeTag.take(7),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = if (isApex) EgoGold else accent,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "${card.ovr}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        ),
                        color = if (isApex || card.rarity == CardRarity.WORLD_CLASS || card.rarity == CardRarity.GENIUS) {
                            EgoGold
                        } else {
                            TextPrimary
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                    )
                }

                // Info Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "#${card.jerseyNumber} ${card.name}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${card.title} • ${card.edition}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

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
                                    isUnlocked -> PitchEmerald.copy(alpha = 0.7f)
                                    else -> EgoGold
                                }
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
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
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        isInActiveDeck -> "IN DECK"
                                        isUnlocked -> "EQUIP"
                                        else -> "${card.unlockCost} EP"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when {
                                        isInActiveDeck -> NeonCyanAura
                                        isUnlocked -> PitchEmerald
                                        else -> EgoGold
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = card.playstyle.shortCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = card.rarity.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = card.rarity.badgeColor
                        )
                    }

                    Text(
                        text = "${card.weaponName} — ${card.weaponDesc}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatBadge("SHT", card.shoot, Modifier.weight(1f))
                        StatBadge("DRB", card.dribble, Modifier.weight(1f))
                        StatBadge("IQ", card.iq, Modifier.weight(1f))
                        StatBadge("COST", card.egoCost, Modifier.weight(1f), highlightColor = NeonCyanAura)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatBar(
    label: String,
    value: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val fraction = ((value - 50).toFloat() / 50f).coerceIn(0.15f, 1f)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                color = TextMuted
            )
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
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
        shape = RoundedCornerShape(6.dp),
        color = ObsidianPitch.copy(alpha = 0.78f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = TextMuted)
            Text(text = "$value", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = highlightColor)
        }
    }
}
