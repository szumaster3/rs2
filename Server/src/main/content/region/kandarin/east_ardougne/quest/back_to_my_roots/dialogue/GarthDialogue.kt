package content.region.kandarin.east_ardougne.quest.back_to_my_roots.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

class GarthDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.GARTH_2330)
        when(stage) {
            0 -> if(getQuestStage(player!!, Quests.BACK_TO_MY_ROOTS.questName) == 5) {
                playerl(Chathead.FRIENDLY, "Horacio has told me that you know a lot about taking root cuttings.").also { stage++ }
            } else if(getQuestStage(player!!, Quests.BACK_TO_MY_ROOTS.questName) == 7) {
                player("Hello, Garth.").also { stage = 32 }
            } else {
                npcl(Chathead.FRIENDLY, "Got that cutting yet?").also { stage = 20 }
            }
            1  -> npcl(Chathead.FRIENDLY, "Oo, oi. That I do.").also { stage++ }
            2  -> playerl(Chathead.FRIENDLY, "Erm... do you think you could pass on some of that knowledge to me?").also { stage++ }
            3  -> npcl(Chathead.FRIENDLY, "Oo, arr. That I could.").also { stage++ }
            4  -> playerl(Chathead.FRIENDLY, "I see. Please tell me how to take a root cutting from the Jade Vine over to the east of Shilo Village?").also { stage++ }
            5  -> npcl(Chathead.FRIENDLY, "See, you only have to ask properly and you shall gets. Now... let's get to the root of the problem.").also { stage++ }
            6  -> npcl(Chathead.FRIENDLY, "Root cuttings are very fragile, especially from that great vine. I've tried several times but never managed to keep the thing alive long enough. It doesn't seem to like to be exposed to the air much, so sealing it up some").also { stage++ }
            7  -> npcl(Chathead.FRIENDLY, "how would be good.").also { stage++ }
            8  -> playerl(Chathead.FRIENDLY, "Yes, Horacio said that, so I went to Wizard Cromperty and he told me about this magical preservation device.").also { stage++ }
            9  -> npcl(Chathead.FRIENDLY, "Oo, he is a wonderful wizard.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "Oh, yes, he's a wonderful wizard because...").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "Because?").also { stage++ }
            12 -> playerl(Chathead.FRIENDLY, "Because... he reminded me of this pot lid to seal the cutting away in a pot.").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "Oo, oi. That looks about right, though you might need to try several times to find a cutting that will take. Okay, tools you'll need for taking the cutting would be a plant pot full of earth like you can use for trees,").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "secateurs and obviously a spade to dig down to the roots. You'll also need to do this right close to the main trunk; I had no success at all with the smaller roots further out. That might prove a bit of a problem.").also { stage++ }
            15 -> playerl(Chathead.FRIENDLY, "Oh? What's the problem?").also { stage++ }
            16 -> npcl(Chathead.FRIENDLY, "Well, you might have a problem getting to the main roots now, it's been a while since I last tried... and even then it wasn't easy at all. You'll definitely need yer wood hatchet and something to hack down the jungle.").also { stage++ }
            17 -> npcl(Chathead.FRIENDLY, "It's kind of wild and overgrown - make sure you have an escape root.").also { stage++ }
            18 -> playerl(Chathead.FRIENDLY, "Oh dear. I should go prepared then.").also { stage++ }
            19 -> npcl(Chathead.FRIENDLY, "Oo, oi. Most definitely. You'll have problems if you're not prepared. Just like soil if it's not been weeded. Don't forget to seal that cutting away as soon as it takes, else you'll be needing to go back there again.").also {
                setVarbit(player!!, Vars.VARBIT_QUEST_BACK_TO_MY_ROOTS_PROGRESS_4055, 35, true)
                setQuestStage(player!!, Quests.BACK_TO_MY_ROOTS.questName, 6)
                stage = END_DIALOGUE
            }
            20 -> playerl(Chathead.FRIENDLY, "No, do you have any more cutting remarks for me today?").also { stage++ }
            21 -> npcl(Chathead.FRIENDLY, "Oo. That was almost funny. You should quit farming and practice your comedy.").also { stage++ }
            22 -> playerl(Chathead.FRIENDLY, "Please tell me again about root cuttings from the Jade Vine to the east of Shilo Village.").also { stage++ }
            23 -> npcl(Chathead.FRIENDLY, "Oo! Still not managed it?").also { stage++ }
            24 -> playerl(Chathead.FRIENDLY, "No. Not yet. You know - people who throw dirt are sure to lose ground.").also { stage++ }
            25 -> npcl(Chathead.FRIENDLY, "Oo, another funny... Well done, when are you going to make a career of it?").also { stage++ }
            26 -> playerl(Chathead.FRIENDLY, "...").also { stage++ }
            27 -> npcl(Chathead.FRIENDLY, "Errr... yes, right then. Tools you'll need for taking the cutting would be a plant pot full of earth like you can use for trees, secateurs and obviously a spade to dig down to the roots. Don't forget").also { stage++ }
            28 -> npcl(Chathead.FRIENDLY, "your sealed potty thing that the mad wizard told you about. You'll also need to do this right close to the main trunk, I had no success at all with the smaller roots further out. But that might prove a bit of a problem").also { stage++ }
            29 -> npcl(Chathead.FRIENDLY, "because of the tangled mess it all is now. Oo, you might also need to try several times to get your cutting to take. Don't' forget to seal that cutting away as soon as it takes, else you'll be needing to go back").also { stage++ }
            30 -> npcl(Chathead.FRIENDLY, "there again.").also { stage++ }
            31 -> playerl(Chathead.FRIENDLY, "Right. Okay.").also { stage = END_DIALOGUE }
            32 -> npcl(Chathead.HAPPY, "Oo! I see from your face that you have managed to grow a cutting successfully! Well done.").also { stage++ }
            33 -> if(inInventory(player!!, Items.SEALED_POT_11777) || inBank(player!!, Items.SEALED_POT_11777)) {
                player("Yes, it was a case of trowel and error.").also { stage++ }
            } else {
                player("Yes.. I did. But I lost it somewhere.").also { stage = 39 }
            }
            34 -> npcl(Chathead.FRIENDLY, "That was a really seedy pun. I think you should take your cutting and leaf.").also { stage++ }
            35 -> player(Chathead.FRIENDLY, "Me?! That was even worse! So where should I grow?").also { stage++ }
            36 -> npcl(Chathead.FRIENDLY, "For the love of Guthix, please see Horacio as soon as possible, my poor ears won't take mulch more!").also { stage++ }
            37 -> playerl(Chathead.HAPPY, "Okay, okay, I'm growing, I'm growing!").also { stage++ }
            38 -> sendDialogue(player!!, "Garth threatens you with a spade. You think it's time to leave.").also { stage = END_DIALOGUE }
            39 -> npcl(Chathead.FRIENDLY, "Oooo. No, no, no, no. I gots it right here. Found it laying just over there on the hill, had a little peek in and knew it was your work. It's still alive.").also { stage++ }
            40 -> playerl(Chathead.FRIENDLY, "Excellent! May I have it please?").also { stage++ }
            41 -> npcl(Chathead.FRIENDLY, "Oo, oi, young sir. 'Ere you go.").also { stage++ }
            42 -> playerl(Chathead.FRIENDLY, "Thank you very much!").also { stage++ }
            43 -> npcl(Chathead.FRIENDLY, "Yer welcome. Go take it to Horacio now, else he'll be gettin' worried.").also {
                addItem(player!!, Items.SEALED_POT_11777)
                stage = END_DIALOGUE
            }
        }
    }
}