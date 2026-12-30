package content.region.misthalin.silvarea.quest.rag_and_bone_man.npc

import content.region.misthalin.silvarea.quest.rag_and_bone_man.RagAndBoneMan
import content.region.misthalin.silvarea.quest.rag_and_bone_man.plugin.BoneBoiler
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

class GiantBatNPC : NPCBehavior(*giantBatIds) {
    companion object {
        private val giantBatIds =
            intArrayOf(
                NPCs.BAT_78,
                NPCs.NON_COMBAT_BAT_1005,
                NPCs.AGILITYARENA_NON_COMBAT_BAT_2482,
                NPCs.OLAF2_GIANT_BAT_3711,
            )
    }

    override fun onDropTableRolled(
        self: NPC,
        killer: Entity,
        drops: ArrayList<Item>,
    ) {
        super.onDropTableRolled(self, killer, drops)

        if (killer is Player && RagAndBoneMan.needsBone(killer, BoneBoiler.GIANT_BAT_WING)) {
            if (RandomFunction.roll(4)) {
                drops.add(Item(Items.GIANT_BAT_WING_7827))
            }
        }
    }
}
