package content.global.skill.agility.shortcuts.listeners.jumping

import content.global.skill.agility.shortcuts.forceMoveShortcut
import core.api.anyInEquipment
import core.api.getDynLevel
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * Handles the broken pier and slayer chasm jumps.
 */
class GapJumpListener : InteractionListener {
    override fun defineListeners() {
        on(Scenery.BROKEN_PIER_41531, IntType.SCENERY, "step") { player, _ ->
            if (!anyInEquipment(player, Items.FREMENNIK_SEA_BOOTS_2_14572, Items.FREMENNIK_SEA_BOOTS_3_14573)) {
                sendMessage(player, "You need to claim the reward for the medium Fremennik diary to use this shortcut.")
                return@on true
            }
            forceMoveShortcut(
                player,
                player.location,
                player.location.transform(Direction.EAST, 4),
                Animation(Animations.ATFREM_PLAYER_PIER_JUMP_11010)
            )
            return@on true
        }

        on(Scenery.CHASM_44339, IntType.SCENERY, "jump-across") { player, _ ->
            if (getDynLevel(player, Skills.AGILITY) < REQUIRED_AGILITY_LEVEL) {
                sendMessage(player, "You need an Agility level of at least $REQUIRED_AGILITY_LEVEL to negotiate this obstacle.")
                return@on true
            }
            val direction = if (player.location.x >= 2775) Direction.WEST else Direction.EAST
            forceMoveShortcut(
                player,
                player.location,
                player.location.transform(direction, 6),
                Animation(Animations.HUMAN_JUMP_HURDLE_1603),
                direction
            )
            return@on true
        }
    }

    private companion object {
        const val REQUIRED_AGILITY_LEVEL = 81
    }
}
