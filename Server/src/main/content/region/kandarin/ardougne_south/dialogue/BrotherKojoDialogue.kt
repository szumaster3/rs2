package content.region.kandarin.ardougne_south.dialogue

import content.data.Quests

import content.region.kandarin.ardougne_south.quest.clock_tower.dialogue.BrotherKojoDialogueFile
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Brother Kojo dialogue.
 * @author ovenbread
 */
@Initializable
class BrotherKojoDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val hasCompletedClockTowerQuest = isQuestComplete(player, Quests.CLOCK_TOWER.questName)

        if(!hasCompletedClockTowerQuest) {
            openDialogue(player!!, BrotherKojoDialogueFile(), npc)
            return true
        }

        if(!inInventory(player, Items.WATCH_2575)) {
            playerl(Chathead.NEUTRAL, "Hello.")
        } else {
            npcl(Chathead.HAPPY, "Oh hello there traveller. You've done a grand job with the clock. It's just like new.")
            stage = 9
        }
        return true
    }
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when(stage) {
            0 -> npcl(Chathead.FRIENDLY, "Hello, traveller, how can I help?").also { stage++ }
            1 -> playerl(Chathead.NEUTRAL, "I'm trying to learn how to be a navigator.").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "I don't know if I can help you there.").also { stage++ }
            3 -> playerl(Chathead.NEUTRAL, "The professor from the Observatory says that I need a watch.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "Ah, that I can help you with. I've been tinkering with this new idea of a watch and made a few.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "The problem is the villagers don't see the point as they have the Clock Tower!").also { stage++ }
            6 -> playerl(Chathead.NEUTRAL, "Can I have one?").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "You can have this one! It's the display model.").also { stage++ }
            8 -> {
                if (freeSlots(player) == 0) {
                    npcl(Chathead.NEUTRAL, "You don't have enough space for the watch. Come back to me when you do.")
                    return true
                }
                sendItemDialogue(player, Items.WATCH_2575, "Brother Kojo has given you a watch.")
                addItem(player, Items.WATCH_2575)
                stage = 9
            }
            9 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BROTHER_KOJO_223)
}
