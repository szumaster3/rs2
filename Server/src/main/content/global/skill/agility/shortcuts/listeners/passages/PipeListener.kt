package content.global.skill.agility.shortcuts.listeners.passages

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.animCycles
import content.global.skill.agility.shortcuts.finishShortcut
import content.global.skill.agility.shortcuts.forceMoveHidden
import content.global.skill.agility.shortcuts.forceMoveShortcut
import content.global.skill.agility.shortcuts.data.Pipe
import core.api.getStatLevel
import core.api.impact
import core.api.rewardXP
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.impl.Animator
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import shared.consts.Animations

/**
 * Handles the pipe shortcuts.
 * @author Woah
 */
class PipeListener : InteractionListener {

    override fun defineListeners() {
        for (pipe in Pipe.values()) {
            on(pipe.id, IntType.SCENERY, "squeeze-through") { player, node ->
                if (getStatLevel(player, Skills.AGILITY) < pipe.level) {
                    sendMessage(player, "You need an Agility level of at least ${pipe.level} to do this.")
                    return@on true
                }

                if ((pipe == Pipe.BARBARIAN_OUTPOST && player.location.x != 2552) ||
                    (pipe == Pipe.EDGEVILLE_DUNGEON && player.location.y != 9906)
                ) {
                    sendMessage(player, "I can't get into this pipe at that angle.")
                    return@on true
                }

                val start = player.location
                val target = node.location

                player.faceLocation(target)

                val destination = start.transform(
                    (target.x - start.x).coerceIn(-1, 1) * pipe.steps,
                    (target.y - start.y).coerceIn(-1, 1) * pipe.steps,
                    0
                )
                val direction = Direction.getLogicalDirection(start, destination)

                if (pipe == Pipe.BARBARIAN_OUTPOST) {
                    forceMoveShortcut(player, start, destination, CLIMB_THROUGH, direction) {
                        player.skills.addExperience(Skills.AGILITY, pipe.experience, true)
                    }
                    return@on true
                }

                val roll = AgilityCourse.getHitAmount(player)
                val fail = AgilityHandler.hasFailed(player, 1, 0.015)

                forceMoveHidden(player, start, CLIMB_THROUGH, animCycles(CLIMB_THROUGH), direction) {
                    forceMoveShortcut(
                        player,
                        start,
                        destination,
                        CRAWL,
                        direction,
                        if (pipe.steps == 6) 60 else 90
                    ) {
                        finishShortcut(player, CLIMB_OUT)

                        if (fail) {
                            player.impactHandler.disabledTicks = 0
                            impact(player, roll, ImpactHandler.HitsplatType.NORMAL)
                        }

                        rewardXP(player, Skills.AGILITY, pipe.experience)
                    }
                }
                return@on true
            }
        }
    }

    private companion object {
        val CRAWL = Animation(Animations.HUMAN_CRAWLING_844, Animator.Priority.HIGH)
        val CLIMB_THROUGH = Animation(Animations.HUMAN_DOUBLEPIPESQUEEZE_10580)
        val CLIMB_OUT = Animation(Animations.HUMAN_PIPEUNSQUEEZE_10579)
    }
}
