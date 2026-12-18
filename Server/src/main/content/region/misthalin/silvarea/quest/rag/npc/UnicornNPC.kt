package content.region.misthalin.silvarea.quest.rag.npc

import content.region.misthalin.silvarea.quest.rag.RagAndBoneMan
import content.region.misthalin.silvarea.quest.rag.plugin.BoneBoiler
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

class UnicornNPC : NPCBehavior(*unicornIds) {
    companion object {
        private val unicornIds = intArrayOf(NPCs.UNICORN_89, NPCs.UNICORN_UPASS_987, NPCs.BLACK_UNICORN_133)
    }

    override fun onDropTableRolled(
        self: NPC,
        killer: Entity,
        drops: ArrayList<Item>,
    ) {
        super.onDropTableRolled(self, killer, drops)

        if (killer is Player && RagAndBoneMan.needsBone(killer, BoneBoiler.UNICORN_BONE)) {
            if (RandomFunction.roll(4)) {
                drops.add(Item(Items.UNICORN_BONE_7821))
            }
        }
    }
}
