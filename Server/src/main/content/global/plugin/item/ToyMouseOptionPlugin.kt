package content.global.plugin.item

import content.global.plugin.npc.ToyMouseNPC
import content.global.skill.gather.SkillUtils
import core.api.*
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.NPCs
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class ToyMouseOptionPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles releasing the toy mouse.
         */

        on(Items.TOY_MOUSE_WOUND_7769, IntType.ITEM, "release") { player, node ->
            if (inventoryTransaction(player) { removeFromSlot(node.asItem()) }) {
                ToyMouseNPC.spawnToyMouse(player)
                rewardXP(player, Skills.AGILITY, 3.0)
            }
            return@on true
        }

        /*
         * Handles winding the toy mouse.
         */

        on(Items.TOY_MOUSE_7767, IntType.ITEM, "wind") { player, node ->
            if (inventoryTransaction(player) { replaceItem(node.asItem(), Item(Items.TOY_MOUSE_WOUND_7769)) }) {
                sendMessage(player, "You wind up the mouse.")
                rewardXP(player, Skills.AGILITY, 3.0)
            }
            return@on true
        }

        on(NPCs.POH_TOY_MOUSE_3597, IntType.NPC, "pick-up") { player, node ->
            val mouse = node as? ToyMouseNPC ?: return@on true
            when {
                !mouse.isActive || mouse.ownerUID != player.details.uid ->
                    sendMessage(player, "You can't interact with someone else's toy.")
                freeSlots(player) == 0 -> sendMessage(player, "You don't have enough space in your inventory.")
                SkillUtils.checkAgilitySuccess(player, 1, 0.01) -> {
                    sendMessage(player, "You fail to catch the mouse!")
                    mouse.clear()
                }
                addItem(player, Items.TOY_MOUSE_WOUND_7769) -> {
                    mouse.clear()
                    sendMessage(player, "You catch the mouse.")
                    rewardXP(player, Skills.AGILITY, 3.0)
                }
            }
            true
        }
    }
}
