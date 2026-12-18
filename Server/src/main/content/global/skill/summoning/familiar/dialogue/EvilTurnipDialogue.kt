package content.global.skill.summoning.familiar.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Evil Turnip familiar dialogue.
 */
@Initializable
class EvilTurnipDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?) = EvilTurnipDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        if (branch == -1) branch = (0..3).random()
        stage = 0

        when (branch) {
            0 -> playerl(Chathead.HALF_ASKING, "So, how are you feeling?")
            1 -> npcl(Chathead.OLD_NORMAL, "Hur hur hur...")
            2 -> npcl(Chathead.OLD_NORMAL, "When we gonna fighting things, boss?")
            3 -> npcl(Chathead.OLD_NORMAL, "I are turnip hear me roar! I too deadly to ignore.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { npcl(Chathead.OLD_NORMAL, "My roots feel hurty. I thinking it be someone I eated."); stage++ }
                1 -> { playerl(Chathead.ASKING, "You mean some THING you ate?"); stage++ }
                2 -> { npcl(Chathead.OLD_NORMAL, "Hur hur hur. Yah, sure, why not."); stage = END_DIALOGUE }
            }
            1 -> stage = END_DIALOGUE
            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Soon enough."); stage++ }
                1 -> { npcl(Chathead.OLD_NORMAL, "Hur hur hur. I gets the fighting."); stage = END_DIALOGUE }
            }
            3 -> stage = END_DIALOGUE
        }

        return true
    }

    override fun getIds(): IntArray =
        intArrayOf(NPCs.LORE_TURNIP_6833, NPCs.LORE_TURNIP_COMBAT_6834)
}
