package content.global.skill.summoning.familiar.dialogue.titan

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import kotlin.random.Random

/**
 * Represents the Moss Titan familiar dialogue.
 */
@Initializable
class MossTitanDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?) = MossTitanDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = Random.nextInt(4)
        stage = 0

        when (branch) {
            0 -> playerl(Chathead.FRIENDLY, "It's quite a large bug.")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "When you punch 'em, humies go squish.")
            2 -> playerl(Chathead.FRIENDLY, "Are you quite finished?")
            3 -> playerl(Chathead.FRIENDLY, "Let's just wait and see.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "He's so cute! I wanna keep him."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Well, be careful."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm gonna call him Buggie and I'm gonna keep him in a box."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Don't get overexcited."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm gonna feed him and we're gonna be so happy together!"); stage++ }
                    6 -> { sendDialogue("The Moss titan begins to bounce up and down."); stage++ }
                    7 -> { npcl(Chathead.CHILD_NEUTRAL, "Aww...Buggie went squish."); stage++ }
                    8 -> { playerl(Chathead.FRIENDLY, "Sigh."); stage = END_DIALOGUE }
                }
            }

            1 -> {
                when (stage) {
                    1 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    2 -> { npcl(Chathead.CHILD_NEUTRAL, "When you push 'em, humies go squish."); stage++ }
                    3 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    4 -> { npcl(Chathead.CHILD_NEUTRAL, "Squish squish squish."); stage++ }
                    5 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    6 -> { npcl(Chathead.CHILD_NEUTRAL, "When you touch 'em, humies go squish."); stage++ }
                    7 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    8 -> { npcl(Chathead.CHILD_NEUTRAL, "When you talk to 'em, humies go squish."); stage++ }
                    9 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    10 -> { npcl(Chathead.CHILD_NEUTRAL, "When you poke 'em, humies go squish."); stage++ }
                    11 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                    12 -> { npcl(Chathead.CHILD_NEUTRAL, "Squish squish squish."); stage++ }
                    13 -> { playerl(Chathead.FRIENDLY, "You have problems, you know that. Come on, we have got stuff to do."); stage = END_DIALOGUE }
                }
            }

            2 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Stampy stampy stampy stampy stampy stampy, I've got big hands."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Done yet?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Stampy stampy stampy stampy stampy stampy, I've got big chest."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Done yet?"); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Stampy stampy stampy stampy stampy stampy, I've got big hair."); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "Oh, be quiet and come on."); stage++ }
                    7 -> { npcl(Chathead.CHILD_NEUTRAL, "..."); stage = END_DIALOGUE }
                }
            }

            3 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "I want to do some squishing of tiny things!"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Preferably not me."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Even if only a little bit, like your foot or something?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Um, no. I really don't fancy being squished today, thanks."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Awww..."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_MOSS_TITAN_7357, NPCs.LORE_MOSS_TITAN_COMBAT_7358)
}
