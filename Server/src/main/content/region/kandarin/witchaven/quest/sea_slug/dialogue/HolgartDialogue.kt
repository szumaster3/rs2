package content.region.kandarin.witchaven.quest.sea_slug.dialogue

import content.data.Quests

import content.region.kandarin.witchaven.fishing_platform.plugin.FishingPlatformBoat
import content.region.kandarin.witchaven.fishing_platform.plugin.Travel
import content.region.kandarin.witchaven.quest.sea_slug.cutscene.HolgartCutscene
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class HolgartDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when {
            isQuestComplete(player, Quests.SEA_SLUG.questName) -> player("Hello again Holgart.").also { stage = 4 }
            isQuestInProgress(player, Quests.SEA_SLUG.questName, 2, 99) -> end().also { openDialogue(player, HolgartDialogueFile()) }
            else -> player(Chathead.FRIENDLY, "Hello there.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Well hello good " + if (player.isMale) "Sir" else "Madam" + ", beautiful day isn't it?").also { stage++ }
            1 -> player(Chathead.FRIENDLY, "Not bad I suppose.").also { stage++ }
            2 -> npc(Chathead.FRIENDLY, "Just smell that sea air... beautiful.").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "Hmm... lovely...").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.HALF_ASKING, "Well hello again m'hearty. Your land loving legs getting bored? Fancy some cold wet underfoot?").also { stage++ }
            5 -> player(Chathead.FRIENDLY, "Pardon?").also { stage++ }
            6 -> npc(Chathead.FRIENDLY, "Fancy going out to sea?").also { stage++ }
            7 -> options("I'll come back later.", "Okay, let's do it.").also { stage++ }
            8 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "I'll come back later.").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "Okay, let's do it.").also { stage = 10 }
            }
            9 -> npc(Chathead.FRIENDLY, "Okay then. I'll wait here for you.").also { stage = END_DIALOGUE }
            10 -> npc(Chathead.FRIENDLY, "Hold on tight!").also { stage++ }
            11 -> {
                end()
                FishingPlatformBoat.sail(player, Travel.WITCHAVEN_TO_FISHING_PLATFORM)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = HolgartDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.HOLGARTSUNKBOAT_698)
}

/**
 * Represents the Holgart dialogue extension.
 *
 * # Relations
 * - [Sea Slug quest][content.region.kandarin.witchaven.quest.sea_slug.SeaSlugQuest]
 */
private class HolgartDialogueFile : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        val questStage = getQuestStage(player!!, Quests.SEA_SLUG.questName)
        npc = NPC(NPCs.HOLGARTNOLEGS_4866)
        when (questStage) {
            // Only a Few Holes.
            in 2..3 -> {
                when (stage) {
                    0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
                    1 -> npc(Chathead.FRIENDLY, "Hello m'hearty.").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "I would like a ride on your boat to the fishing platform.").also { stage++ }
                    3 -> npc(Chathead.AFRAID, "I'm afraid it isn't sea worthy. It's full of holes. To fill the", "holes I'll need some swamp paste.").also { stage++ }
                    4 -> player(Chathead.ASKING, "Swamp paste?").also { stage++ }
                    5 -> npcl(Chathead.FRIENDLY, "Yes, swamp tar mixed with flour and heated over a fire.").also { stage++ }
                    6 -> {
                        if (!inInventory(player!!, Items.SWAMP_PASTE_1941)) {
                            player(Chathead.HALF_ASKING, "Where can I find swamp paste?").also { stage++ }
                        } else {
                            npc("In fact, unless me nose be mistaken, you've got some in", "yer pack.").also { stage = 10 }
                        }
                    }
                    7 -> npc(Chathead.FRIENDLY, "Unfortunately the only supply of swamp tar is in", "the swamps below Lumbridge. It's too far for an old man", "like me to travel.").also { stage++ }
                    8 -> npc(Chathead.NEUTRAL, "If you make me some swamp paste I'll give you a ride", "in my boat.").also { stage++ }
                    9 -> player(Chathead.FRIENDLY, "I'll see what I can do.").also { stage = 20 }
                    10 -> player(Chathead.NOD_YES, "Oh yes, I forgot about that stuff. Can you use it?").also { stage++ }
                    11 -> npc("Aye lad. That be perfect.").also { stage++ }
                    12 -> {
                        if (removeItem(player!!, Items.SWAMP_PASTE_1941)) {
                            sendItemDialogue(player!!, Items.SWAMP_PASTE_1941, "You give Holgart the swamp paste.")
                            stage = 13
                        } else {
                            player("I don't have any swamp paste.")
                            stage = END_DIALOGUE
                        }
                    }

                    13 -> {
                        end()
                        HolgartCutscene(player!!).start()
                    }

                    20 -> {
                        end()
                        setQuestStage(player!!, Quests.SEA_SLUG.questName, 4)
                    }
                }
            }

            // The Leaky Tub.
            4 -> {
                when (stage) {
                    0 -> player(Chathead.FRIENDLY, "Hello Holgart.").also { stage++ }
                    1 -> npc(Chathead.HALF_ASKING, "Hello m'hearty. Did you manage to make some swamp", "paste?").also { stage++ }
                    2 -> {
                        if (!removeItem(player!!, Items.SWAMP_PASTE_1941, Container.INVENTORY)) {
                            player(Chathead.NEUTRAL, "I'm afraid not.").also { stage = END_DIALOGUE }
                        } else {
                            player(Chathead.FRIENDLY, "Yes, I have some here.").also { stage++ }
                        }
                    }
                    3 -> sendItemDialogue(player!!, Items.SWAMP_PASTE_1941, "You give Holgart the swamp paste.").also { stage++ }
                    4 -> {
                        end()
                        HolgartCutscene(player!!).start()
                    }
                }
            }

            // During quest dialogue.
            in 5..99 -> {
                when (stage) {
                    0 -> player(Chathead.FRIENDLY, "Hello Holgart.").also { stage++ }
                    1 -> npc(Chathead.NEUTRAL, "Hello again land lover. There's some strange goings on,", "on that platform, I tell you.").also { stage++ }

                    2 -> options("Will you take me there?", "I'm keeping away from there.").also { stage++ }
                    3 -> when (buttonID) {
                        1 -> player(Chathead.HALF_ASKING, "Will you take me there?").also { stage++ }
                        2 -> player("I'm keeping away from there.").also { stage = 6 }
                    }

                    4 -> npc(Chathead.NEUTRAL,"Of course m'hearty. If that's what you want.").also { stage++ }
                    5 -> {
                        end()
                        FishingPlatformBoat.sail(player!!, Travel.WITCHAVEN_TO_FISHING_PLATFORM)
                    }

                    6 -> npc("Fair enough m'hearty.").also { stage = END_DIALOGUE }
                }
            }
        }
    }
}
