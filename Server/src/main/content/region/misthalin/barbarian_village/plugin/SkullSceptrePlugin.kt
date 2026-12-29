package content.region.misthalin.barbarian_village.plugin

import content.data.GameAttributes
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.TeleportManager
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.Items

/**
 * @author 'Vexia (original SkullSceptreOption)
 * @author 'Vexia
 * @author 'Vexia (original SkullSceptreDialogue)
 */
class SkullSceptrePlugin : InteractionListener {

    override fun defineListeners() {
        on(Items.SKULL_SCEPTRE_9013, IntType.ITEM, "invoke", "divine", "operate") { player, node ->
            val option = getUsedOption(player)
            val charge = getCharge(node)
            val chargeCost = if (player.achievementDiaryManager.armour >= 0) 100 else 200

            fun notEnoughCharges(): Boolean {
                if (charge < 1) {
                    sendMessage(player, "You don't have enough charges left.")
                    return true
                }
                return false
            }

            when (option) {
                "invoke", "operate" -> {
                    if (hasTimerActive(player, GameAttributes.TELEBLOCK_TIMER)) {
                        sendMessage(player, "A magical force has stopped you from teleporting.")
                        return@on true
                    }

                    val item = node.asItem()
                    val container = when {
                        inInventory(player, item) -> player.inventory
                        player.equipment[item.slot] === item -> player.equipment
                        else -> null
                    }
                    if (container == null) {
                        sendMessage(player, "You need to have the sceptre in your equipment or inventory to use it.")
                        return@on true
                    }

                    if (notEnoughCharges()) return@on true

                    if (charge <= chargeCost) {
                        if (!container.remove(item, item.slot, true)) return@on true
                        sendMessage(player, "Your staff crumbles to dust as you use its last charge.")
                    } else {
                        setCharge(item, charge - chargeCost)
                    }

                    lock(player, 7)
                    submitIndividualPulse(player, object : Pulse(1, player) {
                        var tick = 0
                        override fun pulse(): Boolean {
                            when (tick++) {
                                0 -> visualize(
                                    player,
                                    Animations.SKULL_SCEPTER_TELEPORT_REWORK_9601,
                                    core.game.world.update.flag.context.Graphics(Graphics.SKULL_SCEPTER_TELEPORT_REWORK_SPOTANIM_1683, 100)
                                )

                                6 -> {
                                    teleport(player, Location.create(3081, 3421, 0), TeleportManager.TeleportType.INSTANT)
                                    return true
                                }
                            }
                            return false
                        }
                    })

                }

                "divine" -> {
                    if (notEnoughCharges()) return@on true
                    sendMessage(player, "Concentrating deeply, you divine that the sceptre has ${(charge + chargeCost - 1) / chargeCost} charges left.")
                }
            }

            return@on true
        }

        onUseWith(IntType.ITEM, Items.LEFT_SKULL_HALF_9008, Items.RIGHT_SKULL_HALF_9007) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                replaceItem(with.asItem(), Item(Items.STRANGE_SKULL_9009, 1))
            }
            if (success) {
                sendItemDialogue(player, Items.STRANGE_SKULL_9009, "The two halves of the skull fit perfectly.")
            }
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.BOTTOM_OF_SCEPTRE_9011, Items.TOP_OF_SCEPTRE_9010) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                replaceItem(with.asItem(), Item(Items.RUNED_SCEPTRE_9012, 1))
            }
            if (success) {
                sendItemDialogue(player, Items.RUNED_SCEPTRE_9012, "The two halves of the sceptre fit perfectly.")
            }
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.STRANGE_SKULL_9009, Items.RUNED_SCEPTRE_9012) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                replaceItem(with.asItem(), Item(Items.SKULL_SCEPTRE_9013, 1))
            }
            if (success) {
                sendItemDialogue(player, Items.SKULL_SCEPTRE_9013, "The skull fits perfectly atop the Sceptre.")
            }
            return@onUseWith true
        }
    }
}
