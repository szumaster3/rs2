package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Sigli The Huntsman dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
@Initializable
class SigliTheHuntsmanDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        when {
            inInventory(player, Items.CUSTOM_BOW_STRING_3702, 1) -> {
                npcl(Chathead.HAPPY, "Greetings outerlander.")
                stage = 165
            }

            inInventory(player, Items.TRACKING_MAP_3701, 1) -> {
                playerl(Chathead.ASKING, "So you really don't mind giving this away to me?")
                stage = 170
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false) -> {
                playerl(Chathead.ASKING, "I have an item to trade.")
                stage = 175
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 6 -> {
                npcl(Chathead.HAPPY, "Greetings outerlander.")
                stage = 160
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 5 -> {
                npcl(Chathead.HAPPY, "Greetings outerlander.")
                stage = 150
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_VOTE, false) -> {
                npc("You have my vote!")
                stage = 1000
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_KILL, false) -> {
                npc(
                    "I saw the entire hunt. Let me take that talisman from",
                    "you, I would be honored to speak out for you to our",
                    "council of elders after such a hunt, outerlander."
                )
                stage = 100
            }

            isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName) -> {
                playerl(Chathead.HAPPY, "Hello again Sigli.")
                stage = 180
            }

            player.questRepository.hasStarted(Quests.THE_FREMENNIK_TRIALS.questName) -> {
                npc("What do you want outerlander?")
            }

            else -> {
                npcl(Chathead.HAPPY, "I do not speak to outerlanders. If you have anything of import to say, go and speak to the Chieftain.")
                stage = 1000
            }
        }
        return true
    }


    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player("Are you a member of the council?").also { stage++ }
            1 -> npc("The Fremennik council of elders? I am pleased to say", "that I am. My value as a huntsman is recognized by", "my position there.").also { stage++ }
            2 -> player("I was wondering if I could persuade you to vouch for", "me as a member of your clan?").also { stage++ }
            3 -> npc("You? ... well... I am not totally against the idea", "outerlander. If you can demonstrate some hunting skills", "then perhaps I may offer my vote.").also { stage++ }
            4 -> player("How can I prove my hunting skills to you? I can go", "kill, like, a hundred chickens for you right now!").also { stage++ }
            5 -> npc("Chickens? You think that would impress me?").also { stage++ }
            6 -> player("Cows then? I can kill cows until, er, the cows come", "home.").also { stage++ }
            7 -> npc("No. The prey I have in mind for you to prove your", "worth to me is something far more dangerous. Far", "more difficult. Far more deadly.").also { stage++ }
            8 -> player("Not... Giant Rats?!?!").also { stage++ }
            9 -> npc("I suspect you are mocking me outerlander. You will", "need to prove your skill as a hunter to me by tracking", "and defeating... The Draugen.").also { stage++ }
            10 -> options("What's a Draugen?", "Forget it.").also { stage++ }
            11 -> when (buttonId) {
                1 -> player("What's a Draugen? Some kind of cheap rip-", "off of a dragon?").also { stage++ }
                2 -> player("Forget it.").also { stage = 1000 }
            }
            12 -> npc("Hmmm.. No, the words are slightly similar I suppose,", "but they are very different creatures.").also { stage++ }
            13 -> npc("The Draugen is an evil ghost from Fremennik", "mythology, that devours souls of those brave", "warriors who meet their ends at sea.").also { stage++ }
            14 -> npc("It stalks the coastlines, invisible to all. It brings us bad", "fortunes, and curses our journeys across the seas. It is", "also unkillable by normal means.").also { stage++ }
            15 -> player("...Let me get this straight; You want me to hunt an", "unkillable, invincible, and invisible enemy? How am I", "supposed to do that?").also { stage++ }
            16 -> npc("Well outerlander, should you accept my challenge I will", "show you a special hunter's trick that will help you. Do", "you accept the challenge?").also { stage++ }
            17 -> options("Yes", "No").also { stage++ }
            18 -> when (buttonId) {
                1 -> player("Well, I need every vote I can get in the council of", "elders, but this certainly sounds impossible to do...").also { stage++ }
                2 -> player("No, I don't think I will.").also { stage = 1000 }
            }
            19 -> npc("Not at all outerlander. The Draugen is indeed", "impossible to kill but that is not the same as being", "impossible to fight against.").also { stage++ }
            20 -> npc("Every time he takes a Fremennik life, he gains in", "power, so to keep it from becoming too powerful we", "hunters hunt it and steal its life force.").also { stage++ }
            21 -> {
                if (!hasAnItem(player, Items.HUNTERS_TALISMAN_3696, Items.HUNTERS_TALISMAN_3697).exists() &&
                    !addItem(player, Items.HUNTERS_TALISMAN_3696)
                ) {
                    sendMessage(player, "You don't have enough inventory space.")
                    end()
                    return true
                }
                npc("We do this with a special talisman. Here, take it, it will", "let you track the Draugen while it's invisible, and when", "you defeat it will absorb its essence.")
                stage++
            }
            22 -> npc("I want you to track the Draugen, defeat it, and store", "its essence in that talisman for me. If you can do this", "important task for my clan, I will vote for you.").also { stage++ }
            23 -> npc("Take care of the talisman, and see me when you have", "completed this task.").also { stage = 1000 }
            100 -> {
                if (!getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_KILL, false) ||
                    getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_VOTE, false)
                ) {
                    end()
                    return true
                }
                player("Thanks!")
                removeAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_KILL)
                setAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_VOTE, true)
                setAttribute(player, GameAttributes.QUEST_VIKING_VOTES, getAttribute(player, GameAttributes.QUEST_VIKING_VOTES, 0) + 1)
                removeItem(player, Items.HUNTERS_TALISMAN_3697)
                stage = 1000
            }
            150 -> playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a map to unspoiled hunting grounds, do you?").also { stage++ }
            151 -> npcl(Chathead.HAPPY, "Well, of course I do. I wouldn't be much of a huntsman if I didn't know where to find my prey now, would I outerlander?").also { stage++ }
            152 -> playerl(Chathead.ASKING, "No, I guess not. So can I have it?").also { stage++ }
            153 -> npcl(Chathead.ANNOYED, "Directions to my hunting grounds could mean the end of my livelihood. The only way I would be prepared to give them up would be...").also { stage++ }
            154 -> playerl(Chathead.THINKING, "What? Power? Money? Women? Wine?").also { stage++ }
            155 -> npcl(Chathead.HAPPY, "...a new string for my hunting bow. Not just any bowstring; I need a custom bowstring, balanced for my bow precisely to keep my hunt competitive.").also { stage++ }
            156 -> npcl(Chathead.HAPPY, "Only in this way would I allow the knowledge of my hunting grounds to be passed on to strangers.").also { stage++ }
            157 -> playerl(Chathead.THINKING, "So where would I get that?").also { stage++ }
            158 -> npcl(Chathead.HAPPY, "I have no idea. But then again, I'm happy with my old bowstring and being the only person who knows where my hunting ground is.").also {
                if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 5) {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 6)
                }
                stage = 1000
            }
            160 -> playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a finely balanced custom bowstring, do you?").also { stage++ }
            161 -> npcl(Chathead.ANNOYED, "If I knew I would not have asked you to go and get me one, now would I?").also { stage = 1000 }
            165 -> {
                if (!removeItem(player, Items.CUSTOM_BOW_STRING_3702)) {
                    end()
                    return true
                }
                playerl(Chathead.HAPPY, "Here. I have your bowstring. Give me your map to the hunting grounds.")
                addItemOrDrop(player, Items.TRACKING_MAP_3701, 1)
                stage++
            }
            166 -> npcl(Chathead.HAPPY, "Well met, outerlander. I see some hunting potential within you. Here, take my map, I was getting too dependent on it for my skill anyway.").also { stage = 1000 }
            170 -> npcl(Chathead.HAPPY, "No outerlander... it is hard to explain. That map makes my role as huntsman too easy. I fear my skills are becoming dulled.").also { stage++ }
            171 -> npcl(Chathead.HAPPY, "Now I must track my prey once more. To begin again from scratch... I feel this may keep me sharp.").also { stage = 1000 }
            175 -> npcl(Chathead.ANNOYED, "Not the one I want, outerlander.").also { stage = 1000 }
            180 -> npcl(Chathead.HAPPY, "Hello again to you ${FremennikTrials.getFremennikName(player)}. How goes the hunt?").also { stage++ }
            181 -> playerl(Chathead.ASKING, "They hunt? I've already done your task! That's why I'm a Fremennik now!").also { stage++ }
            182 -> npcl(Chathead.HAPPY, "You think so do you? The Draugen is always out there, just as I and my hunters are always on its trail to keep it at bay. The hunt will never end until I do.").also { stage = 1000 }
            1000 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_SIGLI_1281)
}
