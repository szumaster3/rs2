package content.global.skill.agility.shortcuts

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.cyclesToTicks
import shared.consts.Animations

/**
 * Handles the stepping stone shortcut.
 * @author Ceikry
 */
@Initializable
class SteppingStoneShortcut : OptionHandler() {
    private val stones = HashMap<Location,SteppingStoneInstance>()
    internal class SteppingStoneInstance(val pointA: Location, val pointB: Location, val option: String, val levelReq: Int)

    override fun handle(player: Player?, node: Node?, option: String?): Boolean {
        player ?: return false
        val stone = stones[player.location]
        stone ?: return false

        if(player.skills.getLevel(Skills.AGILITY) < stone.levelReq){
            player.sendMessage("You need an agility level of ${stone.levelReq} for this shortcut.")
            return true
        }

        val finalDest = when(player.location){
            stone.pointA -> stone.pointB
            stone.pointB -> stone.pointA
            else -> player.location
        }
        closeAllInterfaces(player)
        jumpNext(player, finalDest)
        return true
    }

    /**
     * Starts the next jump only after the previous stone has been reached.
     */
    private fun jumpNext(player: Player, destination: Location) {
        if (player.location == destination) return
        val offset = getOffset(player, destination)
        val next = player.location.transform(offset.first, offset.second, 0)
        val cycles = animationCycles(ANIMATION.id)
        player.locks.lockTeleport(cyclesToTicks(cycles) + 1)
        forceMove(player, player.location, next, 0, cycles, null, ANIMATION.id) {
            player.walkingQueue.updateTeleport()
            jumpNext(player, destination)
        }
    }

    fun getOffset(player: Player, location: Location): Pair<Int,Int>{
        var diffX = location.x - player.location.x
        var diffY = location.y - player.location.y
        if(diffX > 1) diffX = 1
        if(diffX < -1) diffX = -1
        if(diffY > 1) diffY = 1
        if(diffY < -1) diffY = -1
        return Pair(diffX,diffY)
    }

    fun configure(objects: IntArray, pointA: Location, pointB: Location, option: String, levelReq: Int){
        val instance = SteppingStoneInstance(pointA,pointB, option, levelReq)
        objects.forEach {
            SceneryDefinition.forId(it).handlers["option:$option"] = this
        }
        stones.put(pointA,instance)
        stones.put(pointB, instance)
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        configure(intArrayOf(2335,2333),Location.create(2925,2947,0),Location.create(2925,2951,0),"cross",30)
        configure(intArrayOf(9315),Location.create(3149, 3363, 0),Location.create(3154, 3363, 0),"jump-onto",31)

        return this
    }

    companion object {
        /**
         * Represents the animation to use.
         */
        private val ANIMATION = Animation(Animations.HUMAN_SPOT_JUMP_741)
    }
}
