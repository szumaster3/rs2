package content.global.skill.summoning.familiar.dialogue.spirit

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Spirit Scorpion familiar dialogue.
 */
@Initializable
class SpiritScorpionDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = SpiritScorpionDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        if (branch == -1) branch = (Math.random() * 4).toInt()
        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "Hey, boss, how about we go to the bank?")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "Say hello to my little friend!")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Hey, boss, I've been thinking.")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "Why do we never go to crossroads and rob travelers?")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "And do what?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Well, we could open by shouting, 'Stand and deliver!'"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Why does everything with you end with something getting held up?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "That isn't true! Give me one example."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "How about the post office?"); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "How about another?"); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "Those junior White Knights? The ones selling the gnome crunchies?"); stage++ }
                    7 -> { npcl(Chathead.CHILD_NEUTRAL, "That was self defence."); stage++ }
                    8 -> { playerl(Chathead.FRIENDLY, "No! No more hold-ups, stick-ups, thefts, or heists, you got that?"); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.ASKING, "What?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "My little friend: you ignored him last time you met him."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "So, who is your friend?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "If I tell you, what is the point?"); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "That's never a good sign."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "See, I heard about this railway..."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "We are not robbing it!"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I might not have wanted to suggest that, boss..."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Then what were you going to suggest?"); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "That isn't important right now."); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "I thought as much."); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "There are already highwaymen at the good spots."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Maybe we need to think bigger."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_SCORPION_6837, NPCs.LORE_SCORPION_COMBAT_6838)
}