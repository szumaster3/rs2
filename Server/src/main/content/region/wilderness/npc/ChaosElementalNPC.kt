package content.region.wilderness.npc

import core.api.getPathableRandomLocalCoordinate
import core.api.playAudio
import core.api.playGlobalAudio
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.MultiSwingHandler
import core.game.node.entity.combat.equipment.SwitchAttack
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Sounds
import java.util.WeakHashMap

/**
 * Represents the Chaos Elemental NPC
 * [Sources](https://runescape.wiki/w/Chaos_Elemental?oldid=2010878) (10 December 2009)
 * @author Vexia
 */
@Initializable
class ChaosElementalNPC @JvmOverloads constructor(id: Int = -1, location: Location? = null) :
    AbstractNPC(id, location) {
    private val COMBAT_HANDLER: MultiSwingHandler = ChaosCombatHandler()

    override fun tick() {
        super.tick()
        if (!isActive) {
            properties.combatPulse.stop()
        }
    }

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = COMBAT_HANDLER

    override fun sendImpact(state: BattleState) {
        if (state.estimatedHit > 28) {
            state.estimatedHit = 28
        }
        super.sendImpact(state)
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = ChaosElementalNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.CHAOSELEMENTAL_3200)

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
    }

    /**
     * @author Vexia
     */
    class ChaosCombatHandler : MultiSwingHandler(*ATTACKS) {
        private val pendingAttacks = WeakHashMap<BattleState, SwitchAttack>()

        override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
            val delay = super.swing(entity, victim, state)
            if (state != null) {
                pendingAttacks[state] = current
                state.maximumHit = state.maximumHit.coerceAtMost(28)
            }
            return delay
        }

        override fun visualizeImpact(entity: Entity?, victim: Entity?, state: BattleState?) {
            val battleState = state ?: return
            val attack = pendingAttacks[battleState] ?: return
            victim?.let { it.visualize(it.properties.defenceAnimation, attack.endGraphic) }
        }

        override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
            val battleState = state ?: return
            val attack = pendingAttacks.remove(battleState) ?: return
            val previousAttack = current
            current = attack
            try {
                super.impact(entity, victim, battleState)
            } finally {
                current = previousAttack
            }
            if (victim is Player) {
                val player = victim.asPlayer() ?: return
                if (attack.projectile!!.projectileId == shared.consts.Graphics.SIGHERO_LINZA_FAI_FURNACE_2_557) {
                    playGlobalAudio(location = player.location, id = Sounds.CHAOS_ELEMENTAL_DISCORD_IMPACT_350)
                } else if (attack.projectile.projectileId == 554) {
                    playAudio(player, Sounds.CHAOS_ELEMENTAL_CONFUSION_IMPACT_346)
                    val loc = getPathableRandomLocalCoordinate(player, 10, entity!!.location, 3)
                    if (loc != player.location) player.teleport(loc)
                } else if (attack.projectile.projectileId == shared.consts.Graphics.SIGHERO_LINZA_FAI_FURNACE_1_551) {
                    playGlobalAudio(location = player.location, id = Sounds.CHAOS_ELEMENTAL_MADNESS_IMPACT_353)
                    if (player.inventory.freeSlots() < 1 || player.equipment.itemCount() < 1) {
                        return
                    }
                    val e = player.equipment.toArray().filterNotNull()
                        .filter { player.inventory.hasSpaceFor(it) }.randomOrNull() ?: return
                    player.lock(1)
                    val slot = e.index
                    if (player.equipment.get(slot) !== e) return
                    if (player.equipment.remove(e, slot, true)) {
                        if (!player.inventory.add(e)) {
                            player.equipment.replace(e, slot)
                        }
                    }
                }
            }
        }

        companion object {
            private val PROJECTILE_ANIM = Animation(Animations.GLO3_GULRANA_SPYING_3148)
            private val PRIMARY_PROJECTILE: Projectile = Projectile.create(null as Entity?, null, shared.consts.Graphics.SIGHERO_LINZA_FAI_FURNACE_2_557, 60, 55, 41, 46, 20, 255)
            private val ATTACKS = arrayOf(
                SwitchAttack(CombatStyle.MELEE.swingHandler, PROJECTILE_ANIM, Graphics(shared.consts.Graphics.SIGHERO_RAPTOR_WEAPON_TO_READY_3_556), Graphics(558), PRIMARY_PROJECTILE).setMaximumHit(29),
                SwitchAttack(CombatStyle.RANGE.swingHandler, PROJECTILE_ANIM, Graphics(shared.consts.Graphics.SIGHERO_RAPTOR_WEAPON_TO_READY_3_556), Graphics(558), PRIMARY_PROJECTILE).setMaximumHit(29),
                SwitchAttack(CombatStyle.MAGIC.swingHandler, PROJECTILE_ANIM, Graphics(shared.consts.Graphics.SIGHERO_RAPTOR_WEAPON_TO_READY_3_556), Graphics(558), PRIMARY_PROJECTILE).setMaximumHit(29),
                object : SwitchAttack(CombatStyle.MAGIC.swingHandler, PROJECTILE_ANIM, Graphics(shared.consts.Graphics.SIGHERO_RAPTOR_WEAPON_TO_READY_2_553), null, Projectile.create(null as Entity?, null, shared.consts.Graphics.SIGHERO_LINZA_HAMMERING_DORGESH_554, 60, 55, 41, 46, 20, 255)) {
                    override fun canSelect(entity: Entity?, victim: Entity?, state: BattleState?): Boolean = true
                }.setMaximumHit(0),
                object : SwitchAttack(CombatStyle.MAGIC.swingHandler, PROJECTILE_ANIM, Graphics(shared.consts.Graphics.SIGHERO_RAPTOR_WEAPON_TO_READY_1_550), null, Projectile.create(null as Entity?, null, shared.consts.Graphics.SIGHERO_LINZA_FAI_FURNACE_1_551, 60, 55, 41, 46, 20, 255),) {
                    override fun canSelect(entity: Entity?, victim: Entity?, state: BattleState?): Boolean = true
                }.setMaximumHit(0),)
        }
    }
}
