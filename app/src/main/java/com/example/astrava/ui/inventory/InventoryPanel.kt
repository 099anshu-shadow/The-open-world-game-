package com.example.astrava.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.ItemCategory
import com.example.astrava.data.models.WeaponSlot
import com.example.astrava.data.story.StoryData
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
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
fun InventoryPanel(
    uiState: GameUiState,
    onUseItem: (String) -> Unit,
    onEquipItem: (heroId: String, itemId: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }

    val entries = remember(uiState.inventory, selectedCategory) {
        uiState.inventory.entries
            .filter { it.value > 0 }
            .mapNotNull { (id, qty) -> StoryData.itemById(id)?.let { it to qty } }
            .filter { selectedCategory == null || it.first.category == selectedCategory }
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
            borderColor = AstravaGold,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Satchel & Relics",
                subtitle = "${uiState.gold} Gold · ${uiState.collectedShardCount}/${uiState.totalShardCount} World Shards",
                onClose = onClose
            )

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill("All", selectedCategory == null) { selectedCategory = null }
                ItemCategory.entries.forEach { cat ->
                    FilterPill(cat.label, selectedCategory == cat) { selectedCategory = cat }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (entries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = AstravaTextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No items in this category yet.", style = MaterialTheme.typography.bodyMedium, color = AstravaTextMuted)
                    Text("Explore regions, defeat bosses, or craft at Hearth Camp.", style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entries.forEach { (item, qty) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, AstravaPanelBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ElementalEmblem(item.element ?: ElementType.SOLAR, size = 32.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.name}  ×$qty", style = MaterialTheme.typography.titleMedium, color = AstravaTextPrimary)
                                    if (item.category == ItemCategory.WEAPON || item.category == ItemCategory.ARMOR) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "★".repeat(item.rarityStars.coerceIn(1, 5)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AstravaGold
                                            )
                                            if (item.category == ItemCategory.WEAPON) {
                                                InfoTag(
                                                    label = if (item.weaponSlot == WeaponSlot.SPECIAL) "Special 2nd" else "Signature",
                                                    color = if (item.weaponSlot == WeaponSlot.SPECIAL) AstravaViolet else AstravaCyan
                                                )
                                            }
                                            val targetHero = uiState.heroes.firstOrNull { it.id == (item.heroRestrict ?: uiState.activeHeroId) }
                                            val currentId = when {
                                                item.category == ItemCategory.ARMOR -> targetHero?.armorItemId
                                                item.weaponSlot == WeaponSlot.SPECIAL -> targetHero?.specialWeaponItemId
                                                else -> targetHero?.weaponItemId
                                            }
                                            val currentItem = currentId?.let { StoryData.itemById(it) }
                                            val deltaAtk = item.atkBonus - (currentItem?.atkBonus ?: 0)
                                            val deltaDef = item.defBonus - (currentItem?.defBonus ?: 0)
                                            val deltaLabel = when {
                                                item.category == ItemCategory.WEAPON && deltaAtk != 0 ->
                                                    if (deltaAtk > 0) "+$deltaAtk ATK" else "$deltaAtk ATK"
                                                item.category == ItemCategory.ARMOR && deltaDef != 0 ->
                                                    if (deltaDef > 0) "+$deltaDef DEF" else "$deltaDef DEF"
                                                else -> null
                                            }
                                            if (deltaLabel != null) {
                                                val isPos = !deltaLabel.startsWith("-")
                                                Text(
                                                    text = deltaLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isPos) AstravaEmerald else AstravaCrimson
                                                )
                                            }
                                        }
                                    }
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                when (item.category) {
                                    ItemCategory.CONSUMABLE -> Button(
                                        onClick = { onUseItem(item.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AstravaGold, contentColor = AstravaObsidian),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("USE", style = MaterialTheme.typography.labelSmall)
                                    }
                                    ItemCategory.WEAPON, ItemCategory.ARMOR -> Button(
                                        onClick = { onEquipItem(item.heroRestrict ?: uiState.activeHeroId, item.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AstravaCyan, contentColor = AstravaObsidian),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("EQUIP", style = MaterialTheme.typography.labelSmall)
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) AstravaGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (active) AstravaGold else AstravaPanelBorder),
        modifier = Modifier
            .height(48.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) AstravaGold else AstravaTextMuted
            )
        }
    }
}
