package content.global.plugins.inter.with_item

import content.data.Quests

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

class EnchantedWaterTiaraPlugin : InteractionListener {
    private val tiaraIDs = intArrayOf(Items.WATER_TIARA_5531, Items.ENCHANTED_WATER_TIARA_11969)

    companion object {
        // Legacy charges (1000 per drink) are even, including after a 16-bit wrap.
        private fun encode(drinks: Int): Int = drinks * 2 + 1

        fun drinks(tiara: Item): Int {
            val charge = getCharge(tiara)
            if (charge % 2 == 1) return (charge / 2).coerceAtMost(500)
            if ((charge + 65536) % 1000 == 0) return (charge + 65536) / 1000
            return charge / 1000
        }
    }

    override fun defineListeners() {

        /*
         * Handles charging the Enchanted water tiara.
         */

        onUseWith(IntType.ITEM, Items.WATER_RUNE_555, *tiaraIDs) { player, used, with ->
            val tiara = with.asItem()
            val runes = used.asItem()
            if (!isInInventorySlot(player, tiara) || !isInInventorySlot(player, runes)) return@onUseWith true
            val enchanting = tiara.id == Items.WATER_TIARA_5531
            if (enchanting && !player.isAdmin) {
                if (getStatLevel(player, Skills.RUNECRAFTING) < 50 || getStatLevel(player, Skills.MAGIC) < 50) {
                    sendMessage(player, "You need level 50 in both Runecrafting and Magic to enchant this tiara.")
                    return@onUseWith true
                }

                if (!hasRequirement(player, Quests.DEALING_WITH_SCABARAS.questName, false)) {
                    sendMessage(player, "You need to complete the quest 'Dealing with Scabaras' to enchant this tiara.")
                    return@onUseWith true
                }
            }

            val current = if (enchanting) 0 else drinks(tiara)
            if (current >= 500) {
                sendMessage(player, "The Enchanted Water Tiara is already fully charged.")
                return@onUseWith true
            }
            val added = minOf(runes.amount / 3, 500 - current)
            if (added <= 0) {
                sendMessage(player, "You need at least 3 Water Runes to charge the tiara.")
                return@onUseWith true
            }
            val cost = added * 3
            if (!removeItemFromSlot(player, runes, cost)) return@onUseWith true
            if (enchanting) {
                replaceSlot(player, tiara.slot, Item(Items.ENCHANTED_WATER_TIARA_11969, 1, encode(added)))
                sendDialogue(player, "You transform the Water Tiara into an Enchanted Water Tiara with $added charges.")
            } else {
                setCharge(tiara, encode(current + added))
                sendDialogue(player, "You add $cost Water Runes to the Enchanted Water Tiara.")
            }
            return@onUseWith true
        }

        /*
         * Handles destroying the Enchanted water tiara.
         */

        on(Items.ENCHANTED_WATER_TIARA_11969, IntType.ITEM, "destroy") { player, node ->
            val item = node as Item
            val slot = item.slot
            val charges = drinks(item)

            if (charges > 0) {
                sendDestroyItemDialogue(player, Items.ENCHANTED_WATER_TIARA_11969, "The Enchanted Water Tiara has been destroyed and turned back into a Water Tiara. You recover ${charges * 3} Water Runes.",)
                addDialogueAction(player) { player, button ->
                    if (button == 3) {
                        closeDialogue(player)
                        if (!isInInventorySlot(player, item, slot) || drinks(item) != charges) return@addDialogueAction
                        val refund = Item(Items.WATER_RUNE_555, charges * 3)
                        if (amountInInventory(player, refund.id) > Int.MAX_VALUE - refund.amount) {
                            sendMessage(player, "You can't hold that many Water Runes.")
                            return@addDialogueAction
                        }
                        replaceSlot(player, slot, Item(Items.WATER_TIARA_5531))
                        addItemOrDrop(player, refund.id, refund.amount)
                    }
                }
            } else {
                sendMessage(player, "The Enchanted Water Tiara is empty and cannot be destroyed.")
            }
            return@on true
        }

        /*
         * Handles checking the charges of Enchanted water tiara.
         */

        on(Items.ENCHANTED_WATER_TIARA_11969, IntType.ITEM, "check-charges") { player, node ->
            val charges = drinks(node as Item)
            sendMessage(player, "The Enchanted Water Tiara has $charges drinkable charges remaining.")
            return@on true
        }

        onUseWith(IntType.ITEM, Items.CUP_OF_WATER_4458, Items.ENCHANTED_WATER_TIARA_11969) { player, used, with ->
            val tiara = with.asItem()

            val charges = drinks(tiara)
            if (charges >= 500) {
                sendMessage(player, "The enchanted water tiara is already full.")
                return@onUseWith true
            }

            if (isInInventorySlot(player, used.asItem()) && isInInventorySlot(player, tiara)) {
                setCharge(tiara, encode(charges + 1))
                replaceSlot(player, used.asItem().slot, Item(Items.EMPTY_CUP_1980))
                sendMessage(player, "You add water to the enchanted water tiara.")
            }

            return@onUseWith true
        }
    }
}
