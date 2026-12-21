package content.region.morytania.canifis.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Fidelio dialogue.
 * @author 'Vexia (original FilelioDialogue)
 */
class FidelioDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "Hello there.").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "H-hello. You l-look like a s-stranger to these p-parts.", "Would you l-ike to buy something? I h-have some s-", "special offers at the m-minute...some s-sample bottles for", "s-storing s-snail slime.").also { stage++ }
            2 -> options("Yes, please.", "No, thanks.", "Why are your prices so high?").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.HALF_GUILTY, "Yes, please.").also { stage++ }
                2 -> player(Chathead.HALF_GUILTY, "No thanks.").also { stage = 5 }
                3 -> player(Chathead.HALF_GUILTY, "Why are your prices so high?").also { stage = 6 }
            }
            4 -> {
                end()
                openNpcShop(player!!, NPCs.FIDELIO_1040)
            }
            5 -> npcl(Chathead.SAD, "(sigh) Th-that's okay. Nobody ever w-wants to buy my wares. Oh, s-sure, if it was food or c-clothes they would though!").also { stage = END_DIALOGUE }
            6 -> npcl(Chathead.SAD, "As you p-probably know, the h-humans hate our kind and k-keep us trapped here. To get my s-stocks I have to sneak into the human lands in s-secret!").also { stage++ }
            7 -> npcl(Chathead.SAD, "All the s-secrecy and d-danger has played h-havoc with my nerves!").also { stage++ }
            8 -> player("But all your stuff is overpriced junk!").also { stage++ }
            9 -> npc(Chathead.NEUTRAL, "N-not at all! They are v-valuable human artefacts", "smuggled here at g-great personal risk!").also { stage = END_DIALOGUE }
        }
    }
}