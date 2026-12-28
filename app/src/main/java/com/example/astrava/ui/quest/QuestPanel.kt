package com.example.astrava.ui.quest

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.astrava.data.models.QuestCategory
import com.example.astrava.state.GameUiState
import com.example.astrava.ui.components.AstravaModalHeader
import com.example.astrava.ui.components.AstravaPanel
import com.example.astrava.ui.components.AstravaStatBar
import com.example.astrava.ui.components.InfoTag
import com.example.astrava.ui.components.QuestRankBadge
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaEmerald
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaPanelBorder
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary
import com.example.ui.theme.AstravaViolet

@Composable
fun QuestPanel(
    uiState: GameUiState,
    onTrackQuest: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trackedId = uiState.trackedQuest?.def?.id

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AstravaObsidian.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        AstravaPanel(
            borderColor = AstravaViolet,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
        ) {
            AstravaModalHeader(
                title = "Chronicle · The Script",
                subtitle = "Story chapters & ranked side bounties (1★ – 5★)",
                onClose = onClose,
                accent = AstravaGold
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.quests.forEach { q ->
                    val isTracked = q.def.id == trackedId && !q.isCompleted
                    val border = when {
                        q.isCompleted -> AstravaEmerald.copy(alpha = 0.65f)
                        isTracked -> AstravaGold
                        else -> AstravaPanelBorder
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isTracked) AstravaGold.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(if (isTracked) 1.5.dp else 1.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !q.isCompleted) { onTrackQuest(q.def.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        InfoTag(
                                            label = if (q.def.category == QuestCategory.STORY) "CH.${q.def.chapter}" else "BOUNTY",
                                            color = if (q.def.category == QuestCategory.STORY) AstravaViolet else AstravaCyan
                                        )
                                        if (isTracked) InfoTag("TRACKING", AstravaGold)
                                        if (q.isCompleted) InfoTag("COMPLETED", AstravaEmerald)
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(q.def.title, style = MaterialTheme.typography.titleMedium, color = AstravaTextPrimary)
                                }
                                QuestRankBadge(q.rank)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(q.def.description, style = MaterialTheme.typography.bodySmall, color = AstravaTextMuted)
                            Spacer(modifier = Modifier.height(8.dp))
                            q.def.objectives.forEach { obj ->
                                val cur = (q.objectiveCounts[obj.id] ?: 0).coerceAtMost(obj.targetCount)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("• ${obj.description}", style = MaterialTheme.typography.labelSmall, color = if (cur >= obj.targetCount) AstravaEmerald else AstravaTextPrimary)
                                    Text("$cur/${obj.targetCount}", style = MaterialTheme.typography.labelSmall, color = AstravaTextMuted)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                AstravaStatBar(
                                    value = cur.toFloat(),
                                    maxValue = obj.targetCount.toFloat(),
                                    color = if (cur >= obj.targetCount) AstravaEmerald else AstravaCyan,
                                    height = 4.dp
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Reward: +${q.def.xpReward} XP · +${q.def.goldReward}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = AstravaGold
                            )
                        }
                    }
                }
            }
        }
    }
}
