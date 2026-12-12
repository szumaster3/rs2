package content.minigame.barrows

import content.global.skill.magic.spells.ModernSpells
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.*
import core.game.node.entity.combat.equipment.ArmourSet
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.combat.spell.SpellType
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.NPCs
import shared.consts.Graphics as Gfx
import kotlin.math.floor

/**
 * Combat effects of the six Barrows brothers.
 * @author Kris (reference wight scripts, 29 September 2018)
 */
internal object BarrowsCombat {
    private val curses = intArrayOf(ModernSpells.CONFUSE, ModernSpells.WEAKEN, ModernSpells.CURSE)

    private fun maxHit(id: Int): Int = when (id) {
        NPCs.BARROWS_AHRIM_2025  -> 20 // 17 December 2009
        NPCs.BARROWS_DHAROK_2026 -> 64 // 12 December 2009
        NPCs.BARROWS_GUTHAN_2027 -> 24 // 28 October 2009
        NPCs.BARROWS_KARIL_2028  -> 21 // 3 December 2009
        NPCs.BARROWS_TORAG_2029  -> 23 // 18 December 2009
        NPCs.BARROWS_VERAC_2030  -> 24 // 24 November 2009
        else -> Int.MAX_VALUE
    }

    val magic = object : MagicSwingHandler() {
        override fun getArmourSet(e: Entity?): ArmourSet? = null

        override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
            if (entity == null || victim == null || state == null) return -1
            val id = if (RandomFunction.roll(7)) curses.random() else ModernSpells.FIRE_WAVE
            val spell = SpellBook.MODERN.getSpell(id) as? CombatSpell ?: return -1
            state.style = CombatStyle.MAGIC
            state.spell = spell
            val accurate = isAccurateImpact(entity, victim, CombatStyle.MAGIC, 1.3, 1.0)
            if (id == ModernSpells.FIRE_WAVE) {
                state.maximumHit = maxHit(entity.id)
                state.estimatedHit = if (accurate) RandomFunction.randomInclusive(0, state.maximumHit).coerceAtMost(victim.skills.lifepoints) else -1
            } else {
                // A successful curse is a non-damaging hit; apply the drain on landing.
                state.estimatedHit = if (accurate && !victim.hasProtectionPrayer(CombatStyle.MAGIC)) -2 else -1
            }
            return 2 + floor(entity.location.getDistance(victim.location) * 0.5).toInt()
        }

        override fun adjustBattleState(entity: Entity, victim: Entity, state: BattleState) {
            if (state.spell?.type == SpellType.WAVE) super.adjustBattleState(entity, victim, state)
        }

        override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
            if (entity == null || victim == null || state == null) return
            val spell = state.spell ?: return
            if (spell.type != SpellType.WAVE) {
                if (state.estimatedHit == -2 && !victim.hasProtectionPrayer(CombatStyle.MAGIC)) {
                    state.estimatedHit = 0
                    spell.fireEffect(entity, victim, state)
                }
                return
            }
            if (state.estimatedHit < 0) return
            val hit = victim.impactHandler.handleImpact(entity, state.estimatedHit, CombatStyle.MAGIC, state)
            if (victim is Player && (hit?.amount ?: 0) > 0 &&
                !victim.hasProtectionPrayer(CombatStyle.MAGIC) && RandomFunction.roll(4)) {
                victim.skills.updateLevel(Skills.STRENGTH, -5, 0)
                victim.graphics(Graphics(Gfx.BARROWS_AHRIM_BLIGHTED_AURA_400, 96))
                sendMessage(victim, "You feel weakened.")
            }
        }
    }

    val ranged = object : RangeSwingHandler() {
        override fun getArmourSet(e: Entity?): ArmourSet? = null
        override fun calculateHit(entity: Entity?, victim: Entity?, modifier: Double): Int =
            maxHit(NPCs.BARROWS_KARIL_2028)
        override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
            if (entity == null || victim == null || state == null || state.estimatedHit < 0) return
            val hit = victim.impactHandler.handleImpact(entity, state.estimatedHit, CombatStyle.RANGE, state)
            if (victim is Player && (hit?.amount ?: 0) > 0 && RandomFunction.roll(4)) {
                val agility = victim.skills.getLevel(Skills.AGILITY)
                victim.skills.updateLevel(Skills.AGILITY, -(agility / 5), 0)
                victim.graphics(Graphics(Gfx.BARROWS_KARIL_TAINTED_SHOT_401, 96))
            }
        }
    }

    val melee = object : MeleeSwingHandler() {
        override fun getArmourSet(e: Entity?): ArmourSet? {
            if (e is NPC && (e.id == NPCs.BARROWS_GUTHAN_2027 || e.id == NPCs.BARROWS_TORAG_2029)) return null
            return super.getArmourSet(e)
        }

        override fun calculateHit(entity: Entity?, victim: Entity?, modifier: Double): Int {
            if (entity !is NPC) return super.calculateHit(entity, victim, modifier)
            val hit = if (entity.id == NPCs.BARROWS_DHAROK_2026) {
                val maximum = entity.skills.maximumLifepoints.coerceAtLeast(1)
                val remaining = entity.skills.lifepoints.coerceIn(0, maximum)
                val multiplier = 1.0 + ((maximum - remaining) / 100.0) * (maximum / 100.0)
                (29 * modifier * multiplier).toInt()
            } else {
                super.calculateHit(entity, victim, modifier)
            }
            return hit.coerceAtMost(maxHit(entity.id))
        }

        override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
            if (entity !is NPC || victim == null || state == null) return
            when (entity.id) {
                NPCs.BARROWS_GUTHAN_2027, NPCs.BARROWS_TORAG_2029 -> {
                    val hit = if (state.estimatedHit >= 0) {
                        victim.impactHandler.handleImpact(entity, state.estimatedHit, CombatStyle.MELEE, state)
                    } else null
                    val damage = hit?.amount ?: 0
                    if (damage <= 0 || !RandomFunction.roll(4)) return

                    if (entity.id == NPCs.BARROWS_GUTHAN_2027) {
                        entity.graphics(Graphics(Gfx.BARROWS_GUTHAN_INFESTATION_398))
                        healGuthan(entity, damage)
                    } else {
                        if (victim is Player) victim.settings.updateRunEnergy(victim.settings.runEnergy * 0.2)
                        victim.graphics(Graphics(Gfx.BARROWS_TORAG_CORRUPTION_399))
                    }
                }
                else -> super.impact(entity, victim, state)
            }
        }
    }

    private fun healGuthan(npc: NPC, damage: Int) {
        val owner = BarrowsNPCHandler.owner(npc) ?: return
        GameWorld.Pulser.submit(object : Pulse(1) {
            override fun pulse(): Boolean {
                if (npc.getAttribute("barrow:dying", false) || DeathTask.isDead(npc) || npc.skills.lifepoints <= 0) {
                    return true
                }
                if (npc.isActive && owner.isActive) npc.skills.heal(damage)
                return true
            }
        })
    }
}
