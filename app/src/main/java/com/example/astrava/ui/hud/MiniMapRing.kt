package com.example.astrava.ui.hud

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.astrava.state.MinimapMarkerKind
import com.example.astrava.state.MinimapMarkerUi
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaTextPrimary
import kotlin.math.hypot

/**
 * North-up circular minimap showing subtle terrain contour rings, cardinal ticks,
 * player directional chevron rotated by yaw, real region discovery/quest/enemy/NPC
 * markers, and a compact expand-map badge. Tapping opens the full World Map.
 */
@Composable
fun MiniMapRing(
    playerXNorm: Float,
    playerZNorm: Float,
    playerYawDeg: Float,
    markers: List<MinimapMarkerUi>,
    accent: Color,
    size: Dp = 68.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "minimap_pulse")
    val questPulse by pulseTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "quest_marker_pulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Open world map" }
            .clickable { onClick() }
            .testTag("hud_compass_ring"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            accent.copy(alpha = 0.16f),
                            AstravaPanelBg,
                            AstravaObsidian.copy(alpha = 0.94f)
                        )
                    )
                )
                .border(1.5.dp, accent.copy(alpha = 0.80f), CircleShape)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                val r = this.size.minDimension * 0.5f
                val c = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
                val mapSpan = r * 0.82f

                // Subtle contour rings & crosshairs
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = r * 0.66f,
                    center = c,
                    style = Stroke(0.8.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = r * 0.96f,
                    center = c,
                    style = Stroke(1.0.dp.toPx())
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(c.x - r * 0.9f, c.y),
                    end = Offset(c.x + r * 0.9f, c.y),
                    strokeWidth = 0.8.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(c.x, c.y - r * 0.9f),
                    end = Offset(c.x, c.y + r * 0.9f),
                    strokeWidth = 0.8.dp.toPx()
                )

                // North pip indicator at top rim
                drawCircle(
                    color = AstravaGold,
                    radius = 2.4.dp.toPx(),
                    center = Offset(c.x, c.y - r * 0.94f)
                )

                // Helper to clamp markers inside circular rim
                fun project(nx: Float, nz: Float): Offset {
                    val dx = (nx - 0.5f) * 2f * mapSpan
                    val dz = (nz - 0.5f) * 2f * mapSpan
                    val d = hypot(dx, dz)
                    val maxD = r * 0.84f
                    return if (d > maxD && d > 0.001f) {
                        Offset(c.x + dx / d * maxD, c.y + dz / d * maxD)
                    } else {
                        Offset(c.x + dx, c.y + dz)
                    }
                }

                // Draw region markers
                for (m in markers) {
                    val p = project(m.normX, m.normZ)
                    val col = Color(m.colorHex)
                    when (m.kind) {
                        MinimapMarkerKind.PORTAL -> {
                            drawCircle(
                                color = col.copy(alpha = 0.90f),
                                radius = 3.2.dp.toPx(),
                                center = p,
                                style = Stroke(1.2.dp.toPx())
                            )
                        }
                        MinimapMarkerKind.SHARD -> {
                            drawCircle(color = col, radius = 2.3.dp.toPx(), center = p)
                        }
                        MinimapMarkerKind.NPC -> {
                            drawCircle(color = col, radius = 2.4.dp.toPx(), center = p)
                        }
                        MinimapMarkerKind.ENEMY -> {
                            drawCircle(color = col, radius = 2.1.dp.toPx(), center = p)
                        }
                        MinimapMarkerKind.BOSS -> {
                            drawCircle(color = col.copy(alpha = 0.35f), radius = 5.0.dp.toPx(), center = p)
                            drawCircle(color = col, radius = 3.2.dp.toPx(), center = p)
                        }
                        MinimapMarkerKind.QUEST -> {
                            val dSize = 4.2.dp.toPx() * questPulse
                            val diamond = Path().apply {
                                moveTo(p.x, p.y - dSize)
                                lineTo(p.x + dSize * 0.8f, p.y)
                                lineTo(p.x, p.y + dSize)
                                lineTo(p.x - dSize * 0.8f, p.y)
                                close()
                            }
                            drawPath(diamond, color = col.copy(alpha = 0.95f))
                        }
                    }
                }

                // Player directional arrow (yaw 180 = North/-Z)
                val playerPos = project(playerXNorm, playerZNorm)
                val arrowSize = 5.2.dp.toPx()
                rotate(degrees = 180f - playerYawDeg, pivot = playerPos) {
                    val arrow = Path().apply {
                        moveTo(playerPos.x, playerPos.y - arrowSize)
                        lineTo(playerPos.x + arrowSize * 0.72f, playerPos.y + arrowSize * 0.65f)
                        lineTo(playerPos.x, playerPos.y + arrowSize * 0.25f)
                        lineTo(playerPos.x - arrowSize * 0.72f, playerPos.y + arrowSize * 0.65f)
                        close()
                    }
                    drawPath(arrow, color = AstravaTextPrimary)
                    drawPath(arrow, color = accent, style = Stroke(0.9.dp.toPx()))
                }
            }
        }

        // Expand-map badge at bottom-right rim
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = 2.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(AstravaObsidian)
                .border(0.9.dp, AstravaGold.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInFull,
                contentDescription = null,
                tint = AstravaGold,
                modifier = Modifier.size(10.dp)
            )
        }
    }
}
