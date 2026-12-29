package content.global.ame.event.pirate_lock

import content.global.ame.RandomEventNPC
import core.api.openDialogue
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Handles the capn hand npc.
 * @author Vexia
 */
class CapnHandNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.CAPN_HAND_2539) {
    private var attackDelay = 0
    private val forceChat = arrayOf("I got treasure here, ${player.username}!", "Heave to, missus ${player.name}!")

    private var timeLeft = 0

    override fun init() {
        super.init()
        sendChat(forceChat.random())
    }

    override fun talkTo(npc: NPC) {
        openDialogue(player, CapnHandDialogue(0), this.asNpc())
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
    }
}
