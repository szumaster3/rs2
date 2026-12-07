package core.game.interaction

import content.global.plugins.item.SpadeDigUtils
import core.api.ContentInterface
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.Location

interface InteractionListener : ContentInterface {
    val ITEM
        get() = IntType.ITEM
    val GROUND_ITEM
        get() = IntType.GROUND_ITEM
    val NPC
        get() = IntType.NPC
    val SCENERY
        get() = IntType.SCENERY

    fun on(
        id: Int,
        type: IntType,
        vararg option: String,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.add(id, type.ordinal, option, handler)
    }

    fun on(
        ids: IntArray,
        type: IntType,
        vararg option: String,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.add(ids, type.ordinal, option, handler)
    }

    @Deprecated("Don't use", ReplaceWith("InteractionListeners.add(option, type.ordinal, handler)"))
    fun on(
        option: String,
        type: IntType,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.add(option, type.ordinal, handler)
    }

    fun on(
        type: IntType,
        vararg option: String,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.add(option, type.ordinal, handler)
    }

    fun onUseWith(
        type: IntType,
        used: Int,
        vararg with: Int,
        handler: (player: Player, used: Node, with: Node) -> Boolean,
    ) {
        InteractionListeners.add(type.ordinal, used, with, handler)
    }

    fun onUseWith(
        type: IntType,
        used: IntArray,
        vararg with: Int,
        handler: (player: Player, used: Node, with: Node) -> Boolean,
    ) {
        InteractionListeners.add(type.ordinal, used, with, handler)
    }

    fun onUseAnyWith(
        type: IntType,
        vararg with: Int,
        handler: (player: Player, used: Node, with: Node) -> Boolean,
    ) {
        InteractionListeners.add(type.ordinal, with, handler)
    }

    fun onUseWithPlayer(
        vararg used: Int,
        handler: (player: Player, used: Node, with: Node) -> Boolean,
    ) {
        InteractionListeners.add(IntType.PLAYER.ordinal, used, handler)
    }

    fun onUseWithWildcard(
        type: IntType,
        predicate: (used: Int, with: Int) -> Boolean,
        handler: (player: Player, used: Node, with: Node) -> Boolean,
    ) {
        InteractionListeners.addWildcard(type.ordinal, predicate, handler)
    }

    fun onEquip(
        id: Int,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.addEquip(id, handler)
    }

    fun onUnequip(
        id: Int,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        InteractionListeners.addUnequip(id, handler)
    }

    fun onEquip(
        ids: IntArray,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        ids.forEach { id -> InteractionListeners.addEquip(id, handler) }
    }

    fun onUnequip(
        ids: IntArray,
        handler: (player: Player, node: Node) -> Boolean,
    ) {
        ids.forEach { id -> InteractionListeners.addUnequip(id, handler) }
    }

    fun defineDestinationOverrides() {}

    fun setDest(
        type: IntType,
        id: Int,
        handler: (Entity, Node) -> Location,
    ) {
        InteractionListeners.addDestOverride(type.ordinal, id, handler)
    }

    fun setDest(
        type: IntType,
        vararg options: String,
        handler: (Entity, Node) -> Location,
    ) {
        InteractionListeners.addDestOverrides(type.ordinal, options, handler)
    }

    fun setDest(
        type: IntType,
        ids: IntArray,
        vararg options: String,
        handler: (Entity, Node) -> Location,
    ) {
        InteractionListeners.addDestOverrides(type.ordinal, ids, options, handler)
    }

    fun onDig(
        location: Location,
        method: (player: Player) -> Unit,
    ) {
        SpadeDigUtils.registerListener(location, method)
    }

    fun flagInstant() {
        val name = this::class.java.name
        InteractionListeners.instantClasses.add(name)
    }

    fun defineInteraction(
        type: IntType,
        ids: IntArray,
        vararg options: String,
        persistent: Boolean = false,
        allowedDistance: Int = 1,
        handler: (player: Player, node: Node, state: Int) -> Boolean,
    ) {
        InteractionListeners.addMetadata(ids, type, options, InteractionMetadata(handler, allowedDistance, persistent))
    }

    fun defineInteraction(
        type: IntType,
        vararg options: String,
        persist: Boolean = false,
        allowedDistance: Int = 1,
        handler: (player: Player, node: Node, state: Int) -> Boolean,
    ) {
        InteractionListeners.addGenericMetadata(options, type, InteractionMetadata(handler, allowedDistance, persist))
    }

    /**
     * Defines separate approach and operate handlers for the same options.
     * Approach requires line of sight; operate takes priority when eligible in the current movement phase.
     * Call apRange(player, -1) in approach to continue towards operate.
     *
     * When a player selects Talk-to from a distance, they call out to the NPC once
     * it is within six tiles and visible. They then walk closer, to within two tiles,
     * before continuing into interaction range. If the NPC is already operable, the
     * approach steps are skipped and the final message is shown immediately.
     *
     * ```kotlin
     * defineInteraction(NPC, npcIds, "talk-to", allowedDistance = 6,
     *     approach = { player, _, state ->
     *         if (state == 0) {
     *             sendMessage(player, "You call out to the NPC.")
     *             apRange(player, 2)
     *         } else {
     *             apRange(player, -1)
     *         }
     *         true
     *     },
     *     operate = { player, _, _ ->
     *         sendMessage(player, "You have reached the NPC.")
     *         true
     *     }
     * )
     * ```
     *
     * A persistent scenery interaction can be used for repeated work. The player
     * walks up to the scenery and receives one progress message per execution while
     * it remains within reach. After the third operation the interaction stops.
     * Returning false keeps the current operation state advancing; clearScripts
     * ends the interaction rather than allowing it to repeat indefinitely.
     *
     * ```kotlin
     * defineInteraction(SCENERY, sceneryIds, option, persistent = true, allowedDistance = 3,
     *     approach = { player, _, _ ->
     *         apRange(player, -1)
     *         false
     *     },
     *     operate = { player, _, state ->
     *         sendMessage(player, "Operation ${state + 1} of 3.")
     *         if (state >= 2) clearScripts(player) else false
     *     }
     * )
     * ```
     *
     * In these examples, npcIds, sceneryIds and option are supplied by the listener.
     *
     * Reference (OSRS): [Entity Interactions](https://osrs-docs.com/docs/mechanics/entity-interactions/).
     */
    fun defineInteraction(
        type: IntType,
        ids: IntArray,
        vararg options: String,
        persistent: Boolean = false,
        allowedDistance: Int = 10,
        approach: InteractExecutor,
        operate: InteractExecutor,
    ) {
        require(allowedDistance in 0..10) { "Approach range must be between 0 and 10." }
        InteractionListeners.addMetadata(ids, type, options, InteractionMetadata(approach, allowedDistance, persistent, operate))
    }

    /**
     * Defines separate approach and operate handlers for item-on-world interactions.
     * Use -1 as the target id for player interactions. Item-on-item remains immediate.
     * The selected inventory or equipment item must remain available until execution.
     *
     * When a player uses the selected item on the scenery, they walk towards it.
     * At up to four tiles with line of sight, approach switches to operable reach.
     * Once the scenery is reachable, the player receives a message identifying the
     * item and scenery. If the selected item is no longer available, the interaction
     * is cancelled. This example does not consume the item or change the scenery;
     * those effects belong in operate, after the player reaches the target.
     *
     * ```kotlin
     * defineUseWith(SCENERY, itemId, *sceneryIds, allowedDistance = 4,
     *     approach = { player, _, _, _ ->
     *         apRange(player, -1)
     *         true
     *     },
     *     operate = { player, used, target, _ ->
     *         sendMessage(player, "You use item ${used.id} on scenery ${target.id}.")
     *         true
     *     }
     * )
     * ```
     *
     * The listener supplies itemId and sceneryIds from the current revision.
     *
     * Reference (OSRS): [Entity Interactions](https://osrs-docs.com/docs/mechanics/entity-interactions/).
     */
    fun defineUseWith(
        type: IntType,
        used: Int,
        vararg with: Int,
        persistent: Boolean = false,
        allowedDistance: Int = 10,
        approach: UseWithExecutor? = null,
        operate: UseWithExecutor,
    ) {
        require(type != IntType.ITEM) { "Item-on-item interactions do not require movement." }
        require(allowedDistance in 0..10) { "Approach range must be between 0 and 10." }
        require(with.isNotEmpty() && (type != IntType.PLAYER || with.all { it == -1 }))
        InteractionListeners.addMetadata(used, with, type, UseWithMetadata(approach, allowedDistance, persistent, operate))
    }

    data class InteractionMetadata(
        val handler: (player: Player, node: Node, state: Int) -> Boolean,
        val distance: Int,
        val persist: Boolean,
        val operate: InteractExecutor? = null,
    )

    data class UseWithMetadata(
        val handler: UseWithExecutor?,
        val distance: Int,
        val persist: Boolean,
        val operate: UseWithExecutor? = null,
    )

    fun defineListeners() {}
}
