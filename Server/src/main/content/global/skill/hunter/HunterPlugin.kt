package content.global.skill.hunter

import content.data.Quests
import content.global.skill.hunter.NetTrapSetting.NetTrap
import content.global.skill.hunter.Traps.Companion.forNode
import core.api.addItem
import core.api.hasRequirement
import core.api.inInventory
import core.api.lock
import core.api.playAudio
import core.api.removeItem
import core.api.sendMessage
import core.api.visualize
import core.cache.def.Definition
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.NodeUsageEvent
import core.game.interaction.OptionHandler
import core.game.interaction.UseWithHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.RegionManager.getObject
import core.plugin.ClassScanner.definePlugin
import core.plugin.Initializable
import core.plugin.Plugin
import java.util.*
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Main plugin for Hunter skill interactions.
 * @author Vexia
 */
@Initializable
class HunterPlugin : OptionHandler() {

    override fun newInstance(arg: Any?): Plugin<Any> {
        var definition: Definition<*>? = null
        for (trap in Traps.values()) {
            for (nodeId in trap.settings.nodeIds) {
                definition =
                    if (trap.settings.isObjectTrap) SceneryDefinition.forId(nodeId) else ItemDefinition.forId(nodeId)
                definition!!.handlers["option:" + trap.settings.option] = this
            }
            if (trap.settings.failId != -1) {
                definition = SceneryDefinition.forId(trap.settings.failId)
                definition.handlers["option:dismantle"] = this
                definition.handlers["option:deactivate"] = this
            }
            for (objectId in trap.settings.objectIds) {
                definition = SceneryDefinition.forId(objectId)
                definition.handlers["option:deactivate"] = this
                definition.handlers["option:dismantle"] = this
                definition.handlers["option:investigate"] = this
            }
            for (node in trap.nodes) {
                for (objectId in node.objectIds) {
                    if (objectId < 0) continue
                    definition = SceneryDefinition.forId(objectId)
                    definition.handlers["option:check"] = this
                    definition.handlers["option:retrieve"] = this
                }
            }
        }
        for (trap in NetTrap.values()) {
            SceneryDefinition.forId(trap.bent).handlers["option:dismantle"] = this
            SceneryDefinition.forId(trap.failed).handlers["option:dismantle"] = this
            SceneryDefinition.forId(trap.net).handlers["option:dismantle"] = this
            SceneryDefinition.forId(trap.caught).handlers["option:check"] = this
            SceneryDefinition.forId(trap.bent).handlers["option:investigate"] = this
            SceneryDefinition.forId(trap.failed).handlers["option:investigate"] = this
            SceneryDefinition.forId(trap.net).handlers["option:investigate"] = this
        }
        definePlugin(HunterNPC())
        definePlugin(HunterItemPlugin())
        definePlugin(FalconryPlugin())
        definePlugin(HuntingItemUseWithHandler())
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val trap = forNode(node) ?: return false
        when (option) {
            "lay", "activate", "set-trap", "trap" -> {
                trap.create(player, node)
                return true
            }

            "dismantle", "deactivate", "retrieve", "check" -> {
                trap.dismantle(player, (node.asScenery()))
                return true
            }

            "investigate" -> {
                trap.investigate(player, node.asScenery())
                return true
            }
        }
        return true
    }

    /**
     * Gets the destination for walking to a trap node.
     */
    override fun getDestination(node: Node, n: Node): Location? {
        if (n.name.startsWith("Bird")) {
            if (node.location == n.location) {
                return n.location.transform(node.direction, 1)
            }
        }
        return null
    }

    override fun isWalk(player: Player, node: Node): Boolean = node is GroundItem || node !is Item

    override fun isWalk(): Boolean = false

    /**
     * Handles using items on traps (e.g., baiting or smoking).
     * @author Vexia
     */
    class HuntingItemUseWithHandler : UseWithHandler(*ids) {

        override fun newInstance(arg: Any?): Plugin<Any> {
            for (trap in Traps.values()) {
                for (objectId in trap.settings.objectIds) {
                    addHandler(objectId, OBJECT_TYPE, this)
                }
            }
            return this
        }

        override fun handle(event: NodeUsageEvent): Boolean {
            val player = event.player
            val scenery = event.usedWith as? Scenery ?: event.used as? Scenery ?: return false
            val item = event.usedItem
            val wrapper = HunterManager.getInstance(player).getWrapper(scenery)
            if (wrapper == null) {
                sendMessage(player, "This isn't your trap!")
                return true
            }
            if (wrapper.isBusy || wrapper.isCaught || wrapper.isFailed) return true
            if (item.id == Items.LIT_TORCH_594) {
                wrapper.smoke()
            } else {
                wrapper.bait(item)
            }
            return true
        }

        companion object {
            /**
             * Returns all item ids that can be used on traps (bait or torch).
             */
            val ids: IntArray
                get() {
                    val list: MutableList<Int> = ArrayList(10)
                    for (trap in Traps.values()) {
                        for (id in trap.settings.baitIds) {
                            list.add(id)
                        }
                    }
                    list.add(Items.LIT_TORCH_594)
                    val array = IntArray(list.size)
                    for (i in array.indices) {
                        array[i] = list[i]
                    }
                    return array
                }
        }
    }

    /**
     * Handles releasing trapped animals and butterflies.
     * @author Vexia
     */
    class HunterItemPlugin : OptionHandler() {

        override fun newInstance(arg: Any?): Plugin<Any?> {
            ItemDefinition.setOptionHandler("release", this)
            return this
        }

        override fun handle(player: Player, node: Node, option: String): Boolean {
            when (option) {
                "release" -> {
                    val type = ReleaseType.forId(node.id) ?: return false
                    type.release(player, node.asItem())
                }

            }
            return true
        }

        override fun isWalk(): Boolean = false

        /**
         * Enum representing different types of releasable items for Hunter skill.
         * @author Vexia
         */
        enum class ReleaseType(vararg val ids: Int) {
            TRAPS(Items.CHINCHOMPA_10033, Items.RED_CHINCHOMPA_10034, Items.FERRET_10092, Items.ORANGE_SALAMANDER_10146, Items.RED_SALAMANDER_10147, Items.BLACK_SALAMANDER_10148, Items.SWAMP_LIZARD_10149, 14832, 14833),
            BUTTERFLY(Items.RUBY_HARVEST_10020, Items.SAPPHIRE_GLACIALIS_10018, Items.SNOWY_KNIGHT_10016, Items.BLACK_WARLOCK_10014) {

                override fun release(player: Player, item: Item) {
                    val node = BNetTypes.forItem(item) ?: return
                    if (removeItem(player, item)) {
                        visualize(player, Animations.HUNTING_OPENING_BUTTERFLY_JAR_5213, node.graphics[1])
                        addItem(player, Items.BUTTERFLY_JAR_10012)
                    }
                }
            };

            open fun release(player: Player, item: Item) {
                val multiple = item.amount > 1
                if (!removeItem(player, item)) return
                sendMessage(
                    player,
                    "You release the " + item.name.lowercase(Locale.getDefault()) + (if (multiple) "s" else "") +
                            " and " +
                            (if (multiple) "they" else "it") +
                            " bound" +
                            (if (!multiple) "s" else "") +
                            " away.",
                )
            }

            companion object {
                @JvmStatic
                fun forId(id: Int): ReleaseType? {
                    for (type in values()) {
                        for (i in type.ids) {
                            if (i == id) {
                                return type
                            }
                        }
                    }
                    return null
                }
            }
        }
    }

}

/**
 * @author Vexia
 */
class TrapCreateTask(player: Player, node: Node, val trap: Traps) : SkillingTask<Node>(
    player, node,
    cycleTicks = trap.settings.setupAnimation.definition.durationTicks.coerceAtLeast(1),
    processDelay = (trap.settings.setupAnimation.definition.durationTicks - 1).coerceAtLeast(0),
    resetAnimation = true,
    interactionRange = null,
) {
    private val startLocation: Location = if (node is GroundItem) node.getLocation() else player.location
    private var groundItem: GroundItem? = null
    private var prepared = false
    private val instance: HunterManager = HunterManager.getInstance(player)

    override fun onStart() {
        if (!setUp()) {
            stopTask()
            return
        }
        prepared = true
        when (trap) {
            Traps.BIRD_SNARE -> playAudio(player, Sounds.HUNTING_SETNOOSE_2646, 40)
            Traps.BOX_TRAP -> playAudio(player, Sounds.HUNTING_LAYBOXTRAP_2636, 20)
            Traps.NET_TRAP -> playAudio(player, Sounds.HUNTING_SET_TWITCHNET_2644).also { lock(player, 3) }
            Traps.RABBIT_SNARE -> playAudio(player, Sounds.HUNTING_SETSNARE_2647)
            Traps.DEAD_FALL -> playAudio(player, Sounds.HUNTING_SETDEADFALL_2645, 130).also { lock(player, 6) }
            Traps.IMP_BOX -> playAudio(player, Sounds.HUNTING_BOXTRAP_2627)
        }
        player.packetDispatch.sendMessage("You begin setting up the trap.")
    }

    override fun canContinue(): Boolean {
        if (player.skills.getStaticLevel(Skills.HUNTER) < trap.settings.level) {
            sendMessage(
                player,
                "You need a Hunter level of at least " + trap.settings.level + " in order to setup a " + node!!.name.lowercase() + ".",
            )
            return false
        }
        if (trap == Traps.RABBIT_SNARE && !hasRequirement(player, Quests.EAGLES_PEAK.questName)) return false
        if (instance.exceedsTrapLimit(trap)) {
            sendMessage(player, trap.settings.getLimitMessage(player))
            return false
        }
        if (!trap.settings.isObjectTrap && getObject(player.location) != null) {
            sendMessage(player, "You can't lay a trap here.")
            return false
        }
        if (player.location != startLocation) {
            return false
        }
        if (trap.settings.isObjectTrap) return trap.settings.hasItems(player)
        if (prepared) return groundItem?.let {
            it.isActive && !it.isRemoved && RegionManager.getRegionChunk(it.location).items.any { item -> item === it }
        } == true
        return if (isGroundSetup) node!!.isActive else player.inventory.containsItem(node as Item)
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        player.animator.forceAnimation(trap.settings.setupAnimation)
    }

    override fun process(): Boolean {
        val source = node ?: return true
        var `object` = trap.settings.buildObject(player, source)
        if (isGroundSetup || groundItem != null) {
            GroundItemManager.destroy(groundItem)
        }
        if (!trap.settings.isObjectTrap) {
            player.moveStep()
        } else {
            SceneryBuilder.remove(source.asScenery())
        }
        `object` = SceneryBuilder.add(`object`)
        instance.register(trap, source, `object`)
        return true
    }

    private fun setUp(): Boolean {
        player.lock(1)
        player.walkingQueue.reset()
        if (trap.settings.isObjectTrap) return true
        if (isGroundSetup) {
            groundItem = node as GroundItem
            return groundItem?.isActive == true
        }
        val item = node as? Item ?: return false
        if (!player.inventory.remove(item)) return false
        groundItem = GroundItem(item, player.location, player)
        GroundItemManager.create(groundItem!!)
        return true
    }

    val isGroundSetup: Boolean
        get() = node is GroundItem
}

/**
 * @author Vexia
 */
class TrapDismantleTask(player: Player, node: Scenery, wrapper: TrapWrapper) : SkillingTask<Scenery>(
    player, node,
    cycleTicks = (wrapper.type.settings.dismantleAnimation.definition.durationTicks + 1).coerceAtLeast(1),
    processDelay = wrapper.type.settings.dismantleAnimation.definition.durationTicks.coerceAtLeast(0),
    resetAnimation = true,
    interactionRange = null,
) {

    val wrapper: TrapWrapper = wrapper
    val trap: Traps = wrapper.type

    private var reserved = false
    private var busyUntil = 0
    private var previousExpiry = 0
    private var previousBusyUntil = 0
    private var reservedExpiry = 0
    private val instance: HunterManager = HunterManager.getInstance(player)

    override fun onStart() {
        val duration = trap.settings.dismantleAnimation.definition.durationTicks + 1
        previousExpiry = wrapper.ticks
        previousBusyUntil = wrapper.busyTicks
        reservedExpiry = maxOf(previousExpiry + duration, GameWorld.ticks + duration + 1)
        wrapper.ticks = reservedExpiry
        wrapper.busyTicks = duration + 1
        busyUntil = wrapper.busyTicks
        reserved = true
        when (trap) {
                Traps.BIRD_SNARE -> {
                    lock(player, 5)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 50)
                }

                Traps.BOX_TRAP -> {
                    lock(player, 4)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 50)
                }

                Traps.NET_TRAP -> {
                    lock(player, 5)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 20)
                }

                Traps.RABBIT_SNARE, Traps.DEAD_FALL -> {
                    lock(player, 4)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 80)
                }

                Traps.IMP_BOX -> {}
        }
    }

    override fun canContinue(): Boolean {
        if (!instance.isOwner(node) || instance.getWrapper(node) !== wrapper) {
            sendMessage(player, "This isn't your trap!")
            return false
        }
        if (!reserved && wrapper.isBusy) return false
        val returnsTool = !trap.settings.isObjectTrap && !(trap == Traps.IMP_BOX && wrapper.isCaught)
        val itemCount = wrapper.items.size + if (returnsTool) 1 else 0
        val difference = itemCount - player.inventory.freeSlots()
        if (player.inventory.freeSlots() < itemCount) {
            player.packetDispatch.sendMessage(
                "You don't have enough inventory space. You need " + difference + " more free slot" +
                        (if (difference > 1) "s" else "") +
                        ".",
            )
            return false
        }
        return true
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        player.animator.forceAnimation(trap.settings.dismantleAnimation)
    }

    override fun process(): Boolean {
        if (wrapper.type.settings.clear(wrapper, 1)) {
            instance.deregister(wrapper)
            wrapper.reward?.let {
                player.skills.addExperience(Skills.HUNTER, it.experience, true)
            }
            player.packetDispatch.sendMessage("You dismantle the trap.")
        }
        return true
    }

    override fun onStop(cancelled: Boolean) {
        if (reserved && wrapper.busyTicks == busyUntil) {
            wrapper.busyTicks = if (cancelled) (previousBusyUntil - GameWorld.ticks).coerceAtLeast(0) else 0
            if (cancelled && wrapper.ticks == reservedExpiry) wrapper.ticks = previousExpiry
        }
    }
}

/**
 * Flushes a rabbit through another opening in the same six-hole warren.
 * The player must have placed a snare directly in front of that exit.
 */
class RabbitSnarePlugin : InteractionListener {
    override fun defineListeners() {
        on(RABBIT_HOLE, IntType.SCENERY, "flush") { player, node ->
            flush(player, node.asScenery())
            return@on true
        }
        onUseWith(IntType.SCENERY, Items.FERRET_10092, RABBIT_HOLE) { player, _, hole ->
            flush(player, hole.asScenery())
            return@onUseWith true
        }
    }

    private fun flush(player: Player, hole: Scenery) {
        if (!hasRequirement(player, Quests.EAGLES_PEAK.questName)) return
        if (!inInventory(player, Items.FERRET_10092)) {
            sendMessage(player, "You need a ferret to flush a rabbit out of the hole.")
            return
        }
        val exits = RegionManager.getLocalScenery(player)
            .filter { it.id == RABBIT_HOLE && it.location != hole.location }
            .distinctBy { it.location }
            .sortedBy { it.location.getDistance(hole.location) }
            .take(5)
        val exit = exits.randomOrNull() ?: return
        val direction = Direction.forWalkFlag(exit.definition.walkingFlag, exit.rotation) ?: return
        val trap = Traps.RABBIT_SNARE
        val wrapper = trap.getByHook(exit.location.transform(direction, 1))
        if (wrapper == null || wrapper.player !== player || wrapper.isBusy || wrapper.isCaught || wrapper.isFailed) {
            sendMessage(player, "The rabbit escapes.")
            return
        }
        val rabbit = trap.nodes.single()
        if (!trap.settings.isSuccess(player, rabbit)) {
            wrapper.isFailed = true
            wrapper.setObject(trap.settings.failId)
            sendMessage(player, "The rabbit escapes.")
            return
        }
        wrapper.capture(rabbit)
        wrapper.ticks = GameWorld.ticks + 100
        wrapper.setObject(rabbit.finalId)
        sendMessage(player, "A rabbit is caught in your snare.")
    }

    companion object {
        private const val RABBIT_HOLE = 19337
    }
}
