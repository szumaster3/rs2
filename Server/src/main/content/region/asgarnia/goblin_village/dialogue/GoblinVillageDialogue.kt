package content.region.asgarnia.goblin_village.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the Goblin Village dialogue.
 * @author 'Vexia
 */
@Initializable
class GoblinVillageDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val rand = RandomFunction.random(5)
        when (rand) {
            0 -> {
                npc(Chathead.OLD_DEFAULT, "I kill you human!")
                stage = 17
            }
            1 -> npc(Chathead.OLD_DEFAULT, "Go away smelly human!").also { stage = 17 }
            2 -> npc(Chathead.OLD_DEFAULT, "Happy goblin new century!").also { stage = 0 }
            3 -> npc(Chathead.OLD_DEFAULT, "What you doing here?").also { stage = 2 }
            4 -> if (isQuestComplete(player, Quests.GOBLIN_DIPLOMACY.questName)) {
                npc(Chathead.OLD_DEFAULT, "Brown armour best!").also { stage = 7 }
            } else {
                npc(Chathead.OLD_DEFAULT, "Go away smelly human!").also { stage = 17 }
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Happy new century!", "What is the goblin new century?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Happy new century!").also { stage = END_DIALOGUE }
                2 -> player(Chathead.HALF_GUILTY, "What is the goblin new century?").also { stage = 10 }
            }
            2 -> options("I'm here to kill all you goblins!", "I'm just looking around.").also { stage++ }
            3 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "I'm here to kill all you goblins!").also { stage++ }
                2 -> player(Chathead.HALF_GUILTY, "I'm just looking around.").also { stage = 5 }
            }
            4 -> npc(Chathead.OLD_DEFAULT, "I kill you!").also { stage = 17 }

            5 -> npc(Chathead.OLD_DEFAULT, "Me not sure that allowed. You have to check with", "generals.").also { stage = END_DIALOGUE }
            6 -> npc(Chathead.OLD_DEFAULT, "I kill you human!").also { stage = 17 }
            7 -> options("Err, okay.", "Why is brown best?").also { stage++ }
            8 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Err, okay.").also { stage = END_DIALOGUE }
                2 -> player(Chathead.THINKING, "Why is brown best?").also { stage++ }
            }
            9 -> npc(Chathead.OLD_DEFAULT, "General Wartface and General Bentnoze both say it is.", "And normally they never agree!").also { stage = 21 }
            10 -> npcl(Chathead.OLD_DEFAULT, "Goblin century mark year of big battle on Plain of Mud. That when Big High War God give us commandments.").also { stage++ }
            11 -> options("Who is the Big High War God?", "What are the goblin commandments?", "Where is the Plain of Mud?", "I need to go.").also { stage++ }
            12 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "Who is the Big High War God?").also { stage++ }
                2 -> playerl(Chathead.HALF_ASKING, "What are the goblin commandments?").also { stage = 18 }
                3 -> playerl(Chathead.HALF_ASKING, "Where is the Plain of Mud?").also { stage = 20 }
                4 -> end()
            }
            13 -> npcl(Chathead.OLD_DEFAULT, "Big High War God take goblins and make them strong! Without him, we small and weak and stupid.").also { stage++ }
            14 -> npcl(Chathead.OLD_DEFAULT, "But thanks to Big High War God, we most powerful race in Gielinor!").also { stage++ }
            15 -> playerl(Chathead.THINKING, "Umm... you're clearly not the most powerful race in Gielinor.").also { stage++ }
            16 -> npcl(Chathead.OLD_DEFAULT, "Not to doubt word of Big High War God! I kill you!").also { stage++ }
            17 -> {
                end()
                npc.attack(player)
            }

            18 -> npcl(Chathead.OLD_DEFAULT, "Slay enemies of Big High War God! Not show mercy! Not run from battle! Not doubt word of Big High War God!").also { stage++ }
            19 -> npcl(Chathead.OLD_DEFAULT, "Without commandments we not know right from wrong. We be like other races who not know war is good!").also { stage = 17 }
            20 -> npcl(Chathead.OLD_DEFAULT, "That goblin secret! No human ever find Plain of Mud!").also { stage = 17 }
            21 -> if (npc.id in NPCs.GOBLIN_GREEN_SOLDIER_2_4486..NPCs.GOBLIN_GREEN_SOLDIER_8_4492) {
                player(Chathead.THINKING, "But you're still wearing green armour!").also { stage++ }
            } else {
                player(Chathead.THINKING, "But you're still wearing red armour!").also { stage += 2 }
            }
            22 -> npcl(Chathead.OLD_DEFAULT, "Um... my brown armour getting wash.").also { stage = END_DIALOGUE }
            23 -> npcl(Chathead.OLD_DEFAULT, "It not red, it just red-ish brown!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.GOBLIN_RED_SOLDIER_6_4483,
        NPCs.GOBLIN_GREEN_SOLDIER_4_4488,
        NPCs.GOBLIN_GREEN_SOLDIER_5_4489,
        NPCs.GOBLIN_RED_SOLDIER_7_4484,
        NPCs.GOBLIN_GREEN_SOLDIER_7_4491,
        NPCs.GOBLIN_RED_SOLDIER_8_4485,
        NPCs.GOBLIN_GREEN_SOLDIER_2_4486,
        NPCs.GOBLIN_GREEN_SOLDIER_8_4492,
        NPCs.GOBLIN_GREEN_SOLDIER_3_4487,
        NPCs.GOBLIN_RED_SOLDIER_4_4481,
        NPCs.GOBLIN_RED_SOLDIER_2_4479,
        NPCs.GOBLIN_RED_SOLDIER_5_4482,
        NPCs.GOBLIN_RED_SOLDIER_3_4480,
    )
}
