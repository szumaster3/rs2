package content.global.plugins.inter.with_npc

import core.api.inBorders
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class CiderOnForesterPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.NPC, Items.CIDER_5763, NPCs.MAN_1, NPCs.MAN2_2, NPCs.MAN3_3, NPCs.WOMAN_4, NPCs.WOMAN2_5) { player, _, target ->
            val npc = target as? NPC ?: return@onUseWith false
            if (!inBorders(player, 2689, 3488, 2700, 3498) || !inBorders(npc, 2689, 3488, 2700, 3498)) return@onUseWith false
            openDialogue(player, npc.id, npc, Item(Items.CIDER_5763))
            true
        }
    }
}
