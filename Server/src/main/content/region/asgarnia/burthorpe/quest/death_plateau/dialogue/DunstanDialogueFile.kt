package content.region.asgarnia.burthorpe.quest.death_plateau.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the Dunstan dialogue.
 *
 * # Relations
 * - [Death Plateau][content.region.asgarnia.burthorpe.quest.death_plateau.DeathPlateau]
 */
class DunstanDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (getQuestStage(player!!, Quests.DEATH_PLATEAU.questName)) {
            21 -> {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Hi! How can I help?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "Tenzing has asked me to bring you his climbing boots, he needs to have spikes put on them.").also { stage++ }
                    3 -> npcl(Chathead.FRIENDLY, "He does, does he? Well I won't do it till he pays for the last set I made for him!").also { stage++ }
                    4 -> playerl(Chathead.FRIENDLY, "This is really important!").also { stage++ }
                    5 -> npcl(Chathead.FRIENDLY, "How so?").also { stage++ }
                    6 -> playerl(Chathead.FRIENDLY, "Well, I need the Sherpa to show me a secret way up Death Plateau so that the Imperial Guard can destroy the troll camp! He won't help me till I've got the spikes!").also { stage++ }
                    7 -> npcl(Chathead.FRIENDLY, "Hmm. That's different!").also { stage++ }
                    8 -> npcl(Chathead.FRIENDLY, "Tell you what, I'll make them for you on one condition.").also { stage++ }
                    9 -> playerl(Chathead.FRIENDLY, "*sigh* What's the condition?").also { stage++ }
                    10 -> npcl(Chathead.FRIENDLY, "My son has just turned 16 and I'd very much like him to join the Imperial Guard. The Prince's elite forces are invite only so it's very unlikely he'll get in. If you can arrange that you have a deal!").also { stage++ }
                    11 -> playerl(Chathead.FRIENDLY, "That won't be a problem as I'm helping out the Imperial Guard!").also { stage++ }
                    12 -> npcl(Chathead.FRIENDLY, "Excellent! You'll need to bring an Iron bar for the spikes!").also {
                        setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 22)
                        stage = END_DIALOGUE
                    }
                }
            }

            22 -> {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Have you managed to get my son signed up for the Imperial Guard?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "Not yet! I just need to speak to Denulth!").also { stage = END_DIALOGUE }
                }
            }

            23 -> {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Have you managed to get my son signed up for the Imperial Guard?").also { stage++ }
                    2 -> if (!inInventory(player!!, Items.CERTIFICATE_3114)) {
                        playerl(Chathead.FRIENDLY, "I have but I don't have the entrance certificate on me.").also { stage++ }
                    } else {
                        sendItemDialogue(player!!, Items.CERTIFICATE_3114, "You give Dunstan the certificate.").also { stage = 4 }
                    }
                    3 -> npcl(Chathead.FRIENDLY, "Good but I need to have the certificate.").also { stage = END_DIALOGUE }
                    4 -> {
                        if (!removeItem(player!!, Items.CERTIFICATE_3114)) {
                            end()
                            return
                        }
                        setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 24)
                        sendMessage(player!!, "You give Dunstan the certificate.")
                        npcl(Chathead.FRIENDLY, "Thank you!")
                        stage = 2
                    }
                }
            }

            24 -> {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                    2 -> npcl(Chathead.FRIENDLY, "Now to keep my end of the bargain. Give me the boots and an iron bar and I'll put on the spikes.").also {
                        stage = if (inInventory(player!!, Items.CLIMBING_BOOTS_3105) && inInventory(player!!, Items.IRON_BAR_2351)) {
                            7
                        } else if (inInventory(player!!, Items.CLIMBING_BOOTS_3105)) {
                            3
                        } else if (inInventory(player!!, Items.IRON_BAR_2351)) {
                            4
                        } else {
                            5
                        }
                    }

                    3 -> playerl(Chathead.FRIENDLY, "I don't have the iron bar.").also { stage = END_DIALOGUE }
                    4 -> playerl(Chathead.FRIENDLY, "I don't have the climbing boots.").also { stage = END_DIALOGUE }
                    5 -> playerl(Chathead.FRIENDLY, "I don't have the iron bar or the climbing boots.").also { stage = END_DIALOGUE }
                    7 -> {
                        val p = player!!
                        if (!inInventory(p, Items.CLIMBING_BOOTS_3105) || !inInventory(p, Items.IRON_BAR_2351)) {
                            end()
                            return
                        }
                        if (!p.inventory.remove(Item(Items.CLIMBING_BOOTS_3105), Item(Items.IRON_BAR_2351))) {
                            end()
                            return
                        }
                        addItemOrDrop(p, Items.SPIKED_BOOTS_3107)
                        sendDoubleItemDialogue(p, Items.IRON_BAR_2351, Items.CLIMBING_BOOTS_3105, "You give Dunstan an Iron bar and the climbing boots.")
                        sendMessage(p, "You give Dunstan an Iron bar and the climbing boots.")
                        stage++
                    }

                    8 -> sendItemDialogue(player!!, Items.SPIKED_BOOTS_3107, "Dunstan has given you the Spiked boots.").also {
                        stage++
                    }

                    9 -> playerl(Chathead.FRIENDLY, "Thank you!").also { stage++ }
                    10 -> npcl(Chathead.FRIENDLY, "No problem.").also {
                        sendMessage(player!!, "Dunstan has given you the Spiked boots.")
                        stage = END_DIALOGUE
                    }
                }
            }
        }
    }
}
