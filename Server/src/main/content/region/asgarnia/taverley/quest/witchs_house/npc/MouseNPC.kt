package content.region.asgarnia.taverley.quest.witchs_house.npc

import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import shared.consts.NPCs

/**
 * Represents Mouse NPC in Witch's house.
 * @author Ethan Kyle Millard (March 15, 2020, 10:56 AM)
 */
class MouseNPC : AbstractNPC {

    var player: Player? = null
    private var endTime = 0

    constructor() : super(0, null)
    private constructor(id: Int, location: Location) : super(id, location) {
        endTime = (ticks + 4 / 0.6).toInt()
    }

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = MouseNPC(id, location)

    override fun handleTickActions() {
        super.handleTickActions()
        val owner = player
        if (owner == null || owner.getAttribute<Any?>("mouse_out") !== this ||
            ticks > endTime || !owner.isActive || owner.location.getDistance(getLocation()) > 8
        ) {
            clear()
        }
    }

    override fun clear() {
        val owner = player
        if (owner != null && owner.getAttribute<Any?>("mouse_out") === this) {
            owner.removeAttribute("mouse_out")
        }
        super.clear()
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MOUSE_901)
}
