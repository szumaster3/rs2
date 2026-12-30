package content.global.skill.hunter

import core.api.*
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import kotlin.math.ceil
import shared.consts.Sounds

/**
 * Defines trap placement, capture transitions and the items returned on removal.
 * @author Vexia
 */
open class TrapSetting(
    val nodeIds: IntArray,
    val items: Array<Item>,
    val objectIds: IntArray,
    val baitIds: IntArray,
    val option: String,
    val level: Int,
    val failId: Int,
    val setupAnimation: Animation,
    val dismantleAnimation: Animation,
    val isObjectTrap: Boolean,
) {
    constructor(
        nodeId: Int, objectIds: IntArray, baitIds: IntArray, option: String, failId: Int,
        setupAnimation: Animation, dismantleAnimation: Animation, level: Int,
    ) : this(intArrayOf(nodeId), arrayOf(Item(nodeId)), objectIds, baitIds, option, level,
        failId, setupAnimation, dismantleAnimation, false)

    open fun clear(wrapper: TrapWrapper, type: Int): Boolean {
        returnItems(wrapper.scenery, wrapper, type)
        wrapper.type.removeHook(wrapper.hook)
        SceneryBuilder.remove(wrapper.scenery)
        return true
    }

    open fun returnItems(scenery: Scenery, wrapper: TrapWrapper, type: Int) {
        if (type == 0) {
            if (!isObjectTrap) createGroundItem(items.first(), scenery.location, wrapper.player)
            return
        }
        if (!isObjectTrap) addTool(wrapper.player, wrapper, type)
        wrapper.items.forEach { addItemOrDrop(wrapper.player, it.id, it.amount) }
    }

    open fun addTool(player: Player, wrapper: TrapWrapper, type: Int) {
        addItemOrDrop(player, items.first().id, 1)
    }

    open fun hasItems(player: Player): Boolean = items.all { player.inventory.containsItem(it) }

    protected fun createGroundItem(item: Item, location: Location, player: Player) {
        GroundItemManager.create(GroundItem(Item(item.id, item.amount), location, player))
    }

    open fun buildObject(player: Player, node: Node): Scenery = Scenery(objectIds.first(), player.location)

    fun investigate(player: Player, scenery: Scenery) {
        val wrapper = HunterManager.getInstance(player).getWrapper(scenery)
        if (wrapper == null) {
            sendMessage(player, "This isn't your trap.")
            return
        }
        sendMessage(player, if (wrapper.isSmoked) "This trap has been smoked." else "This trap hasn't been smoked.")
        if (wrapper.baitId != null) sendMessage(player, "This trap has been baited.")
    }

    fun catchNpc(wrapper: TrapWrapper, node: TrapNode, npc: NPC) {
        val player = wrapper.player
        val success = isSuccess(player, node)
        npc.lock(if (success) 3 else 2)
        wrapper.busyTicks = 4
        npc.walkingQueue.reset()
        npc.pulseManager.clear()
        wrapper.ticks += 4
        wrapper.isFailed = !success
        GameWorld.Pulser.submit(object : Pulse(1) {
            private var counter = 0

            override fun pulse(): Boolean {
                if (wrapper !in wrapper.manager.traps) return true
                if (++counter < 2) return false
                handleCatch(counter, wrapper, node, npc, success)
                if (counter == 2) {
                    if (success) {
                        val transform = getTransformId(wrapper, node)
                        npc.setAttribute("hunter", GameWorld.ticks + 6)
                        npc.finalizeDeath(player)
                        if (transform != -1) wrapper.setObject(transform)
                        npc.properties.teleportLocation = npc.properties.spawnLocation
                    } else {
                        npc.moveStep()
                        wrapper.setObject(getFailId(wrapper, node))
                    }
                    return false
                }
                if (!success) {
                    npc.moveStep()
                    return true
                }
                wrapper.ticks = GameWorld.ticks + 100
                wrapper.capture(node)
                wrapper.setObject(getFinalId(wrapper, node))
                val loc = wrapper.scenery.location
                when (wrapper.type) {
                    Traps.BIRD_SNARE -> {
                        playAudio(player, Sounds.HUNTING_NOOSE_2637, 0, 1, loc, 10)
                        playAudio(player, Sounds.HUNTING_BIRDCAUGHT_2625, 20, 1, loc, 10)
                    }
                    Traps.BOX_TRAP -> {
                        playAudio(player, Sounds.HUNTING_BOXTRAP_2627, 0, 1, loc, 10)
                        sendMessage(player, "It looks like there is something caught inside this trap.")
                    }
                    Traps.NET_TRAP -> {
                        playAudio(player, Sounds.HUNTING_TWITCHNET_2652, 0, 1, loc, 10)
                        playAudio(player, Sounds.SALAMANDER_HIT_739, 20, 1, loc, 10)
                    }
                    Traps.DEAD_FALL -> playAudio(player, Sounds.HUNTING_DEADFALL_2631, 0, 1, loc, 10)
                    else -> Unit
                }
                return true
            }
        })
    }

    open fun handleCatch(counter: Int, wrapper: TrapWrapper, node: TrapNode, npc: NPC, success: Boolean) {}

    open fun isSuccess(player: Player, node: TrapNode): Boolean {
        val level = player.skills.getStaticLevel(Skills.HUNTER) + getFamiliarBoost(player, Skills.HUNTER)
        val chance = ceil((level * 50.0 - node.level * 17.0) / node.level / 3 * 4)
        return chance >= RandomFunction.random(99)
    }

    open fun createHook(wrapper: TrapWrapper) = TrapHook(wrapper, arrayOf(wrapper.scenery.location))
    open fun reward(player: Player, node: Node, wrapper: TrapWrapper) {}
    open fun canCatch(wrapper: TrapWrapper, npc: NPC): Boolean = true
    fun getNodeForObjectId(objectId: Int): Int = nodeIds[objectIds.indexOf(objectId)]
    fun getObjectForNode(node: Node): Int = objectIds[nodeIds.indexOf(node.id)]
    open fun getTransformId(wrapper: TrapWrapper, node: TrapNode): Int = node.transformId
    open fun getFinalId(wrapper: TrapWrapper, node: TrapNode): Int = node.finalId
    open fun getFailId(wrapper: TrapWrapper, node: TrapNode): Int = failId

    open fun getLimitMessage(player: Player): String {
        val limit = HunterManager.getInstance(player).maximumTraps
        return "You don't have a high enough Hunter level to set up more than $limit trap" + if (limit == 1) "." else "s."
    }

    open fun getTimeUpMessage(): String {
        val name = if (isObjectTrap) SceneryDefinition.forId(nodeIds.first()).name else ItemDefinition.forId(nodeIds.first()).name
        return "The ${name.lowercase()} " + if (isObjectTrap) "trap that you constructed has collapsed." else "that you laid has fallen over."
    }

    open fun exceedsLimit(player: Player): Boolean = false
}
