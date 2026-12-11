package content.global.skill.cooking

import content.global.skill.cooking.cookables.Wine
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

class FermentingPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using a jug of water with grapes to create unfermented wine.
         */

        onUseWith(IntType.ITEM, Items.JUG_OF_WATER_1937, Items.GRAPES_1987) { player, used, with ->
            if (getStatLevel(player, Skills.COOKING) < Wine.LEVEL) {
                sendDialogue(player, "You need a Cooking level of ${Wine.LEVEL} to do this.")
                return@onUseWith true
            }
            val jugSlot = used.asItem().slot
            val grapesSlot = with.asItem().slot
            val inventory = player.inventory
            if (inventory.get(jugSlot)?.id != Items.JUG_OF_WATER_1937 ||
                inventory.get(grapesSlot)?.id != Items.GRAPES_1987) return@onUseWith true

            if (inventory.remove(Item(Items.GRAPES_1987), grapesSlot, true)) {
                inventory.replace(Item(Items.UNFERMENTED_WINE_1995), jugSlot)
                val timer = getTimer<WineFermentingTimer>(player) ?: WineFermentingTimer().also {
                    registerTimer(player, it)
                }
                timer.restartFermentation()
            }
            return@onUseWith true
        }
    }
}
