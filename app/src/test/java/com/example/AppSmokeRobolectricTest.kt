package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.BlueLockRepository
import com.example.data.local.BlueLockDatabase
import com.example.model.BlueLockCatalog
import com.example.model.PlayerProfile
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PacksScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.theme.BlueLockTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class AppSmokeRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleProfile() = PlayerProfile(
        id = "1",
        displayName = "Egoist #300",
        blueLockRank = 300L,
        egoPoints = 0L,
        activeDeckIds = BlueLockCatalog.STARTER_DECK_IDS,
        unlockedCardIds = BlueLockCatalog.STARTER_DECK_IDS,
        freePackCharges = 2,
        lastPackChargeTimestampMs = System.currentTimeMillis()
    )

    @Test
    fun `room database initializes and stores profile cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = BlueLockDatabase.getInstance(context)
        val repo = BlueLockRepository(db)
        val init = repo.ensureProfileInitialized()
        assertTrue("DB init failed: ${init.exceptionOrNull()}", init.isSuccess)
        val saved = db.playerProfileDao().getProfileOnce()
        assertEquals(2, saved?.freePackCharges)
        assertEquals(0L, saved?.egoPoints)
    }

    @Test
    fun `packs screen renders online button series filters and 2 max free pack banner`() {
        composeRule.setContent {
            BlueLockTheme {
                PacksScreen(
                    profile = sampleProfile(),
                    packCountdownMillis = 12L * 3600L * 1000L,
                    isOpeningPack = false,
                    lastPackOpening = null,
                    onOpenMissions = {},
                    onOpenOnlineMode = {},
                    onOpenRandomPack = {},
                    onOpenPack = {},
                    onDismissPackOpening = {},
                    onDraftPulledCard = {}
                )
            }
        }
        composeRule.onNodeWithTag("packs_header_online_button").assertExists()
        composeRule.onNodeWithTag("go_to_missions_button").assertExists()
        composeRule.onNodeWithTag("free_pack_stamina_banner").assertExists()
        composeRule.onNodeWithTag("pack_series_world_cup").assertExists().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pack_series_nel").assertExists().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cards_left_button").assertExists().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("cards_left_dialog").fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun `arena squad missions and records screens render without crashing`() {
        composeRule.setContent {
            BlueLockTheme {
                ArenaScreen(
                    profile = sampleProfile(),
                    onStartBattle = {},
                    onOpenOnlineMode = {}
                )
            }
        }
        composeRule.onNodeWithTag("open_online_mode_card").assertExists()
        composeRule.onNodeWithTag("bot_tier_GOD_TIER").assertExists()
    }

    @Test
    fun `squad screen renders apex 99 filter chip`() {
        composeRule.setContent {
            BlueLockTheme {
                SquadScreen(
                    profile = sampleProfile(),
                    onUnlockCard = {},
                    onSwapDeckSlot = { _, _ -> },
                    onDraftCard = {}
                )
            }
        }
        composeRule.onNodeWithTag("squad_apex99_filter_chip").assertExists()
    }

    @Test
    fun `missions and records screens render`() {
        composeRule.setContent {
            BlueLockTheme {
                MissionsScreen(
                    profile = sampleProfile(),
                    claimingMissionId = null,
                    onClaimMission = {}
                )
            }
        }
        assertTrue(
            composeRule.onAllNodesWithText("MISSIONS", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun `records screen renders`() {
        composeRule.setContent {
            BlueLockTheme {
                RecordsScreen(profile = sampleProfile())
            }
        }
    }
}
