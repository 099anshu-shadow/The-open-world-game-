package com.example.astrava.ui.dialogue

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.DialogueChoice
import com.example.astrava.data.models.DialogueNode
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.ElementalEmblem
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

/**
 * Wide landscape cinematic lower-third dialogue bar keeping the 3D characters framed clearly above.
 */
@Composable
fun DialogueOverlay(
    node: DialogueNode,
    onSelectChoice: (DialogueChoice) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Transparent, AstravaObsidian.copy(alpha = 0.72f))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AstravaPanel(
            borderColor = Color(node.speakerElement.colorHex),
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.35f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ElementalEmblem(element = node.speakerElement, size = 32.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = node.speaker.uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(color = AstravaGold)
                            )
                            Text(
                                text = node.speakerRole,
                                style = MaterialTheme.typography.labelSmall,
                                color = AstravaTextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = node.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AstravaTextPrimary
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    node.choices.forEach { choice ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, AstravaPanelBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onSelectChoice(choice) }
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "▸  ${choice.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AstravaGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
