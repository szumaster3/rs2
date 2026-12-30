package content.region.misthalin.lumbridge.quest.restless_ghost.npc

import content.global.skill.magic.spells.ModernSpells
import core.api.getAttribute
import core.api.getWorldTicks
import core.api.setAttribute
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.MagicSwingHandler
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.node.entity.skill.Skills
import shared.consts.NPCs

/**
 * Handles the skeleton warlock summoned when searching for the ghost's skull.
 */
class SkeletonWarlockNPC : NPCBehavior(NPCs.SKULL_SKELETON_459) {
    override fun onCreation(self: NPC) {
        self.isRespawn = false
        self.isWalks = false
        self.isAggressive = true
        self.setDefaultBehavior()
        self.combatRange = 16
        self.skills.setStaticLevel(Skills.HITPOINTS, HITPOINTS)
        self.skills.setLevel(Skills.HITPOINTS, HITPOINTS)
        self.properties.attackSpeed = ATTACK_SPEED
        self.properties.combatPulse.style = CombatStyle.MAGIC
        self.properties.autocastSpell = SpellBook.MODERN.getSpell(ModernSpells.AIR_STRIKE) as CombatSpell?
        setAttribute(self, DESPAWN_AT, getWorldTicks() + DESPAWN_DELAY)
    }

    override fun tick(self: NPC): Boolean {
        if (!DeathTask.isDead(self) && getWorldTicks() >= getAttribute(self, DESPAWN_AT, Int.MAX_VALUE)) {
            self.clear()
            return false
        }
        return true
    }

    override fun getSwingHandlerOverride(self: NPC, original: CombatSwingHandler): CombatSwingHandler = magicHandler

    companion object {
        private const val HITPOINTS = 18
        private const val MAX_HIT = 2
        private const val ATTACK_SPEED = 4
        private const val DESPAWN_DELAY = 100
        private const val DESPAWN_AT = "restless-ghost:warlock-despawn"

        private val magicHandler = object : MagicSwingHandler() {
            override fun calculateHit(entity: Entity?, victim: Entity?, modifier: Double): Int = MAX_HIT + 1

            override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
                val delay = super.swing(entity, victim, state)
                // The standard magic handler rolls an exclusive upper bound.
                state?.targets?.forEach { target ->
                    if (target.maximumHit > MAX_HIT) target.maximumHit = MAX_HIT
                }
                return delay
            }
        }
    }
}
