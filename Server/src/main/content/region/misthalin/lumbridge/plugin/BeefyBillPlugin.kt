package content.region.misthalin.lumbridge.plugin

import content.region.misthalin.lumbridge.diary.LumbridgeAchievementDiary
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class BeefyBillPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.NPC, intArrayOf(Items.RAW_BEEF_2132, Items.COWHIDE_1739, Items.POT_OF_FLOUR_1933), NPCs.BEEFY_BILL_246) { player, used, _ ->
            bankProduce(player, used.id)
            return@onUseWith true
        }
    }

    private fun bankProduce(player: Player, itemId: Int) {
        val amount = amountInInventory(player, itemId)
        if (amount <= 0) return
        val fee = if (inEquipment(player, Items.RING_OF_CHAROS_A_6465)) 0 else (amount + 9) / 10
        val deposited = amount - fee
        if (deposited <= 0) {
            sendMessage(player, "You need more than one item for Beefy Bill to bank after his commission.")
            return
        }
        val produce = Item(itemId, deposited)
        if (player.bank.getMaximumAdd(produce) < deposited) {
            sendMessage(player, "You don't have enough room in your bank.")
            return
        }
        if (!removeItem(player, Item(itemId, amount))) return
        if (!player.bank.add(produce)) {
            addItem(player, itemId, amount)
            return
        }
        sendMessage(player, "Beefy Bill banks $deposited of your ${getItemName(itemId).lowercase()} and takes $fee as commission.")
        finishDiaryTask(player, DiaryType.LUMBRIDGE, 2, LumbridgeAchievementDiary.Companion.MediumTasks.BEEFY_BILL_BANK_ITEMS)
    }
}
