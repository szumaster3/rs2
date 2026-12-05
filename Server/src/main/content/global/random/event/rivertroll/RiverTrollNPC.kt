package content.global.random.event.rivertroll

import content.global.random.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the river troll npc.
 * @author Vexia
 */
class RiverTrollNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.MACRO_RIVERTROLLGUARDIAN_8646) {

    override fun init() {
        super.init()
        this.attack(player)
        sendChat("Fishies be mine, leave dem fishies!")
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
