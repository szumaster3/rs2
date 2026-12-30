package content.region.kharidian_desert.pollnivneach.plugin

import content.region.kharidian_desert.pollnivneach.dialogue.AliTheBarmanDialogue
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class PollnivneahPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles taking the beer from the bar table.
         */

        on(Scenery.TABLE_6246, IntType.SCENERY, "take-beer") { player, node ->
            if (!node.isActive) return@on true
            if (freeSlots(player) == 0) {
                sendDialogue(player, "You don't have enough inventory space.")
                return@on true
            }

            if (!addItem(player, Items.BEER_1917)) return@on true
            lock(player, 1)
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            replaceScenery(node.asScenery(), 602, 80)

            return@on true
        }

        /*
         * Handles using coins on money pot.
         */

        onUseWith(IntType.SCENERY, Items.COINS_995, Scenery.MONEY_POT_6230) { player, _, node ->
            if (!node.isActive) return@onUseWith true
            if (removeItem(player, Item(Items.COINS_995, 3))) {
                if (!player.dialogueInterpreter.open(NPCs.FEUD_SNAKECHARMER_1872, true)) {
                    addItemOrDrop(player, Items.COINS_995, 3)
                }
            }
            return@onUseWith true
        }


        /*
         * Handles talking to npc around city.
         */

        on(NPCs.ALI_THE_BARMAN_1864, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheBarmanDialogue(), node.asNpc())
            return@on true
        }


    }
}
