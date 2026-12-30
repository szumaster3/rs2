package content.region.fremennik.lunar_isle.plugin

import core.api.hasSealOfPassage
import core.api.location
import core.api.resetCamera
import core.api.sendMessage
import core.api.sendPlayerDialogue
import core.api.teleport
import core.api.utils.PlayerCamera
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author Splinter
 */
class LunarIslePlugin : InteractionListener {

    companion object {
        private const val INSIDE_BABA_YAGA_SHOP = Scenery.DOOR_16774
        private const val BABA_YAGA_SHOP = NPCs.LUNAR_BABA_YAGA_HOUSE_4512
        private val CYRISUS = intArrayOf(NPCs.DREAM_CYRISUS_SITTING_5893, NPCs.DREAM_CYRISUS_5894, NPCs.DREAM_CYRISUS_RANGER_5895, NPCs.DREAM_CYRISUS_MELEE_5896, NPCs.DREAM_CYRISUS_CASTER_5897)

        internal fun returnWithoutSeal(player: Player) {
            if (player.location.regionId !in 8252..8253 || hasSealOfPassage(player)) return
            if (teleport(player, location(2663, 3644, 0), TeleportType.LUNAR)) {
                sendPlayerDialogue(player, "Oops. Suppose I need a seal of passage when I'm walking around that island.", Chathead.WORRIED)
            }
        }
    }

    override fun defineListeners() {
        on(INSIDE_BABA_YAGA_SHOP, IntType.SCENERY, "open") { player, _ ->
            teleport(player, location(2101, 3926, 0), TeleportType.INSTANT)
            resetCamera(player)
            return@on true
        }

        on(BABA_YAGA_SHOP, IntType.NPC, "go-inside") { player, _ ->
            teleport(player, location(2451, 4645, 0), TeleportType.INSTANT)
            PlayerCamera(player).shake(1, 0, 0, 16, 20)
            return@on true
        }

        onUseWith(IntType.NPC, Items.CAVE_NIGHTSHADE_2398, *CYRISUS) { player, _, _ ->
            sendMessage(player, "How evil! Are you trying to kill him?")
            return@onUseWith true
        }
    }
}
