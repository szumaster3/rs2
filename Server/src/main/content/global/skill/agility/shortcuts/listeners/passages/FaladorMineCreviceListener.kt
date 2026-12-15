package content.global.skill.agility.shortcuts.listeners.passages

import content.global.skill.agility.shortcuts.animCycles
import content.global.skill.agility.shortcuts.finishShortcut
import content.global.skill.agility.shortcuts.forceMoveHidden
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery as GameScenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import shared.consts.Animations
import shared.consts.Scenery
import shared.consts.Sounds

/**
 * Handles the mine crevice shortcut in the Dwarven Mine.
 */
class FaladorMineCreviceListener : InteractionListener {

    private val westExit = Location.create(3028, 9806, 0)
    private val eastExit = Location.create(3035, 9806, 0)

    override fun defineListeners() {
        on(Scenery.CREVICE_30868, IntType.SCENERY, "squeeze-through") { player, node ->
            if (getStatLevel(player, Skills.AGILITY) < REQUIRED_AGILITY_LEVEL) {
                sendMessage(player, "You need an Agility level of at least $REQUIRED_AGILITY_LEVEL to do this.")
                return@on true
            }

            val scenery = node.asScenery()
            val destination = if (player.location == eastExit) westExit else eastExit

            val enter = Animation(Animations.AGILITY_SHORTCUT_CRACK_ENTER_2594)
            val leave = Animation(Animations.AGILITY_SHORTCUT_CRACK_LEAVE_2595)
            val direction = Direction.getLogicalDirection(player.location, destination)
            val entryCycles = animCycles(enter)

            playAudio(player, Sounds.SQUEEZE_THROUGH_ROCKS_1310)
            mergeCrevice(player, scenery, 0, MOVE_END_CYCLES)

            forceMoveHidden(player, player.location, enter, entryCycles, direction) {
                forceMoveHidden(
                    player,
                    destination,
                    Animation(Animations.AGILTY_SHORTCUT_TUNNEL_WALK_2590),
                    (MOVE_END_CYCLES - entryCycles).coerceAtLeast(1),
                    direction
                ) {
                    finishShortcut(player, leave)
                    sendMessage(player, "You climb your way through the narrow crevice.")
                }
            }
            return@on true
        }
    }

    /**
     * Merges the crevice with the player in software rendering mode.
     */
    private fun mergeCrevice(player: Player, scenery: GameScenery, start: Int, end: Int) {
        PacketRepository.send(Encoders578.LOC_MERGE, PacketContext.LocMerge(player, scenery.location, scenery.id, scenery.type, scenery.rotation, -(player.index + 1), start, end, -1, 1, -1, 1))
    }

    private companion object {
        const val REQUIRED_AGILITY_LEVEL = 42
        const val MOVE_END_CYCLES = 240
    }
}
