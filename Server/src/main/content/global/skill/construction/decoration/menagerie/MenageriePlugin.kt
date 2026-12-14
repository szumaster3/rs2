package content.global.skill.construction.decoration.menagerie

import content.data.GameAttributes
import content.global.skill.construction.BuildingUtils
import content.global.skill.construction.Menagerie
import content.global.skill.summoning.pets.Pet
import content.global.skill.summoning.pets.Pets
import core.api.sendMessage
import core.api.setAttribute
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Scenery as Objects

/**
 * Handles furniture interactions in the Menagerie.
 */
class MenageriePlugin : InteractionListener {

    override fun defineListeners() {
        on(intArrayOf(Objects.OAK_PET_HOUSE_44828, Objects.TEAK_PET_HOUSE_44829,
            Objects.MAHOGANY_PET_HOUSE_44830, Objects.CONSECRATED_PET_HOUSE_44831,
            Objects.DESECRATED_PET_HOUSE_44832, Objects.NATURAL_PET_HOUSE_44833,
            Objects.OAK_PET_FEEDER_44834, Objects.TEAK_PET_FEEDER_44835), IntType.SCENERY, "upgrade") { player, node ->
            if (!player.houseManager.isBuildingMode) {
                sendMessage(player, "You have to be in building mode to do this.")
                return@on true
            }
            val scenery = node.asScenery()
            val hotspot = Menagerie.builtHotspot(player, scenery) ?: return@on true
            setAttribute(player, "con:hsobject", scenery)
            setAttribute(player, GameAttributes.CON_HOTSPOT, hotspot)
            BuildingUtils.openBuildInterface(player, hotspot.hotspot)
            return@on true
        }

        on(intArrayOf(Objects.OAK_PET_FEEDER_44834, Objects.TEAK_PET_FEEDER_44835, Objects.MAHOGANY_PET_FEEDER_44836), IntType.SCENERY, "feed-all") { player, node ->
            if (Menagerie.builtHotspot(player, node.asScenery()) == null) return@on true
            val manager = player.familiarManager
            for (item in player.inventory.toArray()) {
                if (item != null && Pets.forId(item.id) != null) {
                    manager.petDetails[item.idHash]?.let { it.updateHunger(-it.hunger) }
                }
            }
            (manager.familiar as? Pet)?.let {
                it.details.updateHunger(-it.details.hunger)
                it.sendConfiguration()
            }
            sendMessage(player, "You feed your pets.")
            return@on true
        }
    }
}
