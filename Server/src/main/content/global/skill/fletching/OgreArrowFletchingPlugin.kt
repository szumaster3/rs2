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
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Sounds

internal const val FLIGHTED_OGRE_ARROW = Items.FLIGHTED_OGRE_ARROW_2865
private const val BATCH_SIZE = 6
private const val FEATHERS_PER_SHAFT = 4
private const val FLETCHING_LEVEL = 5

/**
 * Handles carving wolfbone arrowtips, feathering ogre shafts and attaching the tips.
 * @author Vexia
 * @see <a href="https://runescape.wiki/w/Ogre_arrow?oldid=1854962">Ogre arrows fletching reference</a>
 */
class OgreArrowFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.CHISEL_1755, Items.WOLF_BONES_2859) { player, _, _ ->
            if (clockReady(player, Clocks.SKILLING)) WolfboneArrowtipTask(player).start()
            return@onUseWith true
        }

        for (recipe in OgreArrowRecipe.values()) {
            onUseWith(IntType.ITEM, recipe.baseId, *recipe.attachments) { player, _, attachment ->
                if (clockReady(player, Clocks.SKILLING)) {
                    offer(player, recipe, attachment.id)
                }
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: OgreArrowRecipe, attachmentId: Int) {
        val available = recipe.availableArrows(player)
        if (available == 0) {
            recipe.reportMissingMaterials(player)
            return
        }

        val product = Item(recipe.productId)
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, product) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val requested = amount.toLong() * BATCH_SIZE
                val count = minOf(requested, recipe.availableArrows(player).toLong()).toInt()
                if (count > 0) OgreArrowTask(player, recipe, attachmentId, count).start()
            }

            override fun getAll(index: Int): Int {
                val count = recipe.availableArrows(player)
                return count / BATCH_SIZE + if (count % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (available < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private class WolfboneArrowtipTask(player: Player) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    override fun canContinue(): Boolean {
        if (getDynLevel(player, Skills.FLETCHING) < FLETCHING_LEVEL) {
            sendDialogue(player, "You need a Fletching level of $FLETCHING_LEVEL or above to do that.")
            return false
        }
        return inInventory(player, Items.CHISEL_1755) && inInventory(player, Items.WOLF_BONES_2859)
    }

    override fun process(): Boolean {
        val amount = RandomFunction.randomInclusive(2, 6)
        val tips = Item(Items.WOLFBONE_ARROWTIPS_2861, amount)
        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(Items.WOLF_BONES_2859)) return@inventoryTransaction false
            addItem(tips).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        playAudio(player, Sounds.CHISEL_2586)

        rewardXP(player, Skills.FLETCHING, 2.5 * amount)
        rewardXP(player, Skills.CRAFTING, 2.5 * amount)
        sendMessage(player, "You carve $amount arrowtips from the wolf bones.")
        return true
    }
}

private enum class OgreArrowRecipe(
    val baseId: Int,
    val attachments: IntArray,
    val productId: Int,
    val xp: Double,
) {
    FLIGHTED(Items.OGRE_ARROW_SHAFT_2864, FEATHER_IDS, FLIGHTED_OGRE_ARROW, 0.9),
    TIPPED(FLIGHTED_OGRE_ARROW, intArrayOf(Items.WOLFBONE_ARROWTIPS_2861), Items.OGRE_ARROW_2866, 1.0);

    fun availableArrows(player: Player): Int {
        val available = when (this) {
            FLIGHTED -> getFeatherAmount(player) / FEATHERS_PER_SHAFT
            TIPPED -> amountInInventory(player, Items.WOLFBONE_ARROWTIPS_2861)
        }
        return minOf(amountInInventory(player, baseId), available)
    }

    fun reportMissingMaterials(player: Player, hasProcessed: Boolean = false) {
        val hasBase = amountInInventory(player, baseId) > 0
        val message = when {
            this == FLIGHTED && !hasBase -> if (hasProcessed) "You have run out of ogre arrow shafts." else "You need ogre arrow shafts to do this."
            this == FLIGHTED -> "You need four feathers for each ogre arrow shaft."
            !hasBase -> if (hasProcessed) "You have run out of flighted ogre arrows." else "You need flighted ogre arrows to do this."
            else -> if (hasProcessed) "You have run out of wolfbone arrowtips." else "You need wolfbone arrowtips to do this."
        }
        sendMessage(player, message)
    }

    fun successMessage(amount: Int): String = when {
        this == FLIGHTED && amount == 1 -> "You attach four feathers to an ogre arrow shaft."
        this == FLIGHTED -> "You attach ${amount * FEATHERS_PER_SHAFT} feathers to $amount ogre arrow shafts."
        amount == 1 -> "You make an ogre arrow."
        else -> "You make $amount ogre arrows."
    }
}

private class OgreArrowTask(
    player: Player,
    private val recipe: OgreArrowRecipe,
    private val attachmentId: Int,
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
        if (getStatLevel(player, Skills.FLETCHING) < FLETCHING_LEVEL) {
            sendDialogue(player, "You need a Fletching level of $FLETCHING_LEVEL or above to do that.")
            return false
        }

        batch = minOf(BATCH_SIZE, remaining, recipe.availableArrows(player))
        if (batch > 0) return true
        recipe.reportMissingMaterials(player, hasProcessed = remaining < initialAmount)
        return false
    }

    override fun process(): Boolean {
        val attachments = when (recipe) {
            OgreArrowRecipe.FLIGHTED -> feathersFor(player, attachmentId, batch * FEATHERS_PER_SHAFT) ?: return true
            OgreArrowRecipe.TIPPED -> listOf(Item(attachmentId, batch))
        }
        val inputs = attachments + Item(recipe.baseId, batch)
        val product = Item(recipe.productId, batch)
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
        playAudio(player, if (recipe == OgreArrowRecipe.FLIGHTED) Sounds.FLIGHT_FEATHERS_2923 else Sounds.TIPPING_2925)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        sendMessage(player, recipe.successMessage(batch))
        remaining -= batch
        return remaining == 0
    }
}
