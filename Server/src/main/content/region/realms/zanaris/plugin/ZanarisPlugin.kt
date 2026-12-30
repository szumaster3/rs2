package content.region.realms.zanaris.plugin

import content.region.realms.zanaris.dialogue.FairyShopkeeperDialogue
import content.region.realms.zanaris.dialogue.MagicDoorDialogue
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * @author Vexia
 */
class ZanarisPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles opening the magic doors.
         */

        on(intArrayOf(Scenery.MAGIC_DOOR_12045, Scenery.MAGIC_DOOR_12047), IntType.SCENERY, "open") { player, node ->
            val isMagicDoorAAtLocation =
                node.id == Scenery.MAGIC_DOOR_12045 && node.location == Location(2469, 4438, 0)

            val isMagicDoorBAtLocation =
                node.id == Scenery.MAGIC_DOOR_12047 && node.location == Location(2465, 4434, 0)

            val conditionOne = isMagicDoorAAtLocation && player.location.x >= 2470
            val conditionTwo = player.location.y < 4434 && (isMagicDoorAAtLocation || isMagicDoorBAtLocation)
            val conditionThree = node.id == Scenery.MAGIC_DOOR_12047 && player.location.x >= 2470

            if (conditionOne || conditionTwo || conditionThree) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else {
                player.dialogueInterpreter.open(MagicDoorDialogue.NAME, node)
            }
            return@on true
        }

        /*
         * Handles using raw chicken & egg on chicken shrine.
         */

        onUseWith(IntType.SCENERY, intArrayOf(Items.RAW_CHICKEN_2138, Items.EGG_1944), Scenery.CHICKEN_SHRINE_12093) { player, used, _ ->
            if (used.id != Items.RAW_CHICKEN_2138) {
                sendMessage(player, "Nice idea, but nothing interesting happens.")
                return@onUseWith false
            }

            val animDuration = animationDuration(Animation(Animations.CONTACT_FADE_OUT_2755))

            lock(player, 3)
            player.animate(Animation(Animations.CONTACT_FADE_OUT_2755))
            queueScript(player, animDuration, QueueStrength.SOFT) {
                if (!removeItem(player, Items.RAW_CHICKEN_2138)) return@queueScript stopExecuting(player)
                teleport(player, Location(2461, 4356, 0))
                player.animate(Animation(Animations.CONTACT_SPAWN_FADE_2757))
                return@queueScript stopExecuting(player)
            }

            return@onUseWith true
        }

        /*
         * Handles scenery interactions around Zanaris.
         */

        on(Scenery.PORTAL_12260, IntType.SCENERY, "enter") { player, _ ->
            val animDuration = animationDuration(Animation(Animations.CONTACT_FADE_OUT_2755))

            lock(player, 3)
            player.animate(Animation(Animations.CONTACT_FADE_OUT_2755))
            queueScript(player, animDuration, QueueStrength.SOFT) {
                teleport(player, Location(2453, 4476, 0))
                player.animate(Animation(Animations.CONTACT_SPAWN_FADE_2757))
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.ROPE_954, Scenery.TUNNEL_ENTRANCE_12253) { player, used, with ->
            if (!removeItem(player, used.asItem())) {
                sendMessage(player, "Nothing interesting happens.")
                return@onUseWith false
            }

            replaceScenery(with.asScenery(), Scenery.TUNNEL_ENTRANCE_12254, 80)
            return@onUseWith true
        }

        on(Scenery.TUNNEL_ENTRANCE_12254, IntType.SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(2441, 4381, 0))
            return@on true
        }

        on(Scenery.ROPE_12255, IntType.SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(2457, 4380, 0))
            return@on true
        }

        /*
         * Handles talking to shopkeeper around Zanaris.
         */

        on(intArrayOf(NPCs.GENERALSHOPKEEPER8_534, NPCs.GENERALASSISTANT8_535), IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, FairyShopkeeperDialogue(), node.asNpc())
            return@on true
        }
    }
}
