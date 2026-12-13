package content.region.desert.pollniveach.dialogue

import content.data.Quests
import content.global.skill.thieving.blackjack.BlackjackListener
import core.api.hasRequirement
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE

/**
 * Represents the Pollnivneach bandits dialogue.
 */
@Initializable
class BanditDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.getOrNull(0) as? NPC ?: return false
        if (!hasRequirement(player!!, Quests.THE_FEUD.questName)) {
            player(FaceAnim.FRIENDLY, "Hello.")
            stage = 1
        } else {
            npcl(FaceAnim.ANGRY, "You dog! You killed our champion and for that you will die.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                end()
                npc.attack(player)
            }
            1 -> npc(FaceAnim.HALF_ASKING, "What do you want?").also { stage++ }
            2 -> playerl(FaceAnim.NEUTRAL, "Well nothing really, I'm new to town and wanted to get to know the locals.").also { stage++ }
            3 -> npcl(FaceAnim.NEUTRAL, "I'm too busy for chitchat. Come back if you have some business to discuss with us.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BanditDialogue(player)

    override fun getIds(): IntArray = intArrayOf(*BlackjackListener.npcs)
}