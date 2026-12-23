package content.region.kandarin.plugin.combat_training_camp

import core.api.MapArea
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.world.map.zone.ZoneBorders

class CombatTrainingCamp : MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> =
        arrayOf(ZoneBorders(2521, 3369, 2533, 3377, 0, true))

    companion object {
        val CAGE_AREA = ZoneBorders(2523, 3373, 2533, 3377, 0, true)

        fun isCagedOgre(entity: Entity?): Boolean =
            entity is NPC && entity.id == 2801 && CAGE_AREA.insideBorder(entity)

        fun blocksAmmoRecovery(attacker: Entity, victim: Entity?): Boolean =
            isCagedOgre(victim) && !CAGE_AREA.insideBorder(attacker)
    }
}
