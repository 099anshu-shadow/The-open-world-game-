package com.example.astrava.game.enemies

import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.EnemyKind
import com.example.astrava.data.models.EnemySpawn
import com.example.astrava.game.math.Math3D
import kotlin.math.cos
import kotlin.math.sin

class ActiveEnemy(
    val id: String,
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    var z: Float,
    val homeX: Float,
    val homeZ: Float,
    val patrolRadius: Float,
    var hp: Int = kind.maxHp,
    var yawDeg: Float = 0f,
    var alive: Boolean = true,
    var appliedElement: ElementType? = null,
    var elementTimer: Float = 0f,
    var hitFlashTimer: Float = 0f,
    var attackCooldown: Float = 1.2f,
    var telegraphTimer: Float = 0f,
    var telegraphMax: Float = 1.0f,
    var telegraphX: Float = x,
    var telegraphZ: Float = z,
    var telegraphRadius: Float = if (kind.isBoss) 4.4f else 2.0f,
    var phase: Int = 1,
    var animTime: Float = 0f,
    var patrolAngle: Float = 0f
)

data class EnemyAttackHit(
    val x: Float,
    val z: Float,
    val radius: Float,
    val damage: Int,
    val element: ElementType,
    val isBossAoE: Boolean
)

class EnemyAIManager {
    val enemies: MutableList<ActiveEnemy> = mutableListOf()

    fun spawnForRegion(spawns: List<EnemySpawn>, defeatedBossFlags: Set<String>, groundY: (Float, Float) -> Float) {
        enemies.clear()
        for ((idx, s) in spawns.withIndex()) {
            // Keep defeated bosses cleared unless player starts new game
            if (s.kind.isBoss && "defeated_${s.id}" in defeatedBossFlags) continue
            enemies.add(
                ActiveEnemy(
                    id = s.id,
                    kind = s.kind,
                    x = s.x,
                    y = groundY(s.x, s.z),
                    z = s.z,
                    homeX = s.x,
                    homeZ = s.z,
                    patrolRadius = s.patrolRadius,
                    patrolAngle = idx * 1.4f
                )
            )
        }
    }

    fun update(
        dt: Float,
        px: Float,
        pz: Float,
        groundY: (Float, Float) -> Float,
        onHitPlayer: (EnemyAttackHit) -> Unit,
        onBossAwakened: (ActiveEnemy) -> Unit
    ): ActiveEnemy? {
        var activeBoss: ActiveEnemy? = null

        for (e in enemies) {
            if (!e.alive) continue
            e.animTime += dt
            if (e.hitFlashTimer > 0f) e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
            if (e.elementTimer > 0f) {
                e.elementTimer -= dt
                if (e.elementTimer <= 0f) e.appliedElement = null
            }

            val dist = Math3D.dist2D(e.x, e.z, px, pz)
            val aggroRange = if (e.kind.isBoss) 21f else 13f
            val attackRange = if (e.kind.isBoss) 5.5f else 2.5f

            if (e.kind.isBoss && dist < aggroRange) {
                if (activeBoss == null) {
                    activeBoss = e
                    if (e.phase == 1 && e.hp == e.kind.maxHp && e.attackCooldown > 1.15f) {
                        onBossAwakened(e)
                    }
                }
                if (e.hp < e.kind.maxHp * 0.5f && e.phase == 1) {
                    e.phase = 2
                    e.attackCooldown = 0.6f
                }
            }

            // Telegraph ring resolving
            if (e.telegraphTimer > 0f) {
                e.telegraphTimer -= dt
                if (e.telegraphTimer <= 0f) {
                    val dmgMult = if (e.phase == 2) 1.25f else 1.0f
                    onHitPlayer(
                        EnemyAttackHit(
                            x = e.telegraphX,
                            z = e.telegraphZ,
                            radius = e.telegraphRadius,
                            damage = (e.kind.atk * dmgMult).toInt(),
                            element = e.kind.element,
                            isBossAoE = e.kind.isBoss
                        )
                    )
                    e.attackCooldown = if (e.phase == 2) 1.5f else if (e.kind.isBoss) 2.2f else 1.8f
                }
                continue
            }

            if (e.attackCooldown > 0f) e.attackCooldown -= dt

            if (dist < aggroRange) {
                val (nx, nz) = Math3D.normalize2D(px - e.x, pz - e.z)
                e.yawDeg = Math3D.lerpAngleDeg(e.yawDeg, Math3D.yawDegFromDir(nx, nz), dt * 7f)
                if (dist > attackRange * 0.85f) {
                    val moveSpeed = e.kind.speed * if (e.phase == 2) 1.2f else 1f
                    e.x += nx * moveSpeed * dt
                    e.z += nz * moveSpeed * dt
                } else if (e.attackCooldown <= 0f) {
                    // Begin telegraphed attack so player can dodge with i-frames
                    e.telegraphMax = if (e.kind.isBoss) (if (e.phase == 2) 0.82f else 1.05f) else 0.72f
                    e.telegraphTimer = e.telegraphMax
                    e.telegraphX = if (e.kind.isBoss) px else e.x + nx * 1.4f
                    e.telegraphZ = if (e.kind.isBoss) pz else e.z + nz * 1.4f
                    e.telegraphRadius = if (e.kind.isBoss) (if (e.phase == 2) 5.0f else 4.0f) else 2.2f
                }
            } else {
                // Gentle idle patrol around spawn
                e.patrolAngle += dt * 0.4f
                val tx = e.homeX + cos(e.patrolAngle) * (e.patrolRadius * 0.45f)
                val tz = e.homeZ + sin(e.patrolAngle) * (e.patrolRadius * 0.45f)
                val (nx, nz) = Math3D.normalize2D(tx - e.x, tz - e.z)
                e.x += nx * (e.kind.speed * 0.35f) * dt
                e.z += nz * (e.kind.speed * 0.35f) * dt
                e.yawDeg = Math3D.lerpAngleDeg(e.yawDeg, Math3D.yawDegFromDir(nx, nz), dt * 4f)
            }

            e.y = groundY(e.x, e.z) + if (e.kind == EnemyKind.SHADOW_DRAGON) 1.6f + sin(e.animTime * 2.2f) * 0.55f else 0f
        }
        return activeBoss
    }
}
