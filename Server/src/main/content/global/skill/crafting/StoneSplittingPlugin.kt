package content.global.skill.crafting

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.RandomUtils
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles splitting granite, cutting limestone bricks and carving stone pillars.
 */
class StoneSplittingPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.STONE_SLAB_13245, Items.CHISEL_1755) { player, _, _ ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            if (getDynLevel(player, Skills.CRAFTING) < 20) return@onUseWith true
            if (!inInventory(player, Items.HAMMER_2347)) return@onUseWith true

            runTask(player, 2) {
                if (!clockReady(player, Clocks.SKILLING)) return@runTask
                if (!allInInventory(player, Items.HAMMER_2347, Items.CHISEL_1755)) return@runTask
                val success = inventoryTransaction(player) {
                    removeItem(Items.STONE_SLAB_13245)
                    addItem(Items.PILLAR_13246)
                }
                if (!success) return@runTask

                delayClock(player, Clocks.SKILLING, 2)
                playAudio(player, Sounds.HAMMER_STONE_2100)
                animate(player, Animations.MOTWL_PLAYER_CLEARING_WALL_11041)
                rewardXP(player, Skills.CRAFTING, 20.0)
                sendMessage(player, "You craft the stone into a pillar.")
            }
            return@onUseWith true
        }

        for (recipe in StoneRecipe.values()) {
            onUseWith(IntType.ITEM, Items.CHISEL_1755, recipe.materialId) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (recipe == StoneRecipe.LIMESTONE) {
                    if (getDynLevel(player, Skills.CRAFTING) < 12) return@onUseWith true
                    offerAmount(player, recipe)
                    return@onUseWith true
                }

                sendOptions(player, "What would you like to do?", "Split the block into smaller pieces.", "Nothing.")
                addDialogueAction(player) { _, button ->
                    if (button == 2) offerAmount(player, recipe) else closeDialogue(player)
                }
                return@onUseWith true
            }
        }
    }

    private fun offerAmount(player: Player, recipe: StoneRecipe) {
        sendSkillDialogue(player) {
            withItems(recipe.productId)
            create { _, amount ->
                if (amount > 0) StoneTask(player, recipe, amount).start()
            }
            calculateMaxAmount { amountInInventory(player, recipe.materialId) }
        }
    }
}

private enum class StoneRecipe(val materialId: Int, val productId: Int) {
    GRANITE_5KG(Items.GRANITE_5KG_6983, Items.GRANITE_2KG_6981),
    GRANITE_2KG(Items.GRANITE_2KG_6981, Items.GRANITE_500G_6979),
    LIMESTONE(Items.LIMESTONE_3211, Items.LIMESTONE_BRICK_3420),
}

private class StoneTask(
    player: Player,
    private val recipe: StoneRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(player, cycleTicks = 2, strength = QueueStrength.WEAK, waitForSkillingClock = false) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!inInventory(player, Items.CHISEL_1755)) return false
        if (!inInventory(player, recipe.materialId)) {
            val material = if (recipe == StoneRecipe.LIMESTONE) "limestone" else "granite"
            sendMessage(player, if (remaining == initialAmount) "You need $material to do this." else "You have run out of $material.")
            return false
        }
        // Four pieces replace one block, reusing its slot.
        if (recipe != StoneRecipe.LIMESTONE && freeSlots(player) < 3) {
            sendDialogue(player, "You'll need 3 empty inventory spaces to continue.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        when (recipe) {
            StoneRecipe.LIMESTONE -> {
                val chance = 0.75 + getStatLevel(player, Skills.CRAFTING) * (0.25 / 40)
                val success = RandomUtils.randomDouble() <= chance
                val output = if (success) recipe.productId else Items.ROCK_968
                val crafted = inventoryTransaction(player) {
                    removeItem(recipe.materialId)
                    addItem(output)
                }
                if (!crafted) return true

                animate(player, Animations.XBOWS_FLETCHING_PEARL_4470)
                playAudio(player, Sounds.SPLIT_ROCK_1708)
                rewardXP(player, Skills.CRAFTING, if (success) 6.0 else 1.5)
                val action = if (success) "successfully craft" else "fail to craft"
                sendMessage(player, "You $action ${getItemName(recipe.productId)}.")
            }
            StoneRecipe.GRANITE_5KG, StoneRecipe.GRANITE_2KG -> {
                val large = recipe == StoneRecipe.GRANITE_5KG
                val success = inventoryTransaction(player) {
                    removeItem(recipe.materialId)
                    if (large) addItem(Items.GRANITE_2KG_6981, 2)
                    addItem(Items.GRANITE_500G_6979, if (large) 2 else 4)
                }
                if (!success) return true

                animate(player, Animations.ENAKHRA_CHISEL_CUT_STONE_11146)
                playAudio(player, Sounds.CHISEL_2586)
            }
        }
        return --remaining == 0
    }
}
