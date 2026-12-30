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
import shared.consts.Items
import shared.consts.Sounds

private const val BATCH_SIZE = 6
internal val brutalArrowIds = BrutalArrowRecipe.values().map { it.productId }.toSet()

/**
 * Handles attaching nails to flighted ogre arrows.
 *
 * @see <a href="https://runescape.wiki/w/Brutal_arrows?action=edit&oldid=1650429">Brutal arrows reference</a>
 */
class BrutalArrowFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in BrutalArrowRecipe.values()) {
            onUseWith(IntType.ITEM, FLIGHTED_OGRE_ARROW, recipe.nailId) { player, _, _ ->
                if (clockReady(player, Clocks.SKILLING)) {
                    offer(player, recipe)
                }
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: BrutalArrowRecipe) {
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(recipe.productId)) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val requested = amount.toLong() * BATCH_SIZE
                val count = minOf(requested, recipe.availablePairs(player).toLong()).toInt()
                if (count > 0) BrutalArrowTask(player, recipe, count).start()
            }

            override fun getAll(index: Int): Int {
                val pairs = recipe.availablePairs(player)
                return pairs / BATCH_SIZE + if (pairs % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (recipe.availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private enum class BrutalArrowRecipe(val nailId: Int, val productId: Int, val level: Int, val xp: Double) {
    BRONZE(Items.BRONZE_NAILS_4819, Items.BRONZE_BRUTAL_4773, 7, 1.4),
    IRON(Items.IRON_NAILS_4820, Items.IRON_BRUTAL_4778, 18, 2.6),
    STEEL(Items.STEEL_NAILS_1539, Items.STEEL_BRUTAL_4783, 33, 5.1),
    BLACK(Items.BLACK_NAILS_4821, Items.BLACK_BRUTAL_4788, 38, 6.4),
    MITHRIL(Items.MITHRIL_NAILS_4822, Items.MITHRIL_BRUTAL_4793, 49, 7.5),
    ADAMANT(Items.ADAMANTITE_NAILS_4823, Items.ADAMANT_BRUTAL_4798, 62, 10.1),
    RUNE(Items.RUNE_NAILS_4824, Items.RUNE_BRUTAL_4803, 77, 12.5);

    fun availablePairs(player: Player): Int = minOf(
        amountInInventory(player, FLIGHTED_OGRE_ARROW),
        amountInInventory(player, nailId),
    )
}

private class BrutalArrowTask(
    player: Player,
    private val recipe: BrutalArrowRecipe,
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
        if (getDynLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} to do this.") // Confirm
            return false
        }
        if (!inInventory(player, Items.HAMMER_2347)) {
            sendMessage(player, "You need a hammer to attach nails to these arrows.")
            return false
        }

        batch = minOf(BATCH_SIZE, remaining, recipe.availablePairs(player))
        if (batch > 0) return true

        val missing = if (amountInInventory(player, FLIGHTED_OGRE_ARROW) == 0) {
            "flighted ogre arrows"
        } else {
            getItemName(recipe.nailId).lowercase()
        }
        sendMessage(player, if (remaining == initialAmount) "You need $missing to do this." else "You have run out of $missing.")
        return false
    }

    override fun process(): Boolean {
        val product = Item(recipe.productId, batch)
        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(FLIGHTED_OGRE_ARROW, batch)) return@inventoryTransaction false
            if (!removeItem(recipe.nailId, batch)) return@inventoryTransaction false
            addItem(product).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        playAudio(player, Sounds.HAMMERING_1770)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        val message = if (batch == 1) {
            "You attach the ${getItemName(recipe.nailId).lowercase()} to the flighted ogre arrow."
        } else {
            "You fletch $batch brutal arrows."
        }
        sendMessage(player, message)

        remaining -= batch
        return remaining == 0
    }
}
