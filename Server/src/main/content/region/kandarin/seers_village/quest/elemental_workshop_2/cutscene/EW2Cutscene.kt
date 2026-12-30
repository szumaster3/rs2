package content.region.kandarin.seers_village.quest.elemental_workshop_2.cutscene

import content.data.Quests
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.toInstance
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_EXTRACTOR_GUN
import core.api.*
import core.game.activity.Cutscene
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.Sounds

/**
 * The extractor hat cutscene in EW2.
 */
class EW2Cutscene(player: Player, good: Boolean) : Cutscene(player) {
    override fun setup() {
        setExit(toInstance(player, Location(1961, 5150, 0)))
    }

    override fun onLogout(p: Player) {
        setExit(Location(2719, 9892, 0))
        p.location = exitLocation
        resetCamera()
        endWithoutFade()
    }

    val successfulExtract = good

    override fun runStage(stage: Int) {
        when(stage) {
            0 -> {
                teleport(player, 41, 30)
                moveCamera(37, 25, 350)
                rotateCamera(42, 29)
                timedUpdate(0)
            }

            1 -> {
                face(player, player.location.transform(1, 0, 0))
                timedUpdate(0)
            }

            2 -> {
                teleport(player, 42, 30)
                if (successfulExtract) {
                    visualize(player, Animations.ELEM2_EXTRACTOR_CHAIR_WHOLE_ANIM_4884, Graphics.ELEM2_EXTRACTOR_HAT_LEVER_PULL_ONTO_HEAD_807)
                    playAudio(player, Sounds.EW2_EXTRACTOR_OPERATION_3166)
                    val gun = getScenery(base.transform(42, 28, 0))
                    if (gun != null) animateScenery(gun, Animations.ELEM_EXTRACTOR_GUN_4897)
                    timedUpdate(Animation(Animations.ELEM2_EXTRACTOR_CHAIR_WHOLE_ANIM_4884).duration)
                } else {
                    visualize(player, Animations.ELEM2_EXTRACTOR_CHAIR_PLAYER_ELECTROCUTION_4885, Graphics.ELEM2_EXTRACTOR_CHAIR_SKELETON_ELECTROCUTION_808)
                    playAudio(player, Sounds.EW2_EXTRACTOR_ZAP_3173)
                    timedUpdate(Animation(Animations.ELEM2_EXTRACTOR_CHAIR_PLAYER_ELECTROCUTION_4885).duration)
                }
            }

            3 -> {
                teleport(player, 41, 30)
                if (successfulExtract) {
                    setVarbit(player, EW2_EXTRACTOR_GUN, 2, true)

                    player.skills.setLevel(Skills.MAGIC, (getDynLevel(player, Skills.MAGIC) - 20).coerceAtLeast(0))
                    sendMessage(player, "You feel magically weakened.")

                    if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 9) {
                        setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 10)
                    }
                } else {
                    impact(player, 4)
                    sendMessage(player, "The extractor hat shocks you!")
                }
                timedUpdate(1)
            }

            4 -> {
                resetCamera()
                endWithoutFade()
            }
        }
    }
}