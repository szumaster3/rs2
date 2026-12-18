package content.global.skill.summoning.familiar.dialogue.spirit

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Spirit Mosquito familiar dialogue.
 */
@Initializable
class SpiritMosquitoDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = SpiritMosquitoDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as? NPC ?: return false

        if (branch == -1) branch = (0..3).random()

        stage = when (branch) {
            0 -> 0
            1 -> 4
            2 -> 9
            3 -> 13
            else -> 0
        }

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "You have lovely ankles.")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "How about that local sports team?")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Have you ever tasted pirate blood?")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "I'm soooo hungry!")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Am I meant to be pleased by that?"); stage++ }
                1 -> { npcl(Chathead.CHILD_NEUTRAL, "Thin skin. Your delicious blood is easier to get too."); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "I knew I couldn't trust you."); stage++ }
                3 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh come on, you won't feel a thing..."); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                4 -> { playerl(Chathead.FRIENDLY, "Which one? The gnomeball team?"); stage++ }
                5 -> { npcl(Chathead.CHILD_NEUTRAL, "I must confess: I have no idea."); stage++ }
                6 -> { playerl(Chathead.FRIENDLY, "Why did you ask, then?"); stage++ }
                7 -> { npcl(Chathead.CHILD_NEUTRAL, "I was just trying to be friendly."); stage++ }
                8 -> { playerl(Chathead.FRIENDLY, "Just trying to get to my veins, more like!"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                9 -> { playerl(Chathead.FRIENDLY, "Why would I drink pirate blood?"); stage++ }
                10 -> { npcl(Chathead.CHILD_NEUTRAL, "How about dwarf blood?"); stage++ }
                11 -> { playerl(Chathead.FRIENDLY, "I don't think you quite understand..."); stage++ }
                12 -> { npcl(Chathead.CHILD_NEUTRAL, "Gnome blood, then?"); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                13 -> { playerl(Chathead.FRIENDLY, "What would you like to eat?"); stage++ }
                14 -> { npcl(Chathead.CHILD_NEUTRAL, "Well, if you're not too attached to your elbow..."); stage++ }
                15 -> { playerl(Chathead.FRIENDLY, "You can't eat my elbow! You don't have teeth!"); stage++ }
                16 -> { npcl(Chathead.CHILD_NEUTRAL, "Tell me about it. Cousin Nigel always makes fun of me. Calls me 'No-teeth'."); stage = END_DIALOGUE }
            }
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_MOSQUITO_7331, NPCs.LORE_MOSQUITO_COMBAT_7332)
}
