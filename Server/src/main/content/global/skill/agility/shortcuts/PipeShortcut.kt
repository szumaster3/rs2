package content.global.skill.agility.shortcuts

import content.global.skill.agility.*
import core.api.animationCycles
import core.api.forceMove
import core.api.impact
import core.api.sendMessage
import core.api.rewardXP
import core.game.node.entity.skill.Skills
import shared.consts.Scenery as Locs
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.update.flag.context.Animation
import core.game.world.map.Direction
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.ticksToCycles
import shared.consts.Animations

/**
 * Handles dungeon pipes shortcuts include one pipe from barbarian outpost.
 * @author Woah
 */
@Initializable
class PipeShortcut : AgilityShortcut {

    constructor() : super(intArrayOf(), 0, 0.0, "")
    constructor(id: Int, level: Int, experience: Double) : super(intArrayOf(id), level, experience, "squeeze-through")

    override fun newInstance(arg: Any?): Plugin<Any> {
        configure(PipeShortcut(YANILLE_DUNGEON, 49, 0.0))
        configure(PipeShortcut(BRIMHAVEN_DRAGONS, 22, 8.5))
        configure(PipeShortcut(BRIMHAVEN_GIANTS, 34, 10.0))
        configure(PipeShortcut(TAVERLEY_DUNGEON, 70, 10.0))
        configure(PipeShortcut(BARBARIAN_OUTPOST, 35, 10.0))
        configure(PipeShortcut(EDGEVILLE_DUNGEON, 51, 0.0))
        return this
    }

    override fun run(player: Player, obj: Scenery, option: String, failed: Boolean) {
        val steps = when (obj.id) {
            YANILLE_DUNGEON, TAVERLEY_DUNGEON, EDGEVILLE_DUNGEON -> 6
            BRIMHAVEN_GIANTS, BRIMHAVEN_DRAGONS -> 7
            BARBARIAN_OUTPOST -> 3
            else -> return
        }
        if ((obj.id == BARBARIAN_OUTPOST && player.location.x != 2552) ||
            (obj.id == EDGEVILLE_DUNGEON && player.location.y != 9906)) {
            sendMessage(player, "I can't get into this pipe at that angle.")
            return
        }
        val start = player.location
        val destination = agilityDestination(player, obj, steps)
        val direction = Direction.getLogicalDirection(start, destination)
        if (obj.id == BARBARIAN_OUTPOST) {
            AgilityHandler.move(player, start, destination, animationCycles(CLIMB_THROUGH.id), CLIMB_THROUGH.id, direction = direction) {
                rewardXP(player, Skills.AGILITY, experience)
            }
            return
        }
        val roll = AgilityCourse.getHitAmount(player)
        val fail = AgilityHandler.hasFailed(player, 1, 0.015)
        forceMove(player, start, destination, 0, ticksToCycles(steps), direction, CLIMB_THROUGH.id) {
            if (!AgilityHandler.alive(player)) return@forceMove
            if (fail) {
                player.impactHandler.disabledTicks = 0
                impact(player, roll, ImpactHandler.HitsplatType.NORMAL)
            } else if (experience > 0) {
                rewardXP(player, Skills.AGILITY, experience)
            }
        }
        player.animate(CRAWL, steps - 2)
        player.animate(CLIMB_OUT, steps - 1)
    }

    companion object {
        private const val YANILLE_DUNGEON = Locs.OBSTACLE_PIPE_2290
        private const val BRIMHAVEN_DRAGONS = Locs.PIPE_5099
        private const val BRIMHAVEN_GIANTS = Locs.PIPE_5100
        private const val TAVERLEY_DUNGEON = Locs.OBSTACLE_PIPE_9293
        private const val BARBARIAN_OUTPOST = Locs.OBSTACLE_PIPE_20210
        private const val EDGEVILLE_DUNGEON = Locs.PIPE_29370

        private val CRAWL = Animation(Animations.HUMAN_CRAWLING_844)
        private val CLIMB_THROUGH = Animation(Animations.HUMAN_DOUBLEPIPESQUEEZE_10580)
        private val CLIMB_OUT = Animation(Animations.HUMAN_PIPEUNSQUEEZE_10579)
    }
}
