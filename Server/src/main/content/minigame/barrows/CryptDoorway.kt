package content.minigame.barrows

import core.api.getVarbit
import core.game.node.entity.player.Player
import shared.consts.Vars

/**
 * Represents the paired doors within the Barrows catacombs.
 * @author Kris (29.11.2018)
 */
internal enum class CryptDoorway(val varbitId: Int, val central: Boolean = false) {
    EAST_TO_CENTER(Vars.VARBIT_BARROWS_EAST_TO_CENTER_478, true),
    SOUTH_TO_CENTER(Vars.VARBIT_BARROWS_SOUTH_TO_CENTER_480, true),
    WEST_TO_CENTER(Vars.VARBIT_BARROWS_WEST_TO_CENTER_477, true),
    NORTH_TO_CENTER(Vars.VARBIT_BARROWS_NORTH_TO_CENTER_473, true),
    NORTH_LONG_PASSAGE(Vars.VARBIT_BARROWS_NORTH_LONG_PASSAGE_469),
    WEST_LONG_PASSAGE(Vars.VARBIT_BARROWS_WEST_LONG_PASSAGE_470),
    SOUTH_LONG_PASSAGE(Vars.VARBIT_BARROWS_SOUTH_LONG_PASSAGE_484),
    EAST_LONG_PASSAGE(Vars.VARBIT_BARROWS_EAST_LONG_PASSAGE_476),
    NORTH_WEST_TO_WEST(Vars.VARBIT_BARROWS_NORTH_WEST_TO_WEST_471),
    WEST_TO_SOUTH_WEST(Vars.VARBIT_BARROWS_WEST_TO_SOUTH_WEST_479),
    SOUTH_WEST_TO_SOUTH(Vars.VARBIT_BARROWS_SOUTH_WEST_TO_SOUTH_482),
    SOUTH_TO_SOUTH_EAST(Vars.VARBIT_BARROWS_SOUTH_TO_SOUTH_EAST_483),
    SOUTH_EAST_TO_EAST(Vars.VARBIT_BARROWS_SOUTH_EAST_TO_EAST_481),
    EAST_TO_NORTH_EAST(Vars.VARBIT_BARROWS_EAST_TO_NORTH_EAST_475),
    NORTH_EAST_TO_NORTH(Vars.VARBIT_BARROWS_NORTH_EAST_TO_NORTH_474),
    NORTH_TO_NORTH_WEST(Vars.VARBIT_BARROWS_NORTH_TO_NORTH_WEST_472);

    val firstDoorId: Int get() = 6716 + varbitId - 469
    val secondDoorId: Int get() = 6735 + varbitId - 469
    val mask: Int get() = 1 shl (varbitId - 459)

    fun isLocked(player: Player): Boolean = getVarbit(player, varbitId) != 0

    fun getOppositeDoorId(id: Int): Int = when (id) {
        firstDoorId -> secondDoorId
        secondDoorId -> firstDoorId
        else -> error("Scenery $id does not belong to $name")
    }

    companion object {
        private val doorMap = values().flatMap {
            listOf(it.firstDoorId to it, it.secondDoorId to it)
        }.toMap()

        val centralDoors = values().filter { it.central }

        fun forId(id: Int): CryptDoorway? = doorMap[id]
    }
}
