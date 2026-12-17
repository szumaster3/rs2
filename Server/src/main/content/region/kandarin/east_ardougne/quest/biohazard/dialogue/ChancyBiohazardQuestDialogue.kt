package content.region.kandarin.east_ardougne.quest.biohazard.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Chancy dialogue.
 *
 * # Relations
 * - [Biohazard][content.region.kandarin.east_ardougne.quest.biohazard]
 */
@Initializable
class ChancyBiohazardQuestDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        val delivered = getAttribute(player, GameAttributes.FIRST_VIAL_CORRECT, false) ||
            getAttribute(player, GameAttributes.FIRST_VIAL_WRONG, false)
        val questStage = getQuestStage(player, Quests.BIOHAZARD.questName)
        val inRimmington = npc.id == NPCs.CHANCY_338

        when {
            inRimmington && delivered -> {
                npcl(FaceAnim.NEUTRAL, "Look, I've got your vial but I'm not taking two. I always like to play the percentages.").also { stage = END_DIALOGUE }
            }

            !GameWorld.settings!!.isMembers && inRimmington -> {
                player(FaceAnim.HALF_ASKING, "Hello! Playing Solitaire?!")
            }

            !GameWorld.settings!!.isMembers && !inRimmington -> {
                player(FaceAnim.HALF_ASKING, "Good morning.")
                stage = 2
            }

            !inRimmington && delivered -> {
                player("Hi, thanks for doing that.")
                stage = 12
            }

            inRimmington && questStage in 10..15 -> {
                player("Hello, I've got a vial for you to take to Varrock.")
                stage = 4
            }

            else -> {
                sendMessage(player, "Chancy doesn't feel like talking.")
                stage = END_DIALOGUE
            }
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(FaceAnim.FRIENDLY, "Hush - I'm trying to perfect the art of dealing off the bottom of the deck.").also { stage++ }
            1 -> npcl(FaceAnim.NEUTRAL, "Whatever you want, come back later on a members' world and I'll speak to you then.").also { stage = END_DIALOGUE }

            2 -> npcl(FaceAnim.FRIENDLY, "Leave me alone - I'm trying to find my gambling buddies!").also { stage++ }
            3 -> npcl(FaceAnim.NEUTRAL, "Whenever you want, come back on a members' world and I'll speak to you then.").also { stage = END_DIALOGUE }

            4 -> npc(FaceAnim.SCARED, "Tssch... that chemist asks for a lot for the wages he", "pays.").also { stage++ }
            5 -> player("Maybe you should ask him for more money.").also { stage++ }
            6 -> npc("Nah... I just use my initiative here and there.").also { stage++ }
            7 -> options("You give him the vial of ethenea...", "You give him the vial of liquid honey...", "You give him the vial of sulphuric broline...").also { stage++ }
            8 -> {
                val (vial, name) = when (buttonId) {
                    1 -> Items.ETHENEA_415 to "ethenea"
                    2 -> Items.LIQUID_HONEY_416 to "liquid honey"
                    else -> Items.SULPHURIC_BROLINE_417 to "sulphuric broline"
                }
                if (!removeItem(player!!, vial)) {
                    sendMessage(player!!, "You can't give him what you don't have.")
                    end()
                } else {
                    sendMessage(player!!, "You give him the vial of $name.")
                    val key = if (vial == Items.LIQUID_HONEY_416) GameAttributes.FIRST_VIAL_CORRECT else GameAttributes.FIRST_VIAL_WRONG
                    setAttribute(player!!, key, true)
                    player("Right. I'll see you later in the Dancing Donkey Inn.")
                    stage = 9
                }
            }
            9 -> npc("Be Lucky!").also { stage = 10 }
            10 -> end()

            12 -> {
                if (getAttribute(player, GameAttributes.FIRST_VIAL_CORRECT, false)) {
                    npc("No problem.")
                    stage = 13
                } else {
                    npcl(FaceAnim.FRIENDLY, "No problem. I've got some money for you actually.")
                    stage = 15
                }
            }
            13 -> npc("Next time give me something more valuable...", "I couldn't get anything for this on the blackmarket.").also { stage = 14 }
            14 -> {
                sendMessage(player!!, "He gives you the vial of liquid honey.")
                addItemOrDrop(player!!, Items.LIQUID_HONEY_416, 1)
                removeAttribute(player!!, GameAttributes.FIRST_VIAL_CORRECT)
                player("That was the idea.")
                stage = 26
            }
            15 -> playerl(FaceAnim.FRIENDLY, "What do you mean?").also { stage++ }
            16 -> npcl(FaceAnim.FRIENDLY, "Well, it turns out that potion you gave me, was quite valuable...").also { stage++ }
            17 -> playerl(FaceAnim.FRIENDLY, "What?").also { stage++ }
            18 -> npcl(FaceAnim.FRIENDLY, "I know that I probably shouldn't have sold it... but some friends and I were having a little wager, the odds were just too good!").also { stage++ }
            19 -> playerl(FaceAnim.FRIENDLY, "You sold my vial and gambled with the money?!").also { stage++ }
            20 -> npcl(FaceAnim.FRIENDLY, "Actually yes... but praise be to Saradoming because I won! So all's well that ends well right?").also { stage++ }
            21 -> options("No! Nothing could be further from the truth!", "You have no idea what you have just done!").also { stage++ }
            22 -> when (buttonId) {
                1 -> playerl(FaceAnim.FRIENDLY, "No! Nothing could be further from the truth!").also { stage++ }
                2 -> playerl(FaceAnim.FRIENDLY, "You have no idea what you have just done!").also { stage = 24 }
            }
            23 -> npcl(FaceAnim.HALF_THINKING, "Well, there's no pleasing some people.").also { stage = 25 }
            24 -> npcl(FaceAnim.HALF_THINKING, "Ignorance is bliss I'm afraid.").also { stage = 25 }
            25 -> {
                end()
                removeAttribute(player, GameAttributes.FIRST_VIAL_WRONG)
            }
            26 -> end()
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ChancyBiohazardQuestDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CHANCY_338, NPCs.CHANCY_339)
}
