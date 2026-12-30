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
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles chiselling regular and long kebbit spikes into batches of six bolts.
 * @see <a href="https://runescape.wiki/w/Kebbit_bolts/">Kebbit bolts reference</a>
 */
class KebbitBoltFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in KebbitBoltRecipe.values()) {
            onUseWith(IntType.ITEM, Items.CHISEL_1755, recipe.spike) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                sendSkillDialogue(player) {
                    withItems(recipe.product)
                    create { _, amount ->
                        if (amount > 0) KebbitBoltTask(player, recipe, amount).start()
                    }
                    calculateMaxAmount { amountInInventory(player, recipe.spike) }
                }
                return@onUseWith true
            }
        }
    }
}

private enum class KebbitBoltRecipe(val spike: Int, val product: Int, val level: Int, val xp: Double) {
    KEBBIT(Items.KEBBIT_SPIKE_10105, Items.KEBBIT_BOLTS_10158, 32, 5.8),
    LONG_KEBBIT(Items.LONG_KEBBIT_SPIKE_10107, Items.LONG_KEBBIT_BOLTS_10159, 42, 7.89),
}

private class KebbitBoltTask(
    player: Player,
    private val recipe: KebbitBoltRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    processDelay = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (getDynLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }
        if (!inInventory(player, Items.CHISEL_1755)) return false
        if (!inInventory(player, recipe.spike)) {
            sendMessage(player, if (remaining == initialAmount) "You need kebbit spikes to do this." else "You have run out of kebbit spikes.")
            return false
        }
        return true
    }

    override fun playAnimation() {
        player.animate(Animation(Animations.HUMAN_OGRE_FLETCHING_4433))
    }

    override fun process(): Boolean {
        val product = Item(recipe.product, 6)
        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(recipe.spike)) return@inventoryTransaction false
            addItem(product).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        playAudio(player, Sounds.CHISEL_2586)

        rewardXP(player, Skills.FLETCHING, recipe.xp)
        sendMessage(player, "You fletch the spike into 6 ${getItemName(recipe.product).lowercase()}.")
        remaining--
        return remaining == 0
    }
}
