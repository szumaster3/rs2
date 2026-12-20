package content.region.karamja.shilo_village.dialogue

import content.region.karamja.shilo_village.plugin.ShiloVillagePlugin
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class HajedyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        if (!ShiloVillagePlugin.canVisit(player)) {
            npcl(Chathead.HALF_GUILTY, "We used to run cart trips down to Shilo Village in south Karamja. Since the zombie invasion we've had to stop. Too many people got killed.")
            stage = END_DIALOGUE
            return true
        }

        npcl(Chathead.FRIENDLY, "I am offering a cart ride to Shilo Village if you're interested. It will cost 10 gold coins.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic("Yes please. I'd like to go to Shilo Village.", 1, true),
                Topic("No, thanks.", END_DIALOGUE, true)
            )
            1 -> {
                end()
                ShiloVillagePlugin.quickTravel(player, NPCs.HAJEDY_510)
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.HAJEDY_510)
}
