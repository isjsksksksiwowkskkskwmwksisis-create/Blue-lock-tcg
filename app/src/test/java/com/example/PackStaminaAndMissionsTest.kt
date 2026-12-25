package com.example

import com.example.model.BlueLockCatalog
import com.example.model.CardRarity
import com.example.model.MissionCatalog
import com.example.model.MissionCategory
import com.example.model.PackStamina
import com.example.model.PlayerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PackStaminaAndMissionsTest {

    @Test
    fun `pack stamina strictly caps at 2 and recharges 1 every 12 hours`() {
        val t0 = 1_000_000_000L
        val overCap = PackStamina.sync(storedCharges = 99, lastTimestampMs = 0L, nowMs = t0)
        assertEquals(2, overCap.charges)
        assertEquals(0L, overCap.millisUntilNextCharge)

        val afterFirst = PackStamina.consumeOne(2, t0, t0)
        assertNotNull(afterFirst)
        assertEquals(1, afterFirst!!.charges)
        assertEquals(PackStamina.RECHARGE_INTERVAL_MS, afterFirst.millisUntilNextCharge)

        val afterSecond = PackStamina.consumeOne(1, t0, t0 + 1000L)
        assertNotNull(afterSecond)
        assertEquals(0, afterSecond!!.charges)

        val blocked = PackStamina.consumeOne(0, t0, t0 + 5000L)
        assertNull(blocked)

        val halfWay = PackStamina.sync(0, t0, t0 + (PackStamina.RECHARGE_INTERVAL_MS / 2))
        assertEquals(0, halfWay.charges)

        val oneRefilled = PackStamina.sync(0, t0, t0 + PackStamina.RECHARGE_INTERVAL_MS)
        assertEquals(1, oneRefilled.charges)

        val cappedAfterWeek = PackStamina.sync(0, t0, t0 + PackStamina.RECHARGE_INTERVAL_MS * 14)
        assertEquals(2, cappedAfterWeek.charges)
        assertEquals(0L, cappedAfterWeek.millisUntilNextCharge)
    }

    @Test
    fun `missions catalog evaluates 99 apex pulls, god bots, and daily reset cleanly`() {
        val apexId = BlueLockCatalog.allCards.first { it.rarity == CardRarity.APEX_99 }.id
        val profile = PlayerProfile(
            id = "1",
            displayName = "Tester",
            egoPoints = 0L,
            unlockedCardIds = BlueLockCatalog.STARTER_DECK_IDS + apexId,
            activeDeckIds = listOf(apexId) + BlueLockCatalog.STARTER_DECK_IDS.drop(1),
            dailyMatchesPlayed = 1,
            dailyPacksOpened = 1,
            matchesPlayedTotal = 1,
            godBotsBeatenTotal = 1,
            claimedMissionIds = setOf("daily_play_1", "career_match_1")
        )

        val statuses = MissionCatalog.evaluateAll(profile).associateBy { it.definition.id }
        assertTrue(statuses["career_own_99_1"]!!.canClaim)
        assertTrue(statuses["career_deck_99"]!!.canClaim)
        assertTrue(statuses["career_god_bot_1"]!!.canClaim)
        assertTrue(statuses["daily_open_1"]!!.canClaim)
        assertFalse(statuses["daily_play_1"]!!.canClaim)

        val afterReset = MissionCatalog.stripDailyClaimedIds(profile.claimedMissionIds)
        assertTrue("career_match_1" in afterReset)
        assertFalse("daily_play_1" in afterReset)
        assertTrue(MissionCatalog.allMissions.any { it.category == MissionCategory.DAILY })
        assertTrue(MissionCatalog.allMissions.any { it.category == MissionCategory.CAREER })
    }
}
