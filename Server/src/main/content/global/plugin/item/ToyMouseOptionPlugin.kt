package content.global.plugin.item

import content.global.plugin.npc.ToyMouseNPC
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import shared.consts.Items
import shared.consts.NPCs

class ToyMouseOptionPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles releasing the toy mouse.
         */

        on(Items.TOY_MOUSE_WOUND_7769, IntType.ITEM, "release") { player, node ->
            if (inventoryTransaction(player) { removeFromSlot(node.asItem()) }) {
                ToyMouseNPC.spawnToyMouse(player)
            }
            return@on true
        }

        /*
         * Handles winding the toy mouse.
         */

        on(Items.TOY_MOUSE_7767, IntType.ITEM, "wind") { player, node ->
            if (inventoryTransaction(player) { removeFromSlot(node.asItem()) }) {
                ToyMouseNPC.spawnToyMouse(player)
            }
            return@on true
        }

        /*
         * Handles picking up the toy mouse.
         */

        on(NPCs.POH_TOY_MOUSE_3597, IntType.NPC, "pick-up") { player, node ->
            val mouse = node as? ToyMouseNPC ?: return@on true
            if (!mouse.isActive || mouse.ownerUID != player.details.uid) {
                sendMessage(player, "You can't interact with someone else toy.")
                return@on true
            }

            if (freeSlots(player) == 0) {
                sendMessage(player, "You don't have enough space in your inventory.")
                return@on true
            }

            val failRoll = AgilityHandler.hasFailed(player, 1, 0.01)
            if (failRoll) {
                sendMessage(player, "You fail to catch the mouse!")
                mouse.clear()
                return@on true
            }

            if (!addItem(player, Items.TOY_MOUSE_WOUND_7769)) return@on true
            sendMessage(player, "You catch the mouse.")
            rewardXP(player, Skills.AGILITY, 3.0)
            mouse.clear()
            return@on true
        }
    }
}
