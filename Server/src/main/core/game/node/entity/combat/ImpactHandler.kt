package core.game.node.entity.combat

import content.data.EnchantedJewellery
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.pets.Pet
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import shared.consts.NPCs
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.CurseEffects
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.zone.ZoneType
import core.game.world.repository.Repository
import shared.consts.Items
import java.util.LinkedList
import java.util.Queue
import kotlin.math.ceil

/**
 * Handles combat damage, hitsplats and damage attribution.
 *
 * @author Emperor
 */
class ImpactHandler(private val entity: Entity) {
    var disabledTicks = 0
        set(value) { field = GameWorld.ticks + value }

    val npcImpactLog: MutableMap<Entity?, Int> = HashMap()
    val playerImpactLog: MutableMap<Int, Int> = HashMap()
    val impactQueue: Queue<Impact> = LinkedList()
    val isHitUpdate: Boolean get() = impactQueue.peek() != null

    /**
     * Applies direct damage without a combat style or curse proc.
     */
    fun manualHit(source: Entity?, hit: Int, type: HitsplatType?): Impact? =
        handleImpact(source, hit.coerceAtMost(entity.skills.lifepoints), null, null, type)

    /**
     * Schedules direct damage after the specified number of ticks.
     */
    fun manualHit(source: Entity?, hit: Int, type: HitsplatType?, ticks: Int): Impact? {
        if (ticks > 0) {
            GameWorld.Pulser.submit(object : Pulse(ticks, entity) {
                override fun pulse(): Boolean {
                    manualHit(source, hit, type)
                    return true
                }
            })
            return null
        }
        return manualHit(source, hit, type)
    }

    /**
     * Queues a hitsplat without changing the entity's health.
     */
    fun visualHit(source: Entity?, hit: Int, type: HitsplatType?): Impact {
        val mark = if (type == null || type == HitsplatType.NORMAL) {
            if (hit == 0) HitsplatType.MISS else HitsplatType.NORMAL
        } else type
        return Impact(source, hit, null, mark).also { impactQueue.add(it) }
    }

    /**
     * Applies a resolved combat hit and processes effects using actual damage dealt.
     */
    @JvmOverloads
    @Suppress("UNUSED_PARAMETER")
    fun handleImpact(
        source: Entity?,
        hit: Int,
        style: CombatStyle?,
        state: BattleState? = null,
        type: HitsplatType? = null,
        secondary: Boolean = false,
    ): Impact? {
        if (DeathTask.isDead(entity)) {
            entity.properties.combatPulse.setVictim(null)
            entity.properties.combatPulse.stop()
            return null
        }
        val familiar = source is Familiar
        val owner = if (source is Familiar) source.owner else source
        if (disabledTicks > GameWorld.ticks) return null
        if (entity is Player && !entity.getAttribute("tutorial:complete", false)) {
            return Impact(owner, 0, style, HitsplatType.MISS).also { impactQueue.add(it) }
        }
        val damage = hit - entity.skills.hit(hit)
        val mark = if (type == null || type == HitsplatType.NORMAL) {
            if (damage == 0) HitsplatType.MISS else HitsplatType.NORMAL
        } else type
        if (damage == 0 && mark == HitsplatType.POISON) return null
        if (damage > 0) {
            if (owner is Player) {
                val uid = owner.details.uid
                playerImpactLog[uid] = (playerImpactLog[uid] ?: 0) + damage
            } else {
                npcImpactLog[owner] = (npcImpactLog[owner] ?: 0) + damage
            }
        }
        if (style != null && style.swingHandler != null && owner is Player) {
            if (familiar && owner.familiarManager.hasFamiliar() && owner.familiarManager.familiar !is Pet) {
                owner.setAttribute("fam-exp", true)
            }
            owner.removeAttribute("fam-exp")
        }
        var dead = false
        if (entity.skills.lifepoints < 1) {
            entity.properties.combatPulse.stop()
            entity.face(owner)
            val killer = getMostDamageEntity(owner)
            if (entity is NPC && entity.id == NPCs.NEWBIEGIANTRAT_950) {
                entity.setAttribute("tutorial:killing-style", if (!familiar && killer === owner && owner is Player) style?.name ?: "" else "")
            }
            CurseEffects.clear(entity)
            entity.startDeath(killer, if (!familiar && killer === owner) state else null)
            dead = true
        } else if (entity.skills.lifepoints < entity.skills.maximumLifepoints * 0.1) {
            if (entity is Player && entity.prayer[PrayerType.REDEMPTION]) entity.prayer.startRedemption()
        }
        if (entity is Player && entity.getAttribute("godMode", false)) entity.skills.heal(10000)
        val impact = Impact(owner, damage, style, mark)
        impactQueue.add(impact)
        if (entity is Player && !dead && entity.zoneMonitor.type != ZoneType.SAFE.id && entity.equipment.contains(Items.RING_OF_LIFE_2570, 1)) {
            val percentage = (entity.skills.getStaticLevel(Skills.HITPOINTS) * 0.10).toInt()
            if (entity.skills.lifepoints <= percentage) {
                val ring = entity.equipment.get(EquipmentContainer.SLOT_RING)
                if (ring != null && ring.id == Items.RING_OF_LIFE_2570 && EnchantedJewellery.RING_OF_LIFE.attemptTeleport(entity, ring, 0, true)) {
                    entity.sendMessage("Your ring of life saves you and in the process is destroyed.")
                }
            }
        }
        if (style != null && (mark == HitsplatType.NORMAL || mark == HitsplatType.NORMAL_1 || mark == HitsplatType.MISS)) {
            if (damage > 0 && source is Player && source !== entity) source.prayer.curses.onHit(entity, damage)
            if (!dead && entity is Player && source != null && source !== entity && state != null) {
                entity.prayer.curses.deflect(source, state)
            }
        }
        return impact
    }

    /**
     * Applies the Ring of Recoil effect and updates its remaining charge.
     */
    fun handleRecoilEffect(attacker: Entity, hit: Int) {
        var damage = ceil(hit * 0.1).toInt()
        if (entity is Player) {
            val current = entity.savedData.globalData.getRecoilDamage()
            if (damage >= current) {
                damage = current
                entity.packetDispatch.sendMessage("Your Ring of Recoil has shattered.")
                entity.equipment.replace(null, EquipmentContainer.SLOT_RING)
                entity.savedData.globalData.setRecoilDamage(40)
            } else entity.savedData.globalData.setRecoilDamage(current - damage)
        }
        if (damage > 0) attacker.impactHandler.manualHit(entity, damage, HitsplatType.NORMAL)
    }

    /**
     * Resolves the entity credited with the most damage.
     */
    fun getMostDamageEntity(killer: Entity?): Entity? {
        if (entity is Player) return killer
        var damage = -1
        if (playerImpactLog.isEmpty()) {
            var target: Entity? = entity
            for ((source, amount) in npcImpactLog) {
                if (source === entity) continue
                if (amount > damage) {
                    damage = amount
                    target = source
                }
            }
            return target
        }
        var uid = 0
        for ((player, amount) in playerImpactLog) {
            if (amount > damage) {
                damage = amount
                uid = player
            }
        }
        return Repository.getPlayerByUid(uid)
    }

    /**
     * Represents a resolved hitsplat and its damage source.
     *
     * @author Emperor
     */
    class Impact(val source: Entity?, val amount: Int, val style: CombatStyle?, val type: HitsplatType)

    /**
     * Defines the native hit marker types.
     *
     * @author Emperor
     */
    enum class HitsplatType {
        MISS, NORMAL, POISON, DISEASE, NORMAL_1, VENOM
    }
}
