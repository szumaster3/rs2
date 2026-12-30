package content.region.morytania.port_phasmatys.dialogue

import content.data.Quests

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue.NecrovarusAhoyDialogue
import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils.hasGhostspeak
import core.api.isQuestComplete
import core.api.isQuestInProgress
import core.api.openDialogue
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Necrovarus dialogue.
 * @author Vexia
 */
@Initializable
class NecrovarusDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        if (!hasGhostspeak(player)) {
            sendDialogue(player, "You cannot understand the ghost.").also { stage = END_DIALOGUE }
            return true
        }

        if (isQuestInProgress(player, Quests.GHOSTS_AHOY.questName, 1,99)) {
            openDialogue(player, NecrovarusAhoyDialogue())
            return true
        }

        if (isQuestComplete(player, Quests.GHOSTS_AHOY.questName)) {
            player("Told you I'd defeat you, Necrovarus. My advice to", "you is to pass over to the next world yourself with", "everybody else.")
            stage = 4
            return true
        }

        options("What is this place?", "What happened to everyone here?", "How do I get into the town?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> when (buttonId) {
                1 -> player("What is this place?").also { stage = 1 }
                2 -> player("What happened to everyone here?").also { stage = 2 }
                3 -> player("How do I get into the town?").also { stage = 3 }
            }
            1 -> npc(Chathead.ANNOYED, "Speak to me again and I will rend the soul from your", "flesh.").also { stage = END_DIALOGUE }
            2 -> npc(Chathead.ANNOYED, "You dare to speak to me??? Have you lost your", "wits????").also { stage = END_DIALOGUE }
            3 -> npc(Chathead.ANNOYED, "I do not answer questions, mortal fool!").also { stage = END_DIALOGUE }
            4 -> npc("I should fry you for what you have done...").also { stage++ }
            5 -> player("Quiet, evil priest!! If you try anything I will command you", "again, but this time it will be to throw yourself into the", "Endless Void for the rest of eternity.").also { stage++ }
            6 -> npc(Chathead.SCARED, "Please no! I will do whatever you say!!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = NecrovarusDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AHOY_NECROVARUS_1684)
}
