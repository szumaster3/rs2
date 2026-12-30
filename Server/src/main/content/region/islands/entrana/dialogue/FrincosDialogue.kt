package content.region.islands.entrana.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Frincos dialogue.
 * @author 'Vexia
 */
@Initializable
class FrincosDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.HALF_ASKING, "Hello, how can I help you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic("What are you selling?", 1),
                Topic(Chathead.NEUTRAL, "You can't; I'm beyond help.", END_DIALOGUE, false),
                Topic(Chathead.NEUTRAL, "I'm okay, thank you.", END_DIALOGUE, false),
            )
            1 -> {
                end()
                openNpcShop(player, NPCs.FRINCOS_578)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FrincosDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FRINCOS_578)

}
