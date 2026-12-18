package content.region.asgarnia.burthorpe.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Burthorpe Soldiers dialogue.
 * @author 'Vexia
 * @author ovenbread
 */
class BurthorpeSoldierDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
            1 -> npcl(Chathead.ANGRY, latinInsults.random()).also { stage = randomStages.random() }
            10 -> playerl(Chathead.THINKING, "What?!").also { stage = END_DIALOGUE }
            20 -> playerl(Chathead.THINKING, "Huh?!").also { stage = END_DIALOGUE }
            30 -> playerl(Chathead.HALF_GUILTY, "Er...").also { stage = END_DIALOGUE }
            40 -> playerl(Chathead.HALF_GUILTY, "OK...").also { stage = END_DIALOGUE }
            50 -> playerl(Chathead.THINKING, "Are you insulting me in Latin?").also { stage++ }
            51 -> npcl(Chathead.FRIENDLY, "Yes!").also { stage++ }
            52 -> playerl(Chathead.HALF_GUILTY, "Hmm...").also { stage = END_DIALOGUE }
        }
    }

    companion object {
        val latinInsults =
            arrayOf(
                "Mihi ignosce. Cum homine de cane debeo congredi.",
                "Errare humanum est.",
                "Die dulci freure.",
                "Carpe Diem!",
                "Te audire non possum. Musa sapientum fixa est in aure.",
                "Furnulum pani nolo.",
                "Fac ut gaudeam.",
                "Utinam barbari spatium proprium tuum invadant!",
                "Quantum materiae materietur marmota monax si marmota monax materiam possit materiari?",
                "Sona si Latine loqueris.",
                "Raptus Regaliter",
                "Nemo dat quod non habet.",
                "Ne auderis delere orbem rigidum meum!",
                "Da mihi sis bubulae frustum assae, solana tuberosa in modo gallico fricta, ac quassum lactatum coagulatum crassum.",
                "Cogito ergo sum.",
                "Vacca foeda.",
                "Di! Ecce hora! Uxor mea me necabit!",
                "Latine loqui coactus sum.",
                "Cave ne ante ullas catapultas ambules.",
                "Fac ut vivas!",
                "Noli me vocare, ego te vocabo.",
                "Meliora cogito.",
                "Braccae tuae aperiuntur.",
                "Vescere bracis meis.",
                "Corripe cervisiam!",
            )

        val randomStages = arrayOf(10, 20, 30, 40, 50)
    }

}
