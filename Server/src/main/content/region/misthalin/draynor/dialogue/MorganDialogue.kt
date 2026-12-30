package content.region.misthalin.draynor.dialogue

import content.data.Quests

import content.region.misthalin.draynor.quest.vampire_slayer.dialogue.MorganVampireDialogue
import core.api.getQuest
import core.api.getQuestStage
import core.api.openDialogue
import core.api.updateQuestTab
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Morgan dialogue.
 * @author 'Vexia
 */
@Initializable
class MorganDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getQuestStage(player, Quests.VAMPIRE_SLAYER.questName) > 1) {
            end()
            openDialogue(player, MorganVampireDialogue())
        } else {
            npc(Chathead.HALF_GUILTY, "Please please help us, bold adventurer!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> player(Chathead.HALF_GUILTY, "What's the problem?").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Our little village has been dreadfully ravaged by an evil", "vampire! He lives in the basement of the manor to the", "north, we need someone to get rid of him once and for", "all!").also { stage++ }
            2 -> options("No, vampires are scary!", "Ok, I'm up for an adventure.", "Have you got any tips on killing the vampire?").also { stage++ }
            3 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "No, vampires are scary!").also { stage = END_DIALOGUE }
                2 -> player(Chathead.HALF_GUILTY, "Ok, I'm up for an adventure.").also { stage = 4 }
                3 -> player(Chathead.HALF_ASKING, "Have you got any tips on killing the vampire?").also { stage = 4 }
            }
            4 -> npc(Chathead.HALF_GUILTY, "I think first you should seek help. I have a friend who", "is a retired vampire hunter, his name is Dr. Harlow. He", "may be able to give you some tips. He can normally be", "found in the Blue Moon Inn in Varrock, he's a bit of").also { stage++ }
            5 -> npc(Chathead.HALF_GUILTY, "an old soak these days. Mention his old friend Morgan,", "I'm sure he wouldn't want me killed by a vampire.").also { stage++ }
            6 -> player(Chathead.HALF_GUILTY, "I'll look him up then.").also { stage++ }
            7 -> {
                getQuest(player, Quests.VAMPIRE_SLAYER.questName).start(player)
                updateQuestTab(player)
                end()
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MorganDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MORGAN_755)
}
