package content.region.islands.braindeath.npc

import core.api.registerTimer
import core.api.spawnTimer
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.system.timer.impl.Disease
import core.tools.RandomFunction
import shared.consts.NPCs

class FeverSpiderNPC : NPCBehavior(NPCs.DEAL_FEVER_SPIDERS1_2850) {
    override fun beforeAttackFinalized(
        self: NPC,
        victim: Entity,
        state: BattleState,
    ) {
        super.beforeAttackFinalized(self, victim, state)
        if (RandomFunction.roll(10)) {
            registerTimer(victim, spawnTimer<Disease>())        }
    }
}
