package content.global.random.event.pillory

import content.data.GameAttributes
import core.api.getAttribute
import core.api.openInterface
import core.api.sendMessage
import core.api.sendPlainDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.tools.DARK_RED
import shared.consts.Scenery

/**
 * Represents the Pillory random event interface.
 * @author szu
 */
class PilloryInterface : InterfaceListener, InteractionListener {

    override fun defineInterfaceListeners() {
        onOpen(PilloryUtils.INTERFACE) { player, component ->
            if (getAttribute(player, GameAttributes.RE_PILLORY_TARGET, false)) {
                component.afterOpen = { PilloryUtils.randomPillory(player) }
            }
            return@onOpen true
        }

        onNative(PilloryUtils.INTERFACE) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1 || buttonID !in 8..10 ||
                !getAttribute(player, GameAttributes.RE_PILLORY_TARGET, false)
            ) return@onNative false

            PilloryUtils.selectedKey(player, buttonID - 7)
            return@onNative true
        }
    }

    override fun defineListeners() {
        on(Scenery.CAGE_777, IntType.SCENERY, "unlock") { player, _ ->
            if (player.location in PilloryUtils.LOCATIONS &&
                getAttribute(player, GameAttributes.RE_PILLORY_TARGET, false)
            ) {
                openInterface(player, PilloryUtils.INTERFACE)
                sendPlainDialogue(
                    player,
                    true,
                    "",
                    "Pick the$DARK_RED swinging key</col> that matches the",
                    "hole in the$DARK_RED spinning lock</col>.",
                )
            } else {
                sendMessage(player, "You can't unlock the pillory, you'll let all the prisoners out!")
            }
            return@on true
        }
    }
}
