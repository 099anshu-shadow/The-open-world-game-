package com.example.astrava.ui.hud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.LockedMode
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextPrimary

/**
 * Landscape Pause overlay that freezes simulation via OverlayType.PAUSE and exposes
 * Resume, Save Progress, Settings, and Return to Main Menu.
 */
@Composable
fun PauseOverlay(
    uiState: GameUiState,
    onResume: () -> Unit,
    onSave: () -> Unit,
    onSettings: () -> Unit,
    onMainMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeLabel = when (uiState.lockedPrimaryMode) {
        LockedMode.STORY -> "STORY MODE"
        LockedMode.NORMAL_LIFE -> "NORMAL LIFE"
        LockedMode.NONE -> "ADVENTURE"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.68f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = AstravaGold.copy(alpha = 0.72f),
            modifier = Modifier
                .widthIn(min = 320.dp, max = 420.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .testTag("pause_overlay")
        ) {
            AstravaModalHeader(
                title = "Paused",
                subtitle = "${uiState.currentRegion.displayName} · ${uiState.timeLabel}",
                onClose = onResume,
                accent = AstravaGold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoTag(
                    label = modeLabel,
                    color = if (uiState.lockedPrimaryMode == LockedMode.NORMAL_LIFE) AstravaGold else AstravaCyan
                )
                InfoTag(
                    label = "${uiState.gold}g",
                    color = AstravaGold
                )
                InfoTag(
                    label = "Shards ${uiState.collectedShardCount}/${uiState.totalShardCount}",
                    color = AstravaCyan
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onResume,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AstravaGold,
                    contentColor = AstravaObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_resume_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESUME", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSave,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AstravaCyan.copy(alpha = 0.72f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AstravaCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pause_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SAVE", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onSettings,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AstravaPanelBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AstravaTextPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pause_settings_button")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SETTINGS", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onMainMenu,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AstravaGold.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AstravaGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_menu_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("MAIN MENU", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
