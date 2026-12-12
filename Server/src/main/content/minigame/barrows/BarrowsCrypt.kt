package content.minigame.barrows

import core.api.sendMessage
import core.game.global.action.DigAction
import core.game.global.action.DigSpadeHandler.register
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager.getTeleportLocation
import shared.consts.NPCs
import shared.consts.Scenery as Objects

/**
 * @author Emperor
 */
enum class BarrowsCrypt(val npcId: Int, val sarcophagusId: Int, val enterLocation: Location, val exitLocation: Location, val tunnelReturn: Location) {
    AHRIM(NPCs.BARROWS_AHRIM_2025, Objects.SARCOPHAGUS_6821, Location.create(3557, 9703, 3), Location.create(3565, 3289, 0), Location.create(3555, 9697, 3)),
    DHAROK(NPCs.BARROWS_DHAROK_2026, Objects.SARCOPHAGUS_6771, Location.create(3556, 9718, 3), Location.create(3575, 3298, 0), Location.create(3554, 9713, 3)),
    GUTHAN(NPCs.BARROWS_GUTHAN_2027, Objects.SARCOPHAGUS_6773, Location.create(3534, 9704, 3), Location.create(3577, 3283, 0), Location.create(3538, 9702, 3)),
    KARIL(NPCs.BARROWS_KARIL_2028, Objects.SARCOPHAGUS_6822, Location.create(3546, 9684, 3), Location.create(3565, 3276, 0), Location.create(3550, 9681, 3)),
    TORAG(NPCs.BARROWS_TORAG_2029, Objects.SARCOPHAGUS_6772, Location.create(3568, 9683, 3), Location.create(3553, 3283, 0), Location.create(3569, 9684, 3)),
    VERAC(NPCs.BARROWS_VERAC_2030, Objects.SARCOPHAGUS_6823, Location.create(3578, 9706, 3), Location.create(3557, 3298, 0), Location.create(3573, 9704, 3));

    val index: Int get() = ordinal

    fun openSarcophagus(player: Player, scenery: Scenery) {
        sendMessage(player, "You don't find anything.")
        val location = getTeleportLocation(scenery.location.transform(Direction.SOUTH_WEST), scenery.sizeX + 1, scenery.sizeY + 1)
        BarrowsEncounters.spawnBrother(player, this, location)
    }

    private fun enter(player: Player) {
        sendMessage(player, "You've broken into a crypt!")
        player.properties.teleportLocation = enterLocation
    }

    companion object {
        fun registerDigSites() {
            for (crypt in values()) {
                val action: DigAction =
                    object : DigAction {
                        override fun run(player: Player?) {
                            if (player != null) crypt.enter(player)
                        }
                    }
                val base = crypt.exitLocation
                for (x in -2..2) {
                    for (y in -2..2) {
                        register(base.transform(x, y, 0), action)
                    }
                }
            }
        }

        fun getCrypt(index: Int): BarrowsCrypt = values()[index]
    }
}
