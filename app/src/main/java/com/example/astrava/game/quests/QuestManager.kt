package com.example.astrava.game.quests

import com.example.astrava.data.models.QuestDef
import com.example.astrava.data.models.QuestRank
import com.example.astrava.data.story.StoryData
import com.example.astrava.persistence.QuestProgressEntity

data class QuestStateEntry(
    val def: QuestDef,
    val objectiveCounts: Map<String, Int>,
    val isCompleted: Boolean,
    val rank: QuestRank
)

/**
 * Manages authored quest progression using static designed 1★–5★ difficulty ratings
 * per the ASTRAVA Game Design Pack v1.0 (displayed before and after completion).
 */
class QuestManager {
    private val progressMap = mutableMapOf<String, MutableMap<String, Int>>()
    private val completedSet = mutableSetOf<String>()

    var trackedQuestId: String = StoryData.QUESTS.first().id

    fun loadFromEntities(entities: List<QuestProgressEntity>) {
        progressMap.clear()
        completedSet.clear()
        for (entity in entities) {
            val map = mutableMapOf<String, Int>()
            if (entity.progressJson.isNotBlank()) {
                entity.progressJson.split(";").forEach { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        map[parts[0]] = parts[1].toIntOrNull() ?: 0
                    }
                }
            }
            progressMap[entity.questId] = map
            if (entity.isCompleted) completedSet.add(entity.questId)
        }
    }

    fun toEntities(): List<QuestProgressEntity> {
        return StoryData.QUESTS.map { q ->
            val counts = progressMap[q.id].orEmpty()
            val encoded = counts.entries.joinToString(";") { "${it.key}:${it.value}" }
            QuestProgressEntity(
                questId = q.id,
                progressJson = encoded,
                isCompleted = q.id in completedSet,
                rankLabel = q.difficultyStars.name
            )
        }
    }

    fun reset() {
        progressMap.clear()
        completedSet.clear()
        trackedQuestId = StoryData.QUESTS.first().id
    }

    /**
     * Advances matching quest objectives. Returns newly completed QuestDef + static authored QuestRank pairs.
     */
    fun notifyEvent(triggerKey: String): List<Pair<QuestDef, QuestRank>> {
        val completedNow = mutableListOf<Pair<QuestDef, QuestRank>>()
        for (quest in StoryData.QUESTS) {
            if (quest.id in completedSet) continue
            val map = progressMap.getOrPut(quest.id) { mutableMapOf() }
            var changed = false
            for (obj in quest.objectives) {
                val match = obj.triggerKey == triggerKey ||
                    (obj.triggerKey == "collect_any_shard" && triggerKey.startsWith("collect_"))
                if (match) {
                    val cur = map[obj.id] ?: 0
                    if (cur < obj.targetCount) {
                        map[obj.id] = cur + 1
                        changed = true
                    }
                }
            }
            if (changed) {
                val allDone = quest.objectives.all { (map[it.id] ?: 0) >= it.targetCount }
                if (allDone) {
                    completedSet.add(quest.id)
                    completedNow.add(quest to quest.difficultyStars)
                    if (trackedQuestId == quest.id) {
                        val next = StoryData.QUESTS.firstOrNull { it.id !in completedSet }
                        if (next != null) trackedQuestId = next.id
                    }
                }
            }
        }
        return completedNow
    }

    fun getAllStates(): List<QuestStateEntry> {
        return StoryData.QUESTS.map { q ->
            QuestStateEntry(
                def = q,
                objectiveCounts = progressMap[q.id].orEmpty(),
                isCompleted = q.id in completedSet,
                rank = q.difficultyStars
            )
        }
    }

    fun getTracked(): QuestStateEntry {
        val all = getAllStates()
        return all.firstOrNull { it.def.id == trackedQuestId } ?: all.first()
    }
}
