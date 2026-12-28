package com.example.astrava.ui.character

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.astrava.data.characters.CharacterData
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.ItemCategory
import com.example.astrava.data.models.WeaponSlot
import com.example.astrava.data.story.StoryData
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.AstravaStatBar
import com.example.astrava.ui.components.ElementalEmblem
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.AstravaViolet

@Composable
fun CharacterPanel(
    uiState: GameUiState,
    onEquip: (heroId: String, itemId: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHeroId by remember(uiState.activeHeroId) { mutableStateOf(uiState.activeHeroId) }
    val heroUi = uiState.heroes.firstOrNull { it.id == selectedHeroId } ?: uiState.activeHero
    val heroDef = CharacterData.byId(selectedHeroId)

    val ownedGear = remember(uiState.inventory, selectedHeroId) {
        uiState.inventory.entries
            .filter { it.value > 0 }
            .mapNotNull { StoryData.itemById(it.key) }
            .filter {
                (it.category == ItemCategory.WEAPON || it.category == ItemCategory.ARMOR) &&
                    (it.heroRestrict == null || it.heroRestrict == selectedHeroId)
            }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = Color(heroDef.element.colorHex),
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Party & Equipment",
                subtitle = "Kael, Sera & traveling companion Lily",
                onClose = onClose,
                accent = AstravaGold
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero selector tabs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    uiState.heroes.forEach { h ->
                        val selected = h.id == selectedHeroId
                        val accent = Color(h.element.colorHex)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else AstravaPanelBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { selectedHeroId = h.id }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ElementalEmblem(h.element, size = 28.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(h.name, style = MaterialTheme.typography.labelLarge, color = AstravaTextPrimary)
                                    Text("Lv.${h.level} · ${h.title}", style = MaterialTheme.typography.labelSmall, color = AstravaTextMuted)
                                }
                            }
                        }
                    }
                }

                // Active hero card
                if (heroUi != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, AstravaPanelBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(heroDef.lore, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                StatPill("HP", "${heroUi.maxHp}", AstravaEmerald, Modifier.weight(1f))
                                StatPill("ATK", "${heroUi.atk}", AstravaGold, Modifier.weight(1f))
                                StatPill("DEF", "${heroUi.def}", AstravaCyan, Modifier.weight(1f))
                                StatPill("ULT", "${heroUi.energy.toInt()}%", AstravaViolet, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "XP Progress: ${heroUi.xp} / ${heroUi.xpToNext}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AstravaTextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            AstravaStatBar(heroUi.xp.toFloat(), heroUi.xpToNext.toFloat(), AstravaGold, height = 6.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Skills", style = MaterialTheme.typography.labelLarge, color = AstravaGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• ${heroDef.skill1Name}: ${heroDef.skill1Desc}", style = MaterialTheme.typography.bodySmall, color = AstravaTextPrimary)
                            Text("• ${heroDef.skill2Name}: ${heroDef.skill2Desc}", style = MaterialTheme.typography.bodySmall, color = AstravaTextPrimary)
                            Text("• ${heroDef.ultName}: ${heroDef.ultDesc}", style = MaterialTheme.typography.bodySmall, color = Color(heroDef.secondaryElement.colorHex))
                        }
                    }

                    // Dual Weapon Loadout + Armor Card
                    val sigEquipped = heroUi.weaponItemId?.let { StoryData.itemById(it) }
                    val specEquipped = heroUi.specialWeaponItemId?.let { StoryData.itemById(it) }
                    val armEquipped = heroUi.armorItemId?.let { StoryData.itemById(it) }
                    Text("Equipped Loadout (Dual Weapons + Armor)", style = MaterialTheme.typography.labelLarge, color = AstravaGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        LoadoutSlotCard("Signature", sigEquipped?.name ?: "Starter Arm", AstravaCyan, Modifier.weight(1f))
                        LoadoutSlotCard("Special 2nd", specEquipped?.name ?: "Empty Slot", AstravaViolet, Modifier.weight(1f))
                        LoadoutSlotCard("Armor", armEquipped?.name ?: "Traveler Coat", AstravaEmerald, Modifier.weight(1f))
                    }

                    // Available gear with star rarity & stat deltas
                    Text("Available Gear (Tap to Equip)", style = MaterialTheme.typography.labelLarge, color = AstravaGold)
                    if (ownedGear.isEmpty()) {
                        Text(
                            text = "No crafted weapons or armor yet. Defeat bosses or forge upgrades!",
                            style = MaterialTheme.typography.bodySmall,
                            color = AstravaTextMuted
                        )
                    } else {
                        ownedGear.forEach { gear ->
                            val isEquipped = heroUi.weaponItemId == gear.id ||
                                heroUi.specialWeaponItemId == gear.id ||
                                heroUi.armorItemId == gear.id
                            val currentForSlot = when {
                                gear.category == ItemCategory.ARMOR -> armEquipped
                                gear.weaponSlot == WeaponSlot.SPECIAL -> specEquipped
                                else -> sigEquipped
                            }
                            val deltaAtk = gear.atkBonus - (currentForSlot?.atkBonus ?: 0)
                            val deltaDef = gear.defBonus - (currentForSlot?.defBonus ?: 0)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isEquipped) AstravaGold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
                                border = BorderStroke(1.dp, if (isEquipped) AstravaGold else AstravaPanelBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onEquip(heroUi.id, gear.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(gear.name, style = MaterialTheme.typography.titleMedium, color = AstravaTextPrimary)
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "★".repeat(gear.rarityStars.coerceIn(1, 5)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AstravaGold
                                            )
                                            if (gear.category == ItemCategory.WEAPON) {
                                                InfoTag(
                                                    label = if (gear.weaponSlot == WeaponSlot.SPECIAL) "Special 2nd" else "Signature",
                                                    color = if (gear.weaponSlot == WeaponSlot.SPECIAL) AstravaViolet else AstravaCyan
                                                )
                                            }
                                            gear.weaponClass?.let { cls ->
                                                InfoTag(label = cls, color = AstravaGold)
                                            }
                                            if (!isEquipped) {
                                                val diffText = when {
                                                    gear.category == ItemCategory.WEAPON && deltaAtk != 0 ->
                                                        if (deltaAtk > 0) "+$deltaAtk ATK" else "$deltaAtk ATK"
                                                    gear.category == ItemCategory.ARMOR && deltaDef != 0 ->
                                                        if (deltaDef > 0) "+$deltaDef DEF" else "$deltaDef DEF"
                                                    else -> null
                                                }
                                                if (diffText != null) {
                                                    Text(
                                                        text = diffText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (!diffText.startsWith("-")) AstravaEmerald else AstravaCrimson
                                                    )
                                                }
                                            }
                                        }
                                        Text(gear.description, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    InfoTag(
                                        label = if (isEquipped) "Equipped" else "Equip",
                                        color = if (isEquipped) AstravaGold else AstravaCyan
                                    )
                                }
                            }
                        }
                    }
                }

                // Companion card: Lily
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstravaEmerald.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, AstravaEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ElementalEmblem(ElementType.ANEMO, size = 32.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Lily · Traveling Guide", style = MaterialTheme.typography.labelLarge, color = AstravaEmerald)
                            Text(
                                text = "Follows you across every region and casts a soothing healing pulse whenever your active hero drops below 65% HP.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AstravaTextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = AstravaTextMuted)
    }
}

@Composable
private fun LoadoutSlotCard(slotLabel: String, itemName: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Text(slotLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(modifier = Modifier.height(2.dp))
            Text(itemName, style = MaterialTheme.typography.bodySmall, color = AstravaTextPrimary, maxLines = 1)
        }
    }
}
