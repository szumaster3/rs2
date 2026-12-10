package content.region.kandarin.gnome_stronghold.quest.waterfall.plugin

import core.api.openInterface
import core.api.sendString
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author Bishop
 */
class WaterfallListeners : InteractionListener {
    companion object {
        const val HUDON = NPCs.HUDON_WATERFALL_QUEST_305
        const val TOMBSTONE = Scenery.GLARIALS_TOMBSTONE_1992
        const val TOMBSTONE_INTERFACE = Components.MESSAGESCROLL2_221
        val TOMBSTONE_INTERFACE_CONTENT =
            arrayOf(
                "Here lies Glarial, wife of Baxtorian,",
                "true friend of nature in life and death.",
                "",
                "May she now rest knowing",
                "only visitors with peaceful intent can enter.",
            )
    }

    override fun defineListeners() {
        on(HUDON, IntType.NPC, "talk-to") { player, node ->
            player.dialogueInterpreter.open(HUDON, node.asNpc())
            return@on true
        }

        on(TOMBSTONE, IntType.SCENERY, "read") { player, node ->
            openInterface(player, TOMBSTONE_INTERFACE)
            TOMBSTONE_INTERFACE_CONTENT.forEachIndexed { index, text ->
                sendString(player, text, TOMBSTONE_INTERFACE, index + 2)
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, HUDON) { _, _ ->
            return@setDest Location.create(2512, 3481, 0)
        }
    }
}
