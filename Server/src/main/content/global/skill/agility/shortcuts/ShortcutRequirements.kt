package content.global.skill.agility.shortcuts

import core.api.getStatLevel
import core.api.inEquipment
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import shared.consts.Items

/**
 * Checks sled and Agility restrictions before a shortcut starts.
 * @author Woah
 */
internal fun canUseShortcut(player: Player, level: Int): Boolean {
    if (inEquipment(player, Items.SLED_4084, 1)) {
        sendMessage(player, "You can't do that on a sled.")
        return false
    }
    return hasShortcutLevel(player, level, "negotiate this obstacle")
}

internal fun hasShortcutLevel(player: Player, level: Int, action: String = "do this"): Boolean {
    if (getStatLevel(player, Skills.AGILITY) >= level) return true
    sendMessage(player, "You need an Agility level of at least $level to $action.")
    return false
}
