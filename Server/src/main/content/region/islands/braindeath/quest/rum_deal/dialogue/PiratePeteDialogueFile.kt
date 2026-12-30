package content.region.islands.braindeath.quest.rum_deal.dialogue

import content.region.islands.braindeath.quest.rum_deal.cutscene.TeleportCutscene
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Sounds

class PiratePeteDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.DEAL_PETE_2825)
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello there!").also { stage++ }
            1 -> npc(Chathead.NEUTRAL, "Mornin'.").also { stage++ }
            2 -> npc(Chathead.SUSPICIOUS, "Hey...you're an adventurer, right?").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "Yes I am!").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "Got any quests for me?").also { stage++ }
            5 -> npc(Chathead.NEUTRAL, "Yeah, I do, as a matter of fact!").also { stage++ }
            6 -> npc(Chathead.NEUTRAL, "(Ahem.)").also { stage++ }
            7 -> npc(Chathead.SAD, "I am a poor, dispossessed nobleman, forced by", "circumstance to lurk in the middle of nowhere, soliciting", "help from passers-by.").also { stage++ }
            8 -> npc(Chathead.SAD, "You see, my fiendish half-brother has seized my estates", "and forced me into exile.").also { stage++ }
            9 -> npc(Chathead.SAD, "The simple lemon farmers suffer under his tyrannous", "yoke, and only a brave adventurer can lift his iron boot", "from the neck of the poor.").also { stage++ }
            10 -> npc(Chathead.SAD, "To reclaim my lands I will need to have my family", "sword returned to me so that I may present it as proof", "of my rulership.").also { stage++ }
            11 -> npc(Chathead.ASKING, "Will you help me find my family sword?").also { stage++ }
            12 -> options("Yes!", "No.").also { stage++ }
            13 -> when (buttonID) {
                1 -> player(Chathead.NEUTRAL, "Yes! Your uncorroborated sob story has touched my", "heart. When do we set off?").also { stage += 3 }
                2 -> player("No, I don't think I'll help you out this time.").also { stage++ }
            }
            14 -> npc(Chathead.SAD, "Look, I think I'll wait here for someone a little", "more... you know...").also { stage++ }
            15 -> npc(Chathead.SAD, "...heroic.").also { stage = END_DIALOGUE }
            16 -> npc(Chathead.HAPPY, "You'll help! Wonderful!").also { stage++ }
            17 -> npc(Chathead.SAD, "But, alas, my half brother has a powerful ally, the", "mighty demon...").also { stage++ }
            18 -> npc(Chathead.SUSPICIOUS, "Err...").also { stage++ }
            19 -> npc(Chathead.SUSPICIOUS, "Err...Barrelor!").also { stage++ }
            20 -> npc(Chathead.SAD, "Yes, the mighty, fearsome, tall, deadly, oaken, round", "demon Barrelor the Destroyer.").also { stage++ }
            21 -> player(Chathead.HALF_ASKING, "Barrelor?").also { stage++ }
            22 -> npc(Chathead.ANGRY, "That's what I said!").also { stage++ }
            23 -> npc(Chathead.SAD, "Barrelor is an awesome opponent, and to reclaim my", "family sword you will need to defeat him, for he guards", "it within the deadly Trapped Pit of Barrelor.").also { stage++ }
            24 -> npc(Chathead.HALF_ASKING, "Wanna give it a shot?").also { stage++ }
            25 -> options("Of course, I fear no demon!", "Not a chance, this sounds too dangerous.").also { stage++ }
            26 -> when (buttonID) {
                1 -> player(Chathead.HAPPY, "Of course, I fear no demon!").also { stage++ }
                2 -> player("Not a chance, this sounds too dangerous.").also { stage = 14 }
            }
            27 -> npc(Chathead.HAPPY, "Atta " + if (!player!!.isMale) "girl" else "boy" + "!").also { stage++ }
            28 -> npc(Chathead.HAPPY, "When I am reinstated in my rightful place, I will not", "be a very wealthy man, as my half-brother has", "squandered my family fortune.").also { stage++ }
            29 -> npc(Chathead.HAPPY, "However, I will gladly give you every bent penny of", "what is left, and starve in the gutter with my many,", "adorable children, if you say you will help me.").also { stage++ }
            30 -> options("Nonsense! Keep the money!", "Great, I'll take the cash in used coins please.").also { stage++ }
            31 -> when (buttonID) {
                1 -> player(Chathead.HAPPY, "Nonsense! Keep the money! I will dispose of this evil", "half-brother of yours and leave you what little money is", "left to feed your family.").also { stage += 2 }
                2 -> player("Great, I'll take the cash in used coins please.").also { stage++ }
            }
            32 -> npc("Er...").also { stage = 14 }
            33 -> npcl(Chathead.HAPPY, "Wonderful! Just pick up your diversion and we'll leave!").also { stage++ }
            34 -> player(Chathead.HALF_ASKING, "What diversion?").also {
                if (player!!.location.x == 3681) {
                    player!!.faceLocation(Location(3683, 3537, 0))
                } else {
                    player!!.faceLocation(Location(3680, 3534, 0))
                }
                stage++
            }
            35 -> {
                end()
                lock(player!!, 3)
                findNPC(NPCs.DEAL_PETE_2825)?.let { animate(it, Animations.FREMSAGA_SKALDRUN_READY_806) }
                sendChat(player!!, "Ow!")
                queueScript(player!!,3,QueueStrength.SOFT){
                    sendGraphics(Graphics(shared.consts.Graphics.STUNNED_1_80, 96), player!!.location)
                    playAudio(player!!, Sounds.STUNNED_2727)
                    TeleportCutscene(player!!).start()
                    return@queueScript stopExecuting(player!!)
                }
            }
        }
    }
}
