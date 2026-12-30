package content.global.activity.phoenix_lair

import core.api.resetAnimator
import core.api.setVarbit
import core.api.visualize
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import shared.consts.NPCs

class PhoenixSpawnCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        region = requireNotNull(PhoenixInstance.get(player)).east
        base = region.baseLocation
        setExit(base.transform(13, 20, 0))
        setVarbit(player, PhoenixActivity.PYRE_STATE, 1)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                teleport(player, 13, 20, 0)
                resetAnimator(player)
                timedUpdate(2)
            }
            1 -> {
                moveCamera(16, 21, 680)
                rotateCamera(16, 15, 20)
                timedUpdate(3)
            }
            2 -> {
                addNPC(PHOENIX, 14, 13, Direction.NORTH)
                visualize(getNPC(PHOENIX)!!, -1, 1982)
                moveCamera(12, 19, 460, 8)
                rotateCamera(16, 15, 200, 8)
                timedUpdate(6)
            }
            3 -> {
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
