package com.example.astrava.game.physics

import com.example.astrava.data.config.GameConfig
import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.game.math.Math3D
import kotlin.math.sqrt

sealed class InteractTarget(val label: String, val subLabel: String, val x: Float, val z: Float) {
    class Npc(val dialogueId: String, val npcName: String, val npcTitle: String, x: Float, z: Float) :
        InteractTarget("Talk to $npcName", npcTitle, x, z)

    class Portal(val portalId: String, val targetRegion: RegionId, val targetX: Float, val targetZ: Float, val destName: String, x: Float, z: Float) :
        InteractTarget("Enter $destName", "Rune Portal", x, z)

    class Shard(val shardId: String, val itemId: String, val shardLabel: String, x: Float, z: Float) :
        InteractTarget("Collect $shardLabel", "Glowing Relic", x, z)

    class CampStation(val stationId: String, title: String, subtitle: String, x: Float, z: Float) :
        InteractTarget(title, subtitle, x, z)
}

class CollisionSystem {
    fun resolvePlayerBoundsAndProps(
        region: RegionDef,
        x: Float,
        z: Float,
        radius: Float = GameConfig.PLAYER_RADIUS
    ): Pair<Float, Float> {
        val maxCoord = region.halfSize - 3.5f
        var rx = x.coerceIn(-maxCoord, maxCoord)
        var rz = z.coerceIn(-maxCoord, maxCoord)

        for (prop in region.props) {
            if (prop.colliderRadius <= 0f) continue
            val dx = rx - prop.x
            val dz = rz - prop.z
            val minDist = prop.colliderRadius + radius
            val distSq = dx * dx + dz * dz
            if (distSq < minDist * minDist) {
                val dist = sqrt(distSq).coerceAtLeast(0.001f)
                val push = (minDist - dist)
                rx += (dx / dist) * push
                rz += (dz / dist) * push
            }
        }
        return rx to rz
    }

    fun findNearestInteractable(
        region: RegionDef,
        px: Float,
        pz: Float,
        collectedShards: Set<String>
    ): InteractTarget? {
        var best: InteractTarget? = null
        var bestDist = GameConfig.INTERACT_DISTANCE

        for (npc in region.npcs) {
            val d = Math3D.dist2D(px, pz, npc.x, npc.z)
            if (d < bestDist) {
                bestDist = d
                best = InteractTarget.Npc(npc.dialogueId, npc.name, npc.title, npc.x, npc.z)
            }
        }
        for (portal in region.portals) {
            val d = Math3D.dist2D(px, pz, portal.x, portal.z)
            if (d < bestDist + 0.6f) {
                bestDist = d
                best = InteractTarget.Portal(
                    portal.id, portal.targetRegion, portal.targetX, portal.targetZ, portal.label, portal.x, portal.z
                )
            }
        }
        for (shard in region.shards) {
            if (shard.id in collectedShards) continue
            val d = Math3D.dist2D(px, pz, shard.x, shard.z)
            if (d < bestDist) {
                bestDist = d
                best = InteractTarget.Shard(shard.id, shard.itemId, shard.label, shard.x, shard.z)
            }
        }
        if (region.id == RegionId.CAMP_SANCTUARY) {
            val fireDist = Math3D.dist2D(px, pz, 0f, 0f)
            if (fireDist < 4.2f && fireDist < bestDist) {
                bestDist = fireDist
                best = InteractTarget.CampStation("hearth", "Hearth & Meals", "Rest or Cook", 0f, 0f)
            }
            val tableDist = Math3D.dist2D(px, pz, 5.5f, -5.5f)
            if (tableDist < 4.0f && tableDist < bestDist) {
                best = InteractTarget.CampStation("craft", "Crafting Bench", "Forge & Alchemy", 5.5f, -5.5f)
            }
        }
        return best
    }
}
