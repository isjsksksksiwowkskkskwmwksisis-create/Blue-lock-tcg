package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardPack
import com.example.model.CardRarity
import com.example.model.StrikerCard
import com.example.ui.theme.EgoGold
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BoosterPackPouch(
    pack: CardPack,
    ownedCount: Int,
    totalInPack: Int,
    modifier: Modifier = Modifier,
    tearProgress: Float = 0f,
    showTearLine: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pack_foil_shimmer")
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )

    val pouchShape = RoundedCornerShape(18.dp)
    val packTheme = CardThemeResolver.forPack(pack)
    val isSpecialSeries = pack.packNumber >= 17

    Box(modifier = modifier) {
        Surface(
            shape = pouchShape,
            color = packTheme.baseTint,
            border = BorderStroke(
                width = if (isSpecialSeries) 2.4.dp else 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(packTheme.primaryColor, packTheme.secondaryColor, packTheme.foilColor)
                )
            ),
            tonalElevation = 10.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Foil pouch artwork background
                CardArtworkImage(
                    resId = CardArtResolver.artworkForPack(pack),
                    contentDescription = "${pack.name} booster pack art",
                    alpha = 0.72f,
                    tintFallback = packTheme.baseTint,
                    modifier = Modifier.fillMaxSize()
                )

                // Deep club-themed metallic gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    packTheme.primaryColor.copy(alpha = 0.38f),
                                    packTheme.baseTint.copy(alpha = 0.70f),
                                    ObsidianPitch.copy(alpha = 0.90f),
                                    packTheme.secondaryColor.copy(alpha = 0.30f)
                                )
                            )
                        )
                )

                // Distinct club/arc geometric foil motif
                CardMotifOverlay(
                    theme = packTheme,
                    alpha = if (isSpecialSeries) 0.34f else 0.22f,
                    modifier = Modifier.fillMaxSize()
                )

                // Animated holographic diagonal foil sweep
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width * shimmerShift
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.16f),
                                packTheme.foilColor.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            start = Offset(startX - size.width * 0.35f, 0f),
                            end = Offset(startX + size.width * 0.25f, size.height)
                        )
                    )
                }

                // Top & bottom foil crimp texture bars
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    FoilCrimpStrip(accentColor = packTheme.primaryColor, isTop = true)
                    FoilCrimpStrip(accentColor = packTheme.secondaryColor, isTop = false)
                }

                // Pouch Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ObsidianPitch.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, packTheme.primaryColor.copy(alpha = 0.85f))
                        ) {
                            Text(
                                text = packTheme.badgeTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = if (isSpecialSeries) EgoGold else packTheme.primaryColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = ObsidianPitch.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EgoGold.copy(alpha = 0.72f))
                        ) {
                            Text(
                                text = "$ownedCount/$totalInPack",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EgoGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Center Emblem & Title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            packTheme.primaryColor.copy(alpha = 0.45f),
                                            ObsidianPitch.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                                .border(2.2.dp, packTheme.foilColor, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (isSpecialSeries) EgoGold else packTheme.primaryColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Text(
                            text = when {
                                pack.packNumber >= 22 -> "WORLD CUP • 99 APEX"
                                pack.packNumber >= 17 -> "NEO EGOIST LEAGUE"
                                else -> "PACK #${pack.packNumber.toString().padStart(2, '0')} • BLUE LOCK"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (isSpecialSeries) EgoGold else NeonCyanAura
                        )

                        Text(
                            text = pack.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = pack.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = packTheme.foilColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Footer Info Pill
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = pack.featuredStars,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Surface(
                            color = pack.accentColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, pack.accentColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = EgoGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${pack.cardsPerPack} CARDS • ${pack.cost} EP",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Interactive Tear Line near top foil seam (for swipe-to-open stage)
                if (showTearLine) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp)
                    ) {
                        val y = size.height / 2f
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                        )
                        val cutEnd = (size.width * tearProgress.coerceIn(0f, 1f))
                        if (cutEnd > 0f) {
                            drawLine(
                                color = NeonCyanAura,
                                start = Offset(0f, y),
                                end = Offset(cutEnd, y),
                                strokeWidth = 8f
                            )
                            drawCircle(
                                color = EgoGold,
                                radius = 12f,
                                center = Offset(cutEnd, y)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoilCrimpStrip(accentColor: Color, isTop: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .background(
                Brush.verticalGradient(
                    colors = if (isTop) {
                        listOf(accentColor.copy(alpha = 0.45f), ObsidianPitch.copy(alpha = 0.7f))
                    } else {
                        listOf(ObsidianPitch.copy(alpha = 0.7f), accentColor.copy(alpha = 0.45f))
                    }
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 10.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 2f
                )
                x += step
            }
        }
    }
}

@Composable
fun HoloStrikerCardFrame(
    card: StrikerCard,
    isSelected: Boolean = false,
    tiltX: Float = -4f,
    tiltY: Float = 0f,
    depthDp: androidx.compose.ui.unit.Dp = 5.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    StrikerCardCompact(
        card = card,
        isSelected = isSelected,
        tiltX = tiltX,
        tiltY = tiltY,
        depthDp = depthDp,
        onClick = onClick,
        modifier = modifier
    )
}
