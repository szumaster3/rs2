package content.global.activity.phoenix

import core.api.resetAnimator
import core.api.visualize
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import content.region.kandarin.piscatoris.quest.phoenix.InPyreNeed
import shared.consts.NPCs

class PhoenixSpawnCutscene (player: Player) : Cutscene(player) {

    override fun setup() {
        region = requireNotNull(PhoenixInstance.get(player)).east
        base = region.baseLocation
        setExit(base.transform(13, 20, 0))
        addNPC(PHOENIX, 14, 13, Direction.NORTH)
    }

    override fun runStage(stage: Int)
    {
        when (stage)
        {
            0 -> {
                teleport(player, 13, 20, 0)
                resetAnimator(player)
                timedUpdate(2)
            }
            1 -> {
                rotateCamera(16, 13)
                visualize(getNPC(PHOENIX)!!, -1, 1982)
                timedUpdate(6)
            }

            2 -> {
                endWithoutFade {
                    resetCamera()
                    PhoenixActivity.spawn(player)
                }
            }
        }
    }

    override fun onLogout(p: Player) {
        setExit(InPyreNeed.CAVE_EXIT_LOCATION)
        super.onLogout(p)
    }

    companion object {
        private const val PHOENIX = NPCs.PHOENIX_BOSSPHOENIX_8549
    }
}
