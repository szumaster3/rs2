package content.global.ame.event.swarm

import content.global.ame.RandomEventNPC
import core.api.playGlobalAudio
import core.api.utils.WeightBasedTable
import core.game.node.entity.npc.NPC
import core.tools.minutesToTicks
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Handles the swarm npc.
 * @author Zerken
 */
class SwarmNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.MACRO_SWARM_411) {
    override fun init() {
        super.init()
        this.setAttribute("no-spawn-return", true)
        this.attack(player)
        playGlobalAudio(this.location, Sounds.SWARM_APPEAR_818)
        this.ticksLeft = minutesToTicks(60)
    }

    override fun tick() {
        super.tick()
        if (!this.inCombat())
            this.attack(player)
    }

    override fun talkTo(npc: NPC) {
    }
}
