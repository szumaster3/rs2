package content.region.realms.zanaris.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Fairy dialogue.
 * @author qmqz
 */
@Initializable
class FairyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when ((0..6).random()) {
            0 -> npcl(Chathead.OLD_CALM_TALK1, "Err, hello. Do you have any idea what a Winter Fairy actually does?").also { stage = 10 }
            1 -> npcl(Chathead.OLD_DISTRESSED, "Have you got any idea where Burthorpe is? The co-ordinator says I need to go there and paint all the leaves yellow, but I've never heard of that place!").also { stage = END_DIALOGUE }
            2 -> npcl(Chathead.OLD_DISTRESSED, "Be careful when you pick mushrooms near the strange ruins to the south. Some of them will try to eat you!").also { stage = END_DIALOGUE }
            3 -> npcl(Chathead.OLD_DISTRESSED, "I'm afraid I can't stop to chat. I've just been told to get ready to go to Etceteria for some reason or other!").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.OLD_CALM_TALK2, "Picking mushrooms near the forge will probably end quite badly for you. Not as bad as the ones by the strange ruins to the south though. They're much bigger.").also { stage = END_DIALOGUE }
            5 -> npc(Chathead.OLD_DISTRESSED, "Sorry, I can't talk I'm looking for Sarah-Jane!").also { stage = END_DIALOGUE }
            6 -> npc(Chathead.OLD_CALM_TALK2, "Is your name Freddie, and are you losing your teeth?").also { stage = 20 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            10 -> player(Chathead.THINKING, "No, no idea at all.").also { stage++ }
            11 -> npcl(Chathead.OLD_DISTRESSED, "Oh, pity. Neither do I, but I'm supposed to be one this week.").also { stage = END_DIALOGUE }
            20 -> player(Chathead.THINKING, "Err, no. I'm afraid not.").also { stage++ }
            21 -> npcl(Chathead.OLD_CALM_TALK2, "Oh, right. You don't have any idea where I can find him do you?").also { stage++ }
            22 -> player(Chathead.NEUTRAL, "No, I don't know that either.").also { stage++ }
            23 -> npcl(Chathead.OLD_CALM_TALK1, "Oh, ok then. If you do find out please let me know. The co-ordinator has sent me to find him.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FairyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(
        NPCs.FAIRY2_BANDAGES_4443,
        NPCs.FAIRY2_BROKEN_LEG_4444,
        NPCs.FAIRY2_SLING_ARM_4445,
        NPCs.FAIRY2_NO_ARM_4446,
        NPCs.FAIRY_LADDER_ATTENDANT_567,
        NPCs.FAIRY_57,
    )
}
