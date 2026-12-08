package content.region.kandarin.yanille.dialogue

import content.region.kandarin.west_ardougne.diary.dialogue.AleckDiaryDialogue
import core.api.openDialogue
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class AleckDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player("Hello.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(FaceAnim.FRIENDLY, "Hello, hello, and a most warm welcome to my Hunter Emporium. We have everything the discerning Hunter could need.").also { stage = 1 }
            1 -> npcl(FaceAnim.FRIENDLY, "Would you like me to show you our range of equipment? Or was there something specific you were after?").also { stage = 2 }
            2 -> showTopics(
                Topic("Talk about Hunter Emporium", 3, true),
                Topic("About the Task System...", 40, true)
            )
            3 -> showTopics(
                Topic("Okay, let's see what you've got.", 4),
                Topic("I'm not interested, thanks.", 5),
                Topic("Who's that guy over there?", 6),
                Topic("Do you have any Hunter wisdom to share?", 10)
            )
            4 -> {
                end()
                openNpcShop(player, NPCs.ALECK_5110)
            }
            5 -> npcl(FaceAnim.FRIENDLY, "Well, if you do ever find yourself in need of the finest Hunter equipment available, then you know where to come.").also { stage = END_DIALOGUE }
            6 -> npcl(FaceAnim.THINKING, "Him? I think he might be crazy. Either that or he's seeking attention.").also { stage = 7 }
            7 -> npcl(FaceAnim.FRIENDLY, "He keeps trying to sell me these barmy looking weapons he's invented. I can't see them working, personally.").also { stage = END_DIALOGUE }
            10 -> npcl(FaceAnim.FRIENDLY, "Some creatures can be particularly fond of certain food. If you bait your trap it's more likely that you'll catch the critters.").also { stage = 11 }
            11 -> player("So, I need to use bait?").also { stage = 12 }
            12 -> npcl(FaceAnim.FRIENDLY, "Sometimes it's essential. I remember when I was hunting in Isafdar, the animals there wouldn't even look at a trap unless I used bait.").also { stage = 13 }
            13 -> npc("Those pawya and grenwalls aren't easily fooled.").also { stage = 14 }
            14 -> showTopics(
                Topic("How did you find out which bait to use?", 15),
                Topic("Thanks for your help.", 18)
            )
            15 -> npcl(FaceAnim.FRIENDLY, "After watching them for a while I noticed that the grenwalls ate the pawya, so I realised I could use pawya meat to catch grenwall.").also { stage = 16 }
            16 -> player("But how did you catch the pawya to start with?").also { stage = 17 }
            17 -> npcl(FaceAnim.FRIENDLY, "That was harder to figure out. I could tell they didn't eat meat, so I tried other baits and found out that they couldn't resist papaya fruit.").also { stage = 19 }
            18 -> npc("It's always a pleasure to share Hunter knowledge.").also { stage = 19 }
            19 -> npcl(FaceAnim.FRIENDLY, "Anyway, would you like me to show you our range of equipment or was there something specific you were after?").also { stage = 3 }
            40 -> openDialogue(player, AleckDiaryDialogue(), npc!!)
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = AleckDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.ALECK_5110)
}
