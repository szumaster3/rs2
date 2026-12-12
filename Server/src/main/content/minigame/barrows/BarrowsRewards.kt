package content.minigame.barrows

import core.api.announceIfRare
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items

/**
 * The reward chest for killing Barrows brothers.
 * @author Ceikry, kermit, Player Name
 */
object BarrowsRewards {
    private val AHRIM = arrayOf(Items.AHRIMS_HOOD_4708, Items.AHRIMS_STAFF_4710, Items.AHRIMS_ROBETOP_4712, Items.AHRIMS_ROBESKIRT_4714)
    private val DHAROK = arrayOf(Items.DHAROKS_HELM_4716, Items.DHAROKS_GREATAXE_4718, Items.DHAROKS_PLATEBODY_4720, Items.DHAROKS_PLATELEGS_4722)
    private val GUTHAN = arrayOf(Items.GUTHANS_HELM_4724, Items.GUTHANS_WARSPEAR_4726, Items.GUTHANS_PLATEBODY_4728, Items.GUTHANS_CHAINSKIRT_4730)
    private val KARIL = arrayOf(Items.KARILS_COIF_4732, Items.KARILS_CROSSBOW_4734, Items.KARILS_LEATHERTOP_4736, Items.KARILS_LEATHERSKIRT_4738)
    private val TORAG = arrayOf(Items.TORAGS_HELM_4745, Items.TORAGS_HAMMERS_4747, Items.TORAGS_PLATEBODY_4749, Items.TORAGS_PLATELEGS_4751)
    private val VERAC = arrayOf(Items.VERACS_HELM_4753, Items.VERACS_FLAIL_4755, Items.VERACS_BRASSARD_4757, Items.VERACS_PLATESKIRT_4759)
    private val BARROWS_DROP_IDS = arrayOf(AHRIM, DHAROK, GUTHAN, KARIL, TORAG, VERAC)

    private fun rollRegular(potential: Int): Item {
        val roll = RandomFunction.randomInclusive(1, potential)
        return when (roll) {
            in 1..380 -> Item(Items.COINS_995, quantity(roll, 1, 380, 2, 774))
            in 381..505 -> Item(Items.MIND_RUNE_558, quantity(roll, 381, 505, 253, 336))
            in 506..630 -> Item(Items.CHAOS_RUNE_562, quantity(roll, 506, 630, 112, 139))
            in 631..755 -> Item(Items.DEATH_RUNE_560, quantity(roll, 631, 755, 70, 83))
            in 756..880 -> Item(Items.BLOOD_RUNE_565, quantity(roll, 756, 880, 37, 43))
            in 881..1005 -> Item(Items.BOLT_RACK_4740, quantity(roll, 881, 1005, 35, 40))
            in 1006..1011 -> Item(if (RandomFunction.roll(2)) Items.TOOTH_HALF_OF_A_KEY_985 else Items.LOOP_HALF_OF_A_KEY_987)
            else -> Item(Items.DRAGON_MED_HELM_1149)
        }
    }

    private fun quantity(roll: Int, first: Int, last: Int, min: Int, max: Int): Int =
        min + (roll - first) * (max - min) / (last - first)

    fun reward(player: Player) {
        val killed = player.savedData.activityData.barrowsBrothers
        val equipment = killed.indices.filter { killed[it] }
            .flatMap { BARROWS_DROP_IDS[it].asList() }.shuffled().toMutableList()
        val brothers = killed.count { it }
        val potential = BarrowsSession.rewardPotential(player)
        if (potential == 0) return
        val rewards = LinkedHashMap<Int, Int>()
        repeat(brothers + 1) {
            val drop = if (equipment.isNotEmpty() && RandomFunction.roll(450 - 58 * brothers)) {
                Item(equipment.removeAt(equipment.lastIndex), 1)
            } else {
                rollRegular(potential)
            }
            rewards[drop.id] = rewards.getOrDefault(drop.id, 0) + drop.amount
        }
        for ((id, amount) in rewards) {
            val item = Item(id, amount)
            announceIfRare(player, item)
            val added = player.inventory.getMaximumAdd(item).coerceIn(0, amount)
            if (added > 0) player.inventory.add(Item(id, added))
            if (added < amount) {
                if (item.definition.isStackable) {
                    GroundItemManager.create(Item(id, amount - added), player)
                } else {
                    repeat(amount - added) { GroundItemManager.create(Item(id, 1), player) }
                }
            }
        }
    }
}
