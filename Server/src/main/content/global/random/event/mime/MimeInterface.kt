package content.global.random.event.mime

import content.data.GameAttributes
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.emote.Emotes
import shared.consts.Components

/**
 * Represents the Mime interface.
 * @author szu
 */
class MimeInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.MACRO_MIME_EMOTES_188) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val expected = getAttribute(player, GameAttributes.RE_MIME_INDEX, -1)
            if (expected !in 2..9) return@onNative false

            val emote = when (buttonID) {
                2 -> Emotes.THINK
                3 -> Emotes.CRY
                4 -> Emotes.LAUGH
                5 -> Emotes.DANCE
                6 -> Emotes.CLIMB_ROPE
                7 -> Emotes.LEAN_ON_AIR
                8 -> Emotes.GLASS_BOX
                9 -> Emotes.GLASS_WALL
                else -> return@onNative false
            }

            removeAttribute(player, GameAttributes.RE_MIME_INDEX)
            animate(player, emote.animation)
            val correct = buttonID == expected
            if (correct) player.incrementAttribute(GameAttributes.RE_MIME_CORRECT)

            runTask(player, 6) {
                if (correct) {
                    sendUnclosablePlainDialogue(player, true, "", "Correct!")
                    animate(player, Emotes.CHEER.animation)
                } else {
                    sendUnclosablePlainDialogue(player, true, "", "Wrong!")
                    animate(player, Emotes.CRY.animation)
                }

                removeAttribute(player, GameAttributes.RE_MIME_EMOTE)
                MimeUtils.getContinue(player)
            }

            return@onNative true
        }
    }
}
