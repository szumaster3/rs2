package content.global.random.event.rockgolem

import content.global.random.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the rock golem NPC.
 * @author Vexia
 */
class RockGolemNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.MACRO_GOLEMGUARDIAN_8648) {

    override fun init() {
        super.init()
        this.attack(player)
        sendChat("Raarrrgghh! Flee human!")
        this.isRespawn = false
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
    }

    override fun tick() {
        super.tick()
        if (!this.inCombat())
            this.attack(player)
    }

    override fun talkTo(npc: NPC) {
        // Empty
    }
}
