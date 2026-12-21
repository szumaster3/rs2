package content.region.morytania.canifis.dialogue

import content.region.morytania.canifis.plugin.TaxidermistPlugin.StuffedItem
import core.api.removeItem
import core.api.replaceSlot
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items


/**
 * Represents taxidermist dialogue (stuffed trophy preservation).
 */
class TaxidermistDialogueFile(private val stuffed: StuffedItem?, private val used: Item) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val player = player ?: return end()
        val stuffed = stuffed ?: return end()
        when (stage) {
            0 -> {
                npcl(Chathead.FRIENDLY, stuffed.message)
                stage = 1
            }

            1 -> {
                player(Chathead.FRIENDLY, "I want to preserve this item.")
                stage = 2
            }

            2 -> {
                npcl(Chathead.HALF_THINKING, "I can preserve that for you for ${stuffed.price} coins.")
                stage = 3
            }

            3 -> {
                options("Yes please.", "No thanks.")
                stage = 4
            }

            4 -> when (buttonID) {
                1 -> {
                    if (stuffed.dropId != used.id || player.inventory.get(used.slot)?.id != stuffed.dropId) {
                        npcl(Chathead.HALF_THINKING, "Don't be silly, I can't preserve that!")
                        stage = END_DIALOGUE
                        return
                    }
                    if (!removeItem(player, Item(Items.COINS_995, stuffed.price))) {
                        npcl(Chathead.HALF_THINKING, "You don't have enough coins in order to do that.")
                        stage = END_DIALOGUE
                        return
                    }
                    replaceSlot(player, used.slot, Item(stuffed.stuffedId, 1))
                    npc(Chathead.FRIENDLY, "There you go!")
                    stage = END_DIALOGUE
                }

                2 -> {
                    npcl(Chathead.HAPPY, "All right, come back if you change your mind, eh?")
                    stage = END_DIALOGUE
                }

                else -> end()
            }

        }
    }
}