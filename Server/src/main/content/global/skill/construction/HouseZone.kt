package content.global.skill.construction

import content.data.GameAttributes
import content.global.skill.construction.decoration.menagerie.MenageriePetNPC
import content.global.skill.construction.decoration.menagerie.MenageriePets
import core.api.*
import core.game.interaction.Option
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.map.RegionManager.forId
import core.game.world.map.RegionManager.removeRegion
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneRestriction
import core.game.world.map.zone.ZoneType
import shared.consts.Items

/**
 * @author Emperor
 */
class HouseZone(private val house: HouseManager) :
    MapZone("poh-zone$house", true, ZoneRestriction.RANDOM_EVENTS) {
    private var previousRegion = -1
    private var previousDungeon = -1
    private var residentOwner: Player? = null
    private var residentRegion = -1

    override fun configure() {
        unregisterOldRegions()
        setZoneType(ZoneType.P_O_H.id)
        registerRegion(house.houseRegion.id)

        house.dungeonRegion?.let {
            registerRegion(it.id)
        }
        residentOwner?.let {
            MenageriePets.refresh(it)
            residentRegion = house.houseRegion.id
        }
    }

    private fun unregisterOldRegions() {
        if (previousRegion != -1) {
            unregisterRegion(previousRegion)
        }
        if (previousDungeon != -1) {
            unregisterRegion(previousDungeon)
        }
    }

    override fun enter(e: Entity): Boolean {
        if (e is Player) {

            if (house == e.houseManager) {
                previousRegion = house.houseRegion.id
                previousDungeon = house.dungeonRegion?.id ?: -1
                if (residentOwner !== e || residentRegion != house.houseRegion.id) {
                    MenageriePets.refresh(e)
                    residentOwner = e
                    residentRegion = house.houseRegion.id
                }
            }
            registerLogoutListener(e, "houselogout") { p ->
                if (contains(p.location) || isViewingPortal(p)) {
                    house.location.exitLocation?.let { p.location = it }
                }
                clearHouseAttributes(p)
                if (house == p.houseManager) {
                    MenageriePets.clear(p)
                    residentOwner = null
                    residentRegion = -1
                }
            }
        }
        return super.enter(e)
    }

    override fun death(e: Entity, killer: Entity): Boolean {
        if (e is Player) {
            HouseManager.leave(e)
            return true
        }

        return super.death(e, killer)
    }

    override fun leave(e: Entity, logout: Boolean): Boolean {
        if (e !is Player) {
            return true
        }

        val player = e

        if (!logout) {
            if (isViewingPortal(player)) return false
            if (contains(player.location) || contains(player.properties.teleportLocation)) return true
        }

        clearLogoutListener(player, "houselogout")
        clearHouseAttributes(player)
        removeItems(player)

        if (house == player.houseManager) {
            MenageriePets.clear(player)
            residentOwner = null
            residentRegion = -1

            house.expelGuests(player)

            val removeHouse = previousRegion
            val removeDungeon = previousDungeon

            submitWorldPulse(object : Pulse(2) {
                override fun pulse(): Boolean {

                    val region = forId(removeHouse)
                    val dungeon = if (removeDungeon != -1)
                        forId(removeDungeon)
                    else null

                    removeRegion(removeHouse)
                    unregisterRegion(removeHouse)
                    region.flagInactive()

                    if (removeDungeon != -1) {
                        removeRegion(removeDungeon)
                        unregisterRegion(removeDungeon)
                        dungeon?.flagInactive()
                    }

                    return true
                }
            })
        }

        return true
    }

    override fun interact(e: Entity, target: Node, option: Option): Boolean {
        if (e is Player && target is MenageriePetNPC) {
            when (option.name.lowercase()) {
                "pick-up" -> {
                    MenageriePets.withdraw(e, target)
                    return true
                }
                "talk-to", "talk", "interact" -> {
                    if (target.location.regionId == house.houseRegion?.id) {
                        MenageriePets.interact(e, target)
                    }
                    return true
                }
            }
        }
        return super.interact(e, target, option)
    }

    private fun contains(location: Location?): Boolean {
        val region = location?.regionId ?: return false
        return region == house.houseRegion?.id || region == house.dungeonRegion?.id
    }

    private fun isViewingPortal(player: Player): Boolean =
        getAttribute<HouseManager?>(player, GameAttributes.POH_PORTAL, null) === house &&
            getAttribute(player, GameAttributes.CON_GAZE_INTO, false)

    private fun clearHouseAttributes(player: Player) {
        if (getAttribute<HouseManager?>(player, GameAttributes.POH_PORTAL, null) !== house) return

        val originalLocation = getAttribute<Location?>(player, GameAttributes.ORIGINAL_LOCATION, null)
        if (originalLocation == house.location.exitLocation || contains(originalLocation)) {
            removeAttribute(player, GameAttributes.ORIGINAL_LOCATION)
        }
        removeAttributes(player, GameAttributes.POH_PORTAL, GameAttributes.CON_GAZE_INTO)
    }

    private fun removeItems(player: Player) {
        for (item in Items.KETTLE_7688..Items.CHEFS_DELIGHT_7755) {
            removeAll(player, item, Container.INVENTORY)
            removeAll(player, item, Container.BoB)
        }
    }
}
