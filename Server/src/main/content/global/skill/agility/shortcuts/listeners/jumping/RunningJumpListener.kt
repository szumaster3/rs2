package content.global.skill.agility.shortcuts.listeners.jumping

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.canUseShortcut
import content.global.skill.agility.shortcuts.data.RunningJump
import content.global.skill.agility.shortcuts.forceMoveShortcut
import core.api.animateScenery
import core.api.finishDiaryTask
import core.api.impact
import core.api.playAudio
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.update.flag.context.Animation
import kotlin.random.Random
import shared.consts.Animations
import shared.consts.Sounds

/**
 * Handles running starts, jumps and landing effects.
 * @author Vexia (original FenceJumpShortcut)
 * @author Vexia (original StrangeFloorShortcut)
 */
class RunningJumpListener : InteractionListener {
    override fun defineListeners() {
        for (jump in RunningJump.values()) {
            on(jump.id, IntType.SCENERY, "jump-over") { player, node ->
                if (!canUseShortcut(player, jump.level)) return@on true
                val route = jump.route(player.location)
                val trapped = jump == RunningJump.TAVERLEY
                val failed = trapped && AgilityHandler.hasFailed(player, 1, 0.1)

                forceMoveShortcut(player, route.start, route.takeoff, Animation(Animations.IC_RUNNING_1995), route.direction, 30) {
                    if (trapped) playAudio(player, Sounds.JUMP_2461)
                    if (failed) {
                        playAudio(player, Sounds.FLOOR_SPIKES_1383)
                        playAudio(player, Sounds.JUMP_BLADES_2464)
                        animateScenery(node.asScenery(), 1111)
                    }
                    forceMoveShortcut(player, route.takeoff, route.end, Animation(Animations.HUMAN_JUMP_HURDLE_1603), route.direction) {
                        if (jump == RunningJump.VARROCK) finishDiaryTask(player, DiaryType.VARROCK, 0, 5)
                        if (failed) {
                            player.impactHandler.disabledTicks = 0
                            impact(player, Random.nextInt(1, 7), ImpactHandler.HitsplatType.NORMAL)
                            sendMessage(player, "You trigger the trap as you jump over it.")
                        }
                    }
                }
                return@on true
            }
        }
    }
}
