package content.region.asgarnia.falador.dialogue

import content.global.plugins.iface.PhotoBoothInterface
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.world.GameWorld
import core.tools.START_DIALOGUE

/**
 * Represents the Iconis photo booth dialogue.
 */
class IconisDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            START_DIALOGUE -> {
                if (GameWorld.settings?.isMembers != true) {
                    npcl(Chathead.FRIENDLY, "Good day! I'm afraid you can't use the booth's services on a non-members world. Film costs a lot you know!").also { stage = 99 }
                } else {
                    npcl(Chathead.FRIENDLY, "Good day! Would you like to have your picture taken?").also { stage = 1 }
                }
            }

            1 -> options("Yes, please!", "No, thank you.", "What are the pictures for?", "How does it work?", "Is it safe?").also { stage++ }

            2 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "Yes please!").also { stage = 10 }
                2 -> playerl(Chathead.FRIENDLY, "No, thank you.").also { stage = 20 }
                3 -> playerl(Chathead.FRIENDLY, "What are the pictures for?").also { stage = 30 }
                4 -> playerl(Chathead.FRIENDLY, "How does it work?").also { stage = 40 }
                5 -> stage = 60.also { stage = it; handle(componentID, buttonID) }
            }

            // Taking a picture.

            10 -> {
                val time = PhotoBoothInterface.remainingTime(p)
                if (time != null) {
                    npcl(Chathead.FRIENDLY, "Sorry, you've only recently had your picture taken. You'll be able to have it taken again in $time.").also { stage = 99 }
                } else {
                    npcl(Chathead.FRIENDLY, "Just enter the tent, adjust your clothing and press the 'Take picture' button when you're ready!").also { stage++ }
                }
            }

            11 -> playerl(Chathead.HAPPY, "Thank you!").also { stage++ }

            12 -> {
                end()
                PhotoBoothInterface().enter(p)
            }

            // Declining the offer.

            20 -> npcl(Chathead.FRIENDLY, "As you wish.").also { stage = 99 }

            // What are the pictures for?

            30 -> npcl(Chathead.FRIENDLY, "The imp sends them to a mysterious web that can be found beyond this material plane.").also { stage++ }
            31 -> npcl(Chathead.FRIENDLY, "From there, they can be viewed by other adventurers to put a face to the name.").also { stage++ }
            32 -> npcl(Chathead.FRIENDLY, "For example, they'll be used to display the faces of adventurers with high skill training accomplishments.").also { stage++ }

            33 -> options("How does it work?", "Is it safe?").also { stage++ }

            34 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "How does it work?").also { stage = 40 }
                2 -> {
                    stage = 60
                    handle(componentID, buttonID)
                }
            }

            // How does it work?

            40 -> npcl(Chathead.FRIENDLY, "There's an imp in there who uses a spell to take your picture.").also { stage++ }
            41 -> npcl(Chathead.FRIENDLY, "He can only do it once every 2 hours at the moment, though, and it will take some time to process the picture. There's a lot of demand, you see.").also { stage++ }

            42 -> options("Why an imp?", "That's all, thank you.").also { stage++ }

            43 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "Why an imp?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "That's all, thank you.").also { stage = 70 }
            }
            44 -> npcl(Chathead.FRIENDLY, "Ah, good question! See, I've experimented with lots of ways of making accurate visual representations of things in a magical way.").also { stage++ }
            45 -> npcl(Chathead.FRIENDLY, "Most recently, I've been trying to modify scrying orbs to get a still picture.").also { stage++ }
            46 -> npcl(Chathead.FRIENDLY, "Because of their shape, though, they always made the subject look fat!").also { stage++ }
            47 -> npcl(Chathead.FRIENDLY, "So I came up with a scrying cube, but that made things look even worse!").also { stage++ }
            48 -> playerl(Chathead.FRIENDLY, "So what did you do?").also { stage++ }
            49 -> npcl(Chathead.FRIENDLY, "I tweaked and tweaked the shape until I got a decent picture - took me weeks to make -").also { stage++ }
            50 -> npcl(Chathead.FRIENDLY, "but then this imp just teleported in from out of nowhere right next to it. My scrying device fell on the floor and smashed.").also { stage++ }

            51 -> options("Oh, no!", "That's unfortunate.").also { stage++ }

            52 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "Oh, no!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "That's unfortunate.").also { stage++ }
            }

            53 -> npcl(Chathead.FRIENDLY, "Indeed. I caught the culprit in a magic imp box and had a word with him.").also { stage++ }
            54 -> npcl(Chathead.FRIENDLY, "He seemed rather confused that I was using orbs to take pictures. Apparently, imps have a rather handy spell for that, so I hired him!").also { stage++ }
            55 -> playerl(Chathead.FRIENDLY, "Imps take pictures?").also { stage++ }
            56 -> npcl(Chathead.FRIENDLY, "Yes. He wouldn't reveal the exact working of the spell to me, or even why they do it, but the result is very convincing.").also { stage++ }

            57 -> options("Is it safe?", "What are the pictures for?", "That's all, thank you.").also { stage++ }

            58 -> when (buttonID) {
                1 -> {
                    stage = 60
                    handle(componentID, buttonID)
                }
                2 -> playerl(Chathead.FRIENDLY, "What are the pictures for?").also { stage = 30 }
                3 -> playerl(Chathead.FRIENDLY, "That's all, thank you.").also { stage = 70 }
            }

            // Is it safe?

            60 -> npcl(Chathead.FRIENDLY, "Oh, absolutely! I've tried the procedure myself thousands of times to make sure it's safe and that there are no side effects.").also { stage++ }
            61 -> playerl(Chathead.FRIENDLY, "But are my belongings safe?").also { stage++ }
            62 -> npcl(Chathead.FRIENDLY, "Totally! I've got a few runes, orbs and trinkets in there to ensure of that.").also { stage = 99 }

            // Farewell.

            70 -> npcl(Chathead.FRIENDLY, "You're welcome!").also { stage = 99 }

            99 -> end()
        }
    }
}