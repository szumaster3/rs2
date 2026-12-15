package content.global.skill.agility.courses.brimhaven

import content.global.skill.agility.shortcuts.crossCourseObstacle
import content.global.skill.agility.AgilityHandler
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.MovementHook
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Emperor
 */
class PressurePad : MovementHook {

    override fun handle(e: Entity, dest: Location): Boolean {
        val dir = e.direction
        val player = e as Player
        val start = dest.transform(-dir.stepX, -dir.stepY, 0)
        e.lock(5)
        if (e.isPlayer()) {
            e.logoutListeners["pressure-pad"] = { p: Player ->
                p.location = start
                Unit
            }
        }
        Pulser.submit(
            object : Pulse(3, e) {
                override fun pulse(): Boolean {
                    Graphics.send(Graphics.create(Gfx.ROCKFALL_2_271), dest)
                    if (AgilityHandler.hasFailed(player, 20, 0.25)) {
                        if (player.getSkills().getLevel(Skills.AGILITY) < 20) {
                            player.packetDispatch.sendMessage(
                                "You need an Agility of at least 20 to get past this trap!",
                            )
                        }
                        var hit = player.getSkills().lifepoints / 12
                        if (hit < 2) {
                            hit = 2
                        }
                        AgilityHandler.failWalk(
                                player,
                                1,
                                player.location,
                                start,
                                start,
                                Animation.create(Animations.AGILITYARENA_PLAYER_SPIKEDBACK_1114),
                                10,
                                hit,
                                "You were hit by some falling rocks!",
                                direction = dir,
                            )
                    } else {
                        crossCourseObstacle(
                            player,
                            -1,
                            dest,
                            dest.transform(dir.stepX shl 1, dir.stepY shl 1, 0),
                            Animation.create(Animations.AGILITYARENA_DIVE_PLAYER_1115),
                            20,
                            26.0,
                            null,
                        )
                    }
                    player.logoutListeners.remove("pressure-pad")
                    return true
                }
            },
        )
        return false
    }
}
