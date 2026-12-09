package content.global.skill.summoning

import core.cache.def.impl.DataMap
import core.cache.def.impl.ItemDefinition
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents summoning pouches and their server-side familiar properties.
 * @author Emperor
 */
enum class SummoningPouch(
    val pouchId: Int,
    val createExperience: Double,
    val summonExperience: Double,
    val summonCost: Int,
    val peaceful: Boolean,
    var abyssal: Boolean = false,
    private val secondaryBeforePouch: Boolean = false,
    private val clayItem: Int = -1,
    private val levelOverride: Int? = null,
) {
    SPIRIT_WOLF_POUCH(Items.SPIRIT_WOLF_POUCH_12047, 4.8, 0.1, 1, false),
    DREADFOWL_POUCH(Items.DREADFOWL_POUCH_12043, 9.3, 0.1, 1, false),
    SPIRIT_SPIDER_POUCH(Items.SPIRIT_SPIDER_POUCH_12059, 12.6, 0.2, 2, false),
    THORNY_SNAIL_POUCH(Items.THORNY_SNAIL_POUCH_12019, 12.6, 0.2, 2, false),
    GRANITE_CRAB_POUCH(Items.GRANITE_CRAB_POUCH_12009, 21.6, 0.2, 2, false),
    SPIRIT_MOSQUITO_POUCH(Items.SPIRIT_MOSQUITO_POUCH_12778, 46.5, 0.5, 2, false),
    DESERT_WYRM_POUCH(Items.DESERT_WYRM_POUCH_12049, 31.2, 0.4, 1, false),
    SPIRIT_SCORPION_POUCH(Items.SPIRIT_SCORPION_POUCH_12055, 83.2, 0.9, 2, false),
    SPIRIT_TZ_KIH_POUCH(Items.SPIRIT_TZ_KIH_POUCH_12808, 96.8, 1.1, 3, false, secondaryBeforePouch = true),
    ALBINO_RAT_POUCH(Items.ALBINO_RAT_POUCH_12067, 202.4, 2.3, 3, false),
    SPIRIT_KALPHITE_POUCH(Items.SPIRIT_KALPHITE_POUCH_12063, 220.0, 2.5, 3, false),
    COMPOST_MOUND_POUCH(Items.COMPOST_MOUND_POUCH_12091, 49.8, 0.6, 6, false),
    GIANT_CHINCHOMPA_POUCH(Items.GIANT_CHINCHOMPA_POUCH_12800, 255.2, 2.9, 1, false),
    VAMPIRE_BAT_POUCH(Items.VAMPIRE_BAT_POUCH_12053, 136.0, 1.5, 4, false),
    HONEY_BADGER_POUCH(Items.HONEY_BADGER_POUCH_12065, 140.8, 1.6, 4, false),
    BEAVER_POUCH(Items.BEAVER_POUCH_12021, 57.6, 0.7, 4, true),
    VOID_RAVAGER_POUCH(Items.VOID_RAVAGER_POUCH_12818, 59.6, 0.7, 4, false, secondaryBeforePouch = true),
    VOID_SPINNER_POUCH(Items.VOID_SPINNER_POUCH_12780, 59.6, 0.7, 4, true, secondaryBeforePouch = true),
    VOID_TORCHER_POUCH(Items.VOID_TORCHER_POUCH_12798, 59.6, 0.7, 4, false, secondaryBeforePouch = true),
    VOID_SHIFTER_POUCH(Items.VOID_SHIFTER_POUCH_12814, 59.6, 0.7, 4, false, secondaryBeforePouch = true),
    BULL_ANT_POUCH(Items.BULL_ANT_POUCH_12087, 52.8, 0.6, 5, false),
    MACAW_POUCH(Items.MACAW_POUCH_12071, 72.4, 0.8, 5, true),
    EVIL_TURNIP_POUCH(Items.EVIL_TURNIP_POUCH_12051, 184.8, 2.1, 5, false),
    SPIRIT_COCKATRICE_POUCH(Items.SP_COCKATRICE_POUCH_12095, 75.2, 0.9, 5, false),
    SPIRIT_GUTHATRICE_POUCH(Items.SP_GUTHATRICE_POUCH_12097, 75.2, 0.9, 5, false),
    SPIRIT_SARATRICE_POUCH(Items.SP_SARATRICE_POUCH_12099, 75.2, 0.9, 5, false),
    SPIRIT_ZAMATRICE_POUCH(Items.SP_ZAMATRICE_POUCH_12101, 75.2, 0.9, 5, false),
    SPIRIT_PENGATRICE_POUCH(Items.SP_PENGATRICE_POUCH_12103, 75.2, 0.9, 5, false),
    SPIRIT_CORAXATRICE_POUCH(Items.SP_CORAXATRICE_POUCH_12105, 75.2, 0.9, 5, false),
    SPIRIT_VULATRICE(Items.SP_VULATRICE_POUCH_12107, 75.2, 0.9, 5, false),
    PYRELORD_POUCH(Items.PYRELORD_POUCH_12816, 202.4, 2.3, 5, false),
    MAGPIE_POUCH(Items.MAGPIE_POUCH_12041, 83.2, 0.9, 5, true),
    BLOATED_LEECH_POUCH(Items.BLOATED_LEECH_POUCH_12061, 215.2, 2.4, 5, false),
    SPIRIT_TERRORBIRD_POUCH(Items.SPIRIT_TERRORBIRD_POUCH_12007, 68.4, 0.8, 6, true),
    ABYSSAL_PARASITE_POUCH(Items.ABYSSAL_PARASITE_POUCH_12035, 94.8, 1.1, 6, false, abyssal = true),
    SPIRIT_JELLY_POUCH(Items.SPIRIT_JELLY_POUCH_12027, 484.0, 5.5, 6, false),
    IBIS_POUCH(Items.IBIS_POUCH_12531, 98.8, 1.1, 6, true),
    SPIRIT_KYATT_POUCH(Items.SPIRIT_KYATT_POUCH_12812, 501.6, 5.7, 6, false),
    SPIRIT_LARUPIA_POUCH(Items.SPIRIT_LARUPIA_POUCH_12784, 501.6, 5.7, 6, false),
    SPIRIT_GRAAHK_POUCH(Items.SPIRIT_GRAAHK_POUCH_12810, 501.6, 5.7, 6, false),
    KARAMTHULHU_POUCH(Items.KARAM_OVERLORD_POUCH_12023, 510.4, 5.8, 6, false),
    SMOKE_DEVIL_POUCH(Items.SMOKE_DEVIL_POUCH_12085, 268.0, 3.0, 7, false),
    ABYSSAL_LUKRER(Items.ABYSSAL_LURKER_POUCH_12037, 109.6, 1.9, 7, false, abyssal = true),
    SPIRIT_COBRA_POUCH(Items.SPIRIT_COBRA_POUCH_12015, 276.8, 3.1, 7, false),
    STRANGER_PLANT_POUCH(Items.STRANGER_PLANT_POUCH_12045, 281.6, 3.2, 7, false),
    BARKER_TOAD_POUCH(Items.BARKER_TOAD_POUCH_12123, 87.0, 1.0, 7, false),
    WAR_TORTOISE_POUCH(Items.WAR_TORTOISE_POUCH_12031, 58.6, 0.7, 7, true),
    BUNYIP_POUCH(Items.BUNYIP_POUCH_12029, 119.2, 1.4, 7, true),
    FRUIT_BAT_POUCH(Items.FRUIT_BAT_POUCH_12033, 121.2, 1.4, 7, true),
    RAVENOUS_LOCUST_POUCH(Items.RAVENOUS_LOCUST_POUCH_12820, 132.0, 1.5, 4, false),
    ARCTIC_BEAR_POUCH(Items.ARCTIC_BEAR_POUCH_12057, 93.2, 1.1, 8, false),
    PHOENIX_POUCH(Items.PHOENIX_POUCH_14623, 301.8, 7.0, 8, false),
    OBSIDIAN_GOLEM_POUCH(Items.OBSIDIAN_GOLEM_POUCH_12792, 642.4, 7.3, 8, false),
    GRANITE_LOBSTER_POUCH(Items.GRANITE_LOBSTER_POUCH_12069, 325.6, 3.7, 8, false),
    PRAYING_MANTIS_POUCH(Items.PRAYING_MANTIS_POUCH_12011, 329.6, 3.6, 8, false),
    FORGE_REGENT_BEAST(Items.FORGE_REGENT_POUCH_12782, 134.0, 1.5, 9, false),
    TALON_BEAST_POUCH(Items.TALON_BEAST_POUCH_12794, 1015.2, 3.8, 9, false),
    GIANT_ENT_POUCH(Items.GIANT_ENT_POUCH_12013, 136.8, 1.6, 8, false, secondaryBeforePouch = true),
    FIRE_TITAN_POUCH(Items.FIRE_TITAN_POUCH_12802, 695.2, 7.9, 9, false, secondaryBeforePouch = true),
    MOSS_TITAN_POUCH(Items.MOSS_TITAN_POUCH_12804, 695.2, 7.9, 9, false, secondaryBeforePouch = true),
    ICE_TITAN_POUCH(Items.ICE_TITAN_POUCH_12806, 695.2, 7.9, 9, false, secondaryBeforePouch = true),
    HYDRA_POUCH(Items.HYDRA_POUCH_12025, 140.8, 1.6, 9, false, secondaryBeforePouch = true),
    SPIRIT_DAGANNOTH_POUCH(Items.SPIRIT_DAGANNOTH_POUCH_12017, 364.8, 4.1, 9, false, secondaryBeforePouch = true),
    LAVA_TITAN_POUCH(Items.LAVA_TITAN_POUCH_12788, 730.4, 8.3, 9, false, secondaryBeforePouch = true),
    SWAMP_TITAN_POUCH(Items.SWAMP_TITAN_POUCH_12776, 373.6, 4.2, 9, false, secondaryBeforePouch = true),
    BRONZE_MINOTAUR_POUCH(Items.BRONZE_MINOTAUR_POUCH_12073, 316.8, 3.6, 9, false),
    IRON_MINOTAUR_POUCH(Items.IRON_MINOTAUR_POUCH_12075, 404.8, 4.6, 9, false),
    STEEL_MINOTAUR_POUCH(Items.STEEL_MINOTAUR_POUCH_12077, 492.8, 5.6, 9, false),
    MITHRIL_MINOTAUR_POUCH(Items.MITHRIL_MINOTAUR_POUCH_12079, 580.8, 6.6, 9, false),
    ADAMANT_MINOTAUR_POUCH(Items.ADAMANT_MINOTAUR_POUCH_12081, 668.8, 7.6, 9, false),
    RUNE_MINOTAUR_POUCH(Items.RUNE_MINOTAUR_POUCH_12083, 756.8, 8.6, 9, false),
    UNICORN_STALLION_POUCH(Items.UNICORN_STALLION_POUCH_12039, 154.4, 1.8, 9, true, secondaryBeforePouch = true),
    GEYSER_TITAN_POUCH(Items.GEYSER_TITAN_POUCH_12786, 783.2, 8.9, 9, false, secondaryBeforePouch = true),
    WOLPERTINGER_POUCH(Items.WOLPERTINGER_POUCH_12089, 404.8, 4.5, 10, false, secondaryBeforePouch = true),
    ABYSSAL_TITAN_POUCH(Items.ABYSSAL_TITAN_POUCH_12796, 163.2, 1.9, 10, false, abyssal = true, secondaryBeforePouch = true),
    IRON_TITAN_POUCH(Items.IRON_TITAN_POUCH_12822, 417.6, 4.7, 10, false, secondaryBeforePouch = true),
    PACK_YAK_POUCH(Items.PACK_YAK_POUCH_12093, 422.4, 4.8, 10, true, secondaryBeforePouch = true),
    STEEL_TITAN_POUCH(Items.STEEL_TITAN_POUCH_12790, 435.2, 4.9, 10, false, secondaryBeforePouch = true),
    SACRED_CLAY_POUCH_1(Items.SACRED_CLAY_POUCH_CLASS_1_14422, 0.0, 0.0, 1, false, clayItem = Items.SACRED_CLAY_CLASS_1_14182, levelOverride = 1),
    SACRED_CLAY_POUCH_2(Items.SACRED_CLAY_POUCH_CLASS_2_14424, 0.0, 0.0, 3, false, clayItem = Items.SACRED_CLAY_CLASS_2_14184),
    SACRED_CLAY_POUCH_3(Items.SACRED_CLAY_POUCH_CLASS_3_14426, 0.0, 0.0, 5, false, clayItem = Items.SACRED_CLAY_CLASS_3_14186),
    SACRED_CLAY_POUCH_4(Items.SACRED_CLAY_POUCH_CLASS_4_14428, 0.0, 0.0, 7, false, clayItem = Items.SACRED_CLAY_CLASS_4_14188),
    SACRED_CLAY_POUCH_5(Items.SACRED_CLAY_POUCH_CLASS_5_14430, 0.0, 0.0, 9, false, clayItem = Items.SACRED_CLAY_CLASS_5_14190);

    /**
     * The zero-based slot in the ordinary pouch creation interface.
     */
    val slot: Int get() = slotsByPouch[pouchId] ?: -1

    val requiredLevel: Int by lazy {
        levelOverride ?: ItemDefinition.forId(pouchId).getParam(LEVEL_PARAM, -1).also {
            check(it > 0) { "Missing Summoning level for pouch $pouchId" }
        }
    }

    val npcId: Int by lazy {
        checkNotNull(DataMap.get(POUCH_NPC_ENUM).dataStore[pouchId] as? Int) {
            "Missing familiar NPC for pouch $pouchId"
        }
    }

    /**
     * The pouch recipe in inventory consumption order.
     */
    val items: Array<Item> by lazy {
        if (clayItem >= 0) {
            arrayOf(Item(clayItem))
        } else {
            val definition = ItemDefinition.forId(pouchId)
            val recipe = if (secondaryBeforePouch) secondaryFirstRecipe else standardRecipe
            buildList {
                for (param in recipe) {
                    val id = definition.getParam(param, -1)
                    if (param == SECONDARY_2_PARAM && id < 0) continue
                    val amount = definition.getParam(param + 1, 0)
                    check(id > 0 && amount > 0) { "Missing recipe parameter $param for pouch $pouchId" }
                    add(Item(id, amount))
                }
            }.toTypedArray()
        }
    }

    companion object {
        private const val POUCH_SLOT_ENUM = 1182
        private const val POUCH_NPC_ENUM = 1320
        private const val LEVEL_PARAM = 394
        private const val POUCH_PARAM = 538
        private const val SHARDS_PARAM = 540
        private const val CHARM_PARAM = 542
        private const val SECONDARY_PARAM = 697
        private const val SECONDARY_2_PARAM = 699
        private const val LAST_RECIPE = 78

        private val standardRecipe = intArrayOf(CHARM_PARAM, POUCH_PARAM, SECONDARY_PARAM, SECONDARY_2_PARAM, SHARDS_PARAM)
        private val secondaryFirstRecipe = intArrayOf(CHARM_PARAM, SECONDARY_PARAM, SECONDARY_2_PARAM, POUCH_PARAM, SHARDS_PARAM)
        private val pouchMap = values().associateBy { it.pouchId }
        private val slotsByPouch by lazy {
            val slots = DataMap.get(POUCH_SLOT_ENUM).dataStore
            buildMap {
                for (index in 1..LAST_RECIPE) {
                    val id = slots[index] as? Int ?: continue
                    put(id, index - 1)
                }
            }
        }

        val POUCH_IDS: IntArray = values().map { it.pouchId }.toIntArray()

        @JvmStatic
        fun get(pouchId: Int): SummoningPouch? = pouchMap[pouchId]

        @JvmStatic
        fun forSlot(slot: Int): SummoningPouch? {
            if (slot !in 0 until LAST_RECIPE) return null
            val id = DataMap.get(POUCH_SLOT_ENUM).dataStore[slot + 1] as? Int ?: return null
            return get(id)
        }
    }
}
