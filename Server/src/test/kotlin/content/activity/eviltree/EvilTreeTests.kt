package content.activity.eviltree

import TestUtils
import com.google.gson.JsonObject
import content.global.activity.eviltree.EvilTreeRewards
import content.global.activity.eviltree.EvilTreeSite
import content.global.activity.eviltree.EvilTreeType
import content.global.activity.eviltree.TreeHint
import content.global.bots.EvilTreeBot
import core.ServerStore
import core.api.addItem
import core.api.amountInInventory
import core.net.packet.QuickChat
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Items

class EvilTreeTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun revisitingTheSameTreeShouldNotUseAnotherDailyAttempt() {
        TestUtils.getMockPlayer("et-limit").use { p ->
            val accounts = ServerStore.getArchive("evil-tree-players")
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
    fun playersTakePriorityAndAnUnattendedTreeGetsNoHelpers() {
        val attendance = listOf(0, 1, 2, 3, 4, 2, 1, 0)
        assertEquals(listOf(0, 2, 1, 0, 0, 1, 2, 0), attendance.map { EvilTreeBot.helpersNeeded(it) })
    }

    @Test
    fun hintsAlwaysLeaveAtLeastTwoPossibleSites() {
        val sites = EvilTreeSite.values()
        assertEquals(26, sites.map { it.x to it.y }.distinct().size)
        for (hint in TreeHint.values()) {
            assertTrue(sites.count { hint in it.hints } >= 2, hint.name)
        }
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
