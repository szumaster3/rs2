package content.activity.eviltree

import TestUtils
import content.global.activity.eviltree.EvilTreeDialogue
import content.global.activity.eviltree.EvilTreeRewardDialogue
import core.api.addItem
import core.api.amountInInventory
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

class EvilTreeDialogueTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun leprechaunMenuShouldRouteEachOptionAndOnlyGiveMissingTools() {
        TestUtils.getMockPlayer("et-guide").use { p ->
            p.inventory.clear()
            val chat = p.dialogueInterpreter
            fun click(button: Int = 1) = chat.handle(p.interfaceManager.chatbox!!.id, button)
            chat.open(EvilTreeDialogue(), NPC(NPCs.EVILTREE_LEPRECHAUN_RUN_419, p.location))
            click()
            assertEquals(5, chat.activeTopics.size)
            click(2)
            click()
            click()
            assertEquals(5, chat.activeTopics.size)
            repeat(2) {
                click(3)
                click()
            }
            assertEquals(1, amountInInventory(p, Items.BRONZE_HATCHET_1351))
            assertEquals(1, amountInInventory(p, Items.TINDERBOX_590))
            addItem(p, Items.EVIL_TREE_KINDLING_14666, 4)
            click(4)
            assertEquals(100, amountInInventory(p, Items.COINS_995))
            click()
            click(6)
            assertEquals(0, chat.activeTopics.size)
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
