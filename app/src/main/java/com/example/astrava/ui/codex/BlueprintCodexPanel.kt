package com.example.astrava.ui.codex

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.astrava.data.blueprint.BlueprintCodexData
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaAmber
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.AstravaViolet

private enum class CodexTab(
    val label: String,
    val accent: Color,
    val testTag: String
) {
    ROLES("Roles (5)", AstravaGold, "codex_tab_roles"),
    ARCS("Arcs (7)", AstravaViolet, "codex_tab_arcs"),
    TIMELINE("Timeline", AstravaCyan, "codex_tab_timeline"),
    LILY("Lily", AstravaEmerald, "codex_tab_lily"),
    SCRIPT("Script", AstravaAmber, "codex_tab_script"),
    WEAPONS("Weapons", AstravaGold, "codex_tab_weapons")
}

@Composable
fun BlueprintCodexPanel(
    worldFlags: Set<String> = emptySet(),
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(CodexTab.ROLES) }

    val entries = remember(selectedTab, worldFlags) {
        when (selectedTab) {
            CodexTab.ROLES -> BlueprintCodexData.STORY_ROLES
            CodexTab.ARCS -> BlueprintCodexData.NARRATIVE_ARCS
            CodexTab.TIMELINE -> BlueprintCodexData.TIMELINE_EPOCHS
            CodexTab.LILY -> BlueprintCodexData.lilyEntries(worldFlags)
            CodexTab.SCRIPT -> BlueprintCodexData.THE_SCRIPT_ENTRIES
            CodexTab.WEAPONS -> BlueprintCodexData.WEAPON_STRUCTURE
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = selectedTab.accent,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Master Blueprint Codex",
                subtitle = "Your World. Your Story. Your Rules. · Design Pack v1.0 Canon",
                onClose = onClose,
                accent = AstravaGold
            )

            // Horizontally scrollable tab bar with 48.dp touch targets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CodexTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) tab.accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(
                            width = if (isSelected) 1.3.dp else 0.8.dp,
                            color = if (isSelected) tab.accent else AstravaPanelBorder
                        )
                    ) {
                        TextButton(
                            onClick = { selectedTab = tab },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (isSelected) tab.accent else AstravaTextMuted
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(tab.testTag)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge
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
                entries.forEach { slot ->
                    val isActive = slot.status == "Active System"
                    val statusColor = if (isActive) AstravaEmerald else AstravaAmber
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(
                            1.dp,
                            if (isActive) AstravaEmerald.copy(alpha = 0.55f) else AstravaPanelBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoTag(label = slot.indexLabel, color = selectedTab.accent)
                                InfoTag(
                                    label = slot.status,
                                    color = if (slot.isSpoilerLocked) AstravaAmber else statusColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (slot.isSpoilerLocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Spoiler sealed",
                                        tint = AstravaAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = slot.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (slot.isSpoilerLocked) AstravaAmber else AstravaTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = slot.content,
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
