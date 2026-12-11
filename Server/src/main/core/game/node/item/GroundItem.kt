package core.game.node.item

import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.game.world.map.Location

/**
 * Tracks ownership, visibility and expiry of an item on the ground.
 *
 * @author Emperor
 */
open class GroundItem(item: Item, location: Location?, decay: Int, player: Player?) :
    Item(item.id, item.amount, item.charge) {
    var dropper: Player?
    var dropperUid: Int
        private set
    val ticks: Int
    private var expiresAt: Int
    private var remainPrivate = false
    open var isRemainPrivate: Boolean
        get() = remainPrivate
        set(value) {
            remainPrivate = value
        }
    var isRemoved = false

    @JvmField
    var forceVisible = false

    var isRevealPending = false

    init {
        super.location = location
        super.index = -1
        super.interactPlugin.setDefault()
        dropper = player
        dropperUid = if (player == null) -1 else player.details.uid
        ticks = GameWorld.ticks
        expiresAt = ticks + decay
    }

    constructor(item: Item) : this(item, null, null)

    constructor(item: Item, location: Location?) : this(item, location, 200, null)

    constructor(item: Item, location: Location?, player: Player?) : this(item, location, 200, player)

    constructor(item: Item, location: Location?, playerUid: Int, ticks: Int) : this(item, location) {
        dropperUid = playerUid
        expiresAt = ticks
    }

    open fun respawn() {}

    open val isPrivate: Boolean
        get() = !forceVisible && (remainPrivate || expiresAt - GameWorld.ticks > 100)

    override fun isActive(): Boolean = isRemoved || GameWorld.ticks < expiresAt

    fun droppedBy(player: Player): Boolean {
        if (player.details.uid != dropperUid) return false
        dropper = player
        return true
    }

    /**
     * Reads the absolute expiry tick and writes a delay from the current tick.
     */
    var decayTime: Int
        get() = expiresAt
        set(delay) {
            expiresAt = GameWorld.ticks + delay
        }

    open val isAutoSpawn: Boolean
        get() = false

    override fun toString(): String =
        "GroundItem [dropper=${dropper?.username}, ticks=$ticks, decayTime=$expiresAt, " +
            "remainPrivate=$remainPrivate, removed=$isRemoved]"
}
