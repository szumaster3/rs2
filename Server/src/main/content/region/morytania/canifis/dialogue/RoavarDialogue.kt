package content.region.morytania.canifis.dialogue

import content.data.Quests
import content.region.morytania.canifis.quest.creature_of_fenkenstrain.dialogue.RoavarDialogueFile
import core.api.*
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the Roavar dialogue.
 */
class RoavarDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "Hello there!").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Greeting traveller. Welcome to 'The Hair Of The Dog'", "Tavern. What can I do you for?").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.HALF_GUILTY, "Can I buy a beer?", 10, false),
                Topic(Chathead.HALF_GUILTY, "Can I hear some gossip", 20, false),
                IfTopic<RoavarDialogueFile?>(Chathead.HALF_GUILTY, "Can I buy something to eat?", RoavarDialogueFile(1), getQuestStage(player!!, Quests.CREATURE_OF_FENKENSTRAIN.questName) == 2, false),
                Topic(Chathead.HALF_GUILTY, "Nothing thanks.", 40, false),
            )

            10 -> {
                npc(Chathead.HALF_GUILTY, "Well that's my speciality! The local brew's named", "'Moonlight Mead' and will set you back 5 gold.", "Waddya say? Fancy a pint?")
                stage = 11
            }

            11 -> {
                options("Yes please.", "Actually, no thanks.")
                stage = 12
            }

            12 -> when (buttonID) {
                1 -> {
                    player(Chathead.HALF_GUILTY, "Yes please.")
                    stage = 15
                }

                2 -> {
                    player(Chathead.HALF_GUILTY, "Actually, no thanks.")
                    stage = 14
                }
            }

            14 -> end()
            15 -> {
                if (!removeItem(player!!, Item(Items.COINS_995, 5))) {
                    end()
                    sendMessage(player!!, "You need 5 gold coins to buy a pint of beer.")
                } else {
                    addItemOrDrop(player!!, Items.MOONLIGHT_MEAD_2955)
                    npc(Chathead.HALF_GUILTY, "Here ya go pal. Enjoy!")
                    stage = 16
                }
            }

            16 -> end()
            20 -> {
                npc(Chathead.HALF_GUILTY, "I am not one to gossip!")
                stage = 21
            }

            21 -> end()
            30 -> stage = if (inInventory(player!!, 2963, 1)) {
                npc(Chathead.HALF_GUILTY, "I don't have a spare lying around, sorry friend.", "Hopefully you'll find something else that can protect you", "against ghasts!")
                31
            } else {
                npc(Chathead.HALF_GUILTY, "Ah, well I do have one lying around.", "I suppose you could have it.")
                42
            }

            31 -> end()
            40 -> {
                npc(Chathead.HALF_GUILTY, "...I don't know why you talked to me if you don't want", "anything then...")
                stage = 41
            }

            41 -> end()
            42 -> {
                if (freeSlots(player!!) < 1) {
                    npc(Chathead.HALF_GUILTY, "Oh, nevermind. It seems your backpack is full.")
                } else {
                    sendDialogue(player!!, "The bartender hands you a silver sickle.")
                    addItem(player!!, Items.SILVER_SICKLE_B_2963)
                }
                stage = 31
            }
        }
    }
}