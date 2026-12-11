package core.net.amsc



/**
 * Holds information of a certain game world.
 *
 * @author Emperor
 */
class WorldStatistics(val id: Int) {
    val players: MutableList<String> = ArrayList(20)
}
