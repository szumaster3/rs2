package content.region.kandarin.east_ardougne.quest.hazeel_cult.npc

import content.data.Quests

import core.api.getAttribute
import core.api.isQuestInProgress
import core.api.produceGroundItem
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class AlomoneNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = AlomoneNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.ALOMONE_HAZEEL_CULTIST_891)

    override fun finalizeDeath(killer: Entity) {
        if (killer is Player) {
            if (isQuestInProgress(killer, Quests.HAZEEL_CULT.questName, 3, 4) &&
                getAttribute(killer, "hazeelcult:carnillean", false) &&
                !getAttribute(killer, "hazeelcult:mahjarrat", false)
            ) {
                produceGroundItem(killer, Items.CARNILLEAN_ARMOUR_2405, 1, this.location)
            }
        }
        super.finalizeDeath(killer)
    }
}
