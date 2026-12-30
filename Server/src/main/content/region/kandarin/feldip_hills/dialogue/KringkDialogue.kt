package content.region.kandarin.feldip_hills.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.START_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Kringk dialogue.
 */
@Initializable
class KringkDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        npc = NPC(NPCs.AFR_OGRESS_KRINGK_7058)
        when (stage) {
            START_DIALOGUE -> if (!hasRequirement(player, Quests.AS_A_FIRST_RESORT.questName)) {
                playerl(Chathead.ASKING, "What's going on here?").also { stage++ }
            } else {
                npcl(Chathead.CHILD_NORMAL, "I would offer haircut, but it hard to do style for puny human with puny head. Me know. You want wig intead? Me give you big-big discount!").also { stage = 5 }
            }
            1 -> npcl(Chathead.CHILD_NORMAL, "Me very busy. No have time to talk to puny creature like you.").also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "Well, excuse me!").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "No excuse for you - you in my way.").also { stage++ }
            4 -> end()
            5 -> {
                sendOptions(player, "Would you like to buy an ogre wig for 50 gp?", "Yes, please.", "No, thank you.").also { stage++ }
            }

            6 -> when (buttonId) {
                1 -> player("Yes, please.").also { stage++ }
                2 -> player("No, thank you.").also { stage = 4 }
            }

            7 -> {
                if (freeSlots(player) == 0) {
                    npcl(Chathead.CHILD_NORMAL, "You no have enough room to hold it, human. Come back when you have space.").also { stage = 4 }
                    return true
                }
                if (!removeItem(player, Item(Items.COINS_995, 50))) {
                    npcl(Chathead.CHILD_NORMAL, "You no have enough shiny pretties, human.").also { stage = 4 }
                } else {
                    addItemOrDrop(player, Items.OGRE_WIG_12559)
                    npcl(Chathead.CHILD_NORMAL, "There you go. Nice wig for you, made from de freshest wolfsie bones.").also { stage = 4 }
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = KringkDialogue(player)

    override fun getIds(): IntArray = intArrayOf(7099)
}
