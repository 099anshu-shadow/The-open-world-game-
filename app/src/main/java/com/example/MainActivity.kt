package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.astrava.data.models.GameMode
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.OverlayType
import com.example.astrava.data.models.RegionId
import com.example.astrava.rendering.AstravaGLSurface
import com.example.astrava.state.GameViewModel
import com.example.astrava.ui.camp.NormalLifePanel
import com.example.astrava.ui.character.CharacterPanel
import com.example.astrava.ui.codex.BlueprintCodexPanel
import com.example.astrava.ui.dialogue.DialogueOverlay
import com.example.astrava.ui.hud.GameHudOverlay
import com.example.astrava.ui.hud.PauseOverlay
import com.example.astrava.ui.inventory.InventoryPanel
import com.example.astrava.ui.map.WorldMapSheet
import com.example.astrava.ui.menu.MainMenuScreen
import com.example.astrava.ui.quest.QuestPanel
import com.example.astrava.ui.settings.SettingsPanel
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    private var immersivePosted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val attrs = window.attributes
            if (attrs.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                attrs.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                window.attributes = attrs
            }
        }
        setContent {
            MyApplicationTheme {
                AstravaRootApp(viewModel = gameViewModel)
            }
        }
        scheduleImmersiveFullscreen()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) scheduleImmersiveFullscreen()
    }

    private fun scheduleImmersiveFullscreen() {
        if (immersivePosted) return
        immersivePosted = true
        window.decorView.post {
            immersivePosted = false
            if (isFinishing || isDestroyed) return@post
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.onAppResume()
    }
}

@Composable
private fun AstravaRootApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Proper back navigation across all overlays and sub-modes
    BackHandler(enabled = uiState.overlay != OverlayType.NONE) {
        viewModel.closeOverlay()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AstravaObsidian)
    ) {
        // Layer 1: Full-bleed native OpenGL ES 3.0 3D world
        AstravaGLSurface(
            engine = viewModel.engine,
            onGlError = viewModel::onGlError,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 2: Active mode UI (Title vista or live gameplay HUD)
        when (uiState.mode) {
            GameMode.MAIN_MENU -> {
                if (uiState.overlay == OverlayType.NONE) {
                    MainMenuScreen(
                        uiState = uiState,
                        onContinue = viewModel::continueGame,
                        onStartWithLockedMode = viewModel::startNewSaveWithMode,
                        onNormalLifeCamp = viewModel::enterNormalLifeCamp,
                        onOpenCodex = { viewModel.openOverlay(OverlayType.CODEX) },
                        onOpenSettings = { viewModel.openOverlay(OverlayType.SETTINGS) }
                    )
                }
            }
            GameMode.STORY, GameMode.NORMAL_LIFE -> {
                if (uiState.overlay == OverlayType.NONE) {
                    GameHudOverlay(
                        uiState = uiState,
                        onJoystick = viewModel::onJoystick,
                        onAttack = viewModel::onAttack,
                        onSkill1 = viewModel::onSkill1,
                        onSkill2 = viewModel::onSkill2,
                        onUltimate = viewModel::onUltimate,
                        onDodge = viewModel::onDodge,
                        onJump = viewModel::onJump,
                        onSwap = viewModel::onSwap,
                        onInteract = viewModel::onInteract,
                        onToggleSprint = viewModel::onToggleSprint,
                        onSpecialWeapon = viewModel::onSpecialWeapon,
                        onOpenOverlay = viewModel::openOverlay,
                        onDismissVictory = viewModel::onDismissVictory,
                        onQuickCamp = {
                            if (uiState.lockedPrimaryMode != LockedMode.STORY) {
                                if (uiState.currentRegion == RegionId.CAMP_SANCTUARY) {
                                    viewModel.openOverlay(OverlayType.CAMP)
                                } else {
                                    viewModel.onTravelToRegion(RegionId.CAMP_SANCTUARY)
                                }
                            }
                        }
                    )
                }
            }
        }

        // Layer 3: Modal Hub Overlays
        when (uiState.overlay) {
            OverlayType.WORLD_MAP -> WorldMapSheet(
                uiState = uiState,
                onTravel = viewModel::onTravelToRegion,
                onClose = viewModel::closeOverlay
            )
            OverlayType.CHARACTER -> CharacterPanel(
                uiState = uiState,
                onEquip = viewModel::onEquipItem,
                onClose = viewModel::closeOverlay
            )
            OverlayType.INVENTORY -> InventoryPanel(
                uiState = uiState,
                onUseItem = viewModel::onUseItem,
                onEquipItem = viewModel::onEquipItem,
                onClose = viewModel::closeOverlay
            )
            OverlayType.QUESTS -> QuestPanel(
                uiState = uiState,
                onTrackQuest = viewModel::onTrackQuest,
                onClose = viewModel::closeOverlay
            )
            OverlayType.DIALOGUE -> uiState.activeDialogue?.let { node ->
                DialogueOverlay(
                    node = node,
                    onSelectChoice = { choice ->
                        viewModel.onDialogueChoice(
                            choice.nextNodeId,
                            choice.flagToSet,
                            choice.questTrigger,
                            choice.actionKey
                        )
                    },
                    onDismiss = viewModel::closeOverlay
                )
            }
            OverlayType.CAMP -> NormalLifePanel(
                uiState = uiState,
                onRest = viewModel::onRestAtCamp,
                onUpgradeCamp = viewModel::onUpgradeCamp,
                onCraft = viewModel::onCraftRecipe,
                onProfessionAction = viewModel::onProfessionAction,
                onClose = viewModel::closeOverlay
            )
            OverlayType.CODEX -> BlueprintCodexPanel(
                worldFlags = uiState.worldFlags,
                onClose = viewModel::closeOverlay
            )
            OverlayType.SETTINGS -> SettingsPanel(
                uiState = uiState,
                onUpdateQuality = { viewModel.updateSettings(quality = it) },
                onUpdateSensitivity = { viewModel.updateSettings(sensitivity = it) },
                onUpdateVolume = { viewModel.updateSettings(volume = it) },
                onToggleSfx = { viewModel.updateSettings(sfx = it) },
                onToggleBgm = { viewModel.updateSettings(bgm = it) },
                onToggleDamageNumbers = { viewModel.updateSettings(damageNumbers = it) },
                onToggleInvertY = { viewModel.updateSettings(invertY = it) },
                onToggleReducedShake = { viewModel.updateSettings(reducedShake = it) },
                onToggleReducedVfx = { viewModel.updateSettings(reducedVfx = it) },
                onTogglePerfOverlay = { viewModel.updateSettings(perfOverlay = it) },
                onManualSave = viewModel::manualSave,
                onReturnToMenu = viewModel::returnToMainMenu,
                onResetSave = viewModel::resetSaveData,
                onClose = viewModel::closeOverlay
            )
            OverlayType.PAUSE -> PauseOverlay(
                uiState = uiState,
                onResume = viewModel::closeOverlay,
                onSave = viewModel::manualSave,
                onSettings = { viewModel.openOverlay(OverlayType.SETTINGS) },
                onMainMenu = viewModel::returnToMainMenu
            )
            OverlayType.NONE -> {}
        }

        // Layer 4: OpenGL Error Boundary Banner
        uiState.glError?.let { err ->
            Box(
                modifier = Modifier.fillMaxSize().background(AstravaObsidian.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AstravaPanelBg,
                    border = BorderStroke(1.dp, AstravaCrimson),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3D Graphics Warning", style = MaterialTheme.typography.headlineSmall, color = AstravaCrimson)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(err, style = MaterialTheme.typography.bodyMedium, color = AstravaTextPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = viewModel::clearGlError) {
                            Text("DISMISS")
                        }
                    }
                }
            }
        }
    }
}
