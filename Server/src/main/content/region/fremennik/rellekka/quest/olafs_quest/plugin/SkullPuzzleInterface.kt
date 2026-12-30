package content.region.fremennik.rellekka.quest.olafs_quest.plugin

import content.data.Quests
import core.api.*
import core.game.global.action.DoorActionHandler
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery as GameScenery
import core.game.world.map.Location
import core.game.world.map.RegionManager.getObject
import shared.consts.Components
import shared.consts.Scenery

class SkullPuzzleInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(IFACE) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            if (buttonID == 1) {
                closeInterface(player)
                return@onNative true
            }
            if (buttonID !in 7..11) return@onNative false
            val session = getAttribute<PuzzleSession?>(player, SESSION, null) ?: return@onNative false
            if (getQuestStage(player, Quests.OLAFS_QUEST.questName) < 4 ||
                !player.location.withinDistance(session.wall, 2)) {
                closeInterface(player)
                return@onNative true
            }
            val wall = getObject(session.wall.z, session.wall.x, session.wall.y, Scenery.PICTURE_WALL_23156)
            if (wall == null) {
                closeInterface(player)
                return@onNative true
            }
            if (buttonID == 11) {
                if (session.rotations.all { it == 0 }) {
                    setAttribute(player, SOLVED, true)
                    closeInterface(player)
                    sendMessage(player, "Something in the wall goes 'clunk'.")
                } else {
                    sendMessage(player, "The door is locked.")
                }
                return@onNative true
            }
            for (disc in leverDiscs[buttonID - 7]) {
                session.rotations[disc] = (session.rotations[disc] + 1) % POSITIONS
                drawDisc(player, disc, session.rotations[disc])
            }
            true
        }
        onClose(IFACE) { player, _ ->
            removeAttribute(player, SESSION)
            true
        }
    }

    companion object {
        private const val IFACE = Components.OLAF2_SKULL_PUZZLE_253
        private const val SESSION = "olafs-quest:skull-puzzle-session"
        private const val SOLVED = "/save:olafs-quest:skull-puzzle-solved"
        private const val POSITIONS = 8
        private const val ANGLE_STEP = 2048 / POSITIONS

        private val discComponents = intArrayOf(3, 4, 5, 6)
        private val leverDiscs = arrayOf(
            intArrayOf(0, 2),
            intArrayOf(1, 2),
            intArrayOf(2, 3),
            intArrayOf(1, 3),
        )

        private class PuzzleSession(val wall: Location, val rotations: IntArray)

        fun isSolved(player: Player): Boolean =
            getAttribute(player, SOLVED, false) || getQuestStage(player, Quests.OLAFS_QUEST.questName) >= 98

        fun open(player: Player, wall: GameScenery) {
            if (!player.location.withinDistance(wall.location, 2)) return
            if (isSolved(player)) {
                DoorActionHandler.handleAutowalkDoor(player, wall)
                return
            }
            openInterface(player, IFACE)
            if (player.interfaceManager.opened?.id != IFACE) return
            val rotations = IntArray(discComponents.size)
            for (discs in leverDiscs) {
                for (disc in discs) rotations[disc] = (rotations[disc] + POSITIONS - 1) % POSITIONS
            }
            setAttribute(player, SESSION, PuzzleSession(wall.location, rotations))
            for (disc in rotations.indices) drawDisc(player, disc, rotations[disc])
        }

        private fun drawDisc(player: Player, disc: Int, rotation: Int) {
            sendAngleOnInterface(player, IFACE, discComponents[disc], 420, 512, rotation * ANGLE_STEP)
        }
    }
}
