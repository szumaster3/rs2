package content.region.kandarin.seers_village.quest.elemental_workshop_1.plugin

import content.data.Quests

import core.api.getVarbit
import core.game.node.entity.player.Player

/**
 * @author Woah, with love
 */
object EWUtils {

    const val LEFT_WATER_CONTROL_STATE = 2058
    const val RIGHT_WATER_CONTROL_STATE = 2059
    const val WATER_WHEEL_STATE = 2060
    const val FURNACE_STATE = 2062
    const val BELLOWS_STATE = 2063

    fun leftWaterControlBit(player: Player): Int = getVarbit(player, LEFT_WATER_CONTROL_STATE)

    fun rightWaterControlBit(player: Player): Int = getVarbit(player, RIGHT_WATER_CONTROL_STATE)

    fun leftWaterControlEnabled(player: Player): Boolean = getVarbit(player, LEFT_WATER_CONTROL_STATE) == 1

    fun rightWaterControlEnabled(player: Player): Boolean = getVarbit(player, RIGHT_WATER_CONTROL_STATE) == 1

    fun waterWheelEnabled(player: Player): Boolean = getVarbit(player, WATER_WHEEL_STATE) == 1

    fun bellowsEnabled(player: Player): Boolean = getVarbit(player, BELLOWS_STATE) == 1

    fun currentStage(player: Player): Int = player.questRepository.getStage(Quests.ELEMENTAL_WORKSHOP_I.questName)
}
