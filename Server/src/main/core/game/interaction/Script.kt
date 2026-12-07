package core.game.interaction

import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.npc.NPC
import core.game.node.item.Item

typealias UseWithExecutor = (Player, Node, Node, Int) -> Boolean
typealias InteractExecutor = (Player, Node, Int) -> Boolean
typealias NpcInteractExecutor = (NPC, Node, Int) -> Boolean
typealias VoidExecutor = (Int) -> Boolean

enum class QueueStrength { WEAK, NORMAL, STRONG, SOFT }

open class Script<T> (val execution: T, val persist: Boolean) {
    var state: Int = 0
    var nextExecution = 0
}

class Interaction(execution: InteractExecutor, val distance: Int, persist: Boolean) : Script<InteractExecutor>(execution, persist)
class NpcInteraction(execution: NpcInteractExecutor, val distance: Int, persist: Boolean) : Script<NpcInteractExecutor>(execution, persist)
class UseWithInteraction(execution: UseWithExecutor, val distance: Int, persist: Boolean, val used: Node, val with: Node) : Script<UseWithExecutor>(execution, persist) {
    private val sourceId = used.id

    /**
     * Checks that the original selected item is still in the player's inventory or equipment.
     */
    fun hasSource(player: Player): Boolean {
        val item = used as? Item ?: return false
        return item.id == sourceId && item.amount > 0 &&
            (player.inventory[item.slot] === item || player.equipment[item.slot] === item)
    }
}
class QueuedScript(executor: VoidExecutor, val strength: QueueStrength, persist: Boolean) : Script<VoidExecutor>(executor, persist)
class QueuedUseWith(executor: UseWithExecutor, val strength: QueueStrength, persist: Boolean, val used: Node, val with: Node) : Script<UseWithExecutor>(executor, persist)