package content.region.kandarin.witchaven.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class WitchavenVillagerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Hello there.").also { stage = conversations.random() }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendDialogue("Their eyes are staring vacantly into space.").also { stage++ }
            1 -> npc(Chathead.NEUTRAL, "Ye mariners all, as ye pass by,").also { stage++ }
            2 -> npc(Chathead.NEUTRAL, "Come in and drink if you are dry,").also { stage++ }
            3 -> npc(Chathead.NEUTRAL, "Come spend, me lads, your money brisk,").also { stage++ }
            4 -> npc(Chathead.NEUTRAL, "And pop your nose in a jug of this.").also { stage++ }
            5 -> player(Chathead.NEUTRAL, "You're not fooling anyone you know.").also { stage++ }
            6 -> npc(Chathead.NEUTRAL, "We fooled you easily enough.").also { stage = END_DIALOGUE }

            7 -> sendDialogue("Their eyes are staring vacantly into space.").also { stage++ }
            8 -> npc(Chathead.NEUTRAL, "Free. She is free...").also { stage++ }
            9 -> player(Chathead.NEUTRAL, "What?").also { stage++ }
            10 -> npc(Chathead.NEUTRAL, "The mother is free.").also { stage = END_DIALOGUE }

            11 -> sendDialogue("Their eyes are staring vacantly into space.").also { stage++ }
            12 -> npc(Chathead.NEUTRAL, "You! You did it!").also { stage++ }
            13 -> player(Chathead.NEUTRAL, "I didn't mean to!").also { stage++ }
            14 -> npc(Chathead.NEUTRAL, "You killed him!").also { stage++ }
            15 -> player(Chathead.NEUTRAL, "It was an accide... Killed who?").also { stage++ }
            16 -> npc(Chathead.NEUTRAL, "Our Prince, you killed our Prince.").also { stage++ }
            17 -> player(Chathead.NEUTRAL, "Oh that, yes I did.").also { stage++ }
            18 -> npc(Chathead.NEUTRAL, "Leave us alone.").also { stage = 99 }

            19 -> sendDialogue("Their eyes are staring vacantly into space.").also { stage++ }
            20 -> npc(Chathead.NEUTRAL, "Soon now... So soon...").also { stage++ }
            21 -> npc(Chathead.NEUTRAL, "The stars are almost right.").also { stage++ }
            22 -> player(Chathead.NEUTRAL, "For what?").also { stage++ }
            23 -> npc(Chathead.NEUTRAL, ". . .").also { stage = END_DIALOGUE }

            24 -> sendDialogue("Their eyes are staring vacantly into space.").also { stage++ }
            25 -> npc(Chathead.NEUTRAL, "Ahh, our saviour.").also { stage++ }
            26 -> player(Chathead.NEUTRAL, "Please don't remind me.").also { stage++ }
            27 -> npc(Chathead.NEUTRAL, "Do not worry, soon your regret will be gone.").also { stage++ }
            28 -> player(Chathead.NEUTRAL, "If you think you will get to me...").also { stage++ }
            29 -> npc(Chathead.NEUTRAL, "All in good time.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = WitchavenVillagerDialogue(player)

    override fun getIds(): IntArray =
        intArrayOf(
            NPCs.SLUG2_VILLAGER1_STAGE1_4883,
            NPCs.SLUG2_VILLAGER1_STAGE2_4884,
            NPCs.SLUG2_VILLAGER2_STAGE1_4885,
            NPCs.SLUG2_VILLAGER2_STAGE2_4886,
            NPCs.SLUG2_VILLAGER3_STAGE1_4887,
            NPCs.SLUG2_VILLAGER3_STAGE2_4888,
        )

    companion object {
        private val conversations = arrayOf(0, 7, 11, 19, 24)
    }
}
