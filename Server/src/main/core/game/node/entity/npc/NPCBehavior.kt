package core.game.node.entity.npc

import core.api.ContentInterface
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.path.WorldClipMaskSupplier
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.Pathfinder

/**
 * Defines NPC behavior, allowing custom interactions, combat,
 * movement and lifecycle handling.
 *
 * @property ids The NPC ids this behavior applies to.
 */
open class NPCBehavior(vararg val ids: Int = intArrayOf()) : ContentInterface {

    companion object {

        /**
         * Maps NPC ids to their registered behaviors.
         */
        private val idMap = HashMap<Int, NPCBehavior>()

        /**
         * The fallback behavior for NPCs without a registered behavior.
         */
        private val defaultBehavior = NPCBehavior()

        /**
         * Gets the behavior registered for the specified NPC id.
         *
         * @param id The NPC id.
         * @return The registered behavior or the default behavior.
         */
        @JvmStatic
        fun forId(id: Int): NPCBehavior = idMap[id] ?: defaultBehavior

        /**
         * Registers a behavior for the specified NPC ids.
         *
         * @param ids The NPC ids.
         * @param behavior The behavior to register.
         */
        fun register(ids: IntArray, behavior: NPCBehavior) {
            ids.forEach { idMap[it] = behavior }
        }
    }

    /**
     * Supplies standard world collision flags for NPC pathfinding.
     */
    object StandardClipMaskSupplier : ClipMaskSupplier by WorldClipMaskSupplier {

        /**
         * Reads a column of world collision flags into the destination array.
         *
         * @param z The plane.
         * @param x The world x-coordinate.
         * @param y The starting world y-coordinate.
         * @param length The number of tiles to read.
         * @param dest The destination array.
         * @param offset The starting index in the destination array.
         */
        override fun readColumn(
            z: Int,
            x: Int,
            y: Int,
            length: Int,
            dest: IntArray,
            offset: Int,
        ) = WorldClipMaskSupplier.readColumn(z, x, y, length, dest, offset)
    }

    /**
     * Enables blocking of movement by players and NPCs through this NPC's footprint.
     *
     * Individual movement rules can override [blockPlayers] and [blockNpcs].
     * Call [NPC.refreshCollision] after changing collision options on an active NPC.
     */
    open val fullBlock: Boolean = false

    /**
     * Prevents players from entering the occupied tiles when this NPC is visible to them.
     */
    open val blockPlayers: Boolean get() = fullBlock

    /**
     * Prevents other NPCs from entering the occupied tiles.
     */
    open val blockNpcs: Boolean get() = fullBlock

    /**
     * Prevents projectiles from crossing the occupied tiles.
     * Defaults to [fullBlock]; NPCs with movement-only blocking can override it independently.
     */
    open val blockLineOfSight: Boolean get() = fullBlock

    /**
     * Processes the NPC's custom behavior during a game tick.
     *
     * @param self The NPC being processed.
     * @return Whether standard NPC tick processing should continue.
     */
    open fun tick(self: NPC) = true

    /**
     * Handles incoming damage before it is applied to the NPC.
     *
     * @param self The NPC receiving damage.
     * @param attacker The attacking entity.
     * @param state The current battle state.
     */
    open fun beforeDamageReceived(
        self: NPC,
        attacker: Entity,
        state: BattleState,
    ) {}

    /**
     * Handles incoming damage after it has been applied to the NPC.
     *
     * @param self The NPC receiving damage.
     * @param attacker The attacking entity.
     * @param state The current battle state.
     */
    open fun afterDamageReceived(
        self: NPC,
        attacker: Entity,
        state: BattleState,
    ) {}

    /**
     * Handles the NPC's attack before it is finalized.
     *
     * @param self The attacking NPC.
     * @param victim The targeted entity.
     * @param state The current battle state.
     */
    open fun beforeAttackFinalized(
        self: NPC,
        victim: Entity,
        state: BattleState,
    ) {}

    /**
     * Handles the removal of the NPC from the world.
     *
     * @param self The NPC being removed.
     */
    open fun onRemoval(self: NPC) {}

    /**
     * Handles the creation of the NPC.
     *
     * @param self The NPC being created.
     */
    open fun onCreation(self: NPC) {}

    /**
     * Handles the respawn of the NPC.
     *
     * @param self The respawning NPC.
     */
    open fun onRespawn(self: NPC) {}

    /**
     * Handles the beginning of the NPC's death sequence.
     *
     * @param self The dying NPC.
     * @param killer The entity responsible for the death.
     */
    open fun onDeathStarted(self: NPC, killer: Entity) {}

    /**
     * Handles the completion of the NPC's death sequence.
     *
     * @param self The NPC that died.
     * @param killer The entity responsible for the death.
     */
    open fun onDeathFinished(self: NPC, killer: Entity) {}

    /**
     * Handles the items generated by the NPC's drop table.
     *
     * @param self The NPC whose drop table was rolled.
     * @param killer The entity responsible for the death.
     * @param drops The mutable list of generated drops.
     */
    open fun onDropTableRolled(
        self: NPC,
        killer: Entity,
        drops: ArrayList<Item>,
    ) {}

    /**
     * Determines whether the specified entity may attack this NPC.
     *
     * By default, players cannot attack NPCs without an attack action.
     *
     * @param self The targeted NPC.
     * @param attacker The attacking entity.
     * @param style The combat style being used.
     * @param shouldSendMessage Whether a rejection message may be sent.
     * @return Whether the attack is permitted.
     */
    open fun canBeAttackedBy(
        self: NPC,
        attacker: Entity,
        style: CombatStyle,
        shouldSendMessage: Boolean,
    ): Boolean {
        return !(attacker is Player && !self.definition.hasAction("attack"))
    }

    /**
     * Determines whether the NPC may ignore multiway combat restrictions.
     *
     * @param self The NPC.
     * @param victim The targeted entity.
     * @return Whether multiway combat restrictions should be ignored.
     */
    open fun shouldIgnoreMultiRestrictions(
        self: NPC,
        victim: Entity,
    ) = false

    /**
     * Gets the combat swing handler to use for this NPC.
     *
     * @param self The NPC.
     * @param original The original combat swing handler.
     * @return The combat swing handler to use.
     */
    open fun getSwingHandlerOverride(
        self: NPC,
        original: CombatSwingHandler,
    ) = original

    /**
     * Gets an optional pathfinder override for this NPC.
     *
     * @param self The NPC.
     * @return The custom pathfinder, or null to use the default pathfinder.
     */
    open fun getPathfinderOverride(self: NPC): Pathfinder? = null

    /**
     * Gets the collision mask supplier used by this NPC for pathfinding.
     *
     * @param self The NPC.
     * @return The collision mask supplier.
     */
    open fun getClippingSupplier(self: NPC): ClipMaskSupplier? = StandardClipMaskSupplier

    /**
     * Gets the experience multiplier applied when attacking this NPC.
     *
     * @param self The targeted NPC.
     * @param attacker The attacking entity.
     * @return The experience multiplier, defaulting to 1.0.
     */
    open fun getXpMultiplier(self: NPC, attacker: Entity) = 1.0
}