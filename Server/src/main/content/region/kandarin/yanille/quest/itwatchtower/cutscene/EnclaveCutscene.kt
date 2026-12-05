package content.region.kandarin.yanille.quest.itwatchtower.cutscene

import core.api.*
import core.game.activity.Cutscene
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Animations

class EnclaveCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setExit(Location.create(2588, 9410, 0))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        addNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178, 31,26, Direction.SOUTH)
        addNPC(NPCs.QIP_WATCHTOWER_OGRE_SHAMAN_04_NORMAL_5187, 31,25, Direction.SOUTH_WEST)
        loadRegion(10289)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                fadeToBlack()
                timedUpdate(6)
            }
            1 -> {
                fadeFromBlack()
                teleport(player, 28,2)
                timedUpdate(1)
            }
            2 -> {
                rotateCamera(31,30)
                moveCamera(31,18,500)
                timedUpdate(1)
            }

            3 -> dialogueUpdate(true, "Meanwhile, in the Shaman's enclave...")
            4 -> {
                playAudio(player, Sounds.WATCHTOWER_DRAGON_ATTACK_3266)
                visualize(getNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178)!!, Animation(Animations.DRAGON_FIREBREATH_ALL_ATTACK_81, Priority.HIGH), Graphics(shared.consts.Graphics.DRAGON_FIREBREATH_ATTACK_1, 64))
                impact(getNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178)!!, 30, ImpactHandler.HitsplatType.NORMAL)
                face(getNPC(NPCs.QIP_WATCHTOWER_OGRE_SHAMAN_04_NORMAL_5187)!!, getNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178)!!)
                timedUpdate(3)
            }
            5 -> {
                playAudio(player, Sounds.WATCHTOWER_SHAMAN_CRY_3268)
                sendChat(getNPC(NPCs.QIP_WATCHTOWER_OGRE_SHAMAN_04_NORMAL_5187)!!, "Hur, hut, hur. Stoopid dragon!")
                timedUpdate(1)
            }
            6 -> {
                playAudio(player, Sounds.WATCHTOWER_SPELL_CAST_3270)
                sendChat(getNPC(NPCs.QIP_WATCHTOWER_OGRE_SHAMAN_04_NORMAL_5187)!!, "Take dis!")
                animate(getNPC(NPCs.QIP_WATCHTOWER_OGRE_SHAMAN_04_NORMAL_5187)!!, CAST_SPELL_ANIMATION)
                timedUpdate(3)
            }
            7 -> {
                playAudio(player, Sounds.WATCHTOWER_SPELL_HIT_3271)
                impact(getNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178)!!, 75, ImpactHandler.HitsplatType.NORMAL)
                timedUpdate(1)
            }
            8 -> {
                animate(getNPC(NPCs.WATCHTOWER_CUTSCENE_BLUE_DRAGON_5178)!!, 92)
                timedUpdate(1)
            }
            9 -> end{}
        }
    }

    companion object {
        val CAST_SPELL_ANIMATION = 5357
    }
}
