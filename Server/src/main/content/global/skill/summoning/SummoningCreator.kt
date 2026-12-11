package content.global.skill.summoning

import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.map.RegionManager.getObject
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Object responsible for summoning creation tasks.
 * @author Vexia
 */
object SummoningCreator {

    internal const val INTERFACE = 79
    internal const val POUCH_GRID = 16
    internal const val SCROLL_GRID = 17
    internal const val FIRST_RECIPE = 1
    internal const val LAST_RECIPE = 78
    internal const val ICONS_PER_RECIPE = 5
    internal const val ITEM_ICON_OFFSET = 2
    internal const val POUCH_ENUM = 1182
    internal const val SCROLL_ENUM = 1188
    internal const val SCROLL_POUCH_ENUM = 1277
    internal const val POUCH_PREVIEW_ENUM = 1183
    internal const val SCROLL_PREVIEW_ENUM = 1184
    internal const val MODE_ATTRIBUTE = "summoning:pouch-mode"

    /**
     * Opens the summoning creation interface.
     */
    @JvmStatic
    fun open(player: Player, pouch: Boolean) = configure(player, pouch)

    /**
     * Configures the summoning interface.
     */
    @JvmStatic
    fun configure(player: Player, pouch: Boolean) {
        if (player.interfaceManager.hasMainComponent(INTERFACE)) {
            if (player.getAttribute<Boolean?>(MODE_ATTRIBUTE) == pouch) return
        } else if (player.interfaceManager.open(Component(INTERFACE)) == null) {
            return
        }
        player.setAttribute(MODE_ATTRIBUTE, pouch)

        for (child in intArrayOf(14, POUCH_GRID, 18, 20, 21, 24, 25)) {
            setComponentVisibility(player, INTERFACE, child, !pouch)
        }
        for (child in intArrayOf(15, SCROLL_GRID, 19, 22, 23, 26, 27)) {
            setComponentVisibility(player, INTERFACE, child, pouch)
        }

        val grid = if (pouch) POUCH_GRID else SCROLL_GRID
        val hash = (INTERFACE shl 16) or grid
        val verb = if (pouch) "Infuse" else "Transform"
        // CS2 757 and 763 take the grid, column count, unused layout argument, and recipe bounds.
        // Eight tiles at the 53-pixel script step fit the 453-pixel pane in interface_79.
        val options = arrayOf("$verb-X", "$verb-All", "$verb-10", "$verb-5", verb)
        if (pouch) {
            player.packetDispatch.sendRunScript(
                757, "Iiiiissssss", "List", *options, LAST_RECIPE, FIRST_RECIPE, 20, 8, hash,
            )
        } else {
            player.packetDispatch.sendRunScript(
                763, "Iiiiisssss", *options, LAST_RECIPE, FIRST_RECIPE, 20, 8, hash,
            )
        }
        // lore_interface_inv_draw_slot assigns ops 1..5, Examine to 6, and the optional List to 7.
        val mask = IfaceSettingsBuilder().enableOptions(0..(if (pouch) 6 else 5)).build()
        for (recipe in FIRST_RECIPE..LAST_RECIPE) {
            val child = (recipe - FIRST_RECIPE) * ICONS_PER_RECIPE + ITEM_ICON_OFFSET
            sendIfaceSettings(player, mask, grid, INTERFACE, child, child)
        }
    }


    /**
     * Method used to create a summoning node type.
     * @param player the player.
     * @param amount the amount.
     * @param node the node.
     */
    @JvmStatic
    fun create(player: Player, amount: Int, node: Any?) {
        if (amount <= 0) return
        node?.let {
            lock(player, 3)
            CreateTask(player, SummoningNode.parse(node), amount).start()
        }
    }

    /**
     * Method used to list the items needed for a pouch.
     * @param pouch the pouch.
     */
    @JvmStatic
    fun list(player: Player, pouch: SummoningPouch) {
        (DataMap.get(1186).dataStore[pouch.pouchId] as? String)?.let { sendMessage(player, it) }
    }

    /**
     * @author 'Vexia
     */
    class CreateTask(player: Player, private val type: SummoningNode, private val amount: Int) : SkillingTask<Item>(player, cycleTicks = 6, processDelay = 6, resetAnimation = true) {

        private val objectIDs = run {
            val loc = when (player?.location?.regionId) {
                9366 -> Location(2323, 9629, 0)
                9372 -> Location(2332, 10009, 0)
                10031 -> Location(2521, 3055, 0)
                10802 -> Location(2716, 3211, 0)
                13201 -> Location(3295, 9311, 0)
                13720 -> Location(3441, 9749, if (player?.location?.z == 1) 1 else 0)
                else -> Location(2209, 5344, 0)
            }
            getObject(loc)
        }

        private fun requiredItems(): Array<Item> = type.required.map { item ->
            if (item.id == Items.SNAKE_HIDE_6287 && !player.inventory.containsItem(item)) {
                Item(Items.SNAKE_HIDE_7801, item.amount)
            } else {
                item
            }
        }.toTypedArray()

        private fun hasProductSpace(required: Array<Item>): Boolean {
            val inventory = player.inventory
            if (inventory.hasSpaceFor(type.product)) return true
            if (type.product.definition.isStackable && inventory.contains(type.product.id, 1)) return false
            return required.any { !it.definition.isStackable || inventory.getAmount(it.id) == it.amount }
        }

        override fun canContinue(): Boolean {
            return when {
                getStatLevel(player, Skills.SUMMONING) < type.level -> {
                    sendMessage(player, "You need a Summoning level of at least ${type.level} to do this.")
                    false
                }

                amount <= 0 || !requiredItems().all { player.inventory.containsItem(it) } -> {
                    sendMessage(player, "You don't have the required items to make this.")
                    false
                }

                // "You should speak to Pikkupstix. He will tell you what to do with the scrolls and the"
                // "spirit wolf pouch."

                // You should speak to Pikkupstix to get your reward.

                else -> true
            }
        }

        override fun canStart(): Boolean = amount > 0 && objectIDs != null

        override fun onStart() {
            player.interfaceManager.close()
        }

        private var startedAnimation = false

        override fun playAnimation() {
            startedAnimation = true
            objectIDs?.let { animateScenery(player, it, 8509, true) }
            playAudio(player, Sounds.CRAFT_POUCH_4164)
            animate(player, Animations.WOLF_PLAYER_OBELISK_POUCH_CHARGE_8500)
            playAudio(player, Sounds.CRAFT_POUCH_4164)
        }

        override fun onStop(cancelled: Boolean) {
            if (startedAnimation) objectIDs?.let { animateScenery(player, it, 8510, true) }
        }

        override fun process(): Boolean {
            playAudio(player, Sounds.CRAFT_POUCH_4164)
            animate(player, Animations.WOLF_PLAYER_OBELISK_POUCH_CHARGE_8500)
            var crafted = 0
            while (crafted < amount)
            {
                val required = requiredItems()
                if (!required.all { player.inventory.containsItem(it) }) {
                    return true
                }
                if (!hasProductSpace(required)) {
                    sendMessage(player, "You don't have enough inventory space.")
                    return true
                }

                if (player.inventory.remove(*required))
                {
                    player.inventory.add(type.product)
                    rewardXP(player, Skills.SUMMONING, type.experience)
                    crafted++
                } else {
                    return true
                }
            }
            return true
        }
    }

    /**
     * Represents a summoning node type.
     * @author Vexia
     */
    class SummoningNode(val base: Any, val required: Array<Item>, val product: Item, val experience: Double, val level: Int) {
        val isPouch: Boolean get() = base is SummoningPouch

        companion object {
            /**
             * Parses a node (either a pouch or scroll) into a [SummoningNode] object.
             *
             * @param node The node to parse.
             * @return The parsed [SummoningNode].
             * @throws IllegalArgumentException If the node type is invalid.
             */
            fun parse(node: Any): SummoningNode =
                when (node) {
                    is SummoningPouch ->
                        SummoningNode(
                            base = node,
                            required = node.items,
                            product = Item(node.pouchId, 1),
                            experience = node.createExperience,
                            level = node.requiredLevel,
                        )

                    is SummoningScroll ->
                        SummoningNode(
                            base = node,
                            required = node.items.map { Item(it, 1) }.toTypedArray(),
                            product = Item(node.itemId, 10),
                            experience = node.xp,
                            level = node.level,
                        )

                    else -> throw IllegalArgumentException("Invalid node type: [${node::class.simpleName}]")
                }
        }
    }
}
