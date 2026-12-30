package content.region.kandarin.port_khazard.quest.fight_arena.cutscene

import core.api.face
import core.api.location
import core.game.activity.Cutscene
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import shared.consts.NPCs

class KhazardPrisonCutscene(
    player: Player,
) : Cutscene(player) {
    override fun setup() {
        setExit(location(2600, 3142, 0))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        loadRegion(10289)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                addNPC(KHAZARD_GUARD, 48, 5, Direction.WEST)
                teleport(player, 46, 5)
                timedUpdate(1)
            }

            1 -> {
                moveCamera(43, 1, 540)
                rotateCamera(46, 5, 90)
                timedUpdate(1)
            }

            2 -> {
                move(player, 45, 5)
                timedUpdate(1)
            }

            3 -> {
                moveCamera(39, 1, 480, 6)
                rotateCamera(40, 5, 90, 8)
                move(player, 40, 5)
                move(getNPC(KHAZARD_GUARD)!!, 41, 5)
                timedUpdate(6)
            }

            4 -> {
                getObject(40, 5)?.let { DoorActionHandler.handleAutowalkDoor(player, it) }
                timedUpdate(5)
            }

            5 -> {
                move(player, 40, 6)
                move(getNPC(KHAZARD_GUARD)!!, 40, 5)
                timedUpdate(2)
            }

            6 -> {
                moveCamera(37, 3, 380)
                rotateCamera(40, 6, 100)
                face(getNPC(KHAZARD_GUARD)!!, player)
                dialogueUpdate(KHAZARD_GUARD, Chathead.FRIENDLY, "The General seems to have taken a liking to you. He'd normally kill imposters like you without a second thought.")
            }

            7 -> {
                resetCamera()
                end(fade = true)
            }
        }
    }

    companion object {
        private const val KHAZARD_GUARD = NPCs.ARENA_LEADGUARD_257
    }
}
