package content.region.asgarnia.taverley.quest.wolf_whistle.plugin

import content.data.Quests

import content.data.GameAttributes
import content.region.asgarnia.taverley.quest.wolf_whistle.dialogue.StikkletrixDialogue
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Animations
import shared.consts.Scenery

class WolfWhistlePlugin : InteractionListener {

    override fun defineListeners() {
        on(Scenery.DEAD_BODY_28586, IntType.SCENERY, "search") { player, _ ->
            if (!getAttribute(player, GameAttributes.WOLF_WHISTLE_STIKKLEBRIX, false) && !isQuestComplete(player, Quests.WOLF_WHISTLE.questName)) {
                openDialogue(player, StikkletrixDialogue())
            } else {
                animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                sendDialogue(player, "You rifle the pockets of the dead druid and find nothing.")
            }
            return@on true
        }
    }
}
