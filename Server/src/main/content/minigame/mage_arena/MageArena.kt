package content.minigame.mage_arena

import content.minigame.mage_arena.npc.KolodionNPC
import content.minigame.mage_arena.npc.KolodionSession
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneBuilder
import core.game.world.map.zone.ZoneRestriction
import core.plugin.Initializable
import core.plugin.Plugin

/**
 * Handles the Mage Arena zone.
 * @author Vexia
 */
@Initializable
class MageArena : MapZone("mage arena", true, ZoneRestriction.RANDOM_EVENTS), Plugin<Any> {

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        ZoneBuilder.configure(this)
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any? {
        return null
    }

    override fun leave(e: Entity, logout: Boolean): Boolean {
        if (e is Player) {
            val session = KolodionSession.getSession(e)
            if (session != null) {
                if (logout) {
                    e.location = KolodionSession.RETURN_TILE
                    session.close()
                } else {
                    Pulser.submit(object : Pulse(1, e) {
                        override fun pulse(): Boolean {
                            if (!e.zoneMonitor.isInZone(name)) session.close()
                            return true
                        }
                    })
                }
            }
        }
        return super.leave(e, logout)
    }

    override fun continueAttack(e: Entity, target: Node, style: CombatStyle, message: Boolean): Boolean {
        if (e is Player && style != CombatStyle.MAGIC) return false
        if (target is Player) {
            val session = KolodionSession.getSession(target)
            if (session != null && (e !is KolodionNPC || e.session !== session)) return false
        }
        return super.continueAttack(e, target, style, message)
    }

    fun getSession(player: Player?): KolodionSession? = player?.let { KolodionSession.getSession(it) }

    override fun configure() {
        register(ZoneBorders(3093, 3914, 3115, 3952))
        register(ZoneBorders(3084, 3923, 3086, 3942))
        register(ZoneBorders(3118, 3924, 3126, 3941))
        register(ZoneBorders(3082, 3921, 3096, 3942))

        var x = 3089
        var y = 3914
        var x2 = 3089
        var y2 = 3949
        for (i in 0..6) {
            register(ZoneBorders(x - i, y + i, x2 - i, y2 - i))
        }

        register(ZoneBorders(3119, 3942, 3123, 3945))
        register(ZoneBorders(3115, 3944, 3119, 3949))
        register(ZoneBorders(3119, 3942, 3119, 3952))
        register(ZoneBorders(3120, 3940, 3125, 3945))
        register(ZoneBorders(3114, 3944, 3120, 3949))
        register(ZoneBorders(3114, 3942, 3117, 3952))

        x = 3118
        y = 3914
        x2 = 3118
        y2 = 3950
        for (i in 0..6) {
            register(ZoneBorders(x + i, y + i, x2 + i, y2 - i))
        }

        register(ZoneBorders(3107, 3931, 3118, 3947))
        register(ZoneBorders(3108, 3919, 3123, 3932))
        register(ZoneBorders(3108, 3921, 3123, 3932))
        register(ZoneBorders(3104, 3933, 3117, 3948))
        register(ZoneBorders(3106, 3920, 3117, 3937))
        register(ZoneBorders(3115, 3928, 3120, 3942))
    }
}