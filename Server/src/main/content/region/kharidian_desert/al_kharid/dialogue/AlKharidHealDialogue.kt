package content.region.kharidian_desert.al_kharid.dialogue

import core.api.animate
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.Animations

/**
 * Represents the AlKharid Heal dialogue.
 * @author bushtail (original AlKharidHealListener)
 */
class AlKharidHealDialogue(val skipFirst: Boolean) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (stage == 0 && skipFirst) stage++
        when (stage) {
            0 -> playerl(Chathead.ASKING, "Can you heal me?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Of course!").also { stage++ }
            2 -> {
                val patient = player ?: return
                val healer = npc ?: run {
                    end()
                    return
                }
                animate(healer, Animations.HUMAN_PICKPOCKET_881)
                if (patient.skills.lifepoints < patient.skills.maximumLifepoints) {
                    patient.skills.heal(21)
                    npcl(Chathead.FRIENDLY, "There you go!")
                } else {
                    npcl(Chathead.FRIENDLY, "You look healthy to me!")
                }
                stage = END_DIALOGUE
            }
        }
    }
}
