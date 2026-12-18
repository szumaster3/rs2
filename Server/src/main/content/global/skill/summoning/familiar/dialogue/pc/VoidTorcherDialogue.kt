package content.global.skill.summoning.familiar.dialogue.pc

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Void Torcher familiar dialogue.
 */
@Initializable
class VoidTorcherDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = VoidTorcherDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        if (branch == -1) branch = (Math.random() * 4).toInt()
        stage = 0

        when (branch) {
            0 -> playerl(Chathead.HALF_ASKING, "You okay there, spinner?")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "'T' is for torcher, that's good enough for me... 'T' is for torcher, I'm happy you can see.")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Burn, baby, burn! Torcher inferno!")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "So hungry... must devour...")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { npcl(Chathead.CHILD_NEUTRAL, "I not spinner!"); stage++ }
                    1 -> { playerl(Chathead.HALF_ASKING, "Sorry, splatter?"); stage++ }
                    2 -> { npcl(Chathead.CHILD_NEUTRAL, "I not splatter either!"); stage++ }
                    3 -> { playerl(Chathead.FRIENDLY, "No, wait, I meant defiler."); stage++ }
                    4 -> { npcl(Chathead.CHILD_NEUTRAL, "I torcher!"); stage++ }
                    5 -> { playerl(Chathead.FRIENDLY, "Hehe, I know. I was just messing with you."); stage++ }
                    6 -> { npcl(Chathead.CHILD_NEUTRAL, "Grr. Don't be such a pest."); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "You're just a bit weird, aren't you?"); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "*Wibble*"); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "*Gulp* Er, yeah, I'll find you something to eat in a minute."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Is flesh-bag scared of torcher?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "No, no. I, er, always look like this... honest."); stage = END_DIALOGUE }
                }
            }
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_TORCHER_7351, NPCs.LORE_TORCHER_COMBAT_7352)
}