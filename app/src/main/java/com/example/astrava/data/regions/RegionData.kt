package com.example.astrava.data.regions

import com.example.astrava.data.models.EnemyKind
import com.example.astrava.data.models.EnemySpawn
import com.example.astrava.data.models.NpcPlacement
import com.example.astrava.data.models.PortalDef
import com.example.astrava.data.models.PropType
import com.example.astrava.data.models.RegionDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.models.RegionPalette
import com.example.astrava.data.models.ShardSpawn
import com.example.astrava.data.models.WeatherType
import com.example.astrava.data.models.WorldProp

object RegionData {
    val GREEN_VALLEY = RegionDef(
        id = RegionId.GREEN_VALLEY,
        mapX = 0.22f,
        mapY = 0.62f,
        halfSize = 44f,
        weather = WeatherType.BREEZE,
        heightAmp = 1.9f,
        heightFreq = 0.085f,
        recommendedLevel = 1,
        description = "Sunlit emerald plains beneath drifting stone bridges, guarded by an ancient wind vortex and a rising Riftfang pack.",
        palette = RegionPalette(
            skyZenith = Triple(0.18f, 0.48f, 0.88f),
            skyHorizon = Triple(0.62f, 0.84f, 0.96f),
            fogColor = Triple(0.55f, 0.78f, 0.88f),
            terrainLow = Triple(0.22f, 0.56f, 0.25f),
            terrainMid = Triple(0.32f, 0.68f, 0.30f),
            terrainHigh = Triple(0.54f, 0.64f, 0.44f),
            accentGlow = Triple(0.34f, 0.95f, 0.66f),
            ambientLight = 0.58f,
            sunColor = Triple(1.0f, 0.95f, 0.82f),
            fogDensity = 0.011f
        ),
        neighbors = listOf(RegionId.FROST_KINGDOM, RegionId.DESERT_REALM, RegionId.CAMP_SANCTUARY),
        portals = listOf(
            PortalDef("p_gv_frost", "Frost Kingdom", RegionId.FROST_KINGDOM, -26f, -24f, 0f, 28f, Triple(0.36f, 0.88f, 1.0f)),
            PortalDef("p_gv_desert", "Desert Realm", RegionId.DESERT_REALM, 28f, -20f, -22f, 20f, Triple(0.98f, 0.78f, 0.32f)),
            PortalDef("p_gv_shadow", "Shadow Forest", RegionId.SHADOW_FOREST, 0f, -32f, 0f, 26f, Triple(0.76f, 0.34f, 1.0f)),
            PortalDef("p_gv_camp", "Hearth Camp", RegionId.CAMP_SANCTUARY, -22f, 18f, 0f, 12f, Triple(1.0f, 0.76f, 0.38f))
        ),
        npcs = listOf(
            NpcPlacement(
                id = "lily_valley", name = "Lily", title = "Village Guide",
                x = 4.5f, z = 4.0f, dialogueId = "lily_intro",
                primaryColor = Triple(0.22f, 0.45f, 0.28f), accentColor = Triple(0.95f, 0.85f, 0.62f),
                isCompanion = true
            )
        ),
        props = listOf(
            WorldProp(PropType.WIND_VORTEX, 15f, 6f, scale = 1.2f),
            WorldProp(PropType.RUIN_ARCH, 0f, -32f, scale = 1.3f, colliderRadius = 0f),
            WorldProp(PropType.RUIN_ARCH, -26f, -24f, scale = 1.05f, rotationDeg = 35f),
            WorldProp(PropType.RUIN_ARCH, 28f, -20f, scale = 1.05f, rotationDeg = -35f),
            WorldProp(PropType.CELESTIAL_ARCH, 0f, -34f, scale = 1.85f, colliderRadius = 0f),
            WorldProp(PropType.FOUNTAIN_SHRINE, 0f, -9f, scale = 1.25f, colliderRadius = 1.6f),
            WorldProp(PropType.PATH_STONE, 0f, 13f, scale = 1.3f, rotationDeg = 6f),
            WorldProp(PropType.PATH_STONE, -0.6f, 9f, scale = 1.2f, rotationDeg = -8f),
            WorldProp(PropType.PATH_STONE, 0.5f, 5f, scale = 1.25f, rotationDeg = 12f),
            WorldProp(PropType.PATH_STONE, -0.4f, -4f, scale = 1.2f, rotationDeg = -5f),
            WorldProp(PropType.PATH_STONE, 0.3f, -14.5f, scale = 1.25f, rotationDeg = 4f),
            WorldProp(PropType.PATH_STONE, -0.3f, -19f, scale = 1.2f, rotationDeg = -6f),
            WorldProp(PropType.ANCIENT_TEMPLE, 0f, -26f, scale = 1.2f, colliderRadius = 0f),
            WorldProp(PropType.STONE_BRIDGE, -11.5f, -2f, scale = 1.15f, rotationDeg = 90f),
            WorldProp(PropType.WATERFALL_CLIFF, -14f, -30f, scale = 1.35f, rotationDeg = 12f),
            WorldProp(PropType.COTTAGE, -24f, 14f, scale = 1.1f, rotationDeg = 20f, colliderRadius = 3.2f),
            WorldProp(PropType.COTTAGE, -26f, 2f, scale = 0.98f, rotationDeg = -18f, colliderRadius = 3.0f),
            WorldProp(PropType.COTTAGE, 14f, 22f, scale = 0.95f, rotationDeg = -140f, colliderRadius = 2.9f),
            WorldProp(PropType.CAMPFIRE, -17f, 16f, scale = 1.0f, colliderRadius = 0.8f),
            WorldProp(PropType.SCRIPT_OBELISK, 0f, 0f, scale = 1.15f, colliderRadius = 1.0f),
            WorldProp(PropType.TREE_OAK, -16f, 4f, scale = 1.15f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_OAK, 18f, 18f, scale = 1.3f, colliderRadius = 0.9f),
            WorldProp(PropType.TREE_OAK, 24f, 12f, scale = 1.15f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_OAK, -28f, -4f, scale = 1.35f, colliderRadius = 0.9f),
            WorldProp(PropType.TREE_OAK, 12f, -18f, scale = 1.2f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_OAK, 26f, -4f, scale = 1.25f, colliderRadius = 0.85f),
            WorldProp(PropType.TREE_OAK, -20f, -20f, scale = 1.3f, colliderRadius = 0.85f),
            WorldProp(PropType.TREE_PINE, -10f, -22f, scale = 1.3f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, 22f, -8f, scale = 1.35f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, 16f, -26f, scale = 1.4f, colliderRadius = 0.85f),
            WorldProp(PropType.TREE_OAK, 4f, 24f, scale = 1.15f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_OAK, -8f, 26f, scale = 1.25f, colliderRadius = 0.8f),
            WorldProp(PropType.FLOWER_PATCH, 4.5f, 8f, scale = 1.2f),
            WorldProp(PropType.FLOWER_PATCH, -5.5f, 6f, scale = 1.3f),
            WorldProp(PropType.FLOWER_PATCH, 8f, -3f, scale = 1.15f),
            WorldProp(PropType.FLOWER_PATCH, -6f, -8f, scale = 1.25f),
            WorldProp(PropType.FLOWER_PATCH, 10f, 12f, scale = 1.1f),
            WorldProp(PropType.FLOWER_PATCH, 3.2f, -9.5f, scale = 1.35f),
            WorldProp(PropType.FLOWER_PATCH, -3.6f, -7.5f, scale = 1.25f),
            WorldProp(PropType.FLOWER_PATCH, 2.8f, 11.5f, scale = 1.3f),
            WorldProp(PropType.FLOWER_PATCH, -3.4f, 12.2f, scale = 1.25f),
            WorldProp(PropType.GRASS_CLUSTER, 3f, 3.5f, scale = 1.3f),
            WorldProp(PropType.GRASS_CLUSTER, -4f, 2.5f, scale = 1.2f),
            WorldProp(PropType.GRASS_CLUSTER, 6.5f, 10f, scale = 1.4f),
            WorldProp(PropType.GRASS_CLUSTER, -8f, 12f, scale = 1.35f),
            WorldProp(PropType.GRASS_CLUSTER, 12f, 0f, scale = 1.25f),
            WorldProp(PropType.GRASS_CLUSTER, -6f, -15f, scale = 1.3f),
            WorldProp(PropType.GRASS_CLUSTER, 4.2f, -5.5f, scale = 1.4f),
            WorldProp(PropType.GRASS_CLUSTER, -4.4f, -11.5f, scale = 1.35f),
            WorldProp(PropType.PILLAR, -6f, -14f, scale = 1.2f, colliderRadius = 0.9f),
            WorldProp(PropType.PILLAR, 7f, -14f, scale = 1.2f, colliderRadius = 0.9f),
            WorldProp(PropType.FLOATING_ISLAND, 24f, -34f, yOffset = 18f, scale = 1.85f),
            WorldProp(PropType.FLOATING_ISLAND, -30f, -32f, yOffset = 15f, scale = 1.35f),
            WorldProp(PropType.BOULDER, 10f, 14f, scale = 1.1f, colliderRadius = 1.2f),
            WorldProp(PropType.BOULDER, -22f, -14f, scale = 1.3f, colliderRadius = 1.4f),
            WorldProp(PropType.SHRUB_GLOW, 6f, 2f, scale = 0.9f),
            WorldProp(PropType.SHRUB_GLOW, -8f, 8f, scale = 1.0f),
            WorldProp(PropType.LANTERN_POST, -14f, 12f, scale = 1.0f, colliderRadius = 0.4f),
            WorldProp(PropType.LANTERN_POST, -6f, 0f, scale = 1.0f, colliderRadius = 0.4f),
            WorldProp(PropType.LANTERN_POST, 3.8f, -12.5f, scale = 1.0f, colliderRadius = 0.4f),
            WorldProp(PropType.LANTERN_POST, -3.8f, -12.5f, scale = 1.0f, colliderRadius = 0.4f)
        ),
        enemySpawns = listOf(
            EnemySpawn("gv_wolf_1", EnemyKind.SHADOW_WOLF, 12f, -6f, 7f),
            EnemySpawn("gv_wolf_2", EnemyKind.SHADOW_WOLF, -8f, -12f, 7f),
            EnemySpawn("gv_wolf_3", EnemyKind.SHADOW_WOLF, 18f, 6f, 6f),
            EnemySpawn("gv_boss", EnemyKind.SHADOW_WOLF_ALPHA, 0f, -21f, 9f)
        ),
        shards = listOf(
            ShardSpawn("shard_gv_1", 15f, 12f, "Emerald Wind Shard", "anemo_shard"),
            ShardSpawn("shard_gv_2", -18f, -10f, "Sunlit Script Fragment", "script_fragment")
        )
    )

    val FROST_KINGDOM = RegionDef(
        id = RegionId.FROST_KINGDOM,
        mapX = 0.20f,
        mapY = 0.24f,
        halfSize = 42f,
        weather = WeatherType.SNOW,
        heightAmp = 2.4f,
        heightFreq = 0.095f,
        recommendedLevel = 2,
        description = "High snow-capped mountain passes crowned by ancient bridge towers, crystalline frost spikes, and shimmering snowfall.",
        palette = RegionPalette(
            skyZenith = Triple(0.14f, 0.30f, 0.62f),
            skyHorizon = Triple(0.72f, 0.86f, 0.98f),
            fogColor = Triple(0.72f, 0.84f, 0.96f),
            terrainLow = Triple(0.68f, 0.78f, 0.90f),
            terrainMid = Triple(0.84f, 0.92f, 0.98f),
            terrainHigh = Triple(0.45f, 0.54f, 0.68f),
            accentGlow = Triple(0.42f, 0.88f, 1.0f),
            ambientLight = 0.64f,
            sunColor = Triple(0.88f, 0.96f, 1.0f),
            fogDensity = 0.013f
        ),
        neighbors = listOf(RegionId.GREEN_VALLEY, RegionId.SKY_KINGDOM),
        portals = listOf(
            PortalDef("p_fk_gv", "Green Valley", RegionId.GREEN_VALLEY, 0f, 32f, -22f, -18f, Triple(0.34f, 0.90f, 0.62f)),
            PortalDef("p_fk_sky", "Sky Kingdom", RegionId.SKY_KINGDOM, 0f, -30f, 0f, 26f, Triple(0.56f, 0.78f, 1.0f))
        ),
        npcs = listOf(
            NpcPlacement(
                id = "aurelia_frost", name = "Aurelia", title = "Sky Maiden",
                x = -6f, z = 20f, dialogueId = "aurelia_intro",
                primaryColor = Triple(0.82f, 0.86f, 0.96f), accentColor = Triple(0.38f, 0.62f, 1.0f)
            )
        ),
        props = listOf(
            WorldProp(PropType.FROST_NOVA, 0f, -8f, scale = 1.65f),
            WorldProp(PropType.ICE_PALACE, 0f, -26f, scale = 1.45f, colliderRadius = 4.2f),
            WorldProp(PropType.BRIDGE_TOWER, -14f, 4f, scale = 1.3f, colliderRadius = 2.6f),
            WorldProp(PropType.BRIDGE_TOWER, 14f, 4f, scale = 1.3f, colliderRadius = 2.6f),
            WorldProp(PropType.STONE_BRIDGE, 0f, 4f, scale = 1.25f),
            WorldProp(PropType.WATERFALL_CLIFF, -18f, -24f, scale = 1.25f, rotationDeg = 28f),
            WorldProp(PropType.RUIN_ARCH, 0f, -30f, scale = 1.25f),
            WorldProp(PropType.CRYSTAL_SPIRE, -10f, -16f, scale = 1.45f, colliderRadius = 1.0f),
            WorldProp(PropType.CRYSTAL_SPIRE, 12f, -14f, scale = 1.65f, colliderRadius = 1.1f),
            WorldProp(PropType.CRYSTAL_SPIRE, -20f, -10f, scale = 1.35f, colliderRadius = 1.0f),
            WorldProp(PropType.CRYSTAL_SPIRE, 22f, -18f, scale = 1.55f, colliderRadius = 1.1f),
            WorldProp(PropType.TREE_PINE, -22f, 16f, scale = 1.4f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, 20f, 18f, scale = 1.35f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, -26f, 2f, scale = 1.25f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, 26f, 0f, scale = 1.3f, colliderRadius = 0.8f),
            WorldProp(PropType.TREE_PINE, -14f, 22f, scale = 1.25f, colliderRadius = 0.8f),
            WorldProp(PropType.PILLAR, -8f, 14f, scale = 1.2f, colliderRadius = 0.9f),
            WorldProp(PropType.PILLAR, 8f, 14f, scale = 1.2f, colliderRadius = 0.9f),
            WorldProp(PropType.BOULDER, 16f, 26f, scale = 1.2f, colliderRadius = 1.2f),
            WorldProp(PropType.LANTERN_POST, 4f, 24f, scale = 1.0f, colliderRadius = 0.4f),
            WorldProp(PropType.LANTERN_POST, -4f, 24f, scale = 1.0f, colliderRadius = 0.4f)
        ),
        enemySpawns = listOf(
            EnemySpawn("fk_wisp_1", EnemyKind.FROST_SHADE, -10f, 8f, 7f),
            EnemySpawn("fk_wisp_2", EnemyKind.FROST_SHADE, 10f, 6f, 7f),
            EnemySpawn("fk_wisp_3", EnemyKind.FROST_SHADE, 12f, -18f, 7f),
            EnemySpawn("fk_boss", EnemyKind.FROST_SENTINEL, 0f, -12f, 10f)
        ),
        shards = listOf(
            ShardSpawn("shard_fk_1", -16f, -18f, "Cryo Prism Shard", "cryo_shard"),
            ShardSpawn("shard_fk_2", 18f, -6f, "Frozen Script Fragment", "script_fragment")
        )
    )

    val DESERT_REALM = RegionDef(
        id = RegionId.DESERT_REALM,
        mapX = 0.78f,
        mapY = 0.62f,
        halfSize = 42f,
        weather = WeatherType.SANDSTORM,
        heightAmp = 2.0f,
        heightFreq = 0.07f,
        recommendedLevel = 3,
        description = "Sun-scorched dunes carved with sandstone ruins and a golden rune sandstorm vortex concealing forgotten relics.",
        palette = RegionPalette(
            skyZenith = Triple(0.28f, 0.50f, 0.84f),
            skyHorizon = Triple(0.98f, 0.82f, 0.56f),
            fogColor = Triple(0.92f, 0.76f, 0.50f),
            terrainLow = Triple(0.84f, 0.66f, 0.36f),
            terrainMid = Triple(0.92f, 0.75f, 0.44f),
            terrainHigh = Triple(0.72f, 0.50f, 0.28f),
            accentGlow = Triple(1.0f, 0.82f, 0.32f),
            ambientLight = 0.62f,
            sunColor = Triple(1.0f, 0.88f, 0.64f),
            fogDensity = 0.014f
        ),
        neighbors = listOf(RegionId.GREEN_VALLEY, RegionId.SHADOW_FOREST),
        portals = listOf(
            PortalDef("p_dr_gv", "Green Valley", RegionId.GREEN_VALLEY, -28f, 24f, 22f, -14f, Triple(0.34f, 0.90f, 0.62f)),
            PortalDef("p_dr_sf", "Shadow Forest", RegionId.SHADOW_FOREST, 24f, -24f, -22f, 18f, Triple(0.76f, 0.34f, 1.0f))
        ),
        npcs = emptyList(),
        props = listOf(
            WorldProp(PropType.SAND_VORTEX, 0f, -6f, scale = 1.5f),
            WorldProp(PropType.ANCIENT_TEMPLE, 0f, -24f, scale = 1.35f),
            WorldProp(PropType.DESERT_DOME, -18f, -16f, scale = 1.3f, colliderRadius = 3.2f),
            WorldProp(PropType.DESERT_DOME, 19f, -14f, scale = 1.15f, colliderRadius = 2.8f),
            WorldProp(PropType.DESERT_DOME, 22f, 4f, scale = 0.95f, colliderRadius = 2.4f),
            WorldProp(PropType.RUIN_ARCH, -28f, 24f, scale = 1.15f, rotationDeg = 40f),
            WorldProp(PropType.RUIN_ARCH, 24f, -24f, scale = 1.15f, rotationDeg = -40f),
            WorldProp(PropType.RUIN_ARCH, -14f, -12f, scale = 1.25f, rotationDeg = 12f),
            WorldProp(PropType.RUIN_ARCH, 16f, 8f, scale = 1.1f, rotationDeg = -20f),
            WorldProp(PropType.PILLAR, -10f, 4f, scale = 1.4f, colliderRadius = 0.95f),
            WorldProp(PropType.PILLAR, 10f, 4f, scale = 1.4f, colliderRadius = 0.95f),
            WorldProp(PropType.PILLAR, -12f, -22f, scale = 1.6f, colliderRadius = 1.0f),
            WorldProp(PropType.PILLAR, 12f, -22f, scale = 1.6f, colliderRadius = 1.0f),
            WorldProp(PropType.SCRIPT_OBELISK, 0f, -24f, scale = 1.3f, colliderRadius = 1.1f),
            WorldProp(PropType.BOULDER, -20f, -6f, scale = 1.8f, colliderRadius = 1.8f),
            WorldProp(PropType.BOULDER, 24f, 20f, scale = 1.6f, colliderRadius = 1.6f),
            WorldProp(PropType.BOULDER, 4f, 20f, scale = 1.3f, colliderRadius = 1.3f),
            WorldProp(PropType.GRASS_CLUSTER, -10f, 8f, scale = 1.1f),
            WorldProp(PropType.TENT, -16f, 18f, scale = 1.15f, colliderRadius = 1.8f)
        ),
        enemySpawns = listOf(
            EnemySpawn("dr_stalker_1", EnemyKind.DUNE_STALKER, -8f, 10f, 7f),
            EnemySpawn("dr_stalker_2", EnemyKind.DUNE_STALKER, 12f, 2f, 7f),
            EnemySpawn("dr_stalker_3", EnemyKind.DUNE_STALKER, 14f, -14f, 7f),
            EnemySpawn("dr_boss", EnemyKind.DUNE_CONSTRUCT, 0f, -15f, 10f)
        ),
        shards = listOf(
            ShardSpawn("shard_dr_1", 18f, 14f, "Amber Geo Shard", "geo_shard"),
            ShardSpawn("shard_dr_2", -20f, -16f, "Solar Script Fragment", "script_fragment")
        )
    )

    val SHADOW_FOREST = RegionDef(
        id = RegionId.SHADOW_FOREST,
        mapX = 0.50f,
        mapY = 0.38f,
        halfSize = 44f,
        weather = WeatherType.SPORES,
        heightAmp = 1.6f,
        heightFreq = 0.08f,
        recommendedLevel = 4,
        description = "A twilight violet woodland swirling with glowing leaves around the chained altar where the Void Titan slumbers.",
        palette = RegionPalette(
            skyZenith = Triple(0.08f, 0.05f, 0.18f),
            skyHorizon = Triple(0.32f, 0.14f, 0.48f),
            fogColor = Triple(0.24f, 0.10f, 0.38f),
            terrainLow = Triple(0.14f, 0.09f, 0.24f),
            terrainMid = Triple(0.20f, 0.13f, 0.32f),
            terrainHigh = Triple(0.30f, 0.18f, 0.44f),
            accentGlow = Triple(0.76f, 0.32f, 1.0f),
            ambientLight = 0.44f,
            sunColor = Triple(0.76f, 0.52f, 1.0f),
            fogDensity = 0.017f
        ),
        neighbors = listOf(RegionId.GREEN_VALLEY, RegionId.DESERT_REALM, RegionId.SKY_KINGDOM),
        portals = listOf(
            PortalDef("p_sf_gv", "Green Valley", RegionId.GREEN_VALLEY, 0f, 32f, 0f, -24f, Triple(0.34f, 0.90f, 0.62f)),
            PortalDef("p_sf_dr", "Desert Realm", RegionId.DESERT_REALM, -26f, 22f, 18f, -18f, Triple(0.98f, 0.78f, 0.32f)),
            PortalDef("p_sf_sky", "Sky Kingdom", RegionId.SKY_KINGDOM, 0f, -32f, 0f, 26f, Triple(0.56f, 0.80f, 1.0f))
        ),
        npcs = emptyList(),
        props = listOf(
            WorldProp(PropType.TREE_SHADOW, -10f, -4f, scale = 1.7f, colliderRadius = 1.1f),
            WorldProp(PropType.TREE_SHADOW, 14f, 10f, scale = 1.5f, colliderRadius = 1.0f),
            WorldProp(PropType.TREE_SHADOW, -22f, -14f, scale = 1.55f, colliderRadius = 1.0f),
            WorldProp(PropType.TREE_SHADOW, 22f, -12f, scale = 1.65f, colliderRadius = 1.1f),
            WorldProp(PropType.TREE_SHADOW, 16f, 22f, scale = 1.4f, colliderRadius = 0.9f),
            WorldProp(PropType.TREE_SHADOW, -18f, 18f, scale = 1.45f, colliderRadius = 0.9f),
            WorldProp(PropType.GLOW_MUSHROOM, -6f, 6f, scale = 1.25f),
            WorldProp(PropType.GLOW_MUSHROOM, 8f, 2f, scale = 1.15f),
            WorldProp(PropType.GLOW_MUSHROOM, -14f, -8f, scale = 1.35f),
            WorldProp(PropType.GLOW_MUSHROOM, 12f, -16f, scale = 1.3f),
            WorldProp(PropType.GLOW_MUSHROOM, 5f, 18f, scale = 1.2f),
            WorldProp(PropType.PILLAR, -10f, -20f, scale = 1.7f, colliderRadius = 1.0f),
            WorldProp(PropType.PILLAR, 10f, -20f, scale = 1.7f, colliderRadius = 1.0f),
            WorldProp(PropType.PILLAR, -12f, -10f, scale = 1.5f, colliderRadius = 0.9f),
            WorldProp(PropType.PILLAR, 12f, -10f, scale = 1.5f, colliderRadius = 0.9f),
            WorldProp(PropType.RUIN_ARCH, 0f, -32f, scale = 1.3f),
            WorldProp(PropType.CRYSTAL_SPIRE, -8f, -24f, scale = 1.3f, colliderRadius = 0.9f),
            WorldProp(PropType.CRYSTAL_SPIRE, 8f, -24f, scale = 1.3f, colliderRadius = 0.9f),
            WorldProp(PropType.SCRIPT_OBELISK, 0f, 8f, scale = 1.2f, colliderRadius = 1.0f),
            WorldProp(PropType.SHRUB_GLOW, -5f, 14f, scale = 1.2f),
            WorldProp(PropType.SHRUB_GLOW, 6f, 12f, scale = 1.1f),
            WorldProp(PropType.SHRUB_GLOW, -14f, 4f, scale = 1.2f)
        ),
        enemySpawns = listOf(
            EnemySpawn("sf_wisp_1", EnemyKind.VOID_WISP, -8f, 12f, 7f),
            EnemySpawn("sf_wisp_2", EnemyKind.VOID_WISP, 10f, 4f, 7f),
            EnemySpawn("sf_wolf_1", EnemyKind.SHADOW_WOLF, -14f, -4f, 8f),
            EnemySpawn("sf_boss", EnemyKind.VOID_TITAN, 0f, -16f, 9f)
        ),
        shards = listOf(
            ShardSpawn("shard_sf_1", -16f, 8f, "Void Essence Shard", "void_shard"),
            ShardSpawn("shard_sf_2", 18f, -20f, "Twilight Script Fragment", "script_fragment")
        )
    )

    val SKY_KINGDOM = RegionDef(
        id = RegionId.SKY_KINGDOM,
        mapX = 0.50f,
        mapY = 0.14f,
        halfSize = 42f,
        weather = WeatherType.STORM,
        heightAmp = 1.1f,
        heightFreq = 0.06f,
        recommendedLevel = 5,
        description = "Floating marble citadel islands linked by crackling lightning arcs where Nyx, the Script Dragon, guards the final sigil.",
        palette = RegionPalette(
            skyZenith = Triple(0.16f, 0.34f, 0.86f),
            skyHorizon = Triple(0.68f, 0.82f, 1.0f),
            fogColor = Triple(0.64f, 0.78f, 0.98f),
            terrainLow = Triple(0.62f, 0.70f, 0.84f),
            terrainMid = Triple(0.78f, 0.84f, 0.94f),
            terrainHigh = Triple(0.92f, 0.95f, 1.0f),
            accentGlow = Triple(0.42f, 0.88f, 1.0f),
            ambientLight = 0.66f,
            sunColor = Triple(0.96f, 0.96f, 1.0f),
            fogDensity = 0.010f
        ),
        neighbors = listOf(RegionId.FROST_KINGDOM, RegionId.SHADOW_FOREST),
        portals = listOf(
            PortalDef("p_sky_sf", "Shadow Forest", RegionId.SHADOW_FOREST, 0f, 32f, 0f, -24f, Triple(0.76f, 0.34f, 1.0f)),
            PortalDef("p_sky_fk", "Frost Kingdom", RegionId.FROST_KINGDOM, -26f, 22f, 0f, -22f, Triple(0.36f, 0.88f, 1.0f)),
            PortalDef("p_sky_camp", "Hearth Camp", RegionId.CAMP_SANCTUARY, 24f, 22f, 0f, 12f, Triple(1.0f, 0.76f, 0.38f))
        ),
        npcs = listOf(
            NpcPlacement(
                id = "aurelia_sky", name = "Aurelia", title = "Citadel Warden",
                x = 7f, z = 20f, dialogueId = "aurelia_sky",
                primaryColor = Triple(0.88f, 0.90f, 1.0f), accentColor = Triple(0.96f, 0.82f, 0.42f)
            )
        ),
        props = listOf(
            WorldProp(PropType.SKY_SANCTUARY, 0f, -28f, scale = 1.6f, colliderRadius = 3.2f),
            WorldProp(PropType.SCRIPT_OBELISK, 0f, -22f, scale = 1.45f, colliderRadius = 1.2f),
            WorldProp(PropType.SKY_BRIDGE, -16f, -12f, scale = 1.3f, rotationDeg = 28f),
            WorldProp(PropType.SKY_BRIDGE, 16f, -12f, scale = 1.3f, rotationDeg = -28f),
            WorldProp(PropType.FLOATING_ISLAND, -28f, -12f, yOffset = 6f, scale = 2.15f),
            WorldProp(PropType.FLOATING_ISLAND, 28f, -16f, yOffset = 9f, scale = 2.45f),
            WorldProp(PropType.FLOATING_ISLAND, -18f, -34f, yOffset = 14f, scale = 1.95f),
            WorldProp(PropType.FLOATING_ISLAND, 20f, -36f, yOffset = 12f, scale = 2.25f),
            WorldProp(PropType.BRIDGE_TOWER, -14f, -18f, scale = 1.25f, colliderRadius = 2.4f),
            WorldProp(PropType.BRIDGE_TOWER, 14f, -18f, scale = 1.25f, colliderRadius = 2.4f),
            WorldProp(PropType.PILLAR, -10f, 10f, scale = 1.5f, colliderRadius = 0.9f),
            WorldProp(PropType.PILLAR, 10f, 10f, scale = 1.5f, colliderRadius = 0.9f),
            WorldProp(PropType.PILLAR, -14f, -4f, scale = 1.6f, colliderRadius = 0.95f),
            WorldProp(PropType.PILLAR, 14f, -4f, scale = 1.6f, colliderRadius = 0.95f),
            WorldProp(PropType.CRYSTAL_SPIRE, -20f, 4f, scale = 1.4f, colliderRadius = 1.0f),
            WorldProp(PropType.CRYSTAL_SPIRE, 20f, 4f, scale = 1.4f, colliderRadius = 1.0f),
            WorldProp(PropType.RUIN_ARCH, 0f, 32f, scale = 1.2f)
        ),
        enemySpawns = listOf(
            EnemySpawn("sky_serp_1", EnemyKind.SKY_SERPENT, -10f, 6f, 8f),
            EnemySpawn("sky_serp_2", EnemyKind.SKY_SERPENT, 12f, 2f, 8f),
            EnemySpawn("sky_boss", EnemyKind.SHADOW_DRAGON, 0f, -14f, 11f)
        ),
        shards = listOf(
            ShardSpawn("shard_sky_1", 16f, -12f, "Electro Core Shard", "electro_shard"),
            ShardSpawn("shard_sky_2", -16f, -12f, "Apex Script Fragment", "script_fragment")
        )
    )

    val CAMP_SANCTUARY = RegionDef(
        id = RegionId.CAMP_SANCTUARY,
        mapX = 0.50f,
        mapY = 0.78f,
        halfSize = 28f,
        weather = WeatherType.CLEAR,
        heightAmp = 0.65f,
        heightFreq = 0.09f,
        recommendedLevel = 1,
        description = "A warm twilight hillside camp with a crackling hearth, cozy timber cottage, cooking fire, and lantern banners where Lily welcomes you home.",
        palette = RegionPalette(
            skyZenith = Triple(0.16f, 0.22f, 0.44f),
            skyHorizon = Triple(0.84f, 0.56f, 0.48f),
            fogColor = Triple(0.46f, 0.34f, 0.44f),
            terrainLow = Triple(0.22f, 0.40f, 0.24f),
            terrainMid = Triple(0.30f, 0.50f, 0.28f),
            terrainHigh = Triple(0.44f, 0.48f, 0.36f),
            accentGlow = Triple(1.0f, 0.70f, 0.30f),
            ambientLight = 0.55f,
            sunColor = Triple(1.0f, 0.78f, 0.52f),
            fogDensity = 0.012f
        ),
        neighbors = listOf(RegionId.GREEN_VALLEY),
        portals = listOf(
            PortalDef("p_camp_gv", "Return to Valley", RegionId.GREEN_VALLEY, 0f, 18f, -16f, 14f, Triple(0.34f, 0.90f, 0.62f))
        ),
        npcs = listOf(
            NpcPlacement(
                id = "lily_camp", name = "Lily", title = "Camp Host & Guide",
                x = 2.8f, z = -1.5f, dialogueId = "lily_camp",
                primaryColor = Triple(0.22f, 0.45f, 0.28f), accentColor = Triple(0.95f, 0.85f, 0.62f),
                isCompanion = true
            )
        ),
        props = listOf(
            WorldProp(PropType.COTTAGE, -4f, -9f, scale = 1.3f, rotationDeg = 8f, colliderRadius = 3.6f),
            WorldProp(PropType.CAMPFIRE, 0f, 0f, scale = 1.35f, colliderRadius = 1.0f),
            // Profession stations for all 8 approved Normal Life professions
            WorldProp(PropType.CRAFT_TABLE, 5.5f, -5.5f, scale = 1.15f, colliderRadius = 1.3f), // Builder / Alchemist
            WorldProp(PropType.FORGE_ANVIL, -7.8f, -3.5f, scale = 1.15f, colliderRadius = 1.1f), // Smith
            WorldProp(PropType.GARDEN_PLOT, -9.5f, 9.5f, scale = 1.3f), // Farmer
            WorldProp(PropType.FISHING_PIER, 9.2f, 8.2f, scale = 1.15f, rotationDeg = -35f), // Fisher
            WorldProp(PropType.LOOM_STATION, 8.5f, -1.5f, scale = 1.1f, colliderRadius = 1.0f), // Tailor
            WorldProp(PropType.ORE_CART, -13.5f, -1.5f, scale = 1.15f, colliderRadius = 1.2f), // Miner
            WorldProp(PropType.TENT, 9f, 3f, scale = 1.2f, rotationDeg = -35f, colliderRadius = 1.9f),
            WorldProp(PropType.TENT, -9.5f, 4f, scale = 1.1f, rotationDeg = 42f, colliderRadius = 1.8f),
            WorldProp(PropType.BANNER, 6f, 9f, scale = 1.2f, colliderRadius = 0.4f),
            WorldProp(PropType.BANNER, -6f, 9f, scale = 1.2f, colliderRadius = 0.4f),
            WorldProp(PropType.LANTERN_POST, 3.5f, 5f, scale = 1.1f, colliderRadius = 0.35f),
            WorldProp(PropType.LANTERN_POST, -3.5f, 5f, scale = 1.1f, colliderRadius = 0.35f),
            WorldProp(PropType.FLOWER_PATCH, -3f, 7f, scale = 1.15f),
            WorldProp(PropType.FLOWER_PATCH, 4f, 2f, scale = 1.0f),
            WorldProp(PropType.GRASS_CLUSTER, -6f, 1.5f, scale = 1.2f),
            WorldProp(PropType.TREE_OAK, -16f, -6f, scale = 1.45f, colliderRadius = 0.9f),
            WorldProp(PropType.TREE_OAK, 16f, -8f, scale = 1.35f, colliderRadius = 0.9f),
            WorldProp(PropType.TREE_OAK, 14f, 12f, scale = 1.25f, colliderRadius = 0.85f),
            WorldProp(PropType.TREE_OAK, -14f, 13f, scale = 1.3f, colliderRadius = 0.85f),
            WorldProp(PropType.SHRUB_GLOW, -7f, -2f, scale = 1.0f),
            WorldProp(PropType.SHRUB_GLOW, 8f, -2f, scale = 1.0f),
            WorldProp(PropType.RUIN_ARCH, 0f, 18f, scale = 1.05f)
        ),
        enemySpawns = emptyList(),
        shards = emptyList()
    )

    val ALL_REGIONS: List<RegionDef> = listOf(
        GREEN_VALLEY,
        FROST_KINGDOM,
        DESERT_REALM,
        SHADOW_FOREST,
        SKY_KINGDOM,
        CAMP_SANCTUARY
    )

    val PLAYABLE_WORLD_REGIONS: List<RegionDef> = listOf(
        GREEN_VALLEY,
        FROST_KINGDOM,
        DESERT_REALM,
        SHADOW_FOREST,
        SKY_KINGDOM
    )

    fun byId(id: RegionId): RegionDef = ALL_REGIONS.firstOrNull { it.id == id } ?: GREEN_VALLEY
}
