package content.global.plugin.item.with_npc

import core.api.inventoryTransaction
import content.global.skill.prayer.Bones
import core.api.getItemName
import core.api.sendChat
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class BonesOnStrayDogPlugin : InteractionListener {
    val bones = Bones.array
    val dogs = intArrayOf(NPCs.MYQ3_DOG_STRAY_01_4766, NPCs.MYQ3_DOG_STRAY_02_4767, NPCs.DOG_STRAY_5917, NPCs.DOG_STRAY2_5918)

    override fun defineListeners() {
        /*
         * Handles using bones on stray dogs.
         */

        onUseWith(IntType.NPC, bones, *dogs) { player, used, with ->
            used as Item
            with as NPC
            var woof = "Woof"
            if (inventoryTransaction(player) { removeFromSlot(used) }) {
                sendMessage(player, "You feed the ${with.name.lowercase()} your ${getItemName(used.id).lowercase()}.")
                when (used.id) {
                    Items.BURNT_BONES_528 -> {
                        sendMessage(player, "The dog looks at you, disappointed, but takes the bones anyway.")
                        woof = "Woof..."
                    }

                    Items.FAYRG_BONES_4830, Items.RAURG_BONES_4832, Items.OURG_BONES_4834 -> {
                        sendMessage(player, "The dog looks at you, confused, but takes the bones anyway.")
                        woof = "Woof..?"
                    }

                    Items.BABYDRAGON_BONES_534, Items.BIG_BONES_532 -> {
                        sendMessage(player, "The dog seems to be very happy.")
                        woof = "Woof!"
                    }

                    Items.WYVERN_BONES_6812, Items.DRAGON_BONES_536, Items.DAGANNOTH_BONES_6729 -> {
                        sendMessage(player, "The dog seems to be extremely overjoyed.")
                        woof = "WOOF!"
                    }
                }
                sendChat(with, woof)
            }
            return@onUseWith true
        }
    }
}
