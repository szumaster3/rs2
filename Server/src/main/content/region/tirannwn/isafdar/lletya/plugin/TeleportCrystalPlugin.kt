package content.region.tirannwn.isafdar.lletya.plugin

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.map.zone.impl.WildernessZone
import shared.consts.Items

/**
 * @author 'Vexia
 * @author 'Vexia (original TeleportCrystalPlugin.TeleportCrystalDialogue)
 */
class TeleportCrystalPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using teleport crystals.
         */

        on(crystalIDs, IntType.ITEM, "activate") { player, node ->
            if (!hasRequirement(player, Quests.MOURNINGS_END_PART_I.questName)) return@on false
            if (!WildernessZone.checkTeleport(player, 20)) {
                sendMessage(player, "The crystal is unresponsive.")
                return@on false
            }
            if (hasTimerActive(player, GameAttributes.TELEBLOCK_TIMER)) {
                sendMessage(player, "A magical force has stopped you from teleporting.")
                return@on true
            }
            sendOptions(player, "Select an Option", "Teleport to Lletya", "Cancel").also {
                addDialogueAction(player) { player, button ->
                    when(button) {
                        2 -> {
                            closeDialogue(player)
                            if (!WildernessZone.checkTeleport(player, 20)) {
                                sendMessage(player, "The crystal is unresponsive.")
                                return@addDialogueAction
                            }
                            if (hasTimerActive(player, GameAttributes.TELEBLOCK_TIMER)) {
                                sendMessage(player, "A magical force has stopped you from teleporting.")
                                return@addDialogueAction
                            }
                            if (!degrade(player, Item(node.id))) return@addDialogueAction
                            player.teleporter.send(Location(2329, 3172), TeleportType.NORMAL)
                        }
                        else -> closeDialogue(player)
                    }
                    return@addDialogueAction
                }
            }
            return@on true
        }
    }

    companion object {
        val crystalIDs =
            intArrayOf(
                Items.TELEPORT_CRYSTAL_4_6099,
                Items.TELEPORT_CRYSTAL_3_6100,
                Items.TELEPORT_CRYSTAL_2_6101,
                Items.TELEPORT_CRYSTAL_1_6102,
            )

        /**
         * Handles the degradation of a teleportation crystal when used.
         *
         * @param player The player using the teleportation crystal.
         * @param item The current teleportation crystal item to degrade.
         */
        private fun degrade(
            player: Player,
            item: Item,
        ): Boolean {
            val id = item.id
            val newItem = item.id + 1
            if (!removeItem(player, Item(id, 1))) return false
            addItem(player, newItem, 1)
            if (id < Items.TELEPORT_CRYSTAL_1_6102) {
                sendMessage(player, "Your teleportation crystal has degraded from use.")
            } else {
                sendMessage(player, "Your teleportation crystal has degraded to a tiny elf crystal,")
                sendMessage(player, "Eluned can re-enchant it.")
            }
            return true
        }
    }
}
