package content.global.random.event.shade

import content.global.random.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the shade npc.
 * @author Vexia
 */
class ShadeNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.MACRO_SHADEGUARDIAN_8645) {

    override fun init() {
        super.init()
        this.setAttribute("no-spawn-return", true)
        this.attack(player)
        sendChat("Leave this place!")
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
    }

    override fun tick() {
        super.tick()
        if (!this.inCombat())
            this.attack(player)
    }

    override fun talkTo(npc: NPC) {}
}
