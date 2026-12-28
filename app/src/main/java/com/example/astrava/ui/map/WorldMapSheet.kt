package com.example.astrava.ui.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.regions.RegionData
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.ElementalEmblem
import com.example.astrava.ui.components.InfoTag
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import kotlin.math.roundToInt

@Composable
fun WorldMapSheet(
    uiState: GameUiState,
    onTravel: (RegionId) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedId by remember(uiState.currentRegion) { mutableStateOf(uiState.currentRegion) }
    val selected = RegionData.byId(selectedId)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = AstravaCyan,
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "World Atlas",
                subtitle = "5 interconnected realms & Hearth Camp · Fast travel via Rune Portals",
                onClose = onClose,
                accent = AstravaCyan
            )

            // Landscape split-pane: Left 60% celestial map | Right 40% selected region detail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0F1F))
                        .border(1.dp, AstravaPanelBorder, RoundedCornerShape(14.dp))
                ) {
                    val wPx = constraints.maxWidth.toFloat()
                    val hPx = constraints.maxHeight.toFloat()

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        val links = listOf(
                            RegionId.GREEN_VALLEY to RegionId.FROST_KINGDOM,
                            RegionId.GREEN_VALLEY to RegionId.DESERT_REALM,
                            RegionId.GREEN_VALLEY to RegionId.SHADOW_FOREST,
                            RegionId.GREEN_VALLEY to RegionId.CAMP_SANCTUARY,
                            RegionId.FROST_KINGDOM to RegionId.SKY_KINGDOM,
                            RegionId.DESERT_REALM to RegionId.SHADOW_FOREST,
                            RegionId.SHADOW_FOREST to RegionId.SKY_KINGDOM
                        )
                        links.forEach { (a, b) ->
                            val ra = RegionData.byId(a)
                            val rb = RegionData.byId(b)
                            drawLine(
                                color = AstravaGold.copy(alpha = 0.38f),
                                start = Offset(ra.mapX * size.width, ra.mapY * size.height),
                                end = Offset(rb.mapX * size.width, rb.mapY * size.height),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = dash
                            )
                        }
                    }

                    RegionData.ALL_REGIONS.forEach { reg ->
                        val isCurrent = reg.id == uiState.currentRegion
                        val isSelected = reg.id == selectedId
                        val isDiscovered = reg.id in uiState.discoveredRegions
                        val isLockedOut = reg.id == RegionId.CAMP_SANCTUARY && uiState.lockedPrimaryMode == LockedMode.STORY
                        val color = if (isDiscovered) Color(reg.id.element.colorHex) else Color(0xFF5A657C)
                        val nx = (reg.mapX * wPx).roundToInt() - 46
                        val ny = (reg.mapY * hPx).roundToInt() - 28

                        Column(
                            modifier = Modifier
                                .offset { IntOffset(nx, ny) }
                                .minimumInteractiveComponentSize()
                                .alpha(if (isLockedOut) 0.42f else if (isDiscovered) 1f else 0.72f)
                                .clickable { selectedId = reg.id }
                                .testTag("map_node_${reg.id.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) color.copy(alpha = 0.35f) else AstravaObsidian)
                                    .border(
                                        width = if (isSelected || isCurrent) 2.2.dp else 1.2.dp,
                                        color = if (isCurrent) AstravaGold else color,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ElementalEmblem(reg.id.element, size = 24.dp)
                            }
                            Text(
                                text = if (isDiscovered) reg.id.displayName else "${reg.id.displayName} (Mist)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected || isCurrent) AstravaGold else if (isDiscovered) AstravaTextPrimary else AstravaTextMuted
                            )
                        }
                    }
                }

                // Right-side Selected Region Detail & Warp Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, Color(selected.id.element.colorHex).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ElementalEmblem(selected.id.element, size = 28.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(selected.id.displayName, style = MaterialTheme.typography.titleMedium, color = AstravaTextPrimary)
                                        Text(selected.id.subtitle, style = MaterialTheme.typography.labelSmall, color = AstravaTextMuted)
                                    }
                                }
                            }
                            InfoTag(label = "Rec. Lv.${selected.recommendedLevel} · ${selected.id.element.displayName}", color = Color(selected.id.element.colorHex))
                            Text(selected.description, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                        }

                        val isLockedOut = selected.id == RegionId.CAMP_SANCTUARY && uiState.lockedPrimaryMode == LockedMode.STORY
                        val isDiscovered = selected.id in uiState.discoveredRegions
                        Button(
                            onClick = { onTravel(selected.id) },
                            enabled = selected.id != uiState.currentRegion && !isLockedOut,
                            colors = ButtonDefaults.buttonColors(containerColor = AstravaGold, contentColor = AstravaObsidian),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("map_travel_button")
                        ) {
                            Text(
                                text = when {
                                    selected.id == uiState.currentRegion -> "CURRENT LOCATION"
                                    isLockedOut -> "LOCKED TO STORY MODE"
                                    !isDiscovered -> "DISCOVER REALM"
                                    else -> "PORTAL WARP"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
