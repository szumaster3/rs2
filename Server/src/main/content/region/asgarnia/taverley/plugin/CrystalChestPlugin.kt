package content.region.asgarnia.taverley.plugin

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author 'Vexia
 */
class CrystalChestPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles opening crystal chest without key.
         */

        on(Scenery.CLOSED_CHEST_172, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "This chest is securely locked shut.")
            return@on true
        }

        /*
         * Handles opening crystal chest.
         */

        onUseWith(IntType.SCENERY, Items.CRYSTAL_KEY_989, Scenery.CLOSED_CHEST_172) { player, used, with ->
            val usedKey = used.asItem()
            if (!inInventory(player, usedKey)) {
                sendMessage(player, "This chest is securely locked shut.")
                return@onUseWith false
            }
            if (freeSlots(player) == 0) {
                sendMessage(player, "Not enough inventory space.")
                return@onUseWith false
            }

            val reward = Reward.getReward(player)
            if (!inventoryTransaction(player) { removeFromSlot(usedKey) }) return@onUseWith false

            animate(player, Animations.HUMAN_OPENCHEST_536)
            replaceScenery(with.asScenery(), 173, 3, with.location)

            if (reward != Reward.II) addItemOrDrop(player, Items.UNCUT_DRAGONSTONE_1631)
            reward.items.forEach { item ->
                val amount = minOf(item.amount, player.inventory.getMaximumAdd(item))
                if (amount > 0) addItem(player, item.id, amount)
                if (amount < item.amount) addItemOrDrop(player, item.id, item.amount - amount)
            }

            sendMessage(player, "You unlock the chest with your key.")
            sendMessage(player, "You find some treasure in the chest!")

            return@onUseWith true
        }
    }

    /**
     * Represents a possible reward tier with an associated drop chance and items.
     *
     * @property chance The probability (percentage) of this reward being selected.
     * @property items The list of items included in this reward tier.
     * @author 'Vexia
     */
    enum class Reward(
        val chance: Double,
        vararg items: Item,
    ) {
        I(39.69, Item(Items.SPINACH_ROLL_1969, 1), Item(Items.COINS_995, 2000)),
        II(16.72, Item(Items.UNCUT_DRAGONSTONE_1631, 1)),
        III(10.57, Item(Items.RAW_SWORDFISH_371, 5), Item(Items.COINS_995, 1000)),
        IV(7.73, Item(Items.AIR_RUNE_556, 50), Item(Items.WATER_RUNE_555, 50), Item(Items.EARTH_RUNE_557, 50), Item(Items.FIRE_RUNE_554, 50), Item(Items.MIND_RUNE_558, 50), Item(Items.BODY_RUNE_559, 50), Item(Items.CHAOS_RUNE_562, 10), Item(Items.COSMIC_RUNE_564, 10), Item(Items.DEATH_RUNE_560, 10), Item(Items.NATURE_RUNE_561, 10)),
        V(6.55, Item(Items.COAL_454, 100)),
        VI(4.23, Item(Items.RUBY_1603, 2), Item(Items.DIAMOND_1601, 2)),
        VII(3.67, Item(Items.TOOTH_HALF_OF_A_KEY_985, 1), Item(Items.COINS_995, 750)),
        VIII(3.51, Item(Items.RUNITE_BAR_2363, 3)),
        IX(3.26, Item(Items.LOOP_HALF_OF_A_KEY_987, 1), Item(Items.COINS_995, 750)),
        X(2.75, Item(Items.IRON_ORE_441, 150)),
        XI(1.06, Item(Items.ADAMANT_SQ_SHIELD_1183, 1)),
        XII(0.26, Item(Items.RUNE_PLATELEGS_1079, 1)),
        XIII(0.26, Item(Items.RUNE_PLATESKIRT_1093, 1)),
        ;

        val items: Array<Item> = items as Array<Item>

        companion object {
            /**
             * Randomly selects a reward for the given player based on chance values.
             *
             * @param player The player for whom the reward is selected.
             * @return The selected reward.
             */
            fun getReward(player: Player): Reward {
                val rewards = values().filter { it != XIII || !player.appearance.isMale }
                val random = RandomFunction.randomDouble(rewards.sumOf { it.chance })
                var accumulatedChance = 0.0
                for (reward in rewards) {
                    accumulatedChance += reward.chance
                    if (random < accumulatedChance) return reward
                }
                return rewards.last()
            }
        }
    }
}
