package com.example.astrava.ui.camp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.story.StoryData
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.AstravaStatBar
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaAmber
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

@Composable
fun NormalLifePanel(
    uiState: GameUiState,
    onRest: () -> Unit,
    onUpgradeCamp: () -> Unit,
    onCraft: (String) -> Unit,
    onProfessionAction: (ProfessionType) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val upgradeCost = 100 + uiState.campLevel * 90
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 8 Professions, 1 = Crafting & Forge

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = AstravaAmber,
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Hearth Camp · Normal Life",
                subtitle = "Tier ${uiState.campLevel} Sanctuary · ${uiState.gold}g · Locked Mode",
                onClose = onClose,
                accent = AstravaAmber
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onRest,
                    colors = ButtonDefaults.buttonColors(containerColor = AstravaEmerald, contentColor = AstravaObsidian),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camp_rest_button")
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("REST & HEAL", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onUpgradeCamp,
                    border = BorderStroke(1.dp, AstravaGold),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camp_upgrade_button")
                ) {
                    Icon(Icons.Rounded.Upgrade, contentDescription = null, tint = AstravaGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("UPGRADE (${upgradeCost}g)", style = MaterialTheme.typography.labelSmall, color = AstravaGold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2-Tab Switcher: 8 Professions | Crafting & Forge
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf("8 Professions" to "camp_tab_professions", "Crafting & Forge" to "camp_tab_crafting")
                tabs.forEachIndexed { idx, (label, tag) ->
                    val isSelected = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AstravaAmber.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(if (isSelected) 1.3.dp else 0.8.dp, if (isSelected) AstravaAmber else AstravaPanelBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        TextButton(
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(tag)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) AstravaAmber else AstravaTextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTab == 0) {
                    val profMap = uiState.professions.associateBy { it.type }
                    ProfessionType.entries.forEach { type ->
                        val prof = profMap[type]
                        val level = prof?.level ?: 1
                        val xp = prof?.xp ?: 0
                        val xpToNext = prof?.xpToNext ?: 100
                        val actions = prof?.actionsCompleted ?: 0
                        val accent = Color(type.accentHex)
                        val yieldName = StoryData.itemById(type.gatherItemId)?.name ?: type.gatherItemId

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = type.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AstravaTextPrimary
                                        )
                                        InfoTag(label = "Lv.$level", color = accent)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${type.stationDesc} · +${type.gatherItemQty} $yieldName · $actions done",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AstravaTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    AstravaStatBar(
                                        value = xp.toFloat(),
                                        maxValue = xpToNext.toFloat(),
                                        color = accent,
                                        height = 5.dp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "XP $xp / $xpToNext",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AstravaTextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = { onProfessionAction(type) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = AstravaObsidian
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profession_action_${type.id}")
                                ) {
                                    Text(type.verb, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                } else {
                    StoryData.RECIPES.forEach { recipe ->
                        val out = StoryData.itemById(recipe.outputItemId) ?: return@forEach
                        val canCraft = recipe.ingredients.all { (id, qty) -> (uiState.inventory[id] ?: 0) >= qty }
                        val ingText = recipe.ingredients.entries.joinToString(" · ") { (id, qty) ->
                            val name = StoryData.itemById(id)?.name ?: id
                            val have = uiState.inventory[id] ?: 0
                            "$name $have/$qty"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, if (canCraft) AstravaGold.copy(alpha = 0.7f) else AstravaPanelBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${recipe.outputQty}× ${out.name}", style = MaterialTheme.typography.titleMedium, color = AstravaTextPrimary)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        InfoTag(recipe.profession.displayName, Color(recipe.profession.accentHex))
                                        InfoTag("+${recipe.xpGain} XP", AstravaCyan)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(out.description, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(ingText, style = MaterialTheme.typography.labelSmall, color = if (canCraft) AstravaEmerald else AstravaTextMuted)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onCraft(recipe.id) },
                                    enabled = canCraft,
                                    colors = ButtonDefaults.buttonColors(containerColor = AstravaGold, contentColor = AstravaObsidian),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("craft_recipe_${recipe.id}")
                                ) {
                                    Text("CRAFT", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
