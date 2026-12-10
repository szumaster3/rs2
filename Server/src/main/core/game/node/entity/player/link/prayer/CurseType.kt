package core.game.node.entity.player.link.prayer

import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.skill.Skills
import shared.consts.Graphics

/**
 * Represents the Ancient Curses.
 */
enum class CurseType(
    val level: Int,
    val drainTicks: Int,
    val headIcon: Int = -1,
    val summoningHeadIcon: Int = -1,
) {
    PROTECT_ITEM(50, 30),
    SAP_WARRIOR(50, 4),
    SAP_RANGER(52, 4),
    SAP_MAGE(54, 4),
    SAP_SPIRIT(56, 4),
    BERSERKER(59, 30),
    DEFLECT_SUMMONING(62, 7, 15),
    DEFLECT_MAGIC(65, 5, 13, 18),
    DEFLECT_MISSILES(68, 5, 14, 17),
    DEFLECT_MELEE(71, 5, 12, 16),
    LEECH_ATTACK(74, 6),
    LEECH_RANGED(76, 6),
    LEECH_MAGIC(78, 6),
    LEECH_DEFENCE(80, 6),
    LEECH_STRENGTH(82, 6),
    LEECH_ENERGY(84, 6),
    LEECH_SPECIAL_ATTACK(86, 6),
    WRATH(89, 20, 19),
    SOUL_SPLIT(92, 3, 20),
    TURMOIL(95, 3);

    val varbit: Int get() = 6820 + ordinal
    val presetVarbit: Int get() = 6862 + ordinal
    val isSap: Boolean get() = this in SAP_WARRIOR..SAP_SPIRIT
    val isLeech: Boolean get() = this in LEECH_ATTACK..LEECH_SPECIAL_ATTACK
    val isOverhead: Boolean get() = headIcon != -1

    /**
     * Returns the combat skills affected by a stat-draining curse.
     */
    fun affectedSkills(): IntArray = when (this) {
        SAP_WARRIOR -> intArrayOf(Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE)
        SAP_RANGER -> intArrayOf(Skills.RANGE, Skills.DEFENCE)
        SAP_MAGE -> intArrayOf(Skills.MAGIC, Skills.DEFENCE)
        LEECH_ATTACK -> intArrayOf(Skills.ATTACK)
        LEECH_RANGED -> intArrayOf(Skills.RANGE)
        LEECH_MAGIC -> intArrayOf(Skills.MAGIC)
        LEECH_DEFENCE -> intArrayOf(Skills.DEFENCE)
        LEECH_STRENGTH -> intArrayOf(Skills.STRENGTH)
        else -> intArrayOf()
    }

    /**
     * Determines whether two curses may remain active together.
     */
    fun conflicts(other: CurseType): Boolean {
        if (this == other) return false
        if (isOverhead && other.isOverhead) {
            if (this == DEFLECT_SUMMONING || other == DEFLECT_SUMMONING) {
                return this == WRATH || other == WRATH || this == SOUL_SPLIT || other == SOUL_SPLIT
            }
            return true
        }
        if (this == TURMOIL) return other.isSap || other.isLeech
        if (other == TURMOIL) return isSap || isLeech
        if (isSap && other.isLeech || isLeech && other.isSap) {
            if (this == SAP_SPIRIT && other == LEECH_SPECIAL_ATTACK || other == SAP_SPIRIT && this == LEECH_SPECIAL_ATTACK) return true
            return affectedSkills().any { it in other.affectedSkills() }
        }
        return false
    }

    /**
     * Returns launch, projectile and impact graphics for a drain effect.
     */
    fun drainGraphics(): IntArray? = when (this) {
        SAP_WARRIOR -> intArrayOf(Graphics.MAH4_REWARD_SPOT_SAP_LAUNCH_1_2214, Graphics.MAH4_REWARD_SPOT_SAP_PROJ_1_2215, Graphics.MAH4_REWARD_SPOT_SAP_IMPACT_1_2216)
        SAP_RANGER -> intArrayOf(Graphics.MAH4_REWARD_SPOT_SAP_LAUNCH_2_2217, Graphics.MAH4_REWARD_SPOT_SAP_PROJ_2_2218, Graphics.MAH4_REWARD_SPOT_SAP_IMPACT_2_2219)
        SAP_MAGE -> intArrayOf(Graphics.MAH4_REWARD_SPOT_SAP_LAUNCH_3_2220, Graphics.MAH4_REWARD_SPOT_SAP_PROJ_3_2221, Graphics.MAH4_REWARD_SPOT_SAP_IMPACT_3_2222)
        SAP_SPIRIT -> intArrayOf(Graphics.MAH4_REWARD_SPOT_SAP_LAUNCH_4_2223, Graphics.MAH4_REWARD_SPOT_SAP_PROJ_4_2224, Graphics.MAH4_REWARD_SPOT_SAP_IMPACT_4_2225)
        LEECH_ATTACK -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_1_2234, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_1_2231, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_1_2232)
        LEECH_RANGED -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_2_2235, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_2_2236, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_2_2238)
        LEECH_MAGIC -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_3_2239, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_3_2240, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_3_2242)
        LEECH_DEFENCE -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_4_2243, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_4_2244, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_4_2246)
        LEECH_STRENGTH -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_5_2247, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_5_2248, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_5_2250)
        LEECH_ENERGY -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_6_2251, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_6_2252, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_6_2254)
        LEECH_SPECIAL_ATTACK -> intArrayOf(Graphics.MAH4_REWARD_SPOT_LEECH_LAUNCH_7_2255, Graphics.MAH4_REWARD_SPOT_LEECH_PROJ_7_2256, Graphics.MAH4_REWARD_SPOT_LEECH_IMPACT_7_2258)
        else -> null
    }

    companion object {
        const val BOOK_VARBIT = 6840

        fun fromSlot(slot: Int): CurseType? = values().getOrNull(slot)

        /**
         * Resolves the active overhead icon, including combined summoning protection.
         */
        internal fun resolveHeadIcon(active: Set<CurseType>): Int {
            val summoning = DEFLECT_SUMMONING in active
            val curse = active.firstOrNull { it.isOverhead && it != DEFLECT_SUMMONING }
                ?: return if (summoning) DEFLECT_SUMMONING.headIcon else -1
            return if (summoning && curse.summoningHeadIcon != -1) curse.summoningHeadIcon else curse.headIcon
        }

        fun protection(style: CombatStyle): CurseType = when (style) {
            CombatStyle.MAGIC -> DEFLECT_MAGIC
            CombatStyle.RANGE -> DEFLECT_MISSILES
            CombatStyle.MELEE -> DEFLECT_MELEE
        }
    }
}
