package content.region.kharidian_desert.bedabin_camp.plugin

import core.api.findNPC
import core.api.replaceScenery
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * The Bedabin listener.
 * @author 'Vexia
 */
class BedabinListener : InteractionListener {

    override fun defineListeners() {
        on(TENT, IntType.SCENERY, "walk-through") { player, node ->
            val door = node.asScenery()
            if (!door.isActive || door.location != Location(3169, 3046, 0)) return@on true
            if (player.location.y >= 3046) {
                replaceScenery(door, OPEN_TENT_DOOR, 2)
                player.walkingQueue.reset()
                player.walkingQueue.addPath(3169, 3045)
                sendMessage(player, "You walk back out the tent.")
            } else {
                val npc = findNPC(door.location, NOMAD_GUARD)?.takeIf { it.isActive }
                    ?: return@on true
                player.dialogueInterpreter.open(NOMAD_GUARD, npc)
            }

            return@on true
        }

        on(EXPERIMENTAL_ANVIL, IntType.SCENERY, "use") { player, _ ->
            sendMessage(player, "To forge items use the metal you wish to work with the anvil.")
            return@on true
        }

        on(NOMAD_GUARD, IntType.NPC, "talk-to") { player, node ->
            player.dialogueInterpreter.open(node.id, node.asNpc())
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, intArrayOf(NPCs.BEDABIN_GUARD_834), "talk-to") { _, _ ->
            return@setDest Location(3169, 3045, 0)
        }
    }

    companion object {
        private const val TENT = Scenery.TENT_DOOR_2700
        private const val OPEN_TENT_DOOR = 2701
        private const val EXPERIMENTAL_ANVIL = Scenery.AN_EXPERIMENTAL_ANVIL_2672
        private const val NOMAD_GUARD = NPCs.BEDABIN_GUARD_834
    }
}
