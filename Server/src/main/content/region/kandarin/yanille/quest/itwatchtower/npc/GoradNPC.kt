package content.region.kandarin.yanille.quest.itwatchtower.npc

import content.data.Quests
import content.data.GameAttributes

import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Gorad NPC.
 *
 * # Relations
 * - [Watchtower Quest][content.region.kandarin.yanille.quest.itwatchtower.Watchtower]
 */
@Initializable
class GoradNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {
    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = GoradNPC(id, location)

    override fun finalizeDeath(killer: Entity?) {
        val player = killer as? Player ?: return super.finalizeDeath(killer)

        if (getQuestStage(player, Quests.WATCHTOWER.questName) in 2..9 &&
            getAttribute(player, GameAttributes.WATCHTOWER_GORAD_TOOTH, false) &&
            !getAttribute(player, GameAttributes.WATCHTOWER_RELIC_2, false) &&
            hasAnItem(player, Items.OGRE_TOOTH_2377).container == null) {
            sendItemDialogue(player, Items.OGRE_TOOTH_2377, "He's dropped a tooth; I'll keep that!")

            if (freeSlots(player) == 0) {
                produceGroundItem(player, Items.OGRE_TOOTH_2377, 1, location)
            } else {
                addItem(player, Items.OGRE_TOOTH_2377, 1)
            }

            sendMessage(player, "Gorad has gone.")
        }

        super.finalizeDeath(killer)
    }

    override fun getIds(): IntArray = ID

    companion object {
        private val ID = intArrayOf(NPCs.GORAD_856)
    }
}