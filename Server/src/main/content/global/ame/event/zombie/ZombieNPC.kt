package content.global.ame.event.zombie

import content.global.ame.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the zombie npc.
 * @author Vexia
 */
class ZombieNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.EVILTREE_LEPRECHAUN_RUN_419) {

    override fun init() {
        super.init()
        this.transform(id)
        this.setAttribute("no-spawn-return", true)
        this.attack(player)
        sendChat("Braaaainssss!")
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
