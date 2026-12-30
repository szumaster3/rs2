package content.global.skill.fletching

import core.api.*
import core.game.dialogue.SkillDialogueHandler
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

private const val BATCH_SIZE = 10

/**
 * Cuts gems and oyster pearls into tips and attaches them to matching bolts.
 * @author Ceikry
 */
class GemBoltFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in GemBoltRecipe.values()) {
            val sources = if (recipe == GemBoltRecipe.PEARL) {
                intArrayOf(recipe.gem, Items.OYSTER_PEARLS_413)
            } else {
                intArrayOf(recipe.gem)
            }
            onUseWith(IntType.ITEM, Items.CHISEL_1755, *sources) { player, _, source ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                sendSkillDialogue(player) {
                    amountTitle = "How many would you like to cut into bolt tips?"
                    withItems(recipe.tip)
                    create { _, amount ->
                        if (amount > 0) BoltTipTask(player, recipe, source.id, amount).start()
                    }
                    calculateMaxAmount { amountInInventory(player, source.id) }
                }
                return@onUseWith true
            }

            onUseWith(IntType.ITEM, recipe.base, recipe.tip) { player, _, _ ->
                if (clockReady(player, Clocks.SKILLING)) offer(player, recipe)
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: GemBoltRecipe) {
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(recipe.product)) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val count = minOf(amount.toLong() * BATCH_SIZE, recipe.availablePairs(player).toLong()).toInt()
                if (count > 0) GemBoltTask(player, recipe, count).start()
            }

            override fun getAll(index: Int): Int {
                val pairs = recipe.availablePairs(player)
                return pairs / BATCH_SIZE + if (pairs % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (recipe.availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private enum class GemBoltRecipe(
    val base: Int,
    val gem: Int,
    val tip: Int,
    val product: Int,
    val level: Int,
    val xp: Double,
    val animation: Int,
) {
    OPAL(Items.BRONZE_BOLTS_877, Items.OPAL_1609, Items.OPAL_BOLT_TIPS_45, Items.OPAL_BOLTS_879, 11, 1.6, Animations.HUMAN_OPALCUTTING_890),
    JADE(Items.BLURITE_BOLTS_9139, Items.JADE_1611, Items.JADE_BOLT_TIPS_9187, Items.JADE_BOLTS_9335, 26, 2.4, Animations.HUMAN_JADECUTTING_891),
    PEARL(Items.IRON_BOLTS_9140, Items.OYSTER_PEARL_411, Items.PEARL_BOLT_TIPS_46, Items.PEARL_BOLTS_880, 41, 3.2, Animations.XBOWS_FLETCHING_PEARL_4470),
    RED_TOPAZ(Items.STEEL_BOLTS_9141, Items.RED_TOPAZ_1613, Items.TOPAZ_BOLT_TIPS_9188, Items.TOPAZ_BOLTS_9336, 48, 3.9, Animations.HUMAN_REDTOPAZCUTTING_892),
    SAPPHIRE(Items.MITHRIL_BOLTS_9142, Items.SAPPHIRE_1607, Items.SAPPHIRE_BOLT_TIPS_9189, Items.SAPPHIRE_BOLTS_9337, 56, 4.7, Animations.HUMAN_SAPPHIRECUTTING_888),
    EMERALD(Items.MITHRIL_BOLTS_9142, Items.EMERALD_1605, Items.EMERALD_BOLT_TIPS_9190, Items.EMERALD_BOLTS_9338, 58, 5.5, Animations.HUMAN_EMERALDCUTTING_889),
    RUBY(Items.ADAMANT_BOLTS_9143, Items.RUBY_1603, Items.RUBY_BOLT_TIPS_9191, Items.RUBY_BOLTS_9339, 63, 6.3, Animations.HUMAN_RUBYCUTTING_887),
    DIAMOND(Items.ADAMANT_BOLTS_9143, Items.DIAMOND_1601, Items.DIAMOND_BOLT_TIPS_9192, Items.DIAMOND_BOLTS_9340, 65, 7.0, Animations.HUMAN_DIAMONDCUTTING_886),
    DRAGONSTONE(Items.RUNITE_BOLTS_9144, Items.DRAGONSTONE_1615, Items.DRAGON_BOLT_TIPS_9193, Items.DRAGON_BOLTS_9341, 71, 8.2, Animations.HUMAN_DRAGONSTONECUTTING_885),
    ONYX(Items.RUNITE_BOLTS_9144, Items.ONYX_6573, Items.ONYX_BOLT_TIPS_9194, Items.ONYX_BOLTS_9342, 73, 9.4, Animations.HUMAN_ONYXCUTTING_2717);

    fun availablePairs(player: Player): Int =
        minOf(amountInInventory(player, base), amountInInventory(player, tip))
}

private class BoltTipTask(
    player: Player,
    private val recipe: GemBoltRecipe,
    private val sourceId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 5,
    processDelay = 5,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    override fun canContinue(): Boolean {
        if (getDynLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }
        return inInventory(player, Items.CHISEL_1755) && inInventory(player, sourceId)
    }

    override fun playAnimation() {
        player.animate(Animation(recipe.animation))
    }

    override fun process(): Boolean {
        val count = when (sourceId) {
            Items.OYSTER_PEARL_411 -> 6
            Items.OYSTER_PEARLS_413, Items.ONYX_6573 -> 24
            else -> 12
        }
        val product = Item(recipe.tip, count)
        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(sourceId)) return@inventoryTransaction false
            addItem(product).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        playAudio(player, Sounds.CHISEL_2586)

        rewardXP(player, Skills.FLETCHING, recipe.xp)
        sendMessage(player, "You use your chisel to cut $count bolt tips.")
        remaining--
        return remaining == 0
    }
}

private class GemBoltTask(
    player: Player,
    private val recipe: GemBoltRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining
    private var batch = 0

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }
        batch = minOf(BATCH_SIZE, remaining, recipe.availablePairs(player))
        if (batch > 0) return true

        val missing = if (inInventory(player, recipe.base)) "bolt tips" else "bolts"
        sendMessage(player, if (remaining == initialAmount) "You need $missing to do this." else "You have run out of $missing.")
        return false
    }

    override fun process(): Boolean {
        val inputs = listOf(Item(recipe.base, batch), Item(recipe.tip, batch))
        val product = Item(recipe.product, batch)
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
        playAudio(player, Sounds.TIPPING_2925)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        sendMessage(player, if (batch == 1) "You attach the tip to the bolt." else "You fletch $batch bolts.")
        remaining -= batch
        return remaining == 0
    }
}
