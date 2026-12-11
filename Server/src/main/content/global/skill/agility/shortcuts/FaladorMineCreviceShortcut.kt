package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import content.global.skill.agility.animCycles
import content.global.skill.agility.finishShortcut
import content.global.skill.agility.forceMoveHidden
import core.api.playAudio
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Sounds

/**
 * Handles the mine crevice shortcut in dwarven mine.
 */
@Initializable
class FaladorMineCreviceShortcut : AgilityShortcut(intArrayOf(30868), 42, 0.0, "squeeze-through") {

    private val westExit = Location.create(3028, 9806, 0)
    private val eastExit = Location.create(3035, 9806, 0)

    /**
     * Draws the crevice together with the player (LOC_MERGE).
     * The client only applies this without hardware acceleration.
     */
    private fun mergeCrevice(player: Player, scenery: Scenery, start: Int, end: Int) {
        PacketRepository.send(
            Encoders578.LOC_MERGE,
            PacketContext.LocMerge(
                player,
                scenery.location,
                scenery.id,
                scenery.type,
                scenery.rotation,
                -(player.index + 1),    // negative = player, positive = NPC
                start,
                end,
                -1, 1,          // x bounds, tiles relative to the crevice
                -1, 1,          // y bounds
            ),
        )
    }

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val destination = if (player.location == eastExit) westExit else eastExit

        val enter = Animation(Animations.AGILITY_SHORTCUT_CRACK_ENTER_2594)
        val leave = Animation(Animations.AGILITY_SHORTCUT_CRACK_LEAVE_2595)
        playAudio(player, Sounds.SQUEEZE_THROUGH_ROCKS_1310)
        val direction = Direction.getLogicalDirection(player.location, destination)
        val entryCycles = animCycles(enter)
        mergeCrevice(player, scenery, 0, MOVE_END_CYCLES)
        forceMoveHidden(player, player.location, enter, entryCycles, direction) {
            forceMoveHidden(player, destination, Animation(Animations.AGILTY_SHORTCUT_TUNNEL_WALK_2590),
                (MOVE_END_CYCLES - entryCycles).coerceAtLeast(1), direction) {
                finishShortcut(player, leave)
                sendMessage(player, "You climb your way through the narrow crevice.")
            }
        }
    }

    private companion object {
        const val MOVE_END_CYCLES = 240
    }
}
