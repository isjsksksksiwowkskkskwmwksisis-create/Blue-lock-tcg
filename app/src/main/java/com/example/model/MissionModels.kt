package com.example.model

enum class MissionCategory(val label: String) {
    DAILY("DAILY"),
    CAREER("CAREER")
}

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: MissionCategory,
    val target: Int,
    val rewardEp: Long,
    val progressProvider: (PlayerProfile) -> Int
)

data class MissionStatus(
    val definition: MissionDefinition,
    val current: Int,
    val isClaimed: Boolean
) {
    val isCompleted: Boolean get() = current >= definition.target
    val canClaim: Boolean get() = isCompleted && !isClaimed
    val fraction: Float
        get() = (current.toFloat() / definition.target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

/**
 * Missions are the ONLY source of Ego Points (EP) in Blue Lock Cards.
 */
object MissionCatalog {
    const val DAILY_RESET_INTERVAL_MS = 24L * 60L * 60L * 1000L

    private fun count99Owned(profile: PlayerProfile): Int {
        val unlocked = profile.unlockedCardIds.toSet()
        return BlueLockCatalog.allCards.count { it.ovr == 99 && it.id in unlocked }
    }

    private fun has99InDeck(profile: PlayerProfile): Int {
        val has = profile.activeDeckIds.any { BlueLockCatalog.getCard(it).ovr == 99 }
        return if (has) 1 else 0
    }

    val allMissions: List<MissionDefinition> = listOf(
        // Daily Missions (reset every 24h)
        MissionDefinition(
            id = "daily_play_1",
            title = "Warm-Up Clash",
            description = "Play 1 Arena match today.",
            category = MissionCategory.DAILY,
            target = 1,
            rewardEp = 120L,
            progressProvider = { it.dailyMatchesPlayed }
        ),
        MissionDefinition(
            id = "daily_open_1",
            title = "Daily Pack Rip",
            description = "Open 1 booster pack today.",
            category = MissionCategory.DAILY,
            target = 1,
            rewardEp = 100L,
            progressProvider = { it.dailyPacksOpened }
        ),
        MissionDefinition(
            id = "daily_win_1",
            title = "First Blood Victory",
            description = "Win 1 Arena battle today.",
            category = MissionCategory.DAILY,
            target = 1,
            rewardEp = 180L,
            progressProvider = { it.dailyWins }
        ),
        MissionDefinition(
            id = "daily_goals_3",
            title = "Hat-Trick Striker",
            description = "Score 3 goals (KOs) today.",
            category = MissionCategory.DAILY,
            target = 3,
            rewardEp = 160L,
            progressProvider = { it.dailyGoals }
        ),
        MissionDefinition(
            id = "daily_win_3",
            title = "Stratum Domination",
            description = "Win 3 Arena battles today.",
            category = MissionCategory.DAILY,
            target = 3,
            rewardEp = 300L,
            progressProvider = { it.dailyWins }
        ),
        MissionDefinition(
            id = "daily_goals_10",
            title = "Chemical Reaction",
            description = "Score 10 goals (KOs) today.",
            category = MissionCategory.DAILY,
            target = 10,
            rewardEp = 350L,
            progressProvider = { it.dailyGoals }
        ),

        // Career Milestones
        MissionDefinition(
            id = "career_match_1",
            title = "Egoist Debut",
            description = "Complete your first Arena battle.",
            category = MissionCategory.CAREER,
            target = 1,
            rewardEp = 150L,
            progressProvider = { it.matchesPlayedTotal.toInt() }
        ),
        MissionDefinition(
            id = "career_win_5",
            title = "Rising Contender",
            description = "Win 5 Arena matches total.",
            category = MissionCategory.CAREER,
            target = 5,
            rewardEp = 280L,
            progressProvider = { it.wins.toInt() }
        ),
        MissionDefinition(
            id = "career_win_15",
            title = "Blue Lock Regular",
            description = "Win 15 Arena matches total.",
            category = MissionCategory.CAREER,
            target = 15,
            rewardEp = 500L,
            progressProvider = { it.wins.toInt() }
        ),
        MissionDefinition(
            id = "career_goals_10",
            title = "10-Goal Threshold",
            description = "Score 10 career goals.",
            category = MissionCategory.CAREER,
            target = 10,
            rewardEp = 240L,
            progressProvider = { it.goalsScored.toInt() }
        ),
        MissionDefinition(
            id = "career_goals_30",
            title = "Penalty Box Demon",
            description = "Score 30 career goals.",
            category = MissionCategory.CAREER,
            target = 30,
            rewardEp = 450L,
            progressProvider = { it.goalsScored.toInt() }
        ),
        MissionDefinition(
            id = "career_packs_5",
            title = "Vault Opener",
            description = "Open 5 booster packs.",
            category = MissionCategory.CAREER,
            target = 5,
            rewardEp = 220L,
            progressProvider = { it.packsOpenedTotal.toInt() }
        ),
        MissionDefinition(
            id = "career_packs_15",
            title = "Pack Addict",
            description = "Open 15 booster packs.",
            category = MissionCategory.CAREER,
            target = 15,
            rewardEp = 450L,
            progressProvider = { it.packsOpenedTotal.toInt() }
        ),
        MissionDefinition(
            id = "career_cards_25",
            title = "Roster Builder",
            description = "Collect 25 unique cards.",
            category = MissionCategory.CAREER,
            target = 25,
            rewardEp = 200L,
            progressProvider = { it.unlockedCardIds.toSet().size }
        ),
        MissionDefinition(
            id = "career_cards_75",
            title = "NEL Scout",
            description = "Collect 75 unique cards.",
            category = MissionCategory.CAREER,
            target = 75,
            rewardEp = 400L,
            progressProvider = { it.unlockedCardIds.toSet().size }
        ),
        MissionDefinition(
            id = "career_cards_200",
            title = "World Cup Archivist",
            description = "Collect 200 unique cards.",
            category = MissionCategory.CAREER,
            target = 200,
            rewardEp = 750L,
            progressProvider = { it.unlockedCardIds.toSet().size }
        ),
        MissionDefinition(
            id = "career_own_99_1",
            title = "First 99 Apex Pull",
            description = "Unlock any 99 OVR Apex card.",
            category = MissionCategory.CAREER,
            target = 1,
            rewardEp = 450L,
            progressProvider = { count99Owned(it) }
        ),
        MissionDefinition(
            id = "career_own_99_5",
            title = "99 Pantheon",
            description = "Unlock 5 different 99 OVR Apex cards.",
            category = MissionCategory.CAREER,
            target = 5,
            rewardEp = 900L,
            progressProvider = { count99Owned(it) }
        ),
        MissionDefinition(
            id = "career_deck_99",
            title = "Apex Captain",
            description = "Equip a 99 OVR Apex card in your 8-card deck.",
            category = MissionCategory.CAREER,
            target = 1,
            rewardEp = 350L,
            progressProvider = { has99InDeck(it) }
        ),
        MissionDefinition(
            id = "career_god_bot_1",
            title = "Godslayer I",
            description = "Defeat a WORLD CUP 99 God-Tier bot offline.",
            category = MissionCategory.CAREER,
            target = 1,
            rewardEp = 600L,
            progressProvider = { it.godBotsBeatenTotal.toInt() }
        ),
        MissionDefinition(
            id = "career_god_bot_5",
            title = "World #1 Sovereign",
            description = "Defeat 5 WORLD CUP 99 God-Tier bots offline.",
            category = MissionCategory.CAREER,
            target = 5,
            rewardEp = 1200L,
            progressProvider = { it.godBotsBeatenTotal.toInt() }
        )
    )

    fun getMission(id: String): MissionDefinition? = allMissions.firstOrNull { it.id == id }

    fun evaluateAll(profile: PlayerProfile): List<MissionStatus> {
        return allMissions.map { def ->
            MissionStatus(
                definition = def,
                current = def.progressProvider(profile).coerceAtLeast(0),
                isClaimed = def.id in profile.claimedMissionIds
            )
        }
    }

    fun countClaimable(profile: PlayerProfile): Int {
        return evaluateAll(profile).count { it.canClaim }
    }

    fun needsDailyReset(lastResetMs: Long, nowMs: Long): Boolean {
        return lastResetMs <= 0L || (nowMs - lastResetMs) >= DAILY_RESET_INTERVAL_MS
    }

    fun stripDailyClaimedIds(claimed: Set<String>): Set<String> {
        val dailyIds = allMissions.filter { it.category == MissionCategory.DAILY }.map { it.id }.toSet()
        return claimed - dailyIds
    }
}
