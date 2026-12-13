package content.global.plugins.`object`

import core.api.addItem
import core.api.freeSlots
import core.api.replaceScenery
import core.game.node.scenery.SceneryBuilder
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items
import shared.consts.Scenery

class ObjectPickingOptionPlugin : InteractionListener {

    override fun defineListeners() {
        registerSceneryPickup(BANDIT_CAMP_QUARRY, "take-axe", Items.BRONZE_PICKAXE_1265)
        registerSceneryPickup(LUMBRIDGE_CHICKEN_FARM, "take-hatchet", Items.BRONZE_HATCHET_1351)
        registerSceneryPickup(VARROCK_UNKNOWN, "take-hatchet", Items.BRONZE_HATCHET_1351)
        registerSceneryPickup(RIMMINGTON_MINING_SITE, "take", Items.SPADE_952, remove = true)
    }

    private fun registerSceneryPickup(
        sceneryId: Int,
        option: String,
        itemId: Int,
        remove: Boolean = false,
        delay: Int = 500
    ) {
        on(sceneryId, IntType.SCENERY, option) { player, node ->
            if (!node.asScenery().isActive) return@on true
            if (freeSlots(player) == 0) {
                sendMessage(player, "Not enough inventory space.")
                return@on true
            }
            if (!addItem(player, itemId, 1)) return@on true
            if (remove) {
                SceneryBuilder.remove(node.asScenery(), delay)
            } else {
                replaceScenery(node.asScenery(), node.id + 1, delay)
            }
            return@on true
        }
    }

    companion object {
        const val BANDIT_CAMP_QUARRY = Scenery.ROCK_11097
        const val VARROCK_UNKNOWN = Scenery.LOGS_5581
        const val LUMBRIDGE_CHICKEN_FARM = Scenery.LOGS_36974
        const val RIMMINGTON_MINING_SITE = Scenery.SPADE_9662
    }
}