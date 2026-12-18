package content.region.misthalin.silvarea.npc

import content.data.Quests

import core.api.getQuestStage
import core.api.hasAnItem
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
class MonkOfZamorakNPC : NPCBehavior(*MONK_NPCS) {

    companion object {
        private val MONK_NPCS = intArrayOf(
            NPCs.PRIESTPERILEVILMONK1_1044,
            NPCs.PRIESTPERILEVILMONK2_1045,
            NPCs.PRIESTPERILEVILMONK3_1046
        )
    }

    override fun onDropTableRolled(
        self: NPC,
        killer: Entity,
        drops: ArrayList<Item>,
    ) {
        super.onDropTableRolled(self, killer, drops)
        if (killer is Player) {
            if (getQuestStage(killer, Quests.PRIEST_IN_PERIL.questName) in 13..14 &&
                self.location.regionId == Location(3410, 3489, 0).regionId &&
                hasAnItem(killer, Items.GOLDEN_KEY_2944, Items.IRON_KEY_2945).container == null) {
                GroundItemManager.create(Item(Items.GOLDEN_KEY_2944, 1), self.location, killer)
            }
        }
    }
}
