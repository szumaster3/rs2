package content.global.skill.fletching

import content.data.Quests
import core.api.InventoryChanges
import core.api.amountInInventory
import core.api.clockReady
import core.api.getStatLevel
import core.api.isQuestComplete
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
 * Handles attaching feathers to dart tips.
 * @author ceikry, Vexia
 */
class DartFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in DartRecipe.values()) {
            onUseWith(IntType.ITEM, recipe.tipId, *FEATHER_IDS) { player, _, feather ->
                if (clockReady(player, Clocks.SKILLING)) {
                    offer(player, recipe, feather.id)
                }
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, recipe: DartRecipe, featherId: Int) {
        val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(recipe.productId)) {
            override fun create(amount: Int, index: Int) {
                if (amount <= 0) return
                val count = minOf(amount.toLong() * BATCH_SIZE, recipe.availablePairs(player).toLong()).toInt()
                if (count > 0) DartTask(player, recipe, featherId, count).start()
            }

            override fun getAll(index: Int): Int {
                val pairs = recipe.availablePairs(player)
                return pairs / BATCH_SIZE + if (pairs % BATCH_SIZE == 0) 0 else 1
            }
        }

        if (recipe.availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
    }
}

private enum class DartRecipe(val tipId: Int, val productId: Int, val level: Int, val xp: Double) {
    BRONZE_DART(Items.BRONZE_DART_TIP_819, Items.BRONZE_DART_806, 1, 1.8),
    IRON_DART(Items.IRON_DART_TIP_820, Items.IRON_DART_807, 22, 3.8),
    STEEL_DART(Items.STEEL_DART_TIP_821, Items.STEEL_DART_808, 37, 7.5),
    MITHRIL_DART(Items.MITHRIL_DART_TIP_822, Items.MITHRIL_DART_809, 52, 11.2),
    ADAMANT_DART(Items.ADAMANT_DART_TIP_823, Items.ADAMANT_DART_810, 67, 15.0),
    RUNE_DART(Items.RUNE_DART_TIP_824, Items.RUNE_DART_811, 81, 18.8),
    DRAGON_DART(Items.DRAGON_DART_TIP_11232, Items.DRAGON_DART_11230, 95, 25.0);

    fun availablePairs(player: Player): Int = minOf(amountInInventory(player, tipId), getFeatherAmount(player))
}

private class DartTask(
    player: Player,
    private val recipe: DartRecipe,
    private val featherId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private var batch = 0

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.FLETCHING) < recipe.level) {
            sendDialogue(player, "You need a Fletching level of ${recipe.level} or above to do that.")
            return false
        }
        if (!isQuestComplete(player, Quests.THE_TOURIST_TRAP.questName)) {
            sendDialogue(player, "You need to have completed The Tourist Trap to fletch darts.")
            return false
        }

        batch = minOf(BATCH_SIZE, remaining, recipe.availablePairs(player))
        if (batch > 0) return true

        val missing = if (amountInInventory(player, recipe.tipId) == 0) "dart tips" else "feathers"
        sendMessage(player, "You have run out of $missing.")
        return false
    }

    override fun process(): Boolean {
        val feathers = feathersFor(player, featherId, batch) ?: return true
        val inputs = feathers + Item(recipe.tipId, batch)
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
        playAudio(player, Sounds.FLIGHT_FEATHERS_2923)

        rewardXP(player, Skills.FLETCHING, recipe.xp * batch)
        remaining -= batch
        return remaining == 0
    }
}
