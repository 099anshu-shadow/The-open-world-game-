package com.example.astrava.ui.hud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.state.HeroRuntimeUi
import com.example.astrava.state.InteractPromptUi
import com.example.astrava.state.ToastUi
import com.example.astrava.ui.components.AstravaStatBar
import com.example.ui.theme.AstravaAmber
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

/**
 * Bottom-center status strip showing toast, contextual interact prompt,
 * active hero Level/HP bar, plus slim stacked XP, Energy, and Stamina bars.
 */
@Composable
fun PlayerStatusBar(
    hero: HeroRuntimeUi,
    stamina: Float,
    maxStamina: Float,
    isSprinting: Boolean,
    shieldActive: Boolean,
    toast: ToastUi?,
    interactPrompt: InteractPromptUi?,
    onInteract: () -> Unit,
    onOpenCharacter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hpRatio = if (hero.maxHp > 0) hero.hp.toFloat() / hero.maxHp.toFloat() else 0f
    val hpColor = if (hpRatio < 0.30f) AstravaCrimson else AstravaEmerald
    val elColor = Color(hero.element.colorHex)
    val staminaColor = when {
        isSprinting -> AstravaAmber
        stamina < maxStamina * 0.25f -> AstravaCrimson
        else -> AstravaGold
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        toast?.let { t ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AstravaObsidian.copy(alpha = 0.80f),
                border = BorderStroke(0.9.dp, Color(t.accentHex))
            ) {
                Text(
                    text = t.text,
                    style = MaterialTheme.typography.labelSmall,
                    color = AstravaTextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        interactPrompt?.let { prompt ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AstravaPanelBg,
                border = BorderStroke(1.3.dp, if (prompt.isPortal) AstravaCyan else AstravaGold),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { onInteract() }
                    .testTag("interact_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = prompt.label,
                        tint = if (prompt.isPortal) AstravaCyan else AstravaGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(prompt.label, style = MaterialTheme.typography.labelLarge, color = AstravaTextPrimary)
                        Text(prompt.subLabel, style = MaterialTheme.typography.labelSmall, color = AstravaTextMuted)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(min = 216.dp, max = 304.dp)
                .clickable { onOpenCharacter() }
                .testTag("hud_player_status"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Lv.${hero.level} ${hero.name}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AstravaTextPrimary
                    )
                    if (shieldActive) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Shield active",
                            tint = AstravaCyan,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (isSprinting) {
                        Text(
                            text = "SPRINT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AstravaAmber
                        )
                    }
                }
                Text(
                    text = "${hero.hp}/${hero.maxHp}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = AstravaTextPrimary.copy(alpha = 0.90f)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            AstravaStatBar(
                value = hero.hp.toFloat(),
                maxValue = hero.maxHp.toFloat(),
                color = hpColor,
                height = 7.dp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // XP progress
                AstravaStatBar(
                    value = hero.xp.toFloat(),
                    maxValue = hero.xpToNext.coerceAtLeast(1).toFloat(),
                    color = AstravaCyan,
                    height = 3.5.dp,
                    modifier = Modifier.weight(1f)
                )
                // Elemental energy
                AstravaStatBar(
                    value = hero.energy,
                    maxValue = 100f,
                    color = elColor,
                    height = 3.5.dp,
                    modifier = Modifier.weight(1f)
                )
                // Stamina
                AstravaStatBar(
                    value = stamina,
                    maxValue = maxStamina.coerceAtLeast(1f),
                    color = staminaColor,
                    height = 3.5.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
