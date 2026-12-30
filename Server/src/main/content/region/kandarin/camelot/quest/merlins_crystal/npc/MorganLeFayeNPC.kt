package content.region.kandarin.camelot.quest.merlins_crystal.npc

import content.data.GameAttributes
import core.api.poofClear
import core.api.removeAttribute
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import shared.consts.NPCs

class MorganLeFayeNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    var player: Player? = null
    private var finalized = false

    override fun construct(
        id: Int,
        location: Location?,
        vararg objects: Any?,
    ): AbstractNPC = MorganLeFayeNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.MORGAN_LE_FAYE_248)

    override fun tick() {
        super.tick()

        if (!finalized) {
            poofClear(this)
            finalized = true

            player ?: return
            removeAttribute(player!!, GameAttributes.TEMP_ATTR_MORGAN)
        }
    }
}
