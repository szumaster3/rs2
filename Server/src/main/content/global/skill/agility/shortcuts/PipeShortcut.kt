package content.global.skill.agility.shortcuts

import content.global.skill.agility.*
import content.global.skill.agility.animCycles
import content.global.skill.agility.finishShortcut
import content.global.skill.agility.forceMoveHidden
import content.global.skill.agility.forceMoveShortcut
import core.api.impact
import core.api.sendMessage
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.impl.Animator
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.update.flag.context.Animation
import core.game.world.map.Direction
import core.plugin.Initializable
import core.plugin.Plugin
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
        configure(PipeShortcut(YANILLE_DUNGEON, 49, 7.5))
        configure(PipeShortcut(BRIMHAVEN_DRAGONS, 22, 8.5))
        configure(PipeShortcut(BRIMHAVEN_GIANTS, 34, 10.0))
        configure(PipeShortcut(TAVERLEY_DUNGEON, 70, 10.0))
        configure(PipeShortcut(BARBARIAN_OUTPOST, 35, 10.0))
        configure(PipeShortcut(EDGEVILLE_DUNGEON, 51, 10.0))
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
        val destination = pipeDestination(player, obj, steps)
        val direction = Direction.getLogicalDirection(start, destination)
        if (obj.id == BARBARIAN_OUTPOST) {
            forceMoveShortcut(player, start, destination, CLIMB_THROUGH, direction)
            return
        }
        val roll = AgilityCourse.getHitAmount(player)
        val fail = AgilityHandler.hasFailed(player, 1, 0.015)
        forceMoveHidden(player, start, CLIMB_THROUGH, animCycles(CLIMB_THROUGH), direction) {
            forceMoveShortcut(player, start, destination, CRAWL, direction, if (steps == 6) 60 else 90) {
                finishShortcut(player, CLIMB_OUT)
                if (fail) {
                    player.impactHandler.disabledTicks = 0
                    impact(player, roll, ImpactHandler.HitsplatType.NORMAL)
                }
            }
        }
    }

    companion object {
        private const val YANILLE_DUNGEON = 2290
        private const val BRIMHAVEN_DRAGONS = 5099
        private const val BRIMHAVEN_GIANTS = 5100
        private const val TAVERLEY_DUNGEON = 9293
        private const val BARBARIAN_OUTPOST = 20210
        private const val EDGEVILLE_DUNGEON = 29370

        private val CRAWL = Animation(Animations.HUMAN_CRAWLING_844, Animator.Priority.HIGH)
        private val CLIMB_THROUGH = Animation(Animations.HUMAN_DOUBLEPIPESQUEEZE_10580)
        private val CLIMB_OUT = Animation(Animations.HUMAN_PIPEUNSQUEEZE_10579)
    }
}
