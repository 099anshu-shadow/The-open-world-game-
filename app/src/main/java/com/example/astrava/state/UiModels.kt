package com.example.astrava.state

import com.example.astrava.data.models.DialogueNode
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.GameMode
import com.example.astrava.data.models.GraphicsQuality
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.OverlayType
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.models.RegionId
import com.example.astrava.game.quests.QuestStateEntry

data class ProfessionUi(
    val type: ProfessionType,
    val level: Int,
    val xp: Int,
    val xpToNext: Int,
    val actionsCompleted: Int
)

data class HeroRuntimeUi(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val level: Int,
    val xp: Int,
    val xpToNext: Int,
    val hp: Int,
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val energy: Float,
    val weaponItemId: String?,
    val specialWeaponItemId: String? = null,
    val armorItemId: String?,
    val isRanged: Boolean,
    val skill1Name: String,
    val skill1Cd: Float,
    val skill1MaxCd: Float,
    val skill2Name: String,
    val skill2Cd: Float,
    val skill2MaxCd: Float,
    val ultName: String
)

data class InteractPromptUi(
    val label: String,
    val subLabel: String,
    val isPortal: Boolean = false
)

data class BossBarUi(
    val name: String,
    val element: ElementType,
    val hp: Int,
    val maxHp: Int,
    val phase: Int,
    val appliedElement: ElementType?
)

data class FloatingTextUi(
    val id: Long,
    val text: String,
    val colorHex: Long,
    val normX: Float, // 0..1 screen space
    val normY: Float, // 0..1 screen space
    val scale: Float,
    val alpha: Float,
    val isReaction: Boolean
)

data class RegionBannerUi(
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val alpha: Float
)

data class ToastUi(
    val id: Long,
    val text: String,
    val accentHex: Long
)

enum class MinimapMarkerKind {
    QUEST,
    PORTAL,
    SHARD,
    ENEMY,
    BOSS,
    NPC
}

data class MinimapMarkerUi(
    val kind: MinimapMarkerKind,
    val normX: Float, // 0..1 region space
    val normZ: Float, // 0..1 region space
    val colorHex: Long
)

data class SideQuestSummaryUi(
    val questId: String,
    val title: String,
    val objectiveText: String,
    val starsLabel: String
)

data class GameUiState(
    val isLoaded: Boolean = false,
    val hasSavedGame: Boolean = false,
    val lockedPrimaryMode: LockedMode = LockedMode.NONE,
    val mode: GameMode = GameMode.MAIN_MENU,
    val overlay: OverlayType = OverlayType.NONE,
    val currentRegion: RegionId = RegionId.GREEN_VALLEY,
    val timeLabel: String = "Day",
    val activeHeroId: String = "kael",
    val heroes: List<HeroRuntimeUi> = emptyList(),
    val professions: List<ProfessionUi> = emptyList(),
    val gold: Int = 120,
    val campLevel: Int = 1,
    val fps: Int = 60,
    val drawCalls: Int = 0,
    val culledObjects: Int = 0,
    val particleCount: Int = 0,
    val frameCpuMs: Float = 0f,
    val shieldActive: Boolean = false,
    val stamina: Float = 100f,
    val maxStamina: Float = 100f,
    val isSprinting: Boolean = false,
    val dodgeCd: Float = 0f,
    val swapCd: Float = 0f,
    val specialWeaponCd: Float = 0f,
    val specialWeaponMaxCd: Float = 6.5f,
    val hasSpecialWeapon: Boolean = false,
    val playerMapX: Float = 0.5f,
    val playerMapZ: Float = 0.5f,
    val playerYawDeg: Float = 180f,
    val compassBearingDeg: Float = 0f,
    val minimapMarkers: List<MinimapMarkerUi> = emptyList(),
    val trackedQuestDistanceM: Int = 0,
    val sideQuestSummary: SideQuestSummaryUi? = null,
    val questReadyCount: Int = 0,
    val discoveredRegions: Set<RegionId> = setOf(RegionId.GREEN_VALLEY, RegionId.CAMP_SANCTUARY),
    val worldFlags: Set<String> = emptySet(),
    val collectedShardCount: Int = 0,
    val totalShardCount: Int = 10,
    val inventory: Map<String, Int> = emptyMap(),
    val quests: List<QuestStateEntry> = emptyList(),
    val trackedQuest: QuestStateEntry? = null,
    val activeDialogue: DialogueNode? = null,
    val interactPrompt: InteractPromptUi? = null,
    val activeBoss: BossBarUi? = null,
    val popups: List<FloatingTextUi> = emptyList(),
    val regionBanner: RegionBannerUi? = null,
    val toast: ToastUi? = null,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val cameraSensitivity: Float = 1.0f,
    val masterVolume: Float = 0.7f,
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val invertCameraY: Boolean = false,
    val showDamageNumbers: Boolean = true,
    val reducedCameraShake: Boolean = false,
    val reducedVfxIntensity: Boolean = false,
    val showPerfOverlay: Boolean = false,
    val glError: String? = null,
    val victoryAchieved: Boolean = false
) {
    val activeHero: HeroRuntimeUi?
        get() = heroes.firstOrNull { it.id == activeHeroId } ?: heroes.firstOrNull()
}
