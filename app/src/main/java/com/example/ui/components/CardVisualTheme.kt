package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.CardPack
import com.example.model.CardRarity
import com.example.model.Playstyle
import com.example.model.StrikerCard
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PredatorColor
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.SpatialColor
import com.example.ui.theme.SpeedsterColor
import com.example.ui.theme.TricksterColor
import kotlin.math.cos
import kotlin.math.sin

enum class CardMotif {
    DIAGONAL_BLADES,
    LIGHTNING_CHEVRONS,
    TACTICAL_GRID,
    VELOCITY_RAYS,
    SAMBA_WAVES,
    CROWN_PRISM,
    SUNBURST_CREST,
    TROPHY_AURA,
    HEX_MESH
}

data class CardVisualTheme(
    val badgeTag: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val foilColor: Color,
    val baseTint: Color,
    val motif: CardMotif
)

object CardThemeResolver {

    fun forPackId(packId: String, fallbackAccent: Color = NeonCyanAura): CardVisualTheme {
        return when (packId) {
            // Neo Egoist League (NEL) — distinct European club kits
            "pack_14", "pack_17" -> CardVisualTheme(
                badgeTag = "NEL • BM",
                primaryColor = RivalCrimson,
                secondaryColor = EgoGold,
                foilColor = Color(0xFFFF8A65),
                baseTint = Color(0xFF1F0A0F),
                motif = CardMotif.DIAGONAL_BLADES
            )
            "pack_18" -> CardVisualTheme(
                badgeTag = "NEL • PXG",
                primaryColor = TricksterColor,
                secondaryColor = NeonCyanAura,
                foilColor = Color(0xFFFF5EC4),
                baseTint = Color(0xFF120B24),
                motif = CardMotif.LIGHTNING_CHEVRONS
            )
            "pack_15" -> CardVisualTheme(
                badgeTag = "NEL • ELITE",
                primaryColor = TricksterColor,
                secondaryColor = SpeedsterColor,
                foilColor = NeonCyanAura,
                baseTint = Color(0xFF0E1426),
                motif = CardMotif.LIGHTNING_CHEVRONS
            )
            "pack_19" -> CardVisualTheme(
                badgeTag = "NEL • UBR",
                primaryColor = SpatialColor,
                secondaryColor = Color(0xFFDCE6F2),
                foilColor = NeonCyanAura,
                baseTint = Color(0xFF0B1926),
                motif = CardMotif.TACTICAL_GRID
            )
            "pack_20" -> CardVisualTheme(
                badgeTag = "NEL • MSC",
                primaryColor = SpeedsterColor,
                secondaryColor = Color(0xFF7BE8FF),
                foilColor = Color(0xFF69F0AE),
                baseTint = Color(0xFF071E1D),
                motif = CardMotif.VELOCITY_RAYS
            )
            "pack_21" -> CardVisualTheme(
                badgeTag = "NEL • FCB",
                primaryColor = PitchEmerald,
                secondaryColor = EgoGold,
                foilColor = Color(0xFFFFCA28),
                baseTint = Color(0xFF091E16),
                motif = CardMotif.SAMBA_WAVES
            )

            // World Five & U-20 World Cup Series
            "pack_22" -> CardVisualTheme(
                badgeTag = "WORLD FIVE",
                primaryColor = EgoGold,
                secondaryColor = RivalCrimson,
                foilColor = Color(0xFFFFE082),
                baseTint = Color(0xFF1C1408),
                motif = CardMotif.CROWN_PRISM
            )
            "pack_23" -> CardVisualTheme(
                badgeTag = "WC • JPN",
                primaryColor = NeonCyanAura,
                secondaryColor = Color.White,
                foilColor = ElectricCobalt,
                baseTint = Color(0xFF06162B),
                motif = CardMotif.SUNBURST_CREST
            )
            "pack_24" -> CardVisualTheme(
                badgeTag = "WC CHAMP",
                primaryColor = EgoGold,
                secondaryColor = NeonCyanAura,
                foilColor = Color(0xFFFFF59D),
                baseTint = Color(0xFF1A1506),
                motif = CardMotif.TROPHY_AURA
            )

            // World Master / New Gen XI
            "pack_13", "pack_16" -> CardVisualTheme(
                badgeTag = if (packId == "pack_13") "GEN XI" else "WORLD #1",
                primaryColor = EgoGold,
                secondaryColor = NeonCyanAura,
                foilColor = Color(0xFFFFE57F),
                baseTint = Color(0xFF19130A),
                motif = CardMotif.CROWN_PRISM
            )

            // U-20 & National Blue Lock Eleven
            "pack_11", "pack_12" -> CardVisualTheme(
                badgeTag = if (packId == "pack_11") "BL XI" else "U-20 DEF",
                primaryColor = if (packId == "pack_11") NeonCyanAura else PitchEmerald,
                secondaryColor = ElectricCobalt,
                foilColor = Color.White,
                baseTint = Color(0xFF071625),
                motif = CardMotif.SUNBURST_CREST
            )

            // Destroyer / Chaos / Villain Series
            "pack_05", "pack_09", "pack_10" -> CardVisualTheme(
                badgeTag = when (packId) {
                    "pack_05" -> "VILLAIN"
                    "pack_09" -> "CHAOS"
                    else -> "DESTROYER"
                },
                primaryColor = if (packId == "pack_10") ElectricCobalt else PredatorColor,
                secondaryColor = if (packId == "pack_10") NeonCyanAura else RivalCrimson,
                foilColor = EgoGold,
                baseTint = Color(0xFF1A0A10),
                motif = CardMotif.DIAGONAL_BLADES
            )

            // Early Blue Lock Selections
            "pack_01", "pack_02" -> CardVisualTheme(
                badgeTag = if (packId == "pack_01") "TEAM Z" else "STRATUM",
                primaryColor = fallbackAccent,
                secondaryColor = NeonCyanAura,
                foilColor = ElectricCobalt,
                baseTint = MidnightTurf,
                motif = CardMotif.HEX_MESH
            )
            "pack_03", "pack_06" -> CardVisualTheme(
                badgeTag = if (packId == "pack_03") "TEAM V" else "TOP 6",
                primaryColor = fallbackAccent,
                secondaryColor = if (packId == "pack_03") NeonCyanAura else EgoGold,
                foilColor = Color.White,
                baseTint = Color(0xFF121024),
                motif = CardMotif.SAMBA_WAVES
            )
            "pack_04", "pack_07" -> CardVisualTheme(
                badgeTag = if (packId == "pack_04") "2ND SEL" else "METAVISION",
                primaryColor = NeonCyanAura,
                secondaryColor = ElectricCobalt,
                foilColor = Color(0xFFB3E5FC),
                baseTint = Color(0xFF061522),
                motif = CardMotif.TACTICAL_GRID
            )
            "pack_08" -> CardVisualTheme(
                badgeTag = "GODSPEED",
                primaryColor = SpeedsterColor,
                secondaryColor = NeonCyanAura,
                foilColor = Color(0xFFA7FFEB),
                baseTint = Color(0xFF071B18),
                motif = CardMotif.VELOCITY_RAYS
            )
            else -> CardVisualTheme(
                badgeTag = "BLUE LOCK",
                primaryColor = fallbackAccent,
                secondaryColor = NeonCyanAura,
                foilColor = EgoGold,
                baseTint = ObsidianPitch,
                motif = CardMotif.HEX_MESH
            )
        }
    }

    fun forCard(card: StrikerCard): CardVisualTheme {
        val base = forPackId(card.packId, fallbackAccent = card.playstyle.accentColor)
        return if (card.rarity == CardRarity.APEX_99 || card.ovr >= 99) {
            base.copy(
                badgeTag = "${base.badgeTag} • 99",
                primaryColor = EgoGold,
                secondaryColor = base.primaryColor,
                foilColor = Color(0xFFFFF59D)
            )
        } else if (card.playstyle == Playstyle.PREDATOR && base.motif == CardMotif.HEX_MESH) {
            base.copy(motif = CardMotif.DIAGONAL_BLADES)
        } else {
            base
        }
    }

    fun forPack(pack: CardPack): CardVisualTheme = forPackId(pack.id, pack.accentColor)
}

/**
 * Draws a crisp, lightweight club/arc geometric texture across a card or booster pouch.
 */
@Composable
fun CardMotifOverlay(
    theme: CardVisualTheme,
    alpha: Float = 0.22f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val primary = theme.primaryColor.copy(alpha = alpha)
        val secondary = theme.secondaryColor.copy(alpha = alpha * 0.72f)

        when (theme.motif) {
            CardMotif.DIAGONAL_BLADES -> {
                rotate(degrees = -24f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                    for (i in -2..3) {
                        val x = i * (w * 0.28f)
                        drawRect(
                            color = if (i % 2 == 0) primary else secondary,
                            topLeft = Offset(x, -h * 0.3f),
                            size = Size(w * 0.08f, h * 1.6f)
                        )
                    }
                }
            }
            CardMotif.LIGHTNING_CHEVRONS -> {
                val stroke = Stroke(width = 3.2f)
                for (i in 0..3) {
                    val y = h * (0.16f + i * 0.22f)
                    val path = Path().apply {
                        moveTo(0f, y + h * 0.08f)
                        lineTo(w * 0.5f, y - h * 0.04f)
                        lineTo(w, y + h * 0.08f)
                    }
                    drawPath(path = path, color = if (i % 2 == 0) primary else secondary, style = stroke)
                }
            }
            CardMotif.TACTICAL_GRID -> {
                val step = (w / 5f).coerceAtLeast(24f)
                var x = step
                while (x < w) {
                    drawLine(primary, Offset(x, 0f), Offset(x, h), strokeWidth = 1.4f)
                    x += step
                }
                var y = step
                while (y < h) {
                    drawLine(secondary, Offset(0f, y), Offset(w, y), strokeWidth = 1.4f)
                    y += step
                }
                drawCircle(
                    color = primary,
                    radius = w * 0.28f,
                    center = Offset(w * 0.5f, h * 0.44f),
                    style = Stroke(width = 2.2f)
                )
            }
            CardMotif.VELOCITY_RAYS -> {
                val origin = Offset(-w * 0.1f, h * 0.85f)
                for (i in 0..6) {
                    val targetY = h * (i / 6f)
                    drawLine(
                        color = if (i % 2 == 0) primary else secondary,
                        start = origin,
                        end = Offset(w * 1.1f, targetY - h * 0.18f),
                        strokeWidth = 3f
                    )
                }
            }
            CardMotif.SAMBA_WAVES -> {
                val stroke = Stroke(width = 3.2f)
                for (i in 0..3) {
                    val yBase = h * (0.2f + i * 0.2f)
                    val path = Path().apply {
                        moveTo(0f, yBase)
                        cubicTo(w * 0.28f, yBase - 24f, w * 0.72f, yBase + 24f, w, yBase - 6f)
                    }
                    drawPath(path, color = if (i % 2 == 0) primary else secondary, style = stroke)
                }
            }
            CardMotif.CROWN_PRISM -> {
                val cx = w * 0.5f
                val cy = h * 0.40f
                val r = w.coerceAtMost(h) * 0.36f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.82f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.82f, cy)
                    close()
                }
                drawPath(diamond, color = primary, style = Stroke(width = 3f))
                drawLine(secondary, Offset(0f, cy), Offset(w, cy), strokeWidth = 1.6f)
                drawLine(secondary, Offset(cx, 0f), Offset(cx, h), strokeWidth = 1.6f)
            }
            CardMotif.SUNBURST_CREST -> {
                val center = Offset(w * 0.5f, h * 0.35f)
                val maxR = h.coerceAtLeast(w) * 0.9f
                for (i in 0 until 12) {
                    val angle = Math.toRadians((i * 30).toDouble())
                    drawLine(
                        color = if (i % 2 == 0) primary else secondary,
                        start = center,
                        end = Offset(
                            center.x + (cos(angle) * maxR).toFloat(),
                            center.y + (sin(angle) * maxR).toFloat()
                        ),
                        strokeWidth = 2.6f
                    )
                }
            }
            CardMotif.TROPHY_AURA -> {
                val center = Offset(w * 0.5f, h * 0.38f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.foilColor.copy(alpha = alpha * 1.1f), Color.Transparent),
                        center = center,
                        radius = w * 0.65f
                    ),
                    center = center,
                    radius = w * 0.65f
                )
                drawCircle(primary, radius = w * 0.34f, center = center, style = Stroke(width = 2.6f))
                drawCircle(secondary, radius = w * 0.44f, center = center, style = Stroke(width = 1.8f))
            }
            CardMotif.HEX_MESH -> {
                val cx = w * 0.5f
                val cy = h * 0.42f
                val r = w.coerceAtMost(h) * 0.30f
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val angle = Math.toRadians((i * 60.0) - 30.0)
                        val px = cx + (cos(angle) * r).toFloat()
                        val py = cy + (sin(angle) * r).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hex, color = primary, style = Stroke(width = 2.5f))
                drawPath(
                    path = Path().apply {
                        moveTo(0f, h * 0.25f)
                        lineTo(w * 0.25f, 0f)
                    },
                    color = secondary,
                    style = Stroke(width = 2.5f)
                )
            }
        }
    }
}
