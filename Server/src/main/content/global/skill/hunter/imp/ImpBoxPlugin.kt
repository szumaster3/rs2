package content.global.skill.hunter.imp

import core.api.*
import core.game.component.CloseEvent
import core.game.component.Component
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

class ImpBoxPlugin : InteractionListener, InterfaceListener {
    private data class DepositView(val component: Component, var box: Item)

    companion object {
        private const val VIEW_KEY = "imp-box-deposit"
        private const val INTERFACE = Components.BANK_DEPOSIT_IMP_478
        private const val INSTRUCTIONS = 13
        private const val ITEM_LAYER   = 14
        private val FILLED_BOXES = intArrayOf(Items.IMP_IN_A_BOX_2_10027, Items.IMP_IN_A_BOX_1_10028)

        internal fun open(player: Player, box: Item) {
            if (box.id !in FILLED_BOXES || player.inventory[box.slot] !== box || !isInCombat(player)) return

            val component = player.interfaceManager.open(Component(INTERFACE)) ?: return
            setAttribute(player, VIEW_KEY, DepositView(component, box))
            component.closeEvent = CloseEvent { viewer, _ ->
                removeAttribute(viewer, VIEW_KEY)
                viewer.interfaceManager.restoreTabs()
                true
            }
            player.interfaceManager.removeAllTabs()
            val settings = IfaceSettingsBuilder().enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP2).build()
            player.packetDispatch.sendIfaceSettings(settings, ITEM_LAYER, INTERFACE, 0, player.inventory.capacity() - 1)
            sendInstructions(player, box)
            // 478:14 runs imp_bank_setup on updates to inventory 93.
            player.inventory.refresh()
        }

        private fun sendInstructions(player: Player, box: Item) {
            val remaining = if (box.id == Items.IMP_IN_A_BOX_2_10027) "up to 2 items or stacks" else "1 more item or stack"
            sendString(player, "Select an item or stack of items to deposit.<br>You can deposit $remaining.", INTERFACE, INSTRUCTIONS)
        }

        private fun isInCombat(player: Player): Boolean {
            if (!player.inCombat()) return true
            sendMessage(player, "You can't do this while in combat.")
            return false
        }

        private fun deposit(player: Player, box: Item, item: Item): Item? {
            val inventory = player.inventory
            val nextBoxId = when (box.id) {
                Items.IMP_IN_A_BOX_2_10027 -> Items.IMP_IN_A_BOX_1_10028
                Items.IMP_IN_A_BOX_1_10028 -> Items.MAGIC_BOX_10025
                else -> return null
            }
            val boxSlot = box.slot
            val itemSlot = item.slot
            if (inventory[boxSlot] !== box || box.amount != 1 || inventory[itemSlot] !== item ||
                item.amount <= 0 || !isInCombat(player)) return null

            val bankId = if (item.definition.isUnnoted) item.id else item.noteChange
            if (bankId in FILLED_BOXES || bankId == Items.MAGIC_BOX_10025 || !player.bank.canAdd(item)) {
                sendMessage(player, "A magical force prevents you from banking this item.")
                return null
            }
            val banked = Item(bankId, item.amount, item.charge)
            if (!player.bank.canAdd(banked) || !player.bank.hasSpaceFor(banked)) {
                sendMessage(player, "The imp can't send that item to your bank.")
                return null
            }

            if (!inventory.remove(item, itemSlot, false)) return null
            if (!player.bank.add(banked, false)) {
                inventory.replace(item, itemSlot)
                sendMessage(player, "The imp can't send that item to your bank.")
                return null
            }

            inventory.replace(Item(nextBoxId), boxSlot, false)
            val nextBox = inventory[boxSlot]
            player.bank.update()
            inventory.update()
            return nextBox
        }
    }

    override fun defineListeners() {

        on(FILLED_BOXES, IntType.ITEM, "bank") { player, node ->
            open(player, node.asItem())
            return@on true
        }

        on(FILLED_BOXES, IntType.ITEM, "talk-to") { player, node ->
            val box = node.asItem()
            if (player.inventory[box.slot] !== box) return@on true
            val dialogue = if (box.id == Items.IMP_IN_A_BOX_2_10027) ImpDialogue(box) else ImpDialogueExtension(box)
            openDialogue(player, dialogue)
            return@on true
        }

        onUseWithWildcard(IntType.ITEM, { used, target -> used in FILLED_BOXES || target in FILLED_BOXES }) { player, used, target ->
            val box = (if (used.id in FILLED_BOXES) used else target).asItem()
            val item = (if (used.id in FILLED_BOXES) target else used).asItem()
            val session = player.session
            runWorldTask {
                if (player.session === session) deposit(player, box, item)
            }
            return@onUseWithWildcard true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(INTERFACE, ITEM_LAYER) { player, component, operation, _, slot, itemId ->
            val view = getAttribute<DepositView?>(player, VIEW_KEY, null) ?: return@onNative true
            val box = view.box
            if (view.component !== component || component.isHidden || player.inventory[box.slot] !== box) return@onNative true
            val item = player.inventory[slot]?.takeIf { it.id == itemId } ?: return@onNative true
            when (operation) {
                InterfaceOperation.OP1 -> {
                    val session = player.session
                    runWorldTask {
                        if (player.session !== session || player.interfaceManager.getComponent(INTERFACE) !== component ||
                            component.isHidden || getAttribute<DepositView?>(player, VIEW_KEY, null) !== view ||
                            view.box !== box || player.inventory[slot] !== item) return@runWorldTask

                        val nextBox = deposit(player, box, item) ?: return@runWorldTask
                        if (nextBox.id == Items.MAGIC_BOX_10025) {
                            player.interfaceManager.close(component)
                        } else {
                            view.box = nextBox
                            sendInstructions(player, nextBox)
                        }
                    }
                }
                InterfaceOperation.OP2 -> sendMessage(player, item.definition.examine)
            }
            return@onNative true
        }
    }
}
