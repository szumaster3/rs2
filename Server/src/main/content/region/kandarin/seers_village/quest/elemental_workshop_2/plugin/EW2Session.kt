package content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin

import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncCart
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncCogs
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncCrane
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncFan
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncSteamPress
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncTank
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.syncTankDoor
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.toInstance
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.ZoneBorders

/**
 * Handles an instanced Elemental Workshop II session.
 */

class EW2Session(val player: Player? = null) : MapArea {

    companion object {
        const val EW2_REGION = 7760
        private const val ATTR_EW2_SESSION = "ew2-session"
        private const val ATTR_EW2_LOGOUT = "ew2-logout"
    }

    lateinit var region: DynamicRegion
    lateinit var base: Location

    override fun defineAreaBorders(): Array<ZoneBorders> {
        return emptyArray()
    }

    fun start(loc: Location) {
        val p = player ?: return
        if (getAttribute<EW2Session?>(p, ATTR_EW2_SESSION, null) != null) return

        region = DynamicRegion.create(EW2_REGION)
        base = region.baseLocation

        zone.register(getRegionBorders(region.id))
        setAttribute(p, ATTR_EW2_SESSION, this)

        // logout listener returns player to the EW1 workshop
        registerLogoutListener(p, ATTR_EW2_LOGOUT) {
            val session = getAttribute<EW2Session?>(p, ATTR_EW2_SESSION, null) ?: return@registerLogoutListener
            p.location = Location(2719, 9892, 0)
            p.locks.unlockTeleport()
            session.cleanup(p)
        }

        syncCrane(p)
        syncCart(p)
        syncSteamPress(p)
        syncTank(p)
        syncTankDoor(p)
        syncFan(p)
        syncCogs(p)

        val startLoc = toInstance(p, loc)

        teleport(p, startLoc)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity is Player && !logout) {
            val session = getAttribute<EW2Session?>(entity, ATTR_EW2_SESSION, null) ?: return
            session.cleanup(entity)
        }
    }

    fun cleanup(p: Player) {
        if (getAttribute<EW2Session?>(p, ATTR_EW2_SESSION, null) !== this) return
        removeAttribute(p, ATTR_EW2_SESSION)
        clearLogoutListener(p, ATTR_EW2_LOGOUT)
        zone.unregister(getRegionBorders(region.id))
        findLocalNPCs(base.transform(33, 35, 2), 32)
            .filter { it.location.regionId == region.id && it.id in EW2Plugin.jigCartStates }
            .forEach { it.clear() }
        region.clear()
    }
}