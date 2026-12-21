package content.activity.eviltree

import TestUtils
import com.google.gson.JsonObject
import content.global.activity.eviltree.EvilTreeRewards
import content.global.activity.eviltree.EvilTreeSite
import content.global.activity.eviltree.EvilTreeType
import content.global.activity.eviltree.TreeHint
import content.global.activity.eviltree.EvilTreeEvent
import content.global.activity.eviltree.EvilTree
import core.game.world.map.RegionManager
import core.ServerStore
import core.api.addItem
import core.api.amountInInventory
import core.net.packet.QuickChat
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class EvilTreeTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun revisitingTheSameTreeShouldNotUseAnotherDailyAttempt() {
        TestUtils.getMockPlayer("et-limit").use { p ->
            val accounts = ServerStore.getArchive("daily-evil-tree")
            val key = p.username.lowercase()
            val previous = accounts.remove(key)
            try {
                EvilTreeRewards.login(p)
                val first = JsonObject()
                val music = p.musicPlayer.currentMusicId
                assertTrue(EvilTreeRewards.join(p, first))
                assertEquals(music, p.musicPlayer.currentMusicId)
                assertTrue(EvilTreeRewards.join(p, first))
                assertTrue(EvilTreeRewards.join(p, JsonObject()))
                EvilTreeRewards.login(p)
                assertFalse(EvilTreeRewards.join(p, JsonObject()))
                assertTrue(EvilTreeRewards.join(p, first))
            } finally {
                accounts.remove(key)
                if (previous != null) accounts.add(key, previous)
            }
        }
    }

    @Test fun everySiteShouldHaveRoomForTheTreeRootsAndArrival() {
        val unavailable = EvilTreeSite.values().filter { it.clearing() == null }
        assertTrue(unavailable.isEmpty(), "No clearing found at $unavailable")
    }

    @Test fun mcGruborsWoodShouldHaveSeparateGuideAndArrivalTilesOutsideTheClearing() {
        val centre = checkNotNull(EvilTreeSite.MCGRUBORS_WOOD.clearing())
        val guide = checkNotNull(EvilTreeSite.guideTile(centre))
        val arrival = checkNotNull(EvilTreeSite.arrivalTile(centre))
        assertFalse(guide == arrival)
        for (tile in listOf(guide, arrival)) {
            assertFalse(tile.withinMaxnormDistance(centre, 2))
            assertTrue(tile.withinMaxnormDistance(centre, 3))
            assertTrue(EvilTreeSite.free(tile))
        }
    }

    @Test fun quickChatShouldEncodeTheSixEvilTreePhrasesFromCategory182() {
        TestUtils.getMockPlayer("et-chat").use { p ->
            for (id in listOf(642, 939)) {
                assertArrayEquals(byteArrayOf((id shr 8).toByte(), id.toByte()), QuickChat.encode(p, id, byteArrayOf()))
            }
            // Elder, Lumbridge, 50% health and 90% reward in the 578 list dialogs.
            for ((id, option) in listOf(924 to 6, 937 to 32, 938 to 5, 940 to 1)) {
                val input = byteArrayOf(0, option.toByte())
                assertArrayEquals(byteArrayOf((id shr 8).toByte(), id.toByte()) + input, QuickChat.encode(p, id, input))
            }
            assertNull(QuickChat.encode(p, 924, byteArrayOf(0, 7)))
        }
    }

    @Test fun helpersShouldNotEnterTheRewardList() {
        TestUtils.getMockPlayer("et-helper", isBot = true).use { p ->
            val participants = JsonObject()
            assertFalse(EvilTreeRewards.join(p, participants))
            assertEquals(0, participants.size())
        }
    }

    @Test fun sellingKindlingShouldPayOnceForTheEntireStack() {
        TestUtils.getMockPlayer("et-kindling").use { p ->
            p.inventory.clear()
            addItem(p, Items.EVIL_TREE_KINDLING_14666, 4)
            EvilTreeRewards.sell(p)
            assertEquals(0, amountInInventory(p, Items.EVIL_TREE_KINDLING_14666))
            assertEquals(100, amountInInventory(p, Items.COINS_995))
            EvilTreeRewards.sell(p)
            assertEquals(100, amountInInventory(p, Items.COINS_995))
        }
    }

    @Test
    fun helpersStayAfterThePlayerLeavesUntilTheTreeFalls() {
        val data = JsonObject().apply {
            addProperty("stage", 5)
            addProperty("location", EvilTreeSite.DRAYNOR_WILLOWS.displayName)
            addProperty("type", EvilTreeType.MAPLE.typeId)
        }
        val event = EvilTreeEvent(data)
        assertEquals(0, event.helperCount)
        TestUtils.getMockPlayer("et-ai", isBot = true).use { event.startCutting(it) }
        assertEquals(0, event.helperCount)
        TestUtils.getMockPlayer("et-cutter").use { event.startCutting(it) }
        assertEquals(3, event.helperCount)
        assertEquals(3, EvilTreeEvent(data).helperCount)
        data.addProperty("stage", 6)
        assertEquals(0, event.helperCount)
    }

    @Test
    fun hintsAlwaysLeaveAtLeastTwoPossibleSites() {
        val sites = EvilTreeSite.values()
        assertEquals(26, sites.map { it.x to it.y }.distinct().size)
        for (hint in TreeHint.values()) {
            assertTrue(sites.count { hint in it.hints } >= 2, hint.name)
        }
    }

    @Test fun savedTreeTypesShouldUseStableNumericIds() {
        val types = listOf(
            EvilTreeType.NORMAL, EvilTreeType.OAK, EvilTreeType.WILLOW,
            EvilTreeType.MAPLE, EvilTreeType.YEW, EvilTreeType.MAGIC, EvilTreeType.ELDER,
        )
        for ((id, type) in types.withIndex()) {
            assertEquals(id, type.typeId)
            val data = JsonObject().apply { addProperty("type", type.typeId) }
            assertEquals(type, EvilTreeType.read(data))
        }
        for (value in listOf("NORMAL", "0")) {
            val data = JsonObject().apply { addProperty("type", value) }
            assertThrows(IllegalArgumentException::class.java) { EvilTreeType.read(data) }
        }
        val unknown = JsonObject().apply { addProperty("type", 7) }
        assertThrows(IllegalArgumentException::class.java) { EvilTreeType.read(unknown) }
    }

    @Test
    fun allTreeStagesHaveDistinctInteractionTargets() {
        val types = EvilTreeType.values()
        assertEquals(7, types.size)
        assertTrue(types.all { it.models.size == 3 })
        val ids = EvilTreeType.growth + EvilTreeType.roots + EvilTreeType.trunks +
            types.map { it.fallen }.toIntArray()
        assertEquals(37, ids.size)
        assertEquals(ids.size, ids.distinct().size)
    }
}
