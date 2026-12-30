package content.region.misthalin.varrock.quest.shield_of_arrav.dialogue

import content.data.Quests

import content.region.misthalin.varrock.quest.shield_of_arrav.ShieldofArrav
import core.api.inInventory
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Charlie The Tramp dialogue.
 *
 * # Relations
 * - [Shield of Arrav][content.region.misthalin.varrock.quest.shield_of_arrav.ShieldofArrav]
 * @author qmqz
*/
@Initializable
class CharlieTheTrampDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "Spare some change guv?").also { stage = 0 }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Who are you?", "Sorry, I haven't got any.", "Go get a job!", "Ok. Here you go.", "Is there anything down this alleyway?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_THINKING, "Who are you?").also { stage = 50 }
                2 -> player(Chathead.NEUTRAL, "Sorry, I haven't got any.").also { stage = 100 }
                3 -> player(Chathead.ANNOYED, "Go get a job!").also { stage = 150 }
                4 -> player(Chathead.ANNOYED, "Ok. Here you go.").also { stage = 200 }
                5 -> player(Chathead.ANNOYED, "Is there anything down this alleyway?").also { stage = 250 }
            }

            50 -> npcl(Chathead.FRIENDLY, "Charles. Charles E. Trampin' at your service. Now, about that change you were going to give me...").also { stage = 0 }
            100 -> npc(Chathead.SAD, "Thanks anyways!").also { stage = END_DIALOGUE }
            150 -> npc(Chathead.ANNOYED, "You startin? I hope your nose falls off!").also { stage = END_DIALOGUE }
            200 -> {
                if (inInventory(player, Items.COINS_995, 1)) {
                    player.inventory.remove(Item(Items.COINS_995, 1)).also { end() }
                } else {
                    sendDialogue("You need one coin to give away.").also { stage = END_DIALOGUE }
                }
            }
            201 -> npc(Chathead.HAPPY, "Hey, thanks a lot!").also { stage++ }
            202 -> options("No problem.", "Don't I get some sort of quest hint or something now?").also { stage++ }
            203 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "No problem.").also { stage = END_DIALOGUE }
                2 -> playerl(Chathead.HALF_THINKING, "So... don't I get some sort of quest hint or something now?").also { stage = 220 }
            }
            220 -> npcl(Chathead.ANNOYED, "Huh? What do you mean? That wasn't why I asked you for money.").also { stage++ }
            221 -> npcl(Chathead.SAD, "I just need to eat...").also { stage = END_DIALOGUE }
            250 -> npcl(Chathead.AFRAID, "The ruthless and notorious criminal gang known as the Black Arm Gang have their headquarters down there.").also { stage++ }
            251 -> options("Thank you for the warning!", "Do you think they would let me join?").also { stage++ }
            252 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Thanks for the warning!").also { stage = 270 }
                2 -> player(Chathead.ASKING, "Do you think they would let me join?").also { stage = 280 }
            }
            270 -> npc(Chathead.HAPPY, "Don't worry about it.").also { stage = END_DIALOGUE }
            280 -> if (!ShieldofArrav.isBlackArm(player) && !ShieldofArrav.isPhoenix(player)) {
                npcl(Chathead.SUSPICIOUS, "You never know. You'll find a lady down there called Katrine. Speak to her.").also { stage = 282 }
            } else if (ShieldofArrav.isBlackArm(player)) {
                npcl(Chathead.SUSPICIOUS, "I was under the impression you were already a member...").also {
                    stage = END_DIALOGUE
                }
            } else {
                npcl(Chathead.ANNOYED, "No. You're a collaborator with the Phoenix Gang. There's no way they'll let you join now.").also { stage++ }
            }

            282 -> npc(Chathead.AFRAID, "But don't upset her, she's pretty dangerous.").also { stage++ }
            283 -> npcl(Chathead.FRIENDLY, "I also heard that Reldo the librarian knows more about them, go talk to him.").also { stage++ }

            284 -> {
                if (!player.questRepository.hasStarted(Quests.SHIELD_OF_ARRAV.questName)) {
                    setQuestStage(player, Quests.SHIELD_OF_ARRAV.questName, 50)
                } else if (!ShieldofArrav.isBlackArm(player) && !ShieldofArrav.isPhoenix(player)) {
                    setQuestStage(player, Quests.SHIELD_OF_ARRAV.questName, 50)
                }
                end()
            }

            291 -> options("How did you know I was in the Phoenix Gang?", "Any ideas how I could get in there then?").also { stage++ }

            292 -> when (buttonId) {
                1 -> player(Chathead.SUSPICIOUS, "How did you know I was in the Phoenix Gang?").also { stage = 300 }
                2 -> player(Chathead.SUSPICIOUS, "Any ideas how I could get in there then?").also { stage = 302 }
            }
            300 -> npcl(Chathead.NEUTRAL, "In my current profession I spend a lot of time on the streets and you hear these sorta things sometimes.").also { stage++ }
            301 -> player(Chathead.ASKING, "Any ideas how I could get in there then?").also { stage++ }
            302 -> npc(Chathead.THINKING, "Hmmm. I dunno.").also { stage++ }
            303 -> npcl(Chathead.THINKING, "Your best bet would probably be to find someone else... Someone who ISN'T a member of the Phoenix Gang, and get them to infiltrate the ranks of the Black Arm Gang for you.").also { stage++ }
            304 -> npcl(Chathead.THINKING, "If you find someone like that, tell 'em to come to me first.").also { stage++ }
            305 -> options("Ok. Good plan!", "Like who?").also { stage++ }
            306 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Ok. Good plan!").also { stage = 310 }
                2 -> player(Chathead.ASKING, "Like who?").also { stage = 320 }
            }
            310 -> npc(Chathead.LAUGH, "I'm not just a pretty face!").also { stage = END_DIALOGUE }
            320 -> npcl(Chathead.NEUTRAL, "There's plenty of other adventurers about besides yourself. I'm sure if you asked one of them nicely they would help you.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CharlieTheTrampDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.TRAMPPG_641)
}
