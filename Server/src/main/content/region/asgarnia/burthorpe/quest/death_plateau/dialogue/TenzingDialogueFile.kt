package content.region.asgarnia.burthorpe.quest.death_plateau.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the Tenzing dialogue.
 *
 * # Relations
 * - [Death Plateau][content.region.asgarnia.burthorpe.quest.death_plateau.DeathPlateau]
 */
class TenzingDialogueFile : DialogueFile() {

    private var suppliesDelivered = false

    override fun handle(componentID: Int, buttonID: Int) {
        val questStage = getQuestStage(player!!, Quests.DEATH_PLATEAU.questName)
        when (if (suppliesDelivered && stage in 4..11 && questStage == 25) 24 else questStage) {
            20 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hello. How can I help?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I'm helping the Imperial Guard. They need to find a way to sneak up Death Plateau to destroy the troll camp! Saba seemed to think you'd be able to help.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Ah...Saba is still alive and kicking?").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Yeh, he seemed very bitter.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "That's Saba alright!").also { stage++ }
                6 -> npcl(Chathead.FRIENDLY, "I do know of a secret way up to Death Plateau, the Imperial Guard would be able to use it at night and not be seen until it was too late!").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "I'd be happy to show you it if you do something for me first.").also { stage++ }
                8 -> playerl(Chathead.FRIENDLY, "Name it.").also { stage++ }
                9 -> npcl(Chathead.FRIENDLY, "I don't get into town much and I'm getting low on supplies. I need ten loaves of bread and ten cooked trout, that should see me through the winter.").also { stage++ }
                10 -> playerl(Chathead.FRIENDLY, "Anything else?").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "Yes. My climbing boots need to have new spikes, so can you take them to Dunstan in Burthorpe? He always puts my spikes on for me.").also { stage++ }
                12 -> showTopics(
                    Topic(Chathead.FRIENDLY, "OK, I'll get those for you.", 20),
                    Topic(Chathead.FRIENDLY, "I'll find the secret way for myself.", 30)
                )
                20 -> npcl(Chathead.FRIENDLY, "Thank you traveller!").also { stage++ }
                21 -> {
                    end()
                    sendItemDialogue(player!!, Items.CLIMBING_BOOTS_3105, "Tenzing has given you his climbing boots.")
                    sendMessage(player!!, "Tenzing has given you his climbing boots.")
                    addItemOrDrop(player!!, Items.CLIMBING_BOOTS_3105, 1)
                    setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 21)
                }
                30 -> npcl(Chathead.ANNOYED, "Hmph.").also { stage = END_DIALOGUE }
            }

            in 21..23 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also {
                    stage = if (inInventory(player!!, Items.CLIMBING_BOOTS_3105) || inInventory(player!!, Items.SPIKED_BOOTS_3107)) {
                        1
                    } else {
                        5
                    }
                }
                1 -> npcl(Chathead.FRIENDLY, "Has Dunstan added spikes to my climbing boots yet?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "No, not yet.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Well, when he has, bring the boots to me with ten loaves of bread and ten cooked trout. I have to prepare for the winter, after all.").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.FRIENDLY, "Have you brought me the items I asked for?").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "I've lost the climbing boots.").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "These are expensive, do not lose another pair!").also { stage++ }
                8 -> {
                    end()
                    sendItemDialogue(player!!, Items.CLIMBING_BOOTS_3105, "Tenzing has given you his climbing boots.")
                    sendMessage(player!!, "Tenzing has given you his climbing boots.")
                    addItemOrDrop(player!!, Items.CLIMBING_BOOTS_3105, 1)
                }
            }
            24 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Have you brought me the items I asked for?").also {
                    stage = if (inInventory(player!!, Items.SPIKED_BOOTS_3107) && inInventory(player!!, Items.BREAD_2309, 10) && inInventory(player!!, Items.TROUT_333, 10)) {
                        3
                    } else {
                        2
                    }
                }
                2 -> {
                    val missing = buildList {
                        if (!inInventory(player!!, Items.SPIKED_BOOTS_3107)) add("Spiked boots")
                        if (!inInventory(player!!, Items.BREAD_2309, 10)) add("ten loaves of bread")
                        if (!inInventory(player!!, Items.TROUT_333, 10)) add("ten cooked trout")
                    }
                    val message = if (missing.isNotEmpty()) {
                        "I don't have the: " + missing.joinToString(", ")
                    } else {
                        "I have everything I need."
                    }
                    playerl(Chathead.FRIENDLY, message).also { stage = END_DIALOGUE }
                }
                3 -> {
                    val p = player!!
                    if (!inInventory(p, Items.SPIKED_BOOTS_3107) || !inInventory(p, Items.BREAD_2309, 10) || !inInventory(p, Items.TROUT_333, 10)) {
                        end()
                        return
                    }
                    if (!p.inventory.remove(Item(Items.SPIKED_BOOTS_3107), Item(Items.BREAD_2309, 10), Item(Items.TROUT_333, 10))) {
                        end()
                        return
                    }
                    addItemOrDrop(p, Items.SECRET_WAY_MAP_3104)
                    setQuestStage(p, Quests.DEATH_PLATEAU.questName, 25)
                    suppliesDelivered = true
                    sendItemDialogue(p, Items.SPIKED_BOOTS_3107, "You give Tenzing the Spiked boots.")
                    sendMessage(p, "You give Tenzing the Spiked boots.")
                    stage++
                }
                4 -> {
                    sendDoubleItemDialogue(player!!, Items.TROUT_333, Items.BREAD_2309, "You give Tenzing the loaves of bread and the cooked trout.")
                    sendMessage(player!!, "You give Tenzing the loaves of bread and the cooked trout.")
                    stage++
                }
                5 -> npcl(Chathead.FRIENDLY, "Thank you very much traveller. I'm now ready for the winter!").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "You said you would show me the secret way to Death Plateau?").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "Yes, of course! I drew up a map in case I ever needed to use it again.").also { stage++ }
                8 -> sendItemDialogue(player!!, Items.SECRET_WAY_MAP_3104, "Tenzing has given you a map of the secret way!").also {
                    sendMessage(player!!, "Tenzing has given you a map of the secret way!")
                    stage++
                }
                9 -> npcl(Chathead.FRIENDLY, "I don't think the Trolls have found the secret way yet, if they had I would've been attacked by now.").also { stage++ }
                10 -> playerl(Chathead.FRIENDLY, "OK thanks but I think I'd better check the path. I don't want to send the Imperial Guards to their death!").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "You are wise for one so young.").also {
                    stage = END_DIALOGUE
                }
            }
            in 25..29 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello Tenzing!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hello again traveller. What can I do for you?").also {
                    stage = if (inInventory(player!!, Items.SECRET_WAY_MAP_3104)) {
                        10
                    } else {
                        2
                    }
                }
                2 -> playerl(Chathead.FRIENDLY, "I've lost the secret way map.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Never mind. I'll quickly draw you another one.").also { stage++ }
                4 -> sendDialogue(player!!, "Tenzing has given you a map of the secret way!").also {
                    addItemOrDrop(player!!, Items.SECRET_WAY_MAP_3104)
                    stage = END_DIALOGUE
                }
                10 -> showTopics(
                    Topic(Chathead.FRIENDLY, "I'm lost!", 20),
                    Topic(Chathead.FRIENDLY, "Nothing, thanks.", 30)
                )
                20 -> npcl(Chathead.FRIENDLY, "To get back to Burthorpe follow the path going east.").also { stage++ }
                21 -> npcl(Chathead.FRIENDLY, "I thought you were going to investigate the secret way to Death Plateau? Use the back door to my hut, hop over the stile and follow that path.").also { stage++ }
                22 -> playerl(Chathead.FRIENDLY, "Oh yes, of course! Thanks!").also { stage = END_DIALOGUE }
                30 -> npcl(Chathead.FRIENDLY, "Go in peace traveller.").also { stage = END_DIALOGUE }
            }
        }
    }
}
