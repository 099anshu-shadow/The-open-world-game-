package com.example.astrava.ui.hud

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.state.HeroRuntimeUi
import com.example.astrava.ui.components.AstravaStatBar
import com.example.astrava.ui.components.ElementalEmblem
import com.example.ui.theme.AstravaCrimson
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

/**
 * Top-right utility icon button reserving full 48.dp touch target with optional
 * notification dot badge for pending quests/alerts.
 */
@Composable
fun HudTopIconButton(
    icon: ImageVector,
    description: String,
    tag: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "hud_top_btn_scale"
    )
    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .scale(scale)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AstravaPanelBg)
                    .border(0.8.dp, AstravaPanelBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = description,
                    tint = AstravaTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(AstravaCrimson)
                        .border(1.dp, AstravaObsidian, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Right-side vertical party portrait switcher with element emblem, name, level,
 * HP mini-bar, smooth active border/scale highlight, and real character swap callback.
 */
@Composable
fun PartyRail(
    heroes: List<HeroRuntimeUi>,
    activeHeroId: String,
    swapCd: Float,
    onSelectActive: () -> Unit,
    onSwapHero: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        heroes.forEach { hero ->
            val isActive = hero.id == activeHeroId
            PartyPortraitPill(
                hero = hero,
                isActive = isActive,
                enabled = isActive || swapCd <= 0f,
                swapCd = if (!isActive) swapCd else 0f,
                testTag = if (isActive) "hud_hero_card" else "swap_hero_button",
                onClick = {
                    if (isActive) onSelectActive() else onSwapHero()
                }
            )
        }
    }
}

@Composable
private fun PartyPortraitPill(
    hero: HeroRuntimeUi,
    isActive: Boolean,
    enabled: Boolean,
    swapCd: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val elColor = Color(hero.element.colorHex)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            isActive -> 1.03f
            else -> 0.97f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "party_pill_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) AstravaGold else elColor.copy(alpha = 0.55f),
        label = "party_pill_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) AstravaPanelBg else AstravaObsidian.copy(alpha = 0.64f),
        label = "party_pill_bg"
    )
    val hpRatio = if (hero.maxHp > 0) hero.hp.toFloat() / hero.maxHp.toFloat() else 0f
    val hpBarColor = if (hpRatio < 0.30f) AstravaCrimson else AstravaEmerald

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(if (isActive) 1.5.dp else 0.9.dp, borderColor),
        modifier = Modifier
            .scale(scale)
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.65f)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = elColor)
            ) { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(start = 11.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.width(66.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (!isActive) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap to ${hero.name}",
                            tint = elColor,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = hero.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isActive) AstravaGold else AstravaTextPrimary,
                        maxLines = 1
                    )
                }
                AstravaStatBar(
                    value = hero.hp.toFloat(),
                    maxValue = hero.maxHp.toFloat(),
                    color = hpBarColor,
                    height = 4.dp
                )
                Text(
                    text = if (!isActive && swapCd > 0.05f) {
                        String.format("%.1fs", swapCd)
                    } else {
                        "Lv.${hero.level}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (!isActive && swapCd > 0.05f) AstravaGold else AstravaTextMuted
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(elColor.copy(alpha = 0.22f))
                    .border(1.3.dp, if (isActive) AstravaGold else elColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ElementalEmblem(element = hero.element, size = 22.dp)
            }
        }
    }
}
