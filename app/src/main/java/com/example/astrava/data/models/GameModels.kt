package com.example.astrava.data.models

enum class ElementType(
    val displayName: String,
    val colorHex: Long,
    val r: Float,
    val g: Float,
    val b: Float
) {
    CRYO("Frost", 0xFF5CE1FF, 0.36f, 0.88f, 1.00f),
    PYRO("Fire", 0xFFFF7847, 1.00f, 0.47f, 0.28f),
    ELECTRO("Lightning", 0xFFB56BFF, 0.71f, 0.42f, 1.00f),
    ANEMO("Wind", 0xFF57E3A8, 0.34f, 0.89f, 0.66f),
    SOLAR("Light", 0xFFFFE066, 1.00f, 0.88f, 0.40f),
    HYDRO("Water", 0xFF3D9EFF, 0.24f, 0.62f, 1.00f),
    GEO("Earth", 0xFFD4A359, 0.83f, 0.64f, 0.35f),
    VOID("Shadow", 0xFFC04BFF, 0.75f, 0.29f, 1.00f)
}

enum class RegionId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val element: ElementType
) {
    GREEN_VALLEY("green-valley", "Green Valley", "Whispering Meadows of Origin", ElementType.ANEMO),
    FROST_KINGDOM("frost-kingdom", "Frost Kingdom", "Glacier Bastion & Pale Spires", ElementType.CRYO),
    DESERT_REALM("desert-realm", "Desert Realm", "Sands of the Sunlit Rune", ElementType.GEO),
    SHADOW_FOREST("shadow-forest", "Shadow Forest", "Twilight Canopy of Forgotten Roots", ElementType.VOID),
    SKY_KINGDOM("sky-kingdom", "Sky Kingdom", "Floating Citadel Above the Storm", ElementType.ELECTRO),
    CAMP_SANCTUARY("camp-sanctuary", "Hearth Camp", "Lily's Lantern & Quiet Cottage", ElementType.SOLAR);

    companion object {
        fun fromId(id: String): RegionId = entries.firstOrNull { it.id == id } ?: GREEN_VALLEY
    }
}

enum class GameMode {
    MAIN_MENU,
    STORY,
    NORMAL_LIFE
}

enum class OverlayType {
    NONE,
    WORLD_MAP,
    CHARACTER,
    INVENTORY,
    QUESTS,
    DIALOGUE,
    CAMP,
    CODEX,
    SETTINGS,
    PAUSE
}

enum class LockedMode(val label: String) {
    NONE("Unlocked"),
    STORY("Story Mode"),
    NORMAL_LIFE("Normal Life")
}

/**
 * Approved weapon slot structure: Signature Weapon + Special Second Weapon.
 */
enum class WeaponSlot(val label: String) {
    SIGNATURE("Signature Weapon"),
    SPECIAL("Special Second Weapon")
}

/**
 * Canonical 8 Normal Life professions from the ASTRAVA Game Design Pack v1.0.
 */
enum class ProfessionType(
    val id: String,
    val displayName: String,
    val verb: String,
    val accentHex: Long,
    val stationDesc: String,
    val gatherItemId: String,
    val gatherItemQty: Int,
    val xpPerAction: Int
) {
    BLACKSMITH("blacksmith", "Blacksmith", "Forge Alloy", 0xFFFFC15E, "Anvil & Smelting Forge", "geo_shard", 1, 32),
    FARMER("farmer", "Farmer", "Harvest Crop", 0xFF7BE86B, "Terraced Garden Plot", "camp_herb", 2, 24),
    MERCHANT("merchant", "Merchant", "Trade Goods", 0xFFFF9B54, "Lantern Market Stall", "healing_elixir", 1, 28),
    FISHERMAN("fisherman", "Fisherman", "Cast Line", 0xFF5CE1FF, "River & Lakeside Pier", "anemo_shard", 1, 24),
    EXPLORER("explorer", "Explorer", "Chart Route", 0xFF57E3A8, "Cartographer Desk", "cryo_shard", 1, 30),
    HUNTER("hunter", "Hunter", "Track Prey", 0xFFFF7847, "Timber Watchpost", "void_shard", 1, 30),
    TREASURE_HUNTER("treasure_hunter", "Treasure Hunter", "Seek Relic", 0xFFA76BFF, "Relic Appraisal Table", "script_fragment", 1, 34),
    ADVENTURER("adventurer", "Adventurer", "Run Errand", 0xFFD4A359, "Guild Notice Board", "hearth_stew", 1, 28);

    companion object {
        fun fromId(id: String): ProfessionType? {
            return entries.firstOrNull { it.id == id } ?: legacyMap(id)
        }

        /**
         * Non-destructive compatibility mapping from pre-Design-Pack profession IDs.
         */
        fun legacyMap(rawId: String): ProfessionType? = when (rawId.lowercase()) {
            "smith", "builder" -> BLACKSMITH
            "fisher" -> FISHERMAN
            "farmer", "cook" -> FARMER
            "alchemist" -> MERCHANT
            "miner" -> EXPLORER
            "tailor" -> TREASURE_HUNTER
            else -> null
        }
    }
}

enum class GraphicsQuality(
    val label: String,
    val particleMultiplier: Float,
    val drawDistance: Float,
    val terrainSegments: Int,
    val shadowMapSize: Int,
    val enableBloom: Boolean,
    val targetFps: Int
) {
    LOW("Low", 0.45f, 74f, 22, 0, false, 30),
    MEDIUM("Balanced", 0.78f, 102f, 30, 512, true, 45),
    HIGH("High", 1.0f, 132f, 38, 1024, true, 60)
}

enum class WeatherType {
    CLEAR,
    BREEZE,
    SNOW,
    SANDSTORM,
    SPORES,
    STORM
}

/**
 * Authored 1★–5★ quest difficulty & scope rating per ASTRAVA Design Pack v1.0.
 */
enum class QuestRank(val stars: Int, val label: String, val colorHex: Long) {
    ONE_STAR(1, "★☆☆☆☆", 0xFF8CA0C4),
    TWO_STARS(2, "★★☆☆☆", 0xFF6BC4A6),
    THREE_STARS(3, "★★★☆☆", 0xFF5CE1FF),
    FOUR_STARS(4, "★★★★☆", 0xFFA76BFF),
    FIVE_STARS(5, "★★★★★", 0xFFF2C96B);

    companion object {
        fun fromStorage(raw: String): QuestRank? = entries.firstOrNull { it.name == raw }
            ?: raw.toIntOrNull()?.let { n -> entries.firstOrNull { it.stars == n } }
    }
}

enum class ItemCategory(val label: String) {
    CONSUMABLE("Elixirs & Meals"),
    WEAPON("Weapons"),
    ARMOR("Armor"),
    MATERIAL("Materials"),
    RELIC("Script Relics")
}

enum class QuestCategory {
    STORY,
    BOUNTY
}

data class Vec3f(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

data class HeroDef(
    val id: String,
    val name: String,
    val title: String,
    val weaponName: String,
    val element: ElementType,
    val secondaryElement: ElementType,
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val isRanged: Boolean,
    val skill1Name: String,
    val skill1Element: ElementType,
    val skill1Cooldown: Float,
    val skill1Desc: String,
    val skill2Name: String,
    val skill2Element: ElementType,
    val skill2Cooldown: Float,
    val skill2Desc: String,
    val ultName: String,
    val ultDesc: String,
    val primaryColor: Triple<Float, Float, Float>,
    val accentColor: Triple<Float, Float, Float>,
    val hairColor: Triple<Float, Float, Float>,
    val lore: String
)

data class NpcPlacement(
    val id: String,
    val name: String,
    val title: String,
    val x: Float,
    val z: Float,
    val dialogueId: String,
    val primaryColor: Triple<Float, Float, Float>,
    val accentColor: Triple<Float, Float, Float>,
    val isCompanion: Boolean = false
)

data class PortalDef(
    val id: String,
    val label: String,
    val targetRegion: RegionId,
    val x: Float,
    val z: Float,
    val targetX: Float,
    val targetZ: Float,
    val color: Triple<Float, Float, Float>
)

enum class PropType {
    TREE_PINE,
    TREE_OAK,
    TREE_SHADOW,
    CRYSTAL_SPIRE,
    PILLAR,
    RUIN_ARCH,
    FLOATING_ISLAND,
    COTTAGE,
    CAMPFIRE,
    TENT,
    BANNER,
    BOULDER,
    WIND_VORTEX,
    SAND_VORTEX,
    FROST_NOVA,
    SCRIPT_OBELISK,
    BRIDGE_TOWER,
    LANTERN_POST,
    SHRUB_GLOW,
    CRAFT_TABLE,
    STONE_BRIDGE,
    WATERFALL_CLIFF,
    FLOWER_PATCH,
    GRASS_CLUSTER,
    ICE_PALACE,
    DESERT_DOME,
    ANCIENT_TEMPLE,
    SKY_BRIDGE,
    SKY_SANCTUARY,
    FORGE_ANVIL,
    GARDEN_PLOT,
    FISHING_PIER,
    LOOM_STATION,
    ORE_CART,
    GLOW_MUSHROOM,
    CELESTIAL_ARCH,
    FOUNTAIN_SHRINE,
    PATH_STONE
}

data class WorldProp(
    val type: PropType,
    val x: Float,
    val z: Float,
    val yOffset: Float = 0f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val colliderRadius: Float = 0f
)

enum class EnemyKind(
    val displayName: String,
    val element: ElementType,
    val maxHp: Int,
    val atk: Int,
    val speed: Float,
    val radius: Float,
    val height: Float,
    val xpReward: Int,
    val goldReward: Int,
    val isBoss: Boolean
) {
    SHADOW_WOLF("Shadow Wolf", ElementType.VOID, 130, 14, 5.4f, 0.9f, 1.2f, 45, 28, false),
    SHADOW_WOLF_ALPHA("Riftfang Alpha", ElementType.VOID, 480, 24, 6.2f, 1.5f, 2.0f, 180, 120, true),
    FROST_SHADE("Cryo Wisp", ElementType.CRYO, 155, 16, 4.4f, 0.85f, 1.5f, 55, 34, false),
    FROST_SENTINEL("Glacier Sentinel", ElementType.CRYO, 620, 28, 3.8f, 1.8f, 3.1f, 240, 160, true),
    DUNE_STALKER("Dune Stalker", ElementType.GEO, 175, 18, 4.9f, 0.95f, 1.8f, 62, 38, false),
    DUNE_CONSTRUCT("Sunstone Colossus", ElementType.SOLAR, 700, 31, 3.6f, 2.0f, 3.4f, 280, 190, true),
    VOID_WISP("Twilight Shade", ElementType.VOID, 190, 20, 5.1f, 0.85f, 1.6f, 70, 44, false),
    VOID_TITAN("Void Titan", ElementType.VOID, 980, 36, 3.5f, 2.5f, 4.8f, 420, 280, true),
    SKY_SERPENT("Storm Drakeling", ElementType.ELECTRO, 220, 22, 5.8f, 1.0f, 1.8f, 85, 55, false),
    SHADOW_DRAGON("Nyx, Script Dragon", ElementType.VOID, 1450, 42, 4.2f, 3.1f, 5.2f, 680, 480, true)
}

data class EnemySpawn(
    val id: String,
    val kind: EnemyKind,
    val x: Float,
    val z: Float,
    val patrolRadius: Float = 8f
)

data class ShardSpawn(
    val id: String,
    val x: Float,
    val z: Float,
    val label: String,
    val itemId: String
)

data class RegionPalette(
    val skyZenith: Triple<Float, Float, Float>,
    val skyHorizon: Triple<Float, Float, Float>,
    val fogColor: Triple<Float, Float, Float>,
    val terrainLow: Triple<Float, Float, Float>,
    val terrainMid: Triple<Float, Float, Float>,
    val terrainHigh: Triple<Float, Float, Float>,
    val accentGlow: Triple<Float, Float, Float>,
    val ambientLight: Float,
    val sunColor: Triple<Float, Float, Float>,
    val fogDensity: Float
)

data class RegionDef(
    val id: RegionId,
    val mapX: Float,
    val mapY: Float,
    val halfSize: Float,
    val weather: WeatherType,
    val heightAmp: Float,
    val heightFreq: Float,
    val palette: RegionPalette,
    val neighbors: List<RegionId>,
    val portals: List<PortalDef>,
    val npcs: List<NpcPlacement>,
    val props: List<WorldProp>,
    val enemySpawns: List<EnemySpawn>,
    val shards: List<ShardSpawn>,
    val description: String,
    val recommendedLevel: Int
)

data class ItemDef(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val element: ElementType?,
    val description: String,
    val healAmount: Int = 0,
    val energyAmount: Int = 0,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val hpBonus: Int = 0,
    val buffDurationSec: Float = 0f,
    val valueGold: Int = 25,
    val heroRestrict: String? = null,
    val rarityStars: Int = 3,
    val weaponClass: String? = null,
    val weaponSlot: WeaponSlot = WeaponSlot.SIGNATURE
)

data class RecipeDef(
    val id: String,
    val outputItemId: String,
    val outputQty: Int,
    val ingredients: Map<String, Int>,
    val category: String,
    val profession: ProfessionType = ProfessionType.BLACKSMITH,
    val xpGain: Int = 35
)

data class QuestObjective(
    val id: String,
    val description: String,
    val targetCount: Int,
    val triggerKey: String
)

data class QuestDef(
    val id: String,
    val title: String,
    val category: QuestCategory,
    val chapter: Int,
    val regionId: RegionId,
    val difficultyStars: QuestRank,
    val description: String,
    val objectives: List<QuestObjective>,
    val xpReward: Int,
    val goldReward: Int,
    val itemRewards: Map<String, Int>,
    val arcFlag: String? = null
)

data class DialogueChoice(
    val label: String,
    val nextNodeId: String?,
    val flagToSet: String? = null,
    val questTrigger: String? = null,
    val actionKey: String? = null
)

data class DialogueNode(
    val id: String,
    val speaker: String,
    val speakerRole: String,
    val speakerElement: ElementType,
    val text: String,
    val choices: List<DialogueChoice>
)
