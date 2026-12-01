package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.game.economy.BigNum
import com.example.game.state.GameCurrencies
import com.example.game.state.GameState
import com.example.save.LocalSaveRepository
import com.example.save.SaveCodec
import com.example.save.SaveDatabase
import com.example.save.SaveSlotEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: SaveDatabase
    private lateinit var repo: LocalSaveRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaveDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LocalSaveRepository(db.saveSlotDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app_name resource matches Eternal Rift`() {
        assertEquals("Eternal Rift", context.getString(R.string.app_name))
    }

    @Test
    fun `SaveCodec roundtrips GameState detects tampered checksum and migrates v1`() {
        val original = GameState(
            slotId = "slot_1",
            revision = 7L,
            currentWorldId = "ember_foundry",
            unlockedWorlds = setOf("verdant_wilds", "whispering_caverns", "crystal_tundra", "ember_foundry"),
            currencies = GameCurrencies(
                gold = BigNum.fromDouble(1.23e45),
                riftEssence = BigNum.fromDouble(9876.0),
                ancientCrystal = 42L,
                forgeDust = 315L
            ),
            equipmentLevels = mapOf("eq_01" to 50, "eq_02" to 25),
            purchasedUpgrades = setOf("upg_auto_collect", "upg_extra_jump"),
            unlockedSkills = setOf("sk_root")
        )

        val json = SaveCodec.toJsonString(original)
        val parsed = SaveCodec.fromJsonString(json)
        assertTrue(parsed.isSuccess)
        val restored = parsed.getOrThrow()
        assertEquals(original.revision, restored.revision)
        assertEquals(original.currentWorldId, restored.currentWorldId)
        assertEquals(42L, restored.currencies.ancientCrystal)
        assertEquals(50, restored.equipmentLevels["eq_01"])
        assertEquals(original.currencies.gold.exponent, restored.currencies.gold.exponent)

        // Tampering with JSON body fails SHA-256 checksum check
        val tampered = json.replace("ember_foundry", "astral_nexus")
        assertTrue(SaveCodec.fromJsonString(tampered).isFailure)

        // Legacy v1 flat format migrates cleanly
        val legacyV1 = """{"schemaVersion":1,"slotId":"slot_1","currentWorldId":"verdant_wilds","currencies":{"gold":"500.0"}}"""
        val migrated = SaveCodec.fromJsonString(legacyV1)
        assertTrue(migrated.isSuccess)
        assertEquals("cos_default", migrated.getOrThrow().equippedCosmeticId)
    }

    @Test
    fun `LocalSaveRepository automatically recovers from backup when primary slot is corrupted`() = runBlocking {
        val validState = GameState(
            slotId = "slot_1",
            revision = 5L,
            currencies = GameCurrencies(ancientCrystal = 99L)
        )
        repo.saveState(validState, createBackup = true)

        // Corrupt primary slot directly in Room
        db.saveSlotDao().upsertSlot(
            SaveSlotEntity(
                slotId = "slot_1",
                slotName = "Slot 1",
                isBackup = false,
                schemaVersion = 2,
                revision = 5L,
                playTimeSeconds = 0L,
                currentWorldId = "verdant_wilds",
                lastSavedEpochMs = System.currentTimeMillis(),
                jsonPayload = "{CORRUPT_DATA!!!"
            )
        )

        val (loaded, recoveredFromBackup) = repo.loadSlot("slot_1")
        assertTrue("Expected automatic recovery from backup", recoveredFromBackup)
        assertEquals(99L, loaded.currencies.ancientCrystal)
    }
}
