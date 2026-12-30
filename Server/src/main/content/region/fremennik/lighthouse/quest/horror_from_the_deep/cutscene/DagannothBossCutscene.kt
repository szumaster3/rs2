package content.region.fremennik.lighthouse.quest.horror_from_the_deep.cutscene

import content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc.DagannothSessionPulse
import content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc.DagannothSession
import core.api.clearHintIcon
import core.api.transformNpc
import core.api.registerHintIcon
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.game.world.map.Direction
import shared.consts.NPCs

class DagannothBossCutscene(
    player: Player,
) : Cutscene(player) {
    private val wasRunning = player.settings.isRunToggled

    override fun setup() {
        setExit(player.location.transform(0, 0, 0))
        if (wasRunning) {
            player.settings.toggleRun()
        }
        addNPC(JOSSIK, 22, 25, Direction.NORTH_WEST)
        addNPC(DAGANNOTH_NECK, 13, 34, Direction.EAST)
    }

    override fun runStage(stage: Int) {
        val monster = getNPC(DAGANNOTH_NECK)
        if (monster == null) {
            finishScene(false)
            return
        }
        when (stage) {
            0 -> {
                registerHintIcon(player, monster)
                moveCamera(22, 42, 400)
                rotateCamera(5, 30)
                timedUpdate(1)
            }

            1 -> {
                move(monster, 17, 38)
                transformNpc(monster, DAGANNOTH_BODY, 10)
                timedUpdate(1)
            }

            2 -> {
                transformNpc(monster, DAGANNOTH_LEGS, 10)
                timedUpdate(2)
            }

            3 -> {
                transformNpc(monster, DAGANNOTH_FULL, 10)
                timedUpdate(2)
            }

            4 -> finishScene(true)
        }
    }

    private fun finishScene(beginFight: Boolean) {
        end(fade = true) {
            resetCamera()
            clearHintIcon(player)
            if (wasRunning && !player.settings.isRunToggled) player.settings.toggleRun()
            if (beginFight) {
                DagannothSession.create(player, 60)?.let { GameWorld.Pulser.submit(DagannothSessionPulse(it)) }
            }
        }
    }

    companion object {
        private const val DAGANNOTH_NECK = NPCs.DAGANNOTH_MOTHER_1348
        private const val DAGANNOTH_BODY = NPCs.DAGANNOTH_MOTHER_1349
        private const val DAGANNOTH_LEGS = NPCs.DAGANNOTH_MOTHER_1350
        private const val DAGANNOTH_FULL = NPCs.DAGANNOTH_MOTHER_1351
        private const val JOSSIK = NPCs.JOSSIK_1335
    }
}
