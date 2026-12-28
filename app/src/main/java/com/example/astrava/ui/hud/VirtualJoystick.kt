package com.example.astrava.ui.hud

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import kotlin.math.sqrt

@Composable
fun VirtualJoystick(
    size: Dp = 132.dp,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val radius = this.size.width * 0.38f
                detectDragGestures(
                    onDragStart = { start ->
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val delta = start - center
                        val len = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (len > radius) Offset(delta.x / len * radius, delta.y / len * radius) else delta
                        knobOffset = clamped
                        onMove(clamped.x / radius, -clamped.y / radius)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val delta = change.position - center
                        val len = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (len > radius) Offset(delta.x / len * radius, delta.y / len * radius) else delta
                        knobOffset = clamped
                        onMove(clamped.x / radius, -clamped.y / radius)
                    }
                )
            }
    ) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val outerR = this.size.width * 0.46f
        val innerR = this.size.width * 0.19f

        drawCircle(
            color = Color(0xFF0E1324).copy(alpha = 0.56f),
            radius = outerR,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.24f),
            radius = outerR,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = AstravaGold.copy(alpha = 0.18f),
            radius = outerR * 0.62f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        // Cardinal ticks
        for (dir in listOf(Offset(0f, -1f), Offset(0f, 1f), Offset(-1f, 0f), Offset(1f, 0f))) {
            drawCircle(
                color = AstravaGold.copy(alpha = 0.55f),
                radius = 2.5.dp.toPx(),
                center = center + dir * (outerR * 0.80f)
            )
        }
        val knobPos = center + knobOffset
        drawCircle(
            color = AstravaCyan.copy(alpha = 0.28f),
            radius = innerR * 1.25f,
            center = knobPos
        )
        drawCircle(
            color = Color(0xFFF4F6FC).copy(alpha = 0.85f),
            radius = innerR,
            center = knobPos
        )
        drawCircle(
            color = AstravaGold,
            radius = innerR,
            center = knobPos,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
