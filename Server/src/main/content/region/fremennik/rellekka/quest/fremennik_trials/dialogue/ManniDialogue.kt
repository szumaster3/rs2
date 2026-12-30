package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.impl.Animator
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Manni dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
@Initializable
class ManniDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        val questStage = getQuestStage(player, Quests.THE_FREMENNIK_TRIALS.questName)

        if (questStage > 0) {
            when {
                inInventory(player, Items.LEGENDARY_COCKTAIL_3707, 1) -> {
                    playerl(Chathead.HAPPY, "Hey. I got your cocktail for you.")
                    stage = 170
                }

                inInventory(player, Items.CHAMPIONS_TOKEN_3706, 1) -> {
                    playerl(Chathead.ASKING, "So it doesn't bother you at all that you just gave up your place here for one drink?")
                    stage = 180
                }

                getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false) -> {
                    playerl(Chathead.ASKING, "Is this trade item for you?")
                    stage = 165
                }

                getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 12 -> {
                    playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find the longhall barkeeps' legendary cocktail, do you?")
                    stage = 162
                }

                getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 11 -> {
                    playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a token to allow a seat at the champions table, do you?")
                    stage = 150
                }

                getAttribute(player, GameAttributes.QUEST_VIKING_MANI_START, false) -> {
                    val kegAvailable = inInventory(player, Items.KEG_OF_BEER_3711)
                    if (kegAvailable) {
                        npc(Chathead.FRIENDLY,"Ah, I see you have your keg of beer. Are ye ready to", "drink against each other?")
                        stage = 101
                    } else {
                        npc(Chathead.FRIENDLY,"Come back when you're ready to begin", "the contest.")
                        stage = END_DIALOGUE
                    }
                }

                getAttribute(player, GameAttributes.QUEST_VIKING_MANI_VOTE, false) -> {
                    player(Chathead.HAPPY, "So I can rely on your vote at the council?")
                    stage = 203
                }

                isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName) -> {
                    playerl(Chathead.HAPPY, "Howdy!")
                    stage = 190
                }

                else -> player(Chathead.FRIENDLY,"Hello there!")
            }
            return true
        } else {
            playerl(Chathead.HAPPY, "Hello there!")
            stage = 200
            return true
        }
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY,"Hello outerlander. I overheard your conversation with", "Brundt just now. You wish to become a member of the", "Fremennik?").also { stage++ }
            1 -> player(Chathead.HAPPY,"That's right! Why, are you on the counsel?").also { stage++ }
            2 -> npc(Chathead.FRIENDLY,"Do not let my drink-ssussed appearance fool you, I", "earnt my place on the council many years past.I am", "always glad to see new blood enter our tribe, and will", "happily vote for you.").also { stage++ }
            3 -> player(Chathead.HAPPY,"Great!").also { stage++ }
            4 -> npc(Chathead.FRIENDLY,"Providing you can pass a little test for me. As a", "Fremennik, you will need to show cunning, stamina,", "fastitude, and an iron constitution. I know of only one", "way to test all of these.").also { stage++ }
            5 -> player(Chathead.HALF_ASKING,"And what's that?").also { stage++ }
            6 -> npc(Chathead.HAPPY,"Why, a drinking contest!").also { stage++ }
            7 -> npc(Chathead.HAPPY,"The task is simple enough! You versus me, a stiff drink", "each, last man standing wins the trial. So what say you?").also { stage++ }
            8 -> options("Yes", "No").also { stage++ }
            9 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING,"A drinking contest? Easy. Set them up, and I'll knock", "them back.").also { stage++ }
                2 -> player(Chathead.NEUTRAL,"I don't like the sound of that.").also { stage = 12 }
            }
            10 -> npc(Chathead.HAPPY,"When you are ready to begin, go and pick up a keg", "from that table over there, and come back here.").also { stage++ }
            11 -> {
                npc(Chathead.HAPPY,"We start when you have your keg of beer with you", "and finish when one of us can drink no more and", "yields.")
                stage = END_DIALOGUE
                setAttribute(player, GameAttributes.QUEST_VIKING_MANI_START, true)
            }
            12 -> npc(Chathead.THINKING,"That's a shame.").also { stage = END_DIALOGUE }
            101 -> options("Yes", "No").also { stage++ }
            102 -> when (buttonId) {
                1 -> player(Chathead.HAPPY,"Yes, let's start this drinking contest!").also { stage++ }
                2 -> player(Chathead.NEUTRAL,"No, I don't think I am.").also { stage = END_DIALOGUE }
            }
            103 -> npc(Chathead.HAPPY,"As you wish outerlander; I will drink first, then you will", "drink.").also { stage++ }
            104 -> {
                end()
                if (!inInventory(player, Items.KEG_OF_BEER_3711) || npc.locks.isInteractionLocked()) return true
                sendMessage(player, "The Fremennik drinks his tankard first. He staggers a little bit.")
                submitWorldPulse(DrinkingPulse(player, npc, getAttribute(player, GameAttributes.QUEST_VIKING_MANI_KEG, false)))
            }
            150 -> npcl(Chathead.HAPPY, "As a matter of fact, I do. I have one right here. I earnt my place here at the longhall for surviving over 5000 battles and raiding parties.").also { stage++ }
            151 -> npcl(Chathead.HAPPY, "Due to my contribution to the tribe, I am now permitted to spend my days here in the longhall listening to the epic tales of the bard, and drinking beer.").also { stage++ }
            152 -> playerl(Chathead.HAPPY, "Cool. That sounds pretty sweet! So I guess you don't want to give it away?").also { stage++ }
            153 -> npcl(Chathead.SAD, "I think it sounds better than it actually is outerlander. I miss my glory days of combat on the battlefield.").also { stage++ }
            154 -> npcl(Chathead.SAD, "And to tell you the truth, the beer here isn't great, and the bards' music is lousy. I would happily give up my token if it were not for the one thing that keeps me here.").also { stage++ }
            155 -> npcl(Chathead.HAPPY, "Our barkeep is one of the best in the world, and has worked in taverns across the land. When she was younger, she experimented a lot with her drinks").also { stage++ }
            156 -> npcl(Chathead.HAPPY, "and invented a cocktail so alcoholic and tasty that it has become something of a legend to all who enjoy a drink.").also { stage++ }
            157 -> npcl(Chathead.SAD, "Unfortunately, she decided that cocktails were not a suitable drink for Fremennik warriors, and vowed to never again make it.").also { stage++ }
            158 -> npcl(Chathead.SAD, "I have been here every day since she returned, hoping that someday she might change her mind and I might try this legendary cocktail for myself. Alas, it has never come to pass...").also { stage++ }
            159 -> npcl(Chathead.SAD, "If you can persuade her to make me her legendary cocktail, I will be happy to never let another drop of alcohol pass my lips, and will give you my champions token.").also { stage++ }
            160 -> playerl(Chathead.THINKING, "That's all?").also { stage++ }
            161 -> {
                npcl(Chathead.NEUTRAL, "That is all.")
                if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 11) {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 12)
                }
                stage = END_DIALOGUE
            }
            162 -> npcl(Chathead.ANNOYED, "Uh... yes, the longhall barkeep has it. So could you get me my drink now please?").also { stage = END_DIALOGUE }
            165 -> npcl(Chathead.ANNOYED, "Not me, no.").also { stage = END_DIALOGUE }
            170 -> {
                if (!removeItem(player, Items.LEGENDARY_COCKTAIL_3707)) {
                    end()
                    return true
                }
                npcl(Chathead.AMAZED, "...It is true! The legendary cocktail! I have waited for this day ever since I first started drinking!")
                addItemOrDrop(player, Items.CHAMPIONS_TOKEN_3706, 1)
                stage++
            }
            171 -> npcl(Chathead.HAPPY, "Here outerlander, you may take my token. I will happily give up my place at the longhalls table of champions just for a taste of this exquisite beverage!").also { stage++ }
            172 -> playerl(Chathead.ASKING, "It's just a drink...").also { stage++ }
            173 -> npcl(Chathead.HAPPY, "No, it is an artform. A drink such as this should be appreciated, and admired.").also { stage++ }
            174 -> npcl(Chathead.HAPPY, "It is like a fine painting, or a tasteful sculpture. If what I hear is true, then all other drinks become like unpalatable water in comparison to this!").also { stage++ }
            175 -> playerl(Chathead.HAPPY, "I guess you're happy with the trade then!").also { stage = END_DIALOGUE }
            180 -> npcl(Chathead.HAPPY, "Ah, but it was not just any drink... It was the finest cocktail ever created! Now that I have tasted it, I need never drink again, for my tastebuds will never be so excited!").also { stage++ }
            181 -> playerl(Chathead.ASKING, "So it was nice?").also { stage++ }
            182 -> npcl(Chathead.HAPPY, "It was... exquisite!").also { stage++ }
            183 -> playerl(Chathead.ASKING, "What did it taste of, then?").also { stage++ }
            184 -> npcl(Chathead.HAPPY, "Mostly tomato juice.").also { stage = END_DIALOGUE }
            190 -> {
                npcl(Chathead.HAPPY, "Hey! It's ${FremennikTrials.getFremennikName(player)}! Let me buy you a drink!")
                if (addItem(player, Items.BEER_1917)) {
                    stage++
                } else {
                    sendMessage(player, "You don't have enough inventory space.")
                    stage = END_DIALOGUE
                }
            }
            191 -> npcl(Chathead.HAPPY, "There ya go! Anyone who can drink like you earns my respect!").also { stage = END_DIALOGUE }
            200 -> npcl(Chathead.HAPPY, "Do not think me rude outerlander, but our customs forbid me talking to you. All contact with outerlanders must be vetted by our chieftain, Brundt.").also { stage++ }
            201 -> playerl(Chathead.ASKING, "Where is this Brundt?").also { stage++ }
            202 -> npcl(Chathead.HAPPY, "He is standing just over there. He will speak for the tribe.").also { stage = END_DIALOGUE }
            203 -> npcl(Chathead.DRUNK, "Absholutely! (hic) You're one mighty drinker!").also { stage = END_DIALOGUE }
        }
        return true
    }

    /**
     * Represents pulse used to drinking the keg in [FremennikTrials].
     */
    class DrinkingPulse(private val player: Player, private val npc: NPC, private val lowAlcohol: Boolean = false) : Pulse(1, player, npc) {

        private var locked = false
        private var wasNeverWalks = false

        private var counter = 0

        private val stages: Map<Int, () -> Unit> by lazy {
            if (!lowAlcohol) {
                mapOf(
                    0  to { lock() },
                    1  to { face() },
                    3  to { npc.animator.animate(Animation(Animations.VIKING_TANKARD_DRINK_1327, Animator.Priority.HIGH)) },
                    5  to { drinkAnimation() },
                    7  to { player.sendMessages("You drink from your keg. You feel extremely drunk..."); player.dialogueInterpreter.sendDialogues(player, Chathead.DRUNK, "Ish no fair!! I canna drink another drop! I alsho", "feel veddy, veddy ill...") },
                    15 to { player.dialogueInterpreter.sendDialogues(npc, Chathead.DRUNK, "I guessh I win then ouddaladder! (hic) Niche try,", "anyway!") },
                )
            } else {
                mapOf(
                    0  to { lock() },
                    1  to { face() },
                    3  to { npc.animator.animate(Animation(Animations.VIKING_TANKARD_DRINK_1327, Animator.Priority.HIGH)) },
                    5  to { drinkAnimation() },
                    7  to { player.sendMessages("You drink from your keg. You don't feel at all drunk."); player.dialogueInterpreter.sendDialogues(player, Chathead.HAPPY, "Aaaah, lovely stuff. So you want to get the next round", "in, or shall I? You don't look so good there!") },
                    15 to { player.dialogueInterpreter.sendDialogues(npc, Chathead.DRUNK, "Wassha? Guh? You drank that whole keg! But it dinnna", "affect you at all! I conshede! You can probably", "outdrink me!") },
                    21 to { player.dialogueInterpreter.sendDialogues(npc, Chathead.DRUNK, "I jusht can't (hic) believe it! Thatsh shome might fine", "drinking legs you got! Anyone who can drink like", "THAT getsh my vote atta somsh.... coumah... gets my", "vote!") },
                    22 to { finish() }
                )
            }
        }

        override fun pulse(): Boolean {
            if (counter == 0 && (npc.locks.isInteractionLocked() || player.locks.isInteractionLocked() ||
                    !getAttribute(player, GameAttributes.QUEST_VIKING_MANI_START, false) ||
                    getAttribute(player, GameAttributes.QUEST_VIKING_MANI_VOTE, false))) return true
            if (counter == 5 && !removeItem(player, Items.KEG_OF_BEER_3711)) return true
            stages[counter]?.invoke()
            return counter++ >= (if (lowAlcohol) 22 else 16)
        }

        private fun lock() {
            wasNeverWalks = npc.isNeverWalks
            locked = true
            player.lock()
            npc.lock()
            npc.isNeverWalks = true
        }

        private fun face() {
            player.face(npc)
            npc.face(player)
        }

        private fun drinkAnimation() {
            player.animator.animate(Animation(Animations.VIKING_KEG_DRINK_FULL_1330, Animator.Priority.HIGH))
            if (lowAlcohol) removeAttribute(player, GameAttributes.QUEST_VIKING_MANI_KEG)
        }

        override fun stop() {
            super.stop()
            if (!locked) return
            locked = false
            player.unlock()
            npc.unlock()
            resetFace(player)
            resetFace(npc)
            npc.isNeverWalks = wasNeverWalks
        }

        /**
         * End of Revellers trial.
         */
        private fun finish() {
            if (getAttribute(player, GameAttributes.QUEST_VIKING_MANI_VOTE, false)) return
            player.removeAttribute(GameAttributes.QUEST_VIKING_MANI_BOMB)
            player.removeAttribute(GameAttributes.QUEST_VIKING_MANI_START)
            player.setAttribute(GameAttributes.QUEST_VIKING_MANI_VOTE, true)
            player.setAttribute(GameAttributes.QUEST_VIKING_VOTES, player.getAttribute(GameAttributes.QUEST_VIKING_VOTES, 0) + 1)
            player.sendMessages("Congratulations! You have completed the Revellers' trial.")
        }
    }

    override fun newInstance(player: Player?): Dialogue = ManniDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_REVELLER_3_1286)
}
