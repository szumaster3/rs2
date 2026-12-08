package content.region.misthalin.dialogue

import content.data.Quests

import content.minigame.allfiredup.dialogue.KingRoaldAFUDialogue
import content.region.misthalin.silvarea.quest.priest.dialogue.KingRoaldPriestInPerilDialogue
import content.region.misthalin.varrock.quest.firedup.dialogue.KingRoaldDialogueFile
import content.region.misthalin.varrock.quest.phoenixgang.dialogue.KingRoaldDialogue
import core.api.getAttribute
import core.api.getQuestStage
import core.api.hasStarted
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.tools.DIALOGUE_INITIAL_OPTIONS_HANDLE
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * @author Ceikry
 */
class KingRoaldDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getAttribute(player, "afu-mini:ring", false) || getAttribute(player, "afu-mini:gloves", false) || getAttribute(player, "afu-mini:adze", false)) {
            player("Your Majesty! I did it!")
            loadFile(KingRoaldAFUDialogue())
            return true
        }
        if (isQuestComplete(player, Quests.PRIEST_IN_PERIL.questName)) {
            if (!hasStarted(player, Quests.ALL_FIRED_UP.questName) || getQuestStage(player, Quests.ALL_FIRED_UP.questName) == 90) {
                addOption(Quests.ALL_FIRED_UP.questName, KingRoaldDialogueFile(getQuestStage(player, Quests.ALL_FIRED_UP.questName)))
            }
        } else {
            addOption(Quests.PRIEST_IN_PERIL.questName, KingRoaldPriestInPerilDialogue(getQuestStage(player, Quests.PRIEST_IN_PERIL.questName)))
        }
        if (
            getQuestStage(player, Quests.SHIELD_OF_ARRAV.questName) > 0 && !isQuestComplete(player, Quests.SHIELD_OF_ARRAV.questName)) {
            addOption(Quests.SHIELD_OF_ARRAV.questName, KingRoaldDialogue())
        }
        if (!sendChoices()) {
            player("Greetings, your Majesty.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            DIALOGUE_INITIAL_OPTIONS_HANDLE -> {
                player("Greetings, your Majesty.")
                loadFile(optionFiles[buttonId - 1])
            }
            START_DIALOGUE -> npc(FaceAnim.HALF_ASKING, "Do you have anything of importance to say?").also { stage++ }
            1 -> player(FaceAnim.HALF_GUILTY, "...Not really.").also { stage++ }
            2 -> npc(FaceAnim.HALF_GUILTY, "You will have to excuse me, then. I am very busy as I", "have a kingdom to run!").also { stage = END_DIALOGUE }
            END_DIALOGUE -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.KING_ROALD_648,
        NPCs.KING_ROALD_CUTSCENE_2590,
        NPCs.SUROK_KING_5838,
    )
}
