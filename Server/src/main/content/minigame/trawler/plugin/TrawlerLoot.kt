package content.minigame.trawler.plugin

import content.global.skill.gather.fishing.Fish
import core.game.node.item.Item
import core.game.node.item.WeightedChanceItem
import core.tools.RandomFunction
import shared.consts.Items

/**
 * @author Ceikry, RiL
 */
object TrawlerLoot {
    private val junkItems =
        arrayOf(
            Items.BROKEN_ARMOUR_698,
            Items.BROKEN_ARROW_687,
            Items.OLD_BOOT_685,
            Items.BROKEN_GLASS_1469,
            Items.BROKEN_STAFF_689,
            Items.BUTTONS_688,
            Items.DAMAGED_ARMOUR_697,
            Items.RUSTY_SWORD_686,
            Items.EMPTY_POT_1931,
            Items.OYSTER_407,
        )
    private val trawlerFish =
        arrayOf(
            Fish.MANTA_RAY,
            Fish.SEA_TURTLE,
            Fish.SHARK,
            Fish.SWORDFISH,
            Fish.LOBSTER,
            Fish.TUNA,
            Fish.ANCHOVY,
            Fish.SARDINE,
            Fish.SHRIMP,
        )
    private fun rollTrawlerFish(fishLevel: Int): Item {
        while (true) {
            for (fishId in trawlerFish) {
                if (fishId.requiredLevel > fishLevel) {
                    continue
                }
                val lo = 0.6133
                val hi = 0.7852

                val chance = (fishLevel.toDouble() - 15.0) * ((hi - lo) / (99.0 - 15.0)) + lo
                if (RandomFunction.random(0.0, 1.0) < chance) {
                    return Item(fishId.id)
                }
            }
        }
    }

    @JvmStatic
    fun getLoot(fishLevel: Int, rolls: Int, skipJunk: Boolean): ArrayList<Item> {
        val loot = ArrayList<Item>()
        for (i in 0 until rolls) {
            val item = RandomFunction.rollWeightedChanceTable(lootTable)
            if (item.id == 0) {
                loot.add(rollTrawlerFish(fishLevel))
            } else if (!skipJunk || item.id !in junkItems) {
                loot.add(item)
            }
        }
        return loot
    }

    private val lootTable =
        listOf(
            WeightedChanceItem(0, 1, 1430),
            WeightedChanceItem(Items.BROKEN_ARROW_687, 1, 70),
            WeightedChanceItem(Items.BROKEN_GLASS_1469, 1, 70),
            WeightedChanceItem(Items.BROKEN_STAFF_689, 1, 70),
            WeightedChanceItem(Items.BUTTONS_688, 1, 80),
            WeightedChanceItem(Items.DAMAGED_ARMOUR_697, 1, 70),
            WeightedChanceItem(Items.OLD_BOOT_685, 1, 60),
            WeightedChanceItem(Items.OYSTER_407, 1, 50),
            WeightedChanceItem(Items.EMPTY_POT_1931, 1, 50),
            WeightedChanceItem(Items.RUSTY_SWORD_686, 1, 50),
        )
}
