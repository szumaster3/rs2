package content.minigame.rat_pits.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Gambler dialogue.
 */
@Initializable
class GamblerDialogue(player: Player? = null) : Dialogue(player) {

    private var coinsAmount = 0

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if(npc.id == NPCs.VC_GAMBLER_POOR2_3006) {
            playerl(Chathead.HAPPY, "Good day.").also { stage = 39 }
        } else {
            playerl(Chathead.FRIENDLY, "Hello!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0  -> playerl(Chathead.FRIENDLY, "What are you doing here?").also { stage++ }
            1  -> npcl(Chathead.FRIENDLY, "Trying to win my shirt back. I lost it last night in a silly bet.").also { stage++ }
            2  -> playerl(Chathead.FRIENDLY, "Well I hope your luck improves. I doubt it can get any worse.").also { stage++ }
            3  -> npcl(Chathead.FRIENDLY, "Well I've little left to lose, maybe some more hair and my trousers.").also { stage++ }
            4  -> playerl(Chathead.FRIENDLY, "I really think you should try to hold on to them.").also { stage++ }
            5  -> playerl(Chathead.FRIENDLY, "So how do these rat pits work?").also { stage++ }
            6  -> npcl(Chathead.FRIENDLY, "Things work simply in the Ardougne ratpits.").also { stage++ }
            7  -> npcl(Chathead.FRIENDLY, "If you have a kitten and at least 100 coins you can challenge someone else who also has a kitten and some spare change.").also { stage++ }
            8  -> playerl(Chathead.FRIENDLY, "That sounds simple enough so far.").also { stage++ }
            9  -> npcl(Chathead.FRIENDLY, "You then agree on a wager. It's rumoured that some ratcatchers can talk to their own cats and give them tactics to aid them.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "So then how do you win the challenge?").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "I was just getting to that. Both the gamblers' cats are placed inside of the fenced off area, and whoever kills 5 rats first wins.").also { stage++ }
            12 -> options("That sounds vile and cruel.", "It sounds a little dangerous for my cat.", "Wow that sounds like fun!", "Is there a limit to how much you can bet?", "Can I challenge you and your cat?").also { stage++ }
            13 -> when(buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "That sounds vile and cruel.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "It sounds a little dangerous for my cat.").also { stage = 18 }
                3 -> playerl(Chathead.FRIENDLY, "Wow that sounds like fun!").also { stage = 26 }
                4 -> playerl(Chathead.FRIENDLY, "Is there a limit to how much you can bet?").also { stage = 28 }
                5 -> playerl(Chathead.FRIENDLY, "Can I challenge you and your cat?").also { stage = 32 }
            }
            14 -> npcl(Chathead.FRIENDLY, "It's a cruel world and the pits are no exception.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Every day guards are killed for no better reason than to sate the bloodlust of some despicable adventurer.").also { stage++ }
            16 -> options("One more thing...", "Thanks for your help.").also { stage++ }
            17 -> when(buttonId) {
                1 -> options("That sounds vile and cruel.", "It sounds a little dangerous for my cat.", "Wow that sounds like fun!", "Is there a limit to how much you can bet?", "Can I challenge you and your cat?").also { stage = 13 }
                2 -> playerl(Chathead.FRIENDLY, "Thanks for your help.").also { stage = END_DIALOGUE }
            }
            18 -> npcl(Chathead.FRIENDLY, "I agree. Cats have been known to be killed in fights.").also { stage++ }
            19 -> playerl(Chathead.FRIENDLY, "Oh how terrible. Is there nothing you can do to save your cat?").also { stage++ }
            20 -> npcl(Chathead.FRIENDLY, "Of course there is, you can instruct it to be cautious, and it will leave once it feels as if it is in danger.").also { stage++ }
            21 -> playerl(Chathead.FRIENDLY, "Oh that sounds quite wise.").also { stage++ }
            22 -> npcl(Chathead.FRIENDLY, "That depends on how you value your cat.").also { stage++ }
            23 -> playerl(Chathead.FRIENDLY, "Sorry, I don't follow.").also { stage++ }
            24 -> npcl(Chathead.FRIENDLY, "Well if your cat dies or it runs away you lose.").also { stage++ }
            25 -> npcl(Chathead.FRIENDLY, "So the longer it stays in the fight the better chance you have of winning.").also { stage = 16 }
            26 -> npcl(Chathead.FRIENDLY, "I don't know about that.").also { stage++ }
            27 -> npcl(Chathead.FRIENDLY, "One thing I know though is that it's a quick way to make and lose money.").also { stage = 16 }
            28 -> npcl(Chathead.FRIENDLY, "Hmmm...let me see. If I'm not mistaken, you can currently bet up to a maximum of $coinsAmount coins.").also { stage++ }
            29 -> playerl(Chathead.FRIENDLY, "That sounds like a silly amount of money to bet on a cat fight.").also { stage++ }
            30 -> npcl(Chathead.FRIENDLY, "You'd be surprised what some people would be willing to bet.").also { stage++ }
            31 -> npcl(Chathead.FRIENDLY, "There is a minimum bet of 100 coins too.").also { stage = 16 }
            32 -> npcl(Chathead.FRIENDLY, "No, not now, we don't really bet with outsiders.").also { stage++ }
            33 -> playerl(Chathead.FRIENDLY, "But I'm not an outsider, am I not inside in the pits now?").also { stage++ }
            34 -> npcl(Chathead.FRIENDLY, "I don't know, maybe once you've done something to win over my trust.").also { stage++ }
            35 -> playerl(Chathead.FRIENDLY, "Can it be bought?").also { stage++ }
            36 -> npcl(Chathead.FRIENDLY, "What?").also { stage++ }
            37 -> playerl(Chathead.FRIENDLY, "Your trust.").also { stage++ }
            38 -> npcl(Chathead.FRIENDLY, "No. Regular townsfolk don't like us, which leads us to distrust them and anyone else.").also { stage = 16 }
            39 -> playerl(Chathead.FRIENDLY, "Good day.").also { stage++ }
            40 -> npcl(Chathead.FRIENDLY, "What's so good about it?").also { stage++ }
            41 -> playerl(Chathead.FRIENDLY, "What's eating you.").also { stage++ }
            42 -> npcl(Chathead.FRIENDLY, "I'm ruined, all because of that stupid cat! It has ruined me.").also { stage++ }
            43 -> npcl(Chathead.FRIENDLY, "Why did it have to get itself killed? Why?").also { stage++ }
            44 -> playerl(Chathead.FRIENDLY, core.tools.BLUE + "*Aside* I think I should leave him alone. He seems a little upset right now.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GamblerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(
        NPCs.VC_GAMBLER_RICH1_2998,
        NPCs.GAMBLER_2999,
        NPCs.VC_GAMBLER_RICH4_3001,
        NPCs.VC_GAMBLER_WOMAN1_3002,
        NPCs.VC_GAMBLER_WOMAN2_3003,
        NPCs.VC_GAMBLER_WOMAN3_3004,
        NPCs.VC_GAMBLER_POOR1_3005,
        NPCs.VC_GAMBLER_POOR2_3006
    )
}