package content.region.kandarin.piscatoris.quest.in_pyre_need.cutscene

import core.game.activity.Cutscene
import content.global.activity.phoenix_lair.PhoenixActivity
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import content.global.activity.phoenix_lair.PhoenixInstance
import shared.consts.NPCs

class LostCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        region = requireNotNull(PhoenixInstance.get(player)).east
        base = region.baseLocation
        setExit(base.transform(46, 40, 0))
        addNPC(LARGE_EGG, 47, 46, Direction.SOUTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> playerDialogueUpdate(Chathead.THINKING, "Ack! This isn't the way out. I'm lost! Hmm... what's that?")
            1 -> {
                teleport(getNPC(LARGE_EGG)!!, 47,46)
                teleport(player, 46, 40)
                timedUpdate(4)
            }
            2 -> {
                rotateCamera(47,46)
                moveCamera(47,40, 300,5)
                timedUpdate(12)
            }
            3 -> endWithoutFade { PhoenixActivity.showEgg(player) }
        }
    }

    override fun onLogout(p: Player) {
        setExit(InPyreNeed.CAVE_EXIT_LOCATION)
        super.onLogout(p)
    }

    companion object {
        private const val LARGE_EGG = NPCs.PHOENIX_UNHATCHED_EGGLING_8552
    }
}
