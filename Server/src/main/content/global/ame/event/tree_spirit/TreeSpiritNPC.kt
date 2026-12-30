package content.global.ame.event.tree_spirit

import content.global.ame.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the Tree Spirit event whilst cutting trees.
 * @author Splinter
 */
class TreeSpiritNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.TREE_SPIRIT_4470) {

    override fun init() {
        super.init()
        this.transform(id)
        this.setAttribute("no-spawn-return", true)
        this.attack(player)
        sendChat("Leave these woods and never return!")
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
