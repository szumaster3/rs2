package content.minigame.shades_of_mortton

import core.api.rewardXP
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

/**
 * Prepares pyre logs using sacred oil.
 */
class PyreLogPlugin : InteractionListener {
    private val oils = intArrayOf(
        Items.SACRED_OIL_1_3436, Items.SACRED_OIL_2_3434,
        Items.SACRED_OIL_3_3432, Items.SACRED_OIL_4_3430
    )
    private val recipes = LogType.values().associateBy { it.logId }

    override fun defineListeners() {
        onUseWith(IntType.ITEM, oils, *recipes.keys.toIntArray()) { player, used, with ->
            val oil = used as? Item ?: return@onUseWith false
            val logs = with as? Item ?: return@onUseWith false
            val recipe = recipes[logs.id] ?: return@onUseWith false
            val doses = oils.indexOf(oil.id) + 1
            if (doses < recipe.doses) {
                sendMessage(player, "Making ${Item(recipe.pyreLogId).name} requires ${recipe.doses} doses of sacred oil.")
                return@onUseWith true
            }
            val inventory = player.inventory
            val currentOil = inventory.get(oil.slot) ?: return@onUseWith false
            val currentLog = inventory.get(logs.slot) ?: return@onUseWith false
            if (oil.slot == logs.slot || currentOil.id != oil.id || currentLog.id != logs.id ||
                currentOil.amount != 1 || currentLog.amount != 1) return@onUseWith false

            val remaining = doses - recipe.doses
            val emptyVial = if (remaining == 0) Items.VIAL_229 else oils[remaining - 1]
            val result = Item(recipe.pyreLogId)
            inventory.replace(Item(emptyVial), oil.slot, false)
            inventory.replace(result, logs.slot)
            rewardXP(player, Skills.FIREMAKING, recipe.preparationExperience)
            sendMessage(player, "You use the ${oil.name} on the ${logs.name} and get ${result.name}.")
            return@onUseWith true
        }
    }
}
