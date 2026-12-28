package com.example.astrava.game.engine

import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.EnemyKind
import com.example.astrava.data.models.GraphicsQuality
import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.regions.RegionData
import com.example.astrava.game.world.LightingState

enum class VfxKind {
    SLASH_ARC,
    ARROW_BEAM,
    AEGIS_DOME,
    SOLAR_PILLAR,
    CONVERGENCE_RING,
    VOID_SIGIL,
    HEAL_RING,
    HIT_BURST,
    DASH_RING,
    BOSS_SLAM
}

data class RenderVfx(
    val kind: VfxKind,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val radius: Float,
    val progress: Float, // 0..1
    val r: Float,
    val g: Float,
    val b: Float,
    val element: ElementType = ElementType.SOLAR
)

data class RenderEnemy(
    val kind: EnemyKind,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val hpRatio: Float,
    val hitFlash: Float,
    val animTime: Float,
    val phase: Int,
    val appliedElement: ElementType?,
    val telegraphProgress: Float, // 0 if inactive, 0..1 charging
    val telegraphX: Float,
    val telegraphZ: Float,
    val telegraphRadius: Float
)

data class RenderNpc(
    val name: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val primaryColor: Triple<Float, Float, Float>,
    val accentColor: Triple<Float, Float, Float>,
    val isCompanion: Boolean,
    val animTime: Float
)

data class RenderShard(
    val x: Float,
    val y: Float,
    val z: Float,
    val r: Float,
    val g: Float,
    val b: Float
)

data class RenderFrame(
    val region: RegionDef = RegionData.GREEN_VALLEY,
    val regionId: RegionId = RegionId.GREEN_VALLEY,
    val lighting: LightingState = LightingState(0.5f, 0.8f, 0.4f, 1.0f, "Day"),
    val globalTime: Float = 0f,
    val eyeX: Float = 0f,
    val eyeY: Float = 7f,
    val eyeZ: Float = 16f,
    val lookX: Float = 0f,
    val lookY: Float = 1.6f,
    val lookZ: Float = 0f,
    val playerX: Float = 0f,
    val playerY: Float = 0f,
    val playerZ: Float = 6f,
    val playerYawDeg: Float = 180f,
    val playerHeroId: String = "kael",
    val playerMoveSpeedNorm: Float = 0f,
    val playerAttackAnim: Float = 0f,
    val playerComboStep: Int = 0,
    val playerAirborne: Boolean = false,
    val playerVelY: Float = 0f,
    val playerDodging: Boolean = false,
    val playerDodgeProgress: Float = 0f,
    val playerShieldActive: Boolean = false,
    val playerHitStagger: Float = 0f,
    val playerAnimStateName: String = "IDLE",
    val playerStridePhase: Float = 0f,
    val playerAnimBlend: Float = 1f,
    val playerLandingSquash: Float = 0f,
    val playerSprinting: Boolean = false,
    val playerTurnLean: Float = 0f,
    val playerClothSway: Float = 0f,
    val playerEquippedWeaponId: String? = null,
    val playerSpecialWeaponId: String? = null,
    val isMenuVista: Boolean = false,
    val isDialogueCam: Boolean = false,
    val waterLevel: Float = -0.35f,
    val playerPrimaryColor: Triple<Float, Float, Float> = Triple(0.16f, 0.28f, 0.58f),
    val playerAccentColor: Triple<Float, Float, Float> = Triple(0.36f, 0.88f, 1.0f),
    val playerHairColor: Triple<Float, Float, Float> = Triple(0.08f, 0.10f, 0.16f),
    val lilyX: Float = 2.6f,
    val lilyY: Float = 0f,
    val lilyZ: Float = 6.4f,
    val lilyYawDeg: Float = 180f,
    val showLilyCompanion: Boolean = true,
    val enemies: List<RenderEnemy> = emptyList(),
    val npcs: List<RenderNpc> = emptyList(),
    val shards: List<RenderShard> = emptyList(),
    val vfxList: List<RenderVfx> = emptyList(),
    val particleScale: Float = 1.0f,
    val reducedVfxIntensity: Boolean = false,
    val quality: GraphicsQuality = GraphicsQuality.HIGH
)
