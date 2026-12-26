package content.global.skill.fletching

import content.global.skill.slayer.SlayerManager
import core.api.InventoryChanges
import core.api.amountInInventory
import core.api.clockReady
import core.api.getStatLevel
import core.api.playAudio
import core.api.rewardXP
import core.api.sendDialogue
import core.api.sendMessage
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

private const val BATCH_SIZE = 10

/**
 * Feathers unfinished bolts and attaches barbed tips to bronze bolts.
 * @author ceik
 */
class BoltFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in BoltRecipe.values()) {
            val attachments = recipe.tipsId?.let { intArrayOf(it) } ?: FEATHER_IDS
            onUseWith(IntType.ITEM, recipe.baseId, *attachments) { player, _, attachment ->
                if (clockReady(player, Clocks.SKILLING)) {
                    offer(player, recipe, attachment.id)
                }
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: BoltRecipe, attachmentId: Int) {
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(recipe.productId)) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val count = minOf(amount.toLong() * BATCH_SIZE, recipe.availablePairs(player).toLong()).toInt()
                if (count > 0) BoltTask(player, recipe, attachmentId, count).start()
            }

            override fun getAll(index: Int): Int {
                val pairs = recipe.availablePairs(player)
                return pairs / BATCH_SIZE + if (pairs % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (recipe.availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private enum class BoltRecipe(
    val baseId: Int,
    val productId: Int,
    val level: Int,
    val xp: Double,
    val tipsId: Int? = null,
) {
    BRONZE(Items.BRONZE_BOLTS_UNF_9375, Items.BRONZE_BOLTS_877, 9, 0.5),
    BLURITE(Items.BLURITE_BOLTS_UNF_9376, Items.BLURITE_BOLTS_9139, 24, 1.0),
    IRON(Items.IRON_BOLTS_UNF_9377, Items.IRON_BOLTS_9140, 39, 1.5),
    SILVER(Items.SILVER_BOLTS_UNF_9382, Items.SILVER_BOLTS_9145, 43, 2.5),
    STEEL(Items.STEEL_BOLTS_UNF_9378, Items.STEEL_BOLTS_9141, 46, 3.5),
    MITHRIL(Items.MITHRIL_BOLTS_UNF_9379, Items.MITHRIL_BOLTS_9142, 54, 5.0),
    BROAD(Items.UNFINISHED_BROAD_BOLTS_13279, Items.BROAD_TIPPED_BOLTS_13280, 55, 3.0),
    ADAMANT(Items.ADAMANT_BOLTS_UNF_9380, Items.ADAMANT_BOLTS_9143, 61, 7.0),
    RUNITE(Items.RUNITE_BOLTS_UNF_9381, Items.RUNITE_BOLTS_9144, 69, 10.0),
    BARBED(Items.BRONZE_BOLTS_877, Items.BARBED_BOLTS_881, 51, 9.5, Items.BARB_BOLTTIPS_47);

    fun availablePairs(player: Player): Int {
        val attachments = if (tipsId == null) getFeatherAmount(player) else amountInInventory(player, tipsId)
        return minOf(amountInInventory(player, baseId), attachments)
    }

    fun successMessage(amount: Int): String = when {
        this == BARBED && amount == 1 -> "You attach a barbed tip to a bronze bolt."
        this == BARBED -> "You attach $amount barbed tips to the bronze bolts."
        amount == 1 -> "You attach a feather to the bolt."
        else -> "You attach feathers to $amount bolts."
    }
}

private class BoltTask(
    player: Player,
    private val recipe: BoltRecipe,
    private val attachmentId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    // Automatic feathering uses the shortest queued cycle. Barbed tips take two ticks.
    cycleTicks = if (recipe == BoltRecipe.BARBED) 2 else 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private var batch = 0

    override fun canContinue(): Boolean {
        if (recipe == BoltRecipe.BROAD && !SlayerManager.getInstance(player).flags.isBroadsUnlocked()) {
            sendDialogue(player, "You need to unlock the ability to create broad bolts.")
            return false
        }
        if (getStatLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }

        batch = minOf(BATCH_SIZE, remaining, recipe.availablePairs(player))
        if (batch > 0) return true

        val hasBase = amountInInventory(player, recipe.baseId) > 0
        val missing = when (recipe) {
            BoltRecipe.BARBED -> if (hasBase) "barbed bolt tips" else "bronze bolts"
            else -> if (hasBase) "feathers" else "unfinished bolts"
        }
        sendMessage(player, "You have run out of $missing.")
        return false
    }

    override fun process(): Boolean {
        val attachments = if (recipe.tipsId == null) {
            feathersFor(player, attachmentId, batch) ?: return true
        } else {
            listOf(Item(recipe.tipsId, batch))
        }
        val inputs = attachments + Item(recipe.baseId, batch)
        val changes = InventoryChanges(player)
        for (input in inputs) {
            if (!changes.removeItem(input)) return true
        }
        val product = Item(recipe.productId, batch)
        if (!changes.addItem(product)) {
            sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        if (!changes.commit()) return true
        playAudio(player, if (recipe.tipsId == null) Sounds.FLIGHT_FEATHERS_2923 else Sounds.TIPPING_2925)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        sendMessage(player, recipe.successMessage(batch))
        remaining -= batch
        return remaining == 0
    }
}
