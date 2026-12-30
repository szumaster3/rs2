package content.region.misthalin.varrock.quest.what_lies_below.plugin

import content.data.Quests

import core.api.amountInBank
import core.api.amountInInventory
import core.api.getQuestStage
import core.api.produceGroundItem
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * @author adam
 */
@Initializable
class OutlawNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any, ): AbstractNPC = OutlawNPC(id, location)

    override fun onAttack(e: Entity) {
        sendChat("Stand and deliver!")
    }

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        if (killer is Player) {
            val player = killer.asPlayer()
            if (getQuestStage(player, Quests.WHAT_LIES_BELOW.questName) == 10) {
                val amount = amountInInventory(player, WhatLiesBelowListener.RATS_PAPER) + amountInBank(player, WhatLiesBelowListener.RATS_PAPER)
                if (amount < 5) {
                    produceGroundItem(player, WhatLiesBelowListener.RATS_PAPER, 1, getLocation())
                }
            }
        }
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.SUROK_OUTLAW1_5842,
        NPCs.SUROK_OUTLAW2_5843,
        NPCs.SUROK_OUTLAW3_5844,
        NPCs.SUROK_OUTLAW4_5845,
        NPCs.SUROK_OUTLAW5_5846,
        NPCs.SUROK_OUTLAW6_5847,
        NPCs.SUROK_OUTLAW7_5848,
        NPCs.SUROK_OUTLAW8_5849,
        NPCs.SUROK_OUTLAW9_5850,
    )
}
