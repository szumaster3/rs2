package content.region.misthalin.lumbridge.quest.restless_ghost.dialogue

import core.game.dialogue.Chathead
import content.data.Quests
import content.global.plugin.iface.tab.QuestOverviewInterface
import content.global.skill.prayer.Bones

import content.region.misthalin.lumbridge.quest.restless_ghost.RestlessGhost
import core.api.*
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class FatherAereckDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (args.getOrNull(1) == "skull") {
            npcl(Chathead.NEUTRAL, "I don't want it! Put it in the coffin and see what happens.")
            stage = END_DIALOGUE
            return true
        }
        val questStage = getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName)
        if (isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)) {
            if (!getAttribute(player, RestlessGhost.BONES_CLAIMED, true)) {
                player("Hello again.")
                stage = 560
            } else if (!getAttribute(player, RestlessGhost.GRAVESTONE_EXPLAINED, false)) {
                npc("You've got rid of that ghost, haven't you?")
                stage = 570
            } else {
                npc("Welcome to the church of holy Saradomin.")
                stage = 0
            }
            return true
        }
        if (questStage in 10..40) {
            npc("Have you got rid of the ghost yet?")
            stage = when (questStage) {
                10 -> 520
                20 -> 529
                30 -> 539
                40 -> 549
                else -> END_DIALOGUE
            }
            return true
        }
        npc("Welcome to the church of holy Saradomin.")
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                if (isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)) {
                    setTitle(player, 4)
                    sendOptions(
                        player,
                        "What would you like to say?",
                        "Can you change my gravestone?",
                        "Who's Saradomin?",
                        "Nice place you've got here.",
                        "I'm looking for a quest!",
                    )
                    stage = 1
                } else {
                    setTitle(player, 4)
                    sendOptions(
                        player,
                        "What would you like to say?",
                        "Who's Saradomin?",
                        "Nice place you've got here.",
                        "I'm looking for a quest!",
                    )
                    stage = 500
                }
            }

            1 ->
                when (buttonId) {
                    1 ->
                        npc(
                            "Certainly. All proceeds are donated to the",
                            "Varrockian Guards' Widows & Orphans Fund.",
                        ).also {
                            stage =
                                10
                        }

                    2 -> npc("Surely you have heard of our god, Saradomin?").also { stage = 20 }
                    3 -> npc("It is, isn't it? It was built over two centuries ago.").also { stage = END_DIALOGUE }
                    4 -> player(" I'm looking for a new quest.").also { stage = 32 }
                }

            10 -> {
                end()
                openInterface(player, Components.GRAVESTONE_SHOP_652)
                player.achievementDiaryManager.finishTask(player, DiaryType.LUMBRIDGE, 0, 15)
            }

            20 ->
                npc(
                    "He who created the forces of goodness and purity in this",
                    "world? I cannot believe your ignorance!",
                ).also {
                    stage++
                }

            21 ->
                npc(
                    "This is the god with more followers than any other ...at",
                    "least in this part of the world.",
                ).also {
                    stage++
                }

            22 ->
                npc(
                    "He who forged the world as we know it, along with his",
                    "brothers Guthix and Zamorak?",
                ).also { stage++ }

            23 -> options("Oh, THAT Saradomin.", "Oh, sorry, I'm not from this world.").also { stage++ }
            24 ->
                when (buttonId) {
                    1 -> npc("There is only one Saradomin.").also { stage++ }
                    2 -> npc("...").also { stage = 26 }
                }

            25 -> player("Yeah. I, uh, thought you said something else.").also { stage = END_DIALOGUE }
            26 -> npc("That's...strange.").also { stage++ }
            27 ->
                npc(
                    "I thought things not from this world were all, you know,",
                    "slime and tentacles.",
                ).also { stage++ }

            28 -> options("Not me.", "I am! Do you like my disguise?").also { stage++ }
            29 ->
                when (buttonId) {
                    1 -> npc("Well, I can see that. Still, there's something special about", "you.").also { stage = 31 }
                    2 ->
                        npc(
                            "Argh! Avaunt, foul creature from another dimension!",
                            "Avaunt! Begone in the name of Saradomin!",
                        ).also { stage++ }
                }

            30 -> player("Okay, okay, I was only joking!").also { stage = END_DIALOGUE }
            31 -> player("Thanks, I think.").also { stage = END_DIALOGUE }
            32 -> npc("Sorry, I only had the one quest.").also { stage = END_DIALOGUE }

            500 ->
                when (buttonId) {
                    1 -> npc("Surely you have heard of our god, Saradomin?").also { stage = 20 }
                    2 -> npc("It is, isn't it? It was built over two centuries ago.").also { stage = END_DIALOGUE }
                    3 -> player("I'm looking for a quest!").also { stage = 505 }
                }

            505 -> npc("That's lucky, I need someone to do a quest for me.").also { stage++ }
            506 -> {
                if (!QuestOverviewInterface.offer(player, Quests.THE_RESTLESS_GHOST.id,
                        { stage = 507; handle(interfaceId, 1) }, { stage = 507; handle(interfaceId, 2) })) {
                    options("Accept Quest", "Not Right Now")
                    stage = 507
                }
            }
            507 -> when (buttonId) {
                1 -> {
                    setQuestStage(player, Quests.THE_RESTLESS_GHOST.questName, 10)
                    npc("Thank you. The problem is there's a ghost in the", "graveyard just south of this church. I would like you", "to get rid of it.")
                    stage = 510
                }
                2 -> npc("Oh, well. If you do have some spare time on your", "hands, come back and talk to me.").also { stage = END_DIALOGUE }
            }
            510 -> npc("You'll need the help of my friend, Father Urhney,", "who is a bit of a ghost expert.").also { stage++ }
            511 -> npc("He's currently living in a little shack in the south", "of Lumbridge Swamps, near the coast.").also { stage = 513 }
            513 -> npc("My name is Father Aereck, by the way. Pleased to", "meet you.").also { stage++ }
            514 -> player("Likewise.").also { stage++ }
            515 -> npc("Take care travelling through the swamps. To get there", "just follow the path south, through the graveyard.").also { stage++ }
            516 -> player("I will, thanks.").also { stage = END_DIALOGUE }

            520 -> player("How was I supposed to do that?").also { stage++ }
            521 -> npc("Well, you should go find Father Uhrney as he knows", "all about ghosts.").also { stage++ }
            522 -> npc("You can get to the swamp he lives in by going south", "through the cemetery.").also { stage++ }
            523 -> npc("You'll have to head south through the swamp - stick", "to the coastline and you'll find his house in no time.").also { stage = END_DIALOGUE }
            529 -> player("I had a talk with Father Urhney. He has given me a", "funny amulet for talking to ghosts.").also { stage++ }
            530 -> npc("I always wondered what that amulet was. Well, I hope", "it's useful. Tell me when you get rid of the ghost.").also { stage = END_DIALOGUE }
            539 -> player("I've found out that the ghost's corpse has lost its skull.", "If I can find the skull, the ghost should depart.").also { stage++ }
            540 -> npc("That would explain it. Hmm. Well, I haven't seen any", "skulls.").also { stage = 542 }
            542 -> player("I think a warlock has stolen it.").also { stage++ }
            543 -> npc("I hate warlocks. Ah, well, good luck.").also { stage = END_DIALOGUE }
            549 -> {
                if (inInventory(player, Items.MUDDY_SKULL_553, 1)) {
                    player("I've finally found the ghost's skull.")
                    stage = 550
                } else {
                    player("Well, I found the ghost's skull, but then lost it.")
                    stage = 551
                }
            }
            550 -> npcl(Chathead.NEUTRAL, "Great! Put it in the ghost's coffin and see what happens.").also { stage = END_DIALOGUE }
            551 -> npc("Don't worry, I'm sure you'll find it again.").also { stage = END_DIALOGUE }

            560 -> npc("Hi there. Hey, you're the one that got rid of that ghost.", "I wanted to reward you to say thanks for helping out.").also { stage++ }
            561 -> {
                if (getAttribute(player, RestlessGhost.BONES_CLAIMED, true)) {
                    end()
                } else if (freeSlots(player) < 5) {
                    player("That sounds good, but I need to free up some inventory", "space first. I'll be right back.")
                    stage = END_DIALOGUE
                } else if (addItem(player, Bones.ANCIENT_BONES_ID, 5)) {
                    setAttribute(player, "/save:${RestlessGhost.BONES_CLAIMED}", true)
                    sendItemDialogue(player, Bones.ANCIENT_BONES_ID, "The priest hands over five ancient bones.")
                    stage++
                } else {
                    end()
                }
            }
            562 -> player("Thanks!").also { stage = END_DIALOGUE }
            570 -> player("Yes, I have.").also { stage++ }
            571 -> npc("Thank you so much. I don't have much money, so I can't", "pay you, but I could improve your gravestone.").also { stage++ }
            572 -> player("My gravestone?").also { stage++ }
            573 -> npc("Yes, the gravestone that appears when you die. If you", "go somewhere dangerous, you'll often find that people", "have died there and you'll see their gravestones.").also { stage++ }
            574 -> npc("Most people have very plain ones, but I can upgrade", "you to a better design.").also { stage++ }
            575 -> {
                setAttribute(player, "/save:${RestlessGhost.GRAVESTONE_EXPLAINED}", true)
                options("Can you change my gravestone?", "Thanks, I'll come back another day.")
                stage++
            }
            576 -> when (buttonId) {
                1 -> npc("Certainly. All proceeds are donated to the", "Varrockian Guards' Widows & Orphans Fund.").also { stage = 10 }
                2 -> end()
            }

        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.FATHER_AERECK_456)
}
