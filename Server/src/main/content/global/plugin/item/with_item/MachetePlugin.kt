package content.global.plugin.item.with_item

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.player.Player
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds
import kotlin.collections.iterator

class MachetePlugin : InteractionListener {

    private val macheteIDs = intArrayOf(
        Items.MACHETE_975,
        Items.OPAL_MACHETE_6313,
        Items.JADE_MACHETE_6315,
        Items.RED_TOPAZ_MACHETE_6317
    )

    private val skewerStick = Items.SKEWER_STICK_6305

    private val thatchMap = mapOf(
        Items.THATCH_SPAR_LIGHT_6281 to "thatch spar light",
        Items.THATCH_SPAR_MED_6283 to "thatch spar medium",
        Items.THATCH_SPAR_DENSE_6285 to "thatch spar dense"
    )

    override fun defineListeners() {
        for ((thatchId, name) in thatchMap) {
            onUseWith(IntType.ITEM, macheteIDs, thatchId) { player, used, with ->
                handleThatch(player, used, with, name)
                return@onUseWith true
            }
        }
    }

    private fun handleThatch(player: Player, machete: Node, thatch: Node, typeName: String) {
        val amount = RandomFunction.random(3, 6)
        if (amountInInventory(player, skewerStick) > Int.MAX_VALUE - amount) {
            sendMessage(player, "You can't hold that many skewer sticks.")
            return
        }
        val success = inventoryTransaction(player) {
            removeFromSlot(thatch.asItem())
            addItem(skewerStick, amount)
        }
        if (!success) return
        animate(player, getAnimation(machete))
        playAudio(player, Sounds.TBCU_PREPARE_WOOD_1274)
        sendMessage(player, "You slice the $typeName into skewer sticks")
    }

    private fun getAnimation(machete: Node): Int {
        return when (machete.asItem().id) {
            Items.MACHETE_975 -> Animations.TBW_CLEANUP_PLAYER_PREPARE_WOOD_2389
            Items.OPAL_MACHETE_6313 -> Animations.TBW_CLEANUP_PLAYER_PREPARE_WOOD_OPAL_2429
            Items.JADE_MACHETE_6315 -> 6430
            Items.RED_TOPAZ_MACHETE_6317 -> Animations.TBW_CLEANUP_PLAYER_PREPARE_WOOD_REDTOPAZ_2431
            else -> Animations.TBW_CLEANUP_PLAYER_PREPARE_WOOD_2389
        }
    }
}
