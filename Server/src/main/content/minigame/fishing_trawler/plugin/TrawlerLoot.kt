package content.minigame.fishing_trawler.plugin

import content.global.skill.gather.fishing.Fish
import content.region.kandarin.east_ardougne.diary.ArdougneAchievementDiary.Companion.EliteTasks
import core.api.finishDiaryTask
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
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

    private const val CATCH_ATTRIBUTE = "ft-catch"

    fun hasPendingCatch(player: Player): Boolean =
        player.getAttribute(CATCH_ATTRIBUTE, "").isNotEmpty() || player.getAttribute("ft-rolls", 0) > 0

    /** Rolls and saves the actual catch, awarding experience independently of withdrawal. */
    fun prepareCatch(player: Player, rolls: Int, fishingLevel: Int, eliteEligible: Boolean) {
        if (rolls <= 0 || hasPendingCatch(player)) return
        saveCatch(player, getLoot(fishingLevel, rolls, skipJunk = false), fishingLevel, eliteEligible)
    }

    /** Supports pending rolls saved by older versions and development commands. */
    fun claimCatch(player: Player): List<Item> {
        val rolls = player.getAttribute("ft-rolls", 0)
        if (rolls > 0 && player.getAttribute(CATCH_ATTRIBUTE, "").isEmpty()) {
            val fishingLevel = player.getAttribute("ft-fishing-level", player.skills.getLevel(Skills.FISHING, true))
            val eliteEligible = player.getAttribute("ft-elite-eligible", false)
            saveCatch(player, getLoot(fishingLevel, rolls, skipJunk = false), fishingLevel, eliteEligible)
        }
        player.removeAttribute("ft-rolls")
        player.removeAttribute("ft-fishing-level")
        player.removeAttribute("ft-elite-eligible")
        val encoded = player.getAttribute(CATCH_ATTRIBUTE, "")
        player.removeAttribute(CATCH_ATTRIBUTE)
        if (encoded.isEmpty()) return emptyList()
        return encoded.split(',').mapNotNull { entry ->
            val parts = entry.split(':')
            val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val amount = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            if (id <= 0 || amount <= 0) null else Item(id, amount)
        }
    }

    private fun saveCatch(player: Player, loot: List<Item>, fishingLevel: Int, eliteEligible: Boolean) {
        if (loot.isEmpty()) return
        val groupedCatch = loot.groupBy { it.id }.map { (id, items) -> Item(id, items.sumOf { it.amount }) }
        player.setAttribute("/save:$CATCH_ATTRIBUTE", groupedCatch.joinToString(",") { "${it.id}:${it.amount}" })
        val experience = groupedCatch.sumOf { item -> fishingExperience(item) }
        if (experience > 0.0) player.skills.addExperience(Skills.FISHING, experience)
        if (eliteEligible && fishingLevel >= 81 && groupedCatch.any { it.id == Items.RAW_MANTA_RAY_389 }) {
            finishDiaryTask(player, DiaryType.ARDOUGNE, 3, EliteTasks.CATCH_MANTA_RAY)
        }
    }

    private fun fishingExperience(item: Item): Double {
        val fish = trawlerFish.firstOrNull { it.id == item.id } ?: return 0.0
        // The source already defines the dedicated trawler XP for sea turtles and manta rays.
        val experience = if (fish == Fish.SEA_TURTLE || fish == Fish.MANTA_RAY) fish.xp else fish.xp * 0.4
        return experience * item.amount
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
