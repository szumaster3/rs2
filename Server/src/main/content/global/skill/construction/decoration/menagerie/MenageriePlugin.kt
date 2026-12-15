package content.global.skill.construction.decoration.menagerie

import content.data.GameAttributes
import content.global.skill.construction.BuildHotspot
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
        onUseAnyWith(IntType.SCENERY, Objects.OAK_PET_HOUSE_44828, Objects.TEAK_PET_HOUSE_44829,
            Objects.MAHOGANY_PET_HOUSE_44830, Objects.CONSECRATED_PET_HOUSE_44831,
            Objects.DESECRATED_PET_HOUSE_44832, Objects.NATURAL_PET_HOUSE_44833) { player, used, node ->
            MenageriePets.deposit(player, used.asItem(), node.asScenery())
            true
        }

        on(intArrayOf(Objects.OAK_PET_HOUSE_44828, Objects.TEAK_PET_HOUSE_44829,
            Objects.MAHOGANY_PET_HOUSE_44830, Objects.CONSECRATED_PET_HOUSE_44831,
            Objects.DESECRATED_PET_HOUSE_44832, Objects.NATURAL_PET_HOUSE_44833), IntType.SCENERY, "store") { player, node ->
            PetHouseInterface.open(player, node.asScenery())
            return@on true
        }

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
            val hotspot = Menagerie.builtHotspot(player, node.asScenery(), true) ?: return@on true
            if (hotspot.hotspot != BuildHotspot.PET_FEEDER) return@on true
            val limit = MenageriePets.feederCapacity(hotspot.decorationIndex)
            if (limit == 0) return@on true
            val manager = player.familiarManager
            var fed = 0
            for (item in player.inventory.toArray()) {
                if (fed >= limit) break
                if (item != null && Pets.forId(item.id) != null) {
                    val details = manager.petDetails[item.idHash] ?: continue
                    if (details.feedFully()) fed++
                }
            }
            if (fed < limit) {
                (manager.familiar as? Pet)?.let {
                    if (it.details.feedFully()) {
                        it.sendConfiguration()
                        fed++
                    }
                }
            }
            sendMessage(player, if (fed > 0) "You feed your pets." else "You have no hungry pets with you.")
            return@on true
        }
    }
}
