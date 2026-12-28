package com.example.astrava.game.world

import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.regions.RegionData
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class WorldManager {
    @Volatile var currentRegionId: RegionId = RegionId.GREEN_VALLEY
        private set

    @Volatile var loadedRegionIds: Set<RegionId> = setOf(RegionId.GREEN_VALLEY)
        private set

    fun currentRegion(): RegionDef = RegionData.byId(currentRegionId)

    fun switchRegion(target: RegionId): RegionDef {
        currentRegionId = target
        val def = RegionData.byId(target)
        // Stream active region + immediate neighbors, unload distant regions
        loadedRegionIds = buildSet {
            add(target)
            addAll(def.neighbors)
        }
        return def
    }

    /**
     * Deterministic continuous heightmap shared between physics, entity grounding,
     * prop placement, and OpenGL ES 3.0 terrain mesh builder so nothing floats or sinks.
     */
    fun sampleHeight(regionId: RegionId, x: Float, z: Float): Float {
        val def = RegionData.byId(regionId)
        val distFromCenter = sqrt(x * x + z * z)
        // Keep central shrines, boss arenas, and camp hearth pleasantly level
        val flatFactor = ((distFromCenter - 7.5f) / 14f).coerceIn(0f, 1f)
        val f = def.heightFreq
        val h1 = sin(x * f) * cos(z * f * 0.9f)
        val h2 = sin((x * 0.65f + z * 0.78f) * f * 1.95f) * 0.36f
        val h3 = cos((x * 1.15f - z * 0.85f) * f * 2.7f) * 0.14f
        val bowl = if (regionId == RegionId.SKY_KINGDOM) {
            // Subtle floating citadel terrace edge drop-off
            val edge = ((distFromCenter - def.halfSize * 0.82f) / (def.halfSize * 0.28f)).coerceIn(0f, 1.0f)
            -edge * edge * 3.8f
        } else {
            val edge = ((distFromCenter - def.halfSize * 0.68f) / (def.halfSize * 0.36f)).coerceIn(0f, 1.45f)
            edge * edge * 3.4f
        }
        var height = (h1 + h2 + h3) * def.heightAmp * flatFactor + bowl

        when (regionId) {
            RegionId.GREEN_VALLEY -> {
                // Gentle winding river channel flowing along x ≈ -11 + sin(z * 0.10) * 5
                val riverCenter = -11.5f + sin(z * 0.095f) * 4.5f
                val distToRiver = kotlin.math.abs(x - riverCenter)
                val bridgeClear = kotlin.math.abs(z + 2f) < 3.6f // keep stone bridge crossing flat
                if (distToRiver < 5.0f && !bridgeClear && distFromCenter > 6.5f) {
                    val t = 1f - (distToRiver / 5.0f)
                    height -= t * t * 1.35f
                }
            }
            RegionId.FROST_KINGDOM -> {
                // Shallow glacial mirror basin on the east side
                val lakeDist = sqrt((x - 16f) * (x - 16f) + (z + 4f) * (z + 4f))
                if (lakeDist < 9.5f) {
                    val t = 1f - (lakeDist / 9.5f)
                    height -= t * t * 1.15f
                }
            }
            RegionId.DESERT_REALM -> {
                // Sunlit oasis pool on the west flank
                val oasisDist = sqrt((x + 15f) * (x + 15f) + (z - 6f) * (z - 6f))
                if (oasisDist < 7.5f) {
                    val t = 1f - (oasisDist / 7.5f)
                    height -= t * t * 1.25f
                }
            }
            RegionId.SHADOW_FOREST -> {
                // Misty twilight pool near eastern grove
                val poolDist = sqrt((x - 12f) * (x - 12f) + (z - 6f) * (z - 6f))
                if (poolDist < 7.5f) {
                    val t = 1f - (poolDist / 7.5f)
                    height -= t * t * 1.1f
                }
            }
            RegionId.CAMP_SANCTUARY -> {
                // Small fishing pond beside the south-east pier
                val pondDist = sqrt((x - 12f) * (x - 12f) + (z - 9f) * (z - 9f))
                if (pondDist < 6.8f) {
                    val t = 1f - (pondDist / 6.8f)
                    height -= t * t * 1.15f
                }
            }
            RegionId.SKY_KINGDOM -> Unit
        }
        return height
    }
}
