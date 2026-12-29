package content.global.skill.fletching

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles attaching a grapple tip to a mithril bolt and tying a rope to the unfinished grapple.
 */
class GrappleFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in GrappleRecipe.values()) {
            onUseWith(IntType.ITEM, recipe.base, recipe.attachment) { player, _, _ ->
                if (clockReady(player, Clocks.SKILLING)) GrappleTask(player, recipe).start()
                return@onUseWith true
            }
        }
    }
}

private enum class GrappleRecipe(
    val base: Int,
    val attachment: Int,
    val product: Int,
    val xp: Double,
    val message: String,
) {
    TIP(Items.MITHRIL_BOLTS_9142, Items.MITH_GRAPPLE_TIP_9416, Items.MITH_GRAPPLE_9418, 59.0,
        "You attach the grapple tip to the bolt."),
    ROPE(Items.MITH_GRAPPLE_9418, Items.ROPE_954, Items.MITH_GRAPPLE_9419, 0.0,
        "You tie the rope to the grapple."),
}

private class GrappleTask(
    player: Player,
    private val recipe: GrappleRecipe,
) : SkillingTask<Item>(
    player,
    cycleTicks = 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.FLETCHING) < 59) {
            sendDialogue(player, "You need a Fletching level of 59 or above to do that.")
            return false
        }
        if (!inInventory(player, recipe.base) || !inInventory(player, recipe.attachment)) {
            sendMessage(player, "You don't have the required items.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        val inputs = listOf(Item(recipe.base), Item(recipe.attachment))
        val product = Item(recipe.product)
        var noSpace = false
        val success = inventoryTransaction(player) {
            for (input in inputs) {
                if (!removeItem(input)) return@inventoryTransaction false
            }
            addItem(product).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        playAudio(player, if (recipe == GrappleRecipe.ROPE) Sounds.CF_TIEROPE_1439 else Sounds.TIPPING_2925)

        if (recipe.xp > 0) rewardXP(player, Skills.FLETCHING, recipe.xp)
        sendMessage(player, recipe.message)
        return true
    }
}
