package content.region.misthalin.varrock.quest.family_crest.dialogue

import content.data.Quests

import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class BootDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = (args[0] as NPC).getShownNPC(player)
        val qstage = player?.questRepository?.getStage(Quests.FAMILY_CREST.questName) ?: -1

        if (qstage < 14 || qstage > 14) {
            npc(Chathead.OLD_NORMAL, "Hello tall person.")
            stage = 1
        } else {
            npc(Chathead.OLD_NORMAL, "Hello tall person.")
            stage = 2
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> options("Hello short person.", "Why are you called Boot?").also { stage = 10 }
            2 -> options("Hello. I'm in search of very high quality gold.", "Hello short person.", "Why are you called Boot?").also { stage = 20 }
            10 -> when (buttonId) {
                1 -> player("Hello short person.").also { stage = 1000 }
                2 -> npc(Chathead.OLD_ANGRY1, "I'm called Boot, because when I was very young,", "I used to sleep, in a large boot.").also { stage++ }
            }
            11 -> player("Yeah, great, I didn't want your life story.").also { stage = 1000 }
            20 -> when (buttonId) {
                1 -> npc(Chathead.OLD_DEFAULT, "High quality gold eh? Hmmm...", "Well, the very best quality gold that I know of", "can be found in an underground ruin near Witchaven.").also { stage++ }
                2 -> player("Hello short person.").also { stage = 1000 }
                3 -> npc(Chathead.OLD_ANGRY1, "I'm called Boot, because when I was very young,", "I used to sleep, in a large boot.").also { stage = 11 }
            }
            21 -> npc(Chathead.OLD_DEFAULT,"I don't believe it's exactly easy to get to though...").also {
                setQuestStage(player, Quests.FAMILY_CREST.questName, 15)
                stage = 1000
            }

            1000 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BOOT_THE_DWARF_665)
}
