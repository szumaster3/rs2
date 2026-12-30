package content.region.underground.dorgesh_kaan.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Represents the Spitgoblin dialogue.
 */
class SpitgoblinDialogue: DialogueFile(){

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.DORGESH_GOBLIN_FROGSPIT_5823)
        when (stage) {
            0 -> player(Chathead.HAPPY, "That smells nice!")
            1 -> npcl(Chathead.OLD_DEFAULT, "Mmm, yes. Some hunters caught it earlier today.").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "Can I have some?").also { stage++ }
            3 -> npcl(Chathead.OLD_DEFAULT, "Oh, it's not cooked yet. But they sell frogburgers in the market!").also { stage++ }
            4 -> end()
        }
    }
}
