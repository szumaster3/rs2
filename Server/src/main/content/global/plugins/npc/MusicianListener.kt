package content.global.plugins.npc

import content.global.dialogue.MusicianDialogue
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.RegionManager
import shared.consts.NPCs

/**
 * Handles resting near musicians and their temporary music tracks.
 */
class MusicianListener : InteractionListener {
    override fun defineListeners() {
        val ids = tracks.keys.toIntArray()
        on(ids, IntType.NPC, "listen-to") { player, node ->
            val musician = node as NPC
            val track = tracks[musician.id] ?: return@on false
            player.settings.startRest(musician, track)
            true
        }
        on(ids, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, MusicianDialogue(), node as NPC)
            true
        }
    }

    companion object {
        /**
         * Rest in place, listening to the nearest visible musician when within reach.
         */
        fun rest(player: Player) {
            if (player.settings.isResting) {
                player.settings.startRest()
                return
            }
            val musician = RegionManager.getLocalNpcs(player, 2)
                .filter { it.id in tracks && player.settings.canListenTo(it) }
                .minWithOrNull(compareBy<NPC> { player.location.getDistance(it.location) }.thenBy { it.index })
            if (musician == null) player.settings.startRest()
            else player.settings.startRest(musician, tracks.getValue(musician.id))
        }

        private val tracks = mapOf(
            NPCs.REST_MUSICIAN_LUMBRIDGE_CASTLE_29 to 702,
            NPCs.REST_MUSICIAN_DRAYNOR_30 to 702,
            NPCs.REST_MUSICIAN_FALADOR_SOUTH_5439 to 702,
            NPCs.REST_MUSICIAN_FALADOR_NORTH_5442 to 702,
            NPCs.REST_MUSICIAN_ICE_MOUNTAIN_EAST_8698 to 705,
            NPCs.REST_MUSICIAN_VARROCK_WEST_8699 to 705,
            NPCs.REST_MUSICIAN_VARROCK_LUMBERYARD_8700 to 705,
            NPCs.REST_MUSICIAN_VARROCK_SOUTHEAST_8701 to 705,
            NPCs.REST_MUSICIAN_EAGLES_PEAK_8702 to 702,
            NPCs.REST_MUSICIAN_FISHING_GUILD_8703 to 702,
            NPCs.REST_MUSICIAN_KHAZARD_FIGHT_ARENA_8704 to 705,
            NPCs.REST_MUSICIAN_CATHERBY_8705 to 702,
            NPCs.REST_MUSICIAN_KHAZARD_TGV_8706 to 705,
            NPCs.REST_MUSICIAN_AL_KHARID_8707 to 699,
            NPCs.REST_MUSICIAN_SHANTAY_8708 to 699,
            NPCs.MUSICIAN_8709 to 699,
            NPCs.REST_MUSICIAN_SOPHAMEM_VIS_8710 to 699,
            NPCs.REST_MUSICIAN_SOPHAMEM_SICK_8711 to 699,
            NPCs.REST_MUSICIAN_STEALING_CREATION_8712 to 700,
            NPCs.GHOSTLY_PIPER_8713 to 698,
            NPCs.GHOSTLY_PIPER_8714 to 698,
            NPCs.REST_MUSICIAN_WILDERNESS_WEST_8715 to -1,
            NPCs.REST_MUSICIAN_MISCELLANIA_8716 to 704,
            NPCs.REST_MUSICIAN_RELEKKA_ROAD_8717 to 704,
            NPCs.REST_MUSICIAN_GOLDEN_APPLE_TREE_8718 to 703,
            NPCs.DRUMMER_8719 to 700,
            NPCs.DRUMMER_8720 to 700,
            NPCs.REST_MUSICIAN_MORYTANIA_NORTH_8721 to 702,
            NPCs.BILL_BLAKEY_8722 to 697,
            NPCs.REST_MUSICIAN_ISAFDAR_8723 to 704
        )
    }
}
