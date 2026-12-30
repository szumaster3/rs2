package content.region.misthalin.draynor.manor.quest.ernest_the_chicken.dialogue

import content.data.Quests

import core.api.finishQuest
import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.playGlobalAudio
import core.api.runTask
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * @author 'Vexia
 */
@Initializable
class ErnestDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Thank you sir. It was dreadfully irritating being a", "chicken. How can I ever thank you?")
        stage = 1
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> player(Chathead.HALF_GUILTY, "Well a cash reward is always nice...").also { stage++ }
            2 -> npc(Chathead.HALF_GUILTY, "Of course, of course.").also { stage++ }
            3 -> {
                runTask(player, 1) {
                    npc.clear()
                    end()
                }
            }
        }
        return true
    }

    override fun close(): Boolean {
        finish()
        return super.close()
    }

    override fun finish() {
        if (isQuestComplete(player, Quests.ERNEST_THE_CHICKEN.questName)) {
            playGlobalAudio(player.location, Sounds.CHICKEN_INTO_HUMAN_1564)
            npc.clear()
            return
        }
        if (getQuestStage(player, Quests.ERNEST_THE_CHICKEN.questName) != 20 ||
            npc.getAttribute<Player?>("target", null) != player) return
        npc.clear()
        finishQuest(player, Quests.ERNEST_THE_CHICKEN.questName)
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ERNEST_287)
}
