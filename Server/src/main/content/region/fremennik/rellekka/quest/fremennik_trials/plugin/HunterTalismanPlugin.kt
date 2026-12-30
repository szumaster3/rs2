package content.region.fremennik.rellekka.quest.fremennik_trials.plugin

import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.npc.DraugenNPC
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.interaction.InteractionListener
import core.game.interaction.IntType
import shared.consts.Items
import kotlin.math.abs
import kotlin.math.atan2

class HunterTalismanPlugin : InteractionListener {

    override fun defineListeners() {

        on(Items.HUNTERS_TALISMAN_3696, IntType.ITEM, "locate"){ player, _ ->
            if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_KILL, false) ||
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_VOTE, false)
            ) return@on true

            val savedLocation = getAttribute<Any>(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_LOCATION, "")
            val draugenLoc = possibleLocations.firstOrNull { savedLocation == "${it.x},${it.y}" }
                ?: possibleLocations.random().also {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_LOCATION, "${it.x},${it.y}")
                }

            if (player.location.withinDistance(draugenLoc, 5)) {
                sendDialogue(player, "The Draugen is nearby, be careful!")
                submitWorldPulse(DraugenPulse(player, draugenLoc))
            } else {
                val neededDirection = draugenLoc.getDirection(player as Entity)
                sendMessage(player, "The talisman pulls you to the $neededDirection")
            }
            return@on true
        }

    }

    class DraugenPulse(private val player: Player, private val location: Location) : Pulse(4, player) {
        override fun pulse(): Boolean {
            if (!player.location.withinDistance(location, 5) ||
                !inInventory(player, Items.HUNTERS_TALISMAN_3696) ||
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_SPAWN, false) ||
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_DRAUGEN_KILL, false) ||
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGLI_VOTE, false)
            ) return true

            DraugenNPC(player).init()
            setAttribute(player, "fremtrials:draugen-spawned", true)
            return true
        }
    }

    val possibleLocations = listOf(
        Location(2625,3608),
        Location(2602,3628),
        Location(2668,3714),
        Location(2711,3602),
        Location(2664,3592))


    fun Location.getDirection(entity: Entity): String{
        val loc: Location = this
        val difX: Double = (loc.x - entity.location.x).toDouble()
        val difY: Double = (loc.y - entity.location.y).toDouble()
        val angle = Math.toDegrees(atan2(difX,difY))
        val NORTH  = 0.toDouble()
        val SOUTH = 180.toDouble()
        val EAST = (-90).toDouble()
        val WEST = 90.toDouble()
        val NORTHEAST = (-135).toDouble()
        val NORTHWEST = 135.toDouble()
        val SOUTHEAST = (-45).toDouble()
        val SOUTHWEST = 45.toDouble()
        if(diff(angle,NORTH) < 3){
            return "north"
        }
        if(diff(abs(angle),SOUTH) < 3){
            return "south"
        }
        if(diff(angle,EAST) < 3){
            return "west"
        }
        if(diff(angle,WEST) < 3){
            return "east"
        }
        if(diff(angle,SOUTHEAST) < 45){
            return "north-west"
        }
        if(diff(angle,SOUTHWEST) < 45){
            return "north-east"
        }
        if(diff(angle,NORTHEAST) < 45){
            return "south-west"
        }
        if(diff(angle,NORTHWEST) < 45){
            return "south-east"
        }
        return "$angle"
    }

    fun diff(x: Double,y: Double): Double{
        return abs(x - y)
    }
}