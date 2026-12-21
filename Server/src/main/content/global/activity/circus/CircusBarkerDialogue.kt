package content.global.activity.circus

import content.global.activity.circus.CircusActivityPlugin.Companion.LOCATION_NAMES
import content.global.activity.circus.CircusActivityPlugin.Companion.currentLocationIndex
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

class CircusBarkerDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when(stage){
            0 -> npc(Chathead.FRIENDLY, "Come to Balthazar Beauregard's Big Top Bonanza!", "It's fun for all; with rewards for all. Come and have a", "laugh.").also { stage++ }
            1 -> player(Chathead.ASKING, "Where is it? Can you take me there?").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "The ticket vendor is currently located near " + LOCATION_NAMES[currentLocationIndex()] +".").also { stage = END_DIALOGUE }
        }
    }
}