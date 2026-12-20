package content.region.karamja.npc

import content.data.Quests
import content.data.GameAttributes

import core.api.getAttribute
import core.api.getVarbit
import core.api.isQuestComplete
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Handles behavior for Giant Ant Worker and Soldier NPCs.
 *
 * In the Jade Vine Maze, these ants can drop body parts
 * only before and during the returning clarence mini-quest
 * each part has a 1/16 drop chance, and they drop in a set order.
 */
class GiantAntWorkerNPC : NPCBehavior(NPCs.ROOTS_GIANT_ANT_WORKER_6379, NPCs.ROOTS_GIANT_ANT_SOLDIER_6380) {

    companion object {
        private val BODY_PARTS = listOf(
            Items.HAND_11763,
            Items.FOOT_11764,
            Items.TORSO_11765,
            Items.LEFT_ARM_11766,
            Items.RIGHT_ARM_11767,
            Items.LEFT_LEG_11768,
            Items.RIGHT_LEG_11769
        )
    }

    override fun onDropTableRolled(self: NPC, killer: Entity, drops: ArrayList<Item>) {
        super.onDropTableRolled(self, killer, drops)

        if (killer !is Player) return

        if (self.location.regionId != 11566)// JADE_VINE_MAZE
            return
        if (!isQuestComplete(killer, Quests.THE_HAND_IN_THE_SAND.questName)) return
        if (getAttribute(killer, GameAttributes.RETURNING_CLARENCE_COMPLETE, false) ||
            getVarbit(killer, Vars.VARBIT_MINIQUEST_RETURNING_CLARENCE_PROGRESS_4054) == 1) return

        val nextPart = BODY_PARTS.firstOrNull { part ->
            !killer.inventory.contains(part, 1) && !killer.bank.contains(part, 1)
        } ?: return
        if (RandomFunction.roll(16)) drops.add(Item(nextPart))
    }
}
