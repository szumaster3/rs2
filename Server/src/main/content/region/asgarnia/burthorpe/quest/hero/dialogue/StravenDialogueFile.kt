
package content.region.asgarnia.burthorpe.quest.hero.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the Straven dialogue file.
 *
 * # Relations
 * - [Heroes Quest][content.region.asgarnia.burthorpe.quest.hero.HeroesQuest]
 */
class StravenDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                when (getQuestStage(player!!, Quests.HEROES_QUEST.questName)) {
                    1 -> {
                        player("How would I go about getting a Master Thief armband?")
                        stage = 1
                    }

                    2, 3, 4 -> {
                        player("What am I supposed to be doing again?")
                        stage = 10
                    }

                    5 -> {
                        if (inInventory(player!!, Items.PETES_CANDLESTICK_1577)) {
                            player("I have retrieved a candlestick!")
                            stage = 20
                        } else {
                            player("What am I supposed to be doing again?")
                            stage = 10
                        }
                    }

                    6 -> {
                        player("I'm afraid I've lost my master thief's armband.")
                        stage = 30
                    }
                }
            }

            // Quest stage 1.
            1 -> {
                npc("Ooh... tricky stuff. Took me YEARS to get that rank.")
                stage = 2
            }

            2 -> {
                npcl(
                    "Well, what some of the more aspiring thieves in our gang are working on right now is to steal some very valuable candlesticks from Scarface Pete - the pirate leader on Karamja."
                )
                stage = 3
            }

            3 -> {
                npcl(
                    "His security is excellent, and the target very valuable so that might be enough to get you the rank."
                )
                stage = 4
            }

            4 -> {
                npcl("Go talk to our man Alfonse, the waiter in the Shrimp and Parrot.")
                stage = 5
            }

            5 -> {
                npcl("Use the secret word 'gherkin' to show you're one of us.")
                stage = 6
            }

            6 -> {
                if (getQuestStage(player!!, Quests.HEROES_QUEST.questName) == 1) {
                    setQuestStage(player!!, Quests.HEROES_QUEST.questName, 2)
                }
                endFile()
            }

            // Quest stages 2, 3 and 4.
            10 -> {
                npcl("You told me you wanted to get a Master thief's armband! Now pay attention.")
                stage = 11
            }

            11 -> {
                npcl(
                    "Some of the more aspiring thieves in our gang are working on right now is to steal some very valuable candlesticks from Scarface Pete - the pirate leader on Karamja."
                )
                stage = 12
            }

            12 -> {
                npcl(
                    "His security is excellent, and the target very valuable so that might be enough to get you the rank."
                )
                stage = 13
            }

            13 -> {
                npcl("Go talk to our man Alfonse, the waiter in the Shrimp and Parrot.")
                stage = 14
            }

            14 -> {
                npcl("Use the secret word 'gherkin' to show you're one of us.")
                stage = 100
            }

            // Quest stage 5, candlestick obtained.
            20 -> {
                npcl("Hmmm. Not bad, not bad. Let's see it, make sure it's genuine.")
                stage = 21
            }

            21 -> {
                dialogue("You hand Straven the candlestick.")
                stage = 22
            }

            22 -> {
                player("So is this enough to get me a Master Thief armband?")
                stage = 23
            }

            23 -> {
                npcl("Hmm... I dunno... Aww, go on then. I suppose I'm in a generous mood today.")
                stage = 24
            }

            24 -> {
                dialogue("Straven hands you a Master Thief armband.")
                stage = 25
            }

            25 -> {
                if (removeItem(player!!, Items.PETES_CANDLESTICK_1577)) {
                    addItemOrDrop(player!!, Items.THIEVES_ARMBAND_1579)

                    if (getQuestStage(player!!, Quests.HEROES_QUEST.questName) == 5) {
                        setQuestStage(player!!, Quests.HEROES_QUEST.questName, 6)
                    }
                }
                endFile()
            }

            // Quest stage 6.
            30 -> {
                npc("Lucky for you I have a spare. Don't lose it again!")
                stage = 31
            }

            31 -> {
                addItemOrDrop(player!!, Items.THIEVES_ARMBAND_1579)
                endFile()
            }

            100 -> endFile()
        }
    }
}
