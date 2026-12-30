package content.region.fremennik.lighthouse.quest.horror_from_the_deep.cutscene

import content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc.DagannothSession
import core.api.clearHintIcon
import core.api.transformNpc
import core.api.registerHintIcon
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import shared.consts.NPCs

class DagannothCutscene(
    player: Player,
) : Cutscene(player) {
    private val wasRunning = player.settings.isRunToggled

    override fun setup() {
        setExit(player.location.transform(0, 0, 0))
        if (wasRunning) {
            player.settings.toggleRun()
        }
        addNPC(JOSSIK, 22, 25, Direction.NORTH_WEST)
        addNPC(SMALL_DAGANNOTH, 15, 28, Direction.SOUTH_EAST)
    }

    override fun runStage(stage: Int) {
        val monster = getNPC(SMALL_DAGANNOTH)
        if (monster == null) {
            finishScene(false)
            return
        }
        when (stage) {
            0 -> {
                registerHintIcon(player, monster)
                moveCamera(25, 23, 500)
                rotateCamera(21, 26)
                timedUpdate(1)
            }

            1 -> {
                transformNpc(monster, LARGE_DAGANNOTH, 30)
                timedUpdate(1)
            }

            2 -> {
                move(monster, 19, 27)
                timedUpdate(3)
            }

            3 -> finishScene(true)
        }
    }

    private fun finishScene(beginFight: Boolean) {
        end(fade = true) {
            resetCamera()
            clearHintIcon(player)
            if (wasRunning && !player.settings.isRunToggled) player.settings.toggleRun()
            if (beginFight) {
                DagannothSession.create(player, 55)?.start()
            }
        }
    }

    companion object {
        private const val SMALL_DAGANNOTH = NPCs.DAGANNOTH_1338
        private const val LARGE_DAGANNOTH = NPCs.HORROR_DAGANNOTH_MEDIUM_DARKER_1342
        private const val JOSSIK = NPCs.JOSSIK_1335
    }
}
