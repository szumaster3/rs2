package content.region.kandarin.witchaven.dialogue

import content.data.Quests

import content.region.kandarin.witchaven.fishing_platform.plugin.FishingPlatformBoat
import content.region.kandarin.witchaven.fishing_platform.plugin.Travel
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class JebDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!isQuestComplete(player, Quests.SEA_SLUG.questName)) {
            npc(Chathead.FRIENDLY, "Hello there.").also { stage = END_DIALOGUE }
        } else {
            playerl(Chathead.FRIENDLY, "I understand you can take me to the Fishing Platform.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc("Yes, we can do that.").also { stage++ }
            1 -> player("Will you take me please?").also { stage++ }
            2 -> npc("Board the boat and we shall depart.").also { stage++ }
            3 -> {
                end()
                FishingPlatformBoat.sail(player!!, Travel.WITCHAVEN_TO_FISHING_PLATFORM)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = JebDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SLUG2_JEB_STAGE1_4895)
}
