package content.region.troll_country.god_wars_dungeon

import core.api.MapArea
import core.api.setAttribute
import core.game.component.Component
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.zone.ZoneBorders
import core.tools.RandomFunction
import shared.consts.Components

/**
 * Handles the freezing effects of the Ice Path.
 *
 * @author Emperor
 */
class IcePath : MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(
        ZoneBorders(2821, 3712, 2940, 3839).apply {
            addException(ZoneBorders(2821, 3712, 2838, 3745))
        }
    )

    override fun areaEnter(entity: Entity) {
        if (entity !is Player) return

        entity.interfaceManager.openOverlay(Component(Components.SNOW_OVERLAY_370))

        val pulse = object : Pulse(10, entity) {
            override fun pulse(): Boolean {
                if (entity.locks.isMovementLocked()) return false

                entity.settings.updateRunEnergy(100.0)
                entity.impactHandler.manualHit(entity, 1, HitsplatType.NORMAL)

                var skill = RandomFunction.randomize(7)
                if (skill == 3 || skill == 5) {
                    skill++
                }

                entity.skills.updateLevel(skill, -1, 0)
                return false
            }
        }

        setAttribute(entity, "ice_path_pulse", pulse)
        GameWorld.Pulser.submit(pulse)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity !is Player) return

        entity.interfaceManager.closeOverlay()

        val pulse = entity.getAttribute<Pulse>("ice_path_pulse")
        if (pulse != null) {
            pulse.stop()
            entity.removeAttribute("ice_path_pulse")
        }
    }
}