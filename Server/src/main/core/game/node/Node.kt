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
        super<NodeFields>.name = name
        super<NodeFields>.location = location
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
        val offset = super<NodeFields>.size shr 1
        return super<NodeFields>.location.transform(offset, offset, 0)
    }

    override fun getMathematicalCenter(): Vector {
        val topRight = super<NodeFields>.location.transform(super<NodeFields>.size - 1, super<NodeFields>.size - 1, 0)
        val x = (super<NodeFields>.location.x.toDouble() + topRight.x.toDouble()) / 2.0
        val y = (super<NodeFields>.location.y.toDouble() + topRight.y.toDouble()) / 2.0
        return Vector(x, y)
    }

    open fun getFaceLocation(fromLoc: Location?): Location {
        val center = getMathematicalCenter()
        val fromVec = Vector(fromLoc!!.x.toDouble(), fromLoc.y.toDouble())
        val difference = fromVec - center
        val end = center + difference.invert()
        return Location.create(end.x.toInt(), end.y.toInt(), fromLoc.z)
    }

    override fun getName() = super<NodeFields>.name

    override fun getUsername(): String = StringUtils.formatDisplayName(super<NodeFields>.name)

    override fun getIndex(): Int = super<NodeFields>.index

    override fun setIndex(index: Int) {
        super<NodeFields>.index = index
    }

    override fun getLocation() = super<NodeFields>.location

    override fun setLocation(location: Location?) {
        super<NodeFields>.location = location
    }

    override fun getDirection() = super<NodeFields>.direction

    override fun setDirection(direction: Direction?) {
        if (direction != null) super<NodeFields>.direction = direction
    }

    open fun size(): Int = super<NodeFields>.size

    override fun setSize(size: Int) {
        super<NodeFields>.size = size
    }

    override fun isActive(): Boolean = super<NodeFields>.active

    override fun setActive(active: Boolean) {
        super<NodeFields>.active = active
    }

    override fun getInteraction() = run {
        if (super<NodeFields>.interactPlugin != null && !super<NodeFields>.interactPlugin.isInitialized) {
            super<NodeFields>.interactPlugin.setDefault()
        }
        super<NodeFields>.interactPlugin
    }

    override fun setInteraction(interactPlugin: InteractPlugin?) {
        super<NodeFields>.interactPlugin = interactPlugin
    }

    override fun getDestinationFlag() = super<NodeFields>.destinationFlag

    override fun setDestinationFlag(destinationFlag: DestinationFlag?) {
        super<NodeFields>.destinationFlag = destinationFlag
    }

    override fun getSize(): Int = super<NodeFields>.size

    override fun isRenderable(): Boolean = super<NodeFields>.renderable

    override fun setRenderable(renderable: Boolean) {
        super<NodeFields>.renderable = renderable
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
