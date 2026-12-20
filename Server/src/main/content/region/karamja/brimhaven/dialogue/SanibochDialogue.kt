package content.region.karamja.brimhaven.dialogue

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Emperor
 * @author 'Vexia
 */
@Initializable
class SanibochDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        stage = if (args.size > 1) args[1] as Int else 0
        if (stage == 0) {
            sendNPCDialogue(player, NPCs.SANIBOCH_1595, "Good day to you bwana.", Chathead.HALF_GUILTY)
        } else {
            handle(0, 0)
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Can I go through that door please?", "Where does this strange entrance lead?", "Good day to you too.", "I'm impressed, that tree  is growing on that shed.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING,"Can I go through that door please?").also { stage = 10 }
                2 -> player(Chathead.HALF_ASKING,"Where does this strange entrance lead?").also { stage = 20 }
                3 -> player(Chathead.NEUTRAL, "Good day to you too.").also { stage = END_DIALOGUE }
                4 -> player(Chathead.NEUTRAL, "I'm impressed, that tree  is growing on that shed.").also { stage = 40 }
            }
            10 -> {
                if (Diary.hasClaimedLevelRewards(player, DiaryType.KARAMJA, 2)) {
                    npc("Most certainly, bwana. You may enter for free.")
                    stage = END_DIALOGUE
                } else if (getAttribute(player, "saniboch:paid", false)) {
                    npc(Chathead.NEUTRAL, "Most certainly, you have already given me lots of nice", "coins.")
                    stage = END_DIALOGUE
                } else {
                    npc(Chathead.FRIENDLY, "Most certainly, but I must charge you the sum of 875", "coins first.").also { stage = 11 }
                }
            }

            11 -> {
                if (!inInventory(player, Items.COINS_995, 875)) {
                    player(Chathead.HALF_GUILTY, "I don't have the money on me at the moment.")
                    stage = END_DIALOGUE
                    return true
                } else {
                    options("Ok, here's 875 coins.", "Never mind.", "Why is it worth the entry cost?").also { stage = 12 }
                }
            }
            12 -> when (buttonId) {
                1 -> player(Chathead.NEUTRAL, "Ok, here's 875 coins.").also { stage = 32 }
                2 -> player(Chathead.HALF_GUILTY, "Never mind.").also { stage = END_DIALOGUE }
                3 -> player(Chathead.HALF_ASKING,"Why is it worth the entry cost?").also { stage = 30 }
            }
            20 -> npc(Chathead.NEUTRAL, "To a huge fearsome dungeon, populated by giants and", "strange dogs. Adventurers come from all around to", "explore its depths.").also { stage = 21 }
            21 -> npc(Chathead.NEUTRAL, "I know not what lies deeper in myself, for my skills in", "agility and woodcutting are inadequate.").also { stage = END_DIALOGUE }
            30 -> npc(Chathead.NEUTRAL, "It leads to a huge fearsome dungeon, populated by", "giants and strange dogs. Adventurers come from all", "around to explore its depths.").also { stage++ }
            31 -> npc(Chathead.NEUTRAL, "I know not what lies deeper in myself, for my skills in", "agility and woodcutting are inadequate, but I hear tell", "of even greater dangers deeper in.").also { stage = END_DIALOGUE }
            32 -> {
                if (Diary.hasClaimedLevelRewards(player, DiaryType.KARAMJA, 2)) {
                    npc("You may enter for free, bwana.")
                    stage = END_DIALOGUE
                } else if (getAttribute(player, "saniboch:paid", false)) {
                    npc("You have already given me lots of nice coins, you may go in.")
                    stage = END_DIALOGUE
                } else if (removeItem(player, Item(Items.COINS_995, 875))) {
                    sendMessage(player, "You pay Saniboch 875 coins.")
                    setAttribute(player, "/save:saniboch:paid", true)
                    sendItemDialogue(player, Items.COINS_6964, "You give Saniboch 875 coins.")
                    stage = 33
                } else {
                    sendMessage(player, "You don't have enough coins.")
                    stage = END_DIALOGUE
                }
            }

            33 -> npc(Chathead.FRIENDLY, "Many thanks. You may now pass the door. May your", "death be a glorious one!").also { stage = END_DIALOGUE }
            35 -> {
                if (Diary.hasClaimedLevelRewards(player, DiaryType.KARAMJA, 2)) {
                    npc("You may enter for free, bwana.")
                    stage = END_DIALOGUE
                    return true
                } else if (getAttribute(player, "saniboch:paid", false)) {
                    npc("You have already given me lots of nice coins, you may", "go in.")
                    stage = END_DIALOGUE
                    return true
                }
                if (!inInventory(player, Items.COINS_995, 875)) {
                    player("I don't have the money on me at the moment.")
                    stage = 36
                    return true
                }
                stage = 12
                handle(interfaceId, 1)
            }
            36 -> npc(Chathead.NEUTRAL, "Well this is a dungeon for the more wealthy discerning", "adventurer, be gone with your riff raff.").also { stage++ }
            37 -> player(Chathead.NEUTRAL, "But you don't even have clothes, how can you seriously", "call anyone riff raff.").also { stage++ }
            38 -> npc(Chathead.NEUTRAL, "Hummph.").also { stage = END_DIALOGUE }
            40 -> npc(Chathead.NEUTRAL, "My employer tells me it is an uncommon sort of tree", "called the Fyburglars tree.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SanibochDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SANIBOCH_1595)
}
