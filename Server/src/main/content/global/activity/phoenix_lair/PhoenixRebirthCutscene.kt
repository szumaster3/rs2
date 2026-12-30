package content.global.activity.phoenix_lair

import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.api.animate
import core.api.setVarbit
import core.api.visualize
import core.game.activity.Cutscene
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import shared.consts.Animations

class PhoenixRebirthCutscene(player: Player, private val wounded: NPC) : Cutscene(player) {
    private val instance = requireNotNull(PhoenixInstance.get(player))

    override fun setup() {
        region = instance.east
        base = region.baseLocation
        setExit(base.transform(13, 20, 0))
    }

    override fun runStage(stage: Int) {
        if (PhoenixInstance.get(player) !== instance) return
        when (stage) {
            0 -> {
                teleport(player, 13, 20)
                // Face the camera's position during ignition before the flames appear.
                wounded.faceLocation(base.transform(17, 16, 0))
                moveCamera(19, 17, 510)
                rotateCamera(15, 20, 95)
                timedUpdate(2)
            }
            1 -> {
                player.faceLocation(wounded.centerLocation)
                animate(player, Animations.HUMAN_CREATEFIRE_733)
                timedUpdate(3)
            }
            2 -> {
                setVarbit(player, PhoenixActivity.PYRE_STATE, 3)
                visualize(wounded, InPyreNeed.PHOENIX_BOSS_DEATH, 1978)
                moveCamera(17, 16, 600, 8)
                timedUpdate(7)
            }
            3 -> {
                wounded.clear()
                setVarbit(player, PhoenixActivity.PYRE_STATE, 4)
                moveCamera(12, 19, 570, 6)
                rotateCamera(16, 15, 30, 6)
                timedUpdate(6)
            }
            4 -> {
                visualize(PhoenixActivity.showReborn(player), InPyreNeed.PHOENIX_BOSS_REBIRTH, 1983)
                timedUpdate(6)
            }
            5 -> endWithoutFade {
                resetCamera()
                if (PhoenixInstance.get(player) === instance) PhoenixActivity.finishRebirth(player)
            }
        }
    }

    override fun onLogout(p: Player) {
        setExit(InPyreNeed.CAVE_EXIT_LOCATION)
        super.onLogout(p)
    }
}
