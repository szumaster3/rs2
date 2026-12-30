package core.game.system.timer.impl

import core.api.*
import core.game.event.EventHook
import core.game.event.PrayerActivatedEvent
import core.game.event.PrayerDeactivatedEvent
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.system.config.NPCConfigParser
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.node.entity.player.link.prayer.CurseType
import core.game.node.entity.player.link.prayer.CurseEffects
import core.game.node.entity.skill.Skills
import core.game.system.timer.RSTimer
import shared.consts.Items

class SkillRestore :
    RSTimer(
        runInterval = 1,
        identifier = "skillrestore",
        isAuto = true,
        isSoft = true,
    ) {
    val ticksSinceLastRestore = IntArray(25)
    val restoreTicks = IntArray(25) { 100 }

    override fun run(entity: Entity): Boolean {
        val skills = entity.skills
        val dead = DeathTask.isDead(entity)
        if (dead) CurseEffects.clear(entity)
        if (entity is NPC) {
            restoreNpcSkills(entity)
            return true
        }

        for (i in 0 until 24) {
            if (i == Skills.PRAYER || i == Skills.SUMMONING) continue
            val restoreRate = if (i == Skills.HITPOINTS && entity is Player &&
                skills.lifepoints in 1 until skills.maximumLifepoints) {
                when {
                    entity.settings.isListeningToMusician -> 3
                    entity.settings.isResting -> 2
                    else -> 1
                }
            } else 1
            ticksSinceLastRestore[i] += restoreRate
            val boostedCombatStat = i == Skills.ATTACK || i == Skills.STRENGTH || i == Skills.DEFENCE || i == Skills.RANGE || i == Skills.MAGIC
            val interval = if (entity is Player && boostedCombatStat && entity.prayer.curses[CurseType.BERSERKER] &&
                getDynLevel(entity, i) > getStatLevel(entity, i)) {
                ((restoreTicks[i] + 1) * 1.15).toInt() - 1
            } else restoreTicks[i]
            if (ticksSinceLastRestore[i] > interval) {
                if (i == Skills.HITPOINTS && entity.skills.lifepoints < entity.skills.maximumLifepoints) {
                    skills.heal(getHealAmount(entity))
                } else {
                    val max = getStatLevel(entity, i)
                    val current = getDynLevel(entity, i)

                    if (current != max)
                        skills.updateLevel(i, if (current < max) 1 else -1, max)
                }
                ticksSinceLastRestore[i] -= interval + 1
            }
        }

        if (entity is Player && ticksSinceLastRestore[24]++ >= 50) {
            entity.settings.setSpecialEnergy(kotlin.math.min(100, entity.settings.specialEnergy + 10))
            ticksSinceLastRestore[24] = 0
        }

        return true
    }

    /**
     * Restores NPC stats without evaluating player-specific prayer and rest rules.
     */
    private fun restoreNpcSkills(npc: NPC) {
        val skills = npc.skills
        for (i in 0 until 24) {
            if (i == Skills.PRAYER || i == Skills.SUMMONING) continue
            if (i == Skills.HITPOINTS) {
                regenerateNpcHealth(npc)
                continue
            }
            val interval = restoreTicks[i]
            if (++ticksSinceLastRestore[i] > interval) {
                val max = getStatLevel(npc, i)
                val current = getDynLevel(npc, i)
                if (current != max) skills.updateLevel(i, if (current < max) 1 else -1, max)
                ticksSinceLastRestore[i] -= interval + 1
            }
        }
    }

    /**
     * Restores one pre-Constitution hitpoint outside combat at the NPC's configured rate.
     */
    private fun regenerateNpcHealth(npc: NPC) {
        val skills = npc.skills
        if (DeathTask.isDead(npc) || skills.lifepoints <= 0) return
        val rate = npc.definition.getConfiguration(NPCConfigParser.REGEN_RATE, NpcRegenerationClock.DEFAULT_RATE).coerceAtLeast(1)
        val slot = Skills.HITPOINTS
        val fullHealth = skills.lifepoints >= skills.maximumLifepoints
        if (fullHealth) {
            ticksSinceLastRestore[slot] = NpcRegenerationClock.advance(
                ticksSinceLastRestore[slot], rate, true, false,
            )
            return
        }
        val combat = npc.properties.combatPulse
        val tick = getWorldTicks()
        val inCombat = combat.isAttacking || combat.isInCombat ||
            NpcRegenerationClock.recentAttack(combat.lastReceivedAttack, tick) ||
            NpcRegenerationClock.recentAttack(combat.lastSentAttack, tick)
        val next = NpcRegenerationClock.advance(ticksSinceLastRestore[slot], rate, false, inCombat)
        if (next == NpcRegenerationClock.HEAL) {
            skills.heal(1)
            ticksSinceLastRestore[slot] = 0
        } else {
            ticksSinceLastRestore[slot] = next
        }
    }

    override fun onRegister(entity: Entity) {
        entity.hook(Event.PrayerActivated, PrayerActivatedHook)
        entity.hook(Event.PrayerDeactivated, PrayerDeactivatedHook)
        (entity as? Player)?.debug("Registered skill restoration timer.")
    }

    fun getHealAmount(entity: Entity): Int {
        if (entity !is Player) return 1

        val gloves = getItemFromEquipment(entity, EquipmentSlot.HANDS)
        if (gloves == null || gloves.id != Items.REGEN_BRACELET_11133)
            return 1
        else
            return 2
    }

    object PrayerActivatedHook : EventHook<PrayerActivatedEvent> {
        override fun process(
            entity: Entity,
            event: PrayerActivatedEvent,
        ) {
            val restore = getOrStartTimer<SkillRestore>(entity)

            when (event.type) {
                PrayerType.RAPID_HEAL -> {
                    restore.restoreTicks[Skills.HITPOINTS] = 50
                    restore.ticksSinceLastRestore[Skills.HITPOINTS] = 0
                }

                PrayerType.RAPID_RESTORE -> {
                    for (i in 0 until 24) {
                        if (i == Skills.HITPOINTS || i == Skills.PRAYER || i == Skills.SUMMONING) continue
                        restore.restoreTicks[i] = 50
                        restore.ticksSinceLastRestore[i] = 0
                    }
                }

                else -> {}
            }
        }
    }

    object PrayerDeactivatedHook : EventHook<PrayerDeactivatedEvent> {
        override fun process(
            entity: Entity,
            event: PrayerDeactivatedEvent,
        ) {
            val restore = getOrStartTimer<SkillRestore>(entity)

            when (event.type) {
                PrayerType.RAPID_HEAL -> {
                    restore.restoreTicks[Skills.HITPOINTS] = 100
                    restore.ticksSinceLastRestore[Skills.HITPOINTS] = 0
                }

                PrayerType.RAPID_RESTORE -> {
                    for (i in 0 until 24) {
                        if (i == Skills.HITPOINTS || i == Skills.PRAYER || i == Skills.SUMMONING) continue
                        restore.restoreTicks[i] = 100
                        restore.ticksSinceLastRestore[i] = 0
                    }
                }

                else -> {}
            }
        }
    }
}
