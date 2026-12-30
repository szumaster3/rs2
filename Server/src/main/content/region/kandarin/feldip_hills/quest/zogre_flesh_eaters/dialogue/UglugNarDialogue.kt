package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.dialogue

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

class UglugNarDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.ZOGRE_UGLUG_NAR_2039)
        when (stage) {
            0 -> sendItemDialogue(player!!, Items.RELICYMS_BALM_3_4844, "You show the potion to Uglug Nar.").also { stage++ }
            1 -> player("Hey, here you go! I brought you some of the potion", "which should cure the disease. You said that you would", "buy some from me.").also { stage++ }
            2 -> npc(Chathead.OLD_DEFAULT, "Yous creatures done da good finf... yous get many", "bright pretties for dis...!").also { stage++ }
            3 -> if (getVarbit(player!!, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) == 6 && removeItem(player!!, Items.RELICYMS_BALM_3_4844)) {
                addItemOrDrop(player!!, Items.COINS_995, 1000)
                sendDoubleItemDialogue(player!!, Items.COINS_8896, Items.RELICYMS_BALM_3_4844, "You sell the potion and get 1000 coins in return.")
                if (getVarbit(player!!, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) == 6) {
                    setVarbit(player!!, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 7, true)
                }
                stage = END_DIALOGUE
            } else {
                stage = END_DIALOGUE
                end()
            }
        }
    }
}
