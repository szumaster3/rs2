package content.data.skill

import core.api.EquipmentSlot
import core.api.inEquipmentOrInventory
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items

/**
 * Represents a skilling tool items.
 * @author Emperor
 */
enum class SkillingTool(val id: Int, val level: Int, val ratio: Double, val animation: Int, val miningRate: Int? = null, private val ivy: Int? = null, private val wall: Int? = null, private val high: Int? = null, private val vein: Int? = null, ) {
    // Axes.
    BRONZE_AXE(Items.BRONZE_HATCHET_1351, 1, 0.05, Animations.CLAN_FIELD_PLAYERDESTROYBARRIER_HATCHET_ANMA_879, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_BRONZE_AXE_12322),
    IRON_AXE(Items.IRON_HATCHET_1349, 1, 0.1, Animations.JARO_PLAYER_WOODCUTTING_ANMA_AXE_877, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_IRON_AXE_2847),
    STEEL_AXE(Items.STEEL_HATCHET_1353, 6, 0.2, Animations.DIV_WOODCUTTING_ANMA_AXE_875, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_STEEL_AXE_880),
    BLACK_AXE(Items.BLACK_HATCHET_1361, 6, 0.25, Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_ANMA_AXE_873, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_BLACK_AXE_878),
    MITHRIL_AXE(Items.MITHRIL_HATCHET_1355, 21, 0.30, Animations.WC_UPDATE09_PLAYER_WOODCUTTING_HOLLOW_TREE_ANMA_AXE_871, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_MITHRIL_AXE_876),
    ADAMANT_AXE(Items.ADAMANT_HATCHET_1357, 31, 0.45, Animations.HUMAN_WOODCUTTING_ANMA_AXE_2013_UPDATE_CRYSTAL_869, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_ADAMANT_AXE_874),
    RUNE_AXE(Items.RUNE_HATCHET_1359, 41, 0.65, Animations.HUMAN_WOODCUTTING_ANMA_AXE_2013_UPDATE_867, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_RUNE_AXE_872),
    DRAGON_AXE(Items.DRAGON_HATCHET_6739, 61, 0.85, Animations.HUMAN_WOODCUTTING_ANMA_AXE_ABYSSAL_PRIORITIES_2846, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_DRAGON_AXE_870),
    INFERNO_ADZE(Items.INFERNO_ADZE_13661, 61, 0.85, Animations.FIREDUP_ADZE_WOODCUT_SUCCESS_10251, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_FIREDUP_ADZE_12323),
    AXE_CLASS1(Items.HATCHET_CLASS_1_14132, 1, 0.1, Animations.SC_COLLECT_CLAY_WOODCUT_1_10603),
    AXE_CLASS2(Items.HATCHET_CLASS_2_14134, 20, 0.3, Animations.SC_COLLECT_CLAY_WOODCUT_2_10604),
    AXE_CLASS3(Items.HATCHET_CLASS_3_14136, 40, 0.65, Animations.SC_COLLECT_CLAY_WOODCUT_3_10605),
    AXE_CLASS4(Items.HATCHET_CLASS_4_14138, 60, 0.85, Animations.SC_COLLECT_CLAY_WOODCUT_4_10606),
    AXE_CLASS5(Items.HATCHET_CLASS_5_14140, 80, 1.0, Animations.SC_COLLECT_CLAY_WOODCUT_5_10607),
    SACRED_CLAY_AXE(Items.SACRED_CLAY_HATCHET_14108, 40, 0.65, 1905, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_SC_REWARD_AXE_12324),
    VOLATILE_CLAY_AXE(Items.VOLATILE_CLAY_HATCHET_14100, 40, 0.65, 1907, ivy = Animations.WC_UPDATE09_PLAYER_CUTTING_IVY_SC_REWARD_VOLATILE_AXE_12325),
    // Pickaxes.
    BRONZE_PICKAXE(Items.BRONZE_PICKAXE_1265, 1, 0.05, 625, 7, wall = 6753, high = Animations.STAR_PLAYER_MINING_HIGH_BRONZE_10343, vein = Animations.SANG_MINING_WALL_BRONZE_PICKAXE_4761),
    IRON_PICKAXE(Items.IRON_PICKAXE_1267, 1, 0.1, 626, 6, wall = 6754, high = Animations.STAR_PLAYER_MINING_HIGH_IRON_10344, vein = Animations.SANG_MINING_WALL_IRON_PICKAXE_4762),
    STEEL_PICKAXE(Items.STEEL_PICKAXE_1269, 6, 0.2, 627, 5, wall = 6755, high = Animations.STAR_PLAYER_MINING_HIGH_STEEL_10345, vein = Animations.SANG_MINING_WALL_STEEL_PICKAXE_4763),
    MITHRIL_PICKAXE(Items.MITHRIL_PICKAXE_1273, 21, 0.30, 629, 4, wall = 6757, high = Animations.STAR_PLAYER_MINING_HIGH_MITHRIL_10346, vein = Animations.SANG_MINING_WALL_MITHRIL_PICKAXE_4765),
    ADAMANT_PICKAXE(Items.ADAMANT_PICKAXE_1271, 31, 0.45, 628, 3, wall = 6756, high = Animations.STAR_PLAYER_MINING_HIGH_ADAMANT_10347, vein = Animations.SANG_MINING_WALL_ADAMANT_PICKAXE_4764),
    RUNE_PICKAXE(Items.RUNE_PICKAXE_1275, 41, 0.65, 624, 2, wall = 6752, high = Animations.STAR_PLAYER_MINING_HIGH_RUNE_10342, vein = Animations.SANG_MINING_WALL_RUNE_PICKAXE_4760),
    DRAGON_PICKAXE(Items.DRAGON_PICKAXE_15259, 61, 0.90, 12189, 2, wall = 6758, high = Animations.STAR_PLAYER_MINING_HIGH_DRAGON_12191, vein = Animations.SANG_MINING_WALL_DRAGON_PICKAXE_4766),
    INFERNO_ADZE2(Items.INFERNO_ADZE_13661, 41, 0.65, Animations.HUMAN_MINING_FIREDUP_ADZE_10222, 2, wall = Animations.HUMAN_MINING_FIREDUP_ADZE_WALL_10223, high = 10348, vein = Animations.SANG_MINING_WALL_FIREDUP_ADZE_10225),
    SACRED_CLAY_PICKAXE(Items.SACRED_CLAY_PICKAXE_14107, 40, 0.65, 11019, 2, wall = 11020, high = 11024, vein = 11023),
    VOLATILE_CLAY_PICKAXE(Items.VOLATILE_CLAY_PICKAXE_14099, 40, 0.65, 11019, 2, wall = 11020, high = 11024, vein = 11023),
    PICKAXE_CLASS1(Items.PICKAXE_CLASS_1_14122, 1, 0.1, Animations.SC_COLLECT_CLAY_PICKAXE_1_10608),
    PICKAXE_CLASS2(Items.PICKAXE_CLASS_2_14124, 20, 0.3, Animations.SC_COLLECT_CLAY_PICKAXE_2_10609),
    PICKAXE_CLASS3(Items.PICKAXE_CLASS_3_14126, 40, 0.65, Animations.SC_COLLECT_CLAY_PICKAXE_3_10610),
    PICKAXE_CLASS4(Items.PICKAXE_CLASS_4_14128, 60, 0.85, Animations.SC_COLLECT_CLAY_PICKAXE_4_10611),
    PICKAXE_CLASS5(Items.PICKAXE_CLASS_5_14130, 80, 1.0, Animations.SC_COLLECT_CLAY_PICKAXE_5_10612),
    // Harpoons.
    HARPOON_CLASS1(Items.HARPOON_CLASS_1_14142, 1, 0.1, Animations.SC_COLLECT_CLAY_HARPOON_1_10613),
    HARPOON_CLASS2(Items.HARPOON_CLASS_2_14144, 20, 0.3, Animations.SC_COLLECT_CLAY_HARPOON_2_10614),
    HARPOON_CLASS3(Items.HARPOON_CLASS_3_14146, 40, 0.65, Animations.SC_COLLECT_CLAY_HARPOON_3_10615),
    HARPOON_CLASS4(Items.HARPOON_CLASS_4_14148, 60, 0.85, Animations.SC_COLLECT_CLAY_HARPOON_4_10616),
    HARPOON_CLASS5(Items.HARPOON_CLASS_5_14150, 80, 1.0, Animations.SC_COLLECT_CLAY_HARPOON_5_10617),
    // Butterfly nets.
    BUTTERFLY_NET_CLASS1(Items.BUTTERFLY_NET_CLASS_1_14152, 1, 0.1, Animations.SC_COLLECT_CLAY_BUTTERFLY_NET_1_10618),
    BUTTERFLY_NET_CLASS2(Items.BUTTERFLY_NET_CLASS_2_14154, 20, 0.3, Animations.SC_COLLECT_CLAY_BUTTERFLY_NET_2_10619),
    BUTTERFLY_NET_CLASS3(Items.BUTTERFLY_NET_CLASS_3_14156, 40, 0.65, Animations.SC_COLLECT_CLAY_BUTTERFLY_NET_3_10620),
    BUTTERFLY_NET_CLASS4(Items.BUTTERFLY_NET_CLASS_4_14158, 60, 0.85, Animations.SC_COLLECT_CLAY_BUTTERFLY_NET_4_10621),
    BUTTERFLY_NET_CLASS5(Items.BUTTERFLY_NET_CLASS_5_14160, 80, 1.0, Animations.SC_COLLECT_CLAY_BUTTERFLY_NET_5_10622),
    // Firemaking (barbarian) tools.
    TRAINING_BOW(Items.TRAINING_BOW_9705, 1, 0.1, Animations.BRUT_PLAYER_FIREMAKING_AIDE_SHORTBOW_6713),
    LONGBOW(Items.LONGBOW_839, 1, 0.1, Animations.BRUT_PLAYER_FIREMAKING_SHORTBOW_6714),
    SHORTBOW(Items.SHORTBOW_841, 1, 0.1, Animations.BRUT_PLAYER_FIREMAKING_SHORTBOW_6714),
    OAK_SHORTBOW(Items.OAK_SHORTBOW_843, 1, 0.2, Animations.BRUT_PLAYER_FIREMAKING_OAK_SHORTBOW_6715),
    OAK_LONGBOW(Items.OAK_LONGBOW_845, 1, 0.2, Animations.BRUT_PLAYER_FIREMAKING_OAK_SHORTBOW_6715),
    WILLOW_SHORTBOW(Items.WILLOW_SHORTBOW_849, 1, 0.30, Animations.BRUT_PLAYER_FIREMAKING_WILLOW_SHORTBOW_6716),
    WILLOW_LONGBOW(Items.WILLOW_LONGBOW_847, 1, 0.30, Animations.BRUT_PLAYER_FIREMAKING_WILLOW_SHORTBOW_6716),
    MAPLE_SHORTBOW(Items.MAPLE_SHORTBOW_853, 1, 0.45, Animations.BRUT_PLAYER_FIREMAKING_MAPLE_SHORTBOW_6717),
    MAPLE_LONGBOW(Items.MAPLE_LONGBOW_851, 1, 0.45, Animations.BRUT_PLAYER_FIREMAKING_MAPLE_SHORTBOW_6717),
    YEW_SHORTBOW(Items.YEW_SHORTBOW_857, 1, 0.65, Animations.BRUT_PLAYER_FIREMAKING_YEW_SHORTBOW_6718),
    YEW_LONGBOW(Items.YEW_LONGBOW_855, 1, 0.65, Animations.BRUT_PLAYER_FIREMAKING_YEW_SHORTBOW_6718),
    MAGIC_SHORTBOW(Items.MAGIC_SHORTBOW_861, 1, 0.85, Animations.BRUT_PLAYER_FIREMAKING_MAGIC_SHORTBOW_6719),
    MAGIC_LONGBOW(Items.MAGIC_LONGBOW_859, 1, 0.85, Animations.BRUT_PLAYER_FIREMAKING_MAGIC_SHORTBOW_6719),
    SEERCULL(Items.SEERCULL_6724, 1, 0.85, Animations.BRUT_PLAYER_FIREMAKING_DAGANOTH_BOW_6720),
    SACRED_CLAY_BOW(Items.SACRED_CLAY_BOW_14121, 1, 1.00, Animations.BRUT_PLAYER_FIREMAKING_SC_REWARD_BOW_10990),
    // Machetes.
    MACHETE(Items.MACHETE_975, 1, 0.24, Animations.TBW_CLEANUP_PLAYER_HACK_2382),
    OPAL_MACHETE(Items.OPAL_MACHETE_6313, 1, 0.26, Animations.TBW_CLEANUP_PLAYER_HACK_OPAL_6085),
    JADE_MACHETE(Items.JADE_MACHETE_6315, 1, 0.32, Animations.TBW_CLEANUP_PLAYER_HACK_JADE_6086),
    RED_TOPAZ_MACHETE(Items.RED_TOPAZ_MACHETE_6317, 1, 0.38, Animations.TBW_CLEANUP_PLAYER_HACK_REDTOPAZ_6087),
    ;

    // miningRate is the action clock offset. A repeat includes the tick that re-arms it.
    val miningDelay: Int
        get() = if (this == DRAGON_PICKAXE && RandomFunction.roll(6)) 1 else miningRate ?: 3

    val ivyAnimation get() = ivy ?: animation
    val wallAnimation get() = wall ?: animation
    val veinAnimation get() = vein ?: animation
    val highAnimation get() = high ?: animation

    // Legacy success curves use axe tiers, independent of enum order.
    val woodcuttingTier: Double
        get() = when (this) {
            BRONZE_AXE -> 0.0
            IRON_AXE, AXE_CLASS1 -> 1.0
            STEEL_AXE -> 2.0
            BLACK_AXE -> 2.5
            MITHRIL_AXE, AXE_CLASS2 -> 3.0
            ADAMANT_AXE -> 4.0
            RUNE_AXE, SACRED_CLAY_AXE, VOLATILE_CLAY_AXE, AXE_CLASS3 -> 5.0
            DRAGON_AXE, INFERNO_ADZE, AXE_CLASS4, AXE_CLASS5 -> 6.0
            else -> 0.0
        }

    companion object {
        private val byId = values().reversed().associateBy { it.id }
        private val hatchetPriority =
            arrayOf(AXE_CLASS5, AXE_CLASS4, INFERNO_ADZE, DRAGON_AXE, AXE_CLASS3, VOLATILE_CLAY_AXE, SACRED_CLAY_AXE, RUNE_AXE, ADAMANT_AXE, AXE_CLASS2, MITHRIL_AXE, BLACK_AXE, STEEL_AXE, AXE_CLASS1, IRON_AXE, BRONZE_AXE)
        private val pickaxePriority =
            arrayOf(PICKAXE_CLASS5, DRAGON_PICKAXE, PICKAXE_CLASS4, INFERNO_ADZE2, VOLATILE_CLAY_PICKAXE, SACRED_CLAY_PICKAXE, RUNE_PICKAXE, PICKAXE_CLASS3, ADAMANT_PICKAXE, PICKAXE_CLASS2, MITHRIL_PICKAXE, STEEL_PICKAXE, PICKAXE_CLASS1, IRON_PICKAXE, BRONZE_PICKAXE)
        private val harpoonPriority =
            arrayOf(HARPOON_CLASS5, HARPOON_CLASS4, HARPOON_CLASS3, HARPOON_CLASS2, HARPOON_CLASS1)
        private val butterflyNetPriority =
            arrayOf(BUTTERFLY_NET_CLASS5, BUTTERFLY_NET_CLASS4, BUTTERFLY_NET_CLASS3, BUTTERFLY_NET_CLASS2, BUTTERFLY_NET_CLASS1)
        private val bowPriority =
            arrayOf(SACRED_CLAY_BOW, SEERCULL, MAGIC_SHORTBOW, MAGIC_LONGBOW, YEW_SHORTBOW, YEW_LONGBOW, MAPLE_SHORTBOW, MAPLE_LONGBOW, WILLOW_SHORTBOW, WILLOW_LONGBOW, OAK_LONGBOW, OAK_SHORTBOW, SHORTBOW, LONGBOW, TRAINING_BOW)
        private val machetePriority =
            arrayOf(RED_TOPAZ_MACHETE, JADE_MACHETE, OPAL_MACHETE, MACHETE)
        val hatchetIds = hatchetPriority.map { it.id }.toIntArray()

        /**
         * Finds tool by item id.
         */
        @JvmStatic
        fun forId(itemId: Int): SkillingTool? = byId[itemId]

        /**
         * Checks whether the player has a hatchet.
         */
        @JvmStatic
        fun hasAxe(player: Player): Boolean {
            return hatchetPriority.any {
                inEquipmentOrInventory(player, it.id)
            }
        }

        /**
         * Returns the axe the player can use.
         */
        @JvmStatic
        fun getAxe(player: Player): SkillingTool? =
            hatchetPriority.firstOrNull { checkTool(player, Skills.WOODCUTTING, it) }

        /**
         * Checks whether the player has a pickaxe.
         */
        @JvmStatic
        fun hasPickaxe(player: Player): Boolean {
            return pickaxePriority.any {
                inEquipmentOrInventory(player, it.id)
            }
        }

        /**
         * Returns the pickaxe the player can use.
         */
        @JvmStatic
        fun getPickaxe(player: Player): SkillingTool? =
            pickaxePriority.firstOrNull { checkTool(player, Skills.MINING, it) }

        /**
         * Returns the harpoon the player can use.
         */
        @JvmStatic
        fun getHarpoon(player: Player): SkillingTool? {
            var tool: SkillingTool? = null
            for (harpoon in harpoonPriority) {
                if (checkTool(player, Skills.FISHING, harpoon)) {
                    tool = harpoon
                    break
                }
            }
            return tool
        }

        /**
         * Returns the butterfly net the player can use.
         */
        @JvmStatic
        fun getButterflyNet(player: Player): SkillingTool? {
            var tool: SkillingTool? = null
            for (butterflyNet in butterflyNetPriority) {
                if (checkTool(player, Skills.HUNTER, butterflyNet)) {
                    tool = butterflyNet
                    break
                }
            }
            return tool
        }

        /**
         * Returns the barbarian fm tool the player can use.
         */
        @JvmStatic
        fun getFiremakingTool(player: Player): SkillingTool? {
            var tool: SkillingTool? = null
            for (bowId in bowPriority) {
                if (checkTool(player, Skills.FIREMAKING, bowId)) {
                    tool = bowId
                    break
                }
            }
            return tool
        }

        /**
         * Returns the machete the player can use.
         */
        @JvmStatic
        fun getMachete(player: Player?): SkillingTool? {
            var tool: SkillingTool? = null
            for (machete in machetePriority) {
                if (checkTool(player!!, Skills.WOODCUTTING, machete)) {
                    tool = machete
                    break
                }
            }

            return tool
        }

        /**
         * Returns the tool for the skill.
         */
        @JvmStatic
        fun getToolForSkill(player: Player?, skill: Int): SkillingTool? =
            when (skill) {
                Skills.MINING -> getPickaxe(player!!)
                Skills.WOODCUTTING -> getAxe(player!!)
                Skills.FISHING -> getHarpoon(player!!)
                Skills.HUNTER -> getButterflyNet(player!!)
                Skills.FIREMAKING -> getFiremakingTool(player!!)
                else -> null
            }

        /**
         * Checks for tool.
         */
        @JvmStatic
        fun checkTool(player: Player, skillId: Int, tool: SkillingTool): Boolean {
            if (tool.id == Items.INFERNO_ADZE_13661 && player.skills.getLevel(Skills.FIREMAKING) < 92) return false
            if (player.getSkills().getStaticLevel(skillId) < tool.level) {
                return false
            }
            if (player.equipment.getId(EquipmentSlot.WEAPON.ordinal) == tool.id) {
                return true
            }
            return player.inventory.contains(tool.id, 1)
        }
    }
}
