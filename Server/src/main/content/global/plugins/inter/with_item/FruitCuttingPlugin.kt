package content.global.plugins.inter.with_item

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items

class FruitCuttingPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles cutting fruits.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, *fruitsIDs) { player, _, with ->
            if (with.id == Items.BANANA_1963) {
                cutFruit(player, with.id, Item(Items.SLICED_BANANA_3162), Animations.HUMAN_FLETCHING_HUNTINGBOLTS_5244, "You slice the banana.")
                return@onUseWith true
            }
            val fruitName = getItemName(with.id).lowercase()
            val sliceID = if (with.id == Items.TENTI_PINEAPPLE_1851) Items.PINEAPPLE_RING_2118 else with.id + 4
            val chunkID = if (with.id == Items.TENTI_PINEAPPLE_1851) Items.PINEAPPLE_CHUNKS_2116 else with.id + 2

            if (player.dialogueInterpreter.dialogue != null) closeDialogue(player)
            openChatbox(player, Components.SELECT_AN_OPTION_140)
            sendString(player, "Would you like to...", Components.SELECT_AN_OPTION_140, 4)
            sendItemOnInterface(player, Components.SELECT_AN_OPTION_140, 6, chunkID, 1)
            sendItemOnInterface(player, Components.SELECT_AN_OPTION_140, 5, sliceID, 1)
            sendString(player, "Slice the $fruitName", Components.SELECT_AN_OPTION_140, 2)
            sendString(player, "Dice the $fruitName", Components.SELECT_AN_OPTION_140, 3)

            addDialogueAction(player) { _, button ->
                if (button !in 2..3) return@addDialogueAction
                val productID = if (button == 2) sliceID else chunkID
                val productAmount = if (button == 2 && with.id in intArrayOf(Items.PINEAPPLE_2114, Items.TENTI_PINEAPPLE_1851)) 4 else 1
                val productName = if (button == 2) "slices" else "chunks"
                val product = Item(productID, productAmount)
                cutFruit(player, with.id, product, Animations.HUMAN_FLETCHING_HUNTINGBOLTS_5244, "You cut the $fruitName into $productName.")
            }
            return@onUseWith true
        }

        /*
         * Handles cutting the watermelon.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, Items.WATERMELON_5982) { player, _, with ->
            val productID = Item(Items.WATERMELON_SLICE_5984, 3)
            if (!inInventory(player, Items.WATERMELON_5982)) return@onUseWith true
            cutFruit(player, with.id, productID, Animations.FARMING_SLICE_WATERMELON_2269, "You slice the watermelon into three slices.")
            return@onUseWith true
        }

        /*
         * Handles cutting the red banana.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, Items.RED_BANANA_7572) { player, _, with ->
            val productID = Item(Items.SLICED_RED_BANANA_7574, 1)
            if (!inInventory(player, Items.RED_BANANA_7572)) return@onUseWith true
            cutFruit(player, with.id, productID, Animations.CLAN_FLAGSTAFF_DOWN_3495, "You cut the red banana into slices.")
            return@onUseWith true
        }
    }

    private fun cutFruit(player: Player, fruit: Int, product: Item, animation: Int, message: String) {
        sendSkillDialogue(player) {
            withItems(product.id)
            create { _, amount ->
                var remaining = amount.coerceAtMost(amountInInventory(player, fruit))
                queueScript(player, 1, QueueStrength.WEAK) {
                    if (remaining <= 0 || !inInventory(player, Items.KNIFE_946)) return@queueScript stopExecuting(player)
                    if (freeSlots(player) < product.amount - 1) {
                        sendMessage(player, "You don't have enough inventory space to do this.")
                        return@queueScript stopExecuting(player)
                    }
                    if (!removeItem(player, fruit)) return@queueScript stopExecuting(player)
                    player.animate(Animation(animation))
                    addItem(player, product.id, product.amount)
                    sendMessage(player, message)
                    if (--remaining > 0) delayScript(player, 1) else stopExecuting(player)
                }
            }
            calculateMaxAmount { amountInInventory(player, fruit) }
        }
    }

    companion object {
        private val fruitsIDs = intArrayOf(
            Items.PINEAPPLE_2114,
            Items.TENTI_PINEAPPLE_1851,
            Items.BANANA_1963,
            Items.LEMON_2102,
            Items.LIME_2120,
            Items.ORANGE_2108
        )
    }
}
