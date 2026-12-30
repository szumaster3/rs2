package content.region.misthalin.dig_site.quest.the_dig_site.dialogue

import content.data.Quests
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class ArchaeologicalExpertDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        when (getQuestStage(player, Quests.DESERT_TREASURE.questName)) {
            1 -> {
                if (inInventory(player, Items.ETCHINGS_4654)) {
                    playerl(Chathead.FRIENDLY, "Hello, are you Terry Balando?")
                    stage = 0
                } else {
                    npcl(Chathead.FRIENDLY, "Okay, give it to me and I'll have a look for you.")
                    stage = END_DIALOGUE
                }
            }
            2 -> npcl(Chathead.FRIENDLY, "There you go, that book contains the sum of my translating ability.").also { stage = 11 }
            3 -> if (hasAnItem(player, Items.TRANSLATION_4655).container == null) {
                npcl(Chathead.FRIENDLY, "I can make another copy of the translation for you.").also { stage = 11 }
            } else {
                npcl(Chathead.FRIENDLY, "Hello again.").also { stage = 14 }
            }
            in 4..15 -> npcl(Chathead.FRIENDLY, "Hello again.").also { stage = 14 }
            else -> npcl(Chathead.FRIENDLY, "Hello. Who are you?").also { stage = 16 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "That's right.").also { stage = 21 }
            21 -> playerl(Chathead.FRIENDLY, "I was in the desert down by the Bedabin Camp, and I found an archaeologist who asked me to deliver this to you.").also { stage = 1 }

            1 -> npcl(Chathead.FRIENDLY, "You spoke to the legendary Asgarnia Smith??? Quickly, let me see what he had to give you!").also { stage++ }
            2 -> {
                if (getQuestStage(player, Quests.DESERT_TREASURE.questName) != 1 || !removeItem(player, Items.ETCHINGS_4654)) {
                    npcl(Chathead.FRIENDLY, "Okay, give it to me and I'll have a look for you.")
                    stage = END_DIALOGUE
                } else {
                    setQuestStage(player, Quests.DESERT_TREASURE.questName, 2)
                    playerl(Chathead.ASKING, "So what does the inscription say? Anything interesting?")
                    stage++
                }
            }
            3 -> npcl(Chathead.FRIENDLY, "This... this is fascinating! These cuneiform's seem to predate even the settlement we are excavating here... Yes, yes, this is most interesting indeed!").also { stage++ }
            4 -> playerl(Chathead.ASKING, "Can you translate it for me?").also { stage++ }
            5 -> npc(Chathead.FRIENDLY, "Well, I am not familiar with this particular language, but", "the similarities inherent in the pictographs seem to show", "a prevalent trend towards a syllabary consistent with", "the phonemes we have discovered in this excavation!").also { stage++ }
            6 -> playerl(Chathead.ASKING, "Um... So, can you translate it for me or not?").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "Well, unfortunately this is the only example of this particular language I have ever seen, but I might be able to make a rough translation, of sorts...").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "It might be slightly obscure on the finer details, but it should be good enough to understand the rough meaning of what was originally written.").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "Please, just wait a moment, I will write up what I can translate into a journal for you.").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, " Then you can take it back to Asgarnia, I think he will be extremely interested in the translation!").also {
                stage = END_DIALOGUE
            }
            11 -> npcl(Chathead.FRIENDLY, "If you would be so kind as to take that back to Asgarnia, I think it will reassure him that he is on the right track for a find of great archaeological importance!").also { stage++ }
            12 -> playerl(Chathead.FRIENDLY, "Wow! You write really quickly don't you?").also { stage++ }
            13 -> {
                val questStage = getQuestStage(player, Quests.DESERT_TREASURE.questName)
                if (questStage !in 2..3) {
                    end()
                    return true
                }
                if (!inInventory(player, Items.TRANSLATION_4655) && !inBank(player, Items.TRANSLATION_4655) &&
                    !addItem(player, Items.TRANSLATION_4655)
                ) {
                    sendMessage(player, "You do not have enough inventory space.")
                    end()
                    return true
                }
                if (questStage == 2) setQuestStage(player, Quests.DESERT_TREASURE.questName, 3)
                npcl(Chathead.FRIENDLY, "What can I say? It's a skill I picked up through my many years of taking field notes!")
                stage = END_DIALOGUE
            }
            14 -> npcl(Chathead.FRIENDLY, "Was that translation any use to Asgarnia?").also { stage++ }
            15 -> playerl(Chathead.FRIENDLY, "I think it was, thanks!").also { stage = END_DIALOGUE }
            16 -> npcl(Chathead.FRIENDLY, "Good day to you. My name is Terry Balando, I am an expert archaeologist. I am employed by Varrock Museum to oversee all finds at this site. Anything you find must be reported to me.").also { stage++ }
            17 -> playerl(Chathead.FRIENDLY, "Oh, okay. If I find anything of interest I will bring it here.").also { stage++ }
            18 -> npcl(Chathead.FRIENDLY, "Can I help you at all?").also { stage++ }
            19 -> options("I have something I need checking out.", "No thanks.", "Can you tell me anything about the digsite?", "Can you tell me more about the tools an archaeologist uses?").also { stage++ }
            20 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "I have something I need checking out.").also { stage = 100 }
                2 -> playerl(Chathead.FRIENDLY, "No thanks.").also { stage = 200 }
                3 -> playerl(Chathead.FRIENDLY, "Can you tell me anything about the digsite?").also { stage = 300 }
                4 -> playerl(Chathead.FRIENDLY, "Can you tell me more about the tools an archaeologist uses?").also { stage = 400 }
            }
            100 -> npcl(Chathead.FRIENDLY, "Okay, give it to me and I'll have a look for you.").also { stage = END_DIALOGUE }
            200 -> npcl(Chathead.FRIENDLY, "Good, let me know if you find anything unusual.").also { stage = END_DIALOGUE }
            300 -> npcl(Chathead.FRIENDLY, "Yes, indeed! I am studying the lives of the settlers. During the end of the Third Age, there used to be a great city at the site.").also { stage++ }
            301 -> npcl(Chathead.FRIENDLY, "Its inhabitants were humans, supporters of the god Saradomin.").also { stage++ }
            302 -> npcl(Chathead.FRIENDLY, "It's not recorded what happened to the community here. I suspect nobody has lived here for over a millennium!").also { stage = END_DIALOGUE }
            400 -> npcl(Chathead.FRIENDLY, "Of course! Let's see now... Trowels are vital for fine digging work, so you can be careful to not damage or disturb any artefacts. Rock picks are for splitting rocks or scraping away soil.").also { stage++ }
            401 -> playerl(Chathead.FRIENDLY, "What about specimen jars and brushes?").also { stage++ }
            402 -> npcl(Chathead.FRIENDLY, "Those are essential for carefully cleaning and storing smaller samples.").also { stage++ }
            403 -> playerl(Chathead.FRIENDLY, "Where can I get any of these things?").also { stage++ }
            404 -> npcl(Chathead.FRIENDLY, "Well, we've come into a bit more funding of late, so there should be a stock of each of them in the Exam Centre's tools cupboard.").also { stage++ }
            405 -> npcl(Chathead.FRIENDLY, "We also hand out relevant tools as students complete each level of their Earth Sciences exams.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ARCHAEOLOGICAL_EXPERT_619)
}
