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
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Sounds

private const val BATCH_SIZE = 15
private const val ARROW_SHAFT = Items.ARROW_SHAFT_52
private const val HEADLESS_ARROW = Items.HEADLESS_ARROW_53

/**
 * Handles feathering arrow shafts and attaching arrowheads.
 * @author Vexia
 *///www.runescape.com/kbase/guid/fletching_the_basics.html
class ArrowFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in ArrowRecipe.values()) {
            val attachments = recipe.tipsId?.let { intArrayOf(it) } ?: FEATHER_IDS
            onUseWith(IntType.ITEM, recipe.baseId, *attachments) { player, _, attachment ->
                if (clockReady(player, Clocks.SKILLING)) {
                    offer(player, recipe, attachment.id)
                }
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: ArrowRecipe, attachmentId: Int) {
        val product = Item(recipe.productId)
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, product) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val requested = amount.toLong() * BATCH_SIZE
                val count = minOf(requested, recipe.availablePairs(player).toLong()).toInt()
                if (count > 0) ArrowTask(player, recipe, attachmentId, count).start()
            }

            override fun getAll(index: Int): Int {
                val pairs = recipe.availablePairs(player)
                return (pairs / BATCH_SIZE) + if (pairs % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (recipe.availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private enum class ArrowRecipe(val tipsId: Int?, val productId: Int, val level: Int, val xp: Double) {
    HEADLESS(null, HEADLESS_ARROW, 1, 1.0),
    BRONZE(Items.BRONZE_ARROWTIPS_39, Items.BRONZE_ARROW_882, 1, 1.3),
    IRON(Items.IRON_ARROWTIPS_40, Items.IRON_ARROW_884, 15, 2.5),
    STEEL(Items.STEEL_ARROWTIPS_41, Items.STEEL_ARROW_886, 30, 5.0),
    MITHRIL(Items.MITHRIL_ARROWTIPS_42, Items.MITHRIL_ARROW_888, 45, 7.5),
    BROAD(Items.BROAD_ARROW_HEADS_13278, Items.BROAD_ARROW_4160, 52, 15.0),
    ADAMANT(Items.ADAMANT_ARROWTIPS_43, Items.ADAMANT_ARROW_890, 60, 10.0),
    RUNE(Items.RUNE_ARROWTIPS_44, Items.RUNE_ARROW_892, 75, 12.5),
    DRAGON(Items.DRAGON_ARROWTIPS_11237, Items.DRAGON_ARROW_11212, 90, 15.0);

    val baseId = if (tipsId == null) ARROW_SHAFT else HEADLESS_ARROW

    fun availablePairs(player: Player): Int {
        val attachments = if (tipsId == null) getFeatherAmount(player) else amountInInventory(player, tipsId)
        return minOf(amountInInventory(player, baseId), attachments)
    }

    fun successMessage(amount: Int): String = when {
        this == HEADLESS && amount == 1 -> "You attach a feather to a shaft."
        this == HEADLESS -> "You attach feathers to $amount arrow shafts."
        amount == 1 -> "You attach an arrowhead to a headless arrow."
        else -> "You attach arrowheads to $amount headless arrows."
    }
}

private class ArrowTask(
    player: Player,
    private val recipe: ArrowRecipe,
    private val attachmentId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private var batch = 0

    override fun canContinue(): Boolean {
        if (recipe == ArrowRecipe.BROAD && !SlayerManager.getInstance(player).flags.isBroadsUnlocked()) {
            sendDialogue(player, "You need to unlock the ability to create broad arrows.")
            return false
        }
        if (recipe != ArrowRecipe.HEADLESS && getStatLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }

        batch = minOf(BATCH_SIZE, remaining, recipe.availablePairs(player))
        if (batch > 0) return true

        val hasBase = amountInInventory(player, recipe.baseId) > 0
        val missing = when {
            recipe == ArrowRecipe.HEADLESS -> if (hasBase) "feathers" else "arrow shafts"
            else -> if (hasBase) "arrowheads" else "headless arrows"
        }
        sendMessage(player, "You have run out of $missing.")
        return false
    }

    override fun process(): Boolean {
        val attachments = if (recipe == ArrowRecipe.HEADLESS) {
            feathersFor(player, attachmentId, batch) ?: return true
        } else {
            listOf(Item(attachmentId, batch))
        }
        val product = Item(recipe.productId, batch + bonusArrows())
        val changes = InventoryChanges(player)
        for (input in attachments + Item(recipe.baseId, batch)) {
            if (!changes.removeItem(input)) return true
        }
        if (!changes.addItem(product)) {
            sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        if (!changes.commit()) return true
        playAudio(player, if (recipe == ArrowRecipe.HEADLESS) Sounds.FLIGHT_FEATHERS_2923 else Sounds.TIPPING_2925)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        sendMessage(player, recipe.successMessage(batch))
        remaining -= batch
        return remaining == 0
    }

    private fun bonusArrows(): Int {
        if (recipe == ArrowRecipe.HEADLESS || player.achievementDiaryManager.headband != 2) return 0
        return (0 until batch).count { RandomFunction.random(10) == 0 }
    }
}
