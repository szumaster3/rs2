package content.region.kandarin.port_khazard.quest.fight_arena.cutscene

import content.region.kandarin.port_khazard.quest.fight_arena.npc.KhazardScorpionNPC
import core.api.animate
import core.api.location
import core.api.sendChat
import core.game.activity.Cutscene
import core.game.global.action.DoorActionHandler
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import shared.consts.NPCs

class ScorpionFightCutscene(
    player: Player,
) : Cutscene(player) {
    override fun setup() {
        setExit(location(2603, 3155, 0))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        addNPC(GUARD, 36, 5, Direction.EAST)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                moveCamera(37, 1, 480)
                rotateCamera(39, 5, 100)
                move(getNPC(GUARD)!!, 39, 5)
                sendChat(getNPC(GUARD)!!, "Right you, move it.")
                timedUpdate(4)
            }

            1 -> {
                move(player, 40, 6)
                timedUpdate(1)
            }

            2 -> {
                animate(getNPC(GUARD)!!, 805)
                timedUpdate(2)
            }

            3 -> {
                getObject(40, 5)?.let { DoorActionHandler.handleAutowalkDoor(player, it) }
                timedUpdate(4)
            }

            4 -> {
                moveCamera(43, 2, 550, 8)
                rotateCamera(43, 5, 90, 8)
                move(player, 42, 5)
                timedUpdate(2)
            }

            5 -> {
                move(player, 43, 6)
                move(getNPC(GUARD)!!, 43, 6)
                timedUpdate(2)
            }

            6 -> {
                moveCamera(43, 11, 660)
                rotateCamera(47, 8, 90)
                move(player, 47, 15)
                timedUpdate(1)
            }

            7 -> {
                move(getNPC(GUARD)!!, 43, 6)
                timedUpdate(2)
            }

            8 -> {
                move(getNPC(GUARD)!!, 48, 7)
                timedUpdate(4)
            }

            9 -> {
                moveCamera(43, 16, 580, 5)
                rotateCamera(47, 14, 90, 6)
                move(getNPC(GUARD)!!, 48, 14)
                timedUpdate(12)
            }

            10 -> {
                sendChat(getNPC(GUARD)!!, "Get out! there.")
                timedUpdate(1)
            }

            11 -> {
                getObject(46, 16)?.let { DoorActionHandler.handleAutowalkDoor(player, it, base.transform(45, 17, 0)) }
                timedUpdate(4)
            }

            12 -> {
                move(getNPC(GUARD)!!, 47, 15)
                moveCamera(40, 21, 490)
                rotateCamera(44, 18, 100)
                timedUpdate(2)
            }

            13 -> {
                move(getNPC(GUARD)!!, 48, 14)
                move(player, 43, 19)
                timedUpdate(3)
            }

            14 -> {
                dialogueUpdate(true, "From above you hear a voice..... 'Ladies and gentlemen! Let today's first fight between the outsider and everyone's favourite scorpion commence.'")
            }

            15 -> {
                resetCamera()
                loadRegion(10289)
                addNPC(SCORPION, 47, 22, Direction.WEST)
                teleport(player, 43, 19)
                timedUpdate(1)
            }
            16 -> {
                moveCamera(41, 20, 450)
                rotateCamera(46, 23, 100)
                timedUpdate(2)
            }

            17 -> {
                releaseNPC(SCORPION)
                timedUpdate(4)
            }

            18 -> {
                move(getNPC(SCORPION)!!, 44, 23)
                moveCamera(40, 21, 520, 6)
                rotateCamera(45, 23, 110, 8)
                timedUpdate(2)
            }

            19 -> {
                resetCamera()
                end {
                    player.unlock()
                    KhazardScorpionNPC.spawnScorpion(player)
                }
            }
        }
    }

    companion object {
        private const val GUARD = NPCs.ARENA_LEADGUARD_257
        private const val SCORPION = NPCs.ARENA_SCORPION_271
    }
}
