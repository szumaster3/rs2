package content.global.plugins.item

import content.data.Quests

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.*
import shared.consts.Graphics as Gfx

class EctophialOptionPlugin : InteractionListener {

    private val fillAnimation = Animation(Animations.HUMAN_PICKUPTABLE_832)
    private val emptyAnimation = Animation(Animations.ECTOPHIAL_TELEPORT_REWORK_9609)
    private val emptyGraphics = Graphics(Gfx.ECTOPHIAL_TELEPORT_REWORK_SPOTANIM_1688)

    private fun refillEctophial(player: Player, empty: Item) {
        if (empty.id != Items.ECTOPHIAL_4252 || !isInInventorySlot(player, empty)) return
        delayEntity(player, fillAnimation.duration)
        animate(player, fillAnimation)
        playAudio(player, Sounds.FILL_ECTOPLASM_1132)
        replaceSlot(player, empty.slot, Item(Items.ECTOPHIAL_4251))
        sendMessage(player, "You refill the ectophial from the Ectofuntus.")
    }

    override fun defineListeners() {
        onUseWith(IntType.SCENERY, Items.ECTOPHIAL_4252, Scenery.ECTOFUNTUS_5282) { player, used, _ ->
            refillEctophial(player, used.asItem())
            return@onUseWith true
        }

        on(Items.ECTOPHIAL_4251, IntType.ITEM, "empty") { player, node ->
            if (!hasRequirement(player, Quests.GHOSTS_AHOY.questName)) return@on false

            if (player.isTeleBlocked) {
                sendMessage(player, "A magical force has stopped you from teleporting.")
                return@on true
            }
            val full = node.asItem()
            val slot = full.slot
            val destination = Location.create(3658, 3517, 0)
            var empty: Item? = null
            delayEntity(player, 10)
            queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->
                when (stage) {
                    0 -> {
                        if (!isInInventorySlot(player, full, slot) || player.isTeleBlocked) return@queueScript stopExecuting(player)
                        sendMessage(player, "You empty the ectoplasm onto the ground around your feet...")
                        playAudio(player, 4580)
                        visualize(player, emptyAnimation, emptyGraphics)
                        replaceSlot(player, slot, Item(Items.ECTOPHIAL_4252))
                        empty = player.inventory[slot]
                        return@queueScript delayScript(player, emptyAnimation.duration)
                    }

                    1 -> {
                        if (empty == null || player.inventory[slot] !== empty || !teleport(player, destination, TeleportType.ECTOPHIAL)) {
                            return@queueScript stopExecuting(player)
                        }
                        sendMessage(player, "...and the world changes around you.")
                        return@queueScript delayScript(player, 9)
                    }

                    2 -> {
                        val vial = empty ?: return@queueScript stopExecuting(player)
                        if (player.location != destination || !isInInventorySlot(player, vial, slot)) return@queueScript stopExecuting(player)
                        face(player, Location(3659, 3519, 0))
                        refillEctophial(player, vial)
                        return@queueScript stopExecuting(player)
                    }

                    else -> return@queueScript stopExecuting(player)
                }
            }
            return@on true
        }
    }
}
