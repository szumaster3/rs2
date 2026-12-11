package content.global.skill.farming.seedling

import content.global.skill.farming.timers.SeedlingGrowth
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.player.Player
import core.tools.prependArticle
import shared.consts.Items

class SeedlingListener : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, TREE_SEEDS, Items.PLANT_POT_5354, handler = ::addSeedToPot)
        onUseWith(IntType.ITEM, TREE_SEEDLINGS, *WATERING_CANS, handler = ::waterSeedling)
    }

    fun addSeedToPot(player: Player, used: Node, with: Node): Boolean {
        val seed = used.asItem() ?: return false
        val pot = with.asItem() ?: return false

        if (!inInventory(player, Items.GARDENING_TROWEL_5325)) {
            sendDialogue(player, "You need a gardening trowel on you to do this.")
            return false
        }

        val seedling = getSeedling(seed.id)
        if (seedling == -1) return false
        if (!removeItem(player, seed.id) || !removeItem(player, pot)) return true
        addItem(player, seedling)
        sendMessage(player, "You sow ${prependArticle(seed.name.lowercase())} in the plantpot.")
        sendMessage(player, "It needs watering before it will grow.")
        return true
    }

    fun waterSeedling(player: Player, used: Node, with: Node): Boolean {
        val seedling = used.asItem() ?: return false
        val can = with.asItem() ?: return false

        val nextCan = can.id.getNext()
        val wateredSeedling = if (seedling.id > 5400) seedling.id + 8 else seedling.id + 6

        if (!removeItem(player, can) || !removeItem(player, seedling)) return false
        addItem(player, wateredSeedling)
        addItem(player, nextCan)

        var seedlings = getOrStartTimer<SeedlingGrowth>(player)
        seedlings.addSeedling(wateredSeedling)
        return true
    }

    private fun Int.getNext(): Int {
        val index = WATERING_CANS.indexOf(this)
        if (index == -1) return Items.WATERING_CAN_5331
        return if (index != WATERING_CANS.size - 1) WATERING_CANS[index + 1] else Items.WATERING_CAN_5331
    }

    private fun getSeedling(id: Int): Int = seedlingsBySeed[id] ?: -1

    private val seedlingsBySeed = mapOf(
        Items.ACORN_5312 to Items.OAK_SEEDLING_5358,
        Items.WILLOW_SEED_5313 to Items.WILLOW_SEEDLING_5359,
        Items.MAPLE_SEED_5314 to Items.MAPLE_SEEDLING_5360,
        Items.YEW_SEED_5315 to Items.YEW_SEEDLING_5361,
        Items.MAGIC_SEED_5316 to Items.MAGIC_SEEDLING_5362,
        Items.APPLE_TREE_SEED_5283 to Items.APPLE_SEEDLING_5480,
        Items.BANANA_TREE_SEED_5284 to Items.BANANA_SEEDLING_5481,
        Items.ORANGE_TREE_SEED_5285 to Items.ORANGE_SEEDLING_5482,
        Items.CURRY_TREE_SEED_5286 to Items.CURRY_SEEDLING_5483,
        Items.PINEAPPLE_SEED_5287 to Items.PINEAPPLE_SEEDLING_5484,
        Items.PAPAYA_TREE_SEED_5288 to Items.PAPAYA_SEEDLING_5485,
        Items.PALM_TREE_SEED_5289 to Items.PALM_SEEDLING_5486,
        Items.CALQUAT_TREE_SEED_5290 to Items.CALQUAT_SEEDLING_5487,
        Items.SPIRIT_SEED_5317 to Items.SPIRIT_SEEDLING_5363,
    )
    private val TREE_SEEDS = seedlingsBySeed.keys.toIntArray()
    private val TREE_SEEDLINGS = seedlingsBySeed.values.toIntArray()
    private val WATERING_CANS = intArrayOf(
        Items.WATERING_CAN_8_5340,
        Items.WATERING_CAN_7_5339,
        Items.WATERING_CAN_6_5338,
        Items.WATERING_CAN_5_5337,
        Items.WATERING_CAN_4_5336,
        Items.WATERING_CAN_3_5335,
        Items.WATERING_CAN_2_5334,
        Items.WATERING_CAN_1_5333,
    )
}
