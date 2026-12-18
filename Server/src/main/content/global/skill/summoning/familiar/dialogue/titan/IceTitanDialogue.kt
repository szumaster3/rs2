package content.global.skill.summoning.familiar.dialogue.titan

import core.api.inBorders
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ice Titan familiar dialogue.
 */
@Initializable
class IceTitanDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?): Dialogue = IceTitanDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as? NPC ?: return false

        if (inBorders(player, 3113, 2753, 3391, 3004)) {
            npcl(Chathead.CHILD_NEUTRAL, "I'm melting!")
            stage = 0
            branch = 0
            return true
        }

        if (branch == -1) branch = (Math.random() * 4).toInt()

        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "Hot.")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "Can we just stay away from fire for a while?")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "I could murder an ice-cream.")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "It's too hot here.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "I have to admit, I am rather on the hot side myself."); stage++ }
                1 -> { npcl(Chathead.CHILD_NEUTRAL, "No, I mean I'm actually melting! My legs have gone dribbly."); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Urk! Well, try hold it together."); stage = END_DIALOGUE }
                3 -> { playerl(Chathead.HALF_ASKING, "Are you ever anything else?"); stage++ }
                4 -> { npcl(Chathead.CHILD_NEUTRAL, "Sometimes I'm just the right temperature: absolute zero."); stage++ }
                5 -> { playerl(Chathead.HALF_ASKING, "What's that then, when it's not at home with its feet up on the couch?"); stage++ }
                6 -> { npcl(Chathead.CHILD_NEUTRAL, "What?"); stage++ }
                7 -> { playerl(Chathead.HALF_ASKING, "Absolute zero; what is it?"); stage++ }
                8 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh...it's the lowest temperature that can exist."); stage++ }
                9 -> { playerl(Chathead.HALF_ASKING, "Like the temperature of ice?"); stage++ }
                10 -> { npcl(Chathead.CHILD_NEUTRAL, "Um, no. Rather a lot colder."); stage++ }
                11 -> { playerl(Chathead.HALF_ASKING, "Like a deepest, darkest winter day?"); stage++ }
                12 -> { npcl(Chathead.CHILD_NEUTRAL, "Nah, that's warm by comparison."); stage++ }
                13 -> { playerl(Chathead.HALF_ASKING, "Like an Ice Barrage in your jammies?"); stage++ }
                14 -> { npcl(Chathead.CHILD_NEUTRAL, "Even colder than that."); stage++ }
                15 -> { playerl(Chathead.FRIENDLY, "Yikes! That's rather chilly."); stage++ }
                16 -> { npcl(Chathead.CHILD_NEUTRAL, "Yeah. Wonderful, isn't it?"); stage++ }
                17 -> { playerl(Chathead.FRIENDLY, "If you say so."); stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "I like fire, it's so pretty."); stage++ }
                1 -> { npcl(Chathead.CHILD_NEUTRAL, "Personally, I think it's terrifying."); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Why?"); stage++ }
                3 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm not so keen on hot things."); stage++ }
                4 -> { playerl(Chathead.FRIENDLY, "Ah."); stage++ }
                5 -> { npcl(Chathead.CHILD_NEUTRAL, "Indeed."); stage++ }
                6 -> { playerl(Chathead.FRIENDLY, "I see."); stage++ }
                7 -> { npcl(Chathead.CHILD_NEUTRAL, "Yes. Well..."); stage++ }
                8 -> { playerl(Chathead.FRIENDLY, "...let's get on with it."); stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Is that a Slayer creature?"); stage++ }
                1 -> { npcl(Chathead.CHILD_NEUTRAL, "Um..."); stage++ }
                2 -> { playerl(Chathead.HALF_ASKING, "What does it drop?"); stage++ }
                3 -> { npcl(Chathead.CHILD_NEUTRAL, "Erm..."); stage++ }
                4 -> { playerl(Chathead.HALF_ASKING, "What level is it?"); stage++ }
                5 -> { npcl(Chathead.CHILD_NEUTRAL, "It..."); stage++ }
                6 -> { playerl(Chathead.HALF_ASKING, "Where can I find it?"); stage++ }
                7 -> { npcl(Chathead.CHILD_NEUTRAL, "I..."); stage++ }
                8 -> { playerl(Chathead.HALF_ASKING, "What equipment will I need?"); stage++ }
                9 -> { npcl(Chathead.CHILD_NEUTRAL, "What..."); stage++ }
                10 -> { playerl(Chathead.FRIENDLY, "I don't think it will be high enough level."); stage++ }
                11 -> { npcl(Chathead.CHILD_NEUTRAL, "Urm..."); stage++ }
                12 -> { playerl(Chathead.FRIENDLY, "..."); stage++ }
                13 -> { npcl(Chathead.CHILD_NEUTRAL, "We should get on with what we were doing."); stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "It's really not that hot. I think it's rather pleasant."); stage++ }
                1 -> { npcl(Chathead.CHILD_NEUTRAL, "Well, it's alright for some. Some of us don't like the heat. I burn easily - well, okay, melt."); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Well, at least I know where to get a nice cold drink if I need one."); stage++ }
                3 -> { npcl(Chathead.CHILD_NEUTRAL, "What was that?"); stage++ }
                4 -> { playerl(Chathead.FRIENDLY, "Nothing. Hehehehe"); stage = END_DIALOGUE }
            }
        }

        stage++
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_ICE_TITAN_7359, NPCs.LORE_ICE_TITAN_COMBAT_7360)
}
