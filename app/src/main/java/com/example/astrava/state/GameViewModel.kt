package com.example.astrava.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.astrava.data.models.GameMode
import com.example.astrava.data.models.GraphicsQuality
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.OverlayType
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.models.RegionId
import com.example.astrava.game.engine.GameEngine
import com.example.astrava.persistence.AstravaDatabase
import com.example.astrava.persistence.GameRepository
import com.example.astrava.persistence.GameSettings
import com.example.astrava.systems.audio.AudioSystem
import com.example.astrava.systems.audio.SoundEffect
import com.example.astrava.systems.performance.PerformanceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(AstravaDatabase.getInstance(application).astravaDao())
    val audioSystem = AudioSystem()
    private val perfManager = PerformanceManager()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val engine: GameEngine = GameEngine(
        audioSystem = audioSystem,
        perfManager = perfManager,
        onAutoSaveRequest = { persistCurrentGame(silent = true) }
    )

    private var currentSettings = GameSettings()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            delay(350L)
            audioSystem.startAmbient()
        }
        viewModelScope.launch(Dispatchers.IO) {
            currentSettings = repository.loadSettings()
            applySettingsInternal(currentSettings)
            val existingSave = repository.loadSaveData()
            val savedLocked = existingSave?.slot?.lockedPrimaryMode?.let {
                runCatching { LockedMode.valueOf(it) }.getOrNull()
            } ?: LockedMode.NONE
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    hasSavedGame = existingSave != null,
                    lockedPrimaryMode = savedLocked,
                    graphicsQuality = currentSettings.graphicsQuality,
                    cameraSensitivity = currentSettings.cameraSensitivity,
                    masterVolume = currentSettings.masterVolume,
                    sfxEnabled = currentSettings.sfxEnabled,
                    bgmEnabled = currentSettings.bgmEnabled,
                    invertCameraY = currentSettings.invertCameraY,
                    showDamageNumbers = currentSettings.showDamageNumbers,
                    reducedCameraShake = currentSettings.reducedCameraShake,
                    reducedVfxIntensity = currentSettings.reducedVfxIntensity,
                    showPerfOverlay = currentSettings.showPerfOverlay
                )
            }
            engine.startMainMenuVista()
        }

        // Throttled 20 Hz UI state snapshot loop keeps HUD silky without Compose recomposition churn
        viewModelScope.launch {
            while (true) {
                delay(50L)
                _uiState.update { prev -> engine.snapshotUiState(prev) }
            }
        }
    }

    fun continueGame() {
        audioSystem.playSfx(SoundEffect.UI_CLICK)
        viewModelScope.launch(Dispatchers.IO) {
            val data = repository.loadSaveData() ?: repository.createFreshSaveData(LockedMode.STORY)
            val savedLocked = runCatching { LockedMode.valueOf(data.slot.lockedPrimaryMode) }
                .getOrDefault(LockedMode.STORY)
            val entryMode = if (savedLocked == LockedMode.NORMAL_LIFE) GameMode.NORMAL_LIFE else GameMode.STORY
            engine.loadSave(data, entryMode)
            _uiState.update { it.copy(hasSavedGame = true, lockedPrimaryMode = if (savedLocked == LockedMode.NONE) LockedMode.STORY else savedLocked) }
        }
    }

    fun startNewSaveWithMode(lockedMode: LockedMode) {
        val chosen = if (lockedMode == LockedMode.NONE) LockedMode.STORY else lockedMode
        audioSystem.playSfx(if (chosen == LockedMode.NORMAL_LIFE) SoundEffect.HEAL else SoundEffect.PORTAL)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = repository.createFreshSaveData(chosen)
            val entryMode = if (chosen == LockedMode.NORMAL_LIFE) GameMode.NORMAL_LIFE else GameMode.STORY
            engine.loadSave(fresh, entryMode)
            _uiState.update { it.copy(hasSavedGame = true, lockedPrimaryMode = chosen) }
        }
    }

    fun startNewStory() = startNewSaveWithMode(LockedMode.STORY)

    fun enterNormalLifeCamp() {
        val currentLocked = _uiState.value.lockedPrimaryMode
        if (_uiState.value.hasSavedGame && currentLocked == LockedMode.STORY) {
            // Strict lock: Story saves cannot switch into Normal Life mode
            return
        }
        audioSystem.playSfx(SoundEffect.HEAL)
        viewModelScope.launch(Dispatchers.IO) {
            val data = repository.loadSaveData() ?: repository.createFreshSaveData(LockedMode.NORMAL_LIFE)
            val locked = runCatching { LockedMode.valueOf(data.slot.lockedPrimaryMode) }
                .getOrDefault(LockedMode.NORMAL_LIFE)
            val entryMode = if (locked == LockedMode.STORY) GameMode.STORY else GameMode.NORMAL_LIFE
            engine.loadSave(data, entryMode)
            _uiState.update { it.copy(hasSavedGame = true, lockedPrimaryMode = if (locked == LockedMode.NONE) LockedMode.NORMAL_LIFE else locked) }
        }
    }

    fun returnToMainMenu() {
        audioSystem.playSfx(SoundEffect.UI_CLICK)
        persistCurrentGame(silent = true)
        engine.startMainMenuVista()
    }

    fun openOverlay(type: OverlayType) {
        audioSystem.playSfx(SoundEffect.UI_CLICK)
        engine.setOverlay(type)
    }

    fun closeOverlay() {
        audioSystem.playSfx(SoundEffect.UI_CLICK)
        engine.setOverlay(OverlayType.NONE)
    }

    fun onJoystick(x: Float, y: Float) = engine.setJoystickInput(x, y)
    fun onAttack() = engine.triggerAttack()
    fun onSkill1() = engine.triggerSkill1()
    fun onSkill2() = engine.triggerSkill2()
    fun onUltimate() = engine.triggerUltimate()
    fun onDodge() = engine.triggerDodge()
    fun onJump() = engine.triggerJump()
    fun onSwap() = engine.triggerSwapHero()
    fun onInteract() = engine.triggerInteract()
    fun onToggleSprint() = engine.toggleSprint()
    fun onSpecialWeapon() = engine.triggerSpecialWeaponAction()

    fun onDialogueChoice(nextNodeId: String?, flagToSet: String?, questTrigger: String?, actionKey: String?) {
        engine.selectDialogueChoice(nextNodeId, flagToSet, questTrigger, actionKey)
    }

    fun onTravelToRegion(regionId: RegionId) = engine.travelToRegion(regionId)
    fun onUseItem(itemId: String) = engine.useItem(itemId)
    fun onEquipItem(heroId: String, itemId: String) = engine.equipItem(heroId, itemId)
    fun onCraftRecipe(recipeId: String) = engine.craftRecipe(recipeId)
    fun onProfessionAction(type: ProfessionType) = engine.performProfessionAction(type)
    fun onRestAtCamp() = engine.restAtCamp()
    fun onUpgradeCamp() = engine.upgradeCamp()
    fun onTrackQuest(questId: String) = engine.trackQuest(questId)
    fun onDismissVictory() = engine.dismissVictory()

    fun onGlError(msg: String) {
        _uiState.update { it.copy(glError = msg) }
    }

    fun clearGlError() {
        _uiState.update { it.copy(glError = null) }
    }

    fun updateSettings(
        quality: GraphicsQuality = currentSettings.graphicsQuality,
        sensitivity: Float = currentSettings.cameraSensitivity,
        volume: Float = currentSettings.masterVolume,
        sfx: Boolean = currentSettings.sfxEnabled,
        bgm: Boolean = currentSettings.bgmEnabled,
        invertY: Boolean = currentSettings.invertCameraY,
        damageNumbers: Boolean = currentSettings.showDamageNumbers,
        reducedShake: Boolean = currentSettings.reducedCameraShake,
        reducedVfx: Boolean = currentSettings.reducedVfxIntensity,
        perfOverlay: Boolean = currentSettings.showPerfOverlay
    ) {
        val next = GameSettings(
            graphicsQuality = quality,
            cameraSensitivity = sensitivity.coerceIn(0.4f, 2.0f),
            masterVolume = volume.coerceIn(0f, 1f),
            sfxEnabled = sfx,
            bgmEnabled = bgm,
            invertCameraY = invertY,
            showDamageNumbers = damageNumbers,
            reducedCameraShake = reducedShake,
            reducedVfxIntensity = reducedVfx,
            showPerfOverlay = perfOverlay
        )
        currentSettings = next
        applySettingsInternal(next)
        _uiState.update {
            it.copy(
                graphicsQuality = next.graphicsQuality,
                cameraSensitivity = next.cameraSensitivity,
                masterVolume = next.masterVolume,
                sfxEnabled = next.sfxEnabled,
                bgmEnabled = next.bgmEnabled,
                invertCameraY = next.invertCameraY,
                showDamageNumbers = next.showDamageNumbers,
                reducedCameraShake = next.reducedCameraShake,
                reducedVfxIntensity = next.reducedVfxIntensity,
                showPerfOverlay = next.showPerfOverlay
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSettings(next)
        }
    }

    private fun applySettingsInternal(s: GameSettings) {
        engine.applySettings(
            s.graphicsQuality,
            s.cameraSensitivity,
            s.invertCameraY,
            s.showDamageNumbers,
            s.reducedCameraShake,
            s.reducedVfxIntensity,
            s.showPerfOverlay
        )
        audioSystem.masterVolume = s.masterVolume
        audioSystem.sfxEnabled = s.sfxEnabled
        audioSystem.bgmEnabled = s.bgmEnabled
    }

    fun manualSave() {
        audioSystem.playSfx(SoundEffect.PICKUP)
        persistCurrentGame(silent = false)
    }

    fun persistCurrentGame(silent: Boolean) {
        if (_uiState.value.mode == GameMode.MAIN_MENU && silent) return
        val bundle = engine.exportSavePayload()
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveGameState(bundle.slot, bundle.heroes, bundle.inventory, bundle.quests, bundle.flags, bundle.professions)
            _uiState.update { it.copy(hasSavedGame = true) }
        }
    }

    fun resetSaveData() {
        audioSystem.playSfx(SoundEffect.UI_CLICK)
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllSaveData()
            _uiState.update { it.copy(hasSavedGame = false, lockedPrimaryMode = LockedMode.NONE) }
            engine.startMainMenuVista()
        }
    }

    fun onAppPause() {
        audioSystem.pause()
        persistCurrentGame(silent = true)
    }

    fun onAppResume() {
        audioSystem.resume()
    }

    override fun onCleared() {
        super.onCleared()
        audioSystem.release()
    }
}
