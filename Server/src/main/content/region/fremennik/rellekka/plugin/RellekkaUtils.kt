package content.region.fremennik.rellekka.plugin

import content.data.Quests
import content.region.fremennik.waterbirth_island.WaterbirthIsland
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Components
import shared.consts.NPCs

/**
 * Travel destinations available in Fremennik.
 */
enum class Travel(val destination: String, val location: Location, val animation: Int, val component: Int? = null, val slot: Int = -1) {
    RELLEKKA_TO_MISC("Miscellania", Location(2581, 3845, 0), Animations.MISC_SHIPJOURNEY_TO_MISC_1372, Components.MISC_SHIPJOURNEY_224, 7),
    MISC_TO_RELLEKKA("Rellekka", Location(2629, 3693, 0), Animations.MISC_SHIPJOURNEY_TO_RELLEKKA_1373, Components.MISC_SHIPJOURNEY_224, 7),
    RELLEKKA_TO_JATIZSO("Jatizso", Location(2421, 3781, 0), Animations.SHIPJOURNEY_RELLEKKA_TO_IZSO_5766, Components.MISC_SHIPJOURNEY_224, 7),
    JATIZSO_TO_RELLEKKA("Rellekka", Location(2644, 3710, 0), Animations.SHIPJOURNEY_IZSO_TO_RELLEKKA_5767, Components.MISC_SHIPJOURNEY_224, 7),
    RELLEKKA_TO_NEITIZNOT("Neitiznot", Location(2310, 3782, 0), Animations.SHIPJOURNEY_RELLEKKA_TO_IZNOT_5764, Components.MISC_SHIPJOURNEY_224, 7),
    NEITIZNOT_TO_RELLEKKA("Rellekka", Location(2644, 3710, 0), Animations.SHIPJOURNEY_IZNOT_TO_RELLEKKA_5765, Components.MISC_SHIPJOURNEY_224, 7),
    WATERBIRTH_TO_RELLEKKA("Rellekka", Location(2620, 3685, 0), Animations.DAGGANOTH_SHIPJOURNEY_TO_RELLEKKA_2345, Components.MISC_SHIPJOURNEY_224, 7),
    RELLEKKA_TO_WATERBIRTH("Waterbirth Island", Location(2544, 3759, 0), Animations.DAGGANOTH_SHIPJOURNEY_TO_DAGGANOTH_2344, Components.MISC_SHIPJOURNEY_224, 7),
    PIRATES_COVE_TO_LUNAR("Moonclan Island", Location(2131, 3900, 2), Animations.DAGGANOTH_SHIPJOURNEY_TO_DAGGANOTH_2344, Components.QUEST_LUNAR_GALLEON_431, 1),
    LUNAR_TO_PIRATES_COVE("Pirates' Cove", Location(2216, 3797, 2), Animations.DAGGANOTH_SHIPJOURNEY_TO_RELLEKKA_2345, Components.QUEST_LUNAR_GALLEON_431, 1),
    RELLEKKA_TO_ICEBERG("Iceberg", Location(2659, 3988, 1), Animations.PENG_MAP_INTERFACE_OUTWARD_5735, Components.PENG_SHIP_JOURNEY_505, 2),
    ICEBERG_TO_RELLEKKA("Rellekka", Location(2707, 3735, 0), Animations.PENG_MAP_INTERFACE_RETURN_5736, Components.PENG_SHIP_JOURNEY_505, 2),
}

/**
 * Utility for travel from Fremennik.
 */
object FremennikBoat {

    fun sailWithMiscellaniaSailor(player: Player, sailorId: Int) {
        val route = when (sailorId) {
            NPCs.VIKING_SAILOR_1304 -> Travel.RELLEKKA_TO_MISC
            NPCs.MISC_SAILOR_1385 -> Travel.MISC_TO_RELLEKKA
            else -> return
        }
        if (requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) sail(player, route)
    }

    @JvmStatic
    @JvmOverloads
    fun sail(player: Player, travel: Travel, onCancel: ((Player) -> Unit)? = null) {
        val duration = Animation(travel.animation).duration + 3
        val departure = player.location

        lock(player, duration)

        openOverlay(player, Components.EADGAR_FADE_TO_BLACK_115)
        sendMessage(player, "You board the longship...")

        registerLogoutListener(player, "fremennik-travel") { p ->
            p.location = departure
            onCancel?.invoke(p)
        }

        travel.component
            ?.takeIf { travel.slot >= 0 }
            ?.let {
                openInterface(player, it)
                animateInterface(player, it, travel.slot, travel.animation)
            }

        queueScript(player, 1, QueueStrength.SOFT) { stage ->
            if (stage == 0) {
                teleport(player, travel.location, TeleportManager.TeleportType.INSTANT)
                return@queueScript delayScript(player, duration - 1)
            }
            clearLogoutListener(player, "fremennik-travel")
            if (player.interfaceManager.opened?.id == travel.component) closeInterface(player)
            if (player.interfaceManager.overlay?.id == Components.EADGAR_FADE_TO_BLACK_115) {
                openOverlay(player, Components.FADE_FROM_BLACK_170)
                closeOverlay(player)
            }
            if (travel == Travel.RELLEKKA_TO_WATERBIRTH) WaterbirthIsland.showSnow(player)
            sendMessage(player, "The ship arrives at ${travel.destination}.")
            unlock(player)
            return@queueScript stopExecuting(player)
        }
    }
}
