package core.game.diary

import core.api.inBorders
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders

class DiaryAreaTask(
    val zoneBorders: ZoneBorders,
    val diaryLevel: DiaryLevel,
    val taskId: Int,
    private val condition: ((Player) -> Boolean)? = null,
) {
    fun isSatisfied(player: Player): Boolean =
        inBorders(player, zoneBorders) && (condition?.invoke(player) ?: true)
}
