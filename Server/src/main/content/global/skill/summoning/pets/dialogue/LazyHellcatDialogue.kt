package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Lazy hellcat dialogue.
 */
@Initializable
class LazyHellcatDialogue : Dialogue {
    override fun newInstance(player: Player?): Dialogue = LazyHellcatDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.CHILD_NORMAL, "Curling up on a nice rug... or maybe in the fire. Either way is good.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                playerl(Chathead.HALF_ASKING, "How are you doing?")
                stage++
            }

            1 -> {
                npcl(Chathead.CHILD_NORMAL, "Old, but still ready to scratch your cheeky face!")
                stage++
            }

            2 -> {
                playerl(Chathead.FRIENDLY, "How old are you now?")
                stage++
            }

            3 -> {
                npcl(Chathead.CHILD_NORMAL, "Too old to waste time talking to you about the price of fish.")
                stage++
            }

            4 -> {
                player(Chathead.THINKING, "Fish?")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LAZYCAT_HELL_3506)
}