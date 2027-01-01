package content.region.misthalin.varrock.lumber_yard.sawmill

import content.global.skill.gather.SkillUtils
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.PLANK
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.cyclesToTicks
import shared.consts.Items

internal enum class SawmillCut(
    val button: Int,
    private val xp: Int,
    private val low: Int,
    private val high: Int,
    private val sawAnimation: Int, // Prefix WC_UPDATE09_
    private val sawLoop: Int,
    private val crystalAnimation: Int,
    private val crystalLoop: Int,
    private val plankGraphic: Int,
    private val loopGraphic: Int,
    private vararg val output: BoardType,
) {
    STRAIGHT(36, 15, 3, 252, 12361, 12377, 12365, 12381, 2157, 2158, BoardType.SHORT, BoardType.LONG),
    DIAGONAL(24, 18, -10, 240, 12362, 12378, 12366, 12382, 2159, 2160, BoardType.DIAGONAL, BoardType.DIAGONAL),
    CURVE(19, 22, -48, 201, 12363, 12379, 12367, 12383, 2161, 2162, BoardType.CURVED),
    JOINT(30, 25, -99, 150, 12364, 12380, 12368, 12384, 2163, 2164, BoardType.TOOTH, BoardType.GROOVE);

    companion object {
        internal const val NO_PLANKS = "You have run out of planks."
        private val LUMBERJACK_OUTFIT = intArrayOf(
            Items.LUMBERJACK_BOOTS_10933, Items.LUMBERJACK_TOP_10939,
            Items.LUMBERJACK_LEGS_10940, Items.LUMBERJACK_HAT_10941,
        )

        internal fun Player.hasSaw() = inInventory(this, Items.SAW_8794) || inInventory(this, Items.CRYSTAL_SAW_9625)
    }

    private fun cut(level: Int): List<BoardType> {
        if (SkillUtils.statRandom(level, low, high)) return output.asList()

        // TODO find sources for the chance of salvaging one side after a failed cut.
        if (output.size == 1 || !SkillUtils.statRandom(level, low, high)) return emptyList()

        val savedSide = if (this == JOINT) {
            if ((1..4).random() == 1) BoardType.TOOTH else BoardType.GROOVE
        } else {
            output.random()
        }
        return listOf(savedSide)
    }

    private fun lumberjackBonus(player: Player): Double {
        val pieces = LUMBERJACK_OUTFIT.count { inEquipment(player, it) }
        return if (pieces == LUMBERJACK_OUTFIT.size) 1.025 else 1.0 + pieces * 0.005
    }

    fun start(player: Player, bench: Location, amount: Int) {
        val job = SawmillJob(player)
        fun atBench() = job.canWork && player.location.withinDistance(bench, 3)
        if (amount <= 0 || !atBench()) return
        val crystal = inInventory(player, Items.CRYSTAL_SAW_9625)
        val saw = if (crystal) Items.CRYSTAL_SAW_9625 else Items.SAW_8794
        if (!crystal && !inInventory(player, saw)) return
        if (!inInventory(player, PLANK)) {
            sendMessage(player, NO_PLANKS)
            return
        }
        var left = amount
        val anim = if (crystal) crystalAnimation else sawAnimation
        val cuttingAnimation = if (crystal) crystalLoop else sawLoop
        var ownedAnimation: Animation? = null
        queueScript(
            entity = player,
            delay = 1,
            strength = QueueStrength.WEAK,
            persist = false,
            onEnd = {
                if (ownedAnimation != null && player.animator.animation === ownedAnimation) {
                    resetAnimator(player)
                }
            }
        ) { stage ->
            if (!atBench() || !inInventory(player, saw)) return@queueScript stopExecuting(player)
            if (!inInventory(player, PLANK)) {
                sendMessage(player, NO_PLANKS)
                return@queueScript stopExecuting(player)
            }
            if (!job.canFitCut(output)) return@queueScript stopExecuting(player)
            if (stage == 0) {
                visualize(player, anim, plankGraphic)
            } else {
                val made = cut(getDynLevel(player, Skills.WOODCUTTING))
                if (!job.storeCut(made)) return@queueScript stopExecuting(player)
                when (made.size) {
                    output.size -> rewardXP(player, Skills.WOODCUTTING, xp * lumberjackBonus(player) * if (crystal) 2 else 1)
                    0 -> sendMessage(player, "You accidentally ruin the plank.")
                    else -> sendMessage(player, "You accidentally ruin one side of the plank.")
                }
                left--
                if (!inInventory(player, PLANK)) {
                    sendMessage(player, NO_PLANKS)
                    return@queueScript stopExecuting(player)
                }
                if (left == 0) return@queueScript stopExecuting(player)
                if (!job.canFitCut(output)) return@queueScript stopExecuting(player)
                visualize(player, cuttingAnimation, loopGraphic)
            }
            ownedAnimation = player.animator.animation
            return@queueScript delayScript(player, cyclesToTicks(animationCycles(if (stage == 0) anim else cuttingAnimation)).coerceAtLeast(1))
        }
    }
}
