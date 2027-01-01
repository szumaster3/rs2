package content.global.plugin.item.with_scenery

import content.data.skill.SkillingTool
import content.global.skill.gather.woodcutting.Woodcutting
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.game.interaction.IntType
import core.game.interaction.InteractionListener

class HatchetPlugin : InteractionListener {
    override fun defineListeners() {
        for (hatchet in SkillingTool.hatchetIds) {
            defineUseWith(IntType.SCENERY, hatchet, *WoodcuttingNode.chopIds, persistent = true) { player, _, tree, state ->
                Woodcutting.handle(player, tree, state)
            }
        }
    }
}
