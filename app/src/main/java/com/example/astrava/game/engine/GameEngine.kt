package com.example.astrava.game.engine

import android.opengl.Matrix
import com.example.astrava.data.characters.CharacterData
import com.example.astrava.data.config.GameConfig
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.GameMode
import com.example.astrava.data.models.GraphicsQuality
import com.example.astrava.data.models.HeroDef
import com.example.astrava.data.models.ItemCategory
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.OverlayType
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.models.QuestDef
import com.example.astrava.data.models.QuestRank
import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.regions.RegionData
import com.example.astrava.data.story.StoryData
import com.example.astrava.game.animation.CharacterAnimState
import com.example.astrava.game.animation.CharacterAnimationController
import com.example.astrava.game.camera.ThirdPersonCamera
import com.example.astrava.game.combat.ElementSystem
import com.example.astrava.game.enemies.ActiveEnemy
import com.example.astrava.game.enemies.EnemyAIManager
import com.example.astrava.game.math.Math3D
import com.example.astrava.game.physics.CollisionSystem
import com.example.astrava.game.physics.InteractTarget
import com.example.astrava.game.quests.QuestManager
import com.example.astrava.game.world.WeatherDayNight
import com.example.astrava.game.world.WorldManager
import com.example.astrava.persistence.HeroProgressEntity
import com.example.astrava.persistence.LoadedSaveData
import com.example.astrava.persistence.ProfessionProgressEntity
import com.example.astrava.persistence.SaveSlotEntity
import com.example.astrava.state.BossBarUi
import com.example.astrava.state.FloatingTextUi
import com.example.astrava.state.GameUiState
import com.example.astrava.state.HeroRuntimeUi
import com.example.astrava.state.InteractPromptUi
import com.example.astrava.state.MinimapMarkerKind
import com.example.astrava.state.MinimapMarkerUi
import com.example.astrava.state.ProfessionUi
import com.example.astrava.state.RegionBannerUi
import com.example.astrava.state.SideQuestSummaryUi
import com.example.astrava.state.ToastUi
import com.example.astrava.systems.audio.AudioSystem
import com.example.astrava.systems.audio.SoundEffect
import com.example.astrava.systems.performance.PerformanceManager
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class HeroRuntimeState(
    val def: HeroDef,
    var level: Int = 1,
    var xp: Int = 0,
    var hp: Int = def.baseHp,
    var energy: Float = 40f,
    var weaponItemId: String? = null,
    var specialWeaponItemId: String? = null,
    var armorItemId: String? = null,
    var skill1Cd: Float = 0f,
    var skill2Cd: Float = 0f
) {
    fun xpToNext(): Int = 100 + (level - 1) * 75

    fun maxHp(): Int {
        val armorBonus = armorItemId?.let { StoryData.itemById(it)?.hpBonus } ?: 0
        val specialHp = specialWeaponItemId?.let { StoryData.itemById(it)?.hpBonus } ?: 0
        return def.baseHp + (level - 1) * 34 + armorBonus + specialHp
    }

    fun atk(): Int {
        val weaponBonus = weaponItemId?.let { StoryData.itemById(it)?.atkBonus } ?: 0
        val specialBonus = specialWeaponItemId?.let { StoryData.itemById(it)?.atkBonus } ?: 0
        return def.baseAtk + (level - 1) * 6 + weaponBonus + specialBonus
    }

    fun defStat(): Int {
        val armorBonus = armorItemId?.let { StoryData.itemById(it)?.defBonus } ?: 0
        val specialDef = specialWeaponItemId?.let { StoryData.itemById(it)?.defBonus } ?: 0
        return def.baseDef + (level - 1) * 3 + armorBonus + specialDef
    }

    fun gainXp(amount: Int): Boolean {
        xp += amount
        var leveled = false
        while (xp >= xpToNext() && level < 50) {
            xp -= xpToNext()
            level++
            hp = maxHp()
            leveled = true
        }
        return leveled
    }

    fun toUi(): HeroRuntimeUi = HeroRuntimeUi(
        id = def.id,
        name = def.name,
        title = def.title,
        element = def.element,
        level = level,
        xp = xp,
        xpToNext = xpToNext(),
        hp = hp.coerceIn(0, maxHp()),
        maxHp = maxHp(),
        atk = atk(),
        def = defStat(),
        energy = energy.coerceIn(0f, 100f),
        weaponItemId = weaponItemId,
        specialWeaponItemId = specialWeaponItemId,
        armorItemId = armorItemId,
        isRanged = def.isRanged,
        skill1Name = def.skill1Name,
        skill1Cd = skill1Cd,
        skill1MaxCd = def.skill1Cooldown,
        skill2Name = def.skill2Name,
        skill2Cd = skill2Cd,
        skill2MaxCd = def.skill2Cooldown,
        ultName = def.ultName
    )

    fun toEntity(): HeroProgressEntity = HeroProgressEntity(
        heroId = def.id,
        level = level,
        xp = xp,
        currentHp = hp.coerceIn(0, maxHp()),
        energy = energy.coerceIn(0f, 100f),
        weaponItemId = weaponItemId,
        specialWeaponItemId = specialWeaponItemId,
        armorItemId = armorItemId
    )
}

private class ActiveVfx(
    val kind: VfxKind,
    var x: Float,
    var y: Float,
    var z: Float,
    val yawDeg: Float,
    val radius: Float,
    var elapsed: Float,
    val duration: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val element: ElementType = ElementType.SOLAR
)

private class WorldPopup(
    val id: Long,
    val text: String,
    val colorHex: Long,
    var worldX: Float,
    var worldY: Float,
    var worldZ: Float,
    var elapsed: Float,
    val duration: Float,
    val isReaction: Boolean
)

class GameEngine(
    private val audioSystem: AudioSystem,
    private val perfManager: PerformanceManager,
    private val onAutoSaveRequest: () -> Unit
) {
    private val lock = Any()
    private val world = WorldManager()
    private val weatherDayNight = WeatherDayNight()
    private val collision = CollisionSystem()
    private val camera = ThirdPersonCamera()
    private val enemyAI = EnemyAIManager()
    private val questManager = QuestManager()

    private val heroes: MutableMap<String, HeroRuntimeState> = linkedMapOf(
        CharacterData.KAEL.id to HeroRuntimeState(CharacterData.KAEL),
        CharacterData.SERA.id to HeroRuntimeState(CharacterData.SERA)
    )
    private var activeHeroId: String = CharacterData.KAEL.id
    private var lockedPrimaryMode: LockedMode = LockedMode.NONE
    private var mode: GameMode = GameMode.MAIN_MENU
    private var overlay: OverlayType = OverlayType.NONE
    private var gold: Int = 150
    private var campLevel: Int = 1
    private var totalPlayTimeSec: Float = 0f
    private val inventory: MutableMap<String, Int> = mutableMapOf()
    private val worldFlags: MutableSet<String> = mutableSetOf("visited_green-valley", "visited_camp-sanctuary")
    private val professions: MutableMap<ProfessionType, ProfessionRuntimeState> = linkedMapOf<ProfessionType, ProfessionRuntimeState>().apply {
        ProfessionType.entries.forEach { put(it, ProfessionRuntimeState(it)) }
    }
    private var activeDialogueId: String? = null
    private var victoryAchieved: Boolean = false

    private class ProfessionRuntimeState(
        val type: ProfessionType,
        var level: Int = 1,
        var xp: Int = 0,
        var actionsCompleted: Int = 0
    ) {
        fun xpToNext(): Int = 80 + (level - 1) * 45
        fun gainXp(amount: Int): Boolean {
            xp += amount
            actionsCompleted++
            var leveled = false
            while (xp >= xpToNext() && level < 50) {
                xp -= xpToNext()
                level++
                leveled = true
            }
            return leveled
        }
        fun toUi(): ProfessionUi = ProfessionUi(type, level, xp, xpToNext(), actionsCompleted)
        fun toEntity(): ProfessionProgressEntity = ProfessionProgressEntity(type.id, level, xp, actionsCompleted)
    }

    // Player physics & action state
    private var px = 0f
    private var py = 0f
    private var pz = 6f
    private var pVy = 0f
    private var pYawDeg = 180f
    private var grounded = true
    private var moveInputX = 0f
    private var moveInputY = 0f
    private var moveSpeedNorm = 0f
    private var pVx = 0f
    private var pVz = 0f
    private var sprintRequested = false
    private var isSprinting = false
    private var stamina = GameConfig.PLAYER_MAX_STAMINA
    private var dodgeTimer = 0f
    private var dodgeCd = 0f
    private var dodgeDirX = 0f
    private var dodgeDirZ = -1f
    private var swapCd = 0f
    private var attackCd = 0f
    private var attackAnim = 0f
    private var specialWeaponCd = 0f
    private var comboStep = 0
    private var shieldTimer = 0f
    private var shieldHp = 0
    private var hitStopTimer = 0f
    private val animController = CharacterAnimationController()
    private var prevYawDeg = 180f

    // Lily companion state
    private var lilyX = 2.4f
    private var lilyY = 0f
    private var lilyZ = 6.5f
    private var lilyYaw = 180f
    private var lilyHealCd = 10f

    private var hitStaggerTimer = 0f

    // Camera & Accessibility settings
    private var camSensitivity = 1.0f
    private var invertCamY = false
    private var showDamageNumbers = true
    private var reducedCameraShake = false
    private var reducedVfxIntensity = false
    private var showPerfOverlay = false
    private var viewportAspect = 1.0f

    // Runtime visual state
    private var globalTime = 0f
    private var lastAutoSaveTime = 0f
    private var footstepTimer = 0f
    private val activeVfx = mutableListOf<ActiveVfx>()
    private val popups = mutableListOf<WorldPopup>()
    private var nextPopupId = 1L
    private var currentInteract: InteractTarget? = null
    private var currentBoss: ActiveEnemy? = null

    private var bannerTitle = ""
    private var bannerSubtitle = ""
    private var bannerAccent = 0xFF5CE1FFL
    private var bannerTimer = 0f
    private var toastIdCounter = 1L
    private var currentToast: ToastUi? = null
    private var toastTimer = 0f

    // Pre-allocated matrices for fast screen projection of 3D damage popups
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val tempVec4 = FloatArray(4)
    private val tempRes4 = FloatArray(4)

    @Volatile var latestRenderFrame: RenderFrame = RenderFrame()
        private set

    init {
        spawnCurrentRegionEntities()
        syncGroundHeights()
    }

    fun applySettings(
        quality: GraphicsQuality,
        sensitivity: Float,
        invertY: Boolean,
        damageNumbers: Boolean,
        reducedShake: Boolean = false,
        reducedVfx: Boolean = false,
        perfOverlay: Boolean = false
    ) {
        synchronized(lock) {
            perfManager.targetQuality = quality
            camSensitivity = sensitivity
            invertCamY = invertY
            showDamageNumbers = damageNumbers
            reducedCameraShake = reducedShake
            reducedVfxIntensity = reducedVfx
            showPerfOverlay = perfOverlay
            camera.shakeScale = if (reducedShake) 0.25f else 1.0f
        }
    }

    fun setViewportAspect(aspect: Float) {
        if (aspect > 0.1f && aspect < 10f) {
            viewportAspect = aspect
        }
    }

    fun reportRenderStats(drawCalls: Int, culledObjects: Int, particleCount: Int, cpuMs: Float) {
        perfManager.recordRenderStats(drawCalls, culledObjects, particleCount, cpuMs)
    }

    fun loadSave(data: LoadedSaveData, startMode: GameMode) {
        synchronized(lock) {
            heroes.clear()
            for (def in CharacterData.ALL_HEROES) {
                val saved = data.heroes.firstOrNull { it.heroId == def.id }
                val st = HeroRuntimeState(
                    def = def,
                    level = saved?.level ?: 1,
                    xp = saved?.xp ?: 0,
                    hp = (saved?.currentHp ?: def.baseHp).coerceAtLeast(1),
                    energy = saved?.energy ?: 40f,
                    weaponItemId = saved?.weaponItemId,
                    specialWeaponItemId = saved?.specialWeaponItemId,
                    armorItemId = saved?.armorItemId
                )
                heroes[def.id] = st
            }
            activeHeroId = data.slot.activeHeroId.takeIf { it in heroes } ?: CharacterData.KAEL.id
            lockedPrimaryMode = runCatching {
                LockedMode.valueOf(data.slot.lockedPrimaryMode)
            }.getOrDefault(if (startMode == GameMode.NORMAL_LIFE) LockedMode.NORMAL_LIFE else LockedMode.STORY)
            if (lockedPrimaryMode == LockedMode.NONE) {
                lockedPrimaryMode = if (startMode == GameMode.NORMAL_LIFE) LockedMode.NORMAL_LIFE else LockedMode.STORY
            }
            professions.clear()
            ProfessionType.entries.forEach { pType ->
                val saved = data.professions.firstOrNull { ProfessionType.fromId(it.professionId) == pType }
                professions[pType] = ProfessionRuntimeState(
                    type = pType,
                    level = (saved?.level ?: 1).coerceAtLeast(1),
                    xp = (saved?.xp ?: 0).coerceAtLeast(0),
                    actionsCompleted = (saved?.actionsCompleted ?: 0).coerceAtLeast(0)
                )
            }
            gold = data.slot.gold
            campLevel = data.slot.campLevel
            weatherDayNight.timeSec = data.slot.dayTimeSec
            totalPlayTimeSec = data.slot.totalPlayTimeSec
            inventory.clear()
            inventory.putAll(data.inventory)
            worldFlags.clear()
            worldFlags.addAll(data.flags)
            worldFlags.add("visited_green-valley")
            worldFlags.add("visited_camp-sanctuary")
            questManager.loadFromEntities(data.quests)
            questManager.trackedQuestId = data.slot.trackedQuestId
            victoryAchieved = "defeated_sky_boss" in worldFlags

            val region = if (startMode == GameMode.NORMAL_LIFE) {
                RegionId.CAMP_SANCTUARY
            } else {
                RegionId.fromId(data.slot.currentRegionId)
            }
            enterRegionInternal(
                region,
                if (startMode == GameMode.NORMAL_LIFE) 0f else data.slot.playerX,
                if (startMode == GameMode.NORMAL_LIFE) 5f else data.slot.playerZ,
                showBanner = true
            )
            mode = startMode
            overlay = OverlayType.NONE
            activeDialogueId = null
            pVx = 0f
            pVz = 0f
            sprintRequested = false
            isSprinting = false
            stamina = GameConfig.PLAYER_MAX_STAMINA
            specialWeaponCd = 0f
            animController.reset()
        }
    }

    fun startMainMenuVista() {
        synchronized(lock) {
            mode = GameMode.MAIN_MENU
            overlay = OverlayType.NONE
            activeDialogueId = null
            enterRegionInternal(RegionId.GREEN_VALLEY, 0f, 6f, showBanner = false)
            pVx = 0f
            pVz = 0f
            sprintRequested = false
            isSprinting = false
            stamina = GameConfig.PLAYER_MAX_STAMINA
            specialWeaponCd = 0f
            animController.reset()
        }
    }

    fun setOverlay(target: OverlayType) {
        synchronized(lock) {
            overlay = target
            if (target != OverlayType.DIALOGUE) activeDialogueId = null
            if (target != OverlayType.NONE) {
                moveInputX = 0f
                moveInputY = 0f
                sprintRequested = false
                isSprinting = false
                pVx = 0f
                pVz = 0f
            }
        }
    }

    fun setJoystickInput(x: Float, y: Float) {
        moveInputX = x.coerceIn(-1f, 1f)
        moveInputY = y.coerceIn(-1f, 1f)
    }

    fun addCameraDrag(dx: Float, dy: Float) {
        if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
        synchronized(lock) {
            camera.addOrbit(dx, dy, camSensitivity, invertCamY)
        }
    }

    fun setSprinting(enabled: Boolean) {
        synchronized(lock) {
            sprintRequested = enabled
        }
    }

    fun toggleSprint() {
        synchronized(lock) {
            sprintRequested = !sprintRequested
            if (sprintRequested && stamina < 8f) {
                sprintRequested = false
                showToast("Stamina recovering...", 0xFFFFB84D)
            }
        }
    }

    fun triggerJump() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            if (grounded) {
                pVy = GameConfig.PLAYER_JUMP_VELOCITY
                grounded = false
                animController.triggerAction(CharacterAnimState.JUMP_START, 0.16f)
                audioSystem.playSfx(SoundEffect.DODGE)
            }
        }
    }

    fun triggerDodge() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            if (dodgeCd > 0f || dodgeTimer > 0f) return
            if (stamina < 10f) {
                showToast("Low stamina", 0xFFFFB84D)
                return
            }
            stamina = (stamina - GameConfig.PLAYER_DODGE_STAMINA_COST).coerceAtLeast(0f)
            val (fx, fz) = camera.forward2D()
            val (rx, rz) = camera.right2D()
            val rawX = fx * moveInputY + rx * moveInputX
            val rawZ = fz * moveInputY + rz * moveInputX
            val dir = if (abs(rawX) > 0.05f || abs(rawZ) > 0.05f) {
                Math3D.normalize2D(rawX, rawZ)
            } else {
                Math3D.sinDeg(pYawDeg) to Math3D.cosDeg(pYawDeg)
            }
            dodgeDirX = dir.first
            dodgeDirZ = dir.second
            pYawDeg = Math3D.yawDegFromDir(dodgeDirX, dodgeDirZ)
            dodgeTimer = GameConfig.PLAYER_DODGE_DURATION
            dodgeCd = GameConfig.PLAYER_DODGE_COOLDOWN
            animController.triggerAction(CharacterAnimState.DODGE, GameConfig.PLAYER_DODGE_DURATION)
            val hero = activeHeroState()
            activeVfx.add(ActiveVfx(VfxKind.DASH_RING, px, py + 0.25f, pz, pYawDeg, 1.4f, 0f, 0.35f, hero.def.accentColor.first, hero.def.accentColor.second, hero.def.accentColor.third, hero.def.element))
            audioSystem.playSfx(SoundEffect.DODGE)
        }
    }

    fun triggerAttack() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            if (attackCd > 0f) return
            val hero = activeHeroState()
            attackAnim = 1.0f
            comboStep = (comboStep + 1) % 3
            attackCd = if (hero.def.isRanged) 0.34f else 0.28f
            val atkState = when (comboStep) {
                0 -> CharacterAnimState.ATTACK_1
                1 -> CharacterAnimState.ATTACK_2
                else -> CharacterAnimState.ATTACK_3
            }
            animController.triggerAction(atkState, attackCd + 0.06f)

            val target = findNearestEnemyInFront(if (hero.def.isRanged) GameConfig.ATTACK_RANGE_RANGED else GameConfig.ATTACK_RANGE_MELEE + 2.5f)
            if (target != null) {
                pYawDeg = Math3D.yawDegFromDir(target.x - px, target.z - pz)
            }
            val fx = Math3D.sinDeg(pYawDeg)
            val fz = Math3D.cosDeg(pYawDeg)

            if (hero.def.isRanged) {
                val endX = target?.x ?: (px + fx * 12f)
                val endZ = target?.z ?: (pz + fz * 12f)
                activeVfx.add(ActiveVfx(VfxKind.ARROW_BEAM, px + fx * 0.8f, py + 1.25f, pz + fz * 0.8f, pYawDeg, Math3D.dist2D(px, pz, endX, endZ).coerceIn(4f, 16f), 0f, 0.26f, hero.def.accentColor.first, hero.def.accentColor.second, hero.def.accentColor.third, hero.def.element))
                audioSystem.playSfx(SoundEffect.ARROW)
                if (target != null) {
                    applyDamageToEnemy(target, (hero.atk() * (1.0f + comboStep * 0.14f)).toInt(), hero.def.element, isCrit = comboStep == 2)
                }
            } else {
                activeVfx.add(ActiveVfx(VfxKind.SLASH_ARC, px + fx * 1.4f, py + 1.15f, pz + fz * 1.4f, pYawDeg + (comboStep - 1) * 18f, 2.7f, 0f, 0.24f, hero.def.accentColor.first, hero.def.accentColor.second, hero.def.accentColor.third, hero.def.element))
                audioSystem.playSfx(SoundEffect.SLASH)
                var hitAny = false
                for (e in enemyAI.enemies) {
                    if (!e.alive) continue
                    val d = Math3D.dist2D(px, pz, e.x, e.z)
                    if (d <= GameConfig.ATTACK_RANGE_MELEE + e.kind.radius) {
                        applyDamageToEnemy(e, (hero.atk() * (1.0f + comboStep * 0.18f)).toInt(), hero.def.element, isCrit = comboStep == 2)
                        hitAny = true
                    }
                }
                if (hitAny) camera.addShake(0.08f)
            }
        }
    }

    fun triggerSpecialWeaponAction() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            val hero = activeHeroState()
            val spId = hero.specialWeaponItemId
            if (spId == null) {
                showToast("Equip a Special Second Weapon in Party menu", 0xFFF2C96B)
                overlay = OverlayType.CHARACTER
                audioSystem.playSfx(SoundEffect.UI_CLICK)
                return
            }
            if (specialWeaponCd > 0f) return
            specialWeaponCd = GameConfig.SPECIAL_WEAPON_COOLDOWN
            attackAnim = 1.0f
            animController.triggerAction(CharacterAnimState.SPECIAL_WEAPON, 0.42f)
            val spItem = StoryData.itemById(spId)
            val elem = hero.def.secondaryElement
            val target = findNearestEnemyInFront(14f)
            if (target != null) {
                pYawDeg = Math3D.yawDegFromDir(target.x - px, target.z - pz)
            }
            val fx = Math3D.sinDeg(pYawDeg)
            val fz = Math3D.cosDeg(pYawDeg)
            activeVfx.add(ActiveVfx(VfxKind.CONVERGENCE_RING, px, py + 0.18f, pz, pYawDeg, 4.6f, 0f, 0.55f, elem.r, elem.g, elem.b, elem))
            activeVfx.add(ActiveVfx(VfxKind.SLASH_ARC, px + fx * 2.0f, py + 1.3f, pz + fz * 2.0f, pYawDeg, 4.4f, 0f, 0.36f, 1.0f, 0.86f, 0.40f, elem))
            spawnPopup(spItem?.name?.uppercase() ?: "RELIC STRIKE", elem.colorHex, px, py + 2.6f, pz, isReaction = true)
            audioSystem.playSfx(SoundEffect.SKILL)
            camera.addShake(0.22f)
            for (e in enemyAI.enemies) {
                if (e.alive && Math3D.dist2D(px, pz, e.x, e.z) <= 6.8f + e.kind.radius) {
                    applyDamageToEnemy(e, (hero.atk() * 1.95f).toInt(), elem, isCrit = true)
                }
            }
            hero.energy = (hero.energy + 14f).coerceAtMost(100f)
        }
    }

    fun triggerSkill1() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            val hero = activeHeroState()
            if (hero.skill1Cd > 0f) return
            hero.skill1Cd = hero.def.skill1Cooldown
            attackAnim = 1.0f
            animController.triggerAction(CharacterAnimState.SKILL_1, 0.42f)
            val target = findNearestEnemyInFront(16f)
            if (target != null) {
                pYawDeg = Math3D.yawDegFromDir(target.x - px, target.z - pz)
            }
            val fx = Math3D.sinDeg(pYawDeg)
            val fz = Math3D.cosDeg(pYawDeg)
            val elem = hero.def.skill1Element
            audioSystem.playSfx(SoundEffect.SKILL)
            camera.addShake(0.18f)

            if (hero.def.id == "kael") {
                // Tidebreaker Arc sweeping wave
                activeVfx.add(ActiveVfx(VfxKind.SLASH_ARC, px + fx * 2.2f, py + 1.2f, pz + fz * 2.2f, pYawDeg, 5.2f, 0f, 0.45f, elem.r, elem.g, elem.b, elem))
                activeVfx.add(ActiveVfx(VfxKind.SLASH_ARC, px + fx * 3.0f, py + 1.4f, pz + fz * 3.0f, pYawDeg + 22f, 4.4f, 0f, 0.38f, 0.7f, 0.96f, 1.0f, elem))
                for (e in enemyAI.enemies) {
                    if (e.alive && Math3D.dist2D(px, pz, e.x, e.z) <= 6.2f + e.kind.radius) {
                        applyDamageToEnemy(e, (hero.atk() * 2.35f).toInt(), elem, isCrit = true)
                    }
                }
            } else {
                // Sera Void Piercer beam
                activeVfx.add(ActiveVfx(VfxKind.ARROW_BEAM, px + fx * 0.9f, py + 1.3f, pz + fz * 0.9f, pYawDeg, 16f, 0f, 0.46f, elem.r, elem.g, elem.b, elem))
                activeVfx.add(ActiveVfx(VfxKind.VOID_SIGIL, px + fx * 2.2f, py + 1.3f, pz + fz * 2.2f, pYawDeg, 2.2f, 0f, 0.45f, elem.r, elem.g, elem.b, elem))
                for (e in enemyAI.enemies) {
                    if (!e.alive) continue
                    val d = Math3D.dist2D(px, pz, e.x, e.z)
                    if (d <= 16f) {
                        val toEx = (e.x - px) / d.coerceAtLeast(0.01f)
                        val toEz = (e.z - pz) / d.coerceAtLeast(0.01f)
                        if (toEx * fx + toEz * fz > 0.65f || d < 3.5f) {
                            applyDamageToEnemy(e, (hero.atk() * 2.55f).toInt(), elem, isCrit = true)
                        }
                    }
                }
            }
            hero.energy = (hero.energy + 18f).coerceAtMost(100f)
        }
    }

    fun triggerSkill2() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            val hero = activeHeroState()
            if (hero.skill2Cd > 0f) return
            hero.skill2Cd = hero.def.skill2Cooldown
            animController.triggerAction(CharacterAnimState.SKILL_2, 0.48f)
            val elem = hero.def.skill2Element
            audioSystem.playSfx(SoundEffect.SKILL)

            if (hero.def.id == "kael") {
                // Aegis crystalline dome barrier
                shieldTimer = 7.0f
                shieldHp = (hero.maxHp() * 0.35f).toInt()
                activeVfx.add(ActiveVfx(VfxKind.AEGIS_DOME, px, py, pz, 0f, 2.8f, 0f, 1.0f, elem.r, elem.g, elem.b, elem))
                spawnPopup("AEGIS SHIELD", 0xFF5CE1FF, px, py + 2.5f, pz, isReaction = true)
                for (e in enemyAI.enemies) {
                    if (e.alive && Math3D.dist2D(px, pz, e.x, e.z) <= 5.2f + e.kind.radius) {
                        applyDamageToEnemy(e, (hero.atk() * 1.45f).toInt(), elem, isCrit = false)
                    }
                }
            } else {
                // Sera Solar Pillar ground slam at target or forward
                val target = findNearestEnemyInFront(14f)
                val tx = target?.x ?: (px + Math3D.sinDeg(pYawDeg) * 6f)
                val tz = target?.z ?: (pz + Math3D.cosDeg(pYawDeg) * 6f)
                val ty = world.sampleHeight(world.currentRegionId, tx, tz)
                activeVfx.add(ActiveVfx(VfxKind.SOLAR_PILLAR, tx, ty, tz, 0f, 4.2f, 0f, 0.85f, elem.r, elem.g, elem.b, elem))
                camera.addShake(0.28f)
                for (e in enemyAI.enemies) {
                    if (e.alive && Math3D.dist2D(tx, tz, e.x, e.z) <= 4.8f + e.kind.radius) {
                        applyDamageToEnemy(e, (hero.atk() * 2.4f).toInt(), elem, isCrit = true)
                    }
                }
            }
            hero.energy = (hero.energy + 16f).coerceAtMost(100f)
        }
    }

    fun triggerUltimate() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            val hero = activeHeroState()
            if (hero.energy < 100f) {
                showToast("Ultimate charging (${hero.energy.toInt()}%)", hero.def.element.colorHex)
                return
            }
            hero.energy = 0f
            animController.triggerAction(CharacterAnimState.ULTIMATE, 0.72f)
            audioSystem.playSfx(SoundEffect.ULTIMATE)
            camera.addShake(0.42f)
            hitStopTimer = 0.08f
            val elem = hero.def.secondaryElement
            if (hero.def.id == "kael") {
                activeVfx.add(ActiveVfx(VfxKind.CONVERGENCE_RING, px, py + 0.1f, pz, 0f, 8.2f, 0f, 1.35f, 0.34f, 0.90f, 1.0f, ElementType.CRYO))
                activeVfx.add(ActiveVfx(VfxKind.SOLAR_PILLAR, px, py, pz, 0f, 5.2f, 0f, 1.1f, 0.34f, 0.95f, 0.66f, ElementType.ANEMO))
                spawnPopup("ASTRAL CONVERGENCE!", 0xFF5CE1FF, px, py + 3.0f, pz, isReaction = true)
            } else {
                activeVfx.add(ActiveVfx(VfxKind.VOID_SIGIL, px, py + 0.3f, pz, 0f, 8.5f, 0f, 1.4f, 0.80f, 0.38f, 1.0f, ElementType.VOID))
                activeVfx.add(ActiveVfx(VfxKind.CONVERGENCE_RING, px, py + 0.1f, pz, 0f, 7.6f, 0f, 1.3f, 1.0f, 0.86f, 0.38f, ElementType.SOLAR))
                spawnPopup("SCRIPT UNBOUND!", 0xFFD06BFF, px, py + 3.0f, pz, isReaction = true)
            }
            for (e in enemyAI.enemies) {
                if (e.alive && Math3D.dist2D(px, pz, e.x, e.z) <= 10.5f + e.kind.radius) {
                    applyDamageToEnemy(e, (hero.atk() * 4.6f).toInt(), elem, isCrit = true)
                }
            }
        }
    }

    fun triggerSwapHero() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE || swapCd > 0f) return
            val nextId = if (activeHeroId == CharacterData.KAEL.id) CharacterData.SERA.id else CharacterData.KAEL.id
            activeHeroId = nextId
            swapCd = 1.0f
            val hero = activeHeroState()
            activeVfx.add(ActiveVfx(VfxKind.DASH_RING, px, py + 0.8f, pz, 0f, 2.2f, 0f, 0.4f, hero.def.accentColor.first, hero.def.accentColor.second, hero.def.accentColor.third, hero.def.element))
            spawnPopup(hero.def.name.uppercase(), hero.def.element.colorHex, px, py + 2.4f, pz, isReaction = false)
            audioSystem.playSfx(SoundEffect.DODGE)
        }
    }

    fun triggerInteract() {
        synchronized(lock) {
            if (mode == GameMode.MAIN_MENU || overlay != OverlayType.NONE) return
            val target = currentInteract ?: return
            when (target) {
                is InteractTarget.Npc -> {
                    activeDialogueId = target.dialogueId
                    overlay = OverlayType.DIALOGUE
                    animController.triggerAction(CharacterAnimState.INTERACT, 0.4f)
                    audioSystem.playSfx(SoundEffect.UI_CLICK)
                }
                is InteractTarget.Portal -> {
                    enterRegionInternal(target.targetRegion, target.targetX, target.targetZ, showBanner = true)
                    // Strict mode lock: never switch Story saves into Normal Life or vice versa
                    mode = if (lockedPrimaryMode == LockedMode.NORMAL_LIFE) GameMode.NORMAL_LIFE else GameMode.STORY
                    audioSystem.playSfx(SoundEffect.PORTAL)
                    onAutoSaveRequest()
                }
                is InteractTarget.Shard -> {
                    worldFlags.add("collected_${target.shardId}")
                    inventory[target.itemId] = (inventory[target.itemId] ?: 0) + 1
                    activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, target.x, world.sampleHeight(world.currentRegionId, target.x, target.z), target.z, 0f, 2.2f, 0f, 0.65f, 1.0f, 0.88f, 0.42f))
                    audioSystem.playSfx(SoundEffect.PICKUP)
                    showToast("Collected ${target.shardLabel}!", 0xFFF2C96B)
                    handleQuestEvent("collect_${target.itemId}")
                    onAutoSaveRequest()
                }
                is InteractTarget.CampStation -> {
                    overlay = OverlayType.CAMP
                    audioSystem.playSfx(SoundEffect.UI_CLICK)
                }
            }
        }
    }

    fun selectDialogueChoice(nextNodeId: String?, flagToSet: String?, questTrigger: String?, actionKey: String?) {
        synchronized(lock) {
            audioSystem.playSfx(SoundEffect.UI_CLICK)
            if (flagToSet != null) worldFlags.add(flagToSet)
            if (questTrigger != null) handleQuestEvent(questTrigger)
            when (actionKey) {
                "goto_camp" -> {
                    activeDialogueId = null
                    overlay = OverlayType.NONE
                    if (lockedPrimaryMode == LockedMode.NORMAL_LIFE) {
                        enterRegionInternal(RegionId.CAMP_SANCTUARY, 0f, 6f, showBanner = true)
                        onAutoSaveRequest()
                    } else {
                        showToast("This save is locked to Story Mode.", 0xFFF2C96B)
                    }
                    return
                }
                "open_camp_panel" -> {
                    activeDialogueId = null
                    overlay = OverlayType.CAMP
                    return
                }
                "camp_rest" -> {
                    activeDialogueId = null
                    overlay = OverlayType.NONE
                    restAtCamp()
                    return
                }
            }
            if (nextNodeId != null && nextNodeId in StoryData.DIALOGUES) {
                activeDialogueId = nextNodeId
            } else {
                activeDialogueId = null
                overlay = OverlayType.NONE
            }
        }
    }

    fun travelToRegion(regionId: RegionId) {
        synchronized(lock) {
            if (regionId == RegionId.CAMP_SANCTUARY && lockedPrimaryMode == LockedMode.STORY) {
                showToast("This save slot is locked to Story Mode.", 0xFFF2C96B)
                return
            }
            val (sx, sz) = if (regionId == RegionId.CAMP_SANCTUARY) 0f to 6f else 0f to 16f
            enterRegionInternal(regionId, sx, sz, showBanner = true)
            mode = if (lockedPrimaryMode == LockedMode.NORMAL_LIFE) GameMode.NORMAL_LIFE else GameMode.STORY
            overlay = OverlayType.NONE
            audioSystem.playSfx(SoundEffect.PORTAL)
            onAutoSaveRequest()
        }
    }

    fun restAtCamp() {
        synchronized(lock) {
            for (h in heroes.values) {
                h.hp = h.maxHp()
                h.energy = 100f
            }
            activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, px, py, pz, 0f, 4.2f, 0f, 1.0f, 0.55f, 0.95f, 0.55f))
            audioSystem.playSfx(SoundEffect.HEAL)
            showToast("Party rested by the hearth — HP & Energy full!", 0xFF57E3A8)
            onAutoSaveRequest()
        }
    }

    fun upgradeCamp() {
        synchronized(lock) {
            val cost = 100 + campLevel * 90
            if (gold < cost) {
                showToast("Need $cost gold to upgrade Hearth Camp.", 0xFFFF7847)
                return
            }
            gold -= cost
            campLevel++
            inventory["camp_herb"] = (inventory["camp_herb"] ?: 0) + 2
            audioSystem.playSfx(SoundEffect.PICKUP)
            showToast("Hearth Camp upgraded to Tier $campLevel!", 0xFFF2C96B)
            onAutoSaveRequest()
        }
    }

    fun useItem(itemId: String) {
        synchronized(lock) {
            val count = inventory[itemId] ?: 0
            if (count <= 0) return
            val item = StoryData.itemById(itemId) ?: return
            if (item.category != ItemCategory.CONSUMABLE) return
            val hero = activeHeroState()
            hero.hp = (hero.hp + item.healAmount).coerceAtMost(hero.maxHp())
            hero.energy = (hero.energy + item.energyAmount).coerceAtMost(100f)
            inventory[itemId] = count - 1
            if ((inventory[itemId] ?: 0) <= 0) inventory.remove(itemId)
            activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, px, py, pz, 0f, 2.5f, 0f, 0.7f, 0.34f, 0.92f, 0.66f))
            audioSystem.playSfx(SoundEffect.HEAL)
            showToast("Used ${item.name} (+${item.healAmount} HP)", 0xFF57E3A8)
        }
    }

    fun equipItem(heroId: String, itemId: String) {
        synchronized(lock) {
            val hero = heroes[heroId] ?: return
            val item = StoryData.itemById(itemId) ?: return
            if ((inventory[itemId] ?: 0) <= 0) return
            if (item.heroRestrict != null && item.heroRestrict != heroId) {
                showToast("Reserved for ${item.heroRestrict.replaceFirstChar { it.uppercase() }}.", 0xFFFF7847)
                return
            }
            when (item.category) {
                ItemCategory.WEAPON -> {
                    if (item.weaponSlot == com.example.astrava.data.models.WeaponSlot.SPECIAL) {
                        hero.specialWeaponItemId = itemId
                    } else {
                        hero.weaponItemId = itemId
                    }
                }
                ItemCategory.ARMOR -> hero.armorItemId = itemId
                else -> return
            }
            hero.hp = hero.hp.coerceAtMost(hero.maxHp())
            audioSystem.playSfx(SoundEffect.UI_CLICK)
            showToast("${hero.def.name} equipped ${item.name} (${item.weaponSlot.label})!", 0xFFF2C96B)
            onAutoSaveRequest()
        }
    }

    fun craftRecipe(recipeId: String) {
        synchronized(lock) {
            val recipe = StoryData.RECIPES.firstOrNull { it.id == recipeId } ?: return
            val canCraft = recipe.ingredients.all { (id, qty) -> (inventory[id] ?: 0) >= qty }
            if (!canCraft) {
                showToast("Missing ingredients for this recipe.", 0xFFFF7847)
                return
            }
            recipe.ingredients.forEach { (id, qty) ->
                val left = (inventory[id] ?: 0) - qty
                if (left <= 0) inventory.remove(id) else inventory[id] = left
            }
            inventory[recipe.outputItemId] = (inventory[recipe.outputItemId] ?: 0) + recipe.outputQty
            val prof = professions[recipe.profession]
            val leveled = prof?.gainXp(recipe.xpGain) == true
            val outName = StoryData.itemById(recipe.outputItemId)?.name ?: recipe.outputItemId
            audioSystem.playSfx(SoundEffect.PICKUP)
            val bonusMsg = if (leveled && prof != null) " • ${prof.type.displayName} Lv.${prof.level}!" else " • +${recipe.xpGain} ${recipe.profession.displayName} XP"
            showToast("Crafted ${recipe.outputQty}x $outName!$bonusMsg", 0xFFF2C96B)
            onAutoSaveRequest()
        }
    }

    fun performProfessionAction(type: ProfessionType) {
        synchronized(lock) {
            val state = professions.getOrPut(type) { ProfessionRuntimeState(type) }
            val bonusQty = if (state.level >= 5) 1 else 0
            val totalQty = type.gatherItemQty + bonusQty
            inventory[type.gatherItemId] = (inventory[type.gatherItemId] ?: 0) + totalQty
            val goldGain = 8 + state.level * 2
            gold += goldGain
            val leveled = state.gainXp(type.xpPerAction)
            val itemName = StoryData.itemById(type.gatherItemId)?.name ?: type.gatherItemId
            activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, px, py + 0.1f, pz, 0f, 2.2f, 0f, 0.55f, 0.95f, 0.84f, 0.45f))
            audioSystem.playSfx(SoundEffect.PICKUP)
            val msg = if (leveled) {
                "${type.displayName} reached Lv.${state.level}! +${totalQty}x $itemName, +${goldGain}g"
            } else {
                "${type.displayName}: +${totalQty}x $itemName, +${goldGain}g (+${type.xpPerAction} XP)"
            }
            showToast(msg, type.accentHex)
            onAutoSaveRequest()
        }
    }

    fun trackQuest(questId: String) {
        synchronized(lock) {
            questManager.trackedQuestId = questId
            audioSystem.playSfx(SoundEffect.UI_CLICK)
        }
    }

    fun dismissVictory() {
        synchronized(lock) {
            victoryAchieved = false
        }
    }

    fun step(rawDtSec: Float) {
        val dt = rawDtSec.coerceIn(0f, GameConfig.MAX_FRAME_DT_SEC)
        perfManager.recordFrame(rawDtSec)

        synchronized(lock) {
            globalTime += dt
            val region = world.currentRegion()
            weatherDayNight.update(dt, region.id == RegionId.CAMP_SANCTUARY)

            if (bannerTimer > 0f) bannerTimer = (bannerTimer - dt).coerceAtLeast(0f)
            if (toastTimer > 0f) {
                toastTimer -= dt
                if (toastTimer <= 0f) currentToast = null
            }

            // Always update VFX & popups smoothly
            updateVfx(dt)
            updatePopups(dt)

            if (mode == GameMode.MAIN_MENU) {
                camera.updateMenuVista(dt, world, region)
                lilyYaw = (lilyYaw + dt * 20f) % 360f
                publishRenderFrame(region)
                return
            }

            // Pause combat physics when a full modal overlay is open, keep scenic/dialogue camera alive
            if (overlay != OverlayType.NONE) {
                if (overlay == OverlayType.DIALOGUE) {
                    val nearestNpc = region.npcs.minByOrNull { Math3D.dist2D(px, pz, it.x, it.z) }
                    if (nearestNpc != null) {
                        camera.updateDialogueCam(dt, px, py, pz, nearestNpc.x, nearestNpc.z, world, region)
                    } else {
                        camera.updateFollow(dt * 0.35f, px, py, pz, world, region)
                    }
                } else {
                    camera.updateFollow(dt * 0.35f, px, py, pz, world, region)
                }
                publishRenderFrame(region)
                return
            }

            totalPlayTimeSec += dt
            lastAutoSaveTime += dt
            if (lastAutoSaveTime >= GameConfig.AUTO_SAVE_INTERVAL_SEC) {
                lastAutoSaveTime = 0f
                onAutoSaveRequest()
            }

            if (hitStopTimer > 0f) {
                hitStopTimer -= dt
                publishRenderFrame(region)
                return
            }

            // Cooldowns
            heroes.values.forEach {
                if (it.skill1Cd > 0f) it.skill1Cd = (it.skill1Cd - dt).coerceAtLeast(0f)
                if (it.skill2Cd > 0f) it.skill2Cd = (it.skill2Cd - dt).coerceAtLeast(0f)
                it.energy = (it.energy + dt * 1.4f).coerceAtMost(100f)
            }
            if (dodgeCd > 0f) dodgeCd = (dodgeCd - dt).coerceAtLeast(0f)
            if (swapCd > 0f) swapCd = (swapCd - dt).coerceAtLeast(0f)
            if (attackCd > 0f) attackCd = (attackCd - dt).coerceAtLeast(0f)
            if (specialWeaponCd > 0f) specialWeaponCd = (specialWeaponCd - dt).coerceAtLeast(0f)
            if (attackAnim > 0f) attackAnim = (attackAnim - dt * 3.8f).coerceAtLeast(0f)
            if (hitStaggerTimer > 0f) hitStaggerTimer = (hitStaggerTimer - dt).coerceAtLeast(0f)
            if (shieldTimer > 0f) {
                shieldTimer -= dt
                if (shieldTimer <= 0f) shieldHp = 0
            }

            // Movement, Acceleration/Deceleration, Sprint Stamina & Dodge
            val (fx, fz) = camera.forward2D()
            val (rx, rz) = camera.right2D()
            prevYawDeg = pYawDeg
            if (dodgeTimer > 0f) {
                dodgeTimer -= dt
                px += dodgeDirX * GameConfig.PLAYER_DODGE_SPEED * dt
                pz += dodgeDirZ * GameConfig.PLAYER_DODGE_SPEED * dt
                pVx = dodgeDirX * GameConfig.PLAYER_DODGE_SPEED
                pVz = dodgeDirZ * GameConfig.PLAYER_DODGE_SPEED
                moveSpeedNorm = 1.25f
                isSprinting = false
            } else {
                val wx = fx * moveInputY + rx * moveInputX
                val wz = fz * moveInputY + rz * moveInputX
                val rawMag = sqrt(wx * wx + wz * wz).coerceAtMost(1f)
                val movingNow = rawMag > 0.04f
                isSprinting = movingNow && sprintRequested && stamina > 1.5f
                if (isSprinting) {
                    stamina = (stamina - GameConfig.PLAYER_STAMINA_DRAIN_PER_SEC * dt).coerceAtLeast(0f)
                    if (stamina <= 0.1f) sprintRequested = false
                } else {
                    stamina = (stamina + GameConfig.PLAYER_STAMINA_REGEN_PER_SEC * dt).coerceAtMost(GameConfig.PLAYER_MAX_STAMINA)
                }
                val targetSpeed = GameConfig.PLAYER_WALK_SPEED * rawMag * (if (isSprinting) GameConfig.PLAYER_SPRINT_MULTIPLIER else 1.0f)
                val targetVx: Float
                val targetVz: Float
                if (movingNow) {
                    val (nx, nz) = Math3D.normalize2D(wx, wz)
                    targetVx = nx * targetSpeed
                    targetVz = nz * targetSpeed
                    pYawDeg = Math3D.lerpAngleDeg(pYawDeg, Math3D.yawDegFromDir(nx, nz), dt * (if (isSprinting) 13.5f else 11.5f))
                } else {
                    targetVx = 0f
                    targetVz = 0f
                }
                val rate = if (movingNow) GameConfig.PLAYER_ACCEL else GameConfig.PLAYER_DECEL
                val blend = (dt * rate).coerceIn(0f, 1f)
                pVx = Math3D.lerp(pVx, targetVx, blend)
                pVz = Math3D.lerp(pVz, targetVz, blend)
                px += pVx * dt
                pz += pVz * dt
                val horizSpeed = sqrt(pVx * pVx + pVz * pVz)
                moveSpeedNorm = (horizSpeed / GameConfig.PLAYER_WALK_SPEED).coerceIn(0f, GameConfig.PLAYER_SPRINT_MULTIPLIER)
                if (grounded && moveSpeedNorm > 0.08f) {
                    footstepTimer -= dt * (0.65f + moveSpeedNorm * 0.72f)
                    if (footstepTimer <= 0f) {
                        footstepTimer = if (isSprinting) 0.25f else 0.34f
                        audioSystem.playSfx(SoundEffect.FOOTSTEP)
                    }
                }
            }

            val resolved = collision.resolvePlayerBoundsAndProps(region, px, pz)
            px = resolved.first
            pz = resolved.second

            // Gravity & ground clamp
            val groundY = world.sampleHeight(region.id, px, pz)
            if (!grounded || pVy > 0f) {
                pVy += GameConfig.GRAVITY * dt
                py += pVy * dt
                if (py <= groundY) {
                    py = groundY
                    pVy = 0f
                    grounded = true
                }
            } else {
                py = groundY
            }

            // Update formal humanoid animation state machine
            var yawDelta = pYawDeg - prevYawDeg
            while (yawDelta > 180f) yawDelta -= 360f
            while (yawDelta < -180f) yawDelta += 360f
            animController.update(
                dt = dt,
                horizontalSpeedNorm = moveSpeedNorm,
                isSprinting = isSprinting,
                grounded = grounded,
                verticalVelocity = pVy,
                dodging = dodgeTimer > 0f,
                hitStagger = (hitStaggerTimer / 0.28f).coerceIn(0f, 1f),
                yawDeltaDeg = yawDelta / dt.coerceAtLeast(0.008f)
            )

            // Update Lily companion follow AI & gentle heal pulse
            updateLilyCompanion(dt, region)

            // Update enemies & boss AI
            currentBoss = enemyAI.update(
                dt = dt,
                px = px,
                pz = pz,
                groundY = { ex, ez -> world.sampleHeight(region.id, ex, ez) },
                onHitPlayer = { hit ->
                    val d = Math3D.dist2D(px, pz, hit.x, hit.z)
                    if (d <= hit.radius + GameConfig.PLAYER_RADIUS) {
                        if (dodgeTimer > 0f) {
                            spawnPopup("EVADED!", 0xFF5CE1FF, px, py + 2.2f, pz, isReaction = false)
                        } else {
                            applyDamageToPlayer(hit.damage)
                            if (hit.isBossAoE) {
                                activeVfx.add(ActiveVfx(VfxKind.BOSS_SLAM, hit.x, world.sampleHeight(region.id, hit.x, hit.z), hit.z, 0f, hit.radius, 0f, 0.5f, hit.element.r, hit.element.g, hit.element.b, hit.element))
                                camera.addShake(0.32f)
                            }
                        }
                    }
                },
                onBossAwakened = { boss ->
                    audioSystem.playSfx(SoundEffect.BOSS_ROAR)
                    showToast("${boss.kind.displayName} awakens!", boss.kind.element.colorHex)
                }
            )

            // Check interactables
            val collectedIds = worldFlags.filter { it.startsWith("collected_") }.map { it.removePrefix("collected_") }.toSet()
            currentInteract = collision.findNearestInteractable(region, px, pz, collectedIds)

            camera.updateFollow(dt, px, py, pz, world, region)
            publishRenderFrame(region)
        }
    }

    private fun updateLilyCompanion(dt: Float, region: RegionDef) {
        if (region.id == RegionId.CAMP_SANCTUARY) return
        val desiredX = px - Math3D.sinDeg(pYawDeg - 42f) * 2.4f
        val desiredZ = pz - Math3D.cosDeg(pYawDeg - 42f) * 2.4f
        val dx = desiredX - lilyX
        val dz = desiredZ - lilyZ
        val d = sqrt(dx * dx + dz * dz)
        if (d > 0.6f) {
            val speed = (d * 2.8f).coerceIn(2.5f, 9.5f)
            val (nx, nz) = Math3D.normalize2D(dx, dz)
            lilyX += nx * speed * dt
            lilyZ += nz * speed * dt
            lilyYaw = Math3D.lerpAngleDeg(lilyYaw, Math3D.yawDegFromDir(nx, nz), dt * 8f)
        }
        lilyY = world.sampleHeight(region.id, lilyX, lilyZ)

        // Lily periodically casts a gentle verdant healing pulse when hero drops below 65% HP
        lilyHealCd -= dt
        val hero = activeHeroState()
        if (lilyHealCd <= 0f && hero.hp < hero.maxHp() * 0.65f) {
            lilyHealCd = 14f
            val heal = (hero.maxHp() * 0.16f).toInt().coerceAtLeast(28)
            hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp())
            activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, px, py, pz, 0f, 3.0f, 0f, 0.85f, 0.55f, 0.96f, 0.52f))
            spawnPopup("+$heal", 0xFF57E3A8, px, py + 2.3f, pz, isReaction = false)
            audioSystem.playSfx(SoundEffect.HEAL)
        }
    }

    private fun applyDamageToEnemy(e: ActiveEnemy, baseDmg: Int, elem: ElementType, isCrit: Boolean) {
        val reaction = ElementSystem.checkReaction(e.appliedElement, elem)
        val mult = (if (isCrit) 1.35f else 1.0f) * (reaction?.damageMultiplier ?: 1.0f)
        val dmg = (baseDmg * mult).toInt().coerceAtLeast(1)
        e.hp -= dmg
        e.hitFlashTimer = 0.16f

        val hero = activeHeroState()
        hero.energy = (hero.energy + (if (reaction != null) reaction.energyGain else 6f)).coerceAtMost(100f)

        activeVfx.add(ActiveVfx(VfxKind.HIT_BURST, e.x, e.y + e.kind.height * 0.55f, e.z, 0f, if (reaction != null) 2.2f else 1.1f, 0f, 0.28f, elem.r, elem.g, elem.b, elem))
        spawnPopup(if (isCrit) "$dmg!" else "$dmg", elem.colorHex, e.x, e.y + e.kind.height + 0.4f, e.z, isReaction = false)

        if (reaction != null) {
            e.appliedElement = null
            e.elementTimer = 0f
            audioSystem.playSfx(SoundEffect.REACTION)
            spawnPopup(reaction.name, reaction.bonusColorHex, e.x, e.y + e.kind.height + 1.05f, e.z, isReaction = true)
            activeVfx.add(ActiveVfx(VfxKind.CONVERGENCE_RING, e.x, e.y + 0.15f, e.z, 0f, 3.0f, 0f, 0.48f, reaction.r, reaction.g, reaction.b, elem))
        } else {
            e.appliedElement = elem
            e.elementTimer = 8f
            audioSystem.playSfx(SoundEffect.HIT)
        }

        if (e.hp <= 0) {
            e.alive = false
            e.hp = 0
            gold += e.kind.goldReward
            val leveled = hero.gainXp(e.kind.xpReward)
            // Share 50% XP with off-field partner
            heroes.values.firstOrNull { it.def.id != activeHeroId }?.gainXp(e.kind.xpReward / 2)

            if (e.kind.isBoss) {
                worldFlags.add("defeated_${e.id}")
                val dropItem = when (world.currentRegionId) {
                    RegionId.GREEN_VALLEY -> "anemo_shard"
                    RegionId.FROST_KINGDOM -> "cryo_shard"
                    RegionId.DESERT_REALM -> "geo_shard"
                    RegionId.SHADOW_FOREST -> "void_shard"
                    RegionId.SKY_KINGDOM -> "electro_shard"
                    else -> "camp_herb"
                }
                inventory[dropItem] = (inventory[dropItem] ?: 0) + 2
                inventory["script_fragment"] = (inventory["script_fragment"] ?: 0) + 1
                if (e.id == "sky_boss") victoryAchieved = true
                showToast("Boss Defeated! +${e.kind.goldReward}g & Script Fragment", 0xFFF2C96B)
                audioSystem.playSfx(SoundEffect.ULTIMATE)
            } else {
                val drop = if (world.currentRegionId == RegionId.GREEN_VALLEY) "camp_herb" else null
                if (drop != null) inventory[drop] = (inventory[drop] ?: 0) + 1
            }

            if (leveled) {
                showToast("${hero.def.name} reached Level ${hero.level}!", 0xFFF2C96B)
                activeVfx.add(ActiveVfx(VfxKind.HEAL_RING, px, py, pz, 0f, 3.6f, 0f, 1.0f, 1.0f, 0.88f, 0.40f))
            }

            handleQuestEvent("kill_${e.kind.name}")
            onAutoSaveRequest()
        }
    }

    private fun applyDamageToPlayer(rawDmg: Int) {
        val hero = activeHeroState()
        val mitigated = (rawDmg - hero.defStat() * 0.45f).toInt().coerceAtLeast(4)
        if (shieldHp > 0) {
            val absorbed = mitigated.coerceAtMost(shieldHp)
            shieldHp -= absorbed
            val left = mitigated - absorbed
            spawnPopup("BLOCKED", 0xFF5CE1FF, px, py + 2.2f, pz, isReaction = false)
            if (left <= 0) return
            hero.hp = (hero.hp - left).coerceAtLeast(0)
        } else {
            hero.hp = (hero.hp - mitigated).coerceAtLeast(0)
            hitStaggerTimer = 0.28f
            spawnPopup("-$mitigated", 0xFFFF6868, px, py + 2.1f, pz, isReaction = false)
            camera.addShake(0.16f)
        }
        audioSystem.playSfx(SoundEffect.HIT)

        if (hero.hp <= 0) {
            // Friendly recovery honoring locked mode
            hero.hp = (hero.maxHp() * 0.65f).toInt()
            val safeRegion = if (lockedPrimaryMode == LockedMode.NORMAL_LIFE) RegionId.CAMP_SANCTUARY else RegionId.GREEN_VALLEY
            enterRegionInternal(safeRegion, 0f, 6f, showBanner = true)
            showToast("Lily guided you back to safety.", 0xFFFFC16B)
            onAutoSaveRequest()
        }
    }

    private fun handleQuestEvent(triggerKey: String) {
        val done = questManager.notifyEvent(triggerKey)
        for ((quest, rank) in done) {
            applyQuestRewards(quest, rank)
        }
    }

    private fun applyQuestRewards(quest: QuestDef, rank: QuestRank) {
        gold += quest.goldReward
        quest.arcFlag?.let { worldFlags.add(it) }
        heroes.values.forEach { it.gainXp(quest.xpReward) }
        quest.itemRewards.forEach { (id, qty) ->
            inventory[id] = (inventory[id] ?: 0) + qty
        }
        showToast("Quest Complete: ${quest.title} [${rank.label}]", rank.colorHex)
        audioSystem.playSfx(SoundEffect.ULTIMATE)
    }

    private fun findNearestEnemyInFront(maxDist: Float): ActiveEnemy? {
        var best: ActiveEnemy? = null
        var bestDist = maxDist
        for (e in enemyAI.enemies) {
            if (!e.alive) continue
            val d = Math3D.dist2D(px, pz, e.x, e.z)
            if (d < bestDist) {
                bestDist = d
                best = e
            }
        }
        return best
    }

    private fun enterRegionInternal(target: RegionId, spawnX: Float, spawnZ: Float, showBanner: Boolean) {
        val region = world.switchRegion(target)
        audioSystem.setRegion(target)
        worldFlags.add("visited_${target.id}")
        px = spawnX
        pz = spawnZ
        py = world.sampleHeight(target, px, pz)
        pVy = 0f
        grounded = true
        lilyX = px + 2.4f
        lilyZ = pz + 0.6f
        lilyY = world.sampleHeight(target, lilyX, lilyZ)
        activeVfx.clear()
        currentBoss = null
        spawnCurrentRegionEntities()
        handleQuestEvent("visit_${target.id}")
        if (showBanner) {
            bannerTitle = region.id.displayName.uppercase()
            bannerSubtitle = region.id.subtitle
            bannerAccent = region.id.element.colorHex
            bannerTimer = 2.8f
        }
    }

    private fun spawnCurrentRegionEntities() {
        val region = world.currentRegion()
        enemyAI.spawnForRegion(region.enemySpawns, worldFlags) { ex, ez ->
            world.sampleHeight(region.id, ex, ez)
        }
    }

    private fun syncGroundHeights() {
        val region = world.currentRegion()
        py = world.sampleHeight(region.id, px, pz)
        lilyY = world.sampleHeight(region.id, lilyX, lilyZ)
    }

    private fun updateVfx(dt: Float) {
        val it = activeVfx.iterator()
        while (it.hasNext()) {
            val v = it.next()
            v.elapsed += dt
            if (v.elapsed >= v.duration) it.remove()
        }
    }

    private fun updatePopups(dt: Float) {
        val it = popups.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.elapsed += dt
            p.worldY += dt * (if (p.isReaction) 0.9f else 1.4f)
            if (p.elapsed >= p.duration) it.remove()
        }
    }

    private fun spawnPopup(text: String, colorHex: Long, x: Float, y: Float, z: Float, isReaction: Boolean) {
        if (!showDamageNumbers && !isReaction) return
        if (popups.size > 20) popups.removeAt(0)
        popups.add(WorldPopup(nextPopupId++, text, colorHex, x, y, z, 0f, if (isReaction) 1.25f else 0.85f, isReaction))
    }

    private fun showToast(text: String, accentHex: Long) {
        currentToast = ToastUi(toastIdCounter++, text, accentHex)
        toastTimer = 3.2f
    }

    private fun activeHeroState(): HeroRuntimeState = heroes[activeHeroId] ?: heroes.values.first()

    private fun publishRenderFrame(region: RegionDef) {
        val hero = activeHeroState()
        val lighting = weatherDayNight.lightingFor(region)
        val collectedIds = worldFlags.filter { it.startsWith("collected_") }.map { it.removePrefix("collected_") }.toSet()

        val rEnemies = enemyAI.enemies.filter { it.alive }.map {
            RenderEnemy(
                kind = it.kind,
                x = it.x, y = it.y, z = it.z,
                yawDeg = it.yawDeg,
                hpRatio = (it.hp.toFloat() / it.kind.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f),
                hitFlash = (it.hitFlashTimer / 0.16f).coerceIn(0f, 1f),
                animTime = it.animTime,
                phase = it.phase,
                appliedElement = it.appliedElement,
                telegraphProgress = if (it.telegraphTimer > 0f) (1f - it.telegraphTimer / it.telegraphMax.coerceAtLeast(0.01f)).coerceIn(0f, 1f) else 0f,
                telegraphX = it.telegraphX,
                telegraphZ = it.telegraphZ,
                telegraphRadius = it.telegraphRadius
            )
        }
        val rNpcs = region.npcs.map {
            RenderNpc(
                name = it.name, x = it.x, y = world.sampleHeight(region.id, it.x, it.z), z = it.z,
                yawDeg = Math3D.yawDegFromDir(px - it.x, pz - it.z),
                primaryColor = it.primaryColor, accentColor = it.accentColor,
                isCompanion = it.isCompanion, animTime = globalTime
            )
        }
        val rShards = region.shards.filter { it.id !in collectedIds }.map {
            RenderShard(it.x, world.sampleHeight(region.id, it.x, it.z) + 1.0f + sin(globalTime * 2.5f + it.x) * 0.25f, it.z, region.palette.accentGlow.first, region.palette.accentGlow.second, region.palette.accentGlow.third)
        }
        val rVfx = activeVfx.map {
            RenderVfx(it.kind, it.x, it.y, it.z, it.yawDeg, it.radius, (it.elapsed / it.duration).coerceIn(0f, 1f), it.r, it.g, it.b, it.element)
        }

        val waterLvl = when (region.id) {
            RegionId.GREEN_VALLEY -> -0.32f
            RegionId.FROST_KINGDOM -> -0.25f
            RegionId.DESERT_REALM -> -0.38f
            RegionId.SHADOW_FOREST -> -0.45f
            RegionId.SKY_KINGDOM -> -5.2f
            RegionId.CAMP_SANCTUARY -> -0.36f
        }

        latestRenderFrame = RenderFrame(
            region = region,
            regionId = region.id,
            lighting = lighting,
            globalTime = globalTime,
            eyeX = camera.eyeX, eyeY = camera.eyeY, eyeZ = camera.eyeZ,
            lookX = camera.lookX, lookY = camera.lookY, lookZ = camera.lookZ,
            playerX = px, playerY = py, playerZ = pz,
            playerYawDeg = pYawDeg,
            playerHeroId = hero.def.id,
            playerMoveSpeedNorm = animController.smoothSpeed,
            playerAttackAnim = attackAnim,
            playerComboStep = comboStep,
            playerAirborne = !grounded,
            playerVelY = pVy,
            playerDodging = dodgeTimer > 0f,
            playerDodgeProgress = (1f - (dodgeTimer / GameConfig.PLAYER_DODGE_DURATION)).coerceIn(0f, 1f),
            playerShieldActive = shieldHp > 0 && shieldTimer > 0f,
            playerHitStagger = (hitStaggerTimer / 0.28f).coerceIn(0f, 1f),
            playerAnimStateName = animController.currentState.name,
            playerStridePhase = animController.stridePhase,
            playerAnimBlend = animController.blendWeight,
            playerLandingSquash = animController.landingSquash,
            playerSprinting = isSprinting,
            playerTurnLean = animController.turnLean,
            playerClothSway = animController.clothSway,
            playerEquippedWeaponId = hero.weaponItemId,
            playerSpecialWeaponId = hero.specialWeaponItemId,
            isMenuVista = mode == GameMode.MAIN_MENU,
            isDialogueCam = overlay == OverlayType.DIALOGUE,
            waterLevel = waterLvl,
            playerPrimaryColor = hero.def.primaryColor,
            playerAccentColor = hero.def.accentColor,
            playerHairColor = hero.def.hairColor,
            lilyX = lilyX, lilyY = lilyY, lilyZ = lilyZ, lilyYawDeg = lilyYaw,
            showLilyCompanion = region.id != RegionId.CAMP_SANCTUARY && (region.id != RegionId.GREEN_VALLEY || mode != GameMode.MAIN_MENU),
            enemies = rEnemies,
            npcs = rNpcs,
            shards = rShards,
            vfxList = rVfx,
            particleScale = perfManager.adaptiveParticleScale * (if (reducedVfxIntensity) 0.45f else 1.0f),
            reducedVfxIntensity = reducedVfxIntensity,
            quality = perfManager.targetQuality
        )
    }

    fun snapshotUiState(base: GameUiState): GameUiState {
        synchronized(lock) {
            val region = world.currentRegion()
            val lighting = weatherDayNight.lightingFor(region)

            // Compute view-projection matrix for floating damage text projection
            Matrix.perspectiveM(projMatrix, 0, 56f, viewportAspect, 0.5f, 180f)
            Matrix.setLookAtM(viewMatrix, 0, camera.eyeX, camera.eyeY, camera.eyeZ, camera.lookX, camera.lookY, camera.lookZ, 0f, 1f, 0f)
            Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

            val uiPopups = popups.mapNotNull { p ->
                tempVec4[0] = p.worldX
                tempVec4[1] = p.worldY
                tempVec4[2] = p.worldZ
                tempVec4[3] = 1f
                Matrix.multiplyMV(tempRes4, 0, vpMatrix, 0, tempVec4, 0)
                val w = tempRes4[3]
                if (w <= 0.1f) return@mapNotNull null
                val ndcX = tempRes4[0] / w
                val ndcY = tempRes4[1] / w
                val normX = (ndcX * 0.5f + 0.5f).coerceIn(0.06f, 0.94f)
                val normY = (0.5f - ndcY * 0.5f).coerceIn(0.10f, 0.85f)
                val t = (p.elapsed / p.duration).coerceIn(0f, 1f)
                FloatingTextUi(
                    id = p.id, text = p.text, colorHex = p.colorHex,
                    normX = normX, normY = normY,
                    scale = if (p.isReaction) 1.15f else (1.0f - t * 0.25f),
                    alpha = (1f - t * t).coerceIn(0f, 1f),
                    isReaction = p.isReaction
                )
            }

            // Bearing toward nearest alive enemy or north portal
            val targetX: Float
            val targetZ: Float
            val nearEnemy = findNearestEnemyInFront(45f)
            if (nearEnemy != null) {
                targetX = nearEnemy.x; targetZ = nearEnemy.z
            } else {
                val p = region.portals.firstOrNull()
                targetX = p?.x ?: 0f; targetZ = p?.z ?: -20f
            }
            val worldBearing = Math.toDegrees(atan2((targetX - px).toDouble(), (targetZ - pz).toDouble())).toFloat()
            val compassDeg = (worldBearing - camera.yawDeg + 360f) % 360f

            val discovered = RegionId.entries.filter { "visited_${it.id}" in worldFlags }.toSet()
            val totalShards = RegionData.ALL_REGIONS.sumOf { it.shards.size }
            val collectedCount = worldFlags.count { it.startsWith("collected_shard_") }

            val banner = if (bannerTimer > 0f) {
                val a = when {
                    bannerTimer > 2.3f -> (2.8f - bannerTimer) / 0.5f
                    bannerTimer < 0.7f -> bannerTimer / 0.7f
                    else -> 1f
                }.coerceIn(0f, 1f)
                RegionBannerUi(bannerTitle, bannerSubtitle, bannerAccent, a)
            } else null

            val collectedShards = worldFlags.filter { it.startsWith("collected_") }.map { it.removePrefix("collected_") }.toSet()
            val span = (region.halfSize * 2f).coerceAtLeast(1f)
            val markers = mutableListOf<MinimapMarkerUi>()
            for (p in region.portals) {
                markers.add(MinimapMarkerUi(MinimapMarkerKind.PORTAL, ((p.x + region.halfSize) / span).coerceIn(0.05f, 0.95f), ((p.z + region.halfSize) / span).coerceIn(0.05f, 0.95f), 0xFF5CE1FF))
            }
            for (s in region.shards) {
                if (s.id !in collectedShards) {
                    markers.add(MinimapMarkerUi(MinimapMarkerKind.SHARD, ((s.x + region.halfSize) / span).coerceIn(0.05f, 0.95f), ((s.z + region.halfSize) / span).coerceIn(0.05f, 0.95f), 0xFFFFE066))
                }
            }
            for (npc in region.npcs) {
                markers.add(MinimapMarkerUi(MinimapMarkerKind.NPC, ((npc.x + region.halfSize) / span).coerceIn(0.05f, 0.95f), ((npc.z + region.halfSize) / span).coerceIn(0.05f, 0.95f), 0xFF57E3A8))
            }
            for (e in enemyAI.enemies) {
                if (!e.alive) continue
                markers.add(
                    MinimapMarkerUi(
                        if (e.kind.isBoss) MinimapMarkerKind.BOSS else MinimapMarkerKind.ENEMY,
                        ((e.x + region.halfSize) / span).coerceIn(0.05f, 0.95f),
                        ((e.z + region.halfSize) / span).coerceIn(0.05f, 0.95f),
                        if (e.kind.isBoss) 0xFFFF5A7A else 0xFFFF7847
                    )
                )
            }
            // Quest target marker at nearest enemy, shard, or portal
            markers.add(
                MinimapMarkerUi(
                    MinimapMarkerKind.QUEST,
                    ((targetX + region.halfSize) / span).coerceIn(0.05f, 0.95f),
                    ((targetZ + region.halfSize) / span).coerceIn(0.05f, 0.95f),
                    0xFFF2C96B
                )
            )
            val questDistM = Math3D.dist2D(px, pz, targetX, targetZ).toInt().coerceAtLeast(1)
            val allQuests = questManager.getAllStates()
            val tracked = questManager.getTracked()
            val sideQ = allQuests.firstOrNull { !it.isCompleted && it.def.id != tracked?.def?.id }
            val sideSummary = sideQ?.let { sq ->
                val obj = sq.def.objectives.firstOrNull { (sq.objectiveCounts[it.id] ?: 0) < it.targetCount }
                SideQuestSummaryUi(
                    questId = sq.def.id,
                    title = sq.def.title,
                    objectiveText = obj?.description ?: "Continue quest",
                    starsLabel = sq.rank.label
                )
            }
            val activeQuestCount = allQuests.count { !it.isCompleted }
            val activeHero = activeHeroState()

            return base.copy(
                isLoaded = true,
                lockedPrimaryMode = lockedPrimaryMode,
                mode = mode,
                overlay = overlay,
                currentRegion = region.id,
                timeLabel = lighting.timeLabel,
                activeHeroId = activeHeroId,
                heroes = heroes.values.map { it.toUi() },
                professions = ProfessionType.entries.map { pType ->
                    professions[pType]?.toUi() ?: ProfessionUi(pType, 1, 0, 80, 0)
                },
                gold = gold,
                campLevel = campLevel,
                fps = perfManager.currentFps,
                drawCalls = perfManager.lastDrawCalls,
                culledObjects = perfManager.lastCulledObjects,
                particleCount = perfManager.lastParticleCount,
                frameCpuMs = perfManager.lastFrameCpuMs,
                shieldActive = shieldHp > 0 && shieldTimer > 0f,
                stamina = stamina,
                maxStamina = GameConfig.PLAYER_MAX_STAMINA,
                isSprinting = isSprinting,
                dodgeCd = dodgeCd,
                swapCd = swapCd,
                specialWeaponCd = specialWeaponCd,
                specialWeaponMaxCd = GameConfig.SPECIAL_WEAPON_COOLDOWN,
                hasSpecialWeapon = activeHero.specialWeaponItemId != null,
                playerMapX = ((px + region.halfSize) / span).coerceIn(0f, 1f),
                playerMapZ = ((pz + region.halfSize) / span).coerceIn(0f, 1f),
                playerYawDeg = pYawDeg,
                compassBearingDeg = compassDeg,
                minimapMarkers = markers,
                trackedQuestDistanceM = questDistM,
                sideQuestSummary = sideSummary,
                questReadyCount = activeQuestCount,
                discoveredRegions = discovered,
                worldFlags = worldFlags.toSet(),
                collectedShardCount = collectedCount,
                totalShardCount = totalShards,
                inventory = inventory.toMap(),
                quests = allQuests,
                trackedQuest = tracked,
                activeDialogue = activeDialogueId?.let { StoryData.DIALOGUES[it] },
                interactPrompt = currentInteract?.let {
                    InteractPromptUi(it.label, it.subLabel, it is InteractTarget.Portal)
                },
                activeBoss = currentBoss?.takeIf { it.alive }?.let {
                    BossBarUi(it.kind.displayName, it.kind.element, it.hp, it.kind.maxHp, it.phase, it.appliedElement)
                },
                popups = uiPopups,
                regionBanner = banner,
                toast = currentToast,
                reducedCameraShake = reducedCameraShake,
                reducedVfxIntensity = reducedVfxIntensity,
                showPerfOverlay = showPerfOverlay,
                victoryAchieved = victoryAchieved
            )
        }
    }

    fun exportSavePayload(): SaveBundle {
        synchronized(lock) {
            return SaveBundle(
                slot = SaveSlotEntity(
                    slotId = 1,
                    activeHeroId = activeHeroId,
                    currentRegionId = if (world.currentRegionId == RegionId.CAMP_SANCTUARY) "green-valley" else world.currentRegionId.id,
                    playerX = px,
                    playerZ = pz,
                    gold = gold,
                    campLevel = campLevel,
                    dayTimeSec = weatherDayNight.timeSec,
                    totalPlayTimeSec = totalPlayTimeSec,
                    trackedQuestId = questManager.trackedQuestId,
                    lockedPrimaryMode = lockedPrimaryMode.name
                ),
                heroes = heroes.values.map { it.toEntity() },
                inventory = inventory.toMap(),
                quests = questManager.toEntities(),
                flags = worldFlags.toSet(),
                professions = professions.values.map { it.toEntity() }
            )
        }
    }

    data class SaveBundle(
        val slot: SaveSlotEntity,
        val heroes: List<HeroProgressEntity>,
        val inventory: Map<String, Int>,
        val quests: List<com.example.astrava.persistence.QuestProgressEntity>,
        val flags: Set<String>,
        val professions: List<ProfessionProgressEntity>
    )
}
