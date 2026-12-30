package content.region.morytania.port_phasmatys.dialogue

import content.data.Quests

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue.GravingasAhoyDialogue
import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils.hasGhostspeak
import core.api.getQuestStage
import core.api.inEquipment
import core.api.openDialogue
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Gravingas dialogue.
 * @author Vexia (original GravingasNPC)
 * @author Vexia
 */
@Initializable
class GravingasDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        when {
            // If the player has the bedsheet and has completed the quest.
            getQuestStage(player, Quests.GHOSTS_AHOY.questName) in 1..99 && (hasGhostspeak(player) || inEquipment(player, Items.BEDSHEET_4285)) -> {
                end()
                openDialogue(player, GravingasAhoyDialogue())
                return true
            }

            // If the player does not have the Ghostspeak Amulet.
            !hasGhostspeak(player) -> {
                npcl(Chathead.FRIENDLY, "Woooo wooo wooooo woooo")
                return true
            }

            else -> {
                npc(Chathead.FRIENDLY, "Will you join with me and protect against the evil ban", "of Necrovarus and his disciples?").also { stage = 1 }
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendDialogue(player!!, "You cannot understand the ghost.").also { stage = END_DIALOGUE }
            1 -> player("I'm sorry, I don't really think I should get involved.").also { stage++ }
            2 -> npc("Ah, the youth of today - so apathetic to politics.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GRAVINGAS_1685)
}
