package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.BlueLockDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MainActivityMigrationRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity launches and renders online missions world cup and 2 pack cap`() {
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithTag("packs_header_online_button").fetchSemanticsNode()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("packs_header_online_button").assertExists()
        composeRule.onNodeWithTag("go_to_missions_button").assertExists()
        composeRule.onNodeWithTag("free_pack_stamina_banner").assertExists()
        composeRule.onNodeWithTag("pack_series_world_cup").assertExists().performClick()
        composeRule.onNodeWithTag("pack_series_nel").assertExists().performClick()
        composeRule.onNodeWithTag("nav_tab_arena").performClick()
        composeRule.onNodeWithTag("open_online_mode_card").assertExists()
        composeRule.onNodeWithTag("bot_tier_GOD_TIER").assertExists()
        composeRule.onNodeWithTag("nav_tab_squad").performClick()
        composeRule.onNodeWithTag("squad_apex99_filter_chip").assertExists()
    }

    @Test
    fun `database migrates cleanly from version 2 to version 3`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_verify_test.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `player_profile` (
                `id` INTEGER NOT NULL,
                `displayName` TEXT NOT NULL,
                `blueLockRank` INTEGER NOT NULL,
                `egoPoints` INTEGER NOT NULL,
                `wins` INTEGER NOT NULL,
                `losses` INTEGER NOT NULL,
                `goalsScored` INTEGER NOT NULL,
                `activeDeckIdsCsv` TEXT NOT NULL,
                `unlockedCardIdsCsv` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            "INSERT INTO player_profile VALUES (1, 'Legacy', 250, 500, 3, 1, 9, 'isagi_11', 'isagi_11')"
        )
        sqlite.version = 2
        sqlite.close()

        val migrated = androidx.room.Room.databaseBuilder(
            context,
            BlueLockDatabase::class.java,
            dbName
        ).addMigrations(
            object : androidx.room.migration.Migration(2, 3) {
                override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN freePackCharges INTEGER NOT NULL DEFAULT 2")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN lastPackChargeTimestampMs INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN packsOpenedTotal INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN matchesPlayedTotal INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN godBotsBeatenTotal INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN claimedMissionIdsCsv TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyMissionResetMs INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyWins INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyGoals INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyPacksOpened INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyMatchesPlayed INTEGER NOT NULL DEFAULT 0")
                }
            }
        ).build()
        try {
            val profile = migrated.playerProfileDao().getProfileOnce()
            assertNotNull(profile)
            assertEquals(2, profile?.freePackCharges)
            assertEquals("Legacy", profile?.displayName)
        } finally {
            migrated.close()
            dbFile.delete()
        }
    }
}
