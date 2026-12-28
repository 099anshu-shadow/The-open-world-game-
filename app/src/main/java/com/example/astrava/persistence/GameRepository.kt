package com.example.astrava.persistence

import com.example.astrava.data.characters.CharacterData
import com.example.astrava.data.models.GraphicsQuality
import kotlinx.coroutines.flow.Flow

import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.ProfessionType

data class LoadedSaveData(
    val slot: SaveSlotEntity,
    val heroes: List<HeroProgressEntity>,
    val inventory: Map<String, Int>,
    val quests: List<QuestProgressEntity>,
    val flags: Set<String>,
    val professions: List<ProfessionProgressEntity> = emptyList()
)

data class GameSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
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

class GameRepository(private val dao: AstravaDao) {
    val hasSaveSlot: Flow<SaveSlotEntity?> = dao.observeSaveSlot()
    val settingsFlow: Flow<UserSettingsEntity?> = dao.observeSettings()

    suspend fun loadSaveData(): LoadedSaveData? {
        val slot = dao.getSaveSlot() ?: return null
        val heroes = dao.getAllHeroes()
        val inventory = dao.getAllInventory().associate { it.itemId to it.quantity }
        val quests = dao.getAllQuests()
        val flags = dao.getAllFlags().map { it.flagKey }.toSet()
        val professions = dao.getAllProfessions()
        return LoadedSaveData(
            slot = slot,
            heroes = heroes,
            inventory = inventory,
            quests = quests,
            flags = flags,
            professions = professions
        )
    }

    suspend fun saveGameState(
        slot: SaveSlotEntity,
        heroes: List<HeroProgressEntity>,
        inventory: Map<String, Int>,
        quests: List<QuestProgressEntity>,
        flags: Set<String>,
        professions: List<ProfessionProgressEntity> = emptyList()
    ) {
        dao.upsertSaveSlot(slot.copy(lastSavedMs = System.currentTimeMillis()))
        dao.upsertHeroes(heroes)
        dao.clearInventory()
        val invEntities = inventory.filter { it.value > 0 }.map { InventoryItemEntity(it.key, it.value) }
        if (invEntities.isNotEmpty()) dao.upsertInventory(invEntities)
        dao.clearQuests()
        if (quests.isNotEmpty()) dao.upsertQuests(quests)
        dao.clearFlags()
        val flagEntities = flags.map { WorldFlagEntity(it, "true") }
        if (flagEntities.isNotEmpty()) dao.upsertFlags(flagEntities)
        if (professions.isNotEmpty()) dao.upsertProfessions(professions)
    }

    suspend fun createFreshSaveData(lockedMode: LockedMode = LockedMode.STORY): LoadedSaveData {
        clearAllSaveData()
        val isCampStart = lockedMode == LockedMode.NORMAL_LIFE
        val slot = SaveSlotEntity(
            slotId = 1,
            activeHeroId = CharacterData.KAEL.id,
            currentRegionId = if (isCampStart) "camp-sanctuary" else "green-valley",
            playerX = 0f,
            playerZ = if (isCampStart) 5f else 6f,
            gold = 150,
            campLevel = 1,
            dayTimeSec = 55f,
            totalPlayTimeSec = 0f,
            trackedQuestId = "q_ch1_valley",
            lockedPrimaryMode = lockedMode.name
        )
        val heroes = listOf(
            HeroProgressEntity(
                heroId = CharacterData.KAEL.id,
                level = 1,
                xp = 0,
                currentHp = CharacterData.KAEL.baseHp,
                energy = 40f
            ),
            HeroProgressEntity(
                heroId = CharacterData.SERA.id,
                level = 1,
                xp = 0,
                currentHp = CharacterData.SERA.baseHp,
                energy = 40f
            )
        )
        val initialInventory = mapOf(
            "healing_elixir" to 3,
            "hearth_stew" to 1,
            "star_tea" to 1,
            "camp_herb" to 3,
            "anemo_shard" to 2
        )
        val initialFlags = setOf("visited_green-valley", "visited_camp-sanctuary")
        val initialProfessions = ProfessionType.entries.map {
            ProfessionProgressEntity(it.id, level = 1, xp = 0, actionsCompleted = 0)
        }
        saveGameState(slot, heroes, initialInventory, emptyList(), initialFlags, initialProfessions)
        return LoadedSaveData(slot, heroes, initialInventory, emptyList(), initialFlags, initialProfessions)
    }

    suspend fun clearAllSaveData() {
        dao.clearSaveSlot()
        dao.clearHeroes()
        dao.clearInventory()
        dao.clearQuests()
        dao.clearFlags()
        dao.clearProfessions()
    }

    suspend fun loadSettings(): GameSettings {
        val entity = dao.getSettings() ?: return GameSettings()
        val quality = runCatching { GraphicsQuality.valueOf(entity.graphicsQuality) }
            .getOrDefault(GraphicsQuality.HIGH)
        return GameSettings(
            graphicsQuality = quality,
            cameraSensitivity = entity.cameraSensitivity.coerceIn(0.4f, 2.0f),
            masterVolume = entity.masterVolume.coerceIn(0f, 1f),
            sfxEnabled = entity.sfxEnabled,
            bgmEnabled = entity.bgmEnabled,
            invertCameraY = entity.invertCameraY,
            showDamageNumbers = entity.showDamageNumbers,
            reducedCameraShake = entity.reducedCameraShake,
            reducedVfxIntensity = entity.reducedVfxIntensity,
            showPerfOverlay = entity.showPerfOverlay
        )
    }

    suspend fun saveSettings(settings: GameSettings) {
        dao.upsertSettings(
            UserSettingsEntity(
                id = 1,
                graphicsQuality = settings.graphicsQuality.name,
                cameraSensitivity = settings.cameraSensitivity,
                masterVolume = settings.masterVolume,
                sfxEnabled = settings.sfxEnabled,
                bgmEnabled = settings.bgmEnabled,
                invertCameraY = settings.invertCameraY,
                showDamageNumbers = settings.showDamageNumbers,
                reducedCameraShake = settings.reducedCameraShake,
                reducedVfxIntensity = settings.reducedVfxIntensity,
                showPerfOverlay = settings.showPerfOverlay
            )
        )
    }
}
