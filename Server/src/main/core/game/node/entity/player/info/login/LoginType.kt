package core.game.node.entity.player.info.login

/**
 * @author 'Vexia
 */
enum class LoginType(type: Int) {
    NORMAL_LOGIN(16),
    RECONNECT_TYPE(18),
    ;

    var type: Int = 0
        private set

    init {
        this.type = type
    }

    companion object {
        private val types = values()

        @JvmStatic
        fun fromType(type: Int): LoginType? = types.find { it.type == type }
    }
}
