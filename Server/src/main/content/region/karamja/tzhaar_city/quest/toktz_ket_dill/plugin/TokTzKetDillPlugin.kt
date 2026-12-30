package content.region.karamja.tzhaar_city.quest.toktz_ket_dill.plugin

import core.api.*
import core.game.component.Component
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery

class TokTzKetDillPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles searching the bookcase in Reldo's library in Varrock.
         */

        on(Scenery.BOOKCASE_24282, IntType.SCENERY, "search") { player, _ ->
            val hasGuide = hasAnItem(player, Items.TZHAAR_TOURIST_GUIDE_13244).container != null

            sendMessage(player, "You search the bookcase...")

            if (!hasGuide) {
                sendMessage(player, "You find the TzHaar Tourist Guide.")
                if (freeSlots(player) == 0) {
                    sendMessage(player, "...but you don't have enough room to take it.")
                } else {
                    addItemOrDrop(player, Items.TZHAAR_TOURIST_GUIDE_13244)
                }
            } else {
                sendMessage(player, "You don't find anything that you'd ever want to read.")
            }

            return@on true
        }

        /*
         * Handles cave entrances in TzHaar City.
         */

        on(Scenery.CAVE_ENTRANCE_31292, IntType.SCENERY, "go-through") { player, node ->
            val origin = player.location
            val location = when (node.location) {
                Location.create(2526, 5181, 0) -> Location.create(2543, 5192, 0)
                Location.create(2476, 5213, 0) -> Location.create(2437, 5146, 0)
                else -> when (origin.y) {
                    5180 -> Location.create(2543, 5192, 0)
                    5192 -> Location.create(2527, 5180, 0)
                    else -> when (origin.x) {
                        2437 -> Location.create(2475, 5214, 0)
                        2475 -> Location.create(2437, 5146, 0)
                        else -> null
                    }
                }
            }
            if (location == null) {
                sendMessage(player, "You can't go through here.")
                return@on true
            }

            lock(player, 6)
            val fade = Component(Components.FADE_TO_BLACK_120)
            player.interfaceManager.openOverlay(fade)
            val cleanup = {
                if (player.interfaceManager.overlay === fade) closeOverlay(player)
                Unit
            }
            val script = queueScript(player, 5, QueueStrength.SOFT, false, cleanup) {
                if (!player.isPlaying || player.location != origin || player.isTeleporting) {
                    return@queueScript stopExecuting(player)
                }

                teleport(player, location)
                cleanup()
                val arrivalFade = Component(Components.FADE_FROM_BLACK_170)
                player.interfaceManager.openOverlay(arrivalFade)
                val fadeAnimation = when (getVarbit(player, 278)) {
                    0 -> 1378
                    1 -> 2115
                    else -> 2117
                }
                runTask(player, animationDuration(Animation(fadeAnimation)) + 1) {
                    if (player.interfaceManager.overlay === arrivalFade) closeOverlay(player)
                }
                return@queueScript stopExecuting(player)
            }
            if (script == null) cleanup()
            return@on true
        }

        /*
         * Handles read the stone tablet.
         */

        on(Items.STONE_TABLET_13243, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.DILLO_SHOPPING_LIST_738)
            return@on true
        }
    }
}
