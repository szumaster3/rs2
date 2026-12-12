package content.minigame.barrows

import core.api.getVarp
import core.api.setVarp
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.Vars

/**
 * Player-specific catacomb layout, entrance and tunnel visibility.
 * @author Emperor (original Barrows activity)
 */
internal object BarrowsLayout {
    private enum class Entrance(bit: Int, x: Int, y: Int) {
        NORTH_WEST(6, 3534, 9711),
        NORTH_EAST(7, 3568, 9711),
        SOUTH_WEST(8, 3534, 9677),
        SOUTH_EAST(9, 3568, 9677);

        val mask = 1 shl bit
        val location = Location.create(x, y, 0)
    }

    private val ENTRANCE_MASK = Entrance.values().fold(0) { mask, entrance -> mask or entrance.mask }
    private val LAYOUTS = intArrayOf(55328769, 2867201, 44582944, 817160, 537688072, 40763408, 44320784, 23478274)
    private val CENTER_MASK = CryptDoorway.centralDoors.fold(0) { mask, doorway -> mask or doorway.mask }
    private val TUNNEL_BORDERS = arrayOf(
        ZoneBorders(3532, 9665, 3570, 9671),
        ZoneBorders(3575, 9676, 3570, 9671),
        ZoneBorders(3575, 9676, 3581, 9714),
        ZoneBorders(3534, 9718, 3570, 9723),
        ZoneBorders(3523, 9675, 3528, 9712),
        ZoneBorders(3541, 9711, 3545, 9712),
        ZoneBorders(3558, 9711, 3562, 9712),
        ZoneBorders(3568, 9701, 3569, 9705),
        ZoneBorders(3551, 9701, 3552, 9705),
        ZoneBorders(3534, 9701, 3535, 9705),
        ZoneBorders(3541, 9694, 3545, 9695),
        ZoneBorders(3558, 9694, 3562, 9695),
        ZoneBorders(3568, 9684, 3569, 9688),
        ZoneBorders(3551, 9684, 3552, 9688),
        ZoneBorders(3534, 9684, 3535, 9688),
        ZoneBorders(3541, 9677, 3545, 9678),
        ZoneBorders(3558, 9677, 3562, 9678),
    )

    fun refresh(player: Player) {
        val current = getVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452)
        if (findEntrance(current) == null || Integer.bitCount(current and CENTER_MASK) != 3) {
            shuffle(player)
        } else {
            setVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452, current, true)
        }
        updateTunnelState(player, player.location)
    }

    fun shuffle(player: Player, preserveEntrance: Boolean = false) {
        val current = getVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452)
        val currentLayout = current and ENTRANCE_MASK.inv()
        val layout = LAYOUTS.filter { it != currentLayout }.random()
        val entrance = (if (preserveEntrance) findEntrance(current) else null) ?: Entrance.values().random()
        setVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452, layout or entrance.mask, true)
    }

    /**
     * Re-randomizes the layout (keeping the entrance) so that the given doorway is locked
     * and another central doorway is the open one.
     */
    fun lockDoorway(player: Player, doorway: CryptDoorway) {
        val current = getVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452)
        val layout = LAYOUTS.filter { (it and doorway.mask) != 0 }.randomOrNull()
        if (layout == null) {
            shuffle(player, true)
            return
        }
        val entrance = findEntrance(current) ?: Entrance.values().random()
        setVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452, layout or entrance.mask, true)
    }

    fun entrance(player: Player): Location? =
        findEntrance(getVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452))?.location

    private fun findEntrance(layout: Int): Entrance? =
        Entrance.values().firstOrNull { it.mask == (layout and ENTRANCE_MASK) }

    fun updateTunnelState(player: Player, location: Location) {
        val state = if (location.z == 0 && TUNNEL_BORDERS.any { it.insideBorder(location) }) 3 else 0
        if (getVarp(player, Vars.VARP_BARROWS_TUNNEL_STATE_1270) != state) {
            setVarp(player, Vars.VARP_BARROWS_TUNNEL_STATE_1270, state)
        }
    }
}
