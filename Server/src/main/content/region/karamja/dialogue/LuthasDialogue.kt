package content.region.karamja.dialogue

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Luthas dialogue.
 * @author 'Vexia
 */
@Initializable
class LuthasDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (player.getSavedData().globalData.isLuthasTask()) {
            val current = player.getSavedData().globalData.getKaramjaBananas()
            if (current >= 10) {
                player(Chathead.FRIENDLY, "I've filled a crate with bananas.")
                stage = 20
                return true
            }
            npc(Chathead.HALF_ASKING, "Have you completed your task yet?")
            stage = 18
            return true
        }
        npc(Chathead.HAPPY, "Hello I'm Luthas, I run the banana plantation here.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Could you offer me employment on your plantation?", "That customs officer is annoying isn't he?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "Could you offer me employment on your plantation?").also { stage = 10 }
                2 -> player(Chathead.SUSPICIOUS, "That customs officer is annoying isn't she?").also { stage = 14 }
            }
            10 -> npc(Chathead.HAPPY, "Yes, I can sort something out. There's a crate ready to", "be loaded onto the ship.").also { stage++ }
            11 -> npc(Chathead.NEUTRAL, "You wouldn't believe the demand for bananas from", "Wydin's shop over in Port Sarim. I think this is the", "third crate I've shipped him this month..").also { stage++ }
            12 -> npc(Chathead.HAPPY, "If you could go fill it up with bananas, I'll pay you 30", "gold.").also { stage++ }
            13 -> {
                end()
                player.getSavedData().globalData.setLuthasTask(true)
            }
            14 -> npc(Chathead.NEUTRAL, "Well I know her pretty well. She doesn't cause me any", "trouble any more").also { stage++ }
            15 -> npc(Chathead.NEUTRAL, "She doesn't even search my export crates anymore.", "She knows they only contain bananas.").also { stage++ }
            16 -> player(Chathead.SUSPICIOUS, "Really? How interesting. Whereabouts do you send", "those to?").also { stage++ }
            17 -> npc(Chathead.NEUTRAL, "There is a little shop over in Port Sarim that buys", "them up by the crate. I believe it is run by a man", "called Wydin.").also { stage = END_DIALOGUE }
            18 -> {
                val amt = player.getSavedData().globalData.getKaramjaBananas()
                if (amt < 10) {
                    player(Chathead.HALF_GUILTY, "No, the crate isn't full yet.").also { stage++ }
                } else {
                    player(Chathead.FRIENDLY, "I've filled a crate with bananas.").also { stage = 20 }
                }
            }

            19 -> npc(Chathead.NEUTRAL, "Well come back when it is.").also { stage = END_DIALOGUE }
            20 -> npc(Chathead.HAPPY, "Well done, here's your payment.").also { stage++ }
            21 -> {
                end()
                val global = player.getSavedData().globalData
                if (!global.isLuthasTask() || global.getKaramjaBananas() < 10) return true
                if (amountInInventory(player, Items.COINS_995) > Int.MAX_VALUE - 30) {
                    sendMessage(player, "You can't hold that many coins.")
                    return true
                }
                global.setKaramjaBannanas(0)
                global.setLuthasTask(false)

                if (getAttribute(player, "stashed-rum", false)) {
                    player.removeAttribute("stashed-rum")
                    player.setAttribute("/save:wydin-rum", true)
                }
                sendMessage(player, "Luthas hands you 30 coins.")
                addItemOrDrop(player, Items.COINS_995, 30)
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LUTHAS_379)
}
