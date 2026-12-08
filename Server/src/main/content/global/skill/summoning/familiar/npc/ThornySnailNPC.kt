package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import kotlin.math.floor
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 * @author Vexia
 */
@Initializable
class ThornySnailNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_SNAIL_6806) :
    BurdenBeast(owner, id, 1600, Items.THORNY_SNAIL_POUCH_12019, 3, 3) {
    override fun construct(owner: Player, id: Int): Familiar {
        return ThornySnailNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        visualizeSpecialMove()
        visualize(Animation(Animations.LORE_SNAIL_SLIME_ATTACK_8148, Priority.HIGH), Graphics.create(Gfx.MUCUS_GLOBULE_SUMMON_1385))
        Projectile.magic(this, target, 1386, 40, 36, 51, 10).send()
        val ticks = 2 + floor(getLocation().getDistance(target.location) * 0.5).toInt()
        properties.combatPulse.setNextAttack(4)
        faceTemporary(target, 2)
        val origin = Location.create(location)
        Pulser.submit(object : Pulse(ticks, this, target) {
            override fun pulse(): Boolean {
                if (!canResolveSpecialTarget(target, origin, CombatStyle.MAGIC)) return true
                val state = BattleState(this@ThornySnailNPC, target)
                var hit = 0
                if (CombatStyle.MAGIC.swingHandler.isAccurateImpact(this@ThornySnailNPC, target)) {
                    hit = RandomFunction.randomize(8)
                }
                state.estimatedHit = hit
                target.impactHandler.handleImpact(owner, hit, CombatStyle.MAGIC, state)
                target.graphics(Graphics(Gfx.MUCUS_GLOBULE_IMPACT_1387))
                return true
            }
        })
        return true
    }

    override fun isPoisonImmune(): Boolean {
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_SNAIL_6806, NPCs.LORE_SNAIL_COMBAT_6807)
    }
}
