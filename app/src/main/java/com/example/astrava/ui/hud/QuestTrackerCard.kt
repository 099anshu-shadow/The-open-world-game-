package com.example.astrava.ui.hud

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrava.game.quests.QuestStateEntry
import com.example.astrava.state.SideQuestSummaryUi
import com.example.astrava.ui.components.QuestRankBadge
import com.example.ui.theme.AstravaCyan
import com.example.ui.theme.AstravaGold
import com.example.ui.theme.AstravaObsidian
import com.example.ui.theme.AstravaTextMuted
import com.example.ui.theme.AstravaTextPrimary

/**
 * Collapsible left-side quest tracker displaying the tracked Main Story quest
 * with static 1★–5★ rank badge, active objective progress, live distance in meters,
 * and an optional compact side quest summary row.
 */
@Composable
fun QuestTrackerCard(
    trackedQuest: QuestStateEntry?,
    distanceMeters: Int,
    sideQuestSummary: SideQuestSummaryUi?,
    onOpenQuests: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMain = trackedQuest?.takeIf { !it.isCompleted }
    val nextObj = activeMain?.def?.objectives?.firstOrNull {
        (activeMain.objectiveCounts[it.id] ?: 0) < it.targetCount
    }
    if (activeMain == null && sideQuestSummary == null) return

    var expanded by rememberSaveable { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AstravaObsidian.copy(alpha = 0.68f),
        border = BorderStroke(0.9.dp, AstravaGold.copy(alpha = 0.45f)),
        modifier = modifier
            .widthIn(min = 180.dp, max = 236.dp)
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .testTag("hud_quest_tracker")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row with expand/collapse toggle (48.dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenQuests() }
                    .padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activeMain != null) Icons.Rounded.GpsFixed else Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = if (activeMain != null) AstravaGold else AstravaCyan,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = activeMain?.def?.title ?: sideQuestSummary?.title.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (activeMain != null) AstravaGold else AstravaCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (activeMain != null && nextObj != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuestRankBadge(rank = activeMain.rank)
                            if (distanceMeters > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstravaGold.copy(alpha = 0.16f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${distanceMeters}m",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AstravaGold
                                    )
                                }
                            }
                        }
                    }
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("quest_tracker_toggle")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse quest tracker" else "Expand quest tracker",
                        tint = AstravaTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expanded objective detail & optional side quest summary
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenQuests() }
                        .padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (activeMain != null && nextObj != null) {
                        val done = activeMain.objectiveCounts[nextObj.id] ?: 0
                        Text(
                            text = "${nextObj.description} ($done/${nextObj.targetCount})",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = AstravaTextPrimary.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (sideQuestSummary != null) {
                        HorizontalDivider(color = AstravaTextMuted.copy(alpha = 0.22f), thickness = 0.6.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = AstravaCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = sideQuestSummary.starsLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AstravaCyan
                            )
                            Text(
                                text = sideQuestSummary.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AstravaTextPrimary.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (sideQuestSummary.objectiveText.isNotBlank()) {
                            Text(
                                text = sideQuestSummary.objectiveText,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = AstravaTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
