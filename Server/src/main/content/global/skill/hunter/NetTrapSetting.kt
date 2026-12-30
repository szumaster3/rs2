package content.global.skill.hunter

import core.api.addScenery
import core.api.removeScenery
import core.api.sendMessage
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.SceneryBuilder
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Vexia
 */
class NetTrapSetting : TrapSetting(
    nodeIds = intArrayOf(19652, 19663, 19671, 19679, 28564),
    items = arrayOf(Item(Items.SMALL_FISHING_NET_303), Item(Items.ROPE_954)),
    objectIds = NetTrap.ids,
    baitIds = intArrayOf(10142, 10143, 10144, 10145, Items.NUTS_12130),
    option = "set-trap",
    level = 29,
    failId = -1,
    setupAnimation = Animation(Animations.HUNTING_SETTING_SAPLING_TRAP_5215),
    dismantleAnimation = Animation.create(Animations.HUMAN_HUNTING_DISMANTLE_NET_5207),
    isObjectTrap = true,
) {
    override fun hasItems(player: Player): Boolean {
        if (!super.hasItems(player)) {
            sendMessage(player, "You need a net and a rope to set a net trap.")
            return false
        }
        return true
    }

    override fun clear(wrapper: TrapWrapper, type: Int): Boolean {
        if (super.clear(wrapper, type)) {
            wrapper.secondary?.takeIf { it.isActive }?.let { removeScenery(it) }
            addScenery(wrapper.scenery.transform(wrapper.netType.original))
            return true
        }
        return false
    }

    override fun returnItems(scenery: core.game.node.scenery.Scenery, wrapper: TrapWrapper, type: Int) {
        super.returnItems(scenery, wrapper, type)
        if (type == 0) {
            for (i in items) {
                createGroundItem(i, scenery.location, wrapper.player)
            }
        }
    }

    override fun reward(player: Player, node: Node, wrapper: TrapWrapper) {
        val `object` = wrapper.scenery
        wrapper.netType = requireNotNull(NetTrap.forId(node.id))
        var rotation = 0
        var increment = 0
        var x = false
        val netInfo = getNetInfo(player, node)
        rotation = netInfo[0] as Int
        increment = netInfo[1] as Int
        x = netInfo[2] as Boolean
        var secondary: core.game.node.scenery.Scenery? = core.game.node.scenery.Scenery(
            wrapper.netType.net,
            `object`.location.transform(if (x) increment else 0, if (!x) increment else 0, 0),
            rotation,
        )
        secondary = SceneryBuilder.add(secondary)
        wrapper.secondary = secondary
        player.moveStep()
        wrapper.addItem(*items)
        player.inventory.remove(*wrapper.type.settings.items)
    }

    override fun handleCatch(counter: Int, wrapper: TrapWrapper, node: TrapNode, npc: NPC, success: Boolean) {
        when (counter) {
            2 -> wrapper.secondary?.let { removeScenery(it) }
            3 -> if (!success) {
                wrapper.setObject(wrapper.netType.failed)
            }
        }
    }

    override fun canCatch(wrapper: TrapWrapper, npc: NPC): Boolean = when (wrapper.netType) {
        NetTrap.GREEN -> npc.id == 5117
        NetTrap.ORANGE -> npc.id == 5114
        NetTrap.RED -> npc.id == 5115
        NetTrap.BLACK -> npc.id == 5116
        NetTrap.SQUIRREL -> npc.id == 6921 || npc.id in 7309..7312
    }

    override fun buildObject(player: Player, node: Node): core.game.node.scenery.Scenery =
        (node as core.game.node.scenery.Scenery).transform(NetTrap.forId(node.getId())!!.bent)

    override fun createHook(wrapper: TrapWrapper): TrapHook = TrapHook(wrapper, arrayOf(requireNotNull(wrapper.secondary).location))

    override fun getTransformId(wrapper: TrapWrapper, node: TrapNode): Int = wrapper.netType.catching

    override fun getFinalId(wrapper: TrapWrapper, node: TrapNode): Int = wrapper.netType.caught

    override fun getFailId(wrapper: TrapWrapper, node: TrapNode): Int = wrapper.netType.failing

    override fun getTimeUpMessage(): String = "The net trap that you constructed has collapsed."

    private fun getNetInfo(player: Player, node: Node): Array<Any> {
        val rotation: Int
        val increment: Int
        var x = false
        if (player.location.x < node.location.x) {
            rotation = 3
            increment = -1
            x = true
        } else if (player.location.x > node.location.x) {
            rotation = 1
            increment = 1
            x = true
        } else if (player.location.y < node.location.y) {
            rotation = 2
            increment = -1
        } else {
            rotation = 0
            increment = 1
        }
        return arrayOf(rotation, increment, x)
    }

    /**
     * @author Vexia
     */
    enum class NetTrap(val original: Int, @JvmField val bent: Int, val failing: Int, @JvmField val failed: Int, val catching: Int, @JvmField val caught: Int, @JvmField val net: Int) {
        GREEN(Scenery.YOUNG_TREE_19679, Scenery.YOUNG_TREE_19678, Scenery.NET_TRAP_19676, Scenery.NET_TRAP_19677, Scenery.NET_TRAP_19674, Scenery.NET_TRAP_19675, Scenery.NET_TRAP_19651),
        SQUIRREL(Scenery.YOUNG_TREE_28564, Scenery.YOUNG_TREE_28563, Scenery.NET_TRAP_28752, Scenery.NET_TRAP_28753, Scenery.NET_TRAP_28750, Scenery.NET_TRAP_28751, Scenery.NET_TRAP_28566),
        ORANGE(Scenery.YOUNG_TREE_19652, Scenery.YOUNG_TREE_19650, Scenery.NET_TRAP_19657, Scenery.NET_TRAP_19656, Scenery.NET_TRAP_19655, Scenery.NET_TRAP_19654, Scenery.NET_TRAP_19665),
        RED(Scenery.YOUNG_TREE_19663, Scenery.YOUNG_TREE_19662, Scenery.NET_TRAP_19660, Scenery.NET_TRAP_19661, Scenery.NET_TRAP_19658, Scenery.NET_TRAP_19659, Scenery.NET_TRAP_19673),
        BLACK(Scenery.YOUNG_TREE_19671, Scenery.YOUNG_TREE_19670, Scenery.NET_TRAP_19668, Scenery.NET_TRAP_19669, Scenery.NET_TRAP_19666, Scenery.NET_TRAP_19667, Scenery.NET_TRAP_19681), ;

        companion object {
            @JvmStatic
            fun forId(id: Int): NetTrap? {
                for (trap in values()) {
                    if (trap.original == id) {
                        return trap
                    }
                }
                return null
            }

            val ids: IntArray
                get() {
                    val ids: MutableList<Int> = ArrayList(10)
                    for (trap in values()) {
                        ids.add(trap.bent)
                        ids.add(trap.caught)
                        ids.add(trap.net)
                        ids.add(trap.original)
                    }
                    val array = IntArray(ids.size)
                    for (i in array.indices) {
                        array[i] = ids[i]
                    }
                    return array
                }
        }
    }
}
