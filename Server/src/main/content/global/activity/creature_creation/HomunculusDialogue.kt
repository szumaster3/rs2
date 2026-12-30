package content.global.activity.creature_creation

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Homunculus dialogue.
 */
class HomunculusDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.HOMUNCULUS_5581)
        when(stage) {
           0 -> playerl(Chathead.HALF_ASKING, "Hi there, you mentioned something about creating monsters...?").also { stage++ }
           1 -> npcl(Chathead.OLD_NORMAL, "Good! I gain know from alchemists and builders. Me make beings.").also { stage++ }
           2 -> playerl(Chathead.THINKING, "Interesting. Tell me if I'm right.").also { stage++ }
           3 -> playerl(Chathead.THINKING, "By the alchemists and builders creating you, you have inherited their combined knowledge in much the same way that a child might inherit the looks of their parents.").also { stage++ }
           4 -> npcl(Chathead.OLD_NORMAL, "Yes, you right!").also { stage++ }
           5 -> playerl(Chathead.HALF_ASKING, "So what do you need me to do?").also { stage++ }
           6 -> npcl(Chathead.OLD_NORMAL, "Inspect symbol of life altars around dungeon. You see item give. Use item on altar. Activate altar to create, you fight.").also { stage++ }
           7 -> playerl(Chathead.NOD_YES, "Okay. Sounds like a challenge.").also { stage = END_DIALOGUE }
        }
    }
}