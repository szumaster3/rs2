package core.game.dialogue

/**
 * Dialogue topic with animation, text, next stage, and optional player skip.
 *
 * @param T Type of the next stage.
 * @property chathead Facial animation.
 * @property text Dialogue text.
 * @property toStage Next dialogue stage.
 * @property skipPlayer Whether to skip the player (default false).
 * @author Ceikry
 */
open class Topic<T>
@JvmOverloads
constructor(
    val chathead: Chathead,
    val text: String,
    val toStage: T,
    val skipPlayer: Boolean = false,
) {
    /**
     * Defaults [chathead] to [Chathead.ASKING].
     */
    @JvmOverloads
    constructor(text: String, toStage: T, skipPlayer: Boolean = false) : this(
        Chathead.ASKING, text, toStage, skipPlayer
    )
}

/**
 * Conditional dialogue topic shown based on [showCondition].
 *
 * @param T Type of the next stage.
 * @property chathead Facial animation.
 * @property text Dialogue text.
 * @property toStage Next dialogue stage.
 * @property showCondition Condition to show this topic.
 * @property skipPlayer Whether to skip the player (default false).
 */
class IfTopic<T>
@JvmOverloads
constructor(
    chathead: Chathead,
    text: String,
    toStage: T,
    val showCondition: Boolean,
    skipPlayer: Boolean = false,
) : Topic<T>(chathead, text, toStage, skipPlayer) {
    /**
     * Defaults [chathead] to [Chathead.ASKING].
     */
    @JvmOverloads
    constructor(text: String, toStage: T, showCondition: Boolean, skipPlayer: Boolean = false) : this(
        Chathead.ASKING, text, toStage, showCondition, skipPlayer
    )
}
