package content.global.skill.crafting

import content.global.skill.construction.item.NailType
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

/**
 * Handles making Broodoo shields from tribal masks, snakeskins and nails.
 */
class BroodooShieldCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in BroodooShieldRecipe.values()) {
            onUseWith(IntType.ITEM, Items.HAMMER_2347, recipe.maskId) { player, _, _ ->
                craft(player, recipe)
                return@onUseWith true
            }
        }
    }

    private fun craft(player: Player, recipe: BroodooShieldRecipe, confirmed: Boolean = false) {
        if (!clockReady(player, Clocks.SKILLING) || !inInventory(player, Items.HAMMER_2347)) return
        if (!hasLevelDyn(player, Skills.CRAFTING, 35)) {
            sendMessage(player, "You don't have the crafting level needed to do that.")
            return
        }
        if (!inInventory(player, recipe.maskId)) {
            sendMessage(player, "You don't have the required mask.")
            return
        }
        if (!inInventory(player, Items.SNAKESKIN_6289, 2)) {
            sendMessage(player, "You don't have enough snakeskins.")
            return
        }

        val nails = mutableListOf<Item>()
        var remaining = 8
        var usesValuableNails = false
        for (type in NailType.values) {
            val count = minOf(remaining, amountInInventory(player, type.itemId))
            if (count == 0) continue
            nails.add(Item(type.itemId, count))
            if (type > NailType.STEEL) usesValuableNails = true
            remaining -= count
            if (remaining == 0) break
        }
        if (remaining > 0) {
            sendMessage(player, "You don't have enough nails.")
            return
        }
        if (usesValuableNails && !confirmed) {
            confirmNails(player, recipe)
            return
        }
        val success = inventoryTransaction(player) {
            removeItem(recipe.maskId)
            removeItem(Items.SNAKESKIN_6289, 2)
            for (nail in nails) removeItem(nail)
            addItem(recipe.productId)
        }
        if (!success) return

        animate(player, recipe.animation)
        rewardXP(player, Skills.CRAFTING, 100.0)
        delayClock(player, Clocks.SKILLING, 1)
    }

    private fun confirmNails(crafter: Player, recipe: BroodooShieldRecipe) {
        openDialogue(crafter, object : DialogueFile() {
            override fun handle(componentID: Int, buttonID: Int) {
                when (stage) {
                    0 -> {
                        sendDoubleItemDialogue(
                            crafter, Items.BLACK_NAILS_4821, Items.RUNE_NAILS_4824,
                            "Using these nails will consume higher value nails. Are you sure?"
                        )
                        stage++
                    }
                    1 -> showTopics(
                        Topic("Yes, use the high-value nails.", 2),
                        Topic("No, I'll get cheaper nails.", END_DIALOGUE)
                    )
                    2 -> {
                        end()
                        craft(crafter, recipe, confirmed = true)
                    }
                }
            }
        })
    }
}

private enum class BroodooShieldRecipe(val maskId: Int, val productId: Int, val animation: Int) {
    POISON(Items.TRIBAL_MASK_6335, Items.BROODOO_SHIELD_10_6215, Animations.HUMAN_SHIELD_CRAFTING_POISON_2410),
    DISEASE(Items.TRIBAL_MASK_6337, Items.BROODOO_SHIELD_10_6237, Animations.HUMAN_SHIELD_CRAFTING_DISEASE_2411),
    COMBAT(Items.TRIBAL_MASK_6339, Items.BROODOO_SHIELD_10_6259, Animations.HUMAN_SHIELD_CRAFTING_COMBAT_2409),
}
