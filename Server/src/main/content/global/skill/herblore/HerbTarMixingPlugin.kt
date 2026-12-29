package content.global.skill.herblore

import content.data.Quests
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

private const val SWAMP_TAR_BATCH = 15

class HerbTarMixingPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, TarItem.ingredientIds, Items.SWAMP_TAR_1939) { player, used, _ ->
            val tar = TarItem.forId(used.id) ?: return@onUseWith true
            fun available() = minOf(
                amountInInventory(player, tar.ingredient),
                amountInInventory(player, Items.SWAMP_TAR_1939) / SWAMP_TAR_BATCH,
            )
            val handler = object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(tar.product)) {
                override fun create(amount: Int, index: Int) {
                    val count = minOf(amount, available())
                    if (count > 0) TarMakingTask(player, tar, count).start()
                }

                override fun getAll(index: Int): Int = available()
            }

            when (available()) {
                0 -> sendMessage(player, "You need at least 15 swamp tar in order to do this.")
                1 -> handler.create(1, 0)
                else -> handler.open()
            }
            return@onUseWith true
        }
    }
}

/**
 * Represents the herb tars.
 * @author 'Vexia (original Tars)
 */
private enum class TarItem(val ingredient: Int, val product: Int, val level: Int, val experience: Double) {
    GUAM_TAR(Herbs.GUAM.product.id, Items.GUAM_TAR_10142, 19, 30.0),
    GROUND_GUAM_TAR(Items.GROUND_GUAM_6681, Items.GUAM_TAR_10142, 19, 30.0),
    MARRENTILL_TAR(Herbs.MARRENTILL.product.id, Items.MARRENTILL_TAR_10143, 31, 42.5),
    TARROMIN_TAR(Herbs.TARROMIN.product.id, Items.TARROMIN_TAR_10144, 39, 55.0),
    HARRALANDER_TAR(Herbs.HARRALANDER.product.id, Items.HARRALANDER_TAR_10145, 44, 72.5);

    companion object {
        private val all = values()
        private val mapByIngredient = all.associateBy { it.ingredient }

        val ingredientIds: IntArray = all.map { it.ingredient }.toIntArray()

        /**
         * Finds a [TarItem] by its ingredient id.
         */
        fun forId(id: Int): TarItem? = mapByIngredient[id]
    }
}

/**
 * @author 'Vexia (original HerbTarPulse)
 */
private class TarMakingTask(
    player: Player,
    private val tar: TarItem,
    private var amount: Int
) : SkillingTask<Item>(player, cycleTicks = 4, strength = QueueStrength.WEAK) {

    override fun canStart(): Boolean = amount > 0

    override fun canContinue(): Boolean {
        if (!isQuestComplete(player, Quests.DRUIDIC_RITUAL.questName)) {
            sendMessage(player, "You must complete the ${Quests.DRUIDIC_RITUAL.questName} quest before you can use Herblore.")
            return false
        }

        if (getDynLevel(player, Skills.HERBLORE) < tar.level) {
            sendMessage(player, "You need a Herblore level of at least ${tar.level} in order to do this.")
            return false
        }

        if (!inInventory(player, Items.PESTLE_AND_MORTAR_233)) {
            sendMessage(player, "You need pestle and mortar in order to crush the herb.")
            return false
        }

        if (!inInventory(player, Items.SWAMP_TAR_1939, SWAMP_TAR_BATCH)) {
            sendMessage(player, "You need at least 15 swamp tar in order to do this.")
            return false
        }

        return amount > 0 && inInventory(player, tar.ingredient)
    }

    override fun playAnimation() {
        playAudio(player, Sounds.GRIND_2608)
        animate(player, Animations.HUMAN_HERBING_GRIND_364)
    }

    override fun process(): Boolean {
        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(Items.SWAMP_TAR_1939, SWAMP_TAR_BATCH)) return@inventoryTransaction false
            if (!removeItem(tar.ingredient)) return@inventoryTransaction false
            addItem(tar.product, SWAMP_TAR_BATCH).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendMessage(player, "You don't have enough space in your inventory.")
            return true
        }
        rewardXP(player, Skills.HERBLORE, tar.experience)

        val ingredientName = getItemName(tar.ingredient)
            .lowercase()
            .replace("clean", "")
            .trim()

        sendMessage(player, "You add the $ingredientName to the swamp tar.")

        amount--
        return amount <= 0
    }
}
