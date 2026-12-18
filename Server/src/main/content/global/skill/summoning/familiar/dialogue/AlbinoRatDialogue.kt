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
 * Represents the Albino Rat familiar dialogue.
 */
@Initializable
class AlbinoRatDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?) = AlbinoRatDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = Random.nextInt(4)
        stage = 0

        when (branch) {
            0 -> playerl(Chathead.FRIENDLY, "Well, I don't know why we would: I tend not to go around being wicked.")
            1 -> playerl(Chathead.HALF_ASKING, "Well, what did you have in mind?")
            2 -> playerl(Chathead.FRIENDLY, "Oh I'm sure we'll find something to occupy our time.")
            3 -> playerl(Chathead.HALF_ASKING, "I wonder what gave you that impression?")
        }

        stage++
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Not even a little?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Well there was that one time... I'm sorry, no wickedness today."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Awwwwww..."); stage = END_DIALOGUE }
                }
            }

            1 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "I dunno - where are we headed?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "I hadn't decided yet."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "When we get there, let's loot something nearby!"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Sounds like a plan, certainly."); stage = END_DIALOGUE }
                }
            }

            2 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Let's go robbin' graves again!"); stage++ }
                    2 -> { playerl(Chathead.ASKING, "What do you mean 'again'?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Nuffin'..."); stage = END_DIALOGUE }
                }
            }

            3 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Well, I worked with a lot of evil people; some of the best."); stage++ }
                    2 -> { playerl(Chathead.HALF_ASKING, "Such as?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm not telling! I've got my principles to uphold."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "There is honour amongst thieves, it would seem."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_GIANT_RAT_6847, NPCs.LORE_GIANT_RAT_COMBAT_6848)
}