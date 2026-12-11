package content.global.skill.cooking

import content.global.skill.cooking.cookables.SpicyStew
import core.api.getDynLevel
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

/**
 * Handles seasoning cooked stew with coloured spices.
 */
class SpicyStewPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, SpicyStew.colours.flatMap { it.asList() }.toIntArray(), Items.STEW_2003, Items.SPICY_STEW_7479) { player, used, with ->
            val spice = used.asItem()
            val stew = with.asItem()
            val inventory = player.inventory
            if (inventory.get(spice.slot) !== spice || inventory.get(stew.slot) !== stew) return@onUseWith true
            if (getDynLevel(player, Skills.COOKING) < SpicyStew.LEVEL) {
                sendMessage(player, "You need a Cooking level of ${SpicyStew.LEVEL} to do this.")
                return@onUseWith true
            }
            val colour = SpicyStew.colours.indexOfFirst { spice.id in it }
            if (colour < 0) return@onUseWith true
            val doses = SpicyStew.colours[colour]
            val index = doses.indexOf(spice.id)
            val charge = SpicyStew.addDose(if (stew.id == Items.STEW_2003) 0 else stew.charge, colour)
            if (charge == null) {
                sendMessage(player, "You can't add any more of that spice to the stew.")
                return@onUseWith true
            }
            val nextSpice = doses.getOrNull(index + 1) ?: Items.EMPTY_SPICE_SHAKER_7496
            inventory.replace(Item(nextSpice), spice.slot)
            inventory.replace(Item(Items.SPICY_STEW_7479, 1, charge), stew.slot)
            sendMessage(player, "You add a dose of spice to the stew.")
            return@onUseWith true
        }
    }
}
