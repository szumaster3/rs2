package content.global.activity.wise_old_man_tasks

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import shared.consts.Items

internal object WomTaskReward {
    private val gems = intArrayOf(
        Items.UNCUT_SAPPHIRE_1623, Items.UNCUT_OPAL_1625, Items.UNCUT_EMERALD_1621,
        Items.UNCUT_RUBY_1619, Items.UNCUT_JADE_1627,
    )
    private val runes = listOf(
        Items.CHAOS_RUNE_562    to 1, Items.NATURE_RUNE_561 to 1, Items.LAW_RUNE_563    to 1,
        Items.FIRE_RUNE_554     to 1, Items.MIND_RUNE_558   to 2, Items.BODY_RUNE_559   to 2,
        Items.EARTH_RUNE_557    to 2, Items.WATER_RUNE_555  to 2, Items.AIR_RUNE_556    to 3,
    )
    private val herbs = intArrayOf(
        Items.GRIMY_GUAM_199, Items.GRIMY_MARRENTILL_201, Items.GRIMY_TARROMIN_203,
        Items.GRIMY_RANARR_207, Items.GRIMY_HARRALANDER_205,
    )
    private val commonSeeds = listOf(
        Items.POTATO_SEED_5318  to 9, Items.ONION_SEED_5319     to 6, Items.TOMATO_SEED_5322 to 4,
        Items.CABBAGE_SEED_5324 to 3, Items.MARIGOLD_SEED_5096  to 2,
    )
    private val uncommonSeeds = listOf(
        Items.YANILLIAN_SEED_5309   to 6, Items.CACTUS_SEED_5280        to 1, Items.CADAVABERRY_SEED_5102   to 1,
        Items.HAMMERSTONE_SEED_5307 to 9, Items.JANGERBERRY_SEED_5104   to 1, Items.BARLEY_SEED_5305        to 13,
        Items.NASTURTIUM_SEED_5098  to 1, Items.STRAWBERRY_SEED_5323    to 1, Items.JUTE_SEED_5306          to 9,
        Items.WOAD_SEED_5099        to 1, Items.GUAM_SEED_5291          to 1, Items.MARRENTILL_SEED_5292    to 1,
        Items.TARROMIN_SEED_5293    to 1, Items.TOADFLAX_SEED_5296      to 1, Items.HARRALANDER_SEED_5294   to 1,
        Items.WATERMELON_SEED_5321  to 2, Items.ROSEMARY_SEED_5097      to 1, Items.KRANDORIAN_SEED_5310    to 4,
        Items.REDBERRY_SEED_5101    to 1, Items.DWELLBERRY_SEED_5103    to 1, Items.ASGARNIAN_SEED_5308     to 7,
        Items.SWEETCORN_SEED_5320   to 2, Items.WHITEBERRY_SEED_5105    to 1, Items.WILDBLOOD_SEED_5311     to 3,
    )

    // Letter recipients only award items. At Prayer levels 1 and 2, coins replace Prayer XP.
    fun give(player: Player, task: WomDeliveryTasks) {
        val roll = if (task.isLetter) (1..9).random() else (1..16).random()
        if (roll > 9 && getStatLevel(player, Skills.PRAYER) >= 3) {
            val xp = if (task.hard) (370..430).random() else (185..215).random()
            rewardXP(player, Skills.PRAYER, xp.toDouble())
            sendMessage(player, "You receive Prayer experience for helping the Wise Old Man.")
            return
        }
        for ((id, count) in items(roll, task.hard)) {
            addItemOrDrop(player, id, count)
            sendMessage(player, "You receive $count x ${getItemName(id)}.")
        }
    }

    // Sub-table weights and bundle sizes are approximate where only rarity bands are known.
    internal fun items(roll: Int, hard: Boolean): Map<Int, Int> {
        val rewards = mutableMapOf<Int, Int>()
        fun add(id: Int, count: Int) {
            rewards[id] = (rewards[id] ?: 0) + count
        }
        when (roll) {
            1 -> {
                val gem = when ((1..25).random()) {
                    1 -> Items.UNCUT_DIAMOND_1617
                    2, 3 -> Items.UNCUT_RED_TOPAZ_1629
                    else -> gems.random()
                }
                add(gem, 1)
            }

            2, 3 -> repeat((1..(if (hard) 25 else 10)).random()) {
                val (id, count) = runes.random()
                add(id, count)
            }

            4, 5 -> repeat((1..(if (hard) 10 else 3)).random()) {
                add(itemDefinition(herbs.random()).noteId, 1)
            }

            6, 7 -> repeat((1..(if (hard) 4 else 2)).random()) {
                val (id, max) = when ((1..32).random()) {
                    1 -> Items.LIMPWURT_SEED_5100 to 1
                    in 2..12 -> uncommonSeeds.random()
                    else -> commonSeeds.random()
                }
                val count = when (id) {
                    Items.WATERMELON_SEED_5321, Items.SWEETCORN_SEED_5320, Items.WILDBLOOD_SEED_5311 -> max
                    else -> (1..max).random()
                }
                add(id, count)
            }

            else -> add(Items.COINS_995, if (hard) (990..1020).random() else (185..215).random())
        }
        return rewards
    }
}
