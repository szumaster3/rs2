package core.game.node.entity.player.link.warning

import core.game.node.entity.player.Player

@FunctionalInterface
fun interface WarningAction {
    fun execute(player: Player?)
}
