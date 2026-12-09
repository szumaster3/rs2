package content.global.skill.summoning

import core.cache.def.impl.DataMap

/**
 * Represents the summoning scrolls.
 * @author 'Vexia
 */
enum class SummoningScroll(val slotId: Int, val xp: Double, private val pouchType: SummoningPouch) {
    HOWL_SCROLL(0, 0.1, SummoningPouch.SPIRIT_WOLF_POUCH),
    DREADFOWL_STRIKE_SCROLL(1, 0.1, SummoningPouch.DREADFOWL_POUCH),
    EGG_SPAWN_SCROLL(2, 0.2, SummoningPouch.SPIRIT_SPIDER_POUCH),
    SLIME_SPRAY_SCROLL(3, 0.2, SummoningPouch.THORNY_SNAIL_POUCH),
    STONY_SHELL_SCROLL(4, 0.2, SummoningPouch.GRANITE_CRAB_POUCH),
    PESTER_SCROLL(5, 0.5, SummoningPouch.SPIRIT_MOSQUITO_POUCH),
    ELECTRIC_LASH_SCROLL(6, 0.4, SummoningPouch.DESERT_WYRM_POUCH),
    VENOM_SHOT_SCROLL(7, 0.9, SummoningPouch.SPIRIT_SCORPION_POUCH),
    FIREBALL_ASSAULT_SCROLL(8, 1.1, SummoningPouch.SPIRIT_TZ_KIH_POUCH),
    CHEESE_FEAST_SCROLL(9, 2.3, SummoningPouch.ALBINO_RAT_POUCH),
    SANDSTORM_SCROLL(10, 2.5, SummoningPouch.SPIRIT_KALPHITE_POUCH),
    GENERATE_COMPOST_SCROLL(11, 0.6, SummoningPouch.COMPOST_MOUND_POUCH),
    EXPLODE_SCROLL(12, 2.9, SummoningPouch.GIANT_CHINCHOMPA_POUCH),
    VAMPYRE_TOUCH_SCROLL(13, 1.5, SummoningPouch.VAMPIRE_BAT_POUCH),
    INSANE_FEROCITY_SCROLL(14, 1.6, SummoningPouch.HONEY_BADGER_POUCH),
    MULTICHOP_SCROLL(15, 0.7, SummoningPouch.BEAVER_POUCH),
    CALL_TO_ARMS_SCROLL1(16, 0.7, SummoningPouch.VOID_RAVAGER_POUCH),
    CALL_TO_ARMS_SCROLL2(17, 0.7, SummoningPouch.VOID_SHIFTER_POUCH),
    CALL_TO_ARMS_SCROLL3(18, 0.7, SummoningPouch.VOID_SPINNER_POUCH),
    CALL_TO_ARMS_SCROLL4(19, 0.7, SummoningPouch.VOID_TORCHER_POUCH),
    UNBURDEN_SCROLL(20, 0.6, SummoningPouch.BULL_ANT_POUCH),
    HERBCALL_SCROLL(21, 0.8, SummoningPouch.MACAW_POUCH),
    EVIL_FLAMES_SCROLL(22, 2.1, SummoningPouch.EVIL_TURNIP_POUCH),
    PETRIFYING_GAZE_SCROLL1(23, 0.9, SummoningPouch.SPIRIT_COCKATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL2(24, 0.9, SummoningPouch.SPIRIT_GUTHATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL3(25, 0.9, SummoningPouch.SPIRIT_SARATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL4(26, 0.9, SummoningPouch.SPIRIT_ZAMATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL5(27, 0.9, SummoningPouch.SPIRIT_PENGATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL6(28, 0.9, SummoningPouch.SPIRIT_CORAXATRICE_POUCH),
    PETRIFYING_GAZE_SCROLL7(29, 0.9, SummoningPouch.SPIRIT_VULATRICE),
    IMMENSE_HEAT_SCROLL(30, 2.3, SummoningPouch.PYRELORD_POUCH),
    THIEVING_FINGERS_SCROLL(31, 0.9, SummoningPouch.MAGPIE_POUCH),
    BLOOD_DRAIN_SCROLL(32, 2.4, SummoningPouch.BLOATED_LEECH_POUCH),
    TIRELESS_RUN_SCROLL(33, 0.8, SummoningPouch.SPIRIT_TERRORBIRD_POUCH),
    ABYSSAL_DRAIN_SCROLL(34, 1.1, SummoningPouch.ABYSSAL_PARASITE_POUCH),
    DISSOLVE_SCROLL(35, 5.5, SummoningPouch.SPIRIT_JELLY_POUCH),
    FISH_RAIN_SCROLL(36, 1.1, SummoningPouch.IBIS_POUCH),
    AMBUSH_SCROLL(37, 5.7, SummoningPouch.SPIRIT_KYATT_POUCH),
    RENDING_SCROLL(38, 5.7, SummoningPouch.SPIRIT_LARUPIA_POUCH),
    GOAD_SCROLL(39, 5.7, SummoningPouch.SPIRIT_GRAAHK_POUCH),
    DOOMSPHERE_SCROLL(40, 5.8, SummoningPouch.KARAMTHULHU_POUCH),
    DUST_CLOUD_SCROLL(41, 3.0, SummoningPouch.SMOKE_DEVIL_POUCH),
    ABYSSAL_STEALTH_SCROLL(42, 1.9, SummoningPouch.ABYSSAL_LUKRER),
    OPHIDIAN_INCUBATION_SCROLL(43, 3.1, SummoningPouch.SPIRIT_COBRA_POUCH),
    POISONOUS_BLAST_SCROLL(44, 3.2, SummoningPouch.STRANGER_PLANT_POUCH),
    TOAD_BARK_SCROLL(45, 1.0, SummoningPouch.BARKER_TOAD_POUCH),
    ESTUDO_SCROLL(46, 0.7, SummoningPouch.WAR_TORTOISE_POUCH),
    SWALLOW_WHOLE_SCROLL(47, 1.4, SummoningPouch.BUNYIP_POUCH),
    FRUITFALL_SCROLL(48, 1.4, SummoningPouch.FRUIT_BAT_POUCH),
    FAMINE_SCROLL(49, 1.5, SummoningPouch.RAVENOUS_LOCUST_POUCH),
    ARCTIC_BLAST_SCROLL(50, 1.1, SummoningPouch.ARCTIC_BEAR_POUCH),
    RISE_FROM_THE_ASHES_SCROLL(51, 8.0, SummoningPouch.PHOENIX_POUCH),
    VOLCANIC_STRENGTH_SCROLL(52, 7.3, SummoningPouch.OBSIDIAN_GOLEM_POUCH),
    CRUSHING_CLAW_SCROLL(53, 3.7, SummoningPouch.GRANITE_LOBSTER_POUCH),
    MANTIS_STRIKE_SCROLL(54, 3.7, SummoningPouch.PRAYING_MANTIS_POUCH),
    INFERNO_SCROLL(55, 1.5, SummoningPouch.FORGE_REGENT_BEAST),
    DEADLY_CLAW_SCROLL(56, 11.0, SummoningPouch.TALON_BEAST_POUCH),
    ACORN_MISSILE_SCROLL(57, 1.6, SummoningPouch.GIANT_ENT_POUCH),
    TITANS_CONSTITUTION_SCROLL1(58, 7.9, SummoningPouch.FIRE_TITAN_POUCH),
    TITANS_CONSTITUTION_SCROLL2(59, 7.9, SummoningPouch.ICE_TITAN_POUCH),
    TITANS_CONSTITUTION_SCROLL3(60, 7.9, SummoningPouch.MOSS_TITAN_POUCH),
    REGROWTH_SCROLL(61, 1.6, SummoningPouch.HYDRA_POUCH),
    SPIKE_SHOT_SCROLL(62, 4.1, SummoningPouch.SPIRIT_DAGANNOTH_POUCH),
    EBON_THUNDER_SCROLL(63, 8.3, SummoningPouch.LAVA_TITAN_POUCH),
    SWAMP_PLAGUE_SCROLL(64, 4.1, SummoningPouch.SWAMP_TITAN_POUCH),
    BRONZE_BULL_RUSH_SCROLL(65, 3.6, SummoningPouch.BRONZE_MINOTAUR_POUCH),
    IRON_BULL_RUSH_SCROLL(66, 4.6, SummoningPouch.IRON_MINOTAUR_POUCH),
    STEEL_BULL_RUSH_SCROLL(67, 5.6, SummoningPouch.STEEL_MINOTAUR_POUCH),
    MITHRIL_BULL_RUSH_SCROLL(68, 6.6, SummoningPouch.MITHRIL_MINOTAUR_POUCH),
    ADAMANT_BULL_RUSH_SCROLL(69, 7.6, SummoningPouch.ADAMANT_MINOTAUR_POUCH),
    RUNE_BULL_RUSH_SCROLL(70, 8.6, SummoningPouch.RUNE_MINOTAUR_POUCH),
    HEALING_AURA_SCROLL(71, 1.8, SummoningPouch.UNICORN_STALLION_POUCH),
    BOIL_SCROLL(72, 8.9, SummoningPouch.GEYSER_TITAN_POUCH),
    MAGIC_FOCUS_SCROLL(73, 4.6, SummoningPouch.WOLPERTINGER_POUCH),
    ESSENCE_SHIPMENT_SCROLL(74, 1.9, SummoningPouch.ABYSSAL_TITAN_POUCH),
    IRON_WITHIN_SCROLL(75, 4.7, SummoningPouch.IRON_TITAN_POUCH),
    WINTER_STORAGE_SCROLL(76, 4.8, SummoningPouch.PACK_YAK_POUCH),
    STEEL_OF_LEGENDS_SCROLL(77, 4.9, SummoningPouch.STEEL_TITAN_POUCH),
    CLAY_DEPOSIT_SCROLL_1(-1, 0.0, SummoningPouch.SACRED_CLAY_POUCH_1),
    CLAY_DEPOSIT_SCROLL_2(-1, 0.0, SummoningPouch.SACRED_CLAY_POUCH_2),
    CLAY_DEPOSIT_SCROLL_3(-1, 0.0, SummoningPouch.SACRED_CLAY_POUCH_3),
    CLAY_DEPOSIT_SCROLL_4(-1, 0.0, SummoningPouch.SACRED_CLAY_POUCH_4),
    CLAY_DEPOSIT_SCROLL_5(-1, 0.0, SummoningPouch.SACRED_CLAY_POUCH_5);

    /**
     * Pouch item id for this scroll.
     */
    val pouch: Int get() = pouchType.pouchId

    val items: IntArray = intArrayOf(pouch)
    val level: Int get() = pouchType.requiredLevel

    val itemId: Int by lazy {
        checkNotNull(DataMap.get(POUCH_SCROLL_ENUM).dataStore[pouch] as? Int) {
            "Missing scroll for pouch $pouch"
        }
    }

    companion object {
        private const val POUCH_SCROLL_ENUM = 1283
        private val valuesList = values()
        private val bySlotId = valuesList.associateBy { it.slotId }
        private val byItemId by lazy { valuesList.associateBy { it.itemId } }
        private val byPouch = valuesList.associateBy { it.pouch }

        /**
         * Gets a scroll by its slot id.
         */
        fun forId(id: Int): SummoningScroll? = bySlotId[id]

        /**
         * Gets a scroll by its item id.
         */
        fun forItemId(id: Int): SummoningScroll? = byItemId[id]

        /**
         * Gets a scroll by its pouch id.
         */
        @JvmStatic
        fun forPouch(pouchId: Int): SummoningScroll? = byPouch[pouchId]
    }
}
