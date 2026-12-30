package content.region.kharidian_desert.al_kharid.quest.prince_ali_rescue.npc

import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import shared.consts.NPCs

/**
 * Represents the Lady Keli NPC.
 * @author 'Vexia
 */
class LadyKeliNPC(id: Int = 0, location: Location? = null, ) : AbstractNPC(id, location) {
    override fun construct(id: Int, location: Location, vararg objects: Any, ): AbstractNPC = LadyKeliNPC(id, location)

    override fun isHidden(player: Player): Boolean = super.isHidden(player) || player.getAttribute("keli-gone", 0) > ticks

    override fun getIds(): IntArray = ID

    override fun getWalkRadius(): Int = 2

    companion object {
        private val ID = intArrayOf(NPCs.LADY_KELI_919)
    }
}
