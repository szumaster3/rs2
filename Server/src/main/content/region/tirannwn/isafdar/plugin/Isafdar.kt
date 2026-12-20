package content.region.tirannwn.isafdar.plugin

import core.api.MapArea
import core.api.impact
import core.api.sendMessage
import core.api.teleport
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders

/**
 * Handles Isafdar area.
 * @authors downthecrop (original IsafdarZone)
 */
class Isafdar : MapArea {
    private val leafTrapPit = Location(2336, 9656, 0)
    private val wireTraps   = arrayOf(Location(2215, 3154, 0), Location(2220, 3153, 0), Location(2285, 3188, 0))
    private val leafTraps   = arrayOf(Location(2274, 3174, 0))
    private val stickTraps  = arrayOf(Location(2236, 3181, 0), Location(2201, 3169, 0), Location(2276, 3163, 0))

    override fun defineAreaBorders(): Array<ZoneBorders> =
        (leafTraps + stickTraps + wireTraps).map { ZoneBorders(it, it) }.toTypedArray()

    override fun areaEnter(entity: Entity) {
        if (entity is Player) {
            if (leafTraps.contains(entity.location)) {
                sendMessage(entity, "You fall through and onto some spikes.")
                impact(entity, 1, ImpactHandler.HitsplatType.NORMAL)
                teleport(entity,leafTrapPit, TeleportManager.TeleportType.INSTANT)
            } else if (stickTraps.contains(entity.location)) {
                sendMessage(entity, "You set off the trap as you pass.")
                impact(entity, 1, ImpactHandler.HitsplatType.NORMAL)
            } else if (wireTraps.contains(entity.location)) {
                sendMessage(entity, "You snag the trip wire as you step over it.")
                impact(entity, 1, ImpactHandler.HitsplatType.NORMAL)
            }
        }
    }

}
