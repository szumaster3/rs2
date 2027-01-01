package content.region.misthalin.varrock.lumber_yard.sawmill

import content.data.GameAttributes
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.LOG
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.PLANK
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.OVERLAY
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BOARD
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BENCH
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.CART
import content.region.misthalin.varrock.lumber_yard.sawmill.BoardType.Companion.boards
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction

class SawmillTrainingArea : MapArea {
    companion object {
        internal val sawmillWoodIds = intArrayOf(LOG, PLANK, *boards.map { it.item }.toIntArray())

        private val floor = arrayOf(
            ZoneBorders(3315, 3489, 3326, 3503, 0, true),
            ZoneBorders(3313, 3495, 3314, 3501, 0, true),
            ZoneBorders(3312, 3489, 3314, 3494, 0, true)
        )
        internal fun insideMill(player: Player) = insideMill(player.location)
        internal fun insideMill(location: Location) = floor.any { it.insideBorder(location) }
    }

    override fun defineAreaBorders() = floor
    override fun getRestrictions() = arrayOf(ZoneRestriction.FIRES, ZoneRestriction.FOLLOWERS, ZoneRestriction.MEMBERS)

    override fun areaEnter(entity: Entity) {
        if (entity !is Player || getAttribute(entity, GameAttributes.SAWMILL_IN_AREA, false)) return
        setAttribute(entity, GameAttributes.SAWMILL_IN_AREA, true)
        SawmillJob(entity).refresh()
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity !is Player) return
        if (!logout && insideMill(entity)) return
        removeAttribute(entity, GameAttributes.SAWMILL_IN_AREA)
        entity.inventory.removeAll(sawmillWoodIds)
        if (logout) return
        if (entity.interfaceManager.overlay?.id == OVERLAY) closeOverlay(entity)
        when (entity.interfaceManager.opened?.id) {
            BOARD, CART, BENCH -> closeInterface(entity)
        }
    }
}
