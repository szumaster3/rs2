package content.region.wilderness.plugin.rogue_castle

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs
import kotlin.math.min

class RogueJewelleryDialogue(
    private val itemId: Int,
    private val itemName: String,
    private val price: Int
) : DialogueFile() {

    private var offeredAmount = 0

    override fun handle(componentID: Int, buttonID: Int) {
        val player = player ?: return
        when (stage) {
            0 -> {
                if (price <= 0) {
                    end()
                    return
                }
                offeredAmount = min(amountInInventory(player, itemId), min(LIMIT_OF_SELLING_ITEMS, Int.MAX_VALUE / price))
                val total = offeredAmount * price
                sendNPCDialogueLines(
                    player,
                    NPCs.SUM2_ROGUE_PRISONER_8122,
                    Chathead.HAPPY,
                    false,
                    "That's a nice ${itemName.lowercase()} you've got there. I'll give you",
                    "$total for $offeredAmount. Do we have a deal?"
                )
                stage = 1
            }

            1 -> {
                options("Yes, we do.", "No, we do not.")
                stage = 2
            }

            2 -> when (buttonID) {
                1 -> {
                    val invAmount = amountInInventory(player, itemId)
                    if (offeredAmount <= 0 || invAmount < offeredAmount) {
                        end()
                        sendMessage(player, "You don't have enough ${itemName.lowercase()} to sell.")
                        return
                    }

                    val limitAmount = offeredAmount
                    val profit = limitAmount * price
                    val removed = removeItem(player, Item(itemId, limitAmount))
                    if (!removed) {
                        sendNPCDialogue(
                            player,
                            NPCs.SUM2_ROGUE_PRISONER_8122,
                            "Sorry, I can't seem to take those from you. Make sure it's unenchanted gold jewellery."
                        )
                        return
                    }
                    addItemOrDrop(player, Items.COINS_995, profit)
                    sendNPCDialogueLines(
                        player,
                        NPCs.SUM2_ROGUE_PRISONER_8122,
                        Chathead.FRIENDLY,
                        false,
                        "It was a pleasure doing business with you. Come back if",
                        "you have more jewellery to sell."
                    )
                    if (invAmount > limitAmount) {
                        sendNPCDialogue(
                            player,
                            NPCs.SUM2_ROGUE_PRISONER_8122,
                            "Whoa, that's quite a bit of jewellery! Selling only $limitAmount at a time."
                        )
                    }
                    end()
                }

                2 -> end()
            }
        }
    }

    companion object {
        private const val LIMIT_OF_SELLING_ITEMS = 10_000
    }
}
