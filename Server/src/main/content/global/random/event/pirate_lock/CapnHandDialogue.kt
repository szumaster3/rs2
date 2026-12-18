package content.global.random.event.pirate_lock

import core.api.addItemOrDrop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.system.timer.impl.AntiMacro

/**
 * Represents the Capn hand dialogue file for Lost Pirate random event.
 * @author Vexia
 */
class CapnHandDialogue(
    val rand: Int,
) : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        stage = rand
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "Yarr!", "It's a fine day to go a pirating!").also { stage++ }
            1 -> {
                AntiMacro.rollEventLoot(player!!).forEach { addItemOrDrop(player!!, it.id, it.amount) }
                AntiMacro.terminateEventNpc(player!!)
                end()
            }
        }
    }
}
