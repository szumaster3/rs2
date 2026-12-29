package content.region.asgarnia.falador.diary.plugin

import core.api.inventoryTransaction
import content.region.asgarnia.falador.diary.FaladorAchievementDiary
import core.api.finishDiaryTask
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.diary.DiaryType
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Byte (original HairdresserCheeseListener)
 */
class HairdresserCheesePlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using cheese on treadmill. (Falador diaries)
         */

        onUseWith(IntType.SCENERY, Items.CHEESE_1985, Scenery.TREADMILL_11677) { player, used, _ ->
            val cheese = used.asItem()
            if (inventoryTransaction(player) { removeFromSlot(cheese) }) {
                sendMessage(player, "You throw the cheese to Ridgeley, for which he appears grateful.")
                finishDiaryTask(player, DiaryType.FALADOR, 0, FaladorAchievementDiary.Companion.EasyTasks.FEED_RIDGELEY_AT_HAIRDRESSERS)
            }
            return@onUseWith true
        }
    }
}
