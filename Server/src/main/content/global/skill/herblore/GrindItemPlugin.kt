package content.global.skill.herblore

import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * @author Ceikry
 */
class GrindItemPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, GrindableItem.itemIds, Items.PESTLE_AND_MORTAR_233) { player, used, _ ->
            val sourceId = used.id
            val grind = GrindableItem.forID(sourceId) ?: return@onUseWith true
            fun available() = amountInInventory(player, sourceId)
            val handler = object : SkillDialogueHandler(player, SkillDialogue.ONE_OPTION, Item(grind.product)) {
                override fun create(amount: Int, index: Int) {
                    val count = minOf(amount, available())
                    if (count > 0) GrindItemTask(player, grind, sourceId, count).start()
                }

                override fun getAll(index: Int): Int = available()
            }

            if (available() <= 1) handler.create(1, 0) else handler.open()
            return@onUseWith true
        }
    }
}

/**
 * Represents an item that can be ground down.
 * @author Vexia (original GrindingItem)
 */
private enum class GrindableItem(val items: Set<Int>, val product: Int, val message: String) {
    BREAD(setOf(Items.BREAD_2309), Items.BREADCRUMBS_7515, "You grind the bread into breadcrumbs."),
    KELP(setOf(Items.KELP_7516), Items.GROUND_KELP_7517, "You grind the kelp."),
    CRAB_MEAT(setOf(Items.CRAB_MEAT_7518), Items.GROUND_CRAB_MEAT_7527, "You grind the crab meat."),
    RAW_COD(setOf(Items.RAW_COD_341), Items.GROUND_COD_7528, "You grind the cod."),
    UNICORN_HORN(setOf(Items.UNICORN_HORN_237), Items.UNICORN_HORN_DUST_235, "You grind the Unicorn horn to dust."),
    KEBBIT_TEETH(setOf(Items.KEBBIT_TEETH_10109), Items.KEBBIT_TEETH_DUST_10111, "You grind the Kebbit teeth to dust."),
    BIRDS_NEST(setOf(Items.BIRDS_NEST_5070, Items.BIRDS_NEST_5071, Items.BIRDS_NEST_5072, Items.BIRDS_NEST_5073, Items.BIRDS_NEST_5074, Items.BIRDS_NEST_5075), Items.CRUSHED_NEST_6693, "You grind the Bird's nest down."),
    GOAT_HORN(setOf(Items.DESERT_GOAT_HORN_9735), Items.GOAT_HORN_DUST_9736, "You grind the goat's horn to dust."),
    MUD_RUNE(setOf(Items.MUD_RUNE_4698), Items.GROUND_MUD_RUNES_9594, "You grind the mud runes into a powder."),
    ASHES(setOf(Items.ASHES_592), Items.GROUND_ASHES_8865, "You grind down the ashes."),
    RAW_KARAMBWAN(setOf(Items.RAW_KARAMBWAN_3142), Items.KARAMBWAN_PASTE_3152, "You grind the raw Karambwan to form a sticky paste."),
    POISON_KARAMBWAN(setOf(Items.POISON_KARAMBWAN_3146), Items.KARAMBWAN_PASTE_3153, "You grind the cooked Karambwan to form a sticky paste."),
    FISHING_BAIT(setOf(Items.FISHING_BAIT_313), Items.GROUND_FISHING_BAIT_12129, "You grind down the Fishing bait."),
    SEAWEED(setOf(Items.SEAWEED_401), Items.GROUND_SEAWEED_6683, "You grind down the seaweed."),
    BAT_BONES(setOf(Items.BAT_BONES_530), Items.GROUND_BAT_BONES_2391, "You grind the bones to a powder."),
    CHARCOAL(setOf(Items.CHARCOAL_973), Items.GROUND_CHARCOAL_704, "You grind the charcoal to a powder."),
    ASTRAL_RUNE_SHARDS(setOf(Items.ASTRAL_RUNE_SHARDS_11156), Items.GROUND_ASTRAL_RUNE_11155, "You grind down the Astral Rune shard's."),
    GARLIC(setOf(Items.GARLIC_1550), Items.GARLIC_POWDER_4668, "You grind the Garlic into a powder."),
    DRAGON_SCALE(setOf(Items.BLUE_DRAGON_SCALE_243), Items.DRAGON_SCALE_DUST_241, "You grind the Dragon scale to dust."),
    ANCHOVIES(setOf(Items.ANCHOVIES_319), Items.ANCHOVY_PASTE_11266, "You grind the anchovies into a fishy, sticky paste."),
    CHOCOLATE_BAR(setOf(Items.CHOCOLATE_BAR_1973), Items.CHOCOLATE_DUST_1975, "You grind the chocolate into dust."),
    SULPHUR(setOf(Items.SULPHUR_3209), Items.GROUND_SULPHUR_3215, "You grind down the sulphur."),
    SUQAH_TOOTH(setOf(Items.SUQAH_TOOTH_9079), Items.GROUND_TOOTH_9082, "You grind the suqah tooth to dust."),
    RUNE_SHARDS(setOf(Items.RUNE_SHARDS_6466), Items.RUNE_DUST_6467, "You grind the runes shards into dust."),
    GORAK_CLAWS(setOf(Items.GORAK_CLAWS_9016), Items.GORAK_CLAW_POWDER_9018, "You grind the gorak claws into powder."),
    GUAM_LEAF(setOf(Items.CLEAN_GUAM_249), Items.GROUND_GUAM_6681, "You grind down the guam.");

    companion object {
        private val all = values()

        private val byItemId = all
            .flatMap { grind -> grind.items.map { itemId -> itemId to grind } }
            .toMap()

        val itemIds: IntArray = all.flatMap { it.items }.toIntArray()

        fun forID(id: Int): GrindableItem? = byItemId[id]
    }
}

private class GrindItemTask(
    player: Player,
    private val grind: GrindableItem,
    private val sourceId: Int,
    private var amount: Int
) : SkillingTask<Item>(player, cycleTicks = 2, strength = QueueStrength.WEAK) {

    override fun canStart(): Boolean = amount > 0

    override fun canContinue(): Boolean {
        return amount > 0 && inInventory(player, sourceId) && inInventory(player, Items.PESTLE_AND_MORTAR_233)
    }

    override fun playAnimation() {
        playAudio(player, Sounds.GRIND_2608)
        animate(player, Animations.HUMAN_HERBING_GRIND_364)
    }

    override fun process(): Boolean {
        val quantity = if (sourceId == FISHING_BAIT) {
            minOf(10, amount, amountInInventory(player, sourceId))
        } else {
            1
        }

        var noSpace = false
        val success = inventoryTransaction(player) {
            if (!removeItem(sourceId, quantity)) return@inventoryTransaction false
            addItem(grind.product, quantity).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendMessage(player, "You don't have enough space in your inventory.")
            return true
        }
        sendMessage(player, grind.message)

        amount -= quantity
        return amount <= 0
    }

    companion object {
        private const val FISHING_BAIT = Items.FISHING_BAIT_313
    }
}
