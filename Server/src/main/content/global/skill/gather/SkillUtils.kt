package content.global.skill.gather

import content.data.skill.SkillingTool
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.api.getDynLevel
import core.api.getFamiliarBoost
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.tools.RandomFunction
import kotlin.math.ceil
import kotlin.random.Random

/**
 * Handles skill success calculations.
 */
object SkillUtils {

    /**
     * Performs a stat_random roll using the player's effective skill level.
     */
    @JvmStatic
    fun statRandom(player: Player, skill: Int, low: Int, high: Int): Boolean {
        val level = getDynLevel(player, skill)
        return statRandom(level, low, high)
    }

    /**
     * Performs a RuneScript stat_random roll.
     *
     * @param level The effective skill level.
     * @param low The success threshold at level 1.
     * @param high The success threshold at level 99.
     */
    @JvmStatic
    fun statRandom(level: Int, low: Int, high: Int): Boolean {
        val chance = Math.floorDiv(low * (99 - level), 98) +
                Math.floorDiv(high * (level - 1), 98) + 1
        return chance > RandomFunction.random(256)
    }

    /**
     * Rolls for Woodcutting success using resource and tool rates.
     */
    @JvmStatic
    fun checkWoodcuttingReward(player: Player, resource: WoodcuttingNode, tool: SkillingTool): Boolean {
        val level = getDynLevel(player, Skills.WOODCUTTING) + getFamiliarBoost(player, Skills.WOODCUTTING)
        resource.successRates?.forTool(tool)?.let { (low, high) ->
            return statRandom(level, low, high)
        }

        val lowMod = if (tool == SkillingTool.BLACK_AXE) resource.tierModLow / 2 else resource.tierModLow
        val highMod = if (tool == SkillingTool.BLACK_AXE) resource.tierModHigh / 2 else resource.tierModHigh
        val low = resource.baseLow + tool.ordinal * lowMod
        val high = resource.baseHigh + tool.ordinal * highMod
        return RandomFunction.randomDouble(100.0) < RandomFunction.getSkillSuccessChance(low, high, level)
    }

    /**
     * Performs a legacy Agility failure roll.
     */
    @JvmStatic
    fun checkAgilitySuccess(player: Player, level: Int, failChance: Double): Boolean {
        val levelDiff = player.skills.getLevel(Skills.AGILITY) - level
        if (levelDiff > 69) return false
        val chance = (1 + levelDiff) * 0.01 * Random.nextDouble()
        return chance <= Random.nextDouble() * failChance
    }

    /**
     * Performs a legacy quest skill success roll.
     */
    fun success(player: Player, skill: Int): Boolean {
        val level = player.skills.getLevel(skill).toDouble()
        val req = 30.0
        val successChance = ceil((level * 50 - req) / req / 3 * 4)
        return successChance >= RandomFunction.random(99)
    }
}