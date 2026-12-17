package content.global.plugins.iface

import content.global.random.event.CostumeReward
import content.global.random.event.genie.GenieNPC
import core.api.*
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components
import shared.consts.Items

class RandomEventGiftInterface : InteractionListener, InterfaceListener {
    override fun defineListeners() {
        on(intArrayOf(Items.RANDOM_EVENT_GIFT_6183, Items.RANDOM_EVENT_GIFT_14664), ITEM, "open") { player, node ->
            val gift = node.asItem()
            if (CostumeReward.fromGift(gift) == null) {
                sendMessage(player, "This gift has no costume reward assigned to it.")
                return@on true
            }
            if (player.interfaceManager.openComponent(ID) != null) {
                setAttribute(player, GIFT, gift)
                val options = arrayOfNulls<Item>(28)
                options[CASH] = Item(Items.COINS_995, CASH_AMOUNT)
                options[XP_ITEM] = Item(Items.LAMP_2528)
                // The costume row uses a sprite rather than the container's item model.
                options[COSTUME] = Item(Items.COINS_995)
                PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, -1, -2, 307, options, false))
            }
            true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(ID) { player, _ ->
            val choose = IfaceSettingsBuilder().enableOptions(OP1, OP10).build()
            val confirm = IfaceSettingsBuilder().enableOption(OP1).build()
            for (slot in intArrayOf(CASH, XP_ITEM, COSTUME)) {
                sendIfaceSettings(player, choose, 15, ID, slot * 7, slot * 7)
                sendIfaceSettings(player, confirm, 26, ID, slot, slot)
            }
            true
        }
        onNative(ID, 15) { player, _, operation, _, slot, _ ->
            if (slot != CASH * 7 && slot != XP_ITEM * 7 && slot != COSTUME * 7) return@onNative false
            if (gift(player) == null) return@onNative false
            when (operation) {
                OP1 -> setAttribute(player, SELECTION, slot / 7)
                OP10 -> sendMessage(player, when (slot / 7) {
                    COSTUME -> "Save a point towards a costume from Iffie in Varrock."
                    XP_ITEM -> itemDefinition(Items.LAMP_2528).examine
                    else -> "A cash reward."
                })
                else -> return@onNative false
            }
            true
        }
        onNative(ID, 26) { player, _, operation, _, slot, _ ->
            if (operation != OP1 || (slot != CASH && slot != XP_ITEM && slot != COSTUME) || getAttribute(player, SELECTION, -1) != slot) return@onNative false
            val gift = gift(player) ?: return@onNative false
            val reward = CostumeReward.fromGift(gift) ?: return@onNative false
            if (slot == COSTUME && reward.points(player) >= reward.cap) {
                sendMessage(player, "You have already saved the maximum number of points for this outfit. Please choose another reward.")
                return@onNative true
            }
            if (!player.inventory.remove(gift, gift.slot, true)) return@onNative false
            if (slot == COSTUME) {
                reward.setPoints(player, reward.points(player) + 1)
                sendMessage(player, "You have saved a costume point.")
            } else if (slot == CASH) {
                addItemOrDrop(player, Items.COINS_995, CASH_AMOUNT)
            }
            closeInterface(player)
            if (slot == XP_ITEM) GenieNPC.giveGiftLamp(player)
            true
        }
        onNative(ID, 14) { player, _, operation, _, _, _ ->
            if (operation != OP1) return@onNative false
            closeInterface(player)
            true
        }
        onClose(ID) { player, _ ->
            removeAttribute(player, GIFT)
            removeAttribute(player, SELECTION)
            true
        }
    }

    private fun gift(player: Player): Item? {
        if (!player.interfaceManager.hasMainComponent(ID)) return null
        val item = getAttribute<Item?>(player, GIFT, null) ?: return null
        return item.takeIf { it.slot in 0 until player.inventory.capacity() && player.inventory[it.slot] === it }
    }

    companion object {
        private const val ID = Components.AME_REWARDS_202
        private const val CASH = 0
        private const val XP_ITEM = 10
        private const val COSTUME = 27
        private const val CASH_AMOUNT = 500
        private const val GIFT = "random-event:gift-selection"
        private const val SELECTION = "random-event:gift-choice"
    }
}
