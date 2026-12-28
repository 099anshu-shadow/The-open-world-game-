package com.example

import com.example.astrava.data.blueprint.BlueprintCodexData
import com.example.astrava.data.models.ElementType
import com.example.astrava.data.models.LockedMode
import com.example.astrava.data.models.ProfessionType
import com.example.astrava.data.models.QuestRank
import com.example.astrava.data.models.RegionId
import com.example.astrava.data.models.WeaponSlot
import com.example.astrava.data.regions.RegionData
import com.example.astrava.data.story.StoryData
import com.example.astrava.game.combat.ElementSystem
import com.example.astrava.game.physics.CollisionSystem
import com.example.astrava.game.quests.QuestManager
import com.example.astrava.game.world.WorldManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun elementReactionsWorkForPairs() {
        val melt = ElementSystem.checkReaction(ElementType.CRYO, ElementType.PYRO)
        assertNotNull(melt)
        assertEquals("MELT!", melt!!.name)

        val eclipse = ElementSystem.checkReaction(ElementType.SOLAR, ElementType.VOID)
        assertNotNull(eclipse)
        assertEquals("ECLIPSE!", eclipse!!.name)

        val voidSurge = ElementSystem.checkReaction(ElementType.VOID, ElementType.HYDRO)
        assertNotNull(voidSurge)
        assertEquals("VOID SURGE!", voidSurge!!.name)
    }

    @Test
    fun worldManagerStreamsNeighborsAndClampsHeight() {
        val world = WorldManager()
        val valley = world.switchRegion(RegionId.GREEN_VALLEY)
        assertTrue(RegionId.GREEN_VALLEY in world.loadedRegionIds)
        assertTrue(valley.neighbors.all { it in world.loadedRegionIds })

        val sky = world.switchRegion(RegionId.SKY_KINGDOM)
        assertTrue(RegionId.SKY_KINGDOM in world.loadedRegionIds)
        val h = world.sampleHeight(sky.id, 0f, 0f)
        assertTrue(h.isFinite())
    }

    @Test
    fun collisionClampsPlayerInsideRegionBounds() {
        val collision = CollisionSystem()
        val region = RegionData.GREEN_VALLEY
        val (rx, rz) = collision.resolvePlayerBoundsAndProps(region, 999f, -999f)
        assertTrue(rx <= region.halfSize)
        assertTrue(rz >= -region.halfSize)
    }

    @Test
    fun questManagerUsesStaticAuthoredDifficultyStars() {
        val qm = QuestManager()
        val ch1Before = qm.getAllStates().first { it.def.id == "q_ch1_valley" }
        assertEquals(ch1Before.def.difficultyStars, ch1Before.rank)
        assertFalse(ch1Before.isCompleted)

        qm.notifyEvent("talk_lily_intro")
        qm.notifyEvent("kill_SHADOW_WOLF")
        qm.notifyEvent("kill_SHADOW_WOLF")
        val done = qm.notifyEvent("kill_SHADOW_WOLF_ALPHA")
        assertEquals(1, done.size)
        assertEquals("q_ch1_valley", done.first().first.id)
        assertEquals(ch1Before.def.difficultyStars, done.first().second)
    }

    @Test
    fun designPackCanonProfessionsLegacyRemapAndCodexGating() {
        assertEquals(5, QuestRank.entries.size)
        assertEquals(1, QuestRank.ONE_STAR.stars)
        assertEquals(5, QuestRank.FIVE_STARS.stars)
        assertEquals(QuestRank.FIVE_STARS, QuestRank.fromStorage("5"))

        val expectedProfessions = listOf(
            "Blacksmith", "Farmer", "Merchant", "Fisherman",
            "Explorer", "Hunter", "Treasure Hunter", "Adventurer"
        )
        assertEquals(expectedProfessions, ProfessionType.entries.map { it.displayName })

        // Verify non-destructive legacy profession remapping
        assertEquals(ProfessionType.BLACKSMITH, ProfessionType.fromId("smith"))
        assertEquals(ProfessionType.FISHERMAN, ProfessionType.fromId("fisher"))
        assertEquals(ProfessionType.FARMER, ProfessionType.fromId("cook"))
        assertEquals(ProfessionType.MERCHANT, ProfessionType.fromId("alchemist"))
        assertEquals(ProfessionType.EXPLORER, ProfessionType.fromId("miner"))
        assertEquals(ProfessionType.TREASURE_HUNTER, ProfessionType.fromId("tailor"))

        assertEquals(listOf(LockedMode.NONE, LockedMode.STORY, LockedMode.NORMAL_LIFE), LockedMode.entries)

        assertEquals(5, BlueprintCodexData.STORY_ROLES.size)
        assertEquals(7, BlueprintCodexData.NARRATIVE_ARCS.size)
        assertEquals(5, BlueprintCodexData.TIMELINE_EPOCHS.size)

        // Verify Lily late-game spoiler gating
        val earlyLily = BlueprintCodexData.lilyEntries(emptySet())
        assertEquals(3, earlyLily.size)
        assertFalse(earlyLily[0].isSpoilerLocked)
        assertTrue(earlyLily[2].isSpoilerLocked)

        val endgameLily = BlueprintCodexData.lilyEntries(setOf("defeated_sky_boss"))
        assertFalse(endgameLily[2].isSpoilerLocked)

        // Verify dual weapon slots exist in StoryData
        assertTrue(StoryData.ITEMS.any { it.weaponSlot == WeaponSlot.SIGNATURE })
        assertTrue(StoryData.ITEMS.any { it.weaponSlot == WeaponSlot.SPECIAL })
    }
}
