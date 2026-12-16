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
    fun restoredFiresShouldLeaveApproachesOpenAndDisappearWhenTheGuideStops() {
        val site = EvilTreeSite.DRAYNOR_WILLOWS
        val centre = checkNotNull(site.clearing())
        val now = System.currentTimeMillis()
        val owner = "et-fire"
        val data = JsonObject().apply {
            addProperty("id", now)
            addProperty("stage", 5)
            addProperty("mature", now)
            addProperty("hp", 1)
            addProperty("site", site.name)
            addProperty("type", EvilTreeType.MAPLE.typeId)
            addProperty("x", centre.x)
            addProperty("y", centre.y)
            add("fires", JsonObject().apply { repeat(8) { addProperty(it.toString(), owner) } })
        }
        val event = EvilTreeEvent(data)
        val archive = ServerStore.getArchive("evil-tree")
        val accounts = ServerStore.getArchive("daily-evil-tree")
        val previous = accounts.remove(owner)
        val next = archive.remove("next")
        try {
            assertFalse(event.update(now))
            val guide = RegionManager.getLocalNpcs(centre, 5).single { it.id == NPCs.EVILTREE_LEPRECHAUN_RUN_419 }
            assertTrue(guide.isWalks)
            assertEquals(EvilTreeSite.guideTile(centre), guide.location)
            assertEquals(EvilTreeSite.arrivalTile(centre), event.landing())
            val fires = listOf(-1, 1).flatMap { d ->
                listOf(d to 2, 2 to d, d to -2, -2 to d).map { (x, y) -> centre.transform(x, y, 0) }
            }
            for ((index, loc) in fires.withIndex()) {
                val fire = checkNotNull(RegionManager.getObject(loc))
                assertEquals(Scenery.FIRE_11425, fire.id)
                assertEquals(4, fire.type)
                assertEquals((index + 3) % 4, fire.rotation)
                assertFalse(RegionManager.isClipped(loc))
            }
            assertFalse(event.update(now + 6000))
            assertEquals(NPCs.EVILTREE_LEPRECHAUN_418, guide.id)
            assertFalse(guide.isWalks)
            for (loc in fires) assertNull(RegionManager.getObject(loc))
        } finally {
            event.update(now + 6000 + EvilTree.REMAINS_MS)
            archive.remove("next")
            if (next != null) archive.add("next", next)
            accounts.remove(owner)
            if (previous != null) accounts.add(owner, previous)
        }
    }

    @Test
    fun helpersStayAfterThePlayerLeavesUntilTheTreeFalls() {
        val data = JsonObject().apply {
            addProperty("stage", 5)
            addProperty("site", EvilTreeSite.DRAYNOR_WILLOWS.name)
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
