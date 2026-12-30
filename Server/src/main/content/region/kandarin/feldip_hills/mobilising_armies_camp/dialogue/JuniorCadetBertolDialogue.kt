package content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue

import core.api.inEquipment
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Junior Cadet Bertol dialogue.
 */
class JuniorCadetBertolDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.ASKING, "Hello, what's your job?").also { stage++ }
            1 -> npcl(Chathead.NEUTRAL, "One of upmost importance.").also { stage++ }
            2 -> playerl(Chathead.ASKING, "Which is?").also { stage++ }
            3 -> {
                if (isWearingHamRobes()) {
                    npcl(Chathead.NEUTRAL, "Well, I see from your clothes that you're a member of H.A.M. I am too.")
                    stage = 40
                } else {
                    npcl(Chathead.NEUTRAL, "It's so incredibly top-secret that I'd have to kill you if you found out.")
                    stage = if (inEquipment(player!!, Items.RING_OF_CHAROS_A_6465)) 10 else 20
                }
            }

            10 -> showTopics(
                Topic("Best I not prod further, then.", 11),
                Topic("I can keep a secret. (Charm.)", 12),
            )
            11 -> playerl(Chathead.NEUTRAL, "Best I not prod further, then.").also { stage = END_DIALOGUE }
            12 -> playerl(Chathead.NEUTRAL, "I can keep a secret.").also { stage++ }
            13 -> npcl(Chathead.NEUTRAL, "Very well. I'm a member of H.A.M.").also { stage = 40 }

            20 -> playerl(Chathead.NEUTRAL, "I can keep a secret.").also { stage++ }
            21 -> npcl(Chathead.NEUTRAL, "The knowledge alone would fry your little brain.").also { stage++ }
            22 -> playerl(Chathead.NEUTRAL, "I doubt it.").also { stage++ }
            23 -> npcl(Chathead.ANNOYED, "It so would!").also { stage++ }
            24 -> playerl(Chathead.NEUTRAL, "Wouldn't.").also { stage++ }
            25 -> npcl(Chathead.ANNOYED, "Would.").also { stage++ }
            26 -> playerl(Chathead.NEUTRAL, "Wouldn't.").also { stage++ }
            27 -> npcl(Chathead.ANNOYED, "Would.").also { stage++ }
            28 -> playerl(Chathead.ANNOYED, "Wouldn't times ten!").also { stage++ }
            29 -> npcl(Chathead.ANNOYED, "Would times infinity!").also { stage++ }
            30 -> playerl(Chathead.NEUTRAL, "Prove it.").also { stage++ }
            31 -> npcl(Chathead.NEUTRAL, "Okay, I'm under cover as...ah you almost had me, there.").also { stage++ }
            32 -> playerl(Chathead.HALF_GUILTY, "Ah, so close!").also { stage = END_DIALOGUE }

            40 -> showTopics(
                Topic(Chathead.ASKING, "What's H.A.M.?", 41),
                Topic(Chathead.ASKING, "What's H.A.M. got to do with this command centre?", 50),
                Topic(Chathead.ASKING, "What have you done while undercover?", 70),
                Topic(Chathead.NEUTRAL, "I've heard enough.", 80),
            )
            41 -> npcl(Chathead.NEUTRAL, "It stands for 'Humans Against Monsters': a group keen on enforcing that humans are all that belongs on RuneScape.").also { stage = 40 }

            50 -> npcl(Chathead.ANNOYED, "Open your eyes! It's crawling with all manner of disgusting creatures. At least they've got one thing right - humans are officers rather than grunts.").also { stage++ }
            51 -> playerl(Chathead.ASKING, "But what can H.A.M. do about it?").also { stage++ }
            52 -> npcl(Chathead.NEUTRAL, "My friend, I'm on a mission to stop it all - by any means necessary.").also { stage++ }
            53 -> showTopics(
                Topic(Chathead.NEUTRAL, "I wish you good luck.", 54),
                Topic(Chathead.NEUTRAL, "How awful.", 60),
            )
            54 -> npcl(Chathead.NEUTRAL, "Thanks. I can assure you that I'll need no luck with the ingenuity of my plans.").also { stage = 40 }

            60 -> npcl(Chathead.ANNOYED, "There's nothing awful about my mission.").also { stage++ }
            61 -> playerl(Chathead.NEUTRAL, "I disagree. Give me one reason why I shouldn't head to an officer and tell them of your secret agenda.").also { stage++ }
            62 -> npcl(Chathead.NEUTRAL, "Do as you wish. He'll never believe some stranger over a cadet.").also { stage++ }
            63 -> playerl(Chathead.NEUTRAL, "You mean junior cadet.").also { stage++ }
            64 -> npcl(Chathead.ANNOYED, "How observant of you.").also { stage = 40 }

            70 -> npcl(Chathead.NEUTRAL, "Plenty! Spreading rumours, sabotaging special units; recently, I've hit upon mixing up the battle orders so commanders end up travelling to the wrong destinations! He he.").also { stage++ }
            71 -> playerl(Chathead.NEUTRAL, "Cunning.").also { stage = 40 }

            80 -> npcl(Chathead.NEUTRAL, "Fine by me.").also { stage = END_DIALOGUE }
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