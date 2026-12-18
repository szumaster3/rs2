package content.global.skill.summoning.familiar.dialogue.titan

import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Iron Titan familiar dialogue.
 */
@Initializable
class IronTitanDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?): Dialogue = IronTitanDialogue().also { it.player = player }

    constructor() : super()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (inInventory(player, Items.IRON_BAR_2351, 1)) {
            npcl(Chathead.CHILD_SAD, "Are you using that iron bar, boss?")
            stage = 0
            return true
        }

        if (branch == -1) branch = (Math.random() * 4).toInt()

        when (branch) {
            0 -> { playerl(Chathead.HALF_ASKING, "Titan?"); stage = 7 }
            1 -> { npcl(Chathead.CHILD_NEUTRAL, "Boss!"); stage = 14 }
            2 -> { npcl(Chathead.CHILD_NEUTRAL, "Boss?"); stage = 21 }
            3 -> { playerl(Chathead.HALF_ASKING, "How are you today, titan?"); stage = 27 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> { playerl(Chathead.HALF_ASKING, "Well, not right now, why?"); stage++ }
            1 -> { npcl(Chathead.CHILD_NEUTRAL, "Can I have it, then?"); stage++ }
            2 -> { playerl(Chathead.HALF_ASKING, "What for?"); stage++ }
            3 -> { npcl(Chathead.CHILD_NEUTRAL, "I've got a cunning plan."); stage++ }
            4 -> { playerl(Chathead.HALF_ASKING, "Involving my iron bar?"); stage++ }
            5 -> { npcl(Chathead.CHILD_NEUTRAL, "No, but if I sell your iron bar I'll have enough money to buy a new hat."); stage++ }
            6 -> { npcl(Chathead.CHILD_NEUTRAL, "You can't go through with a cunning plan without the right headgear, boss!");stage = END_DIALOGUE }

            7 -> { npcl(Chathead.CHILD_NEUTRAL, "Yes, boss?"); stage++ }
            8 -> { playerl(Chathead.HALF_ASKING, "What's that in your hand?"); stage++ }
            9 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm glad you asked that, boss."); stage++ }
            10 -> { npcl(Chathead.CHILD_NEUTRAL, "This is the prototype for the Iron Titan (tm) action figure. You just pull this string here and he fights crime with real action sounds."); stage++ }
            11 -> { playerl(Chathead.ASKING, "Titan?"); stage++ }
            12 -> { npcl(Chathead.CHILD_NEUTRAL, "Yes, boss?"); stage++ }
            13 -> { playerl(Chathead.STRUGGLE, "Never mind."); stage = END_DIALOGUE }

            14 -> { playerl(Chathead.HALF_ASKING, "What?"); stage++ }
            15 -> { npcl(Chathead.CHILD_NEUTRAL, "I've just had a vision of the future."); stage++ }
            16 -> { playerl(Chathead.FRIENDLY, "I didn't know you were a fortune teller. Let's hear it then."); stage++ }
            17 -> { npcl(Chathead.CHILD_NEUTRAL, "Just imagine, boss, an Iron Titan (tm) on every desk."); stage++ }
            18 -> { playerl(Chathead.FRIENDLY, "That doesn't even make sense."); stage++ }
            19 -> { npcl(Chathead.CHILD_NEUTRAL, "Hmm. It was a bit blurry, perhaps the future is having technical issues at the moment."); stage++ }
            20 -> { playerl(Chathead.FRIENDLY, "Riiight."); stage = END_DIALOGUE }

            21 -> { playerl(Chathead.HALF_ASKING, "Yes, titan?"); stage++ }
            22 -> { npcl(Chathead.CHILD_NEUTRAL, "You know how you're the boss and I'm the titan?"); stage++ }
            23 -> { playerl(Chathead.HALF_ASKING, "Yes?"); stage++ }
            24 -> { npcl(Chathead.CHILD_NEUTRAL, "Do you think we could swap for a bit?"); stage++ }
            25 -> { playerl(Chathead.FRIENDLY, "No, titan!"); stage++ }
            26 -> { npcl(Chathead.CHILD_NEUTRAL, "Aww..."); stage = END_DIALOGUE }

            27 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm very happy."); stage++ }
            28 -> { playerl(Chathead.HALF_ASKING, "That's marvellous, why are you so happy?"); stage++ }
            29 -> { npcl(Chathead.CHILD_NEUTRAL, "Because I love the great taste of Iron Titan (tm) cereal!"); stage++ }
            30 -> { playerl(Chathead.ASKING, "?"); stage++ }
            31 -> { playerl(Chathead.ASKING, "You're supposed to be working for me, not promoting yourself."); stage++ }
            32 -> { npcl(Chathead.CHILD_NEUTRAL, "Sorry, boss."); stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_IRON_TITAN_7375, NPCs.LORE_IRON_TITAN_COMBAT_7376)
}
