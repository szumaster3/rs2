package content.activity.evil_tree

import TestUtils
import com.google.gson.JsonObject
import content.global.activity.evil_tree.*
import content.global.activity.evil_tree.EvilTreeDialogue
import content.global.activity.evil_tree.EvilTreeRewardDialogue
import content.global.activity.evil_tree.EvilTreeSite
import content.global.activity.evil_tree.EvilTreeType
import core.api.addItem
import core.api.amountInInventory
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import core.tools.minutesToTicks
import core.tools.secondsToTicks
import core.game.world.GameWorld
import core.ServerStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

class EvilTreeDialogueTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun borrowingBothTwiceShouldOnlyGiveMissingTools() {
        TestUtils.getMockPlayer("et-guide").use { p ->
            p.inventory.clear()
            val chat = p.dialogueInterpreter
            fun click(button: Int = 1) = chat.handle(p.interfaceManager.chatbox!!.id, button)
            chat.open(EvilTreeDialogue(), NPC(NPCs.EVILTREE_LEPRECHAUN_RUN_419, p.location))
            click()
            assertEquals(5, chat.activeTopics.size)
            repeat(2) { attempt ->
                click(5) // Can I borrow some tools?
                click()
                click()
                assertEquals("Both", chat.activeTopics[2].text)
                click(4)
                if (attempt == 0) {
                    click()
                    assertEquals(Components.OBJBOX_519, p.interfaceManager.chatbox!!.id)
                    click()
                    click()
                    assertEquals(Components.OBJBOX_519, p.interfaceManager.chatbox!!.id)
                } else click()
                click()
                assertEquals("How can I help?", chat.activeTopics[2].text)
            }
            assertEquals(1, amountInInventory(p, Items.BRONZE_HATCHET_1351))
            assertEquals(1, amountInInventory(p, Items.TINDERBOX_590))
            addItem(p, Items.EVIL_TREE_KINDLING_14666, 4)
            chat.close()
            chat.open(EvilTreeDialogue(), NPC(NPCs.EVILTREE_LEPRECHAUN_418, p.location))
            click()
            click(2 + chat.activeTopics.indexOfFirst { it.text.startsWith("Sell") })
            assertEquals(100, amountInInventory(p, Items.COINS_995))
            click()
            assertEquals("Will there be another Evil Tree?", chat.activeTopics[2].text)
        }
    }

    @Test fun saplingCanMatureWhileAskingAboutGrowth() {
        TestUtils.getMockPlayer("et-sapling").use { p ->
            val data = JsonObject().apply {
                addProperty("type", EvilTreeType.NORMAL.typeId)
                addProperty("location", EvilTreeSite.DRAYNOR_WILLOWS.displayName)
            }
            val tree = testTree(data)
            val now = GameWorld.ticks
            val guide = EvilTreeLeprechaunNPC(tree).apply { location = p.location }
            val file = EvilTreeDialogue()
            val chat = p.dialogueInterpreter
            fun click(button: Int = 1) = chat.handle(p.interfaceManager.chatbox!!.id, button)
            chat.open(file, guide)
            click()
            assertEquals("How do I nurture it?", chat.activeTopics[2].text)
            click(4)
            click()
            click()
            tree.growth.update(now + minutesToTicks(5)) {}
            click()
            click()
            assertEquals(END_DIALOGUE, file.stage)
            click()
            chat.open(EvilTreeDialogue(), guide)
            click()
            assertEquals("How can I help?", chat.activeTopics[2].text)
            click(4)
            repeat(5) { click() }
            assertEquals("Yes", chat.activeTopics.first().text)
            click(2)
            click()
            assertEquals("How long will this take?", chat.activeTopics.last().text)
            click(6)
            click()
            click()
            assertEquals("How can I help?", chat.activeTopics[2].text)
        }
    }

    @Test fun overheadShouldFollowLiveHealthAndOnlyRunDuringTheFight() {
        val data = JsonObject().apply {
            addProperty("type", EvilTreeType.NORMAL.typeId)
            addProperty("location", EvilTreeSite.DRAYNOR_WILLOWS.displayName)
        }
        val guide = EvilTreeLeprechaunNPC(testTree(data))
        assertNull(guide.nextOverhead(0))
        data.addProperty("stage", 5)
        data.addProperty("health", 2501)
        assertNull(guide.nextOverhead(secondsToTicks(1)))
        assertNull(guide.nextOverhead(secondsToTicks(1) + secondsToTicks(20) - 1))
        assertTrue(guide.nextOverhead(secondsToTicks(1) + secondsToTicks(40)) in listOf("Why does this always 'appen to me?!", "Ooh! 'E's a nasty one!"))
        data.addProperty("health", 2500)
        assertNull(guide.nextOverhead(secondsToTicks(1) + secondsToTicks(40) + 1))
        assertTrue(guide.nextOverhead(secondsToTicks(1) + 2 * secondsToTicks(40)) in listOf(
            "Don't stop choppin'!", "It's on its last legs! I mean... roots!", "The end is nigh!", "You can do it!",
        ))
        data.addProperty("stage", 6)
        assertNull(guide.nextOverhead(secondsToTicks(121)))
    }

    @Test fun inspectShouldShowRequirementsThenProgressWithoutJoining() {
        TestUtils.getMockPlayer("et-inspect").use { p ->
            val data = JsonObject().apply {
                addProperty("stage", 5)
                addProperty("type", EvilTreeType.ELDER.typeId)
                addProperty("location", EvilTreeSite.LUMBRIDGE_WALL.displayName)
                addProperty("health", 999)
            }
            testTree(data).inspect(p)
            assertEquals(212, p.interfaceManager.chatbox!!.id)
            val next = p.dialogueInterpreter.actions.single()
            p.interfaceManager.closeChatbox()
            next.handle(p, 1)
            assertEquals(211, p.interfaceManager.chatbox!!.id)
            assertTrue(p.dialogueInterpreter.actions.isEmpty())
            assertTrue(!data.has("participants"))
            assertTrue(!ServerStore.getArchive("daily-evil-tree").has(p.username.lowercase()))
        }
    }

    @Test fun rewardShouldShowLogsThenTwoNpcPagesAndThePlayerReply() {
        TestUtils.getMockPlayer("et-stump").use { p ->
            val file = EvilTreeRewardDialogue(Items.MAPLE_LOGS_1517, 23, Items.BIRDS_NEST_5073, 193, 240, true)
            p.dialogueInterpreter.open(file)
            assertEquals(Components.OBJBOX_519, p.interfaceManager.chatbox!!.id)
            for (stage in listOf(2, 3, END_DIALOGUE)) {
                p.dialogueInterpreter.handle(p.interfaceManager.chatbox!!.id, 1)
                assertEquals(stage, file.stage)
            }
        }
    }
}
