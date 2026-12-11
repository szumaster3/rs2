package core.game.node

import core.api.utils.Vector
import core.game.interaction.DestinationFlag
import core.game.interaction.InteractPlugin
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.tools.StringUtils

/**
 * Represents a node which is anything that is interactable in 2009Scape.
 *
 * @author Emperor
 */
abstract class Node(name: String?, location: Location?) : NodeFields(), NodeFields.Accessors {
    init {
        super.name = name
        super.location = location
    }

    open fun asNpc(): NPC = this as NPC

    open fun asPlayer(): Player = this as Player

    open fun asScenery(): Scenery = this as Scenery

    open fun asItem(): Item = this as Item

    override fun getId(): Int = when (this) {
        is NPC -> getId()
        is Scenery -> getId()
        is Item -> getId()
        else -> -1
    }

    override fun getIdHash(): Int = if (this is Item) getIdHash() else -1

    override fun getCenterLocation(): Location {
        val offset = super.size shr 1
        return super.location.transform(offset, offset, 0)
    }

    override fun getMathematicalCenter(): Vector {
        val topRight = super.location.transform(super.size - 1, super.size - 1, 0)
        val x = (super.location.x.toDouble() + topRight.x.toDouble()) / 2.0
        val y = (super.location.y.toDouble() + topRight.y.toDouble()) / 2.0
        return Vector(x, y)
    }

    open fun getFaceLocation(fromLoc: Location?): Location {
        val center = getMathematicalCenter()
        val fromVec = Vector(fromLoc!!.x.toDouble(), fromLoc.y.toDouble())
        val difference = fromVec - center
        val end = center + difference.invert()
        return Location.create(end.x.toInt(), end.y.toInt(), fromLoc.z)
    }

    override fun getName(): String = super.name

    override fun getUsername(): String = StringUtils.formatDisplayName(super.name)

    override fun getIndex(): Int = super.index

    override fun setIndex(index: Int) {
        super.index = index
    }

    override fun getLocation(): Location = super.location

    override fun setLocation(location: Location?) {
        super.location = location
    }

    override fun getDirection(): Direction = super.direction

    override fun setDirection(direction: Direction?) {
        if (direction != null) super.direction = direction
    }

    open fun size(): Int = super.size

    override fun setSize(size: Int) {
        super.size = size
    }

    override fun isActive(): Boolean = super.active

    override fun setActive(active: Boolean) {
        super.active = active
    }

    override fun getInteraction(): InteractPlugin = run {
        if (super.interactPlugin != null && !super.interactPlugin.isInitialized) {
            super.interactPlugin.setDefault()
        }
        super.interactPlugin
    }

    override fun setInteraction(interactPlugin: InteractPlugin?) {
        super.interactPlugin = interactPlugin
    }

    override fun getDestinationFlag(): DestinationFlag = super.destinationFlag

    override fun setDestinationFlag(destinationFlag: DestinationFlag?) {
        super.destinationFlag = destinationFlag
    }

    override fun getSize(): Int = super.size

    override fun isRenderable(): Boolean = super.renderable

    override fun setRenderable(renderable: Boolean) {
        super.renderable = renderable
    }

    /**
     * A repository for managing Node instances.
     */
    open class NodeRepository {
        companion object {
            private val nodeMap = HashMap<Int, Node>()

            @JvmStatic
            fun registerNode(node: Node?) {
                val index = node!!.getIndex()
                nodeMap[index] = node
            }

            @JvmStatic
            fun getAllNodes(): MutableCollection<Node> = nodeMap.values

            @JvmStatic
            fun forId(id: Int): Node? = nodeMap[id]

            @JvmStatic
            fun isEmpty(id: Int): Boolean = !nodeMap.containsKey(id)
        }
    }
}
