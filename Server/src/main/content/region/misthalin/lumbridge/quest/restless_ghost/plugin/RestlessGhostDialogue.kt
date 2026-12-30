package content.region.misthalin.lumbridge.quest.restless_ghost.plugin

import content.data.Quests
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Restless ghost dialogue.
 * @author 'Vexia
 */
@Initializable
class RestlessGhostDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (args.getOrNull(1) == "skull") {
            npc("If you put it in my coffin, that should do the trick.")
            stage = END_DIALOGUE
        } else {
            player(Chathead.HALF_GUILTY, "Hello, ghost, how are you?")
            stage = 0
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                val questStage = getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName)
                when {
                    !inEquipment(player, Items.GHOSTSPEAK_AMULET_552, 1) -> {
                        npc("Wooo wooo wooooo!")
                        stage = if (inInventory(player, Items.GHOSTSPEAK_AMULET_552, 1)) 3 else 1
                    }
                    questStage == 20 -> npc("Not very good, actually.").also { stage = 40 }
                    questStage == 30 || questStage == 40 -> npc("How are you doing finding my skull?").also { stage = 70 }
                    else -> npc("Fine, thanks.").also { stage = END_DIALOGUE }
                }
            }
            1 -> options("Sorry, I don't speak ghost.", "Ooh, that's interesting.", "Any hints as to where I can find some treasure?").also { stage++ }
            2 -> when (buttonId) {
                1 -> player("Sorry, I don't speak ghost.").also { stage = 4 }
                2 -> player("Ooh, that's interesting.").also { stage = 8 }
                3 -> player("Any hints as to where I can find some treasure?").also { stage = 27 }
            }
            3 -> player("Why can't I understand you? Oh, yeah, it might help", "if I wear this amulet!").also { stage = END_DIALOGUE }
            4 -> npc("Woo woo?").also { stage++ }
            5 -> player("Nope, still don't understand you.").also { stage++ }
            6 -> npc("Woooooo!").also { stage++ }
            7 -> player("Never mind.").also { stage = END_DIALOGUE }
            8 -> npc("Wooo wooo. Woooooooooooooooooo!").also { stage++ }
            9 -> options("Did he really?", "Yea, that's what I thought.").also { stage++ }
            10 -> when (buttonId) {
                1 -> player("Did he really?").also { stage = 11 }
                2 -> player("Yea, that's what I thought.").also { stage = 22 }
            }
            11 -> npc("Woo.").also { stage++ }
            12 -> options("My brother had exactly the same problem.", "Goodbye. Thanks for the chat.").also { stage++ }
            13 -> when (buttonId) {
                1 -> player("My brother had exactly the same problem.").also { stage = 14 }
                2 -> player("Goodbye. Thanks for the chat.").also { stage = 26 }
            }
            14 -> npc("Woo wooooo!").also { stage++ }
            15 -> npc("Wooooo woo woo woo!").also { stage++ }
            16 -> options("Goodbye. Thanks for the chat.", "You'll have to give me the recipe some time.").also { stage++ }
            17 -> when (buttonId) {
                1 -> player("Goodbye. Thanks for the chat.").also { stage = 26 }
                2 -> player("You'll have to give me the recipe some time.").also { stage = 18 }
            }
            18 -> npc("Wooooooo woo woooooooo.").also { stage = 23 }
            22 -> npc("Wooo woooooooooooooo...").also { stage++ }
            23 -> options("Goodbye. Thanks for the chat.", "Hmm, I'm not so sure about that.").also { stage++ }
            24 -> when (buttonId) {
                1 -> player("Goodbye. Thanks for the chat.").also { stage = 26 }
                2 -> player("Hmm, I'm not so sure about that.").also { stage = 32 }
            }
            26 -> npc("Wooo wooo.").also { stage = END_DIALOGUE }
            27 -> npc("Wooooooo woo! Wooooo woo wooooo woowoowoowoo", "Woo wooo. Wooooo woo woo? Woooooooooooooooooo!").also { stage++ }
            28 -> options("Sorry, I don't speak ghost.", "Thank you. You've been very helpful.").also { stage++ }
            29 -> when (buttonId) {
                1 -> player("Sorry, I don't speak ghost.").also { stage = 4 }
                2 -> player("Thank you. You've been very helpful.").also { stage = 30 }
            }
            30 -> npc("Wooooooo.").also { stage = END_DIALOGUE }
            32 -> npc("Wooo woo?").also { stage++ }
            33 -> player("Well, if you insist.").also { stage++ }
            34 -> npc("Wooooooooo!").also { stage++ }
            35 -> player("Ah, well, better be off now.").also { stage++ }
            36 -> npc("Woo.").also { stage++ }
            37 -> player("Bye.").also { stage = END_DIALOGUE }

            40 -> player("What's the problem?").also { stage++ }
            41 -> npc("Did you just understand what I said?").also { stage++ }
            42 -> options("Yep. Now tell me what the problem is.", "No, you sound like you're speaking nonsense to me.", "Wow, this amulet works!").also { stage++ }
            43 -> when (buttonId) {
                1 -> player("Yep. Now tell me what the problem is.").also { stage = 44 }
                2 -> player("No, you sound like you're speaking nonsense to me.").also { stage = 50 }
                3 -> player("Wow, this amulet works!").also { stage = 60 }
            }
            44 -> npc("Wow! This is incredible! I didn't expect anyone to", "ever understand me!").also { stage++ }
            45 -> player("Okay, okay, I can understand you.").also { stage++ }
            46 -> player("But have you any idea why you're doomed to be a ghost?").also { stage++ }
            47 -> npc("Well, to be honest, I'm not sure.").also { stage = 64 }
            50 -> npc("Oh, that's a pity. You got my hopes up there.").also { stage++ }
            51 -> player("Yeah, it is a pity. Sorry about that.").also { stage++ }
            52 -> npc("Hang on a second - you can understand me!").also { stage++ }
            53 -> options("No. I can't.", "Yep, clever, aren't I?").also { stage++ }
            54 -> when (buttonId) {
                1 -> player("No. I can't.").also { stage = 55 }
                2 -> player("Yep, clever, aren't I?").also { stage = 58 }
            }
            55 -> npc("Great.").also { stage++ }
            56 -> npc("The first person I can speak to in ages...").also { stage++ }
            57 -> npc("...and they're a moron.").also { stage = END_DIALOGUE }
            58 -> npc("I'm impressed. You must be very powerful. I don't", "suppose you can stop me being a ghost?").also { stage = 59 }
            59 -> options("Okay, but do you know why you're a ghost?", "No, you're scary!").also { stage = 78 }
            60 -> npc("Oh! It's your amulet that's doing it. I did wonder. I", "don't suppose you can help me? I don't like being a ghost.").also { stage++ }
            61 -> options("Yes, okay. Do you know why you're a ghost?", "No, you're scary!").also { stage = 62 }
            62 -> when (buttonId) {
                1 -> player("Yes, okay. Do you know why you're a ghost?").also { stage = 63 }
                2 -> player("No, you're scary!").also { stage = 75 }
            }
            78 -> when (buttonId) {
                1 -> player("Okay, but do you know why you're a ghost?").also { stage = 63 }
                2 -> player("No, you're scary!").also { stage = 75 }
            }
            63 -> npcl(Chathead.NEUTRAL, "Nope. I just know I can't do much of anything like this.").also { stage++ }
            64 -> npc("I should think it's because I've lost my head.").also { stage++ }
            65 -> player("What? I can see your head perfectly fine. Well, see", "through it at least.").also { stage++ }
            66 -> npc("No, no, I mean from my REAL body. If you look in my", "coffin you'll see my corpse is without its skull.").also { stage++ }
            67 -> npc("Last thing I remember was being attacked by a warlock", "while I was mining. It was at the mine just south of this", "graveyard.").also { stage++ }
            68 -> {
                player("Okay. I'll try to get your skull back for you so you can", "rest in peace.")
                setQuestStage(player, Quests.THE_RESTLESS_GHOST.questName, 30)
                stage = END_DIALOGUE
            }
            70 -> if (inInventory(player, Items.MUDDY_SKULL_553, 1)) {
                player("I found it!").also { stage = 73 }
            } else {
                player("Sorry, I can't find it at the moment.").also { stage = 71 }
            }
            71 -> npc("Ah, well. Keep on looking. I'm pretty sure it's somewhere", "near the mining spot south of here.").also { stage++ }
            72 -> npc("I really hope it's still there somewhere.").also { stage = END_DIALOGUE }
            73 -> npc(Chathead.HAPPY, "Hurrah! Now I can stop being a ghost! You just need to", "put it in my coffin there, then I'll be free!").also { stage = END_DIALOGUE }
            75 -> npc("Great.").also { stage++ }
            76 -> npc("The first person I can speak to in ages...").also { stage++ }
            77 -> npc("...and they're an idiot.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GHOSTX_457)
}
