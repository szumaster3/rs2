package content.region.desert.quest.rescue.plugin

import content.data.Quests
import core.api.getAttribute
import core.api.getQuestStage
import core.api.getWorldTicks
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.replaceSlot
import core.api.sendDialogue
import core.api.sendMessage
import core.api.setAttribute
import core.api.setQuestStage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class PrinceAliRescueListener: InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.YELLOW_DYE_1765, Items.WIG_2421) { player, used, with ->
            val itemUsed = used.asItem()
            val wig = with.asItem()
            val itemSlot = wig.slot
            if (!isInInventorySlot(player, wig, itemSlot)) return@onUseWith true

            if (removeItemFromSlot(player, itemUsed)) {
                replaceSlot(player, itemSlot, Item(Items.WIG_2419))
                sendMessage(player, "You dye the wig blonde.")
            }
            return@onUseWith true
        }

        /*
         * Handles using rope on Lady Keli.
         */

        onUseWith(IntType.NPC, Items.ROPE_954, NPCs.LADY_KELI_919) { player, used, target ->
            if (!isInInventorySlot(player, used.asItem()) || target.asNpc().isHidden(player)) return@onUseWith true
            if (getQuestStage(player, Quests.PRINCE_ALI_RESCUE.questName) in 40..50 && getAttribute(player, "guard-drunk", false)
            ) {
                if (removeItemFromSlot(player, used.asItem())) {
                    sendDialogue(player, "You overpower Keli, tie her up, and put her in a cupboard.")
                    setQuestStage(player, Quests.PRINCE_ALI_RESCUE.questName, 50)
                    setAttribute(player, "keli-gone", getWorldTicks() + 350)
                }
            } else {
                if (getQuestStage(player, Quests.PRINCE_ALI_RESCUE.questName) == 40) {
                    sendMessage(player, "You need to do something about the guard first.")
                }
            }
            return@onUseWith true
        }
    }
}
