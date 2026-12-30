package content.region.kandarin.piscatoris.quest.in_pyre_need.cutscene

import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.api.resetAnimator
import core.api.setVarbit
import core.api.visualize
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.NPCs
import shared.consts.Vars

class FuneralPyreCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setExit(Location.create(3533, 5204, 0))
        loadRegion(REGION)
        addNPC(PHOENIX, 14, 19, Direction.SOUTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                teleport(player, 13, 20, 0)
                resetAnimator(player)
                getNPC(PHOENIX)!!.faceLocation(base.transform(13, 16, 0))
                timedUpdate(2)
            }

            1 -> {
                rotateCamera(16, 23, 1)
                moveCamera(13, 16, 600, 1)
                setVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774, 3, true)
                visualize(getNPC(PHOENIX)!!, InPyreNeed.PHOENIX_BOSS_DEATH, 1978)
                timedUpdate(6)
            }

            2 -> {
                moveCamera(12, 18, 600, 1)
                rotateCamera(16, 13, 300, 1)
                timedUpdate(3)
            }
            3 -> {
                rotateCamera(14, 15, 300, 1)
                timedUpdate(1)
            }

            4 -> {
                getNPC(PHOENIX)!!.transform(NPCs.PHOENIX_QUESTPHOENIX_REBORN_8548)
                // Inside
                teleport(getNPC(PHOENIX)!!, 15, 14)
                visualize(getNPC(PHOENIX)!!, InPyreNeed.PHOENIX_BOSS_REBIRTH, 1983)

                // Outside
                InPyreNeed.WOUNDED_PHOENIX_ID.transform(NPCs.PHOENIX_QUESTPHOENIX_REBORN_8548)
                InPyreNeed.WOUNDED_PHOENIX_ID.teleporter.send(
                    Location.create(3535, 5198, 0), TeleportManager.TeleportType.INSTANT
                )
                setVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774, 4, true)
                timedUpdate(6)
            }

            5 -> {
                endWithoutFade {
                    resetCamera()
                    setVarbit(player, InPyreNeed.PROGRESS, 6, true)
                }
            }
        }
    }

    companion object {
        private const val PHOENIX = NPCs.PHOENIX_QUESTPHOENIX_8547
        private const val REGION = 14161 // PHOENIX_LAIR
    }
}
