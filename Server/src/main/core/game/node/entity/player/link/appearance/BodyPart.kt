package core.game.node.entity.player.link.appearance

import com.google.gson.JsonObject

/**
 * Stores the look and color of one appearance slot.
 * @author 'Vexia
 */
class BodyPart @JvmOverloads constructor(look: Int = 0, color: Int = 0) {
    var look: Int = look
        private set

    var color: Int = color
        private set

    fun parse(part: JsonObject) {
        changeLook(part.get("look").asInt)
        changeColor(part.get("color").asInt)
    }

    fun changeLook(look: Int) {
        this.look = look
    }

    fun changeColor(color: Int) {
        this.color = color
    }
}
