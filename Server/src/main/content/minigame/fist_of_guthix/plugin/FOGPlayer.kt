package content.minigame.fist_of_guthix.plugin

import core.game.node.entity.player.Player

/**
 * @author Vexia
 */
class FOGPlayer(
    val player: Player,
    val target: FOGPlayer,
) {
    var isHunted = false
    var charges = 0

    fun switchRoles() {
        isHunted = !isHunted
    }

    fun incrementCharges(increment: Int) {
        charges += increment
    }
}
