package content.region.kandarin.feldip_hills.gutanoth.plugin

import content.global.skill.summoning.SummoningPouch
import content.global.skill.summoning.SummoningScroll
import core.api.getItemName
import core.api.getStatLevel
import core.game.node.entity.skill.Skills
import core.api.sendInputDialogue
import core.api.sendMessage
import core.game.dialogue.InputType
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Utility object to handle swapping Summoning Pouches for Spirit Shards via Bogrog.
 * @author Ceikry
 */
object BogrogPouchUtils {
    private const val OP_VALUE = 0
    private const val OP_SWAP_1 = 1
    private const val OP_SWAP_5 = 2
    private const val OP_SWAP_10 = 3
    private const val OP_SWAP_X = 4
    private const val OP_SWAP_ALL = 5
    private const val EXAMINE = 6

    private const val SPIRIT_SHARD = Items.SPIRIT_SHARDS_12183

    fun handle(player: Player, optionIndex: Int, slot: Int): Boolean {
        val item = player.inventory.get(slot) ?: return false
        return when (optionIndex) {
            OP_VALUE -> sendValue(item.id, player)
            OP_SWAP_1 -> swap(player, 1, item.id)
            OP_SWAP_5 -> swap(player, 5, item.id)
            OP_SWAP_10 -> swap(player, 10, item.id)
            OP_SWAP_X -> true.also {
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    swap(player, value as Int, item.id)
                }
            }
            OP_SWAP_ALL -> swap(player, 0, item.id, swapAll = true)
            EXAMINE -> {
                item.definition?.let {
                    player.packetDispatch.sendMessage(it.examine)
                }
                false
            }
            else -> false
        }
    }

    /**
     * Swaps the given amount of summoning pouches for spirit shards.
     */
    private fun swap(player: Player, amount: Int, itemID: Int, swapAll: Boolean = false): Boolean {
        if (player.inCombat()) {
            sendMessage(player, "You can't swap while in combat.")
            return false
        }
        if (getStatLevel(player, Skills.SUMMONING) < 21 || (!swapAll && amount <= 0)) return false
        val value = getValue(itemID)
        if (value == 0.0) {
            sendMessage(player, "This item cannot be swapped here.")
            return false
        }

        val itemsInInventory = player.inventory.toArray().filter { it?.id == itemID }
        if (itemsInInventory.isEmpty()) {
            sendMessage(player, "You don't have any pouches to swap.")
            return false
        }

        var amt = if (swapAll) itemsInInventory.sumOf { it!!.amount } else minOf(amount, itemsInInventory.sumOf { it!!.amount })

        if (amt == 0) {
            sendMessage(player, "You don't have any pouches to swap.")
            return false
        }

        if (amt > 30_000) {
            sendMessage(player, "You can't swap more than 30,000 at a time.")
            amt = 30_000
        }

        val shardsReceived = floor(value * amt).toInt()
        if (shardsReceived <= 0) {
            sendMessage(player, "You need to swap more of this item to receive a shard.")
            return false
        }
        val inventory = player.inventory
        val existingShards = inventory.getAmount(Item(SPIRIT_SHARD))
        if (existingShards.toLong() + shardsReceived > Int.MAX_VALUE ||
            (existingShards == 0 && inventory.freeSlots() == 0 &&
                itemsInInventory.none { it!!.amount <= amt })
        ) {
            sendMessage(player, "You don't have enough room for the shards.")
            return false
        }
        if (!inventory.remove(Item(itemID, amt))) return false
        if (!inventory.add(Item(SPIRIT_SHARD, shardsReceived))) {
            inventory.add(Item(itemID, amt))
            return false
        }

        sendMessage(
            player,
            "You swapped $amt pouch${if (amt != 1) "es" else ""} and received $shardsReceived shard${if (shardsReceived != 1) "s" else ""}."
        )
        return true
    }

    /**
     * Show exchange values.
     */
    private fun sendValue(itemID: Int, player: Player): Boolean {
        val value = getValue(itemID)
        if (value == 0.0) {
            sendMessage(player, "This item cannot be swapped here.")
            return false
        }

        val count = floor(value).toInt()
        val amount = if (count == 1) "shard" else "shards"
        sendMessage(player, "You'll receive $count $amount for ${getItemName(itemID)}.")
        return true
    }

    /**
     * Calculates the shard value of a pouch item.
     */
    private fun getValue(itemID: Int): Double {
        var item = SummoningPouch.get(itemID)
        var isScroll = false
        if (item == null) item = SummoningPouch.get(Item(itemID).noteChange)
        if (item == null) {
            item = SummoningPouch.get(SummoningScroll.forItemId(itemID)?.pouch ?: -1).also { isScroll = true }
        }
        item ?: return 0.0
        val shards = item.items.firstOrNull { it.id == SPIRIT_SHARD } ?: return 0.0
        val shardQuantity = shards.amount * 0.7
        return if (isScroll) shardQuantity / 20.0 else ceil(shardQuantity)
    }
}