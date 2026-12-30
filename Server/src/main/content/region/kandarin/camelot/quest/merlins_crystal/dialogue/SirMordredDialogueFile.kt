package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.world.repository.Repository.findNPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Sir Mordred dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 */
class SirMordredDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.SIR_MORDRED_247)

        when (stage) {
            0 -> npcl(Chathead.ANGRY, "You DARE to invade MY stronghold?!?! Have at thee knave!!!").also { stage++ }
            1 -> {
                end()
                val mord = findNPC(NPCs.SIR_MORDRED_247)
                if (mord != null) {
                    mord.attack(player!!)
                }
                stage = END_DIALOGUE
            }
        }
    }
}
