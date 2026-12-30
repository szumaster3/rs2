package content.region.asgarnia.rimmington.crafting_guild.plugin

import core.api.*
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author bushtail (original TheDoorDialogues)
 * @author bushtail, Player Name (original CraftingGuildListeners)
 */
class CraftingGuildPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles access to the Crafting Guild.
         */

        on(GUILD_DOORS, IntType.SCENERY, "open") { player, door ->
            val doorScenery = door.asScenery()
            if (player.location.y < 3289) {
                return@on DoorActionHandler.handleAutowalkDoor(player, doorScenery)
            }

            if (!hasLevelStat(player, Skills.CRAFTING, 40)) {
                sendNPCDialogueLines(player, NPCs.MASTER_CRAFTER_805, Chathead.NEUTRAL, false, "Sorry, only experienced crafters are allowed in here.", "You must be level 40 or above to enter.")
                return@on false
            }

            val hasApron = inEquipment(player, BROWN_APRON)
            val hasCape = anyInEquipment(player, Items.CRAFTING_CAPE_9780, Items.CRAFTING_CAPE_T_9781)

            if (hasApron || hasCape) {
                if (!DoorActionHandler.handleAutowalkDoor(player, doorScenery)) return@on false
                sendNPCDialogue(player, NPCs.MASTER_CRAFTER_805, "Welcome to the Guild of Master Craftsmen.", Chathead.HAPPY)
            } else {
                sendNPCDialogue(player, NPCs.MASTER_CRAFTER_805, "Where's your brown apron? You can't come in here unless you're wearing one.", Chathead.HALF_ASKING)
                addDialogueAction(player) { _, _ ->
                    sendPlayerDialogue(player, "Err... I haven't got one.", Chathead.HALF_THINKING)
                }
            }

            return@on true
        }
    }

    companion object {
        private const val GUILD_DOORS = Scenery.GUILD_DOOR_2647
        private const val BROWN_APRON = Items.BROWN_APRON_1757
    }
}