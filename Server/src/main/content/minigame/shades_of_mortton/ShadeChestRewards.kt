package content.minigame.shades_of_mortton

import content.global.activity.treasure_trails.ClueLevel
import content.global.activity.treasure_trails.ClueScroll
import content.global.activity.treasure_trails.TreasureTrailManager
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items

/**
 * @author oftheshire
 */
data class ChestLoot(
    val itemId: Int,
    val minAmount: Int,
    val maxAmount: Int,
    val clue: ClueLevel? = null
)

data class TierLootTable(
    val common: List<ChestLoot>,
    val uncommon: List<ChestLoot>,
    val rare: List<ChestLoot>
)

enum class ChestTier(val minCoin: Int, val maxCoin: Int) {
    BRONZE(400, 600),
    STEEL(900, 1100),
    BLACK(1500, 2000),
    SILVER(3600, 7000)
}

enum class KeyLoop(
    val commonChance: Int,
    val uncommonChance: Int,
    val rareChance: Int
) {
    RED(80, 15, 5),
    BROWN(70, 20, 10),
    CRIMSON(60, 25, 15),
    BLACK(50, 30, 20),
    PURPLE(40, 35, 25)
}

/**
 * Represents the shade catacombs chest rewards.
 */
object ShadeChestRewards {

    private val bronzeCommon = listOf(
        ChestLoot(Items.STEEL_HATCHET_1353, 1, 1),
        ChestLoot(Items.STEEL_SPEAR_1241, 1, 1),
        ChestLoot(Items.STEEL_SPEAR_P_1255, 1, 1),
        ChestLoot(Items.STEEL_SWORD_1281, 1, 1),
        ChestLoot(Items.STEEL_MACE_1424, 1, 1),
        ChestLoot(Items.STEEL_SCIMITAR_1325, 1, 1),
        ChestLoot(Items.STEEL_LONGSWORD_1295, 1, 1),
        ChestLoot(Items.STEEL_MED_HELM_1141, 1, 1),
        ChestLoot(Items.MAGIC_STAFF_1389, 1, 1),
        ChestLoot(Items.SILVER_BAR_2355, 3, 3)
    )

    private val bronzeUncommon = listOf(
        ChestLoot(Items.MAGIC_STAFF_1389, 1, 1),
        ChestLoot(Items.BLACK_DAGGER_1217, 1, 1),
        ChestLoot(Items.BLACK_DAGGER_P_1233, 1, 1),
        ChestLoot(Items.BLACK_MACE_1426, 1, 1),
        ChestLoot(Items.BLACK_HATCHET_1361, 1, 1),
        ChestLoot(Items.BLACK_SPEAR_4580, 1, 1),
        ChestLoot(Items.CHAOS_RUNE_562, 12, 29),
        ChestLoot(Items.GOLD_BAR_2357, 3, 3)
    )

    private val bronzeRare = listOf(
        ChestLoot(Items.BLACK_SPEAR_4580, 1, 1),
        ChestLoot(Items.CHAOS_RUNE_562, 12, 29),
        ChestLoot(Items.MITHRIL_DAGGER_1209, 1, 1),
        ChestLoot(Items.MITHRIL_DAGGER_P_1225, 1, 1),
        ChestLoot(Items.AMULET_OF_DEFENCE_1729, 1, 1),
        ChestLoot(Items.MITHRIL_BAR_2359, 3, 3),
        ChestLoot(-1, 1, 1, clue = ClueLevel.EASY),
        ChestLoot(Items.SAPPHIRE_RING_1637, 1, 1)
    )

    private val steelCommon = listOf(
        ChestLoot(Items.WILLOW_LOGS_1520, 5, 15),
        ChestLoot(Items.STUDDED_CHAPS_1097, 1, 1),
        ChestLoot(Items.STEEL_CHAINBODY_1105, 1, 1),
        ChestLoot(Items.STEEL_WARHAMMER_1339, 1, 1),
        ChestLoot(Items.STEEL_BATTLEAXE_1365, 1, 1),
        ChestLoot(Items.STEEL_2H_SWORD_1311, 1, 1),
        ChestLoot(Items.STEEL_KITESHIELD_1193, 1, 1),
        ChestLoot(Items.BLACK_SPEAR_4580, 1, 1),
        ChestLoot(Items.EMERALD_RING_1639, 1, 1)
    )

    private val steelUncommon = listOf(
        ChestLoot(Items.NATURE_RUNE_561, 10, 29),
        ChestLoot(Items.CHAOS_RUNE_562, 10, 29),
        ChestLoot(Items.BLACK_SCIMITAR_1327, 1, 1),
        ChestLoot(Items.BLACK_MED_HELM_1151, 1, 1),
        ChestLoot(Items.BLACK_WARHAMMER_1341, 1, 1),
        ChestLoot(Items.BLACK_SWORD_1283, 1, 1),
        ChestLoot(Items.BLACK_LONGSWORD_1297, 1, 1),
        ChestLoot(Items.MITHRIL_SPEAR_1243, 1, 1),
        ChestLoot(Items.MITHRIL_SPEAR_P_1257, 1, 1)
    )

    private val steelRare = listOf(
        ChestLoot(Items.MITHRIL_MACE_1428, 1, 1),
        ChestLoot(Items.MITHRIL_SWORD_1285, 1, 1),
        ChestLoot(Items.MITHRIL_MED_HELM_1143, 1, 1),
        ChestLoot(Items.ADAMANT_DAGGER_P_1227, 1, 1),
        ChestLoot(Items.ADAMANTITE_BAR_2361, 3, 3),
        ChestLoot(Items.ADAMANT_DAGGER_1211, 1, 1),
        ChestLoot(Items.AMULET_OF_STRENGTH_1725, 1, 1),
        ChestLoot(Items.FINE_CLOTH_3470, 1, 1),
        ChestLoot(-1, 1, 1, clue = ClueLevel.MEDIUM)
    )

    private val blackCommon = listOf(
        ChestLoot(Items.STEEL_PLATEBODY_1119, 1, 1),
        ChestLoot(Items.STEEL_PLATESKIRT_1083, 1, 1),
        ChestLoot(Items.BLACK_SPEAR_4580, 1, 1),
        ChestLoot(Items.BLACK_SQ_SHIELD_1179, 1, 1),
        ChestLoot(Items.BLACK_FULL_HELM_1165, 1, 1),
        ChestLoot(Items.BLACK_CHAINBODY_1107, 1, 1),
        ChestLoot(Items.BLACK_PLATELEGS_1077, 1, 1),
        ChestLoot(Items.BLACK_PLATESKIRT_1089, 1, 1),
        ChestLoot(Items.AMULET_OF_MAGIC_1727, 1, 1),
        ChestLoot(Items.STAFF_OF_AIR_1381, 1, 1),
        ChestLoot(Items.STAFF_OF_WATER_1383, 1, 1),
        ChestLoot(Items.STAFF_OF_EARTH_1385, 1, 1),
        ChestLoot(Items.STAFF_OF_FIRE_1387, 1, 1),
        ChestLoot(Items.WILLOW_LOGS_1520, 5, 14)
    )

    private val blackUncommon = listOf(
        ChestLoot(Items.BLACK_KITESHIELD_1195, 1, 1),
        ChestLoot(Items.BLACK_2H_SWORD_1313, 1, 1),
        ChestLoot(Items.BLACK_BATTLEAXE_1367, 1, 1),
        ChestLoot(Items.MITHRIL_MACE_1428, 1, 1),
        ChestLoot(Items.MITHRIL_LONGSWORD_1299, 1, 1),
        ChestLoot(Items.MITHRIL_WARHAMMER_1343, 1, 1),
        ChestLoot(Items.MITHRIL_BATTLEAXE_1369, 1, 1),
        ChestLoot(Items.MITHRIL_SCIMITAR_1329, 1, 1),
        ChestLoot(Items.MITHRIL_FULL_HELM_1159, 1, 1),
        ChestLoot(Items.MITHRIL_SQ_SHIELD_1181, 1, 1),
        ChestLoot(Items.MITHRIL_PLATELEGS_1071, 1, 1),
        ChestLoot(Items.MITHRIL_CHAINBODY_1109, 1, 1),
        ChestLoot(Items.RUBY_RING_1641, 1, 1),
        ChestLoot(Items.NATURE_RUNE_561, 10, 29)
    )

    private val blackRare = listOf(
        ChestLoot(Items.MITHRIL_KITESHIELD_1197, 1, 1),
        ChestLoot(Items.MITHRIL_2H_SWORD_1315, 1, 1),
        ChestLoot(Items.ADAMANT_MACE_1430, 1, 1),
        ChestLoot(Items.ADAMANT_HATCHET_1357, 1, 1),
        ChestLoot(Items.ADAMANT_SCIMITAR_1331, 1, 1),
        ChestLoot(Items.ADAMANT_SWORD_1287, 1, 1),
        ChestLoot(Items.ADAMANT_MED_HELM_1145, 1, 1),
        ChestLoot(Items.YEW_LOGS_1516, 5, 14),
        ChestLoot(Items.DEATH_RUNE_560, 10, 29),
        ChestLoot(Items.FINE_CLOTH_3470, 1, 1),
        ChestLoot(-1, 1, 1, clue = ClueLevel.MEDIUM),
        ChestLoot(Items.FLAMTAER_HAMMER_3678, 1, 1)
    )

    private val silverCommon = listOf(
        ChestLoot(Items.BLACK_SPEAR_4580, 1, 1),
        ChestLoot(Items.BLACK_PLATEBODY_1125, 1, 1),
        ChestLoot(Items.MITHRIL_PLATESKIRT_1085, 1, 1),
        ChestLoot(Items.MITHRIL_PLATEBODY_1121, 1, 1),
        ChestLoot(Items.ADAMANT_SPEAR_1245, 1, 1),
        ChestLoot(Items.ADAMANT_SPEAR_P_1259, 1, 1),
        ChestLoot(Items.ADAMANT_FULL_HELM_1161, 1, 1),
        ChestLoot(Items.DEATH_RUNE_560, 10, 30),
        ChestLoot(Items.DIAMOND_RING_1643, 1, 1)
    )

    private val silverUncommon = listOf(
        ChestLoot(Items.BATTLESTAFF_1391, 1, 1),
        ChestLoot(Items.ADAMANT_WARHAMMER_1345, 1, 1),
        ChestLoot(Items.ADAMANT_LONGSWORD_1301, 1, 1),
        ChestLoot(Items.ADAMANT_CHAINBODY_1111, 1, 1),
        ChestLoot(Items.ADAMANT_PLATELEGS_1073, 1, 1),
        ChestLoot(Items.ADAMANT_PLATESKIRT_1091, 1, 1),
        ChestLoot(Items.ADAMANT_SQ_SHIELD_1183, 1, 1),
        ChestLoot(Items.AMULET_OF_POWER_1731, 1, 1),
        ChestLoot(Items.BLOOD_RUNE_565, 10, 30),
        ChestLoot(Items.YEW_LOGS_1516, 5, 10)
    )

    private val silverRare = listOf(
        ChestLoot(Items.ADAMANT_2H_SWORD_1317, 1, 1),
        ChestLoot(Items.ADAMANT_BATTLEAXE_1371, 1, 1),
        ChestLoot(Items.ADAMANT_PLATEBODY_1123, 1, 1),
        ChestLoot(Items.ADAMANT_KITESHIELD_1199, 1, 1),
        ChestLoot(Items.RUNE_CHAINBODY_1113, 1, 1),
        ChestLoot(Items.RUNE_SCIMITAR_1333, 1, 1),
        ChestLoot(Items.RUNE_LONGSWORD_1303, 1, 1),
        ChestLoot(Items.RUNE_MED_HELM_1147, 1, 1),
        ChestLoot(Items.RUNE_SWORD_1289, 1, 1),
        ChestLoot(Items.FINE_CLOTH_3470, 1, 1),
        ChestLoot(Items.FLAMTAER_HAMMER_3678, 1, 1),
        ChestLoot(Items.MAGIC_LOGS_1514, 5, 10),
        ChestLoot(-1, 1, 1, clue = ClueLevel.HARD)
    )

    private val tierTables = mapOf(
        ChestTier.BRONZE to TierLootTable(bronzeCommon, bronzeUncommon, bronzeRare),
        ChestTier.STEEL to TierLootTable(steelCommon, steelUncommon, steelRare),
        ChestTier.BLACK to TierLootTable(blackCommon, blackUncommon, blackRare),
        ChestTier.SILVER to TierLootTable(silverCommon, silverUncommon, silverRare)
    )

    fun generateLoot(tier: ChestTier, loop: KeyLoop, player: Player): List<Item> {
        val lootTable = tierTables[tier] ?: return emptyList()
        val rarityRoll = RandomFunction.random(1, 101)

        val selectedTable = when {
            rarityRoll <= loop.rareChance -> lootTable.rare
            rarityRoll <= loop.rareChance + loop.uncommonChance -> lootTable.uncommon
            else -> lootTable.common
        }

        val canReceiveClue = !TreasureTrailManager.getInstance(player).hasClue()
        val eligible = selectedTable.filter { it.clue == null || canReceiveClue }
        val rolled = eligible.random()
        val clueItem = rolled.clue?.let { ClueScroll.getClue(it) }
        val mainReward = if (rolled.clue != null && clueItem == null) {
            eligible.filter { it.clue == null }.random()
        } else {
            rolled
        }

        val mainAmount = if (mainReward.minAmount == mainReward.maxAmount) {
            mainReward.minAmount
        } else {
            RandomFunction.random(mainReward.minAmount, mainReward.maxAmount + 1)
        }

        val rewards = mutableListOf(clueItem ?: Item(mainReward.itemId, mainAmount))

        val mainItem = rewards.first()
        val mainLootValue = (mainItem.definition?.value ?: 0) * mainAmount
        val coinRoll = RandomFunction.random(tier.minCoin, tier.maxCoin + 1)
        if (coinRoll > mainLootValue) {
            val coinAmount = (coinRoll - mainLootValue) / 3
            if (coinAmount > 0) {
                rewards.add(Item(Items.COINS_995, coinAmount))
            }
        }

        if (RandomFunction.random(100) < 10) {
            val pasteAmount = when (tier) {
                ChestTier.BRONZE -> RandomFunction.random(6, 10)
                ChestTier.STEEL -> RandomFunction.random(15, 26)
                ChestTier.BLACK -> RandomFunction.random(20, 36)
                ChestTier.SILVER -> RandomFunction.random(32, 51)
            }
            rewards.add(Item(Items.SWAMP_PASTE_1941, pasteAmount))
        }

        return rewards
    }
}