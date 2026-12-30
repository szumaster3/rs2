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

class BearNPC : NPCBehavior(*bearIds) {
    companion object {
        private val bearIds =
            intArrayOf(
                NPCs.BROWNBEAR_105,
                NPCs.DARKBEAR_106,
                NPCs.REGICIDE_DARKBEAR_1195,
                NPCs.REGICIDE_DARKBEAR_CUB1_1196,
                NPCs.REGICIDE_DARKBEAR_CUB2_1197,
                NPCs.BROWNBEAR_CUB_1_1326,
                NPCs.BROWNBEAR_CUB_2_1327,
            )
    }

    override fun onDropTableRolled(
        self: NPC,
        killer: Entity,
        drops: ArrayList<Item>,
    ) {
        super.onDropTableRolled(self, killer, drops)

        if (killer is Player && RagAndBoneMan.needsBone(killer, BoneBoiler.BEAR_RIBS)) {
            if (RandomFunction.roll(4)) {
                drops.add(Item(Items.BEAR_RIBS_7815))
            }
        }
    }
}
