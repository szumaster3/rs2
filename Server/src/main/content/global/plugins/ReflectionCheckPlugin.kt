package content.global.plugins

import core.api.LoginListener
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.net.packet.ReflectionCheck

class ReflectionCheckPlugin : LoginListener {
    override fun login(player: Player) {
        if (player.isArtificial) return
        // Wait a few ticks so the game session is fully set up.
        GameWorld.Pulser.submit(object : Pulse(5) {
            override fun pulse(): Boolean {
                ReflectionCheck.send(player)
                return true
            }
        })
    }
}
