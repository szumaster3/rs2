package content.region.misthalin.sawmill.plugin

import content.region.misthalin.sawmill.dialogue.SawmillOperatorDialogue
import core.api.*
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

class LumberYardPlugin : InteractionListener {

    override fun defineListeners() {
        /*
         * Sets the interaction destination for the Sawmill Operator.
         */

        setDest(IntType.NPC, intArrayOf(SAWMILL_OPERATOR), "talk-to", "buy-plank", "trade") { _, _ ->
            return@setDest Location.create(3302, 3491, 0)
        }

        /*
         * Handles talking to Sawmill Operator.
         */

        on(SAWMILL_OPERATOR, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, SawmillOperatorDialogue(), node.asNpc())
            return@on true
        }

        /*
         * Handles buy planks interaction with Sawmill Operator.
         */

        on(SAWMILL_OPERATOR, IntType.NPC, "buy-plank") { player, _ ->
            openInterface(player, Components.POH_SAWMILL_403)
            return@on true
        }

        /*
         * Handles trade interaction with Sawmill Operator.
         */

        on(SAWMILL_OPERATOR, IntType.NPC, "trade") { player, _ ->
            openNpcShop(player, SAWMILL_OPERATOR)
            return@on true
        }

        onUseWith(IntType.NPC, SawmillOperatorDialogue.SPECIAL_LOG_IDS, SAWMILL_OPERATOR) { player, used, _ ->
            SawmillOperatorDialogue().offer(player, used.id)
            return@onUseWith true
        }

        /*
         * Handles using beer on the Sawmill Operator.
         */

        onUseWith(IntType.NPC, Items.BEER_1917, SAWMILL_OPERATOR) { player, used, with ->
            if (removeItem(player, used)) {
                sendNPCDialogue(player, with.id, "Ah, thank you! Just what I needed to wet my whistle. That hits the spot.")
                addDialogueAction(player) { _, _ ->
                    sendNPCDialogueLines(player, with.id, Chathead.FRIENDLY, false, "Sooo...", "About that beer garden?")
                    return@addDialogueAction closeDialogue(player)
                }
            }

            return@onUseWith true
        }

    }

    companion object {
        private const val SAWMILL_OPERATOR = NPCs.POH_SAWMILL_OPP_4250

    }
}