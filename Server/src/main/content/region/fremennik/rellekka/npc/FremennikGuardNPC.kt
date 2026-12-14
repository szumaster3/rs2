package content.region.fremennik.rellekka.npc

import core.api.getWorldTicks
import core.api.sendChat
import core.game.node.entity.npc.AbstractNPC
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Handles the Fremennik Guard NPC.
 */
@Initializable
class FremennikGuardNPC : AbstractNPC {
    companion object {
        const val WATCH_SHOUTING = "fremennik:watch-shouting"
    }

    constructor() : super(NPCs.GUARD_5489, null, true)
    private constructor(id: Int, location: Location) : super(id, location)

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any?,
    ): AbstractNPC = FremennikGuardNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.GUARD_5489, NPCs.GUARD_5490)

    override fun tick() {
        if (!getAttribute(WATCH_SHOUTING, false)) {
            when (id) {
                NPCs.GUARD_5489 -> if (getWorldTicks() % 5 == 0) sendChat(this, "JATIZSO!")
                NPCs.GUARD_5490 -> if (getWorldTicks() % 8 == 0) sendChat(this, "NEITIZNOT!")
            }
        }
        super.tick()
    }
}
