package content.global.skill.gather.woodcutting

import content.data.skill.SkillingTool
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.scenery.Scenery

/**
 * Handles woodcutting actions started by quest and item interactions.
 *
 * @author Ceikry
 */
class WoodcuttingTask(player: Player, private val tree: Scenery) : SkillingTask<Scenery>(
    player, tree,
    cycleTicks = Woodcutting.INTERVAL + 1,
    processDelay = Woodcutting.INTERVAL,
    resetAnimation = true,
    interactionRange = -1,
) {
    private lateinit var resource: WoodcuttingNode
    private lateinit var tool: SkillingTool

    override fun canStart(): Boolean {
        resource = WoodcuttingNode.forId(tree.id) ?: return false
        return !resource.isVine
    }

    override fun canContinue(): Boolean {
        tool = Woodcutting.getUsableAxe(player, resource, tree) ?: return false
        return true
    }

    override fun onStart() = Woodcutting.start(player, resource)

    override fun playAnimation() = Woodcutting.swing(player, tree, resource, tool)

    override fun process() = Woodcutting.chop(player, tree, resource, tool)
}
