package content.region.islands.entrana.quest.enlightened_journey.plugin

import content.data.Quests

import content.region.islands.entrana.quest.enlightened_journey.cutscene.AirBalloonCutscene
import content.region.islands.entrana.quest.enlightened_journey.dialogue.AugusteDialogue
import content.region.islands.entrana.quest.enlightened_journey.dialogue.AugusteFirstTalkAfterQuestDialogue
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.*

class EnlightenedJourneyPlugin : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.SCENERY, Items.WILLOW_BRANCH_5933, Scenery.BASKET_19132) { player, _, _ ->
            if (getQuestStage(player, Quests.ENLIGHTENED_JOURNEY.questName) == 7) {
                if (!removeItem(player, Item(Items.WILLOW_BRANCH_5933, 12))) {
                    sendMessage(player, "You do not have enough willow branches.")
                } else {
                    setQuestStage(player, Quests.ENLIGHTENED_JOURNEY.questName, 8)
                    setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_ENTRANA_BALLOON_2867, 2, true)
                    sendNPCDialogue(player, NPCs.AUGUSTE_5049, "Great! Let me just put it together and we'll be ready to lift off! Speak to me again in a moment.")
                    val origin = player.location
                    runTask(player, 3) {
                        if (player.isActive && player.location == origin) AirBalloonCutscene(player).start(true)
                    }
                }
            }
            return@onUseWith true
        }

        on(NPCs.AUGUSTE_5049, IntType.NPC, "talk-to"){p,_ ->
            if (isQuestComplete(p, Quests.ENLIGHTENED_JOURNEY.questName) && getVarbit(p, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868) == 1) {
                setVarbit(p, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868, 2, true)
            }
            if(getVarbit(p,Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868)==1 && getQuestStage(p, Quests.ENLIGHTENED_JOURNEY.questName) == 8)
            {
                openDialogue(p,AugusteFirstTalkAfterQuestDialogue())
            }
            else
            {
                openDialogue(p,AugusteDialogue())
            }
            return@on true
        }
    }
}
