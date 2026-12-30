package content.region.kandarin.port_khazard.quest.fight_arena.cutscene

import content.region.kandarin.port_khazard.quest.fight_arena.FightArena
import content.region.kandarin.port_khazard.quest.fight_arena.npc.KhazardOgreNPC
import content.region.kandarin.port_khazard.quest.fight_arena.plugin.FightArenaPlugin
import core.api.*
import core.game.activity.Cutscene
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import shared.consts.Animations
import shared.consts.NPCs

class JeremyRescueCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setExit(location(2603, 3155, 0))
        setVarbit(player, FightArena.SERVILS, 0, true)
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
    }

    private fun clearSceneMorphs() {
        setVarbit(player, FightArena.GENERAL, 0, true)
        setVarbit(player, FightArena.JEREMY_SCENE, 0)
        setVarbit(player, FightArena.JUSTIN_SCENE, 0)
    }

    override fun onLogout(p: Player) {
        clearSceneMorphs()
        // The rescue is committed only when the ogre is released.
        if (getVarbit(p, FightArena.SERVILS) == 0) setExit(location(2617, 3167, 0))
        super.onLogout(p)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                moveCamera(60, 28, 460)
                rotateCamera(56, 31, 100)
                face(player, Jeremy, 1)
                playerDialogueUpdate(Chathead.NEUTRAL, "Jeremy look, I have the keys.")
            }

            1 -> {
                face(Jeremy, player, 1)
                dialogueUpdate(NPCs.JEREMY_SERVIL_TATTY_7531, Chathead.CHILD_NORMAL, "Wow! Please set me free, then we can find my dad. I overheard a guard talking. I think they're taken him to the arena.")
            }

            2 -> {
                resetFace(Jeremy)
                resetFace(player)
                playerDialogueUpdate(Chathead.NEUTRAL, "Ok, we'd better hurry.")
            }

            3 -> {
                move(Jeremy, 56, 31)
                face(player, location(2616, 3167, 0))
                animate(player, Animations.HUMAN_PICK_WALL_END_2098)
                timedUpdate(3)
            }

            4 -> {
                move(player, 57, 32)
                timedUpdate(2)
            }

            5 -> {
                getObject(57, 31, 0)?.let { DoorActionHandler.handleAutowalkDoor(Jeremy, it) }
                timedUpdate(3)
            }

            6 -> {
                rotateCamera(57, 26, 100, 8)
                face(player, Jeremy, 1)
                sendChat(Jeremy, "I'll run ahead.")
                move(Jeremy, 57, 20)
                timedUpdate(5)
            }

            7 -> {
                resetCamera()
                teleport(Jeremy, 56, 31)
                loadRegion(10289)
                setVarbit(player, FightArena.GENERAL, 1, true)
                setVarbit(player, FightArena.JEREMY_SCENE, 1)
                setVarbit(player, FightArena.JUSTIN_SCENE, 1)
                addNPC(JEREMY_RESCUE, 41, 17, Direction.NORTH)
                addNPC(GENERAL, 45, 19, Direction.NORTH)
                addNPC(OGRE, 47, 29, Direction.WEST)
                addNPC(JUSTIN, 41, 32, Direction.EAST)
                timedUpdate(1)
            }

            8 -> {
                teleport(player, 47, 15)
                timedUpdate(2)
            }

            9 -> {
                moveCamera(42, 21, 560)
                rotateCamera(46, 16, 90)
                getObject(46, 16)?.let { DoorActionHandler.handleAutowalkDoor(player, it, base.transform(45, 17, 0)) }
                timedUpdate(4)
            }

            10 -> {
                moveCamera(40, 22, 420, 6)
                rotateCamera(42, 18, 110, 8)
                timedUpdate(1)
            }

            11 -> {
                move(player, 43, 18)
                timedUpdate(1)
            }

            12 -> {
                move(player, 43, 19)
                timedUpdate(6)
            }

            13 -> {
                face(player, getNPC(JEREMY_RESCUE)!!, 1)
                playerDialogueUpdate(Chathead.HALF_ASKING, "Jeremy, where's your father?")
            }

            14 -> {
                move(getNPC(JUSTIN)!!, 42, 32)
                face(getNPC(JEREMY_RESCUE)!!, player, 1)
                dialogueUpdate(
                    NPCs.JEREMY_SERVIL_CUTSCENE_7532,
                    Chathead.CHILD_SAD,
                    "Quick help him! That beast will kill him. He's too old to fight.",
                )
            }

            15 -> {
                moveCamera(41, 25, 520)
                rotateCamera(46, 30, 120)
                registerHintIcon(player, getNPC(OGRE)!!)
                timedUpdate(1)
            }

            16 -> {
                releaseNPC(OGRE)
                timedUpdate(3)
            }

            17 -> {
                move(getNPC(OGRE)!!, 43, 30)
                timedUpdate(3)
            }

            18 -> {
                rotateCamera(44, 30, 120, 8)
                timedUpdate(1)
            }

            19 -> {
                moveCamera(40, 27, 370, 8)
                rotateCamera(43, 31, 120, 8)
                timedUpdate(1)
            }

            20 -> {
                val ogre = getNPC(OGRE)!!
                ogre.faceLocation(getNPC(JUSTIN)!!.location)
                ogre.animate(ogre.properties.attackAnimation)
                animate(getNPC(JUSTIN)!!, 404)
                timedUpdate(1)
            }

            21 -> {
                resetCamera()
                end {
                    clearHintIcon(player)
                    clearSceneMorphs()
                    setVarbit(player, FightArena.SERVILS, 1, true)
                    setVarbit(player, FightArena.OGRE_RELEASED, 1, true)
                    KhazardOgreNPC.spawnOgre(player)
                }
            }
        }
    }

    companion object {
        private const val GENERAL = NPCs.GENERAL_KHAZARD_7555
        private const val JEREMY_RESCUE = NPCs.JEREMY_SERVIL_266
        private const val JUSTIN = NPCs.JUSTIN_SERVIL_7537
        private const val OGRE = NPCs.ARENA_OGRE_270
        private val Jeremy = FightArenaPlugin.Jeremy
    }
}
