package com.example.astrava.ui.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.GameMode
import com.example.astrava.data.models.GraphicsQuality
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

@Composable
fun SettingsPanel(
    uiState: GameUiState,
    onUpdateQuality: (GraphicsQuality) -> Unit,
    onUpdateSensitivity: (Float) -> Unit,
    onUpdateVolume: (Float) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleBgm: (Boolean) -> Unit,
    onToggleDamageNumbers: (Boolean) -> Unit,
    onToggleInvertY: (Boolean) -> Unit = {},
    onToggleReducedShake: (Boolean) -> Unit = {},
    onToggleReducedVfx: (Boolean) -> Unit = {},
    onTogglePerfOverlay: (Boolean) -> Unit = {},
    onManualSave: () -> Unit,
    onReturnToMenu: () -> Unit,
    onResetSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = AstravaCyan,
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Settings & Save",
                subtitle = "Performance, audio, controls & offline Room save",
                onClose = onClose,
                accent = AstravaCyan
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Graphics Quality", style = MaterialTheme.typography.labelLarge, color = AstravaGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    GraphicsQuality.entries.forEach { q ->
                        val active = uiState.graphicsQuality == q
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) AstravaGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, if (active) AstravaGold else AstravaPanelBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdateQuality(q) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${q.label} (${q.targetFps})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) AstravaGold else AstravaTextMuted
                                )
                            }
                        }
                    }
                }

                Column {
                    Text("Camera Sensitivity (${String.format("%.1f", uiState.cameraSensitivity)}×)", style = MaterialTheme.typography.labelLarge, color = AstravaTextPrimary)
                    Slider(
                        value = uiState.cameraSensitivity,
                        onValueChange = onUpdateSensitivity,
                        valueRange = 0.4f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = AstravaGold, activeTrackColor = AstravaCyan)
                    )
                }

                Column {
                    Text("Master Audio Volume (${(uiState.masterVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge, color = AstravaTextPrimary)
                    Slider(
                        value = uiState.masterVolume,
                        onValueChange = onUpdateVolume,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = AstravaGold, activeTrackColor = AstravaGold)
                    )
                }

                SettingSwitchRow("Combat & UI Sound Effects", uiState.sfxEnabled, onToggleSfx)
                SettingSwitchRow("Ambient Region Music", uiState.bgmEnabled, onToggleBgm)
                SettingSwitchRow("Invert Camera Y Axis", uiState.invertCameraY, onToggleInvertY)
                SettingSwitchRow("Floating Damage Numbers", uiState.showDamageNumbers, onToggleDamageNumbers)
                SettingSwitchRow("Reduced Camera Shake", uiState.reducedCameraShake, onToggleReducedShake)
                SettingSwitchRow("Reduced VFX Intensity", uiState.reducedVfxIntensity, onToggleReducedVfx)
                SettingSwitchRow("Show Performance Overlay", uiState.showPerfOverlay, onTogglePerfOverlay)

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.mode != GameMode.MAIN_MENU) {
                    Button(
                        onClick = onManualSave,
                        colors = ButtonDefaults.buttonColors(containerColor = AstravaGold, contentColor = AstravaObsidian),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("SAVE PROGRESS NOW", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onReturnToMenu,
                        border = BorderStroke(1.dp, AstravaPanelBorder),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("RETURN TO TITLE", style = MaterialTheme.typography.labelLarge, color = AstravaTextPrimary)
                    }
                }

                OutlinedButton(
                    onClick = { confirmReset = true },
                    border = BorderStroke(1.dp, AstravaCrimson.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("RESET OFFLINE SAVE", style = MaterialTheme.typography.labelLarge, color = AstravaCrimson)
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Save Data?") },
            text = { Text("This clears your local heroes, quests, camp upgrades, and inventory permanently.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetSave()
                    onClose()
                }) { Text("RESET", color = AstravaCrimson) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AstravaTextPrimary)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
