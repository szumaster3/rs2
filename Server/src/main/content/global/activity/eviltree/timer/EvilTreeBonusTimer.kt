package content.global.activity.eviltree.timer

import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.timer.RSTimer
import core.tools.minutesToTicks

class EvilTreeBonusTimer : RSTimer(1, "eviltree:bonus", isSoft = true) {
    var ticksLeft = 0

    override fun run(entity: Entity): Boolean {
        if (entity !is Player || ticksLeft <= 0) return false
        when (--ticksLeft) {
            minutesToTicks(5) -> sendMessage(entity, "<col=f0f095>You have 5 minutes of your woodcutting bonus left.</col>")
            0 -> sendMessage(entity, "<col=FF0000>Your woodcutting bonus has run out!</col>")
        }
        return ticksLeft > 0
    }
}
