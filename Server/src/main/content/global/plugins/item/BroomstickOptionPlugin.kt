package content.global.plugins.item

import content.data.GameAttributes
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.Items

/**
 * Handles interaction with broomstick.
 */
class BroomstickOptionPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles sweep interaction with broom.
         */

        on(Items.BROOMSTICK_14057, IntType.ITEM, "sweep") { player, _ ->
            lock(player, 3)
            visualize(player, Animations.SWEPT_PLAYER_SWEEP_10532, Graphics.SWEPT_PLAYER_SWEEP_SPOT_1866)
            return@on true
        }

        /*
         * Handles operate option.
         */

        on(Items.BROOMSTICK_14057, IntType.ITEM, "operate") { player, node ->
            if (!getAttribute(player, "broom-upgrade", false)) {
                sendMessage(player, "You don't yet know how to operate this item.")
                return@on true
            }

            if (player.isTeleBlocked) {
                sendMessage(player, "A magical force has stopped you from teleporting.")
                return@on true
            }

            val broom = node.asItem()
            fun canUseBroom() = !player.isTeleBlocked && getAttribute(player, "broom-upgrade", false) &&
                (isInInventorySlot(player, broom) || player.equipment[broom.slot] === broom)
            sendOptions(player, "Select an Option", "Teleport to Sorceress's Garden", "Cancel")
            addDialogueAction(player) { _, option ->
                when (option) {
                    2 -> {
                        closeInterface(player)
                        if (!canUseBroom()) return@addDialogueAction
                        lock(player, 3)
                        visualize(player, Animations.SWEPT_TELEPORT_TAKEOFF_10538, Graphics.SWEPT_TELEPORT_TAKEOFF_SPARKLES_1867)
                        val animDuration = animationDuration(Animation(Animations.SWEPT_TELEPORT_TAKEOFF_10538))
                        queueScript(player, animDuration, QueueStrength.SOFT) {
                            if (!canUseBroom() || !player.zoneMonitor.teleport(1, broom)) return@queueScript stopExecuting(player)
                            teleport(player, Location.create(2912, 5474, 0))
                            visualize(player, Animations.SWEPT_TELEPORT_LANDING_10537, Graphics.SWEPT_TELEPORT_TAKEOFF_SPARKLES_1867)
                            return@queueScript stopExecuting(player)
                        }
                    }
                    else -> {
                        closeInterface(player)
                        sendMessage(player, "You decide not to teleport.")
                    }
                }
            }

            return@on true
        }

        /*
         * Handles hetty enchant.
         */

        onUseWith(IntType.ITEM, Items.BROOM_OINTMENT_14062, Items.BROOMSTICK_14057) { player, used, broom ->

            val enchanted = player.getAttribute(GameAttributes.QUEST_SWEPT_AWAY_BROOM_POTION, false)
            val ointmentItem = used.asItem() ?: return@onUseWith true
            val ointmentSlot = ointmentItem.slot
            val vialItem = Item(Items.VIAL_229, 1)

            if (!enchanted) {
                if (isInInventorySlot(player, ointmentItem) && isInInventorySlot(player, broom.asItem())) {
                    replaceSlot(player, ointmentSlot, vialItem)
                    sendMessages(player, "You smear the broom ointment onto Maggie's broom and feel it tingle as the", "enchantment permeates the wood.")
                    setAttribute(player, GameAttributes.QUEST_SWEPT_AWAY_BROOM_POTION, true)
                } else {
                    sendMessage(player, "You do not have the broom ointment to do this.")
                }
            }

            return@onUseWith true
        }
    }
}
