package content.region.morytania.canifis.quest.creature_of_fenkenstrain.dialogue

import content.data.Quests
import content.region.morytania.canifis.quest.creature_of_fenkenstrain.CreatureOfFenkenstrain

import content.global.plugin.iface.BookInterface
import core.api.*
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

class BookcaseWest : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                setTitle(player!!, 4)
                sendOptions(player!!, "Which book would you like to read?", "1001 Ways To Eat Fried Gizzards", "Practical Gardening For The Headless", "Human Taxidermy for Nincompoops", "The Joy of Gravedigging")
                stage++
            }

            1 -> when (buttonID) {
                1 -> sendDialogue(player!!, "This book leaves you contemplating vegetarianism.").also { stage = END_DIALOGUE }
                2 -> sendDialogue(player!!, "This book has some very enlightening points to make, but you are at a loss to know how anyone without a head could possibly read it.").also { stage = END_DIALOGUE }
                3 -> sendDialogue(player!!, "This book seems to have been read hundreds of times, and has scribbles and formulae on every page. One such scribble says None good enough - have to lock them in the caverns...").also { stage = END_DIALOGUE }
                4 -> sendDialogue(player!!, "As you pull the book a hidden latch springs into place, and the bookcase swings open, revealing a secret compartment.").also { stage++ }
            }

            2 -> {
                val reader = player!!
                end()
                if (getQuestStage(reader, Quests.CREATURE_OF_FENKENSTRAIN.questName) == 2 &&
                    !hasAnItem(reader, Items.MARBLE_AMULET_4187).exists() &&
                    !hasAnItem(reader, Items.STAR_AMULET_4183).exists() &&
                    !getAttribute(reader, CreatureOfFenkenstrain.attributeUnlockedMemorial, false)
                ) {
                    sendItemDialogue(reader, Items.MARBLE_AMULET_4187, "You find a marble amulet in the secret compartment.")
                    addItemOrDrop(reader, Items.MARBLE_AMULET_4187, 1)
                } else {
                    sendDialogue(reader, "The secret compartment is empty.")
                }
            }
        }
    }
}

class BookcaseEastDialogueFile : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val opposingGender = if (player!!.isMale) "female" else "male"
        when (stage) {
            START_DIALOGUE -> sendOptions(player!!, "Which book would you like to read?", "Men are from Morytania, Women are from Lumbridge", "Chimney Sweeping on a Budget", "Handy Maggot Avoidance Techniques", "My Family and Other Zombies").also { stage++ }
            1 -> when (buttonID) {
                1 -> sendDialogue(player!!, "You discover some fascinating insights into the mind of the $opposingGender kind.").also { stage = END_DIALOGUE }
                2 -> {
                    val reader = player!!
                    end()
                    BookInterface.openBook(reader, "bookcase_dialogue_file")
                }
                3 -> sendDialogue(player!!, "As you pull the book a hidden latch springs into place, and the bookcase swings open, revealing a secret compartment.").also { stage++ }
                4 -> sendDialogue(player!!, "The book is appallingly dull.").also { stage = END_DIALOGUE }
            }

            2 -> {
                end()
                if (getQuestStage(player!!, Quests.CREATURE_OF_FENKENSTRAIN.questName) == 2 &&
                    !hasAnItem(player!!, Items.OBSIDIAN_AMULET_4188).exists() &&
                    !hasAnItem(player!!, Items.STAR_AMULET_4183).exists() &&
                    !getAttribute(player!!, CreatureOfFenkenstrain.attributeUnlockedMemorial, false)
                ) {
                    sendItemDialogue(player!!, Items.OBSIDIAN_AMULET_4188, "You find an obsidian amulet in the secret compartment.")
                    addItemOrDrop(player!!, Items.OBSIDIAN_AMULET_4188, 1)
                } else {
                    sendDialogue(player!!, "The secret compartment is empty.")
                }
            }
        }
    }
}
