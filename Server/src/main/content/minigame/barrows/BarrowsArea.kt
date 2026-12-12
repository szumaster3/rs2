package content.minigame.barrows

import core.api.MapArea
import core.api.TickListener
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction

/**
 * Handles area events and periodic effects within Barrows.
 */
class BarrowsArea : MapArea, TickListener {
    private val players = LinkedHashSet<Player>()

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(BarrowsSession.BORDERS)

    override fun getRestrictions(): Array<ZoneRestriction> = arrayOf(ZoneRestriction.FOLLOWERS)

    override fun areaEnter(entity: Entity) {
        if (entity is Player && players.add(entity)) BarrowsSession.enter(entity)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity is Player && players.remove(entity)) BarrowsSession.leave(entity, logout)
    }

    override fun entityStep(entity: Entity, location: Location, lastLocation: Location) {
        if (entity is Player && BarrowsSession.isInside(location)) BarrowsLayout.updateTunnelState(entity, location)
    }

    override fun tick() {
        for (player in players.toList()) {
            if (player.isActive && BarrowsSession.isInside(player.location)) {
                BarrowsLayout.updateTunnelState(player, player.location)
                if (BarrowsSession.isLooted(player) && BarrowsEffects.hasOverlay(player)) {
                    BarrowsEffects.closeOverlay(player)
                }
                BarrowsEffects.tick(player)
            }
        }
    }
}
