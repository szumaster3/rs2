package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Hell kitten dialogue.
 */
@Initializable
class HellKittenDialogue : Dialogue {
    override fun newInstance(player: Player?): Dialogue = HellKittenDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npcl(Chathead.CHILD_NORMAL, "Meow! I'm ready to take on some pesky rats!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                playerl(Chathead.HALF_ASKING, "How are you doing?")
                stage++
            }

            1 -> {
                npcl(Chathead.CHILD_NORMAL, "Great, I'm ready for action!")
                stage++
            }

            2 -> {
                playerl(Chathead.FRIENDLY, "How old are you now?")
                stage++
            }

            3 -> {
                npcl(Chathead.CHILD_NORMAL, "Still young and fresh, not like you at all.")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.KITTENPET_HELL_3505
    )
}