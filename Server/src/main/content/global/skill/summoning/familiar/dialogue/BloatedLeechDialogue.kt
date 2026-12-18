package content.global.skill.summoning.familiar.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import kotlin.random.Random

/**
 * Represents the Bloated Leech familiar dialogue.
 */
@Initializable
class BloatedLeechDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?) = BloatedLeechDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as? NPC ?: return false
        branch = Random.nextInt(4)
        stage = 0

        when (branch) {
            0 -> playerl(Chathead.HALF_ASKING, "What is?")
            1 -> playerl(Chathead.HALF_ASKING, "Is it terminal?")
            2 -> playerl(Chathead.FRIENDLY, "What? My brains stay inside my head, thanks.")
            3 -> playerl(Chathead.FRIENDLY, "I think we can skip that for now.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { npcl(Chathead.CHILD_NEUTRAL, "Never mind. Trust me, I'm almost a doctor."); stage++ }
                1 -> { playerl(Chathead.FRIENDLY, "I think I'll get a second opinion."); stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> { npcl(Chathead.CHILD_NEUTRAL, "Not yet. Let me get a better look and I'll see what I can do about it."); stage++ }
                1 -> { playerl(Chathead.FRIENDLY, "There are two ways to take that...and I think I'll err on the side of caution."); stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> { npcl(Chathead.CHILD_NEUTRAL, "That's ok, I can just drill a hole."); stage++ }
                1 -> { playerl(Chathead.HALF_ASKING, "How about you don't and pretend you did?"); stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> { npcl(Chathead.CHILD_NEUTRAL, "Who's the doctor here?"); stage++ }
                1 -> { playerl(Chathead.FRIENDLY, "Not you."); stage++ }
                2 -> { npcl(Chathead.CHILD_NEUTRAL, "I may not be a doctor, but I'm keen. Does that not count?"); stage++ }
                3 -> { playerl(Chathead.FRIENDLY, "In most other fields, yes; in medicine, no."); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_LEECH_6843, NPCs.LORE_LEECH_COMBAT_6844)
}
