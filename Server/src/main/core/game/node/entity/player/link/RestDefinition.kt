package core.game.node.entity.player.link

import shared.consts.Animations

/**
 * Start animation, base animation set and end animation for each resting pose.
 */
internal enum class RestDefinition(@JvmField val begin: Int, @JvmField val bas: Int, @JvmField val end: Int) {
    STRAIGHT(Animations.REST_PLAYER_SIT_STRAIGHT_BEGIN_2716, 1551, Animations.REST_PLAYER_SIT_STRAIGHT_END_2921),
    RELAXED(Animations.REST_PLAYER_SIT_RELAXED_BEGIN_5713, 1549, Animations.REST_PLAYER_SIT_RELAXED_END_5748),
    ALTERNATE(Animations.REST_PLAYER_SIT_RELAXED_BEGIN_ALT_11786, 1550, Animations.REST_PLAYER_SIT_RELAXED_END_ALT_11788)
}
