package content.region.kharidian_desert.mining_camp.quest.tourist_trap.npc

import content.data.Quests
import content.region.kharidian_desert.mining_camp.quest.tourist_trap.TouristTrap
import core.api.getQuestStage
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.NPCs

/**
 * Represents the MercenaryCaptainNPC.
 */
class MercenaryCaptainNPC : AbstractNPC {
    constructor() : super(0, null)

    constructor(id: Int, location: Location?) : super(id, location)

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = MercenaryCaptainNPC(id, location)

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        if (killer is Player) {
            val player = killer
            val questStage = getQuestStage(player, Quests.THE_TOURIST_TRAP.questName)
            if (questStage <= 10) return
            if (!player.hasItem(TouristTrap.METAL_KEY)) {
                val key = Item(TouristTrap.METAL_KEY.id)
                if (player.inventory.add(key, player)) {
                    player.dialogueInterpreter.sendItemMessage(key, "The mercenary captain drops a metal key on the floor.", "You quickly grab the key and add it to your inventory.")
                } else {
                    player.sendMessage("The mercenary captain drops a metal key on the floor.")
                }
            }
            if (questStage < 20) {
                setQuestStage(player, Quests.THE_TOURIST_TRAP.questName, 20)
            }
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DESERTMININGCAPTAIN_830)
}