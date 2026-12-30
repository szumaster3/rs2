package content.region.asgarnia.burthorpe.warriors_guild.plugin

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import core.game.world.map.RegionManager.getObject
import core.game.world.map.RegionManager.getRegionChunk
import core.game.world.update.flag.chunk.AnimateObjectUpdateFlag
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Components
import shared.consts.Animations

/**
 * @author Emperor (original DummyRoom)
 */
@Initializable
class DummyRoomPlugin : OptionHandler() {
    /**
     * @author Emperor
     */
    private enum class Dummy(val scenery: Scenery, val attackStyle: Int, val bonusType: Int) {
        STAB(Scenery(shared.consts.Scenery.DUMMY_15629, 2857, 3549, 0, 10, 2), -1, WeaponInterface.BONUS_STAB),
        SLASH(Scenery(shared.consts.Scenery.DUMMY_15625, 2858, 3554, 0), -1, WeaponInterface.BONUS_SLASH),
        CRUSH(Scenery(shared.consts.Scenery.DUMMY_15628, 2859, 3549, 0, 10, 2), -1, WeaponInterface.BONUS_CRUSH),
        CONTROLLED(Scenery(shared.consts.Scenery.DUMMY_15627, 2855, 3552, 0, 10, 3), WeaponInterface.STYLE_CONTROLLED, -1),
        DEFENCE(Scenery(shared.consts.Scenery.DUMMY_15630, 2855, 3550, 0, 10, 3), WeaponInterface.STYLE_DEFENSIVE, -1),
        AGGRESSIVE(
            Scenery(shared.consts.Scenery.DUMMY_15626, 2860, 3553, 0, 10, 1),
            WeaponInterface.STYLE_AGGRESSIVE,
            -1,
        ),
        ACCURATE(Scenery(shared.consts.Scenery.DUMMY_15624, 2856, 3554, 0), WeaponInterface.STYLE_ACCURATE, -1),
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.forId(shared.consts.Scenery.INFORMATION_SCROLL_15656).handlers["option:view"] = this
        for (dummy in dummies) {
            SceneryDefinition.forId(dummy.scenery.id).handlers["option:hit"] = this
        }
        Pulser.submit(
            object : Pulse(10) {
                var controlled: Scenery? = null

                override fun pulse(): Boolean {
                    val current = dummy
                    if (current == null) {
                        delay = 10
                        val chosen = RandomFunction.getRandomElement(dummies)
                        val base = getObject(chosen.scenery.location) ?: return false
                        if (!SceneryBuilder.replace(base, chosen.scenery, 11)) return false
                        timeStamp = ticks
                        dummy = chosen
                        if (chosen == Dummy.CONTROLLED) {
                            val tile = Location.create(2860, 3551, 0)
                            val mirror = Scenery(chosen.scenery.id, tile, 10, 1)
                            val other = getObject(tile)
                            if (other != null && SceneryBuilder.replace(other, mirror, 11)) controlled = mirror
                        }
                        return false
                    }
                    delay = 4
                    lower(current.scenery)
                    controlled?.let { lower(it) }
                    dummy = null
                    controlled = null
                    return false
                }

                private fun lower(scenery: Scenery) {
                    val animation = Animation.create(Animations.WARGUILD_DUMMY_SPRING_DOWN_4164)
                    animation.setObject(scenery)
                    getRegionChunk(scenery.location).flag(AnimateObjectUpdateFlag(animation))
                }
            },
        )
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery
        if (scenery.id == shared.consts.Scenery.INFORMATION_SCROLL_15656) {
            openInterface(player, Components.WARGUILD_DUMMY_412)
            return true
        }
        val current = dummy ?: return true
        if (scenery.isActive && scenery.id == current.scenery.id) {
            if (timeStamp == player.getAttribute("dummy_ts", -1)) {
                sendMessage(player, "You have already hit a dummy this turn.")
                return true
            }
            val style = player.properties.attackStyle ?: return true
            val matches = if (current.attackStyle >= 0) style.style == current.attackStyle
                else style.bonusType == current.bonusType
            if (!matches) {
                lock(player, 5)
                visualize(player, player.properties.attackAnimation, Graphics(shared.consts.Graphics.STUNNED_1_80, 96))
                sendMessage(player, "You whack the dummy with the wrong attack style.")
            } else {
                player.getSkills().addExperience(Skills.ATTACK, 15.0, true)
                animate(player, player.properties.attackAnimation)
                sendMessage(player, "You whack the dummy successfully!")
                setAttribute(player, "dummy_ts", timeStamp)
                player.getSavedData().activityData.updateWarriorTokens(2)
            }
            return true
        }
        return false
    }

    companion object {
        private val dummies = Dummy.values()
        private var dummy: Dummy? = null
        private var timeStamp = 0
    }
}
