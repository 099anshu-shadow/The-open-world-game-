package com.example.astrava.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.QuestRank
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaPanelBg
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

@Composable
fun AstravaPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = AstravaPanelBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = AstravaPanelBg,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.85f)),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun AstravaModalHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    accent: Color = AstravaGold
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AstravaTextMuted
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("modal_close_button")
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, AstravaPanelBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close panel",
                    tint = AstravaTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.7f), AstravaPanelBorder.copy(alpha = 0.25f))
                )
            )
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun ElementalEmblem(
    element: ElementType,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val c = Color(element.colorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(c.copy(alpha = 0.18f))
            .border(1.dp, c.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val path = Path().apply {
                moveTo(cx, 0f)
                lineTo(w * 0.66f, cy * 0.68f)
                lineTo(w, cy)
                lineTo(w * 0.66f, cy * 1.32f)
                lineTo(cx, h)
                lineTo(w * 0.34f, cy * 1.32f)
                lineTo(0f, cy)
                lineTo(w * 0.34f, cy * 0.68f)
                close()
            }
            drawPath(path, color = c)
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(cx, cy))
        }
    }
}

@Composable
fun AstravaStatBar(
    value: Float,
    maxValue: Float,
    color: Color,
    height: Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    val fraction = if (maxValue <= 0f) 0f else (value / maxValue).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(0.6.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(listOf(color.copy(alpha = 0.78f), color))
                )
        )
    }
}

@Composable
fun AstravaStarLogo(size: Dp = 54.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        drawCircle(
            color = Color(0xFF5CE1FF).copy(alpha = 0.22f),
            radius = w * 0.46f,
            style = Stroke(width = w * 0.04f)
        )
        val diag = Path().apply {
            moveTo(cx, h * 0.16f)
            lineTo(w * 0.84f, cy)
            lineTo(cx, h * 0.84f)
            lineTo(w * 0.16f, cy)
            close()
        }
        drawPath(diag, color = Color(0xFF5CE1FF).copy(alpha = 0.75f))
        val star = Path().apply {
            moveTo(cx, 0f)
            lineTo(cx + w * 0.13f, cy - h * 0.13f)
            lineTo(w, cy)
            lineTo(cx + w * 0.13f, cy + h * 0.13f)
            lineTo(cx, h)
            lineTo(cx - w * 0.13f, cy + h * 0.13f)
            lineTo(0f, cy)
            lineTo(cx - w * 0.13f, cy - h * 0.13f)
            close()
        }
        drawPath(star, color = AstravaGold)
        drawCircle(color = Color(0xFFA76BFF), radius = w * 0.12f, center = Offset(cx, cy))
        drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(cx, cy))
    }
}

@Composable
fun QuestRankBadge(rank: QuestRank, modifier: Modifier = Modifier) {
    val c = Color(rank.colorHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.copy(alpha = 0.18f))
            .border(1.2.dp, c, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rank.label,
            style = MaterialTheme.typography.labelSmall,
            color = c,
            maxLines = 1
        )
    }
}

@Composable
fun InfoTag(label: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(0.8.dp, color.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
