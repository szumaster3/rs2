package content.region.kandarin.gnome_stronghold.dialogue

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
import shared.consts.Vars

/**
 * Represents the Gunnjorn dialogue.
 */
@Initializable
class GunnjornDialogue(player: Player? = null): Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getVarbit(player, Vars.VARBIT_QUEST_HORROR_FROM_THE_DEEP_PROGRESS_34) == 1 &&
            getQuestStage(player, Quests.HORROR_FROM_THE_DEEP.questName) < 30 &&
            !hasAnItem(player, Items.LIGHTHOUSE_KEY_3848).exists()
        ) {
            options("Talk about Horror from the Deep.", "Talk about the Agility course.", "Talk about the wall after the log balance.", "Nothing.").also { stage = 1 }
        } else {
            options("Talk about the Agility course.", "Talk about the wall after the log balance.", "Can I talk about rewards?", "Nothing.").also { stage = 2 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int, ): Boolean {
        when (stage) {
            1 -> when (buttonId) {
                1 -> npc(Chathead.FRIENDLY, "Haha welcome to my obstacle course. Have fun, but", "remember this isn't a child's playground. People have", "died here.").also { stage = 20 }
                2 -> playerl(Chathead.FRIENDLY, "Hey there. What is this place?").also { stage = 3 }
                3 -> playerl(Chathead.FRIENDLY, "What's wrong with the wall after the log balance?").also { stage = 6 }

                4 -> playerl(Chathead.FRIENDLY, "Nothing.").also { stage = 15 }
            }

            2 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Hey there. What is this place?").also { stage = 3 }
                2 -> playerl(Chathead.FRIENDLY, "What's wrong with the wall after the log balance?").also { stage = 6 }
                3 -> playerl(Chathead.FRIENDLY, "Can I talk about rewards?").also { stage = 16 }
                4 -> playerl(Chathead.FRIENDLY, "Nothing.").also { stage = 15 }
            }
            3 -> npc(Chathead.FRIENDLY, "Haha welcome to my obstacle course. Have fun, but", "remember this isn't a child's playground. People have", "died here.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "This course starts at the ropeswings to the east. When you've done the swing, head across the slippery log to the building. When you've traversed the obstacles inside, you'll come out on the other side.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "From there, head across the low walls to finish. If you've done all the obstacles as I've described, and in order, you'll get a lap bonus.").also { stage = END_DIALOGUE }
            6 -> npcl(Chathead.FRIENDLY, "The wall after the log balance? Nothing, really. I just put some tough material on it, giving some people something to grip hold of.").also { stage++ }
            7 -> playerl(Chathead.FRIENDLY, "Why would you do that?").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "So people like you can have a tougher route round this course. Me and a mate get together and set up a new challenge that only the truly agile will conquer.").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "The extra stuff starts at that wall; so, if you think you're up to it, I suggest you scramble up there after the log balance.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "Sounds interesting. Anything else I should know?").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "Nothing, really. Just make sure you complete the other obstacles before ya do. If you finish a full lap, you'll get an increased bonus for doing the tougher route.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "If you manage to do 250 laps of this advanced route without a single mistake, I'll let you have a special item.").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "I'll keep track of your lap tallies, so you can check how you're getting on with me at any time.").also { stage++ }
            14 -> playerl(Chathead.FRIENDLY, "That's all I need for now. Bye.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Bye for now. Come back if you need any help.").also { stage = END_DIALOGUE }
            16 -> npcl(Chathead.FRIENDLY, "There's no reward for you just yet. Your lap count is only 0. It's 250 successful laps or no reward.").also { stage = END_DIALOGUE }

            /*
             * Horror from the deep dialogue.
             */

            20 -> playerl(Chathead.HALF_ASKING, "Hi, are you called Gunnjorn?").also { stage++ }
            21 -> npc(Chathead.FRIENDLY, "Why, indeed I am. I own this agility course, it can be", "very dangerous!").also { stage++ }
            22 -> player(Chathead.FRIENDLY, "Yeah, that's great. Anyway, I understand you have a", "cousin named Larrissa who gave you a key...?").also { stage++ }
            23 -> npc(Chathead.FRIENDLY, "Yes, she did! How did you know of this? She said she", "probably wouldn't need it, but gave it to me for safe", "keeping just in case.").also { stage++ }
            24 -> player(Chathead.FRIENDLY, "Well, something has happened at the lighthouse, and she", "has been locked out. I need you to give me her key.").also { stage++ }
            25 -> {
                val quest = Quests.HORROR_FROM_THE_DEEP.questName
                val progress = getQuestStage(player, quest)
                stage = END_DIALOGUE
                if (progress >= 30 || hasAnItem(player, Items.LIGHTHOUSE_KEY_3848).exists()) {
                    end()
                } else if (addItem(player, Items.LIGHTHOUSE_KEY_3848)) {
                    npc("Sure. Here you go.")
                    if (progress < 5) setQuestStage(player, quest, 5)
                } else {
                    npc(Chathead.HALF_GUILTY, "Well, I would give you the key, but apparently you", "don't have any room.")
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GunnjornDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GUNNJORN_607)
}
