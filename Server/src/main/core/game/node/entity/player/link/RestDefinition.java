package core.game.node.entity.player.link;

import shared.consts.Animations;

/**
 * Represents the animations and base animation set for each player rest option.
 */
enum RestDefinition {
    STRAIGHT(
            Animations.REST_PLAYER_SIT_STRAIGHT_BEGIN_2716,
            1551,
            Animations.REST_PLAYER_SIT_STRAIGHT_END_2921
    ),
    RELAXED(
            Animations.REST_PLAYER_SIT_RELAXED_BEGIN_5713,
            1549,
            Animations.REST_PLAYER_SIT_RELAXED_END_5748
    ),
    ALTERNATE(
            Animations.REST_PLAYER_SIT_RELAXED_BEGIN_ALT_11786,
            1550,
            Animations.REST_PLAYER_SIT_RELAXED_END_ALT_11788
    );

    /**
     * Animation played when the player starts resting.
     */
    final int begin;

    /**
     * Base animation set used while the player is resting.
     */
    final int bas;

    /**
     * Animation played when the player stops resting.
     */
    final int end;

    /**
     * Creates a rest option with its animation IDs and base animation set.
     *
     * @param begin animation played when resting begins
     * @param bas base animation set used while resting
     * @param end animation played when resting ends
     */
    RestDefinition(int begin, int bas, int end) {
        this.begin = begin;
        this.bas = bas;
        this.end = end;
    }
}