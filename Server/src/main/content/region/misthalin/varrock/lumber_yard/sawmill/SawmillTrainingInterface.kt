package content.region.misthalin.varrock.lumber_yard.sawmill

import content.data.GameAttributes
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BOARD
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BENCH
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.CART
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.SIDE
import content.region.misthalin.varrock.lumber_yard.sawmill.BoardType.Companion.boards
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.world.map.Location

class SawmillTrainingInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(BOARD) { player, _, op, button, _, _ ->
            if (op != InterfaceOperation.OP1) return@onNative false
            when (button) {
                18 -> closeInterface(player)
                25, 34 -> {
                    closeInterface(player)
                    SawmillJob(player).accept(button == 25)
                }
                else -> return@onNative false
            }
            return@onNative true
        }
        onNative(BENCH) { player, _, op, button, _, _ ->
            if (button == 54 && op == InterfaceOperation.OP1) {
                closeInterface(player)
                return@onNative true
            }
            val cut = SawmillCut.values().firstOrNull { it.button == button } ?: return@onNative false
            val bench = getAttribute<Location?>(player, GameAttributes.SAWMILL_BENCH, null) ?: return@onNative false
            return@onNative quantity(player, op) {
                closeInterface(player)
                cut.start(player, bench, it)
            }
        }
        onClose(BENCH) { player, _ ->
            removeAttribute(player, GameAttributes.SAWMILL_BENCH)
            return@onClose true
        }
        onNative(CART) { player, _, op, button, _, _ ->
            if (button == 18 && op == InterfaceOperation.OP1) {
                closeInterface(player)
                return@onNative true
            }
            val type = boards.firstOrNull { it.withdraw == button } ?: return@onNative false
            if (op !in InterfaceOperation.OP1..InterfaceOperation.OP4) return@onNative false
            return@onNative quantity(player, op) { SawmillJob(player).transfer(type, it, false) }
        }
        onNative(SIDE, 0) { player, _, op, _, slot, id ->
            if (player.interfaceManager.opened?.id != CART) return@onNative false
            if (slot !in 0 until player.inventory.capacity() || player.inventory.get(slot)?.id != id) return@onNative false
            val type = boards.firstOrNull { it.item == id } ?: return@onNative false
            val quantityOperation = when (op) {
                InterfaceOperation.OP4 -> InterfaceOperation.OP5
                InterfaceOperation.OP5 -> InterfaceOperation.OP4
                else -> op
            }
            return@onNative quantity(player, quantityOperation) { SawmillJob(player).transfer(type, it, true) }
        }
        onClose(CART) { player, _ ->
            if (player.interfaceManager.singleTab?.id == SIDE) closeTabInterface(player)
            return@onClose true
        }
    }

    private fun quantity(player: Player, op: Int, action: (Int) -> Unit): Boolean {
        when (op) {
            InterfaceOperation.OP1 -> action(1)
            InterfaceOperation.OP2 -> action(5)
            InterfaceOperation.OP3 -> action(10)
            InterfaceOperation.OP4 -> {
                val source = player.interfaceManager.opened ?: return false
                sendAmountInput(player, "Enter the amount:") { amount ->
                    if (player.interfaceManager.opened === source) action(amount)
                }
            }
            InterfaceOperation.OP5 -> action(Int.MAX_VALUE)
            else -> return false
        }
        return true
    }
}
