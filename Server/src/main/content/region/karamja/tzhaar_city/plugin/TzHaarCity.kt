package content.region.karamja.tzhaar_city.plugin

import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneBuilder
import core.game.world.map.zone.ZoneRestriction
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Scenery

@Initializable
class TzHaarCity : MapZone("TzHaar City", true, ZoneRestriction.CANNON), Plugin<Any?> {

    override fun newInstance(arg: Any?): Plugin<Any?> {
        ZoneBuilder.configure(this)
        return this
    }

    override fun enter(e: Entity): Boolean {
        if (e is Player) {
            replaceTunnelEntrance(Location(2526, 5181), Direction.NORTH_WEST)
            replaceTunnelEntrance(Location(2476, 5213), Direction.NORTH)
        }
        return true
    }

    private fun replaceTunnelEntrance(location: Location, direction: Direction) {
        val tunnel = RegionManager.getObject(location.z, location.x, location.y, Scenery.TUNNEL_ENTRANCE_31221) ?: return
        val entrance = core.game.node.scenery.Scenery(Scenery.CAVE_ENTRANCE_31292, location, direction.toSceneryRotation())
        SceneryBuilder.replace(tunnel, entrance)
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any? = null

    override fun configure() {
        register(ZoneBorders(2369, 5054, 2549, 5188))
        // TzHaar City
        register(ZoneBorders.forRegion(10064))
        // TzHaar Library
        register(ZoneBorders.forRegion(9809))
    }
}
