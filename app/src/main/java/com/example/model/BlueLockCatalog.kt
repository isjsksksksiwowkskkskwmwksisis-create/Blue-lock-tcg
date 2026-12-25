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
        ),
        CardPack(
            id = "pack_17",
            packNumber = 17,
            name = "NEL: Bastard München",
            subtitle = "Neo Egoist League • German Club",
            description = "Kaiser Impact, Metavision Isagi, Noel Noa & Kurona planet overlaps in full NEL editions.",
            cost = 320,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = RivalCrimson,
            featuredStars = "Kaiser • Isagi • Noa • Ness • Grim",
            guaranteedTierLabel = "10 Cards • 99 Apex Chance",
            tierWeightMultiplier = 12
        ),
        CardPack(
            id = "pack_18",
            packNumber = 18,
            name = "NEL: PXG France",
            subtitle = "Neo Egoist League • French Club",
            description = "Dual-ace chaos uniting Destroyer Rin, Dragon Drive Shidou, Charles & Godspeed Loki.",
            cost = 330,
            featuredPlaystyle = Playstyle.SPEEDSTER,
            accentColor = TricksterColor,
            featuredStars = "Loki • Rin • Shidou • Charles",
            guaranteedTierLabel = "10 Cards • 99 Apex Chance",
            tierWeightMultiplier = 13
        ),
        CardPack(
            id = "pack_19",
            packNumber = 19,
            name = "NEL: Ubers Italy",
            subtitle = "Neo Egoist League • Italian Club",
            description = "Marc Snuffy's invincible blueprint protecting King Barou, Lorenzo, Aiku & Niko.",
            cost = 330,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = SpatialColor,
            featuredStars = "Snuffy • Barou • Lorenzo • Aiku",
            guaranteedTierLabel = "10 Cards • 99 Apex Chance",
            tierWeightMultiplier = 13
        ),
        CardPack(
            id = "pack_20",
            packNumber = 20,
            name = "NEL: Manshine City",
            subtitle = "Neo Egoist League • English Club",
            description = "Physical perfection led by Chris Prince, Golden Zone Chigiri, Nagi, Reo & Agi.",
            cost = 320,
            featuredPlaystyle = Playstyle.SPEEDSTER,
            accentColor = SpeedsterColor,
            featuredStars = "Prince • Chigiri • Nagi • Reo",
            guaranteedTierLabel = "10 Cards • 99 Apex Chance",
            tierWeightMultiplier = 12
        ),
        CardPack(
            id = "pack_21",
            packNumber = 21,
            name = "NEL: FC Barcha",
            subtitle = "Neo Egoist League • Spanish Club",
            description = "Lavinho's butterfly freestyle blended with Monster Bachira, Otoya & Kiyora flair.",
            cost = 320,
            featuredPlaystyle = Playstyle.TRICKSTER,
            accentColor = PitchEmerald,
            featuredStars = "Lavinho • Bachira • Otoya • Kiyora",
            guaranteedTierLabel = "10 Cards • 99 Apex Chance",
            tierWeightMultiplier = 12
        ),
        CardPack(
            id = "pack_22",
            packNumber = 22,
            name = "World Five Showcase",
            subtitle = "International Superstars",
            description = "The untouchable World Five invaders: Luna, Blake, Dada Silva, Cavazos & Loki.",
            cost = 360,
            featuredPlaystyle = Playstyle.PREDATOR,
            accentColor = EgoGold,
            featuredStars = "Luna • Blake • Silva • Cavazos",
            guaranteedTierLabel = "10 Cards • Boosted 99 Apex",
            tierWeightMultiplier = 14
        ),
        CardPack(
            id = "pack_23",
            packNumber = 23,
            name = "U-20 World Cup: Japan",
            subtitle = "World Cup Stage • Blue Lock XI",
            description = "Japan's U-20 World Cup squad awakened under global stadium spotlights.",
            cost = 380,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = NeonCyanAura,
            featuredStars = "Isagi • Rin • Sae • Nagi • Barou",
            guaranteedTierLabel = "10 Cards • High 99 Apex Odds",
            tierWeightMultiplier = 15
        ),
        CardPack(
            id = "pack_24",
            packNumber = 24,
            name = "U-20 World Cup: Champions",
            subtitle = "Grand Final • All-99 Crown Set",
            description = "Ultimate U-20 World Cup champion foil editions & sovereign 99 Apex icons.",
            cost = 420,
            featuredPlaystyle = Playstyle.SPATIAL,
            accentColor = EgoGold,
            featuredStars = "Noa • Snuffy • Kaiser • Sae • Rin",
            guaranteedTierLabel = "10 Cards • Max 99 Apex Odds",
            tierWeightMultiplier = 16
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
        ArchetypeSeed("Jin Kiyora", 21, Playstyle.TRICKSTER, "Borderline Shot", false),
        // World Five, NEL & U-20 World Cup Additions (total = 48 unique players -> 2 APEX 99 cards per pack!)
        ArchetypeSeed("Leonardo Luna", 11, Playstyle.TRICKSTER, "Royal Elastico", false),
        ArchetypeSeed("Adam Blake", 9, Playstyle.PREDATOR, "Goal Junkie Strike", true),
        ArchetypeSeed("Dada Silva", 4, Playstyle.PREDATOR, "Aerial Hammer", true),
        ArchetypeSeed("Pablo Cavazos", 7, Playstyle.SPATIAL, "Golden Curve", false),
        ArchetypeSeed("Benedikt Grim", 8, Playstyle.SPEEDSTER, "Death Step Dash", false),
        ArchetypeSeed("Erik Gesner", 11, Playstyle.SPEEDSTER, "German Cutback", false),
        ArchetypeSeed("Drago", 15, Playstyle.PREDATOR, "Ubers Spear", true),
        ArchetypeSeed("Kazuma Niou", 5, Playstyle.PREDATOR, "Doberman Press", false),
        ArchetypeSeed("Miroku Darai", 4, Playstyle.TRICKSTER, "Shadow Fullback", false),
        ArchetypeSeed("Teppei Neru", 3, Playstyle.SPEEDSTER, "Blitz Interception", false),
        ArchetypeSeed("Kento Cho", 18, Playstyle.SPEEDSTER, "U-20 Long Stride", false),
        ArchetypeSeed("Itsuki Wakatsuki", 19, Playstyle.SPATIAL, "Pivot Anchor", false),
        ArchetypeSeed("Gen Fukaku", 12, Playstyle.TRICKSTER, "U-20 Iron Glove", false)
    )

    private val tacticalPrefixes = listOf(
        "Awakened", "Flow State", "Metavision", "Egoist", "Chemical",
        "Predator Eye", "Zero-Step", "Destroyer", "Phantom", "Apex",
        "Overdrive", "Shadow", "Hyper", "Blitz", "Mirage",
        "Devouring", "Final", "Tactical", "Counter", "Golden",
        "Vanguard", "World Cup", "NEL", "Royal", "Crimson",
        "Cobalt", "Lightning", "Reflex", "Master", "World"
    )

    private val variantModes = listOf(
        "Form", "Drive", "Phase", "Burst", "Pulse",
        "Edge", "Mode", "Core", "Shift", "Peak"
    )

    val allCards: List<StrikerCard> by lazy { buildAllCards() }

    private fun buildAllCards(): List<StrikerCard> {
        val result = ArrayList<StrikerCard>(packs.size * 50)
        result.addAll(coreCards)

        // Track how many cards each pack already has from coreCards
        val countPerPack = mutableMapOf<String, Int>()
        coreCards.forEach { card ->
            countPerPack[card.packId] = (countPerPack[card.packId] ?: 0) + 1
        }

        // First assign EXACTLY 1 dedicated 99 OVR APEX_99 card for EVERY player in archetypeRoster (48 players across 24 packs = 2 per pack)
        var apexCounter = 1
        val apexCountPerPack = mutableMapOf<String, Int>()
        archetypeRoster.forEachIndexed { idx, seed ->
            val pack = packs[idx % packs.size]
            val slug = seed.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")
            val apexId = "apex99_${apexCounter.toString().padStart(2, '0')}_$slug"
            val apexShoot = when (seed.playstyle) {
                Playstyle.PREDATOR -> 99
                Playstyle.SPATIAL -> 97
                Playstyle.SPEEDSTER -> 96
                Playstyle.TRICKSTER -> 97
            }
            val apexDribble = when (seed.playstyle) {
                Playstyle.SPEEDSTER -> 99
                Playstyle.TRICKSTER -> 99
                Playstyle.PREDATOR -> 95
                Playstyle.SPATIAL -> 96
            }
            val apexIq = when (seed.playstyle) {
                Playstyle.SPATIAL -> 99
                Playstyle.TRICKSTER -> 97
                Playstyle.PREDATOR -> 95
                Playstyle.SPEEDSTER -> 95
            }

            result.add(
                StrikerCard(
                    id = apexId,
                    jerseyNumber = seed.jersey,
                    name = seed.name,
                    title = "World Cup 99 Apex",
                    playstyle = seed.playstyle,
                    rarity = CardRarity.APEX_99,
                    ovr = 99,
                    shoot = apexShoot,
                    dribble = apexDribble,
                    iq = apexIq,
                    egoCost = 3,
                    weaponName = "APEX ${seed.weaponBase}",
                    weaponDesc = "+10 Sovereign Power, +40% Flow & dominates World Cup clashes.",
                    unlockCost = 750,
                    useCrimsonArt = seed.crimson,
                    packId = pack.id,
                    edition = pack.name
                )
            )
            countPerPack[pack.id] = (countPerPack[pack.id] ?: 0) + 1
            apexCountPerPack[pack.id] = (apexCountPerPack[pack.id] ?: 0) + 1
            apexCounter++
        }

        // Fill remaining slots so EVERY pack has exactly 50 cards (24 * 50 = 1,200 cards total)
        var nextSeq = coreCards.size + 1
        for (pack in packs) {
            val existingInPack = countPerPack[pack.id] ?: 0
            val needed = 50 - existingInPack
            for (slot in 0 until needed) {
                val cardId = "bl_${nextSeq.toString().padStart(4, '0')}"
                val seedIdx = (pack.packNumber * 11 + slot * 3) % archetypeRoster.size
                val seed = archetypeRoster[seedIdx]
                val prefix = tacticalPrefixes[(pack.packNumber * 7 + slot) % tacticalPrefixes.size]
                val mode = variantModes[(slot + pack.packNumber) % variantModes.size]

                // Distribute rarities cleanly per pack tier
                val rarity = when {
                    slot < 20 - (pack.packNumber / 3) -> CardRarity.STARTER
                    slot < 36 - (pack.packNumber / 5) -> CardRarity.STRATUM
                    slot < 44 -> CardRarity.WORLD_CLASS
                    else -> CardRarity.GENIUS
                }

                val packBoost = (pack.packNumber - 1) / 3
                val rarityBase = when (rarity) {
                    CardRarity.STARTER -> 74
                    CardRarity.STRATUM -> 81
                    CardRarity.WORLD_CLASS -> 88
                    CardRarity.GENIUS -> 93
                    CardRarity.APEX_99 -> 99
                }
                val ovr = (rarityBase + packBoost + (slot % 4)).coerceIn(72, 98)

                val style = if (slot % 4 == 0) pack.featuredPlaystyle else seed.playstyle
                val shoot = when (style) {
                    Playstyle.PREDATOR -> (ovr + 4).coerceAtMost(98)
                    Playstyle.SPATIAL -> (ovr - 1).coerceAtLeast(70)
                    Playstyle.SPEEDSTER -> (ovr - 2).coerceAtLeast(70)
                    Playstyle.TRICKSTER -> ovr.coerceAtMost(97)
                }
                val dribble = when (style) {
                    Playstyle.SPEEDSTER -> (ovr + 4).coerceAtMost(98)
                    Playstyle.TRICKSTER -> (ovr + 2).coerceAtMost(98)
                    Playstyle.PREDATOR -> (ovr - 4).coerceAtLeast(68)
                    Playstyle.SPATIAL -> (ovr - 2).coerceAtLeast(70)
                }
                val iq = when (style) {
                    Playstyle.SPATIAL -> (ovr + 5).coerceAtMost(98)
                    Playstyle.TRICKSTER -> (ovr + 2).coerceAtMost(98)
                    Playstyle.PREDATOR -> (ovr - 3).coerceAtLeast(68)
                    Playstyle.SPEEDSTER -> (ovr - 2).coerceAtLeast(70)
                }

                val egoCost = when (rarity) {
                    CardRarity.STARTER -> if (slot % 2 == 0) 1 else 2
                    CardRarity.STRATUM -> 2
                    CardRarity.WORLD_CLASS -> if (slot % 3 == 0) 4 else 3
                    CardRarity.GENIUS -> 4
                    CardRarity.APEX_99 -> 3
                }

                val unlockCost = when (rarity) {
                    CardRarity.STARTER -> 90 + (pack.packNumber * 5)
                    CardRarity.STRATUM -> 160 + (pack.packNumber * 8)
                    CardRarity.WORLD_CLASS -> 280 + (pack.packNumber * 10)
                    CardRarity.GENIUS -> 480 + (pack.packNumber * 12)
                    CardRarity.APEX_99 -> 750
                }

                val weaponBonus = when (rarity) {
                    CardRarity.STARTER -> 2
                    CardRarity.STRATUM -> 3
                    CardRarity.WORLD_CLASS -> 5
                    CardRarity.GENIUS -> 7
                    CardRarity.APEX_99 -> 10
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

    val allArchetypePlayerNames: List<String> by lazy {
        archetypeRoster.map { it.name }
    }

    fun getCard(id: String): StrikerCard = cardMap[id] ?: allCards.first()

    fun getCardsForPack(packId: String): List<StrikerCard> = cardsByPackMap[packId].orEmpty()

    fun openRandomPack(
        alreadyUnlockedIds: Set<String>,
        random: Random = Random.Default,
        usedFreeCharge: Boolean = false
    ): PackOpeningResult {
        val chosenPack = packs[random.nextInt(packs.size)]
        return openPack(
            pack = chosenPack,
            alreadyUnlockedIds = alreadyUnlockedIds,
            random = random,
            paidCostEp = if (usedFreeCharge) 0 else RANDOM_PACK_COST,
            isRandomPackDraw = true,
            usedFreeCharge = usedFreeCharge
        )
    }

    fun openPack(
        pack: CardPack,
        alreadyUnlockedIds: Set<String>,
        random: Random = Random.Default,
        paidCostEp: Int = pack.cost,
        isRandomPackDraw: Boolean = false,
        usedFreeCharge: Boolean = false
    ): PackOpeningResult {
        val packPool = getCardsForPack(pack.id).ifEmpty { allCards.take(50) }
        val chosen = mutableListOf<StrikerCard>()
        val chosenIds = mutableSetOf<String>()

        repeat(pack.cardsPerPack) { slotIndex ->
            val targetRarity = rollRarityForSlot(pack, slotIndex, random)
            val candidates = packPool.filter { it.rarity == targetRarity && it.id !in chosenIds }
                .ifEmpty { packPool.filter { it.id !in chosenIds } }
                .ifEmpty { allCards.filter { it.id !in chosenIds } }

            val picked = candidates[random.nextInt(candidates.size)]
            chosen.add(picked)
            chosenIds.add(picked.id)
        }

        // Money (EP) ONLY comes from missions -> zero duplicate EP refunds
        val entries = chosen.map { card ->
            val isDupe = card.id in alreadyUnlockedIds
            PackPullEntry(
                card = card,
                isDuplicate = isDupe,
                refundEp = 0
            )
        }

        val effectiveCost = if (usedFreeCharge) 0 else paidCostEp
        return PackOpeningResult(
            pack = pack,
            pulls = entries,
            totalDupeRefundEp = 0,
            netCostEp = effectiveCost,
            paidCostEp = effectiveCost,
            isRandomPackDraw = isRandomPackDraw,
            usedFreeCharge = usedFreeCharge
        )
    }

    private fun rollRarityForSlot(pack: CardPack, slotIndex: Int, random: Random): CardRarity {
        val roll = random.nextInt(100)
        val mult = pack.tierWeightMultiplier
        val apexChance = if (pack.packNumber >= 17) (4 + mult / 2).coerceAtMost(14) else (2 + mult / 3).coerceAtMost(7)
        val geniusChance = (3 + mult).coerceAtMost(20)
        val worldClassChance = (10 + mult * 2).coerceAtMost(35)

        return when {
            roll < apexChance -> CardRarity.APEX_99
            roll < apexChance + geniusChance -> CardRarity.GENIUS
            roll < apexChance + geniusChance + worldClassChance -> CardRarity.WORLD_CLASS
            slotIndex == 4 || slotIndex == pack.cardsPerPack - 1 -> CardRarity.STRATUM
            roll < apexChance + geniusChance + worldClassChance + 35 -> CardRarity.STRATUM
            else -> CardRarity.STARTER
        }
    }

    private fun pickCardId(
        playerName: String,
        preferredRarity: CardRarity? = null,
        fallbackId: String = "isagi_11"
    ): String {
        val matches = allCards.filter { it.name.equals(playerName, ignoreCase = true) }
        if (matches.isEmpty()) return fallbackId
        val picked = preferredRarity?.let { rarity ->
            matches.firstOrNull { it.rarity == rarity }
        } ?: matches.maxByOrNull { it.ovr }
        return picked?.id ?: fallbackId
    }

    val rivals: List<RivalStratum> by lazy {
        listOf(
            // ── TIER 1: SELECTION BOTS ────────────────────────────────────────
            RivalStratum(
                id = "rival_team_z_niko",
                title = "Ikki Niko's Watchtower",
                subtitle = "First Selection • Team Y Tactician",
                description = "High-IQ defensive web anchored by Niko's spatial reading and counter traps.",
                difficultyLabel = "ROOKIE",
                recommendedOvr = 77,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 12L,
                accentColor = SpatialColor,
                tier = BotTier.SELECTION,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"I'm the eyes controlling this entire pitch.\"",
                lineupCardIds = listOf(
                    "niko_82",
                    pickCardId("Nijiro Nanase", CardRarity.STARTER),
                    "raichi_22",
                    "gagamaru_99",
                    pickCardId("Yoichi Isagi", CardRarity.STARTER),
                    pickCardId("Ikki Niko", CardRarity.STRATUM),
                    pickCardId("Zantetsu Tsurugi", CardRarity.STARTER)
                )
            ),
            RivalStratum(
                id = "rival_team_x_barou",
                title = "King Barou's Team X",
                subtitle = "First Selection • Solo Tyrant",
                description = "Every pass funnels to the King. Heavy Predator power shots right out of the gate.",
                difficultyLabel = "ROOKIE+",
                recommendedOvr = 79,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 15L,
                accentColor = PredatorColor,
                tier = BotTier.SELECTION,
                tactic = BotTactic.AGGRESSIVE,
                botQuote = "\"I am the King! Pass the ball and kneel!\"",
                lineupCardIds = listOf(
                    "kunigami_50",
                    "raichi_22",
                    pickCardId("Shoei Barou", CardRarity.STRATUM),
                    pickCardId("Aoshi Tokimitsu", CardRarity.STARTER),
                    "zantetsu_21",
                    pickCardId("Shuto Sendou", CardRarity.STARTER),
                    "barou_13"
                )
            ),
            RivalStratum(
                id = "rival_team_v",
                title = "Team V Prodigies",
                subtitle = "First Selection • Building 5 Boss",
                description = "Undefeated stratum leaders combining Zantetsu's burst, Reo's copy, and Nagi's trapping.",
                difficultyLabel = "CHALLENGER",
                recommendedOvr = 81,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 18L,
                accentColor = TricksterColor,
                tier = BotTier.SELECTION,
                tactic = BotTactic.AGGRESSIVE,
                botQuote = "\"Scoring goals is way easier than studying, Reo.\"",
                lineupCardIds = listOf(
                    "zantetsu_21",
                    "reo_14",
                    "nagi_7",
                    "niko_82",
                    pickCardId("Seishiro Nagi", CardRarity.STRATUM),
                    pickCardId("Reo Mikage", CardRarity.STRATUM),
                    "raichi_22"
                )
            ),
            RivalStratum(
                id = "rival_red_panther_blitz",
                title = "Red Panther & Zantetsu",
                subtitle = "First Selection • Sprint Duo",
                description = "Supersonic Speedster squad designed to punish Predator decks with +20 Weakness hits.",
                difficultyLabel = "CHALLENGER",
                recommendedOvr = 82,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 20L,
                accentColor = SpeedsterColor,
                tier = BotTier.SELECTION,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"Blink once and my chains are already shattered.\"",
                lineupCardIds = listOf(
                    "chigiri_44",
                    "zantetsu_21",
                    pickCardId("Ranze Kurona", CardRarity.STARTER),
                    "bachira_8",
                    pickCardId("Eita Otoya", CardRarity.STRATUM),
                    pickCardId("Hyoma Chigiri", CardRarity.STRATUM),
                    "gagamaru_99"
                )
            ),

            // ── TIER 2: 2ND/3RD SELECTION & U-20 BOTS ─────────────────────────
            RivalStratum(
                id = "rival_second_sel",
                title = "King Barou's 3v3",
                subtitle = "Second Selection • Rivalry Clash",
                description = "Brute predator finishing paired with wild Kunigami knuckleballs and counter instincts.",
                difficultyLabel = "STRATUM",
                recommendedOvr = 84,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 24L,
                accentColor = RivalCrimson,
                tier = BotTier.ELITE,
                tactic = BotTactic.AGGRESSIVE,
                botQuote = "\"Devour the pitch or get swallowed by my shadow!\"",
                lineupCardIds = listOf(
                    "barou_13",
                    "chigiri_44",
                    "gagamaru_99",
                    "kunigami_50",
                    pickCardId("Nijiro Nanase", CardRarity.STRATUM),
                    pickCardId("Shoei Barou", CardRarity.WORLD_CLASS),
                    "isagi_11"
                )
            ),
            RivalStratum(
                id = "rival_bachira_monster",
                title = "Bachira's Monster Trance",
                subtitle = "Second Selection • Freestyle Chaos",
                description = "Unpredictable Trickster & Speedster rhythm dribblers who swarm the pitch cleanly.",
                difficultyLabel = "STRATUM+",
                recommendedOvr = 85,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 28L,
                accentColor = NeonCyanAura,
                tier = BotTier.ELITE,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"Wanna dance with my monster? Let's break their ankles!\"",
                lineupCardIds = listOf(
                    "bachira_8",
                    pickCardId("Meguru Bachira", CardRarity.WORLD_CLASS),
                    "reo_14",
                    pickCardId("Lavinho", CardRarity.STRATUM),
                    "nagi_7",
                    pickCardId("Jin Kiyora", CardRarity.STRATUM),
                    "chigiri_44"
                )
            ),
            RivalStratum(
                id = "rival_top6",
                title = "Top 6 Assassin Trio",
                subtitle = "Third Selection • Elite Gate",
                description = "Karasu's weak-point feints, Otoya's blindside runs, and Yukimiya's 1v1 Gyro drives.",
                difficultyLabel = "ELITE",
                recommendedOvr = 87,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 32L,
                accentColor = PitchEmerald,
                tier = BotTier.ELITE,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"We already found your squad's weakest link.\"",
                lineupCardIds = listOf(
                    "karasu_69",
                    pickCardId("Eita Otoya", CardRarity.WORLD_CLASS),
                    pickCardId("Kenyu Yukimiya", CardRarity.WORLD_CLASS),
                    "shidou_99",
                    "reo_14",
                    "chigiri_44",
                    pickCardId("Tabito Karasu", CardRarity.WORLD_CLASS)
                )
            ),
            RivalStratum(
                id = "rival_u20_defense",
                title = "Japan U-20 Iron Wall",
                subtitle = "National Match • Oliver Aiku's Fortress",
                description = "Aiku rotates damaged defenders out safely while Sendou & Gagamaru punish overextensions.",
                difficultyLabel = "U-20 BOSS",
                recommendedOvr = 88,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 36L,
                accentColor = PitchEmerald,
                tier = BotTier.ELITE,
                tactic = BotTactic.WALL,
                botQuote = "\"You strikers aren't getting a single clean shot past my flower.\"",
                lineupCardIds = listOf(
                    pickCardId("Oliver Aiku", CardRarity.WORLD_CLASS),
                    pickCardId("Shuto Sendou", CardRarity.WORLD_CLASS),
                    "gagamaru_99",
                    "niko_82",
                    pickCardId("Jyubei Aryu", CardRarity.STRATUM),
                    pickCardId("Oliver Aiku", CardRarity.STRATUM),
                    "sae_10"
                )
            ),

            // ── TIER 3: NEO EGOIST LEAGUE BOTS ────────────────────────────────
            RivalStratum(
                id = "rival_rin_flow",
                title = "Puppeteer #1 Flow",
                subtitle = "Blue Lock Eleven • Top Contender",
                description = "Rin Itoshi's destroyer curves supported by Metavision anchors Isagi & Hiori.",
                difficultyLabel = "WORLD CLASS",
                recommendedOvr = 90,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 42L,
                accentColor = ElectricCobalt,
                tier = BotTier.NEO_EGOIST,
                tactic = BotTactic.OVERDRIVE,
                botQuote = "\"Football is a warzone. Disappear like lukewarm trash.\"",
                lineupCardIds = listOf(
                    "rin_1",
                    pickCardId("Yo Hiori", CardRarity.WORLD_CLASS),
                    "nagi_7",
                    "karasu_69",
                    "isagi_11",
                    pickCardId("Jyubei Aryu", CardRarity.WORLD_CLASS),
                    pickCardId("Rin Itoshi", CardRarity.GENIUS)
                )
            ),
            RivalStratum(
                id = "rival_bastard_munchen",
                title = "Bastard München Blitz",
                subtitle = "Neo Egoist • German Rationalism",
                description = "Michael Kaiser's Kaiser Impact paired with Ness's magician orbits & Isagi's Metavision.",
                difficultyLabel = "WORLD CLASS",
                recommendedOvr = 91,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 46L,
                accentColor = RivalCrimson,
                tier = BotTier.NEO_EGOIST,
                tactic = BotTactic.AGGRESSIVE,
                botQuote = "\"Kneel before Kaiser Impact — everything else is irrational.\"",
                lineupCardIds = listOf(
                    pickCardId("Michael Kaiser", CardRarity.WORLD_CLASS),
                    pickCardId("Alexis Ness", CardRarity.WORLD_CLASS),
                    pickCardId("Yoichi Isagi", CardRarity.WORLD_CLASS),
                    pickCardId("Ranze Kurona", CardRarity.WORLD_CLASS),
                    "kunigami_50",
                    pickCardId("Kenyu Yukimiya", CardRarity.WORLD_CLASS),
                    pickCardId("Michael Kaiser", CardRarity.GENIUS)
                )
            ),
            RivalStratum(
                id = "rival_ubers_snuffy",
                title = "Ubers Snuffy Fortress",
                subtitle = "Neo Egoist • Italian Tactics",
                description = "Don Lorenzo's Zombie Dribble & Aiku's sweeping blocks protect King Barou's Stealth Chop.",
                difficultyLabel = "WORLD CLASS",
                recommendedOvr = 91,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 48L,
                accentColor = SpatialColor,
                tier = BotTier.NEO_EGOIST,
                tactic = BotTactic.WALL,
                botQuote = "\"Every victory is pre-scripted inside our tactical blueprint.\"",
                lineupCardIds = listOf(
                    pickCardId("Don Lorenzo", CardRarity.WORLD_CLASS),
                    pickCardId("Shoei Barou", CardRarity.GENIUS),
                    pickCardId("Oliver Aiku", CardRarity.WORLD_CLASS),
                    pickCardId("Ikki Niko", CardRarity.WORLD_CLASS),
                    pickCardId("Shuto Sendou", CardRarity.WORLD_CLASS),
                    pickCardId("Marc Snuffy", CardRarity.WORLD_CLASS),
                    "barou_13"
                )
            ),
            RivalStratum(
                id = "rival_manshine_city",
                title = "Manshine Speed Matrix",
                subtitle = "Neo Egoist • English Stratum",
                description = "Chigiri's 44° Panther Snipe, Nagi's 5-Stage Volley, and Reo's chameleon counter swaps.",
                difficultyLabel = "WORLD CLASS+",
                recommendedOvr = 92,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 52L,
                accentColor = SpeedsterColor,
                tier = BotTier.NEO_EGOIST,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"Ideal physique + golden speed = unstoppable evolution!\"",
                lineupCardIds = listOf(
                    pickCardId("Hyoma Chigiri", CardRarity.WORLD_CLASS),
                    "nagi_7",
                    "reo_14",
                    pickCardId("Agi", CardRarity.WORLD_CLASS),
                    pickCardId("Chris Prince", CardRarity.WORLD_CLASS),
                    pickCardId("Seishiro Nagi", CardRarity.GENIUS),
                    "chigiri_44"
                )
            ),

            // ── TIER 4: WORLD APEX BOTS ───────────────────────────────────────
            RivalStratum(
                id = "rival_new_gen",
                title = "New Gen World XI",
                subtitle = "International Prodigy Showcase",
                description = "Sae Itoshi, Kaiser & Don Lorenzo unleash lethal New Gen XI tactics from turn one.",
                difficultyLabel = "NEW GEN XI",
                recommendedOvr = 93,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 58L,
                accentColor = EgoGold,
                tier = BotTier.APEX_MASTER,
                tactic = BotTactic.OVERDRIVE,
                botQuote = "\"Only egoists who can keep up with my vision survive.\"",
                lineupCardIds = listOf(
                    "sae_10",
                    pickCardId("Michael Kaiser", CardRarity.GENIUS),
                    pickCardId("Don Lorenzo", CardRarity.GENIUS),
                    "rin_1",
                    "nagi_7",
                    "shidou_99",
                    pickCardId("Sae Itoshi", CardRarity.GENIUS)
                )
            ),
            RivalStratum(
                id = "rival_pxg_loki",
                title = "PXG Loki Godspeed",
                subtitle = "Neo Egoist • French Stratum Apex",
                description = "Julian Loki & Charles Chevalier feed double-ace cannons Shidou & Destroyer Rin.",
                difficultyLabel = "NEW GEN XI+",
                recommendedOvr = 94,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 62L,
                accentColor = TricksterColor,
                tier = BotTier.APEX_MASTER,
                tactic = BotTactic.AGGRESSIVE,
                botQuote = "\"Too slow! With Godspeed Blink, your defense is already behind me.\"",
                lineupCardIds = listOf(
                    pickCardId("Julian Loki", CardRarity.GENIUS),
                    pickCardId("Charles Chevalier", CardRarity.GENIUS),
                    pickCardId("Ryusei Shidou", CardRarity.GENIUS),
                    pickCardId("Rin Itoshi", CardRarity.GENIUS),
                    pickCardId("Tabito Karasu", CardRarity.WORLD_CLASS),
                    "zantetsu_21",
                    "rin_1"
                )
            ),
            RivalStratum(
                id = "rival_fc_barcha",
                title = "FC Barcha Samba Chaos",
                subtitle = "Neo Egoist • Lavinho Freestyle",
                description = "Lavinho, Monster Bachira, and Ninja Otoya dance circles with relentless Trickster swaps.",
                difficultyLabel = "MASTER",
                recommendedOvr = 95,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 66L,
                accentColor = NeonCyanAura,
                tier = BotTier.APEX_MASTER,
                tactic = BotTactic.TACTICAL,
                botQuote = "\"Find your own rhythm and let the butterfly dance fly!\"",
                lineupCardIds = listOf(
                    pickCardId("Lavinho", CardRarity.GENIUS),
                    pickCardId("Meguru Bachira", CardRarity.GENIUS),
                    pickCardId("Eita Otoya", CardRarity.GENIUS),
                    "bachira_8",
                    pickCardId("Jin Kiyora", CardRarity.WORLD_CLASS),
                    "sae_10",
                    pickCardId("Lavinho", CardRarity.WORLD_CLASS)
                )
            ),
            RivalStratum(
                id = "rival_world_master",
                title = "World #1 Master Flow",
                subtitle = "Neo Egoist League • Final Apex",
                description = "Noel Noa, Marc Snuffy, Chris Prince, Julian Loki & Sae Itoshi at peak Master power.",
                difficultyLabel = "MASTER APEX",
                recommendedOvr = 97,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 74L,
                accentColor = EgoGold,
                tier = BotTier.APEX_MASTER,
                tactic = BotTactic.OVERDRIVE,
                botQuote = "\"Show me your formula to surpass the World's #1.\"",
                lineupCardIds = listOf(
                    pickCardId("Noel Noa", CardRarity.GENIUS),
                    pickCardId("Marc Snuffy", CardRarity.GENIUS),
                    pickCardId("Chris Prince", CardRarity.GENIUS),
                    pickCardId("Julian Loki", CardRarity.GENIUS),
                    pickCardId("Lavinho", CardRarity.GENIUS),
                    "sae_10",
                    pickCardId("Yoichi Isagi", CardRarity.GENIUS)
                )
            ),

            // ── TIER 5: GOD-TIER WORLD CUP 99 BOTS (ULTRA HARD) ───────────────
            RivalStratum(
                id = "rival_god_world_five",
                title = "World Five Invaders 99",
                subtitle = "GOD TIER • All-99 International Five",
                description = "Luna, Blake, Dada Silva, Cavazos & Loki wielding relentless 99 Apex finishers.",
                difficultyLabel = "GOD 99",
                recommendedOvr = 98,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 82L,
                accentColor = EgoGold,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"You call that football? We'll crush your ego in 3 goals flat.\"",
                lineupCardIds = listOf(
                    pickCardId("Leonardo Luna", CardRarity.APEX_99),
                    pickCardId("Adam Blake", CardRarity.APEX_99),
                    pickCardId("Dada Silva", CardRarity.APEX_99),
                    pickCardId("Pablo Cavazos", CardRarity.APEX_99),
                    pickCardId("Julian Loki", CardRarity.APEX_99),
                    pickCardId("Marc Snuffy", CardRarity.APEX_99),
                    pickCardId("Chris Prince", CardRarity.APEX_99),
                    pickCardId("Noel Noa", CardRarity.APEX_99)
                )
            ),
            RivalStratum(
                id = "rival_god_nel_bastard",
                title = "NEL Bastard 99 Apex",
                subtitle = "GOD TIER • German Rationalist Machine",
                description = "Full 99-rated Bastard München squad: Kaiser, Isagi, Noa, Ness, Kurona, Hiori & Grim.",
                difficultyLabel = "GOD 99",
                recommendedOvr = 99,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 86L,
                accentColor = RivalCrimson,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"Every variable solved. Your loss is mathematically absolute.\"",
                lineupCardIds = listOf(
                    pickCardId("Michael Kaiser", CardRarity.APEX_99),
                    pickCardId("Yoichi Isagi", CardRarity.APEX_99),
                    pickCardId("Noel Noa", CardRarity.APEX_99),
                    pickCardId("Alexis Ness", CardRarity.APEX_99),
                    pickCardId("Yo Hiori", CardRarity.APEX_99),
                    pickCardId("Ranze Kurona", CardRarity.APEX_99),
                    pickCardId("Benedikt Grim", CardRarity.APEX_99),
                    pickCardId("Kenyu Yukimiya", CardRarity.APEX_99)
                )
            ),
            RivalStratum(
                id = "rival_god_nel_pxg",
                title = "NEL PXG Destroyer 99",
                subtitle = "GOD TIER • French Superclub Nightmare",
                description = "Zero mercy double-ace barrage: 99 Loki, Charles, Destroyer Rin, Shidou & Karasu.",
                difficultyLabel = "GOD 99",
                recommendedOvr = 99,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 88L,
                accentColor = TricksterColor,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"Destroy everything on sight. That is PXG supremacy.\"",
                lineupCardIds = listOf(
                    pickCardId("Julian Loki", CardRarity.APEX_99),
                    pickCardId("Rin Itoshi", CardRarity.APEX_99),
                    pickCardId("Ryusei Shidou", CardRarity.APEX_99),
                    pickCardId("Charles Chevalier", CardRarity.APEX_99),
                    pickCardId("Tabito Karasu", CardRarity.APEX_99),
                    pickCardId("Zantetsu Tsurugi", CardRarity.APEX_99),
                    pickCardId("Aoshi Tokimitsu", CardRarity.APEX_99),
                    pickCardId("Nijiro Nanase", CardRarity.APEX_99)
                )
            ),
            RivalStratum(
                id = "rival_god_u20_japan",
                title = "U-20 World Cup: Japan 99",
                subtitle = "GOD TIER • Blue Lock Golden Generation",
                description = "Every Japanese prodigy awakened at 99 OVR with lethal weakness-hunting AI swaps.",
                difficultyLabel = "APEX 99",
                recommendedOvr = 99,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 92L,
                accentColor = NeonCyanAura,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"We didn't come to compete in the World Cup — we came to OWN it.\"",
                lineupCardIds = listOf(
                    pickCardId("Yoichi Isagi", CardRarity.APEX_99),
                    pickCardId("Rin Itoshi", CardRarity.APEX_99),
                    pickCardId("Sae Itoshi", CardRarity.APEX_99),
                    pickCardId("Seishiro Nagi", CardRarity.APEX_99),
                    pickCardId("Shoei Barou", CardRarity.APEX_99),
                    pickCardId("Meguru Bachira", CardRarity.APEX_99),
                    pickCardId("Hyoma Chigiri", CardRarity.APEX_99),
                    pickCardId("Oliver Aiku", CardRarity.APEX_99),
                    pickCardId("Gin Gagamaru", CardRarity.APEX_99)
                )
            ),
            RivalStratum(
                id = "rival_god_world_xi",
                title = "World XI All-99 Phantoms",
                subtitle = "GOD TIER • New Gen + Masters Fusion",
                description = "A terrifying 9-card All-99 World XI lineup programmed for flawless KO precision.",
                difficultyLabel = "APEX 99+",
                recommendedOvr = 99,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 96L,
                accentColor = EgoGold,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"One misplay against us costs you the entire match.\"",
                lineupCardIds = listOf(
                    pickCardId("Sae Itoshi", CardRarity.APEX_99),
                    pickCardId("Michael Kaiser", CardRarity.APEX_99),
                    pickCardId("Don Lorenzo", CardRarity.APEX_99),
                    pickCardId("Noel Noa", CardRarity.APEX_99),
                    pickCardId("Marc Snuffy", CardRarity.APEX_99),
                    pickCardId("Chris Prince", CardRarity.APEX_99),
                    pickCardId("Lavinho", CardRarity.APEX_99),
                    pickCardId("Julian Loki", CardRarity.APEX_99),
                    pickCardId("Leonardo Luna", CardRarity.APEX_99)
                )
            ),
            RivalStratum(
                id = "rival_god_final_boss",
                title = "Ego Jinpachi: Final 99",
                subtitle = "ULTIMATE BOSS • 10-Card All-99 Gauntlet",
                description = "The hardest offline bot in Blue Lock. Ten 99-rated Apex gods playing God Mode AI.",
                difficultyLabel = "FINAL 99",
                recommendedOvr = 99,
                rewardEgoPoints = 0L,
                rankClimbOnWin = 120L,
                accentColor = EgoGold,
                tier = BotTier.GOD_TIER,
                tactic = BotTactic.GOD_MODE,
                botQuote = "\"Prove you are the world's greatest egoist. Survive this hell.\"",
                lineupCardIds = listOf(
                    pickCardId("Noel Noa", CardRarity.APEX_99),
                    pickCardId("Marc Snuffy", CardRarity.APEX_99),
                    pickCardId("Sae Itoshi", CardRarity.APEX_99),
                    pickCardId("Michael Kaiser", CardRarity.APEX_99),
                    pickCardId("Rin Itoshi", CardRarity.APEX_99),
                    pickCardId("Yoichi Isagi", CardRarity.APEX_99),
                    pickCardId("Julian Loki", CardRarity.APEX_99),
                    pickCardId("Ryusei Shidou", CardRarity.APEX_99),
                    pickCardId("Don Lorenzo", CardRarity.APEX_99),
                    pickCardId("Shoei Barou", CardRarity.APEX_99)
                )
            )
        )
    }
}
