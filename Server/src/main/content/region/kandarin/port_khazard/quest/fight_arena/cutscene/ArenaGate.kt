package content.region.kandarin.port_khazard.quest.fight_arena.cutscene

import core.api.animateScenery
import core.game.activity.Cutscene
import core.game.world.map.RegionManager

internal fun Cutscene.releaseNPC(id: Int) {
    val npc = getNPC(id) ?: return
    val start = npc.location
    val gateX = start.x - 1
    repeat(npc.size()) { offset ->
        RegionManager.getObject(start.z, gateX, start.y + offset, 43052)?.let {
            animateScenery(player, it, 11688)
        }
    }
    npc.walkingQueue.reset()
    npc.walkingQueue.addPath(start.x - npc.size(), start.y, true)
}
