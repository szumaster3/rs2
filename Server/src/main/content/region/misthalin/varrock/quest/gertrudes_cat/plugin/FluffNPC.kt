package content.region.misthalin.varrock.quest.gertrudes_cat.plugin

import content.data.Quests

import core.api.getQuestStage
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class FluffNPC(id: Int = 0, location: Location? = null, ) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any, ): AbstractNPC = FluffNPC(id, location)

    override fun isHidden(player: Player): Boolean {
        if (getQuestStage(player, Quests.GERTRUDES_CAT.questName) < 20) {
            return true
        }
        return player.getAttribute("hidefluff", 0L) > System.currentTimeMillis()
    }

    override fun getIds(): IntArray = ID

    companion object {
        private val ID = intArrayOf(NPCs.VC_GERTRUDESCAT_2997)
    }
}
