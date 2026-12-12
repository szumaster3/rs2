package content.global.plugins.iface

import core.api.getAttribute
import core.api.openDialogue
import core.api.removeAttribute
import core.api.setAttribute
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.tools.RandomFunction
import shared.consts.Components
import shared.consts.Items

/**
 * Represents the puppy interface plugin.
 * @author Ceikry
 */
class PuppyInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onClose(Components.LORE_BUYDOG_668) { player, _ ->
            removeAttribute(player, SHOP_OWNER_ATTRIBUTE)
            return@onClose true
        }
        onNative(Components.LORE_BUYDOG_668) { player, component, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1 || player.interfaceManager.opened !== component) return@onNative false
            val index = when (buttonID) {
                8 -> 0
                3 -> 1
                4 -> 2
                5 -> 3
                6 -> 4
                7 -> 5
                else -> return@onNative false
            }
            val owner = getAttribute<NPC?>(player, SHOP_OWNER_ATTRIBUTE, null) ?: return@onNative false
            if (!player.interfaceManager.close()) return@onNative true
            val itemId = PUPPIES[index][RandomFunction.random(PUPPIES[index].size)]
            openDialogue(
                player,
                owner.id,
                owner,
                NAMES[index],
                itemId
            )
            return@onNative true
        }
    }

    companion object {
        private const val SHOP_OWNER_ATTRIBUTE = "puppy-interface:shop-owner"

        fun open(player: Player, owner: NPC) {
            val component = Component(Components.LORE_BUYDOG_668)
            if (player.interfaceManager.open(component) === component) {
                setAttribute(player, SHOP_OWNER_ATTRIBUTE, owner)
            }
        }

        private val NAMES = arrayOf("labrador", "bulldog", "dalmatian", "greyhound", "terrier", "sheepdog")

        private val PUPPIES = arrayOf(
            arrayOf(
                Items.LABRADOR_PUPPY_12516,
                Items.LABRADOR_PUPPY_12708,
                Items.LABRADOR_PUPPY_12710
            ),
            arrayOf(
                Items.BULLDOG_PUPPY_12522,
                Items.BULLDOG_PUPPY_12720,
                Items.BULLDOG_PUPPY_12722
            ),
            arrayOf(
                Items.DALMATIAN_PUPPY_12518,
                Items.DALMATIAN_PUPPY_12712,
                Items.DALMATIAN_PUPPY_12714
            ),
            arrayOf(
                Items.GREYHOUND_PUPPY_12514,
                Items.GREYHOUND_PUPPY_12704,
                Items.GREYHOUND_PUPPY_12706
            ),
            arrayOf(
                Items.TERRIER_PUPPY_12512,
                Items.TERRIER_PUPPY_12700,
                Items.TERRIER_PUPPY_12702
            ),
            arrayOf(
                Items.SHEEPDOG_PUPPY_12520,
                Items.SHEEPDOG_PUPPY_12716,
                Items.SHEEPDOG_PUPPY_12718
            )
        )
    }
}
