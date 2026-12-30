package content.region.kharidian_desert.sophanem.plugin

import content.data.Quests

import core.api.*
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * @author jamix77, Player Name
 */
class SophanemPlugin : InteractionListener {

    override fun defineListeners() {
        on(LADDER_UP, IntType.SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(3315, 2796, 0))
            return@on true
        }

        on(LADDER_DOWN, IntType.SCENERY, "climb-down") { player, _ ->
            if (!hasRequirement(player, Quests.CONTACT.questName)) return@on false
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(2799, 5160, 0))
            return@on true
        }

        on(Scenery.DOOR_6614, IntType.SCENERY, "open") { player, _ ->
            val origin = player.location
            lock(player, 3)
            val fade = Component(Components.EADGAR_FADE_TO_BLACK_115)
            player.interfaceManager.openOverlay(fade)
            val cleanup = {
                if (player.interfaceManager.overlay === fade) closeOverlay(player)
                Unit
            }
            val script = queueScript(player, 2, QueueStrength.SOFT, false, cleanup) {
                if (player.isPlaying && player.location == origin && !player.isTeleporting) {
                    teleport(player, Location.create(3277, 9171, 0), TeleportManager.TeleportType.INSTANT)
                }
                return@queueScript stopExecuting(player)
            }
            if (script == null) cleanup()
            return@on true
        }

        /*
         * Handles using Acne potion on Embalmer.
         */

        onUseWith(IntType.NPC, Items.POTION_195, NPCs.ICS_LITTLE_EMBALMER_1980) { player, _, with ->
            val npc  = with.asNpc()
            openDialogue(player, EmbalmerDialogue(), npc)
            return@onUseWith true
        }

        /*
         * Handles search the spice stall.
         */

        on(Scenery.SPICE_STALL_20348, IntType.SCENERY, "search") { player, _ ->
            sendMessage(player, "Nothing interesting happens.")
            return@on true
        }

    }

    inner class EmbalmerDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when(stage) {
                0 -> npcl(Chathead.SUSPICIOUS, "What are you doing?").also { stage++ }
                1 -> playerl(Chathead.FRIENDLY,"I have this potion which I thought might help ease your itching.").also { stage++ }
                2 -> npcl(Chathead.NEUTRAL, "If I thought that these spots could be cured by some potion, I would have mixed up one for myself before now.").also { stage++ }
                3 -> playerl(Chathead.HALF_GUILTY, "Sorry... I was just trying to help.").also { stage++ }
                4 -> end()
            }
        }
    }

    companion object {
        private const val LADDER_UP = Scenery.LADDER_20277
        private const val LADDER_DOWN = Scenery.LADDER_20275
    }

}
