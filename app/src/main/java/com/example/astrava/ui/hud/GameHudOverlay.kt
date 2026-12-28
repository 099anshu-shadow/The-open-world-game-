package com.example.astrava.ui.hud

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Cabin
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.OverlayType
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaStatBar
import com.example.astrava.ui.components.ElementalEmblem
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaAmber
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaTextPrimary
import kotlin.math.roundToInt

/**
 * Full-screen 16:9-referenced landscape edge-zone HUD composed of modular components:
 * - Top-left: north-up MiniMapRing + collapsible QuestTrackerCard (1★–5★, live distance)
 * - Top-center: horizontal compass ribbon + ornate gold region banner + optional boss bar
 * - Top-right: 6 utility icons (Map, Quests, Inventory, Party, Settings, Pause) + PartyRail
 * - Bottom-left: VirtualJoystick + Sprint toggle + Codex + mode-locked Camp shortcut
 * - Bottom-center: toast + contextual interact prompt + PlayerStatusBar (HP/XP/Energy/Stamina)
 * - Bottom-right: CombatActionWheel (ATK, JUMP, DASH, S1, S2, ULT, Special Second Weapon)
 */
@Composable
fun GameHudOverlay(
    uiState: GameUiState,
    onJoystick: (Float, Float) -> Unit,
    onAttack: () -> Unit,
    onSkill1: () -> Unit,
    onSkill2: () -> Unit,
    onUltimate: () -> Unit,
    onDodge: () -> Unit,
    onJump: () -> Unit,
    onSwap: () -> Unit,
    onInteract: () -> Unit,
    onToggleSprint: () -> Unit,
    onSpecialWeapon: () -> Unit,
    onOpenOverlay: (OverlayType) -> Unit,
    onDismissVictory: () -> Unit,
    onQuickCamp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeHero = uiState.activeHero ?: return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val screenW = constraints.maxWidth
        val screenH = constraints.maxHeight
        val isCompactH = maxHeight < 390.dp

        // 1. Projected 3D Floating Damage Numbers & Elemental Reactions
        uiState.popups.forEach { pop ->
            val px = (pop.normX * screenW).roundToInt()
            val py = (pop.normY * screenH).roundToInt()
            Text(
                text = pop.text,
                color = Color(pop.colorHex),
                style = if (pop.isReaction) {
                    MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                },
                modifier = Modifier
                    .offset { IntOffset(px - 36, py - 18) }
                    .alpha(pop.alpha)
            )
        }

        // 2. Top-Left Edge: Circular MiniMap + Collapsible Quest Tracker
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMapRing(
                    playerXNorm = uiState.playerMapX,
                    playerZNorm = uiState.playerMapZ,
                    playerYawDeg = uiState.playerYawDeg,
                    markers = uiState.minimapMarkers,
                    accent = Color(uiState.currentRegion.element.colorHex),
                    size = if (isCompactH) 60.dp else 72.dp,
                    onClick = { onOpenOverlay(OverlayType.WORLD_MAP) }
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = uiState.currentRegion.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = AstravaTextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${uiState.timeLabel} · ${uiState.gold}g",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = AstravaGold
                    )
                    if (uiState.showPerfOverlay) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AstravaObsidian.copy(alpha = 0.78f),
                            border = BorderStroke(0.6.dp, AstravaCyan.copy(alpha = 0.48f)),
                            modifier = Modifier.testTag("hud_perf_overlay")
                        ) {
                            Text(
                                text = "${uiState.fps}fps · DC ${uiState.drawCalls} · ${String.format("%.1f", uiState.frameCpuMs)}ms",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = AstravaCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            QuestTrackerCard(
                trackedQuest = uiState.trackedQuest,
                distanceMeters = uiState.trackedQuestDistanceM,
                sideQuestSummary = uiState.sideQuestSummary,
                onOpenQuests = { onOpenOverlay(OverlayType.QUESTS) }
            )
        }

        // 3. Top-Center Edge: Horizontal Compass Ribbon + Boss Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HorizontalCompassRibbon(bearingDeg = uiState.compassBearingDeg)

            AnimatedVisibility(visible = uiState.activeBoss != null, enter = fadeIn(), exit = fadeOut()) {
                uiState.activeBoss?.let { boss ->
                    Column(
                        modifier = Modifier.widthIn(min = 240.dp, max = 380.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = boss.name.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(boss.element.colorHex)
                            )
                            InfoTag(label = "PHASE ${boss.phase}", color = AstravaCrimson)
                            boss.appliedElement?.let { ElementalEmblem(it, size = 18.dp) }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        AstravaStatBar(
                            value = boss.hp.toFloat(),
                            maxValue = boss.maxHp.toFloat(),
                            color = AstravaCrimson,
                            height = 8.dp
                        )
                    }
                }
            }
        }

        // Ornate gold hairline Region Entrance Banner
        uiState.regionBanner?.let { b ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp)
                    .alpha(b.alpha)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, AstravaObsidian.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 42.dp, vertical = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalDivider(
                        color = AstravaGold.copy(alpha = 0.65f),
                        thickness = 0.8.dp,
                        modifier = Modifier.width(190.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = b.title.uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 2.5.sp),
                        color = Color(b.accentHex)
                    )
                    Text(
                        text = b.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = AstravaTextPrimary.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(
                        color = AstravaGold.copy(alpha = 0.65f),
                        thickness = 0.8.dp,
                        modifier = Modifier.width(190.dp)
                    )
                }
            }
        }

        // 4. Top-Right Edge: 6 Utility Icons + Vertical Party Rail
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 8.dp, top = 4.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                HudTopIconButton(Icons.Rounded.Explore, "World Map", "hud_map_button") {
                    onOpenOverlay(OverlayType.WORLD_MAP)
                }
                HudTopIconButton(
                    icon = Icons.Rounded.MenuBook,
                    description = "Quests",
                    tag = "hud_quest_button",
                    badgeCount = uiState.questReadyCount
                ) { onOpenOverlay(OverlayType.QUESTS) }
                HudTopIconButton(Icons.Rounded.Backpack, "Inventory", "hud_inventory_button") {
                    onOpenOverlay(OverlayType.INVENTORY)
                }
                HudTopIconButton(Icons.Rounded.Person, "Party", "hud_party_button") {
                    onOpenOverlay(OverlayType.CHARACTER)
                }
                HudTopIconButton(Icons.Rounded.Settings, "Settings", "hud_settings_button") {
                    onOpenOverlay(OverlayType.SETTINGS)
                }
                HudTopIconButton(Icons.Rounded.Pause, "Pause", "hud_pause_button") {
                    onOpenOverlay(OverlayType.PAUSE)
                }
            }

            PartyRail(
                heroes = uiState.heroes,
                activeHeroId = activeHero.id,
                swapCd = uiState.swapCd,
                onSelectActive = { onOpenOverlay(OverlayType.CHARACTER) },
                onSwapHero = onSwap,
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        // 5. Bottom-Left Edge: Virtual Joystick + Sprint Toggle + Codex / Camp Shortcuts
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VirtualJoystick(
                size = if (isCompactH) 110.dp else 124.dp,
                onMove = onJoystick
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (uiState.isSprinting) AstravaAmber.copy(alpha = 0.28f) else AstravaPanelBg,
                    border = BorderStroke(
                        width = if (uiState.isSprinting) 1.5.dp else 0.9.dp,
                        color = if (uiState.isSprinting) AstravaAmber else AstravaCyan.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onToggleSprint() }
                        .testTag("sprint_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsRun,
                            contentDescription = if (uiState.isSprinting) "Disable sprint" else "Enable sprint",
                            tint = if (uiState.isSprinting) AstravaAmber else AstravaCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = AstravaPanelBg,
                    border = BorderStroke(0.9.dp, AstravaCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onOpenOverlay(OverlayType.CODEX) }
                        .testTag("hud_codex_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Master Blueprint Codex",
                            tint = AstravaCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
            if (uiState.lockedPrimaryMode != LockedMode.STORY) {
                Surface(
                    shape = CircleShape,
                    color = AstravaPanelBg,
                    border = BorderStroke(0.9.dp, AstravaGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onQuickCamp() }
                        .testTag("hud_camp_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Cabin,
                            contentDescription = "Hearth Camp",
                            tint = AstravaGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // 6. Bottom-Center: Toast + Interact Prompt + Player Status Bar (HP/XP/Energy/Stamina)
        PlayerStatusBar(
            hero = activeHero,
            stamina = uiState.stamina,
            maxStamina = uiState.maxStamina,
            isSprinting = uiState.isSprinting,
            shieldActive = uiState.shieldActive,
            toast = uiState.toast,
            interactPrompt = uiState.interactPrompt,
            onInteract = onInteract,
            onOpenCharacter = { onOpenOverlay(OverlayType.CHARACTER) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )

        // 7. Bottom-Right Edge: Curved Radial Combat Action Wheel
        CombatActionWheel(
            activeHero = activeHero,
            dodgeCd = uiState.dodgeCd,
            specialWeaponCd = uiState.specialWeaponCd,
            hasSpecialWeapon = uiState.hasSpecialWeapon,
            onAttack = onAttack,
            onSkill1 = onSkill1,
            onSkill2 = onSkill2,
            onUltimate = onUltimate,
            onDodge = onDodge,
            onJump = onJump,
            onSpecialWeapon = onSpecialWeapon,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 10.dp)
        )

        // 8. Victory Celebration Banner after defeating Nyx, the Script Dragon
        if (uiState.victoryAchieved) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AstravaObsidian.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = AstravaPanelBg,
                    border = BorderStroke(1.5.dp, AstravaGold),
                    modifier = Modifier.widthIn(max = 520.dp).padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("THE SCRIPT REWRITTEN", style = MaterialTheme.typography.headlineSmall, color = AstravaGold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Nyx, the Script Dragon, has fallen above the Sky Kingdom. All five realms shine again—keep exploring, crafting, or completing bounties for 5★ challenges!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AstravaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onDismissVictory,
                            colors = ButtonDefaults.buttonColors(containerColor = AstravaGold, contentColor = AstravaObsidian),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("CONTINUE EXPLORING", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizontalCompassRibbon(bearingDeg: Float) {
    val norm = ((bearingDeg % 360f) + 360f) % 360f
    val labelForOffset: (Float) -> String = { deg ->
        val d = (((deg % 360f) + 360f) % 360f)
        when {
            d < 22.5f || d >= 337.5f -> "N"
            d < 67.5f -> "NE"
            d < 112.5f -> "E"
            d < 157.5f -> "SE"
            d < 202.5f -> "S"
            d < 247.5f -> "SW"
            d < 292.5f -> "W"
            else -> "NW"
        }
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = AstravaObsidian.copy(alpha = 0.42f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (step in intArrayOf(-60, -30, 0, 30, 60)) {
                val lbl = labelForOffset(norm + step)
                val isCenter = step == 0
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Normal,
                        fontSize = if (isCenter) 11.sp else 10.sp
                    ),
                    color = if (isCenter) AstravaGold else AstravaTextPrimary.copy(alpha = 0.68f)
                )
            }
        }
    }
}
