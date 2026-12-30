package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

class LeafletInteractionDialogue(var npcId: Int) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.NEUTRAL, "Hi. I have this money off voucher.").also { stage++ }
            1 -> npc(Chathead.FRIENDLY, "So I see. Unfortunately, it seems to have expired...", "yesterday. Never mind.").also { stage++ }
            2 -> player(Chathead.HALF_CRYING, "But I only just got it!").also { stage++ }
            3 -> npcl(Chathead.HALF_GUILTY, "I'm sorry. There's nothing I can do. Goodbye.").also { stage = END_DIALOGUE }
        }
    }
}