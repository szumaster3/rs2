package content.region.kandarin.feldip.mobarmiescamp.dialogue

import core.api.inEquipment
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Junior Cadet Bertol dialogue.
 */
class JuniorCadetBertolDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(FaceAnim.ASKING, "Hello, what's your job?").also { stage++ }
            1 -> npcl(FaceAnim.NEUTRAL, "One of upmost importance.").also { stage++ }
            2 -> playerl(FaceAnim.ASKING, "Which is?").also { stage++ }
            3 -> {
                if (isWearingHamRobes()) {
                    npcl(FaceAnim.NEUTRAL, "Well, I see from your clothes that you're a member of H.A.M. I am too.")
                    stage = 40
                } else {
                    npcl(FaceAnim.NEUTRAL, "It's so incredibly top-secret that I'd have to kill you if you found out.")
                    stage = if (inEquipment(player!!, Items.RING_OF_CHAROS_A_6465)) 10 else 20
                }
            }

            10 -> showTopics(
                Topic("Best I not prod further, then.", 11),
                Topic("I can keep a secret. (Charm.)", 12),
            )
            11 -> playerl(FaceAnim.NEUTRAL, "Best I not prod further, then.").also { stage = END_DIALOGUE }
            12 -> playerl(FaceAnim.NEUTRAL, "I can keep a secret.").also { stage++ }
            13 -> npcl(FaceAnim.NEUTRAL, "Very well. I'm a member of H.A.M.").also { stage = 40 }

            20 -> playerl(FaceAnim.NEUTRAL, "I can keep a secret.").also { stage++ }
            21 -> npcl(FaceAnim.NEUTRAL, "The knowledge alone would fry your little brain.").also { stage++ }
            22 -> playerl(FaceAnim.NEUTRAL, "I doubt it.").also { stage++ }
            23 -> npcl(FaceAnim.ANNOYED, "It so would!").also { stage++ }
            24 -> playerl(FaceAnim.NEUTRAL, "Wouldn't.").also { stage++ }
            25 -> npcl(FaceAnim.ANNOYED, "Would.").also { stage++ }
            26 -> playerl(FaceAnim.NEUTRAL, "Wouldn't.").also { stage++ }
            27 -> npcl(FaceAnim.ANNOYED, "Would.").also { stage++ }
            28 -> playerl(FaceAnim.ANNOYED, "Wouldn't times ten!").also { stage++ }
            29 -> npcl(FaceAnim.ANNOYED, "Would times infinity!").also { stage++ }
            30 -> playerl(FaceAnim.NEUTRAL, "Prove it.").also { stage++ }
            31 -> npcl(FaceAnim.NEUTRAL, "Okay, I'm under cover as...ah you almost had me, there.").also { stage++ }
            32 -> playerl(FaceAnim.HALF_GUILTY, "Ah, so close!").also { stage = END_DIALOGUE }

            40 -> showTopics(
                Topic(FaceAnim.ASKING, "What's H.A.M.?", 41),
                Topic(FaceAnim.ASKING, "What's H.A.M. got to do with this command centre?", 50),
                Topic(FaceAnim.ASKING, "What have you done while undercover?", 70),
                Topic(FaceAnim.NEUTRAL, "I've heard enough.", 80),
            )
            41 -> npcl(FaceAnim.NEUTRAL, "It stands for 'Humans Against Monsters': a group keen on enforcing that humans are all that belongs on RuneScape.").also { stage = 40 }

            50 -> npcl(FaceAnim.ANNOYED, "Open your eyes! It's crawling with all manner of disgusting creatures. At least they've got one thing right - humans are officers rather than grunts.").also { stage++ }
            51 -> playerl(FaceAnim.ASKING, "But what can H.A.M. do about it?").also { stage++ }
            52 -> npcl(FaceAnim.NEUTRAL, "My friend, I'm on a mission to stop it all - by any means necessary.").also { stage++ }
            53 -> showTopics(
                Topic(FaceAnim.NEUTRAL, "I wish you good luck.", 54),
                Topic(FaceAnim.NEUTRAL, "How awful.", 60),
            )
            54 -> npcl(FaceAnim.NEUTRAL, "Thanks. I can assure you that I'll need no luck with the ingenuity of my plans.").also { stage = 40 }

            60 -> npcl(FaceAnim.ANNOYED, "There's nothing awful about my mission.").also { stage++ }
            61 -> playerl(FaceAnim.NEUTRAL, "I disagree. Give me one reason why I shouldn't head to an officer and tell them of your secret agenda.").also { stage++ }
            62 -> npcl(FaceAnim.NEUTRAL, "Do as you wish. He'll never believe some stranger over a cadet.").also { stage++ }
            63 -> playerl(FaceAnim.NEUTRAL, "You mean junior cadet.").also { stage++ }
            64 -> npcl(FaceAnim.ANNOYED, "How observant of you.").also { stage = 40 }

            70 -> npcl(FaceAnim.NEUTRAL, "Plenty! Spreading rumours, sabotaging special units; recently, I've hit upon mixing up the battle orders so commanders end up travelling to the wrong destinations! He he.").also { stage++ }
            71 -> playerl(FaceAnim.NEUTRAL, "Cunning.").also { stage = 40 }

            80 -> npcl(FaceAnim.NEUTRAL, "Fine by me.").also { stage = END_DIALOGUE }
        }
    }

    /**
     * Checks whether the player is wearing any piece of H.A.M. clothing.
     */
    private fun isWearingHamRobes(): Boolean {
        val player = player ?: return false
        return HAM_ROBES.any { inEquipment(player, it) }
    }

    companion object {
        private val HAM_ROBES = intArrayOf(
            Items.H_A_M_SHIRT_4298,
            Items.H_A_M_ROBE_4300,
            Items.H_A_M_HOOD_4302,
            Items.H_A_M_CLOAK_4304,
            Items.H_A_M_LOGO_4306,
            Items.H_A_M_GLOVES_4308,
            Items.H_A_M_BOOTS_4310
        )
    }
}