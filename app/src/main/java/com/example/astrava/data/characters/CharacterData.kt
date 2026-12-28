package com.example.astrava.data.characters

import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.HeroDef

object CharacterData {
    val KAEL = HeroDef(
        id = "kael",
        name = "Kael",
        title = "Astral Twinblade",
        weaponName = "Azure Horizon Blades",
        element = ElementType.HYDRO,
        secondaryElement = ElementType.ANEMO,
        baseHp = 320,
        baseAtk = 34,
        baseDef = 18,
        isRanged = false,
        skill1Name = "Tidebreaker Arc",
        skill1Element = ElementType.HYDRO,
        skill1Cooldown = 4.5f,
        skill1Desc = "Sweeping dual-blade hydro slash wave that cleaves enemies ahead and marks them Wet.",
        skill2Name = "Aegis Dome",
        skill2Element = ElementType.CRYO,
        skill2Cooldown = 9.0f,
        skill2Desc = "Raises a crystalline frost barrier that absorbs hits and chills nearby foes.",
        ultName = "Astral Convergence",
        ultDesc = "Calls forth rotating elemental rings and a surging hydro-anemo cyclone around Kael.",
        primaryColor = Triple(0.16f, 0.28f, 0.58f),
        accentColor = Triple(0.36f, 0.88f, 1.00f),
        hairColor = Triple(0.08f, 0.10f, 0.16f),
        lore = "A nimble dual-blade wanderer sworn to break the chain binding THE SCRIPT. Combines swift blue wave slashes with protective frost barriers."
    )

    val SERA = HeroDef(
        id = "sera",
        name = "Sera",
        title = "Violet Bowmaster",
        weaponName = "Nightweave Recurve",
        element = ElementType.VOID,
        secondaryElement = ElementType.ELECTRO,
        baseHp = 265,
        baseAtk = 42,
        baseDef = 14,
        isRanged = true,
        skill1Name = "Void Piercer",
        skill1Element = ElementType.VOID,
        skill1Cooldown = 4.0f,
        skill1Desc = "Fires a blazing violet-shadow arrow beam that pierces enemies at range.",
        skill2Name = "Solar Pillar",
        skill2Element = ElementType.SOLAR,
        skill2Cooldown = 8.5f,
        skill2Desc = "Calls a radiant golden column down on your target, shattering void shields.",
        ultName = "Script Unbound",
        ultDesc = "Summons a celestial violet star sigil that blasts all nearby foes with chained lightning and void energy.",
        primaryColor = Triple(0.28f, 0.14f, 0.44f),
        accentColor = Triple(0.75f, 0.35f, 1.00f),
        hairColor = Triple(0.22f, 0.12f, 0.38f),
        lore = "A sharp-eyed archer attuned to the violet runes of THE SCRIPT. Excels at piercing beam volleys and detonating elemental reactions from afar."
    )

    val ALL_HEROES: List<HeroDef> = listOf(KAEL, SERA)

    fun byId(id: String): HeroDef = ALL_HEROES.firstOrNull { it.id == id } ?: KAEL
}
