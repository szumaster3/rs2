package content.global.plugin.item.with_npc

import core.api.inInventory
import core.api.inventoryTransaction
import core.api.openDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class ChaliceOnKingPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles using Poison chalice on King Arthur NPC.
         */

        onUseWith(IntType.NPC, Items.POISON_CHALICE_197, NPCs.KING_ARTHUR_251) { player, used, target ->
            if (!inInventory(player, used.asItem())) return@onUseWith true
            openDialogue(player, ChaliceOnArthurDialogue(used.asItem()), target.asNpc())
            return@onUseWith true
        }
    }

    inner class ChaliceOnArthurDialogue(private val chalice: Item) : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when(stage) {
                0 -> npc(Chathead.SAD, "You have chosen poorly.").also { stage++ }
                1 -> player(Chathead.ANNOYED, "Excuse me?").also { stage++ }
                2 -> npcl(Chathead.HALF_GUILTY, "Sorry, I meant to say 'thank you'. Most refreshing.").also { stage++ }
                3 -> playerl(Chathead.DISGUSTED_HEAD_SHAKE, "Are you sure that stuff is safe to drink?").also { stage++ }
                4 -> npcl(Chathead.FRIENDLY, "Oh yes, Stankers' creations may be dangerous for those with weak constitutions, but, personally. I find them rather invigorating.").also { stage++ }
                5 -> {
                    val owner = player ?: return
                    val king = npc ?: return
                    end()
                    if (!king.isActive || !owner.location.withinMaxnormDistance(king.location, 1)) return
                    if (!inventoryTransaction(owner) { removeFromSlot(chalice) }) return
                    owner.achievementDiaryManager.finishTask(owner, DiaryType.SEERS_VILLAGE, 0, 3)
                }
            }
        }

    }
}
