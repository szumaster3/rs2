package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Sigmund dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
@Initializable
class SigmundDialogue(player: Player? = null) : Dialogue(player) {

    private val questItems = intArrayOf(
        Items.FREMENNIK_BALLAD_3699,
        Items.EXOTIC_FLOWER_3698,
        Items.STURDY_BOOTS_3700,
        Items.CUSTOM_BOW_STRING_3702,
        Items.TRACKING_MAP_3701,
        Items.UNUSUAL_FISH_3703,
        Items.SEA_FISHING_MAP_3704,
        Items.WEATHER_FORECAST_3705,
        Items.CHAMPIONS_TOKEN_3706,
        Items.LEGENDARY_COCKTAIL_3707,
        Items.FISCAL_STATEMENT_3708,
        Items.PROMISSORY_NOTE_3709,
        Items.WARRIORS_CONTRACT_3710,
    )

    private fun canRecoverTradeItem(): Boolean =
        getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, false) &&
            (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 14 ||
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false)) &&
            !hasAnItem(player, *questItems).exists()

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        when {
            isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName) -> {
                playerl(Chathead.HAPPY, "Hello there!")
                stage = 50
            }

            !player.questRepository.hasStarted(Quests.THE_FREMENNIK_TRIALS.questName) -> {
                playerl(Chathead.HAPPY, "Hello there!")
                stage = 60
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_VOTE, false) -> {
                playerl(Chathead.HAPPY, "Hello there!")
                stage = 40
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, false) &&
                inInventory(player, Items.EXOTIC_FLOWER_3698, 1) -> {
                playerl(Chathead.HAPPY, "Here's that flower you wanted.")
                stage = 30
            }

            canRecoverTradeItem() -> {
                npcl(Chathead.ASKING, "So... how goes it outerlander? Did you manage to obtain my flower for me yet? Or do you lack the necessary merchanting skills?")
                stage = 35
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, false) -> {
                playerl(Chathead.HAPPY, "Hello there!")
                stage = 25
            }

            else -> {
                playerl(Chathead.HAPPY, "Hello there!")
                stage = 1
            }
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> npcl(Chathead.NEUTRAL, "Hello outlander.").also { stage++ }
            2 -> playerl(Chathead.NEUTRAL, "Are you a member of the council?").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "That I am outlander; it is a position that brings my family and I pride.").also { stage++ }
            4 -> playerl(Chathead.NEUTRAL, "I was wondering if I can count on your vote at the council of elders?").also { stage++ }
            5 -> npcl(Chathead.THINKING, "You wish to become a Fremennik? I may be persuaded to swing my vote to your favor, but you will first need to do a little task for me.").also { stage++ }
            6 -> playerl(Chathead.ANNOYED, "How did I know it wouldn't be that simple for your vote?").also { stage++ }
            7 -> npcl(Chathead.NEUTRAL, "Calm yourself outerlander. It is but a small task really... I simply require a flower.").also { stage++ }
            8 -> playerl(Chathead.ASKING, "A flower? What's the catch?").also { stage++ }
            9 -> npcl(Chathead.NEUTRAL, "The catch? Well, it is not just any flower. Someone in this town has an extremely unique flower from a far off land that they picked up on their travels.").also { stage++ }
            10 -> npcl(Chathead.NEUTRAL, "I would like you to demonstrate your merchanting skills to me by persuading them to part with it, and then give it to me for my vote.").also { stage++ }
            11 -> playerl(Chathead.THINKING, "Well... I guess that doesn't sound too hard.").also { stage++ }
            12 -> npcl(Chathead.HAPPY, "Excellent! You will obtain this flower for me, then?").also { stage++ }
            13 -> options("Yes", "No").also { stage++ }
            14 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "Okay. I don't think this will be too difficult. Any suggestions on where to start looking for this flower?").also {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, true)
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 1)
                    stage++
                }
                2 -> playerl(Chathead.ANNOYED, "You know what? No. This all sounds like a lot of hassle to me, and frankly I just can't be bothered with it right now. I'll go get someone else to vote for me.").also { stage = 20 }
            }
            15 -> npcl(Chathead.THINKING, "Ah, well outerlander, if I knew where to start looking I would simply do it myself!").also { stage++ }
            16 -> playerl(Chathead.ANNOYED, "No help at ALL?").also { stage++ }
            17 -> npcl(Chathead.NEUTRAL, "We are a very insular clan, so I would not expect you to have to leave this town to find whatever you need.").also { stage = 1000 }
            20 -> npcl(Chathead.NEUTRAL, "As you wish outlander. If you change your mind, come and see me again; I am very interested in getting my hands on that flower").also { stage = 1000 }
            25 -> npcl(Chathead.ASKING, "So... how goes it outerlander? Did you manage to obtain my flower for me yet? Or do you lack the necessary merchanting skills?").also { stage++ }
            26 -> playerl(Chathead.ASKING, "I'm still working on it... Do you have any suggestion where to start looking for it?").also { stage++ }
            27 -> npcl(Chathead.THINKING, "I suggest you ask around the other Fremennik in the town. A good merchant will find exactly what their customer needs somewhere.").also { stage = 1000 }
            30 -> {
                if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_VOTE, false) ||
                    !getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, false) ||
                    !removeItem(player, Items.EXOTIC_FLOWER_3698)
                ) {
                    end()
                    return true
                }
                npcl(Chathead.AMAZED, "Incredible! Your merchanting skills might even match my own! I have no choice but to recommend you to the council of elders!")
                removeAttributes(
                    player,
                    GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS,
                    GameAttributes.QUEST_VIKING_SIGMUND_START,
                    GameAttributes.QUEST_VIKING_SIGMUND_RETURN
                )
                setAttribute(player, GameAttributes.QUEST_VIKING_VOTES, getAttribute(player, GameAttributes.QUEST_VIKING_VOTES, 0) + 1)
                setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_VOTE, true)
                stage = 1000
            }
            35 -> playerl(Chathead.ASKING, "I'm still working on it... Do you have any suggestion where to start looking for it?").also { stage++ }
            36 -> npcl(Chathead.ASKING, "I suggest you ask around the other Fremennik in the town. A good merchant will find exactly what their customer needs somewhere.").also { stage++ }
            37 -> playerl(Chathead.ASKING, "I was making some trades, but then I lost the goods...").also { stage++ }
            38 -> npcl(Chathead.THINKING, "Hmmm... well try and start again at the beginning. And try to be more careful of your wares in future.").also {
                if (canRecoverTradeItem()) {
                    if (!addItem(player, Items.PROMISSORY_NOTE_3709)) {
                        sendMessage(player, "You don't have enough inventory space.")
                    }
                }
                stage = 1000
            }
            40 -> npcl(Chathead.HAPPY, "Hello again outerlander! I am amazed once more at your apparent skill at merchanting!").also { stage++ }
            41 -> playerl(Chathead.HAPPY, "So I can count on your vote at the council of elders?").also { stage++ }
            42 -> npcl(Chathead.HAPPY, "Absolutely, outerlander. Your merchanting skills will be a real boon to the Fremennik.").also { stage = 1000 }
            50 -> npcl(Chathead.HAPPY, "Greetings again ${if (player?.isMale == true) "brother" else "sister"} ${FremennikTrials.getFremennikName(player!!)}! What can I do for you this day?",).also { stage++ }
            51 -> options("Can I see your wares?", "Nothing thanks").also { stage++ }
            52 -> when (buttonId) {
                1 -> playerl(Chathead.HAPPY, "Can I see your wares?").also { stage++ }
                2 -> playerl(Chathead.HAPPY, "Nothing thanks").also { stage = 55 }
            }
            53 -> npcl(Chathead.HAPPY, "Certainly, ${FremennikTrials.getFremennikName(player!!)}.").also { stage = 54 }
            54 -> {
                end()
                openNpcShop(player, NPCs.VIKING_SIGMUND_1282)
            }
            55 -> npcl(Chathead.HAPPY, "Well, feel free to stop by anytime you wish ${FremennikTrials.getFremennikName(player!!)}. You are always welcome here!").also { stage = 1000 }
            60 -> npcl(Chathead.HAPPY, "Hello outerlander. By the laws of our tribe, I am afraid I may not speak to you without the express permission of the chieftain.").also { stage++ }
            61 -> playerl(Chathead.ASKING, "Where would I find him?").also { stage++ }
            62 -> npcl(Chathead.HAPPY, "In the longhall, outerlander.").also { stage = 1000 }
            1000 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_SIGMUND_1282)
}
