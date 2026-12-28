package com.example.astrava.ui.hud

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.state.HeroRuntimeUi
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.AstravaViolet

/**
 * Bottom-right curved radial combat action wheel with tactile press-scale animations:
 * ATK (dominant 74.dp anchor), JUMP, DASH, S1, S2, ULT (energy ring), and SP (special second weapon).
 * Every control meets ≥48.dp touch target and invokes a real engine callback.
 */
@Composable
fun CombatActionWheel(
    activeHero: HeroRuntimeUi,
    dodgeCd: Float,
    specialWeaponCd: Float,
    hasSpecialWeapon: Boolean,
    onAttack: () -> Unit,
    onSkill1: () -> Unit,
    onSkill2: () -> Unit,
    onUltimate: () -> Unit,
    onDodge: () -> Unit,
    onJump: () -> Unit,
    onSpecialWeapon: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elColor = Color(activeHero.element.colorHex)

    Box(
        modifier = modifier.size(width = 252.dp, height = 212.dp)
    ) {
        // Ultimate (top-right arc)
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 6.dp)) {
            UltimateButton(
                energy = activeHero.energy,
                accent = elColor,
                onClick = onUltimate
            )
        }
        // Skill 2 (upper-mid arc)
        Box(modifier = Modifier.align(Alignment.TopStart).padding(top = 18.dp, start = 104.dp)) {
            ActionCircleButton(
                icon = Icons.Rounded.Shield,
                label = "S2",
                size = 50.dp,
                cooldown = activeHero.skill2Cd,
                accent = elColor,
                testTag = "skill2_button",
                onClick = onSkill2
            )
        }
        // Skill 1 (mid-left arc)
        Box(modifier = Modifier.align(Alignment.CenterStart).padding(top = 4.dp, start = 48.dp)) {
            ActionCircleButton(
                icon = Icons.Rounded.Bolt,
                label = "S1",
                size = 52.dp,
                cooldown = activeHero.skill1Cd,
                accent = AstravaCyan,
                testTag = "skill1_button",
                onClick = onSkill1
            )
        }
        // Special Second Weapon (far-left arc)
        Box(modifier = Modifier.align(Alignment.CenterStart).padding(top = 38.dp, start = 0.dp)) {
            SpecialWeaponButton(
                hasWeapon = hasSpecialWeapon,
                cooldown = specialWeaponCd,
                onClick = onSpecialWeapon
            )
        }
        // Dash (lower-left arc)
        Box(modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 6.dp, start = 36.dp)) {
            ActionCircleButton(
                icon = Icons.Rounded.FastForward,
                label = "DASH",
                size = 48.dp,
                cooldown = dodgeCd,
                accent = AstravaTextMuted,
                testTag = "dodge_button",
                onClick = onDodge
            )
        }
        // Jump (bottom-center-right arc)
        Box(modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 2.dp, start = 96.dp)) {
            ActionCircleButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                label = "JUMP",
                size = 48.dp,
                cooldown = 0f,
                accent = AstravaGold,
                testTag = "jump_button",
                onClick = onJump
            )
        }
        // Primary Attack (dominant corner anchor)
        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 6.dp)) {
            ActionCircleButton(
                icon = if (activeHero.isRanged) Icons.Rounded.GpsFixed else Icons.Rounded.AutoAwesome,
                label = "ATK",
                size = 74.dp,
                cooldown = 0f,
                accent = AstravaGold,
                filled = true,
                testTag = "attack_button",
                onClick = onAttack
            )
        }
    }
}

@Composable
private fun ActionCircleButton(
    icon: ImageVector,
    label: String,
    size: Dp,
    cooldown: Float,
    accent: Color,
    filled: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val onCd = cooldown > 0.05f
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !onCd) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "action_btn_scale"
    )

    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(
                if (filled) Brush.radialGradient(listOf(accent, accent.copy(alpha = 0.68f)))
                else Brush.radialGradient(listOf(AstravaPanelBg, AstravaObsidian.copy(alpha = 0.88f)))
            )
            .border(if (filled) 2.2.dp else 1.4.dp, if (onCd) Color.Gray else accent, CircleShape)
            .clickable(
                enabled = !onCd,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent)
            ) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (onCd) {
                Text(
                    text = String.format("%.1f", cooldown),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (filled) AstravaObsidian else accent,
                    modifier = Modifier.size(if (filled) 28.dp else 20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = if (filled) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (filled) AstravaObsidian else AstravaTextPrimary
                )
            }
        }
    }
}

@Composable
private fun SpecialWeaponButton(
    hasWeapon: Boolean,
    cooldown: Float,
    onClick: () -> Unit
) {
    val onCd = cooldown > 0.05f
    val borderColor = when {
        onCd -> Color.Gray
        hasWeapon -> AstravaGold
        else -> AstravaTextMuted.copy(alpha = 0.55f)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !onCd) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "sp_btn_scale"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
            .alpha(if (hasWeapon) 1f else 0.72f)
            .clip(CircleShape)
            .background(
                if (hasWeapon) Brush.radialGradient(listOf(AstravaGold.copy(alpha = 0.28f), AstravaObsidian.copy(alpha = 0.90f)))
                else Brush.radialGradient(listOf(AstravaPanelBg, AstravaObsidian.copy(alpha = 0.85f)))
            )
            .border(1.4.dp, borderColor, CircleShape)
            .clickable(
                enabled = !onCd,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = AstravaGold)
            ) { onClick() }
            .testTag("special_weapon_button"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (onCd) {
                Text(
                    text = String.format("%.1f", cooldown),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Hardware,
                    contentDescription = if (hasWeapon) "Special Weapon action" else "Equip Special Weapon",
                    tint = if (hasWeapon) AstravaGold else AstravaTextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "SP",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (hasWeapon) AstravaGold else AstravaTextMuted
                )
            }
        }
    }
}

@Composable
private fun UltimateButton(
    energy: Float,
    accent: Color,
    onClick: () -> Unit
) {
    val ready = energy >= 100f
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else if (ready) 1.04f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "ult_btn_scale"
    )

    Box(
        modifier = Modifier
            .size(56.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(if (ready) AstravaViolet.copy(alpha = 0.44f) else AstravaPanelBg)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = if (ready) AstravaGold else accent)
            ) { onClick() }
            .testTag("ultimate_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = Color.White.copy(alpha = 0.16f), style = Stroke(width = 3.dp.toPx()))
            drawArc(
                color = if (ready) AstravaGold else accent,
                startAngle = -90f,
                sweepAngle = (energy / 100f).coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = 3.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Ultimate ability",
                tint = if (ready) AstravaGold else AstravaTextMuted,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (ready) "ULT" else "${energy.toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = if (ready) AstravaGold else AstravaTextMuted
            )
        }
    }
}
