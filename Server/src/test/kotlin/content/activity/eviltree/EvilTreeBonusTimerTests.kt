package content.activity.eviltree

import TestUtils
import com.google.gson.JsonObject
import content.global.activity.eviltree.EvilTree
import content.global.activity.eviltree.EvilTreeDialogue
import content.global.activity.eviltree.EvilTreeEvent
import content.global.activity.eviltree.EvilTreeGrowth
import content.global.activity.eviltree.EvilTreeRewards
import content.global.activity.eviltree.EvilTreeSite
import content.global.activity.eviltree.EvilTreeType
import content.global.activity.eviltree.WoodcuttingBonus
import content.global.activity.eviltree.timer.EvilTreeBonusTimer
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.ServerStore
import core.api.addItem
import core.api.amountInInventory
import core.api.hasTimerActive
import core.game.node.entity.npc.NPC
import core.game.system.timer.TimerRegistry
import core.game.world.GameWorld
import core.tools.secondsToTicks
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

    @Test fun restoredTreeShouldSettleOnceAndKeepLateRewardUntilThereIsRoom() {
        TestUtils.getMockPlayer("et-reload").use { p ->
            val nextSpawnAt = EvilTree::class.java.getDeclaredField("nextSpawnAt").apply { isAccessible = true }
            val next = nextSpawnAt.getLong(EvilTree)
            val accounts = ServerStore.getArchive("daily-evil-tree")
            val key = p.username.lowercase()
            val previous = accounts.remove(key)
            try {
                val site = EvilTreeSite.DRAYNOR_WILLOWS
                val start = System.currentTimeMillis() - 3_600_000L
                val data = JsonObject().apply {
                    addProperty("location", site.displayName)
                    addProperty("type", EvilTreeType.NORMAL.typeId)
                    addProperty("stage", 0)
                    addProperty("health", 10000)
                    addProperty("x", site.x)
                    addProperty("y", site.y)
                    add("participants", JsonObject().apply { addProperty(key, 100) })
                }
                EvilTreeGrowth(data).start(start)
                val now = start + 3_600_000L
                Assertions.assertTrue(EvilTreeEvent(data).update(now))
                val died = start + 300_000L + 1_800_000L
                Assertions.assertEquals(died, data.get("diedAt").asLong)
                Assertions.assertEquals(died + EvilTree.INTERVAL, nextSpawnAt.getLong(EvilTree))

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
                Assertions.assertTrue(EvilTreeEvent(data).update(now))
                EvilTreeRewards.claim(p)
                Assertions.assertEquals(EvilTreeType.NORMAL.coins, amountInInventory(p, Items.COINS_995))
                Assertions.assertEquals(secondsToTicks(180), timer.ticksLeft)
            } finally {
                accounts.remove(key)
                if (previous != null) accounts.add(key, previous)
                nextSpawnAt.setLong(EvilTree, next)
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
            for (tree in listOf(WoodcuttingNode.STANDARD_TREE_1, WoodcuttingNode.OAK_TREE_1,
                WoodcuttingNode.WILLOW_TREE_1, WoodcuttingNode.MAPLE_TREE_1,
                WoodcuttingNode.YEW, WoodcuttingNode.MAGIC_TREE_1)) {
                Assertions.assertTrue(WoodcuttingBonus.active(p, tree), tree.name)
            }
            Assertions.assertFalse(WoodcuttingBonus.active(p, WoodcuttingNode.OAK_TREE_4))
            Assertions.assertFalse(WoodcuttingBonus.active(p, WoodcuttingNode.TEAK_1))
            Assertions.assertFalse(WoodcuttingBonus.active(p, WoodcuttingNode.DEAD_TREE_1))
        }
    }
}
