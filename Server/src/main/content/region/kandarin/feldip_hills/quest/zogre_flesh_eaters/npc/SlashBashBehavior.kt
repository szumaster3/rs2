package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.npc

import core.api.applyDisease
import core.api.getOrStartTimer
import core.api.registerTimer
import core.api.spawnTimer
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.system.timer.impl.Disease
import core.tools.RandomFunction
import shared.consts.NPCs

class SlashBashBehavior : NPCBehavior(NPCs.ZOGRE_SLASH_BASH_2060) {

    override fun onCreation(self: NPC) {
        self.task.undead = true
    }

    override fun beforeAttackFinalized(self: NPC, victim: Entity, state: BattleState) {
        super.beforeAttackFinalized(self, victim, state)
        if (victim is Player) {
            val disease = getOrStartTimer<Disease>(victim, 25)
            disease.hitsLeft = 25
        }
    }
}