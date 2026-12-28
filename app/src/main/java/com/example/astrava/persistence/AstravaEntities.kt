package com.example.astrava.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int = 1,
    val activeHeroId: String = "kael",
    val currentRegionId: String = "green-valley",
    val playerX: Float = 0f,
    val playerZ: Float = 6f,
    val gold: Int = 120,
    val campLevel: Int = 1,
    val dayTimeSec: Float = 45f,
    val totalPlayTimeSec: Float = 0f,
    val trackedQuestId: String = "q_ch1_valley",
    val lockedPrimaryMode: String = "",
    val lastSavedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "profession_progress")
data class ProfessionProgressEntity(
    @PrimaryKey val professionId: String,
    val level: Int = 1,
    val xp: Int = 0,
    val actionsCompleted: Int = 0
)

@Entity(tableName = "hero_progress")
data class HeroProgressEntity(
    @PrimaryKey val heroId: String,
    val level: Int = 1,
    val xp: Int = 0,
    val currentHp: Int = 320,
    val energy: Float = 35f,
    val weaponItemId: String? = null,
    val specialWeaponItemId: String? = null,
    val armorItemId: String? = null
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int
)

@Entity(tableName = "quest_progress")
data class QuestProgressEntity(
    @PrimaryKey val questId: String,
    val progressJson: String,
    val isCompleted: Boolean = false,
    val rankLabel: String = ""
)

@Entity(tableName = "world_flags")
data class WorldFlagEntity(
    @PrimaryKey val flagKey: String,
    val value: String = "true"
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val graphicsQuality: String = "HIGH",
    val cameraSensitivity: Float = 1.0f,
    val masterVolume: Float = 0.7f,
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val invertCameraY: Boolean = false,
    val showDamageNumbers: Boolean = true,
    val reducedCameraShake: Boolean = false,
    val reducedVfxIntensity: Boolean = false,
    val showPerfOverlay: Boolean = false
)
