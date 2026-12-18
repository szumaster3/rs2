package content.global.skill.summoning.familiar.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Talon Beast familiar dialogue.
 */
@Initializable
class TalonBeastDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = TalonBeastDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = (Math.random() * 4).toInt()
        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "Is this all you apes do all day, then?")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "This place smells odd...")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Hey!")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "C'mon! Lets go fight stuff!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "Well, we do a lot of other things, too."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "That's dull. Lets go find something and bite it."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "I wouldn't want to spoil my dinner."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "So, I have to watch you trudge about again? Talk about boring."); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "Odd?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Yes, not enough is rotting..."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "For which I am extremely grateful."); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "Aaaargh!"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Why d'you always do that?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "I don't think I'll ever get used to having a huge, ravenous feline sneaking around behind me all the time."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "That's okay, I doubt I'll get used to following an edible, furless monkey prancing in front of me all the time either."); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { playerl(Chathead.ASKING, "What sort of stuff?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "I dunno? Giants, monsters, vaguely-defined philosophical concepts. You know: stuff."); stage++ }
                    2 -> { playerl(Chathead.ASKING, "How are we supposed to fight a philosophical concept?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "With subtle arguments and pointy sticks!"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Well, I can see you're going to go far in debates."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_NAIL_BEAST_7347, NPCs.LORE_NAIL_BEAST_COMBAT_7348)
}
