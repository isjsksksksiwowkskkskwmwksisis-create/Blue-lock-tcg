package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.CardPack
import com.example.model.CardRarity
import com.example.model.Playstyle
import com.example.model.StrikerCard

/**
 * Guarantees EVERY single striker card and booster pack renders bespoke, high-contrast artwork.
 */
object CardArtResolver {

    @DrawableRes
    fun artworkForCard(card: StrikerCard, isRival: Boolean = false): Int {
        val hash = (card.id.hashCode() and 0x7FFFFFFF) % 4
        // APEX 99 cards rotate across trophy-crown gold art plus playstyle-signature action art
        if (card.rarity == CardRarity.APEX_99 || card.ovr >= 99) {
            return when (hash) {
                0, 1 -> R.drawable.img_art_apex_99_1798200348993
                2 -> when (card.playstyle) {
                    Playstyle.SPATIAL -> R.drawable.img_art_spatial_1798200345573
                    Playstyle.SPEEDSTER -> R.drawable.img_art_speedster_1798200347533
                    Playstyle.PREDATOR -> R.drawable.img_art_predator_1798200347552
                    Playstyle.TRICKSTER -> R.drawable.img_art_trickster_1798200346857
                }
                else -> if (card.useCrimsonArt) {
                    R.drawable.img_striker_crimson
                } else {
                    R.drawable.img_striker_blue
                }
            }
        }
        if (isRival && card.playstyle == Playstyle.PREDATOR && hash % 2 == 0) {
            return R.drawable.img_art_predator_1798200347552
        }
        // Distribute across all 7 distinct card artworks by playstyle + variant hash
        return when (card.playstyle) {
            Playstyle.SPATIAL -> when (hash) {
                0, 1 -> R.drawable.img_art_spatial_1798200345573
                2 -> R.drawable.img_striker_blue
                else -> R.drawable.img_art_apex_99_1798200348993
            }
            Playstyle.SPEEDSTER -> when (hash) {
                0, 1 -> R.drawable.img_art_speedster_1798200347533
                2 -> R.drawable.img_striker_blue
                else -> R.drawable.img_art_spatial_1798200345573
            }
            Playstyle.PREDATOR -> when (hash) {
                0, 1 -> R.drawable.img_art_predator_1798200347552
                2 -> R.drawable.img_striker_crimson
                else -> R.drawable.img_art_apex_99_1798200348993
            }
            Playstyle.TRICKSTER -> when (hash) {
                0, 1 -> R.drawable.img_art_trickster_1798200346857
                2 -> R.drawable.img_striker_crimson
                else -> R.drawable.img_art_speedster_1798200347533
            }
        }
    }

    @DrawableRes
    fun artworkForPack(pack: CardPack): Int {
        return when (pack.packNumber) {
            17 -> R.drawable.img_art_predator_1798200347552   // NEL Bastard München
            18 -> R.drawable.img_art_trickster_1798200346857  // NEL PXG France
            19 -> R.drawable.img_art_spatial_1798200345573    // NEL Ubers Italy
            20 -> R.drawable.img_art_speedster_1798200347533  // NEL Manshine City
            21 -> R.drawable.img_striker_crimson              // NEL FC Barcha
            22 -> R.drawable.img_art_apex_99_1798200348993    // World Five Showcase
            23 -> R.drawable.img_striker_blue                 // U-20 World Cup: Japan
            24 -> R.drawable.img_art_apex_99_1798200348993    // U-20 World Cup: Champions
            else -> when (pack.featuredPlaystyle) {
                Playstyle.SPATIAL -> if (pack.packNumber % 2 == 0) R.drawable.img_striker_blue else R.drawable.img_art_spatial_1798200345573
                Playstyle.SPEEDSTER -> R.drawable.img_art_speedster_1798200347533
                Playstyle.PREDATOR -> if (pack.packNumber % 2 == 0) R.drawable.img_striker_crimson else R.drawable.img_art_predator_1798200347552
                Playstyle.TRICKSTER -> R.drawable.img_art_trickster_1798200346857
            }
        }
    }
}
