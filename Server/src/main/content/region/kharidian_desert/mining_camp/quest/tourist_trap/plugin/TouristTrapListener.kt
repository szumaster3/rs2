package content.region.kharidian_desert.mining_camp.quest.tourist_trap.plugin

import content.data.Quests
import content.region.kharidian_desert.mining_camp.quest.tourist_trap.TouristTrap
import core.api.getQuestStage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.NPCs

class TouristTrapListener : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.NPC, TouristTrap.BARREL.id, NPCs.ANA_822) { player, _, with ->
            if (getQuestStage(player, Quests.THE_TOURIST_TRAP.questName) == 61 &&
                player.inventory.containsItem(TouristTrap.BARREL) && !player.hasItem(TouristTrap.ANNA_BARREL)
            ) {
                player.dialogueInterpreter.open(NPCs.ANA_822, with.asNpc(), true)
            } else {
                return@onUseWith false
            }

            return@onUseWith true
        }
    }
}