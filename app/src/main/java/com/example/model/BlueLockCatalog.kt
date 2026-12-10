package com.example.model

import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PredatorColor
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.SpatialColor
import com.example.ui.theme.SpeedsterColor
import com.example.ui.theme.TricksterColor
import kotlin.random.Random

object BlueLockCatalog {
    const val RANDOM_PACK_COST = 100

    val STARTER_DECK_IDS: List<String> = listOf(
        "isagi_11",
        "bachira_8",
        "chigiri_44",
        "kunigami_50",
        "raichi_22",
        "gagamaru_99",
        "niko_82",
        "zantetsu_21"
    )

    val packs: List<CardPack> = listOf(
        CardPack(
            id = "pack_01",
            packNumber = 1,
            name = "Team Z Awakening",
            subtitle = "Building 5 Stratum Survivors",
            description = "Core Team Z strikers discovering their ego weapons in the First Selection.",
            cost = 60,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = ElectricCobalt,
            featuredStars = "Isagi • Bachira • Kunigami",
            guaranteedTierLabel = "10 Cards • 1+ Stratum",
            tierWeightMultiplier = 1
        ),
        CardPack(
            id = "pack_02",
            packNumber = 2,
            name = "First Selection Rivals",
            subtitle = "Teams W, X, Y & Z Clash",
            description = "Early stratum tacticians, iron markers, and twin-wing attackers.",
            cost = 75,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = SpatialColor,
            featuredStars = "Niko • Wanima • Okawa",
            guaranteedTierLabel = "10 Cards • 1+ Stratum",
            tierWeightMultiplier = 1
        ),
        CardPack(
            id = "pack_03",
            packNumber = 3,
            name = "Team V Prodigies",
            subtitle = "Undefeated Stratum V Force",
            description = "Trapping geniuses, chameleon copycats, and zero-acceleration sprinters.",
            cost = 90,
            featuredPlaystyle = Playstyle.TRICKSTER,
            accentColor = TricksterColor,
            featuredStars = "Nagi • Reo • Zantetsu",
            guaranteedTierLabel = "10 Cards • World Class Chance",
            tierWeightMultiplier = 2
        ),
        CardPack(
            id = "pack_04",
            packNumber = 4,
            name = "Second Selection 3v3",
            subtitle = "Rivalry Battle Evolutions",
            description = "High-synergy chemical reaction variants forged in 3v3 and 4v4 elimination.",
            cost = 110,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = NeonCyanAura,
            featuredStars = "Isagi • Nagi • Barou",
            guaranteedTierLabel = "10 Cards • Boosted Synergy",
            tierWeightMultiplier = 2
        ),
        CardPack(
            id = "pack_05",
            packNumber = 5,
            name = "Villain King's Dominion",
            subtitle = "Shoei Barou's Dark Reign",
            description = "Explosive chop dribbles, long-range lightning drives, and predatory finishers.",
            cost = 125,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = RivalCrimson,
            featuredStars = "Barou • Kunigami • Raichi",
            guaranteedTierLabel = "10 Cards • Heavy Shooters",
            tierWeightMultiplier = 3
        ),
        CardPack(
            id = "pack_06",
            packNumber = 6,
            name = "Top 6 Third Selection",
            subtitle = "Blue Lock Elite Aces",
            description = "Shadow assassins, gyro-shot dribblers, and precision wingers of the Top 6.",
            cost = 140,
            featuredPlaystyle = Playstyle.TRICKSTER,
            accentColor = PitchEmerald,
            featuredStars = "Karasu • Otoya • Yukimiya",
            guaranteedTierLabel = "10 Cards • Elite Stratum+",
            tierWeightMultiplier = 3
        ),
        CardPack(
            id = "pack_07",
            packNumber = 7,
            name = "Metavision Tacticians",
            subtitle = "4D Spatial Dominance",
            description = "Field-scanning maestros who read every off-ball movement before it happens.",
            cost = 155,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = NeonCyanAura,
            featuredStars = "Isagi • Hiori • Niko",
            guaranteedTierLabel = "10 Cards • High IQ Units",
            tierWeightMultiplier = 4
        ),
        CardPack(
            id = "pack_08",
            packNumber = 8,
            name = "Godspeed Dribblers",
            subtitle = "Red Panther & Monster Pace",
            description = "Breakneck acceleration, ginga rhythm dribbles, and planetary orbit overlaps.",
            cost = 155,
            featuredPlaystyle = Playstyle.SPEEDSTER,
            accentColor = SpeedsterColor,
            featuredStars = "Chigiri • Bachira • Kurona",
            guaranteedTierLabel = "10 Cards • Speedster Surge",
            tierWeightMultiplier = 4
        ),
        CardPack(
            id = "pack_09",
            packNumber = 9,
            name = "Big Bang Chaos",
            subtitle = "Penalty Box Instinct",
            description = "Acrobatic bicycle volleys, wild reflex saves, and unstoppable instinct goals.",
            cost = 175,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = PredatorColor,
            featuredStars = "Shidou • Gagamaru • Tokimitsu",
            guaranteedTierLabel = "10 Cards • World Class Boost",
            tierWeightMultiplier = 5
        ),
        CardPack(
            id = "pack_10",
            packNumber = 10,
            name = "Puppeteer #1",
            subtitle = "Rin Itoshi's Destroyer Flow",
            description = "Cold-blooded curved trivelas and berserk destroyer-mode breakthroughs.",
            cost = 190,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = ElectricCobalt,
            featuredStars = "Rin • Aryu • Nanase",
            guaranteedTierLabel = "10 Cards • High World Class",
            tierWeightMultiplier = 5
        ),
        CardPack(
            id = "pack_11",
            packNumber = 11,
            name = "Blue Lock Eleven",
            subtitle = "National U-20 Pitch Starters",
            description = "Official Blue Lock XI match editions forged under the packed stadium lights.",
            cost = 210,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = NeonCyanAura,
            featuredStars = "Isagi • Rin • Nagi • Barou",
            guaranteedTierLabel = "10 Cards • 2+ High Tier",
            tierWeightMultiplier = 6
        ),
        CardPack(
            id = "pack_12",
            packNumber = 12,
            name = "Japan U-20 Iron Wall",
            subtitle = "Oliver Aiku & Defense Quartet",
            description = "Flow-state sweepers, shadow fullbacks, and counter-attacking U-20 stars.",
            cost = 225,
            featuredPlaystyle = Playstyle.TRICKSTER,
            accentColor = PitchEmerald,
            featuredStars = "Aiku • Sendou • Darai",
            guaranteedTierLabel = "10 Cards • Defensive Masters",
            tierWeightMultiplier = 6
        ),
        CardPack(
            id = "pack_13",
            packNumber = 13,
            name = "New Gen World XI",
            subtitle = "Global Prodigy Showcase",
            description = "World-renowned prodigies wielding Kaiser Impact, Zombie Dribble & Beautiful Destruction.",
            cost = 260,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = EgoGold,
            featuredStars = "Sae • Kaiser • Lorenzo",
            guaranteedTierLabel = "10 Cards • New Gen XI Odds",
            tierWeightMultiplier = 8
        ),
        CardPack(
            id = "pack_14",
            packNumber = 14,
            name = "Neo Egoist: Bastard",
            subtitle = "German Stratum Rationalism",
            description = "Bastard München's hyper-rational strikers led by Noel Noa and Kaiser.",
            cost = 280,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = RivalCrimson,
            featuredStars = "Noa • Kaiser • Isagi • Ness",
            guaranteedTierLabel = "10 Cards • World Class+",
            tierWeightMultiplier = 9
        ),
        CardPack(
            id = "pack_15",
            packNumber = 15,
            name = "Neo Egoist: PXG & City",
            subtitle = "French & English Stratum Titans",
            description = "Godspeed sprinters, contrarian prodigies, and creative freestyle masters.",
            cost = 310,
            featuredPlaystyle = Playstyle.SPEEDSTER,
            accentColor = TricksterColor,
            featuredStars = "Loki • Charles • Lavinho • Agi",
            guaranteedTierLabel = "10 Cards • Elite Master Odds",
            tierWeightMultiplier = 10
        ),
        CardPack(
            id = "pack_16",
            packNumber = 16,
            name = "World #1 Master Pack",
            subtitle = "Ultimate Flow Championship",
            description = "Peak evolution foil editions of the strongest egoists on Earth.",
            cost = 350,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = EgoGold,
            featuredStars = "Noa • Snuffy • Chris • Sae • Rin",
            guaranteedTierLabel = "10 Cards • Max World/Gen XI",
            tierWeightMultiplier = 12
        )
    )

    private val coreCards: List<StrikerCard> = listOf(
        StrikerCard(
            id = "isagi_11",
            jerseyNumber = 11,
            name = "Yoichi Isagi",
            title = "Heart of Blue Lock",
            playstyle = Playstyle.SPATIAL,
            rarity = CardRarity.STRATUM,
            ovr = 88,
            shoot = 86,
            dribble = 79,
            iq = 95,
            egoCost = 2,
            weaponName = "Direct Shot",
            weaponDesc = "+4 Power when chaining after another card & +20% Flow.",
            unlockCost = 0,
            packId = "pack_01",
            edition = "Team Z Awakening"
        ),
        StrikerCard(
            id = "bachira_8",
            jerseyNumber = 8,
            name = "Meguru Bachira",
            title = "Monster Dribbler",
            playstyle = Playstyle.SPEEDSTER,
            rarity = CardRarity.STRATUM,
            ovr = 87,
            shoot = 81,
            dribble = 95,
            iq = 84,
            egoCost = 2,
            weaponName = "Monster Trance",
            weaponDesc = "+3 Breakthrough Power & generates +1 Ego Energy.",
            unlockCost = 0,
            packId = "pack_01",
            edition = "Team Z Awakening"
        ),
        StrikerCard(
            id = "chigiri_44",
            jerseyNumber = 44,
            name = "Hyoma Chigiri",
            title = "Red Panther",
            playstyle = Playstyle.SPEEDSTER,
            rarity = CardRarity.STRATUM,
            ovr = 86,
            shoot = 84,
            dribble = 92,
            iq = 80,
            egoCost = 2,
            weaponName = "44° Panther Snipe",
            weaponDesc = "+3 Attack Power & +2 Momentum if score is tied or behind.",
            unlockCost = 0,
            useCrimsonArt = true,
            packId = "pack_08",
            edition = "Godspeed Dribblers"
        ),
        StrikerCard(
            id = "kunigami_50",
            jerseyNumber = 50,
            name = "Rensuke Kunigami",
            title = "Wild Card Hero",
            playstyle = Playstyle.PREDATOR,
            rarity = CardRarity.STARTER,
            ovr = 85,
            shoot = 91,
            dribble = 76,
            iq = 77,
            egoCost = 3,
            weaponName = "Lefty Knuckleball",
            weaponDesc = "+4 Raw Shot Power in direct striker clashes.",
            unlockCost = 0,
            packId = "pack_01",
            edition = "Team Z Awakening"
        ),
        StrikerCard(
            id = "raichi_22",
            jerseyNumber = 22,
            name = "Jingo Raichi",
            title = "Sexy Football",
            playstyle = Playstyle.PREDATOR,
            rarity = CardRarity.STARTER,
            ovr = 80,
            shoot = 78,
            dribble = 77,
            iq = 81,
            egoCost = 1,
            weaponName = "Man-Mark Press",
            weaponDesc = "Low cost disruptor: reduces rival power by 2 & +15% Flow.",
            unlockCost = 0,
            packId = "pack_02",
            edition = "First Selection Rivals"
        ),
        StrikerCard(
            id = "gagamaru_99",
            jerseyNumber = 99,
            name = "Gin Gagamaru",
            title = "Wild Instinct",
            playstyle = Playstyle.TRICKSTER,
            rarity = CardRarity.STARTER,
            ovr = 82,
            shoot = 79,
            dribble = 78,
            iq = 83,
            egoCost = 1,
            weaponName = "Acrobatic Reflex",
            weaponDesc = "+3 Counter Power & shields against rival breakthroughs.",
            unlockCost = 0,
            packId = "pack_09",
            edition = "Big Bang Chaos"
        ),
        StrikerCard(
            id = "niko_82",
            jerseyNumber = 82,
            name = "Ikki Niko",
            title = "Watchtower",
            playstyle = Playstyle.SPATIAL,
            rarity = CardRarity.STARTER,
            ovr = 81,
            shoot = 74,
            dribble = 78,
            iq = 91,
            egoCost = 1,
            weaponName = "Vision Intercept",
            weaponDesc = "Grants +1 Ego Energy & +2 Momentum for your next striker.",
            unlockCost = 0,
            packId = "pack_02",
            edition = "First Selection Rivals"
        ),
        StrikerCard(
            id = "zantetsu_21",
            jerseyNumber = 21,
            name = "Zantetsu Tsurugi",
            title = "Explosive Burst",
            playstyle = Playstyle.SPEEDSTER,
            rarity = CardRarity.STARTER,
            ovr = 81,
            shoot = 83,
            dribble = 84,
            iq = 70,
            egoCost = 2,
            weaponName = "Zero-Acceleration",
            weaponDesc = "+3 Attack Power on Round 1 or 2 blitz plays.",
            unlockCost = 0,
            packId = "pack_03",
            edition = "Team V Prodigies"
        ),
        StrikerCard(
            id = "reo_14",
            jerseyNumber = 14,
            name = "Reo Mikage",
            title = "The Chameleon",
            playstyle = Playstyle.TRICKSTER,
            rarity = CardRarity.STRATUM,
            ovr = 87,
            shoot = 83,
            dribble = 86,
            iq = 90,
            egoCost = 2,
            weaponName = "99% Copy",
            weaponDesc = "Copies rival's playstyle bonus & grants +25% Flow Gauge.",
            unlockCost = 180,
            packId = "pack_03",
            edition = "Team V Prodigies"
        ),
        StrikerCard(
            id = "nagi_7",
            jerseyNumber = 7,
            name = "Seishiro Nagi",
            title = "Lazy Prodigy",
            playstyle = Playstyle.TRICKSTER,
            rarity = CardRarity.WORLD_CLASS,
            ovr = 91,
            shoot = 92,
            dribble = 88,
            iq = 85,
            egoCost = 3,
            weaponName = "5-Stage Volley",
            weaponDesc = "+5 Volley Power when Flow Gauge is 50% or higher.",
            unlockCost = 260,
            packId = "pack_03",
            edition = "Team V Prodigies"
        ),
        StrikerCard(
            id = "barou_13",
            jerseyNumber = 13,
            name = "Shoei Barou",
            title = "The King",
            playstyle = Playstyle.PREDATOR,
            rarity = CardRarity.WORLD_CLASS,
            ovr = 91,
            shoot = 95,
            dribble = 86,
            iq = 79,
            egoCost = 3,
            weaponName = "Villain Chop",
            weaponDesc = "Devours Momentum for double bonus & +5 Strike Power.",
            unlockCost = 260,
            useCrimsonArt = true,
            packId = "pack_05",
            edition = "Villain King's Dominion"
        ),
        StrikerCard(
            id = "karasu_69",
            jerseyNumber = 69,
            name = "Tabito Karasu",
            title = "The Assassin",
            playstyle = Playstyle.SPATIAL,
            rarity = CardRarity.STRATUM,
            ovr = 88,
            shoot = 82,
            dribble = 87,
            iq = 93,
            egoCost = 2,
            weaponName = "Weak-Point Feint",
            weaponDesc = "Neutralizes rival trait advantage & +3 Tactical Power.",
            unlockCost = 220,
            packId = "pack_06",
            edition = "Top 6 Third Selection"
        ),
        StrikerCard(
            id = "shidou_99",
            jerseyNumber = 99,
            name = "Ryusei Shidou",
            title = "Big Bang Demon",
            playstyle = Playstyle.PREDATOR,
            rarity = CardRarity.WORLD_CLASS,
            ovr = 93,
            shoot = 96,
            dribble = 85,
            iq = 82,
            egoCost = 4,
            weaponName = "Dragon Drive",
            weaponDesc = "+7 Penalty Box Power & +30% Flow on every strike.",
            unlockCost = 360,
            useCrimsonArt = true,
            packId = "pack_09",
            edition = "Big Bang Chaos"
        ),
        StrikerCard(
            id = "rin_1",
            jerseyNumber = 1,
            name = "Rin Itoshi",
            title = "Blue Lock #1",
            playstyle = Playstyle.PREDATOR,
            rarity = CardRarity.WORLD_CLASS,
            ovr = 94,
            shoot = 96,
            dribble = 91,
            iq = 94,
            egoCost = 4,
            weaponName = "Puppeteer Curve",
            weaponDesc = "+5 Curve Power & steals +1 Ego Energy on clash win.",
            unlockCost = 420,
            useCrimsonArt = true,
            packId = "pack_10",
            edition = "Puppeteer #1"
        ),
        StrikerCard(
            id = "sae_10",
            jerseyNumber = 10,
            name = "Sae Itoshi",
            title = "New Gen World XI",
            playstyle = Playstyle.SPATIAL,
            rarity = CardRarity.GENIUS,
            ovr = 96,
            shoot = 90,
            dribble = 96,
            iq = 98,
            egoCost = 4,
            weaponName = "Beautiful Destruction",
            weaponDesc = "+6 Metavision Power, +2 Ego Energy, +35% Flow Gauge.",
            unlockCost = 550,
            packId = "pack_13",
            edition = "New Gen World XI"
        )
    )

    private data class ArchetypeSeed(
        val name: String,
        val jersey: Int,
        val playstyle: Playstyle,
        val weaponBase: String,
        val crimson: Boolean
    )

    private val archetypeRoster = listOf(
        ArchetypeSeed("Yoichi Isagi", 11, Playstyle.SPATIAL, "Direct Volley", false),
        ArchetypeSeed("Meguru Bachira", 8, Playstyle.SPEEDSTER, "Monster Ginga", false),
        ArchetypeSeed("Hyoma Chigiri", 44, Playstyle.SPEEDSTER, "Golden Zone Cut", true),
        ArchetypeSeed("Rensuke Kunigami", 50, Playstyle.PREDATOR, "Wild Card Strike", false),
        ArchetypeSeed("Seishiro Nagi", 7, Playstyle.TRICKSTER, "Zero-Touch Trap", false),
        ArchetypeSeed("Reo Mikage", 14, Playstyle.TRICKSTER, "Chameleon Mirror", false),
        ArchetypeSeed("Shoei Barou", 13, Playstyle.PREDATOR, "Stealth Chop", true),
        ArchetypeSeed("Rin Itoshi", 1, Playstyle.PREDATOR, "Berserk Trivela", true),
        ArchetypeSeed("Sae Itoshi", 10, Playstyle.SPATIAL, "Passive Elastico", false),
        ArchetypeSeed("Ryusei Shidou", 99, Playstyle.PREDATOR, "Reflex Bicycle", true),
        ArchetypeSeed("Tabito Karasu", 69, Playstyle.SPATIAL, "Hand-Check Feint", false),
        ArchetypeSeed("Eita Otoya", 9, Playstyle.SPEEDSTER, "Ninja Blindside", false),
        ArchetypeSeed("Kenyu Yukimiya", 5, Playstyle.SPEEDSTER, "1v1 Gyro Shot", false),
        ArchetypeSeed("Yo Hiori", 23, Playstyle.SPATIAL, "Reflexive Whip", false),
        ArchetypeSeed("Ranze Kurona", 16, Playstyle.SPEEDSTER, "Planet Hotline", false),
        ArchetypeSeed("Oliver Aiku", 2, Playstyle.TRICKSTER, "Snake Interception", false),
        ArchetypeSeed("Gin Gagamaru", 99, Playstyle.TRICKSTER, "Bear-Claw Parry", false),
        ArchetypeSeed("Ikki Niko", 82, Playstyle.SPATIAL, "Watchtower Sweep", false),
        ArchetypeSeed("Jyubei Aryu", 2, Playstyle.TRICKSTER, "Glamorous Reach", false),
        ArchetypeSeed("Aoshi Tokimitsu", 3, Playstyle.PREDATOR, "Unlimited Stamina", false),
        ArchetypeSeed("Zantetsu Tsurugi", 21, Playstyle.SPEEDSTER, "Turbo Left Cut", false),
        ArchetypeSeed("Jingo Raichi", 22, Playstyle.PREDATOR, "Iron Pressing", false),
        ArchetypeSeed("Nijiro Nanase", 30, Playstyle.SPATIAL, "Ambidextrous Link", false),
        ArchetypeSeed("Shuto Sendou", 11, Playstyle.PREDATOR, "Ace Poacher", true),
        ArchetypeSeed("Michael Kaiser", 10, Playstyle.PREDATOR, "Kaiser Impact", true),
        ArchetypeSeed("Alexis Ness", 8, Playstyle.TRICKSTER, "Magician Orbit", false),
        ArchetypeSeed("Don Lorenzo", 2, Playstyle.TRICKSTER, "Zombie Dribble", false),
        ArchetypeSeed("Julian Loki", 17, Playstyle.SPEEDSTER, "Godspeed Blink", false),
        ArchetypeSeed("Charles Chevalier", 32, Playstyle.SPATIAL, "Contrarian Laser", false),
        ArchetypeSeed("Noel Noa", 9, Playstyle.PREDATOR, "Machine Precision", true),
        ArchetypeSeed("Lavinho", 10, Playstyle.SPEEDSTER, "Butterfly Samba", false),
        ArchetypeSeed("Chris Prince", 7, Playstyle.PREDATOR, "Knuckle Prime", true),
        ArchetypeSeed("Marc Snuffy", 1, Playstyle.SPATIAL, "Crown Tactics", false),
        ArchetypeSeed("Agi", 9, Playstyle.TRICKSTER, "Doctor Aerial", false),
        ArchetypeSeed("Jin Kiyora", 21, Playstyle.TRICKSTER, "Borderline Shot", false)
    )

    private val tacticalPrefixes = listOf(
        "Awakened", "Flow State", "Metavision", "Egoist", "Chemical",
        "Predator Eye", "Zero-Step", "Destroyer", "Phantom", "Apex",
        "Overdrive", "Shadow", "Hyper", "Blitz", "Mirage",
        "Devouring", "Final", "Tactical", "Counter", "Golden",
        "Vanguard", "Phantom", "Striker", "Royal", "Crimson",
        "Cobalt", "Lightning", "Reflex", "Master", "World"
    )

    private val variantModes = listOf(
        "Form", "Drive", "Phase", "Burst", "Pulse",
        "Edge", "Mode", "Core", "Shift", "Peak"
    )

    val allCards: List<StrikerCard> by lazy { buildAll800Cards() }

    private fun buildAll800Cards(): List<StrikerCard> {
        val result = ArrayList<StrikerCard>(800)
        result.addAll(coreCards)

        // Track how many cards each pack already has from coreCards
        val countPerPack = mutableMapOf<String, Int>()
        coreCards.forEach { card ->
            countPerPack[card.packId] = (countPerPack[card.packId] ?: 0) + 1
        }

        var nextSeq = coreCards.size + 1 // starts at 16 -> bl_016..bl_800
        for (pack in packs) {
            val existingInPack = countPerPack[pack.id] ?: 0
            val needed = 50 - existingInPack
            for (slot in 0 until needed) {
                val cardId = "bl_${nextSeq.toString().padStart(3, '0')}"
                val seedIdx = (pack.packNumber * 11 + slot * 3) % archetypeRoster.size
                val seed = archetypeRoster[seedIdx]
                val prefix = tacticalPrefixes[(pack.packNumber * 7 + slot) % tacticalPrefixes.size]
                val mode = variantModes[(slot + pack.packNumber) % variantModes.size]

                // Distribute rarities cleanly per pack tier (50 cards per pack)
                val rarity = when {
                    slot < 24 - (pack.packNumber / 2) -> CardRarity.STARTER
                    slot < 41 - (pack.packNumber / 4) -> CardRarity.STRATUM
                    slot < 48 -> CardRarity.WORLD_CLASS
                    else -> CardRarity.GENIUS
                }

                val packBoost = (pack.packNumber - 1) / 3
                val rarityBase = when (rarity) {
                    CardRarity.STARTER -> 74
                    CardRarity.STRATUM -> 81
                    CardRarity.WORLD_CLASS -> 88
                    CardRarity.GENIUS -> 93
                }
                val ovr = (rarityBase + packBoost + (slot % 4)).coerceIn(72, 99)

                val style = if (slot % 4 == 0) pack.featuredPlaystyle else seed.playstyle
                val shoot = when (style) {
                    Playstyle.PREDATOR -> (ovr + 4).coerceAtMost(99)
                    Playstyle.SPATIAL -> (ovr - 1).coerceAtLeast(70)
                    Playstyle.SPEEDSTER -> (ovr - 2).coerceAtLeast(70)
                    Playstyle.TRICKSTER -> (ovr).coerceAtMost(98)
                }
                val dribble = when (style) {
                    Playstyle.SPEEDSTER -> (ovr + 4).coerceAtMost(99)
                    Playstyle.TRICKSTER -> (ovr + 2).coerceAtMost(99)
                    Playstyle.PREDATOR -> (ovr - 4).coerceAtLeast(68)
                    Playstyle.SPATIAL -> (ovr - 2).coerceAtLeast(70)
                }
                val iq = when (style) {
                    Playstyle.SPATIAL -> (ovr + 5).coerceAtMost(99)
                    Playstyle.TRICKSTER -> (ovr + 2).coerceAtMost(99)
                    Playstyle.PREDATOR -> (ovr - 3).coerceAtLeast(68)
                    Playstyle.SPEEDSTER -> (ovr - 2).coerceAtLeast(70)
                }

                val egoCost = when (rarity) {
                    CardRarity.STARTER -> if (slot % 2 == 0) 1 else 2
                    CardRarity.STRATUM -> 2
                    CardRarity.WORLD_CLASS -> if (slot % 3 == 0) 4 else 3
                    CardRarity.GENIUS -> 4
                }

                val unlockCost = when (rarity) {
                    CardRarity.STARTER -> 90 + (pack.packNumber * 5)
                    CardRarity.STRATUM -> 160 + (pack.packNumber * 8)
                    CardRarity.WORLD_CLASS -> 280 + (pack.packNumber * 12)
                    CardRarity.GENIUS -> 480 + (pack.packNumber * 15)
                }

                val weaponBonus = when (rarity) {
                    CardRarity.STARTER -> 2
                    CardRarity.STRATUM -> 3
                    CardRarity.WORLD_CLASS -> 5
                    CardRarity.GENIUS -> 7
                }

                val weaponName = "$prefix ${seed.weaponBase}"
                val weaponDesc = when (style) {
                    Playstyle.SPATIAL -> "+$weaponBonus Tactical Power, +15% Flow & +1 Momentum."
                    Playstyle.SPEEDSTER -> "+$weaponBonus Breakthrough Power & +1 Ego Energy on blitz."
                    Playstyle.PREDATOR -> "+$weaponBonus Finisher Power & +20% Flow on strike."
                    Playstyle.TRICKSTER -> "+$weaponBonus Counter Power & disrupts rival trait."
                }

                result.add(
                    StrikerCard(
                        id = cardId,
                        jerseyNumber = seed.jersey,
                        name = seed.name,
                        title = "$prefix $mode",
                        playstyle = style,
                        rarity = rarity,
                        ovr = ovr,
                        shoot = shoot,
                        dribble = dribble,
                        iq = iq,
                        egoCost = egoCost,
                        weaponName = weaponName,
                        weaponDesc = weaponDesc,
                        unlockCost = unlockCost,
                        useCrimsonArt = seed.crimson || (style == Playstyle.PREDATOR && slot % 2 == 0),
                        packId = pack.id,
                        edition = pack.name
                    )
                )
                nextSeq++
            }
        }
        return result
    }

    private val cardMap: Map<String, StrikerCard> by lazy {
        allCards.associateBy { it.id }
    }

    private val cardsByPackMap: Map<String, List<StrikerCard>> by lazy {
        allCards.groupBy { it.packId }
    }

    fun getCard(id: String): StrikerCard = cardMap[id] ?: allCards.first()

    fun getCardsForPack(packId: String): List<StrikerCard> = cardsByPackMap[packId].orEmpty()

    fun openRandomPack(
        alreadyUnlockedIds: Set<String>,
        random: Random = Random.Default
    ): PackOpeningResult {
        val chosenPack = packs[random.nextInt(packs.size)]
        return openPack(
            pack = chosenPack,
            alreadyUnlockedIds = alreadyUnlockedIds,
            random = random,
            paidCostEp = RANDOM_PACK_COST,
            isRandomPackDraw = true
        )
    }

    fun openPack(
        pack: CardPack,
        alreadyUnlockedIds: Set<String>,
        random: Random = Random.Default,
        paidCostEp: Int = pack.cost,
        isRandomPackDraw: Boolean = false
    ): PackOpeningResult {
        val packPool = getCardsForPack(pack.id).ifEmpty { allCards.take(50) }
        val chosen = mutableListOf<StrikerCard>()
        val chosenIds = mutableSetOf<String>()

        repeat(pack.cardsPerPack) { slotIndex ->
            // Slots 4 and 9 guarantee Stratum or higher; higher packs boost World Class / Genius
            val targetRarity = rollRarityForSlot(pack, slotIndex, random)
            val candidates = packPool.filter { it.rarity == targetRarity && it.id !in chosenIds }
                .ifEmpty { packPool.filter { it.id !in chosenIds } }
                .ifEmpty { allCards.filter { it.id !in chosenIds } }

            val picked = candidates[random.nextInt(candidates.size)]
            chosen.add(picked)
            chosenIds.add(picked.id)
        }

        val entries = chosen.map { card ->
            val isDupe = card.id in alreadyUnlockedIds
            PackPullEntry(
                card = card,
                isDuplicate = isDupe,
                refundEp = if (isDupe) card.rarity.dupeRefundEp else 0
            )
        }

        val totalRefund = entries.sumOf { it.refundEp }
        return PackOpeningResult(
            pack = pack,
            pulls = entries,
            totalDupeRefundEp = totalRefund,
            netCostEp = paidCostEp - totalRefund,
            paidCostEp = paidCostEp,
            isRandomPackDraw = isRandomPackDraw
        )
    }

    private fun rollRarityForSlot(pack: CardPack, slotIndex: Int, random: Random): CardRarity {
        val roll = random.nextInt(100)
        val mult = pack.tierWeightMultiplier
        val geniusChance = (2 + mult).coerceAtMost(22)
        val worldClassChance = (10 + mult * 2).coerceAtMost(38)

        return when {
            roll < geniusChance -> CardRarity.GENIUS
            roll < geniusChance + worldClassChance -> CardRarity.WORLD_CLASS
            slotIndex == 4 || slotIndex == pack.cardsPerPack - 1 -> CardRarity.STRATUM
            roll < geniusChance + worldClassChance + 40 -> CardRarity.STRATUM
            else -> CardRarity.STARTER
        }
    }
}
