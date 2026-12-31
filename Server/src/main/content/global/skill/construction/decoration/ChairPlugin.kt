package content.global.skill.construction.decoration

import content.data.GameAttributes
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.plugin.Initializable
import core.plugin.Plugin

/**
 * Handles the sit-on interaction for chairs and benches in the poh.
 */
@Initializable
class ChairPlugin : OptionHandler() {

    override fun newInstance(arg: Any?): Plugin<Any> {
        for (chair in Chairs.values()) {
            SceneryDefinition.forId(chair.objectId).handlers["option:sit-on"] = this
        }
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as? Scenery ?: return false
        val chair = Chairs.fromId(scenery.id) ?: return false

        val diagonal = scenery.type == 11
        val animID = chair.anim + if (diagonal) 1 else 0
        val sitAnimID = chair.sitAnim
        val location = scenery.location

        forceMove(player, player.location, location, 0, 30, scenery.direction.opposite, sitAnimID) {
            player.pulseManager.run(object : Pulse(1, player) {
                private var seated = false

                override fun pulse(): Boolean {
                    if (player.location != location) return true
                    if (!seated) {
                        seated = true
                        player.locks.lockInteractions(600_000)
                        setAttribute(player, GameAttributes.CON_SEAT, if (diagonal) 2 else 1)
                        animate(player, animID)
                        registerLogoutListener(player, GameAttributes.CON_SEAT) { stop() }
                    } else if (animationFinished(player)) {
                        animate(player, animID)
                    }
                    return false
                }

                override fun stop() {
                    if (!isRunning) return
                    super.stop()
                    if (!seated) return
                    seated = false
                    removeAttribute(player, GameAttributes.CON_SEAT)
                    unlock(player)
                    clearLogoutListener(player, GameAttributes.CON_SEAT)
                    if (player.isPlaying && player.location == location) {
                        animate(player, animID + 2)
                    }
                }
            })
        }
        return true
    }
}
