package content.region.fremennik.lunar_isle.dialogue

import content.region.fremennik.lunar_isle.plugin.LunarIslePlugin
import core.api.hasSealOfPassage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz (original SeleneDialog)
 */
@Initializable
class SeleneDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (hasSealOfPassage(player)) {
            player(Chathead.FRIENDLY, "Can you tell me a bit about your people?")
        } else {
            player(Chathead.FRIENDLY, "Hi, I...").also { stage = 10 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Ok. Like what?").also { stage++ }
            1 -> player(Chathead.HALF_ASKING, "How about the values of the Moon clan!").also { stage++ }
            2 -> npcl(Chathead.NEUTRAL, "Let me see... We value knowledge of self because it is this that gives us our strength! It is most important!").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "Well... I know things about myself. I know I like hot chocolate!").also { stage++ }
            4 -> npcl(Chathead.LAUGH, "I was meaning something a little deeper than that. We also like to see someone listen. You know how they say a wise man listens?").also { stage++ }
            5 -> player(Chathead.HALF_WORRIED, "....").also { stage++ }
            6 -> npc(Chathead.HALF_WORRIED, "Did you hear me?").also { stage++ }
            7 -> player(Chathead.HALF_WORRIED, ".... I'm listening.").also { stage++ }
            8 -> npc(Chathead.HALF_WORRIED, "Most wise.").also { stage++ }
            9 -> player(Chathead.HALF_WORRIED, "Huh?").also { stage = END_DIALOGUE }
            10 -> npc(Chathead.ANNOYED, "What are you doing here, Fremennik?!").also { stage++ }
            11 -> player(Chathead.WORRIED, "I have a seal of pass...").also { stage++ }
            12 -> npc(Chathead.ANNOYED, "No you do not! Begone!").also { stage++ }
            13 -> {
                end()
                LunarIslePlugin.returnWithoutSeal(player)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SeleneDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SELENE_4517)
}
