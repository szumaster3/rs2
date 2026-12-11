package core.game.world.map.path.clip

/**
 * Defines an NPC movement and projectile collision rules.
 * These rules apply to validated movement steps, not forced or unclipped movement.
 *
 * Reference [osrs-docs.com](https://osrs-docs.com/docs/mechanics/entity-collision/).
 */
enum class NpcClipping(
    val blockPlayers: Boolean,
    val blockNpcs: Boolean,
    val blockLineOfSight: Boolean,
    val blockedByPlayers: Boolean,
    val blockedByNpcs: Boolean,
) {
    /**
     * Blocks players and NPCs, and respects their occupied tiles.
     */
    NORMAL(true, true, false, true, true),
    /**
     * Standard occupancy rules with additional projectile blocking.
     */
    FULL(true, true, true, true, true),
    /**
     * Blocks NPCs and respects NPC occupancy, but ignores player occupancy.
     */
    NPC_ONLY(false, true, false, false, true),
    /**
     * Respects NPC occupancy without blocking other entities.
     */
    FOLLOWER(false, false, false, false, true),
    /**
     * Ignores entity occupancy without changing map clipping.
     */
    NONE(false, false, false, false, false),
}
