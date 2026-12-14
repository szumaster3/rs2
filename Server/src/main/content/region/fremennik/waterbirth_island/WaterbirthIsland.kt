package content.region.fremennik.waterbirth_island

import core.api.MapArea
import core.api.closeOverlay
import core.api.inBorders
import core.api.openOverlay
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import shared.consts.Components

class WaterbirthIsland : MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(ISLAND)

    override fun areaEnter(entity: Entity) {
        if (entity is Player) showSnow(entity)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity is Player && entity.interfaceManager.overlay?.id == Components.SNOW_OVERLAY_370) {
            closeOverlay(entity)
        }
    }

    companion object {
        private val ISLAND = ZoneBorders(2487, 3711, 2565, 3776, 0, true)

        fun showSnow(player: Player) {
            if (inBorders(player, ISLAND) && player.interfaceManager.overlay == null) {
                openOverlay(player, Components.SNOW_OVERLAY_370)
            }
        }
    }
}
