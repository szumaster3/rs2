package content.global.skill.crafting.broodoo

import content.global.skill.construction.items.NailType
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Topic
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Items
import kotlin.math.min

class BroodooShieldCraftingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles crafting broodo shields.
         */
        onUseWith(IntType.ITEM, Items.HAMMER_2347, *TRIBAL_ITEM_IDS.keys.toIntArray()) { player, _, with ->
            val maskId = with.id
            val shieldId =
                TRIBAL_ITEM_IDS[maskId]
                    ?: return@onUseWith false

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            if (getStatLevel(player, Skills.CRAFTING) < 35) {
                sendMessage(player, "You don't have the crafting level needed to do that.")
                return@onUseWith false
            }

            if (!inInventory(player, Items.SNAKESKIN_6289, 2)) {
                sendMessage(player, "You don't have enough snakeskins.")
                return@onUseWith false
            }

            val totalNails =
                NailType.values.sumOf {
                    player.inventory.getAmount(Item(it.itemId))
                }

            if (totalNails < 8) {
                sendMessage(player, "You don't have enough nails.")
                return@onUseWith true
            }

            val hasCheapNails =
                NailType.values.any {
                    it.ordinal <= NailType.STEEL.ordinal &&
                            player.inventory.getAmount(Item(it.itemId)) > 0
                }

            val hasExpensiveNails =
                NailType.values.any {
                    it.ordinal > NailType.STEEL.ordinal &&
                            player.inventory.getAmount(Item(it.itemId)) > 0
                }

            if (!hasCheapNails && hasExpensiveNails) {
                object : DialogueFile() {

                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {

                            0 -> {
                                sendDoubleItemDialogue(
                                    player,
                                    Items.BLACK_NAILS_4821,
                                    Items.RUNE_NAILS_4824,
                                    "Using these nails will consume higher value nails. Are you sure?"
                                )
                                stage++
                            }

                            1 -> showTopics(
                                Topic(
                                    "Yes, use the high-value nails.",
                                    2
                                ),
                                Topic(
                                    "No, I'll get cheaper nails.",
                                    END_DIALOGUE
                                )
                            )

                            2 -> {
                                end()
                                craftBroodoShield(
                                    player,
                                    maskId,
                                    shieldId
                                )
                            }
                        }
                    }
                }
                return@onUseWith true
            }

            craftBroodoShield(player, maskId, shieldId)

            return@onUseWith true
        }
    }

    private fun craftBroodoShield(player: Player, maskId: Int, shieldId: Int) {
        if (!inInventory(player, maskId)) {
            sendMessage(player, "You don't have the required mask.")
            return
        }

        if (!inInventory(player, Items.SNAKESKIN_6289, 2)) {
            sendMessage(player, "You don't have enough snakeskins.")
            return
        }

        val nailsAvailable =
            NailType.values.sumOf {
                player.inventory.getAmount(Item(it.itemId))
            }

        if (nailsAvailable < 8) {
            sendMessage(player, "You don't have enough nails.")
            return
        }

        if (!removeItem(player, maskId)) {
            return
        }

        if (!removeItem(player, Item(Items.SNAKESKIN_6289, 2))) {
            return
        }

        var remainingNails = 8

        for (type in NailType.values) {
            if (remainingNails <= 0) {
                break
            }

            val available = player.inventory.getAmount(
                Item(type.itemId)
            )

            if (available > 0) {
                val amount = min(available, remainingNails)

                removeItem(
                    player,
                    Item(type.itemId, amount)
                )

                remainingNails -= amount
            }
        }

        if (remainingNails > 0) {
            return
        }

        val animation = when (maskId) {
            Items.TRIBAL_MASK_6335 ->
                Animations.HUMAN_SHIELD_CRAFTING_POISON_2410

            Items.TRIBAL_MASK_6337 ->
                Animations.HUMAN_SHIELD_CRAFTING_DISEASE_2411

            Items.TRIBAL_MASK_6339 ->
                Animations.HUMAN_SHIELD_CRAFTING_COMBAT_2409

            else ->
                Animations.HUMAN_SHIELD_CRAFTING_POISON_2410
        }

        animate(player, animation)
        addItemOrDrop(player, shieldId, 1)
        rewardXP(player, Skills.CRAFTING, 100.0)
        delayClock(player, Clocks.SKILLING, 1)
    }

    private val TRIBAL_ITEM_IDS = mapOf(
        Items.TRIBAL_MASK_6335 to Items.BROODOO_SHIELD_10_6215,
        Items.TRIBAL_MASK_6337 to Items.BROODOO_SHIELD_10_6237,
        Items.TRIBAL_MASK_6339 to Items.BROODOO_SHIELD_10_6259
    )
}
