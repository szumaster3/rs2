package content.region.kandarin.feldip_hills.mobilising_armies_camp.plugin

import content.global.activity.mobilising_armies.plugin.BroganRewardShopInterface
import content.global.activity.mobilising_armies.plugin.SpoilsOfWarInterface
import content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue.JuniorCadetBofflDialogue
import content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue.JuniorCadetGrimefaceDialogue
import content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue.JuniorCadetNirolDialogue
import content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue.LordMarshalBroganDialogue
import core.api.getUsedOption
import core.api.openDialogue
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * Handles interaction around Mobilising Armies Command centre.
 */
class MobArmiesCampPlugin : InteractionListener {

    override fun defineListeners() {
        on(NPCs.LORD_MARSHAL_BROGAN_8929, IntType.NPC, "talk-to", "rewards-shop", "rewards-spoils", "rewards-enchant") { player, node ->
            when (getUsedOption(player))
            {
                "rewards-shop"    -> BroganRewardShopInterface.openFor(player)
                "rewards-spoils"  -> SpoilsOfWarInterface.openFor(player)
                "rewards-enchant" -> openDialogue(player, LordMarshalBroganDialogue(40), node.asNpc())
                else              -> openDialogue(player, LordMarshalBroganDialogue(), node.asNpc())
            }

            return@on true
        }

        on(NPCs.JUNIOR_CADET_GRIMEFACE_8937, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JuniorCadetGrimefaceDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.JUNIOR_CADET_NIROL_8932, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JuniorCadetNirolDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.JUNIOR_CADET_BOFF_8934, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JuniorCadetBofflDialogue(), node.asNpc())
            return@on true
        }

        on(Scenery.OFFICER_TOWER_DOOR_43859, IntType.SCENERY, "enter") { player, node ->
            DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            return@on true
        }
    }
}