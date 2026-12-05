package content.global.plugins.iface

import content.global.random.event.CostumeReward
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext

class ClaimRewardInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(ID) { player, _ ->
            // CS2 checks the bank as well as inventory and equipment for owned pieces.
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, -1, -2, 95, player.bank, false))
            for (reward in rewards) reward.sync(player)
            val mask = IfaceSettingsBuilder().enableOptions(OP1, OP10).build()
            for (reward in rewards) {
                val start = reward.ordinal * 10 + 1
                val end = (start..start + 6).last { reward.itemAt(it) != null }
                sendIfaceSettings(player, mask, LIST, ID, start, end)
            }
            true
        }
        onNative(ID, LIST) { player, _, operation, _, slot, itemId ->
            if (!player.interfaceManager.hasMainComponent(ID) || slot !in 1..43) return@onNative false
            val reward = rewards.getOrNull(slot / 10) ?: return@onNative false
            val item = reward.itemAt(slot) ?: return@onNative false
            if (itemId != item) return@onNative false
            when (operation) {
                OP1 -> reward.claim(player, item)
                OP10 -> sendMessage(player, ItemDefinition.forId(item).examine)
                else -> return@onNative false
            }
            true
        }
        onNative(ID, 14) { player, _, operation, _, _, _ ->
            if (operation != OP1) return@onNative false
            closeInterface(player)
            true
        }
    }

    companion object {
        const val ID = 201
        private const val LIST = 15
        private val rewards = CostumeReward.values()
    }
}
