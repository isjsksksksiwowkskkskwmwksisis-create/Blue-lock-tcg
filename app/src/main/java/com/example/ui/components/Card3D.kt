package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CardRarity
import com.example.model.StrikerCard
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Card3DFrame(
    accentColor: Color,
    rarity: CardRarity,
    rotationX: Float = 0f,
    rotationY: Float = 0f,
    depthDp: Dp = 4.dp,
    cornerRadius: Dp = 14.dp,
    enableAmbientShimmer: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val infiniteTransition = rememberInfiniteTransition(label = "card_3d_foil")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    val normY = (rotationY / 28f).coerceIn(-1f, 1f)
    val normX = (rotationX / 28f).coerceIn(-1f, 1f)
    val slabOffsetX = (-normY * depthDp.value * 0.9f).dp
    val slabOffsetY = (depthDp.value + normX * depthDp.value * 0.7f).dp

    Box(modifier = modifier) {
        // 3D Card Drop Shadow + Physical Metallic Slab Edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = slabOffsetX, y = slabOffsetY)
                .graphicsLayer {
                    this.rotationX = rotationX
                    this.rotationY = rotationY
                    cameraDistance = 14f * density
                }
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.85f),
                            accentColor.copy(alpha = 0.55f),
                            when (rarity) {
                                CardRarity.APEX_99 -> EgoGold.copy(alpha = 0.95f)
                                CardRarity.GENIUS, CardRarity.WORLD_CLASS -> EgoGold.copy(alpha = 0.75f)
                                else -> MidnightTurf
                            }
                        )
                    )
                )
                .border(1.dp, accentColor.copy(alpha = 0.45f), shape)
        )

        // Primary 3D Card Face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    this.rotationX = rotationX
                    this.rotationY = rotationY
                    cameraDistance = 14f * density
                }
                .clip(shape)
        ) {
            content()

            // Specular & Holographic 3D Light Sweep reacting to tilt + ambient light
            val lightX = 0.5f + normY * 0.55f + if (enableAmbientShimmer) (sin(ambientPhase * 6.28318f) * 0.14f) else 0f
            val lightY = 0.45f - normX * 0.45f + if (enableAmbientShimmer) (cos(ambientPhase * 6.28318f) * 0.10f) else 0f
            val shineStrength = when (rarity) {
                CardRarity.APEX_99 -> 0.42f
                CardRarity.GENIUS -> 0.30f
                CardRarity.WORLD_CLASS -> 0.24f
                CardRarity.STRATUM -> 0.15f
                CardRarity.STARTER -> 0.09f
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * lightX, size.height * lightY)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = shineStrength * 0.85f),
                            rarity.badgeColor.copy(alpha = shineStrength * 0.65f),
                            accentColor.copy(alpha = shineStrength * 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.maxDimension * 0.85f
                    )
                )

                // Prismatic diagonal refraction ribbon for high-tier cards
                if (rarity != CardRarity.STARTER) {
                    val shift = (lightX - 0.5f) * size.width * 1.4f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = if (rarity == CardRarity.APEX_99) {
                                listOf(
                                    Color.Transparent,
                                    EgoGold.copy(alpha = shineStrength * 0.75f),
                                    Color.White.copy(alpha = shineStrength * 0.65f),
                                    NeonCyanAura.copy(alpha = shineStrength * 0.65f),
                                    EgoGold.copy(alpha = shineStrength * 0.45f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = shineStrength * 0.55f),
                                    NeonCyanAura.copy(alpha = shineStrength * 0.45f),
                                    EgoGold.copy(alpha = shineStrength * 0.35f),
                                    Color.Transparent
                                )
                            },
                            start = Offset(shift - size.width * 0.25f, 0f),
                            end = Offset(shift + size.width * 0.65f, size.height)
                        )
                    )
                }

                // Crisp top-edge bevel highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(12f, 2f),
                    end = Offset(size.width - 12f, 2f),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Composable
fun BlueLockCardBack(
    accentColor: Color = NeonCyanAura,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianPitch,
        border = BorderStroke(2.5.dp, accentColor.copy(alpha = 0.9f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ElectricCobalt.copy(alpha = 0.42f),
                            MidnightTurf,
                            ObsidianPitch
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.32f
                val pentagon = Path().apply {
                    for (i in 0 until 5) {
                        val angle = Math.toRadians((i * 72.0) - 90.0)
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = pentagon,
                    color = NeonCyanAura.copy(alpha = 0.7f),
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = r * 1.25f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BLUE LOCK PROJECT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = NeonCyanAura
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ObsidianPitch.copy(alpha = 0.9f))
                        .border(2.dp, EgoGold, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = EgoGold,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "EGOIST TCG",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun Card3DInspectDialog(
    card: StrikerCard,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val rotX = remember { Animatable(6f) }
    val rotY = remember { Animatable(-12f) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            card.playstyle.accentColor.copy(alpha = 0.26f),
                            MidnightTurf.copy(alpha = 0.97f),
                            ObsidianPitch
                        )
                    )
                )
                .testTag("card_3d_inspect_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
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
                            imageVector = Icons.Filled.Flip,
                            contentDescription = null,
                            tint = NeonCyanAura,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "3D STRIKER SHOWCASE",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyanAura
                            )
                            Text(
                                text = "Drag anywhere to tilt & spin 360°",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_3d_inspect_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close 3D viewer",
                            tint = TextPrimary
                        )
                    }
                }

                // Interactive Full-3D Card Stage
                val normalizedY = ((rotY.value % 360f) + 360f) % 360f
                val showBack = normalizedY in 90f..270f

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(card.id) {
                            detectDragGestures(
                                onDragEnd = {
                                    scope.launch {
                                        rotX.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        rotX.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                                    }
                                }
                            ) { _, dragAmount ->
                                scope.launch {
                                    rotY.snapTo(rotY.value + dragAmount.x * 0.45f)
                                    rotX.snapTo((rotX.value - dragAmount.y * 0.3f).coerceIn(-28f, 28f))
                                }
                            }
                        }
                ) {
                    if (showBack) {
                        Box(
                            modifier = Modifier
                                .width(248.dp)
                                .height(344.dp)
                                .graphicsLayer {
                                    this.rotationX = rotX.value
                                    this.rotationY = rotY.value + 180f
                                    cameraDistance = 14f * density
                                }
                        ) {
                            BlueLockCardBack(
                                accentColor = card.playstyle.accentColor,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        StrikerCardCompact(
                            card = card,
                            isSelected = true,
                            tiltX = rotX.value,
                            tiltY = rotY.value,
                            depthDp = 7.dp,
                            modifier = Modifier
                                .width(248.dp)
                                .height(344.dp)
                        )
                    }
                }

                // Card Details + Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "#${card.jerseyNumber} ${card.name} — ${card.title}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${card.rarity.label} • ${card.weaponName}: ${card.weaponDesc}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val targetY = if (showBack) 0f else 180f
                                    rotY.animateTo(
                                        targetValue = targetY,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                    rotX.animateTo(0f, spring())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonCyanAura.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("flip_3d_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Flip,
                                contentDescription = null,
                                tint = NeonCyanAura,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FLIP 3D",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyanAura
                            )
                        }

                        if (actionLabel != null && onActionClick != null) {
                            Button(
                                onClick = {
                                    onActionClick()
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCobalt,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("inspect_3d_action_button")
                            ) {
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderDim),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("DONE", color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
