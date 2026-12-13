package content.global.plugins.inter.with_npc

import content.region.other.ape_atoll.dialogue.ZooknockDialogueFile
import content.data.Quests
import core.api.getQuestStage
import core.api.isInInventorySlot
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items
import shared.consts.NPCs

open class ItemsOnZooknockPlugin: InteractionListener {
    private val goldBar = Items.GOLD_BAR_2357
    private val monkeyAmuletMould = Items.MAMULET_MOULD_4020
    private val monkeyDentures = Items.MONKEY_DENTURES_4006
    val items = intArrayOf(goldBar, monkeyDentures, monkeyAmuletMould)

    val zooknockNPC = NPCs.MM_ZOOKNOCK_1425

    override fun defineListeners() {
        onUseWith(IntType.NPC, items, zooknockNPC) { player, used, target ->
            if (getQuestStage(player, Quests.MONKEY_MADNESS.questName) !in 30..31) return@onUseWith false
            if (!isInInventorySlot(player, used.asItem())) return@onUseWith true
            openDialogue(player, ZooknockDialogueFile(used.id, used.asItem()), target.asNpc())
            return@onUseWith true
        }
    }
}
