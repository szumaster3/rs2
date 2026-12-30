package content.region.morytania.port_phasmatys.dialogue

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils.hasGhostspeak
import core.api.openNpcShop
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Shopkeeper (Port Phasmatys) dialogue.
 */
@Initializable
class GhostShopkeeperDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!hasGhostspeak(player)) {
            npcl(Chathead.FRIENDLY, "Woooo wooo wooooo woooo").also { stage = 2 }
        } else {
            npcl(Chathead.FRIENDLY, "Can I help you at all?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes, please. What are you selling?", "How should I use your shop?", "No, thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, NPCs.AHOY_GHOST_SHOPKEEPER_1699)
                }
                2 -> npc(Chathead.HAPPY, "I'm glad you ask! You can buy as many of the items", "stocked as you wish. You can also sell most items to the", "shop.").also { stage = END_DIALOGUE }
                3 -> end()
            }

            2 -> sendDialogue(player, "You cannot understand the ghost.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GhostShopkeeperDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AHOY_GHOST_SHOPKEEPER_1699)
}
