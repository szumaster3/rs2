package content.region.morytania.mortton.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the Afflicted dialogue.
 * @author qmqz
 */
@Initializable
class AfflictedDialogue(player: Player? = null) : Dialogue(player) {

    private val forceChat = arrayOf(
        "ughugh",
        "knows'is",
        "knows'is",
        "nots",
        "pirsl",
        "wot's",
        "zurgle",
        "gurghl",
        "mee's",
        "seysyi",
        "sfriess",
        "says",
    )

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        forceChat.shuffle()
        npc(
            Chathead.ASKING,
            forceChat.copyOfRange(0, RandomFunction.random(1, 6)).contentToString().replace("[", "").replace("]", "")
                .replace(",", ""),
        ).also { stage = END_DIALOGUE }
        return true
    }

    override fun handle(
        interfaceId: Int,
        buttonId: Int,
    ): Boolean = true

    override fun getIds(): IntArray =
        intArrayOf(1251, 1253, NPCs.MORT_AFFLICTED_MAN_1257, NPCs.MORT_AFFLICTED_WOMAN_1258, NPCs.MORT_AFFLICTED_MAN2_1261, NPCs.MORT_AFFLICTED_WOMAN2_1262)
}
