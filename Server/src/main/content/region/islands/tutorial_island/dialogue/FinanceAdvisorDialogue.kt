package content.region.islands.tutorial_island.dialogue

import content.data.GameAttributes
import content.region.islands.tutorial_island.plugin.TutorialStage
import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld.settings
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author Ceikry, Player Name (original TutorialFinanceAdvisorDialogue)
 */
@Initializable
class FinanceAdvisorDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            58 -> playerl(Chathead.HALF_ASKING, "Hello, who are you?")
            59 -> npcl(Chathead.FRIENDLY, "You're nearly finished. The Prayer instructor would like to have a chat with you in the nearby church.").also { stage = END_DIALOGUE }
            else -> return false
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            58 -> when (stage++) {
                0 -> npcl(Chathead.FRIENDLY, "I'm the Financial Advisor. I'm here to tell people how to make money.")
                1 -> playerl(Chathead.HALF_ASKING, "Okay. How can I make money then?")
                2 -> npcl(Chathead.HALF_THINKING, "How you can make money? Quite.")
                3 -> npcl(Chathead.FRIENDLY, "Well there are three basic ways of making money here: combat, quests, and trading. I will talk you through each of them very quickly.")
                4 -> npcl(Chathead.FRIENDLY, "Let's start with combat as it is probably still fresh in your mind. Many enemies, both human and monster will drop items when they die.")
                5 -> npcl(Chathead.FRIENDLY, "Now, the next way to earn money quickly is by quests. Many people on " + settings!!.name + " have things they need doing, which they will reward you for.")
                6 -> npcl(Chathead.FRIENDLY, "By getting a high level in skills such as Cooking, Mining, Smithing or Fishing, you can create or catch your own items and sell them for pure profit.")
                7 -> npcl(Chathead.FRIENDLY, "Lastly, we have jobs you can get from tutors in Lumbridge. These pay very handsomely early on!")
                8 -> npcl(Chathead.FRIENDLY, "Well, that about covers it. Move along now.")
                9 -> {
                    end()
                    setAttribute(player, GameAttributes.TUTORIAL_STAGE, 59)
                    TutorialStage.load(player, 59)
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FinanceAdvisorDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.NEWBIE_FINANCIAL_ADVISOR_947)
}
