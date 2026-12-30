package content.region.kandarin.witchaven.quest.sea_slug.dialogue

import content.data.Quests

import content.region.kandarin.witchaven.fishing_platform.plugin.FishingPlatformBoat
import content.region.kandarin.witchaven.fishing_platform.plugin.Travel
import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Holgart dialogue.
 *
 * # Relations
 * - [Sea Slug quest][content.region.kandarin.witchaven.quest.sea_slug.SeaSlugQuest]
 */
@Initializable
class HolgartPlatformDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when {
            // Something's Strange - Get Me Off of This Thing (Small island).
            isQuestComplete(player, Quests.SEA_SLUG.questName) -> player("Hey, Holgart.").also { stage = 100 }
            npc.id == NPCs.HOLGARTPLATFORM_699 -> player("We'd better get back to the platform so we can see", "what's going on.").also { stage = 200 }
            // Something's Strange - The Search is On (Fishing platform).
            getQuestStage(player, Quests.SEA_SLUG.questName) == 10 -> player(Chathead.HALF_THINKING, "Holgart, something strange is going on here.").also { stage = 0 }
            // Let's Go Home - End of the quest (Fishing platform).
            getQuestStage(player, Quests.SEA_SLUG.questName) == 50 -> player("Did you get the kid back to shore?").also {
                stage = 300
            }

            else -> sendDialogue(player, "Holgart seems too busy to talk.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.THINKING, "You're telling me, none of the sailors seem to remember", "who I am.").also { stage++ }
            1 -> player(Chathead.HALF_THINKING, "Apparently Kennith's father left for help a couple of", "days ago.").also { stage++ }
            2 -> npc(Chathead.HALF_THINKING, "That's a worry, no-one's heard from him on shore.", "Come on, we'd better look for him.").also { stage++ }
            3 -> {
                end()
                FishingPlatformBoat.sail(player!!, Travel.FISHING_PLATFORM_TO_SMALL_ISLAND)
            }

            100 -> npc(Chathead.THINKING, "Have you had enough of this place yet?", "It's really starting to scare me.").also { stage++ }
            101 -> options("No, I'm going to stay a while.", "Okay, let's go back.").also { stage++ }
            102 -> when (buttonId) {
                1 -> player("No, I'm going to stay a while.").also { stage++ }
                2 -> player("Okay, let's go back.").also { stage = 104 }
            }
            103 -> npc("Okay... you're the boss.").also { stage = END_DIALOGUE }
            104 -> {
                end()
                FishingPlatformBoat.sail(player!!, Travel.FISHING_PLATFORM_TO_WITCHAVEN)
            }

            200 -> npc(Chathead.THINKING, "You're right. It all sounds pretty creepy.").also { stage++ }
            201 -> {
                end()
                FishingPlatformBoat.sail(player!!, Travel.SMALL_ISLAND_TO_FISHING_PLATFORM)
            }
            300 -> npc("Yes, he's safe and sound with his parents. Your turn to", "return to land now adventurer.").also { stage++ }
            301 -> player(Chathead.NOD_YES, "Looking forward to it.").also { stage++ }
            302 -> {
                end()
                FishingPlatformBoat.sail(player!!, Travel.FISHING_PLATFORM_TO_WITCHAVEN)
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.HOLGARTPLATFORM_699, NPCs.HOLGARTLAND_700)
}