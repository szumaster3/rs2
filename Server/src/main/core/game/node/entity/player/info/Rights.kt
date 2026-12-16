package core.game.node.entity.player.info

import core.game.node.entity.player.Player

/**
 * Defines player ranks and their visible chat icons.
 * @author 'Vexia
 */
enum class Rights {
    REGULAR_PLAYER,
    PLAYER_MODERATOR,
    ADMINISTRATOR {
        override fun isVisible(player: Player?): Boolean =
            player!!.getAttribute("visible_rank", ADMINISTRATOR) === ADMINISTRATOR
    };

    fun toInteger(): Int = ordinal

    open fun isVisible(player: Player?): Boolean = true

    companion object {
        @JvmStatic
        fun getChatIcon(player: Player): Int {
            val rank = player.getAttribute("visible_rank", player.details.rights)
            return if (rank != null && rank !== REGULAR_PLAYER) rank.toInteger() else 0
        }

        @JvmStatic
        fun isHidden(player: Player): Boolean =
            player.getAttribute("visible_rank", player.details.rights) !== player.details.rights

        @JvmStatic
        fun forId(id: Int): Rights = values().getOrNull(id) ?: REGULAR_PLAYER
    }
}
