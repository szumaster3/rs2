package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import core.api.getAttribute
import core.api.setAttribute
import core.api.poofClear
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import shared.consts.NPCs

class ScarabNPC : NPCBehavior(NPCs.SCARAB_SWARM_1969) {
    override fun tick(self: NPC): Boolean {
        if (DeathTask.isDead(self) || getAttribute(self, "deserttreasure:disappearing", false)) return false
        val clearTime = getAttribute(self, "deserttreasure:clear-time", 0)
        if (clearTime > 100) {
            setAttribute(self, "deserttreasure:disappearing", true)
            self.properties.combatPulse.stop()
            poofClear(self)
            return false
        }
        setAttribute(self, "deserttreasure:clear-time", clearTime + 1)
        return true
    }
}