package core.net.packet

import core.api.LoginListener
import core.game.node.entity.player.Player

class ReflectionCheckPlugin : LoginListener {
    override fun login(player: Player) {
        ReflectionCheck.send(player)
    }
}