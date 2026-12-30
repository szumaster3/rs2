package content.region.kandarin.seers_village.quest.elemental_workshop_1

import content.data.Quests
import content.region.kandarin.seers_village.quest.elemental_workshop_1.plugin.EWUtils
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders

/**
 * Restores the operational workshop after Elemental Workshop I.
 */
class EWZone : MapArea {
    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(ZoneBorders(2688, 9862, 2744, 9920))

    override fun areaEnter(entity: Entity) {
        if (entity !is Player || !isQuestComplete(entity, Quests.ELEMENTAL_WORKSHOP_I.questName)) return
        for (bit in intArrayOf(EWUtils.LEFT_WATER_CONTROL_STATE, EWUtils.RIGHT_WATER_CONTROL_STATE,
            EWUtils.WATER_WHEEL_STATE, EWUtils.FURNACE_STATE, EWUtils.BELLOWS_STATE)) {
            setVarbit(entity, bit, 1, true)
        }
    }
}
