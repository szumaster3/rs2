package content.region.kandarin.port_khazard.quest.fight_arena.cutscene

import content.region.kandarin.port_khazard.quest.fight_arena.FightArena
import content.region.kandarin.port_khazard.quest.fight_arena.npc.BouncerNPC
import core.api.location
import core.api.setVarbit
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import shared.consts.NPCs

class BouncerFightCutscene(
    player: Player,
) : Cutscene(player) {
    override fun setup() {
        setExit(location(2603, 3155, 0))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        loadRegion(10289)
        addNPC(BOUNCER, 47, 26, Direction.WEST)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                teleport(player, 43, 19)
                timedUpdate(1)
            }

            1 -> {
                moveCamera(41, 29, 400)
                rotateCamera(46, 26, 120)
                timedUpdate(2)
            }

            2 -> {
                releaseNPC(BOUNCER)
                timedUpdate(3)
            }

            3 -> {
                move(getNPC(BOUNCER)!!, 44, 25)
                moveCamera(40, 26, 460, 6)
                rotateCamera(44, 24, 110, 8)
                timedUpdate(2)
            }

            4 -> {
                move(getNPC(BOUNCER)!!, 44, 24)
                timedUpdate(3)
            }

            5 -> {
                resetCamera()
                end {
                    setVarbit(player, FightArena.BOUNCER_RELEASED, 1, true)
                    BouncerNPC.spawnBouncer(player)
                }
            }
        }
    }

    companion object {
        private const val BOUNCER = NPCs.ARENA_BOUNCER_269
    }
}
