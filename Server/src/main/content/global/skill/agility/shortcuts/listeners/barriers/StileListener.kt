package content.global.skill.agility.shortcuts.listeners.barriers

import content.global.skill.agility.shortcuts.data.StileOrientation
import core.api.*
import core.api.utils.Vector
import core.game.activity.ActivityManager
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Scenery

/**
 * Handles the various stile shortcuts.
 * @author Ceikry
 */
class StileListener : InteractionListener {
    private val ids = intArrayOf(
        Scenery.STILE_993, Scenery.STILE_3730, Scenery.STILE_7527, Scenery.STILE_19222,
        Scenery.STILE_22302, Scenery.STILE_29460, Scenery.STILE_33842, Scenery.STILE_34776,
        Scenery.STILE_39508, Scenery.STILE_39509, Scenery.STILE_39510, Scenery.STILE_45205,
    )
    private val FALCONRY_STILE = Scenery.STILE_19222

    override fun defineListeners() {
        on(ids, IntType.SCENERY, "climb-over") { p, n ->
            val direction = Vector.betweenLocs(p.location, n.location).toDirection()
            val startLoc = p.location.transform(direction, 1)
            val endLoc = p.location.transform(direction, 2)

            closeAllInterfaces(p)
            p.walkingQueue.reset()
            p.walkingQueue.addPath(startLoc.x, startLoc.y)
            forceMove(p, startLoc, endLoc, 0, animationCycles(839), direction, 839) {
                val end = endLoc.transform(direction, 1)
                p.walkingQueue.reset()
                p.walkingQueue.addPath(end.x, end.y)

                if (n.id == FALCONRY_STILE)
                    handleFalconry(p, endLoc)
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, ids, "climb-over") { e, n ->
            return@setDest getInteractLocation(e.location, n.location, getOrientation(n.direction))
        }
    }

    companion object {
        fun getInteractLocation(pLoc: Location, sLoc: Location, orientation: StileOrientation): Location {
            when (orientation) {
                StileOrientation.HORIZONTAL -> {
                    if (pLoc.x <= sLoc.x) return sLoc.transform(-1, 0, 0)
                    else return sLoc.transform(2, 0, 0)
                }

                StileOrientation.VERTICAL -> {
                    if (pLoc.y <= sLoc.y) return sLoc.transform(0, -1, 0)
                    else return sLoc.transform(0, 2, 0)
                }
            }
        }

        fun getOrientation(rotation: Direction): StileOrientation {
            when (rotation) {
                Direction.EAST, Direction.WEST -> return StileOrientation.HORIZONTAL
                else -> return StileOrientation.VERTICAL
            }
        }

        fun handleFalconry(p: Player, endLoc: Location) {
            if (endLoc.y == 3619)
                ActivityManager.start(p, "falconry", false)
            else
                ActivityManager.getActivity("falconry").leave(p, false)
        }
    }
}
