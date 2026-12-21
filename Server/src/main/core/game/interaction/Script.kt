package core.game.interaction

import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.npc.NPC
import core.game.node.item.Item

typealias UseWithExecutor = (Player, Node, Node, Int) -> Boolean
typealias InteractExecutor = (Player, Node, Int) -> Boolean
typealias NpcInteractExecutor = (NPC, Node, Int) -> Boolean
typealias VoidExecutor = (Int) -> Boolean

/**
 * Cancellation and execution rules for server scripts.
 * WEAK, NORMAL and STRONG wait while the entity is delayed.
 * Unlike the modern OSRS queue, SOFT does not close interfaces in this revision.
 * Reference: https://osrs-docs.com/docs/mechanics/queues/
 */
enum class QueueStrength {
    /**
     * Cancelled by another action or by the presence of a STRONG script.
     */
    WEAK,

    /**
     * Cancelled by another action; survives STRONG and does not wait for modal interfaces.
     */
    NORMAL,

    /**
     * Cancels WEAK scripts and closes interfaces before execution.
     * Ordinary action cancellation cannot remove it.
     */
    STRONG,

    /**
     * Executes even during entity delays, without closing interfaces or cancelling scripts.
     * Ordinary action cancellation cannot remove it.
     */
    SOFT
}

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
class QueuedScript(
    executor: VoidExecutor,
    val strength: QueueStrength,
    persist: Boolean,
) : Script<VoidExecutor>(executor, persist) {
    internal var onEnd: (() -> Unit)? = null
}
class QueuedUseWith(executor: UseWithExecutor, val strength: QueueStrength, persist: Boolean, val used: Node, val with: Node) : Script<UseWithExecutor>(executor, persist) {
    internal val targetContext = (with as? NPC)?.interactionContext
}
