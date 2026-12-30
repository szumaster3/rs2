package content.global.activity.evil_tree.timer

import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.timer.RSTimer

class EvilTreeBonusTimer : RSTimer(1, "eviltree:bonus", isSoft = true) {
    var ticksLeft = 0

    override fun run(entity: Entity): Boolean {
        if (entity !is Player || ticksLeft <= 0) return false
        return --ticksLeft > 0
    }
}