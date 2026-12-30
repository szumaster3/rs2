package content.region.kandarin.gnome_stronghold.dialogue

import content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue.FemiDialogueFile
import core.api.face
import core.api.findLocalNPC
import core.api.openDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Represents the Gnome Gate Guard dialogue.
 */
class GnomeGateGuardDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.GNOMEKINGSGUARD_163)
        when (stage) {
            0 -> npcl(Chathead.OLD_DEFAULT, "I'm afraid that we have orders not to let you in.").also { stage++ }
            1 -> player(Chathead.HALF_GUILTY, "Orders from who?").also { stage++ }
            2 -> npcl(Chathead.OLD_DEFAULT, "The head tree guardian, he say's you're a spy!").also { stage++ }
            3 -> player(Chathead.HALF_GUILTY, "Glough!").also { stage++ }
            4 -> npc(Chathead.OLD_DEFAULT, "I'm sorry but you'll have to leave.").also { stage++ }
            5 -> {
                end()
                findLocalNPC(player!!, NPCs.GRANDTREE_FEMI_676)?.let {
                    face(player!!, it, 2)
                    openDialogue(player!!, FemiDialogueFile(), it)
                }
            }
        }
    }
}