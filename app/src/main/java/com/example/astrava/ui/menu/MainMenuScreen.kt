package com.example.astrava.ui.menu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cabin
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.data.models.LockedMode
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaStarLogo
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaAmber
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.AstravaViolet

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    onContinue: () -> Unit,
    onStartWithLockedMode: (LockedMode) -> Unit,
    onNormalLifeCamp: () -> Unit,
    onOpenCodex: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingModeLock by remember { mutableStateOf<LockedMode?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        AstravaObsidian.copy(alpha = 0.72f),
                        AstravaObsidian.copy(alpha = 0.30f),
                        Color.Transparent
                    )
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AstravaObsidian.copy(alpha = 0.35f),
                        Color.Transparent,
                        AstravaObsidian.copy(alpha = 0.65f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        val isWideLandscape = maxWidth >= 560.dp

        // Top utility strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoTag(label = "5 Realms · Full 3D", color = AstravaCyan)
                if (uiState.hasSavedGame && uiState.lockedPrimaryMode != LockedMode.NONE) {
                    InfoTag(
                        label = "${uiState.lockedPrimaryMode.label} (Locked)",
                        color = AstravaGold
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenCodex,
                    modifier = Modifier.testTag("menu_codex_button")
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AstravaPanelBg,
                        border = BorderStroke(1.dp, AstravaPanelBorder)
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = "Master Blueprint Codex",
                                tint = AstravaCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("menu_settings_button")
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AstravaPanelBg,
                        border = BorderStroke(1.dp, AstravaPanelBorder)
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = AstravaGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Landscape lower-left anchor keeping right 2/3 clear for live 3D bridge/obelisk/celestial arch
        Column(
            modifier = Modifier
                .align(if (isWideLandscape) Alignment.BottomStart else Alignment.BottomCenter)
                .widthIn(max = if (isWideLandscape) 330.dp else 400.dp)
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = if (isWideLandscape) Alignment.Start else Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AstravaStarLogo(size = if (isWideLandscape) 46.dp else 56.dp)
                Column {
                    Text(
                        text = "ASTRAVA",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (isWideLandscape) 40.sp else 44.sp,
                            letterSpacing = 5.sp
                        ),
                        color = AstravaGold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your World. Your Story. Your Rules.",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                color = AstravaTextPrimary.copy(alpha = 0.94f),
                textAlign = if (isWideLandscape) TextAlign.Start else TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Kael · Sera · Lily · 8 Professions",
                style = MaterialTheme.typography.bodySmall,
                color = AstravaTextMuted
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.hasSavedGame) {
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstravaGold,
                        contentColor = AstravaObsidian
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("continue_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    val label = if (uiState.lockedPrimaryMode != LockedMode.NONE) {
                        "CONTINUE · ${uiState.lockedPrimaryMode.label.uppercase()}"
                    } else {
                        "CONTINUE JOURNEY"
                    }
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = { pendingModeLock = LockedMode.STORY },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.hasSavedGame) AstravaPanelBg else AstravaGold,
                    contentColor = if (uiState.hasSavedGame) AstravaTextPrimary else AstravaObsidian
                ),
                border = if (uiState.hasSavedGame) BorderStroke(1.dp, AstravaCyan.copy(alpha = 0.72f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_story_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (uiState.hasSavedGame) "NEW SAVE · CHOOSE MODE" else "BEGIN STORY MODE",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (!uiState.hasSavedGame || uiState.lockedPrimaryMode == LockedMode.NORMAL_LIFE) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (uiState.hasSavedGame) {
                            onNormalLifeCamp()
                        } else {
                            pendingModeLock = LockedMode.NORMAL_LIFE
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, AstravaViolet.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AstravaPanelBg,
                        contentColor = AstravaTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("normal_life_button")
                ) {
                    Icon(Icons.Rounded.Cabin, contentDescription = null, tint = AstravaGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.hasSavedGame) "HEARTH CAMP · NORMAL LIFE" else "NORMAL LIFE · HEARTH CAMP",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Subtle footer tag anchored bottom-right on wide landscape
        Text(
            text = "Offline Local Save · Locked Mode · Full 3D",
            style = MaterialTheme.typography.labelSmall,
            color = AstravaTextMuted.copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 8.dp)
        )

        // In-menu Mode Lock Confirmation Dialog
        pendingModeLock?.let { chosen ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AstravaObsidian.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AstravaPanelBg,
                    border = BorderStroke(1.4.dp, AstravaGold),
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = AstravaGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "LOCK INITIAL MODE",
                                style = MaterialTheme.typography.headlineSmall,
                                color = AstravaGold
                            )
                        }
                        Text(
                            text = if (uiState.hasSavedGame) {
                                "Starting a new save resets current progress and locks the initial primary mode for this save slot. Mode switching is locked after selection."
                            } else {
                                "Choose the primary mode locked to this save slot. Both modes take place inside the same five-region world with the 8 approved professions."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AstravaTextMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModeSelectCard(
                                title = "Story Mode",
                                subtitle = "Start in Green Valley with Kael, Sera, and Lily.",
                                accent = AstravaCyan,
                                selected = chosen == LockedMode.STORY,
                                tag = "lock_mode_story",
                                onClick = { pendingModeLock = LockedMode.STORY },
                                modifier = Modifier.weight(1f)
                            )
                            ModeSelectCard(
                                title = "Normal Life",
                                subtitle = "Start at Hearth Camp with the 8 professions.",
                                accent = AstravaAmber,
                                selected = chosen == LockedMode.NORMAL_LIFE,
                                tag = "lock_mode_normal_life",
                                onClick = { pendingModeLock = LockedMode.NORMAL_LIFE },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { pendingModeLock = null },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lock_mode_cancel")
                            ) {
                                Text("CANCEL", color = AstravaTextMuted)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val selected = pendingModeLock ?: LockedMode.STORY
                                    pendingModeLock = null
                                    onStartWithLockedMode(selected)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AstravaGold,
                                    contentColor = AstravaObsidian
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lock_mode_confirm")
                            ) {
                                Text("LOCK & BEGIN", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else AstravaPanelBorder),
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) accent else AstravaTextPrimary)
                if (selected) {
                    InfoTag(label = "Selected", color = AstravaEmerald)
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
        }
    }
}
