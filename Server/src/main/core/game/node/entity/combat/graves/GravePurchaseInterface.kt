package core.game.node.entity.combat.graves

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

class GravePurchaseInterface : InterfaceListener {
    val BUTTON_CONFIRM = 34
    val AVAILABLE_GRAVES_BITFIELD = 0xFFF
    private val availableGraveVarbit = Vars.VARBIT_IFACE_GRAVE_DISPLAY_4191
    private val currentGraveVarbit = Vars.VARBIT_CURRENT_GRAVE_4190

    override fun defineInterfaceListeners() {
        onOpen(Components.GRAVESTONE_SHOP_652) { player, component ->
            val userType = GraveController.getGraveType(player).ordinal
            setVarbit(player, availableGraveVarbit, AVAILABLE_GRAVES_BITFIELD)
            setVarbit(player, currentGraveVarbit, userType)
            component.afterOpen = {
                val settings = IfaceSettingsBuilder().enableOption(InterfaceOperation.OP1).build()
                player.packetDispatch.sendIfaceSettings(settings, BUTTON_CONFIRM, Components.GRAVESTONE_SHOP_652, 0, GraveType.values().lastIndex)
            }
            return@onOpen true
        }

        onNative(Components.GRAVESTONE_SHOP_652, BUTTON_CONFIRM) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            val selectedType = GraveType.values().getOrNull(slot) ?: return@onNative false
            val userType = GraveController.getGraveType(player)
            val activeGrave = GraveController.activeGraves[player.details.uid]

            if (activeGrave != null) {
                sendDialogue(player, "You cannot change graves while you have a grave active.")
                return@onNative true
            }

            if (selectedType == userType) {
                sendDialogue(player, "You already have that gravestone!")
                return@onNative true
            }

            val cost = selectedType.cost
            val requirement = selectedType.prerequisite

            if (!requirement.isNullOrEmpty() && !isQuestComplete(player, requirement)) {
                sendDialogue(player, "That gravestone requires completion of $requirement.")
                return@onNative true
            }

            if (selectedType != GraveType.MemorialPlaque && amountInInventory(player, Items.COINS_995) < cost) {
                sendDialogue(player, "You do not have enough coins to afford that gravestone.")
                return@onNative true
            }

            if (selectedType == GraveType.MemorialPlaque || removeItem(player, Item(Items.COINS_995, cost))) {
                GraveController.updateGraveType(player, selectedType)
                sendDialogue(player, "Your grave has been updated.")
            }

            closeInterface(player)
            return@onNative true
        }
    }
}
