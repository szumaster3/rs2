package content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils.collectSignature
import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils
import core.api.amountInInventory
import core.api.getAttribute
import core.api.inInventory
import core.api.inEquipment
import core.api.removeItem
import core.game.dialogue.DialogueFile
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Villagers (Ghosts Ahoy quest) dialogue.
 */
class PaidVillagerDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val tokens = amountInInventory(player!!, Items.ECTO_TOKEN_4278)
        npc = NPC(NPCs.AHOY_GHOST_VILLAGER_1697)
        when (stage) {
            0 -> player("How much?").also { stage++ }
            1 -> npc("Oh, it'll cost you 1 ecto-token.").also { stage++ }
            2 -> if (tokens < 1) {
                player("I don't have that many on me.").also { stage++ }
            } else {
                options("Okay, if you insist.", "There's no way I'm giving in to corruption.").also { stage = 4 }
            }

            3 -> npc("No tokens, no signature.").also { stage = END_DIALOGUE }
            4 -> when (buttonID) {
                1 -> player("Okay, if you insist.").also { stage = 6 }
                2 -> player("There's no way I'm giving in to corruption.").also { stage++ }
            }

            5 -> npc("Suit yourself.").also { stage = END_DIALOGUE }
            6 -> player("Okay, if you insist.").also { stage++ }
            7 -> if (!inInventory(player!!, Items.PETITION_FORM_4283) || !inEquipment(player!!, Items.BEDSHEET_4285) ||
                getAttribute(player!!, GhostsAhoyUtils.petitioncomplete, false)
            ) {
                end()
            } else if (removeItem(player!!, Item(Items.ECTO_TOKEN_4278, 1))) {
                end()
                collectSignature(player!!)
            } else {
                npc("No tokens, no signature.").also { stage = END_DIALOGUE }
            }
        }
    }
}
