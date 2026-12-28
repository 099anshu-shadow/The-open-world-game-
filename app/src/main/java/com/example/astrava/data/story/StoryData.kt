package com.example.astrava.data.story

import com.example.astrava.data.models.DialogueChoice
import com.example.astrava.data.models.DialogueNode
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.ItemCategory
import com.example.astrava.data.models.ItemDef
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.models.QuestCategory
import com.example.astrava.data.models.QuestDef
import com.example.astrava.data.models.QuestObjective
import com.example.astrava.data.models.QuestRank
import com.example.astrava.data.models.RecipeDef
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.models.WeaponSlot

object StoryData {
    val ITEMS: List<ItemDef> = listOf(
        ItemDef(
            id = "healing_elixir", name = "Verdant Elixir", category = ItemCategory.CONSUMABLE,
            element = ElementType.ANEMO, description = "Restores 140 HP immediately with sweet meadow herbs.",
            healAmount = 140, valueGold = 30
        ),
        ItemDef(
            id = "hearth_stew", name = "Hearthfire Stew", category = ItemCategory.CONSUMABLE,
            element = ElementType.PYRO, description = "Warm camp stew shared with Lily. Restores 180 HP and +30 Energy.",
            healAmount = 180, energyAmount = 30, valueGold = 55
        ),
        ItemDef(
            id = "star_tea", name = "Astral Mint Tea", category = ItemCategory.CONSUMABLE,
            element = ElementType.SOLAR, description = "Refreshes focus, granting +60 Ultimate Energy.",
            healAmount = 60, energyAmount = 60, valueGold = 50
        ),
        // Signature Weapons
        ItemDef(
            id = "frost_blade", name = "Glacier Twinblades", category = ItemCategory.WEAPON,
            element = ElementType.CRYO, description = "Forged from pale Frost Kingdom crystals (+14 ATK).",
            atkBonus = 14, valueGold = 180, heroRestrict = "kael", rarityStars = 4,
            weaponClass = "Dual Blades", weaponSlot = WeaponSlot.SIGNATURE
        ),
        ItemDef(
            id = "void_bow", name = "Eclipse Longbow", category = ItemCategory.WEAPON,
            element = ElementType.VOID, description = "Bow strung with humming twilight silk (+16 ATK).",
            atkBonus = 16, valueGold = 190, heroRestrict = "sera", rarityStars = 4,
            weaponClass = "Recurve Bow", weaponSlot = WeaponSlot.SIGNATURE
        ),
        ItemDef(
            id = "sky_blade", name = "Tempest Edge", category = ItemCategory.WEAPON,
            element = ElementType.ELECTRO, description = "Charged dual blades from the floating citadel (+26 ATK).",
            atkBonus = 26, valueGold = 340, heroRestrict = "kael", rarityStars = 5,
            weaponClass = "Dual Blades", weaponSlot = WeaponSlot.SIGNATURE
        ),
        ItemDef(
            id = "solar_bow", name = "Dawnbreaker Bow", category = ItemCategory.WEAPON,
            element = ElementType.SOLAR, description = "Radiant bow crafted for the Script finale (+28 ATK).",
            atkBonus = 28, valueGold = 360, heroRestrict = "sera", rarityStars = 5,
            weaponClass = "Recurve Bow", weaponSlot = WeaponSlot.SIGNATURE
        ),
        // Special Second Weapons (Approved Dual Slot Structure)
        ItemDef(
            id = "chrono_fang", name = "Chrono Fang", category = ItemCategory.WEAPON,
            element = ElementType.HYDRO, description = "Special second blade tuned to shifting river currents (+9 ATK, +25 HP).",
            atkBonus = 9, hpBonus = 25, valueGold = 210, heroRestrict = "kael", rarityStars = 4,
            weaponClass = "Special Sidearm", weaponSlot = WeaponSlot.SPECIAL
        ),
        ItemDef(
            id = "astral_quiver", name = "Astral Quiver", category = ItemCategory.WEAPON,
            element = ElementType.ELECTRO, description = "Special second armament humming with charged fletching (+10 ATK, +4 DEF).",
            atkBonus = 10, defBonus = 4, valueGold = 220, heroRestrict = "sera", rarityStars = 4,
            weaponClass = "Special Armament", weaponSlot = WeaponSlot.SPECIAL
        ),
        ItemDef(
            id = "scriptglass_charm", name = "Scriptglass Edge", category = ItemCategory.WEAPON,
            element = ElementType.SOLAR, description = "Rare special second weapon etched with forgotten Script runes (+15 ATK, +6 DEF).",
            atkBonus = 15, defBonus = 6, valueGold = 360, rarityStars = 5,
            weaponClass = "Special Relic", weaponSlot = WeaponSlot.SPECIAL
        ),
        // Armor
        ItemDef(
            id = "ranger_cloak", name = "Starweave Mantle", category = ItemCategory.ARMOR,
            element = ElementType.ANEMO, description = "Lightweight cloak woven with warded runes (+50 HP, +6 DEF).",
            hpBonus = 50, defBonus = 6, valueGold = 140, rarityStars = 4
        ),
        ItemDef(
            id = "citadel_plate", name = "Aegis Brigandine", category = ItemCategory.ARMOR,
            element = ElementType.GEO, description = "Enchanted armor reinforced with golden sandsteel (+110 HP, +14 DEF).",
            hpBonus = 110, defBonus = 14, valueGold = 280, rarityStars = 5
        ),
        // Materials & Relics
        ItemDef(id = "anemo_shard", name = "Emerald Wind Shard", category = ItemCategory.MATERIAL, element = ElementType.ANEMO, description = "Shimmering breeze crystal from Green Valley.", valueGold = 20, rarityStars = 3),
        ItemDef(id = "cryo_shard", name = "Cryo Prism Shard", category = ItemCategory.MATERIAL, element = ElementType.CRYO, description = "Ever-cold shard harvested beneath Frost Kingdom spires.", valueGold = 28, rarityStars = 3),
        ItemDef(id = "geo_shard", name = "Amber Geo Shard", category = ItemCategory.MATERIAL, element = ElementType.GEO, description = "Warm rune sandstone crystal from the Desert Realm.", valueGold = 32, rarityStars = 4),
        ItemDef(id = "void_shard", name = "Void Essence Shard", category = ItemCategory.MATERIAL, element = ElementType.VOID, description = "Pulsing twilight relic dropped in the Shadow Forest.", valueGold = 40, rarityStars = 4),
        ItemDef(id = "electro_shard", name = "Electro Core Shard", category = ItemCategory.MATERIAL, element = ElementType.ELECTRO, description = "Crackling arc core from the Sky Kingdom.", valueGold = 48, rarityStars = 5),
        ItemDef(id = "camp_herb", name = "Lantern Herb", category = ItemCategory.MATERIAL, element = ElementType.SOLAR, description = "Fragrant herb gathered around Hearth Camp.", valueGold = 12, rarityStars = 2),
        ItemDef(id = "script_fragment", name = "Script Fragment", category = ItemCategory.RELIC, element = ElementType.VOID, description = "Glowing rune fragment inscribed with pieces of THE SCRIPT.", valueGold = 100, rarityStars = 5)
    )

    fun itemById(id: String): ItemDef? = ITEMS.firstOrNull { it.id == id }

    val RECIPES: List<RecipeDef> = listOf(
        RecipeDef("r_elixir", "healing_elixir", 2, mapOf("camp_herb" to 1, "anemo_shard" to 1), "Trade", ProfessionType.MERCHANT, 36),
        RecipeDef("r_stew", "hearth_stew", 1, mapOf("camp_herb" to 2), "Harvest", ProfessionType.FARMER, 34),
        RecipeDef("r_tea", "star_tea", 1, mapOf("anemo_shard" to 1, "camp_herb" to 1), "Provision", ProfessionType.ADVENTURER, 38),
        RecipeDef("r_cloak", "ranger_cloak", 1, mapOf("camp_herb" to 2, "anemo_shard" to 2), "Hunt Craft", ProfessionType.HUNTER, 48),
        RecipeDef("r_frost_blade", "frost_blade", 1, mapOf("cryo_shard" to 2, "anemo_shard" to 1), "Forge", ProfessionType.BLACKSMITH, 56),
        RecipeDef("r_void_bow", "void_bow", 1, mapOf("void_shard" to 2, "geo_shard" to 1), "Forge", ProfessionType.BLACKSMITH, 56),
        RecipeDef("r_chrono_fang", "chrono_fang", 1, mapOf("anemo_shard" to 2, "cryo_shard" to 1), "Special Arm", ProfessionType.FISHERMAN, 58),
        RecipeDef("r_astral_quiver", "astral_quiver", 1, mapOf("geo_shard" to 1, "electro_shard" to 1), "Special Arm", ProfessionType.EXPLORER, 58),
        RecipeDef("r_citadel_plate", "citadel_plate", 1, mapOf("geo_shard" to 2, "cryo_shard" to 1), "Treasure", ProfessionType.TREASURE_HUNTER, 64),
        RecipeDef("r_scriptglass", "scriptglass_charm", 1, mapOf("script_fragment" to 2, "void_shard" to 1), "Relic Arm", ProfessionType.TREASURE_HUNTER, 82),
        RecipeDef("r_sky_blade", "sky_blade", 1, mapOf("electro_shard" to 2, "script_fragment" to 1), "Forge", ProfessionType.BLACKSMITH, 85),
        RecipeDef("r_solar_bow", "solar_bow", 1, mapOf("electro_shard" to 2, "script_fragment" to 1), "Forge", ProfessionType.BLACKSMITH, 85)
    )

    val QUESTS: List<QuestDef> = listOf(
        QuestDef(
            id = "q_ch1_valley",
            title = "The Forgotten Awakening",
            category = QuestCategory.STORY,
            chapter = 1,
            regionId = RegionId.GREEN_VALLEY,
            difficultyStars = QuestRank.TWO_STARS,
            description = "Speak with Lily in Green Valley, clear the encroaching Shadow Wolves, and defeat Riftfang Alpha guarding the ancient northern portal.",
            objectives = listOf(
                QuestObjective("o1", "Speak with Lily", 1, "talk_lily_intro"),
                QuestObjective("o2", "Defeat Shadow Wolves", 2, "kill_SHADOW_WOLF"),
                QuestObjective("o3", "Defeat Riftfang Alpha", 1, "kill_SHADOW_WOLF_ALPHA")
            ),
            xpReward = 220, goldReward = 140,
            itemRewards = mapOf("healing_elixir" to 2, "ranger_cloak" to 1, "camp_herb" to 2),
            arcFlag = "arc_1_complete"
        ),
        QuestDef(
            id = "q_ch2_frost",
            title = "Five Broken Histories",
            category = QuestCategory.STORY,
            chapter = 2,
            regionId = RegionId.FROST_KINGDOM,
            difficultyStars = QuestRank.THREE_STARS,
            description = "Cross the western portal into the Frost Kingdom, speak with Sky Maiden Aurelia, and shatter the Glacier Sentinel guarding the conflicting ice archives.",
            objectives = listOf(
                QuestObjective("o1", "Enter Frost Kingdom", 1, "visit_frost-kingdom"),
                QuestObjective("o2", "Speak with Aurelia", 1, "talk_aurelia_intro"),
                QuestObjective("o3", "Defeat Glacier Sentinel", 1, "kill_FROST_SENTINEL")
            ),
            xpReward = 320, goldReward = 200,
            itemRewards = mapOf("frost_blade" to 1, "cryo_shard" to 2, "chrono_fang" to 1),
            arcFlag = "arc_2_complete"
        ),
        QuestDef(
            id = "q_ch3_desert",
            title = "People Who Remember",
            category = QuestCategory.STORY,
            chapter = 3,
            regionId = RegionId.DESERT_REALM,
            difficultyStars = QuestRank.THREE_STARS,
            description = "Brave the swirling rune sandstorm of the Desert Realm and defeat the Sunstone Colossus to recover oral histories hidden across mortal generations.",
            objectives = listOf(
                QuestObjective("o1", "Enter Desert Realm", 1, "visit_desert-realm"),
                QuestObjective("o2", "Defeat Dune Stalkers", 2, "kill_DUNE_STALKER"),
                QuestObjective("o3", "Defeat Sunstone Colossus", 1, "kill_DUNE_CONSTRUCT")
            ),
            xpReward = 380, goldReward = 240,
            itemRewards = mapOf("geo_shard" to 3, "citadel_plate" to 1, "astral_quiver" to 1),
            arcFlag = "arc_3_complete"
        ),
        QuestDef(
            id = "q_ch4_shadow",
            title = "War of Five Crowns",
            category = QuestCategory.STORY,
            chapter = 4,
            regionId = RegionId.SHADOW_FOREST,
            difficultyStars = QuestRank.FOUR_STARS,
            description = "Descend into the twilight canopy of Shadow Forest and break the Void Titan's hold over relics from the fractured war of crowns.",
            objectives = listOf(
                QuestObjective("o1", "Enter Shadow Forest", 1, "visit_shadow-forest"),
                QuestObjective("o2", "Defeat Void Titan", 1, "kill_VOID_TITAN")
            ),
            xpReward = 520, goldReward = 320,
            itemRewards = mapOf("void_bow" to 1, "script_fragment" to 1),
            arcFlag = "arc_4_complete"
        ),
        QuestDef(
            id = "q_ch5_city",
            title = "City That Never Existed",
            category = QuestCategory.STORY,
            chapter = 5,
            regionId = RegionId.SHADOW_FOREST,
            difficultyStars = QuestRank.FOUR_STARS,
            description = "Piece together erased records by recovering three elemental shards or Script Fragments scattered across the five kingdoms.",
            objectives = listOf(
                QuestObjective("o1", "Gather Shards or Script Fragments", 3, "collect_any_shard")
            ),
            xpReward = 460, goldReward = 280,
            itemRewards = mapOf("scriptglass_charm" to 1, "star_tea" to 2),
            arcFlag = "arc_5_complete"
        ),
        QuestDef(
            id = "q_ch6_truth",
            title = "Truth Behind the Script",
            category = QuestCategory.STORY,
            chapter = 6,
            regionId = RegionId.SKY_KINGDOM,
            difficultyStars = QuestRank.FIVE_STARS,
            description = "Ascend the celestial bridges to the floating Sky Kingdom and confront the Storm Drakelings guarding the upper obelisks.",
            objectives = listOf(
                QuestObjective("o1", "Enter Sky Kingdom", 1, "visit_sky-kingdom"),
                QuestObjective("o2", "Defeat Storm Drakelings", 2, "kill_SKY_SERPENT")
            ),
            xpReward = 620, goldReward = 400,
            itemRewards = mapOf("electro_shard" to 2, "hearth_stew" to 2),
            arcFlag = "arc_6_complete"
        ),
        QuestDef(
            id = "q_ch7_choice",
            title = "Choice Without a Fate",
            category = QuestCategory.STORY,
            chapter = 7,
            regionId = RegionId.SKY_KINGDOM,
            difficultyStars = QuestRank.FIVE_STARS,
            description = "Confront Nyx, the Script Dragon, above the storm clouds and decide what future remains when fate itself is unlocked.",
            objectives = listOf(
                QuestObjective("o1", "Defeat Nyx, Script Dragon", 1, "kill_SHADOW_DRAGON")
            ),
            xpReward = 960, goldReward = 650,
            itemRewards = mapOf("sky_blade" to 1, "solar_bow" to 1, "hearth_stew" to 3),
            arcFlag = "arc_7_complete"
        ),
        QuestDef(
            id = "q_bounty_shards",
            title = "Relics of the Lantern Road",
            category = QuestCategory.BOUNTY,
            chapter = 0,
            regionId = RegionId.GREEN_VALLEY,
            difficultyStars = QuestRank.TWO_STARS,
            description = "Gather 2 glowing Script Fragments or elemental shards along any road across the five realms.",
            objectives = listOf(
                QuestObjective("o1", "Collect Shards or Fragments", 2, "collect_any_shard")
            ),
            xpReward = 220, goldReward = 160,
            itemRewards = mapOf("star_tea" to 2, "hearth_stew" to 1)
        )
    )

    val DIALOGUES: Map<String, DialogueNode> = mapOf(
        "lily_intro" to DialogueNode(
            id = "lily_intro",
            speaker = "Lily",
            speakerRole = "Traveling Guide & Companion",
            speakerElement = ElementType.ANEMO,
            text = "Kael! Sera! The stone portal flared violet at dawn. Something is unsettling THE SCRIPT across all five kingdoms. I still don't remember who I was before waking inside that old mechanism—but stick close, and my lantern will keep us standing!",
            choices = listOf(
                DialogueChoice("We'll uncover the truth together. Where do we start?", "lily_intro_2", flagToSet = "met_lily", questTrigger = "talk_lily_intro"),
                DialogueChoice("Tell me about Elemental Reactions.", "lily_elements", questTrigger = "talk_lily_intro")
            )
        ),
        "lily_intro_2" to DialogueNode(
            id = "lily_intro_2",
            speaker = "Lily",
            speakerRole = "Traveling Guide & Companion",
            speakerElement = ElementType.ANEMO,
            text = "Follow the emerald trail north past the bridge and obelisk. Defeat the Shadow Wolves and Riftfang Alpha guarding the gate—then we'll trace the broken histories through Frost, Desert, Shadow, and Sky.",
            choices = listOf(
                DialogueChoice("Count on us! Let's move.", null),
                DialogueChoice("Remind me about Elemental Reactions.", "lily_elements")
            )
        ),
        "lily_elements" to DialogueNode(
            id = "lily_elements",
            speaker = "Lily",
            speakerRole = "Traveling Guide & Companion",
            speakerElement = ElementType.ANEMO,
            text = "Swap between Kael and Sera mid-battle! Strike with Frost or Water, then follow with Shadow, Lightning, or Light to trigger reactions like VOID SURGE, SHATTER, CONDUCT, or ECLIPSE!",
            choices = listOf(
                DialogueChoice("Got it—thanks, Lily!", null)
            )
        ),
        "lily_camp" to DialogueNode(
            id = "lily_camp",
            speaker = "Lily",
            speakerRole = "Camp Host & Companion",
            speakerElement = ElementType.SOLAR,
            text = "Welcome back to Hearth Camp! The forge anvil is warm, the terraced garden is blooming, and the guild notice board has fresh errands for all eight professions.",
            choices = listOf(
                DialogueChoice("Open Professions & Crafting", null, actionKey = "open_camp_panel"),
                DialogueChoice("Rest by the fire (Full Heal)", null, actionKey = "camp_rest"),
                DialogueChoice("How is the village holding up?", "lily_camp_lore")
            )
        ),
        "lily_camp_lore" to DialogueNode(
            id = "lily_camp_lore",
            speaker = "Lily",
            speakerRole = "Camp Host & Companion",
            speakerElement = ElementType.SOLAR,
            text = "Folks here talk about generations of bakers, blacksmiths, and fishers keeping this hillside alive. Watching them pass stories down makes me wonder how many eras I missed.",
            choices = listOf(
                DialogueChoice("We'll find those answers together.", null)
            )
        ),
        "aurelia_intro" to DialogueNode(
            id = "aurelia_intro",
            speaker = "Aurelia",
            speakerRole = "Sky Maiden",
            speakerElement = ElementType.CRYO,
            text = "You traveled swiftly from Green Valley. The Frost Kingdom's crystal records contradict the archives of the southern realms. Shatter the Glacier Sentinel to claim our true chronicle.",
            choices = listOf(
                DialogueChoice("We'll break the seal right away.", null, flagToSet = "met_aurelia", questTrigger = "talk_aurelia_intro"),
                DialogueChoice("Tell me about Nyx, the Script Dragon.", "aurelia_dragon", questTrigger = "talk_aurelia_intro")
            )
        ),
        "aurelia_dragon" to DialogueNode(
            id = "aurelia_dragon",
            speaker = "Aurelia",
            speakerRole = "Sky Maiden",
            speakerElement = ElementType.SOLAR,
            text = "Nyx sleeps above the storm on the floating islands. Only by carrying the memory of all five broken histories can mortals stand before it—and choose a future without a fate.",
            choices = listOf(
                DialogueChoice("We will be ready.", null)
            )
        ),
        "aurelia_sky" to DialogueNode(
            id = "aurelia_sky",
            speaker = "Aurelia",
            speakerRole = "Citadel Warden",
            speakerElement = ElementType.SOLAR,
            text = "This is the summit of ASTRAVA. Nyx circles the glowing obelisk just north of these pillars. Watch for the crimson telegraph ring and break its charge together!",
            choices = listOf(
                DialogueChoice("Forward to the final battle!", null)
            )
        )
    )
}
