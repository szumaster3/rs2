package content.global.skill.summoning.familiar.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Smoke Devil familiar dialogue.
 */
@Initializable
class SmokeDevilDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = SmokeDevilDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = (Math.random() * 4).toInt()
        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "When are you going to be done with that?")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "Hey!")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Ah, this is the life!")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "Why is it always so cold here?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "Soon, I hope."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Good, because this place is too breezy."); stage++ }
                    2 -> { playerl(Chathead.HALF_ASKING, "What do you mean?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I mean, it's tricky to keep hovering in this draft."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Ok, we'll move around a little if you like."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Yes please!"); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "Yes?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Where are we going again?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Well, I have a lot of things to do today, so we might go a lot of places."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Are we there yet?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "No, not yet."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "How about now?"); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "No."); stage++ }
                    7 -> { npcl(Chathead.CHILD_NEUTRAL, "Are we still not there?"); stage++ }
                    8 -> { playerl(Chathead.ANNOYED, "NO!"); stage++ }
                    9 -> { npcl(Chathead.CHILD_NEUTRAL, "Okay, just checking."); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "Having a good time up there?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Yeah! It's great to feel the wind in your tentacles."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Sadly, I don't know what that feels like."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Why not?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "No tentacles for a start."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Well, nobody's perfect."); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "I don't think it's that cold."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "It is compared to back home."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "How hot is it where you are from?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I can never remember. What is the vaporisation point of steel again?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Pretty high."); stage++ }
                    5 -> { playerl(Chathead.FRIENDLY, "No wonder you feel cold here..."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_DUST_DEVIL_6865, NPCs.LORE_DUST_DEVIL_COMBAT_6866)
}