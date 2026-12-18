package content.global.skill.summoning.familiar.dialogue

import content.global.skill.summoning.familiar.Forager
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Stranger Plant familiar dialogue.
 */
@Initializable
class StrangerPlantDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = StrangerPlantDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        options("Chat", "Withdraw", "Farming boost")
        stage = -2
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (stage == -2) {
            when (buttonId) {
                1 -> startChat()
                2 -> {
                    val familiar = player.familiarManager.familiar
                    end()
                    if (familiar === npc && familiar is Forager) familiar.openInterface()
                }
                3 -> {
                    player.familiarManager.boostFarming(npc)
                    end()
                }
            }
            return true
        }
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "I know you are."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "I KNOW! I'M JUST SAYING!"); stage++ }
                    2 -> { playerl(Chathead.HALF_ASKING, "Do you have to shout like that all of the time?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "WHO'S SHOUTING?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "If this is you speaking normally, I'd hate to hear you shouting."); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "We'll be here until I am finished."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "BUT THERE'S NO DRAMA HERE!"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Well, how about you pretend to be an undercover agent."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "WONDERFUL! WHAT'S MY MOTIVATION?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "You're trying to remain stealthy and secretive, while looking out for clues."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "I'LL JUST GET INTO CHARACTER! AHEM!"); stage++ }
                    6 -> { npcl(Chathead.CHILD_NEUTRAL, "PAPER! PAPER! VARROCK HERALD FOR SALE!"); stage++ }
                    7 -> { playerl(Chathead.HALF_ASKING, "What kind of spy yells loudly like that?"); stage++ }
                    8 -> { npcl(Chathead.CHILD_NEUTRAL, "ONE WHOSE COVER IDENTITY IS A PAPER-SELLER, OF COURSE!"); stage++ }
                    9 -> { playerl(Chathead.FRIENDLY, "Ask a silly question..."); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "What? Help! Why dive?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "OH, DON'T WORRY! I JUST LIKE TO YELL THAT FROM TIME TO TIME!"); stage++ }
                    2 -> { playerl(Chathead.HALF_ASKING, "Well, can you give me a little warning next time?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "WHAT, AND TAKE ALL THE FUN OUT OF LIFE?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "If by 'fun' you mean 'sudden heart attacks', then yes, please take them out of my life!"); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { playerl(Chathead.HALF_ASKING, "Do you need some water?"); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "DON'T BE SILLY! I CAN PULL THAT OUT OF THE GROUND!"); stage++ }
                    2 -> { playerl(Chathead.HALF_ASKING, "Then why are you wilting?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "IT'S SIMPLE: THERE'S A DISTINCT LACK OF DRAMA!"); stage++ }
                    4 -> { playerl(Chathead.HALF_ASKING, "Drama?"); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "YES, DRAMA!"); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "Okay..."); stage++ }
                    7 -> { playerl(Chathead.FRIENDLY, "Let's see if we can find some for you."); stage++ }
                    8 -> { npcl(Chathead.CHILD_NEUTRAL, "LEAD ON!"); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    private fun startChat() {
        branch = (Math.random() * 4).toInt()
        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "I'M STRANGER PLANT!")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "WILL WE HAVE TO BE HERE LONG?")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "DIIIIVE!")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "I THINK I'M WILTING!")
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_STRANGER_PLANT_6827, NPCs.LORE_STRANGER_PLANT_COMBAT_6828)
}