package core.net.lobby

import core.game.world.GameWorld
import core.game.world.repository.Repository

/**
 * Represents a world's definition.
 *
 * @author Dementhium development team.
 */
open class WorldDefinition(
    open val worldId: Int,
    open val location: Int,
    open val flag: Int,
    open val activity: String,
    open val ip: String,
    open val region: String,
    open val country: Int
) {
    open var players = 0

    open val playerCount: Int
        get() = if (worldId == GameWorld.settings!!.worldId) Repository.players.size else players
}
