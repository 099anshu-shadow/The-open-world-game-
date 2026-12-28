package com.example.astrava.data.blueprint

/**
 * Canonical ASTRAVA Codex derived strictly from the uploaded Game Design Pack v1.0.
 *
 * SPOILER GUARD: Lily's true ancient identity is strictly progressive and unlocks only
 * after late-game completion flags (`arc_6_complete` / `defeated_sky_boss`).
 */
object BlueprintCodexData {
    data class BlueprintSlot(
        val id: String,
        val indexLabel: String,
        val title: String,
        val status: String = "Canonical",
        val content: String,
        val isSpoilerLocked: Boolean = false
    )

    val STORY_ROLES: List<BlueprintSlot> = listOf(
        BlueprintSlot(
            id = "role_wanderer",
            indexLabel = "ROLE 01",
            title = "Wanderer",
            content = "Walks freely across the five regions without binding allegiance, uncovering forgotten paths and living memories."
        ),
        BlueprintSlot(
            id = "role_guardian",
            indexLabel = "ROLE 02",
            title = "Guardian",
            content = "Stands between the fracturing crowns and ordinary folk, shielding settlements from Script anomalies and Rift threats."
        ),
        BlueprintSlot(
            id = "role_seeker",
            indexLabel = "ROLE 03",
            title = "Seeker",
            content = "Studies buried ruins, broken histories, and the 2,000-year record to uncover what was erased during the Alteration."
        ),
        BlueprintSlot(
            id = "role_spellbound",
            indexLabel = "ROLE 04",
            title = "Spellbound",
            content = "Resonates directly with elemental currents and runes inscribed along ancient mechanisms and towering obelisks."
        ),
        BlueprintSlot(
            id = "role_pathfinder",
            indexLabel = "ROLE 05",
            title = "Pathfinder",
            content = "Bridges distant kingdoms through runes, trade routes, and sky spans—choosing the road forward when fate offers none."
        )
    )

    val NARRATIVE_ARCS: List<BlueprintSlot> = listOf(
        BlueprintSlot(
            id = "arc_1",
            indexLabel = "ARC 01",
            title = "The Forgotten Awakening",
            status = "Active Arc",
            content = "Begins in Green Valley where Kael and Sera meet Lily and confront the first stirrings of THE SCRIPT beyond the river ruins."
        ),
        BlueprintSlot(
            id = "arc_2",
            indexLabel = "ARC 02",
            title = "Five Broken Histories",
            status = "Active Arc",
            content = "Across Frost Kingdom and its pale spires, records disagree on what happened—revealing that each realm remembers a different past."
        ),
        BlueprintSlot(
            id = "arc_3",
            indexLabel = "ARC 03",
            title = "People Who Remember",
            status = "Active Arc",
            content = "In the Desert Realm's sandstone cities, elders and travelers share oral traditions passed across ordinary mortal generations."
        ),
        BlueprintSlot(
            id = "arc_4",
            indexLabel = "ARC 04",
            title = "War of Five Crowns",
            status = "Active Arc",
            content = "Deep in the Shadow Forest, echoes of a fractured conflict resurface as the Void Titan guards relics of a divided world."
        ),
        BlueprintSlot(
            id = "arc_5",
            indexLabel = "ARC 05",
            title = "City That Never Existed",
            status = "Active Arc",
            content = "Conflicting maps point to an erased metropolis missing from every official chronicle—proof someone altered memory itself."
        ),
        BlueprintSlot(
            id = "arc_6",
            indexLabel = "ARC 06",
            title = "Truth Behind the Script",
            status = "Late Arc",
            content = "Ascending the floating islands of the Sky Kingdom uncovers how THE SCRIPT shaped history—and why ordinary lives still matter."
        ),
        BlueprintSlot(
            id = "arc_7",
            indexLabel = "ARC 07",
            title = "Choice Without a Fate",
            status = "Finale",
            content = "Standing against Nyx, the Script Dragon, leads to multiple endings shaped by the bonds, memories, and choices made across the realms."
        )
    )

    val TIMELINE_EPOCHS: List<BlueprintSlot> = listOf(
        BlueprintSlot(
            id = "tl_0",
            indexLabel = "YEAR 0",
            title = "Dawn of the Recorded Era",
            content = "The five realms begin keeping separate chronicles after a catastrophe wiped earlier records into myth."
        ),
        BlueprintSlot(
            id = "tl_500",
            indexLabel = "YEAR 500",
            title = "Generations of Iron & Stone",
            content = "Ordinary townsfolk age, marry, build villages, and pass craft traditions down through mortal generations."
        ),
        BlueprintSlot(
            id = "tl_1000",
            indexLabel = "YEAR 1000",
            title = "The Fracturing of Archives",
            content = "Stone tablets and temple histories across Frost, Desert, and Valley begin contradicting one another."
        ),
        BlueprintSlot(
            id = "tl_1500",
            indexLabel = "YEAR 1500",
            title = "Echoes of the Missing City",
            content = "Cartographers report ruins older than every kingdom—mechanisms built by hands nobody remembers naming."
        ),
        BlueprintSlot(
            id = "tl_2000",
            indexLabel = "YEAR 2000",
            title = "Present Day — Convergence",
            status = "Current Era",
            content = "Kael, Sera, and Lily step onto the Green Valley road as THE SCRIPT stirs awake across all five realms."
        )
    )

    fun lilyEntries(flags: Set<String>): List<BlueprintSlot> {
        val midMemory = "arc_3_complete" in flags || "defeated_desert_boss" in flags || "defeated_shadow_boss" in flags
        val lateReveal = "defeated_sky_boss" in flags || "arc_7_complete" in flags

        return listOf(
            BlueprintSlot(
                id = "lily_origin",
                indexLabel = "MEMORY 01",
                title = "Awakened in Silence",
                status = "Known",
                content = "Lily woke inside an ancient abandoned mechanism with no memory of who she was. Warm, observant, and protective, she travels alongside Kael and Sera carrying a golden lantern."
            ),
            BlueprintSlot(
                id = "lily_echoes",
                indexLabel = "MEMORY 02",
                title = "Echoes Returning",
                status = if (midMemory || lateReveal) "Unlocked" else "Sealed",
                content = if (midMemory || lateReveal) {
                    "Certain melodies, ruins, and weathered constellations stir flashes of recognition inside Lily—glimpses of eras long before the 2,000-year record began."
                } else {
                    "Progress deeper through the narrative arcs to uncover Lily's returning memories."
                },
                isSpoilerLocked = !(midMemory || lateReveal)
            ),
            BlueprintSlot(
                id = "lily_truth",
                indexLabel = "MEMORY 03",
                title = "Beyond the Great Alteration",
                status = if (lateReveal) "Revealed" else "Endgame Spoiler Sealed",
                content = if (lateReveal) {
                    "Lily is roughly ten million years old and immortal. Her memories vanished after The Great Alteration, leaving her sealed within the ancient mechanism until this era finally awakened her."
                } else {
                    "Sealed until the final chapter above the Sky Kingdom. No premature spoilers are shown here."
                },
                isSpoilerLocked = !lateReveal
            )
        )
    }

    val THE_SCRIPT_ENTRIES: List<BlueprintSlot> = listOf(
        BlueprintSlot(
            id = "script_tagline",
            indexLabel = "IDENTITY",
            title = "Your World. Your Story. Your Rules.",
            status = "Official Canon",
            content = "Every save slot permanently locks your chosen initial mode—Story Mode or Normal Life. Mode switching after creation is disabled to preserve each journey's identity."
        ),
        BlueprintSlot(
            id = "script_longevity",
            indexLabel = "WORLD RULE",
            title = "Longevity & Multiple Endings",
            status = "Canonical",
            content = "Ordinary NPCs live, age, and leave legacies across generations while immortal echoes endure. Major story arcs allow non-linear exploration and culminate in multiple endings."
        ),
        BlueprintSlot(
            id = "script_professions",
            indexLabel = "NORMAL LIFE",
            title = "8 Canonical Professions",
            status = "Active System",
            content = "Blacksmith · Farmer · Merchant · Fisherman · Explorer · Hunter · Treasure Hunter · Adventurer."
        )
    )

    val WEAPON_STRUCTURE: List<BlueprintSlot> = listOf(
        BlueprintSlot(
            id = "wpn_dual_slots",
            indexLabel = "LOADOUT",
            title = "Signature Weapon + Special Second Weapon",
            status = "Active System",
            content = "Each hero equips both a primary Signature Weapon and a Special Second Weapon slot—combining base ATK, elemental affinity, and rarity star scaling."
        ),
        BlueprintSlot(
            id = "wpn_kael",
            indexLabel = "KAEL",
            title = "Dual Blades & Special Arms",
            status = "Active System",
            content = "Signature: Azure Horizon Blades (3★) · Glacier Twinblades (4★) · Tempest Edge (5★). Special Slot: Chrono Fang (4★) · Scriptglass Charm (5★)."
        ),
        BlueprintSlot(
            id = "wpn_sera",
            indexLabel = "SERA",
            title = "Recurve Bow & Special Arms",
            status = "Active System",
            content = "Signature: Nightweave Recurve (3★) · Eclipse Longbow (4★) · Dawnbreaker Bow (5★). Special Slot: Astral Quiver (4★) · Scriptglass Charm (5★)."
        ),
        BlueprintSlot(
            id = "wpn_rating",
            indexLabel = "QUEST RANK",
            title = "Static Authored 1★–5★ Difficulty",
            status = "Active System",
            content = "Every quest carries an authored 1★–5★ difficulty and scope rating visible before acceptance—reflecting narrative stakes and regional threat level."
        )
    )
}
