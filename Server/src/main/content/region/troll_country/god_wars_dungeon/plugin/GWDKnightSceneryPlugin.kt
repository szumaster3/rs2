package content.region.troll_country.god_wars_dungeon.plugin

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

class GWDKnightSceneryPlugin : InteractionListener {

    override fun defineListeners() {
        on(SCENERY_IDS, IntType.SCENERY, "search") { player, _ ->
            val hasNotes = NOTE_IDS.any { inInventory(player, it) || inBank(player, it) }

            if (hasNotes || getVarbit(player, Vars.VARBIT_GODWARS_KNIGHTS_NOTES_RECEIVED_3936) != 1) {
                sendMessage(player, "You find nothing of value on the knight.")
                return@on true
            }

            if (!hasSpaceFor(player, Items.KNIGHTS_NOTES_11734) &&
                !player.bank.hasSpaceFor(Item(Items.KNIGHTS_NOTES_11734))
            ) {
                sendMessage(player, "You need space in your inventory or bank for the notes.")
                return@on true
            }

            sendItemDialogue(player, Items.KNIGHTS_NOTES_11734, "You find some handwritten notes on the knight.")
            addItemOrBank(player, Items.KNIGHTS_NOTES_11734)
            return@on true
        }
    }

    private companion object {
        val SCENERY_IDS = intArrayOf(Scenery.KNIGHT_26306, 26446)

        val NOTE_IDS = intArrayOf(
            Items.KNIGHTS_NOTES_11734,
            Items.KNIGHTS_NOTES_11735
        )
    }
}