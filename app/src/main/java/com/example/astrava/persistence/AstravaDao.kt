package com.example.astrava.persistence

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AstravaDao {
    @Query("SELECT * FROM save_slots WHERE slotId = 1 LIMIT 1")
    fun observeSaveSlot(): Flow<SaveSlotEntity?>

    @Query("SELECT * FROM save_slots WHERE slotId = 1 LIMIT 1")
    suspend fun getSaveSlot(): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaveSlot(slot: SaveSlotEntity)

    @Query("SELECT * FROM hero_progress")
    suspend fun getAllHeroes(): List<HeroProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHeroes(heroes: List<HeroProgressEntity>)

    @Query("SELECT * FROM inventory_items")
    suspend fun getAllInventory(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventory(items: List<InventoryItemEntity>)

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("SELECT * FROM quest_progress")
    suspend fun getAllQuests(): List<QuestProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuests(quests: List<QuestProgressEntity>)

    @Query("DELETE FROM quest_progress")
    suspend fun clearQuests()

    @Query("SELECT * FROM world_flags")
    suspend fun getAllFlags(): List<WorldFlagEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlags(flags: List<WorldFlagEntity>)

    @Query("DELETE FROM world_flags")
    suspend fun clearFlags()

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)

    @Query("DELETE FROM save_slots")
    suspend fun clearSaveSlot()

    @Query("DELETE FROM hero_progress")
    suspend fun clearHeroes()

    @Query("SELECT * FROM profession_progress")
    suspend fun getAllProfessions(): List<ProfessionProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfessions(items: List<ProfessionProgressEntity>)

    @Query("DELETE FROM profession_progress")
    suspend fun clearProfessions()
}
