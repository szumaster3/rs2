package content.activity.evil_tree

import TestUtils
import com.google.gson.JsonObject
import content.global.activity.evil_tree.EvilTree
import content.global.activity.evil_tree.EvilTreeDialogue
import content.global.activity.evil_tree.EvilTreeEvent
import content.global.activity.evil_tree.EvilTreeRewards
import content.global.activity.evil_tree.EvilTreeSite
import content.global.activity.evil_tree.EvilTreeType
import content.global.activity.evil_tree.WoodcuttingBonus
import content.global.activity.evil_tree.timer.EvilTreeBonusTimer
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.ServerStore
import core.api.addItem
import core.api.amountInInventory
import core.api.hasTimerActive
import core.game.node.entity.npc.NPC
import core.game.system.timer.TimerRegistry
import core.game.world.GameWorld
import core.tools.secondsToTicks
import core.tools.minutesToTicks
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

class EvilTreeBonusTimerTests {
    init {
        TestUtils.preTestSetup()
        val timer = EvilTreeBonusTimer()
        if (timer.identifier !in TimerRegistry.timerMap) TimerRegistry.registerTimer(timer)
    }

    @Test fun repeatedRewardsShouldExtendOneSessionTimer() {
        TestUtils.getMockPlayer("et-bonus").use { p ->
            WoodcuttingBonus.grant(p, 120)
            val timer = requireNotNull(p.timers.getTimer<EvilTreeBonusTimer>())
            WoodcuttingBonus.grant(p, 60)
            Assertions.assertSame(timer, p.timers.getTimer<EvilTreeBonusTimer>())
            Assertions.assertEquals(secondsToTicks(180), timer.ticksLeft)
            val saved = JsonObject()
            p.timers.saveTimers(saved)
            Assertions.assertFalse(saved.has(timer.identifier))
        }
    }

    @Test fun treeShouldSettleOnceAndKeepLateRewardUntilThereIsRoom() {
        TestUtils.getMockPlayer("et-reload").use { p ->
            val nextSpawnAt = EvilTree::class.java.getDeclaredField("nextSpawnAt").apply { isAccessible = true }
            val next = nextSpawnAt.getInt(EvilTree)
            val accounts = ServerStore.getArchive("daily-evil-tree")
            val key = p.username.lowercase()
            val previous = accounts.remove(key)
            val pendingField = EvilTreeRewards::class.java.getDeclaredField("pendingRewards").apply { isAccessible = true }
            val pending = pendingField.get(EvilTreeRewards) as JsonObject
            val previousPending = pending.remove(key)
            val originalTicks = GameWorld.ticks
            try {
                val site = EvilTreeSite.DRAYNOR_WILLOWS
                val start = GameWorld.ticks
                val data = JsonObject().apply {
                    addProperty("location", site.displayName)
                    addProperty("type", EvilTreeType.NORMAL.typeId)
                    addProperty("stage", 0)
                    addProperty("health", 10000)
                }
                val event = testTree(data, 42L)
                Assertions.assertTrue(event.join(p))
                // Seed contribution without simulating thousands of chopping actions.
                val participants = EvilTreeEvent::class.java.getDeclaredField("participants").apply { isAccessible = true }
                (participants.get(event) as JsonObject).addProperty(key, 100)
                val died = start + minutesToTicks(35)
                val now = start + minutesToTicks(60)
                GameWorld.ticks = now
                Assertions.assertTrue(event.update(now))
                Assertions.assertEquals(6, data.get("stage").asInt)
                Assertions.assertEquals(0, data.get("health").asInt)
                Assertions.assertEquals(died + minutesToTicks(120), nextSpawnAt.getInt(EvilTree))
                Assertions.assertEquals(setOf("location", "type", "stage", "health"), data.keySet())

                p.inventory.clear()
                repeat(28) { addItem(p, Items.LOGS_1511) }
                EvilTreeRewards.claim(p)
                Assertions.assertFalse(hasTimerActive<EvilTreeBonusTimer>(p))
                p.inventory.clear()
                val chat = p.dialogueInterpreter
                chat.open(EvilTreeDialogue(), NPC(NPCs.EVILTREE_LEPRECHAUN_418, p.location))
                chat.handle(p.interfaceManager.chatbox!!.id, 1)
                chat.handle(p.interfaceManager.chatbox!!.id, 5)
                Assertions.assertEquals(Components.OBJBOX_519, p.interfaceManager.chatbox!!.id)
                chat.close()
                val timer = requireNotNull(p.timers.getTimer<EvilTreeBonusTimer>())
                Assertions.assertEquals(secondsToTicks(180), timer.ticksLeft)
                Assertions.assertTrue(event.update(now))
                EvilTreeRewards.claim(p)
                Assertions.assertEquals(EvilTreeType.NORMAL.coins, amountInInventory(p, Items.COINS_995))
                Assertions.assertEquals(secondsToTicks(180), timer.ticksLeft)
            } finally {
                accounts.remove(key)
                if (previous != null) accounts.add(key, previous)
                pending.remove(key)
                if (previousPending != null) pending.add(key, previousPending)
                GameWorld.ticks = originalTicks
                nextSpawnAt.setInt(EvilTree, next)
            }
        }
    }

    @Test fun bonusShouldExpireDuringDialogue() {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("et-expiry").use { p ->
                WoodcuttingBonus.grant(p, 3)
                p.timers.processTimers()
                p.dialogueInterpreter.sendDialogue("Please continue.")
                repeat(secondsToTicks(3) - 1) {
                    GameWorld.ticks++
                    p.timers.processTimers()
                }
                Assertions.assertTrue(hasTimerActive<EvilTreeBonusTimer>(p))
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertFalse(hasTimerActive<EvilTreeBonusTimer>(p))
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    @Test fun bonusShouldOnlyCoverTheSixOrdinaryTreeTypes() {
        TestUtils.getMockPlayer("et-trees").use { p ->
            Assertions.assertFalse(WoodcuttingBonus.active(p, WoodcuttingNode.STANDARD_TREE_1))
            WoodcuttingBonus.grant(p, 120)
            val supportedTrees = listOf(WoodcuttingNode.STANDARD_TREE_1, WoodcuttingNode.OAK_TREE_1, WoodcuttingNode.WILLOW_TREE_1, WoodcuttingNode.MAPLE_TREE_1, WoodcuttingNode.YEW, WoodcuttingNode.MAGIC_TREE_1)
            for (tree in supportedTrees) {
                Assertions.assertTrue(WoodcuttingBonus.active(p, tree), "Expected bonus for $tree")
            }
            val unsupportedTrees = listOf(WoodcuttingNode.OAK_TREE_4, WoodcuttingNode.TEAK_1, WoodcuttingNode.DEAD_TREE_1)
            for (tree in unsupportedTrees) {
                Assertions.assertFalse(WoodcuttingBonus.active(p, tree), "Unexpected bonus for $tree")
            }
        }
    }
}
