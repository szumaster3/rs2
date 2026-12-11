package core.game.node.entity.player.link.prayer

import content.data.GameAttributes
import content.global.skill.summoning.familiar.Familiar
import core.api.animate
import core.api.getVarbit
import core.api.log
import core.api.playAudio
import core.api.setVarbit
import core.api.setVarc
import core.api.spawnProjectile
import core.cache.Cache
import core.cache.def.impl.DataMap
import core.cache.def.impl.Struct
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Graphics
import core.tools.Log
import shared.consts.Animations
import shared.consts.Graphics as SpotAnimations
import shared.consts.Sounds
import shared.consts.Vars
import java.util.EnumSet
import java.util.WeakHashMap
import kotlin.math.min
import kotlin.random.Random

/**
 * Manages the Ancient Curses book, its combat effects and interface state.
 */
class AncientCurses(private val player: Player) {
    private val active = EnumSet.noneOf(CurseType::class.java)
    private val progress = IntArray(CurseType.values().size)
    private val pendingDeflections = WeakHashMap<BattleState, Int>()
    private var target: Entity? = null
    private var lastHit = -1
    private var initialized = false

    val isSelected: Boolean get() = getVarbit(player, CurseType.BOOK_VARBIT) == 1
    val hasActive: Boolean get() = active.isNotEmpty()

    operator fun get(curse: CurseType): Boolean = isSelected && curse in active

    /**
     * Switches prayer books and clears active effects without changing quick presets.
     */
    fun select(enabled: Boolean) {
        player.prayer.reset()
        player.removeAttribute("quick-prayer-edit")
        setVarc(player, Vars.VARC_PRAYER_QUICK_EDIT_MODE_181, 0)
        setVarbit(player, CurseType.BOOK_VARBIT, if (enabled) 1 else 0)
        player.setAttribute("/save:ancient-curses-book", enabled)
        initialized = false
        if (enabled) syncStats()
    }

    /**
     * Restores the saved prayer book when its interface is initialized.
     */
    fun restoreBook() {
        val selected = player.getAttribute("ancient-curses-book", false)
        if (selected != isSelected) select(selected)
        if (selected) syncStats()
    }

    /**
     * Validates the Prayer level required to activate a curse.
     */
    fun permitted(curse: CurseType): Boolean {
        if (!isSelected) return false
        if (player.skills.getStaticLevel(Skills.PRAYER) < curse.level) {
            playAudio(player, Sounds.PRAYER_OFF_2673)
            val structId = DataMap.get(863).dataStore[curse.ordinal] as? Int
            val message = structId?.let { Struct.get(it).getParam(738, null as String?) }
            player.sendMessage(message?.takeIf { it.isNotBlank() } ?: "You do not meet the requirements to use this curse.")
            return false
        }
        return true
    }

    /**
     * Toggles a curse, removing mutually exclusive effects.
     */
    fun toggle(curse: CurseType): Boolean {
        if (!isSelected) return false
        if (curse in active) {
            deactivate(curse)
            sync()
            return true
        }
        if (!permitted(curse) || player.skills.prayerPoints <= 0.0 || player.getAttribute(GameAttributes.PRAYER_LOCK, false)) return false
        for (other in active.toList()) if (curse.conflicts(other)) deactivate(other)
        active.add(curse)
        progress[curse.ordinal] = 0
        setVarbit(player, curse.varbit, 1)
        when (curse) {
            CurseType.PROTECT_ITEM -> effect(Animations.MAH4_REWARD_PROTECT_12567, SpotAnimations.MAH4_REWARD_PROTECT_SPOTANIM_2213)
            CurseType.BERSERKER -> effect(Animations.MAH4_REWARD_BEZERK_12565, SpotAnimations.MAH4_REWARD_BEZERK_SPOTANIM_2226)
            CurseType.TURMOIL -> effect(Animations.MAH4_REWARD_TURMOIL_12589, SpotAnimations.MAH4_REWARD_TURMOIL_SPOT_2266)
            else -> Unit
        }
        sync()
        return true
    }

    private fun deactivate(curse: CurseType) {
        if (!active.remove(curse)) return
        progress[curse.ordinal] = 0
        setVarbit(player, curse.varbit, 0)
        if (curse.isOverhead) pendingDeflections.clear()
    }

    /**
     * Clears active curses and accumulated offensive modifiers.
     */
    fun reset() {
        for (curse in active.toList()) deactivate(curse)
        target = null
        lastHit = -1
        progress.fill(0)
        pendingDeflections.clear()
        if (isSelected) sync()
    }

    /**
     * Advances Prayer drain using the native curse intervals.
     */
    fun tick() {
        if (!isSelected) return
        if (target != null && (lastHit < GameWorld.ticks - 100 || DeathTask.isDead(target!!))) {
            target = null
            progress.fill(0)
        }
        syncStats()
        if (active.isEmpty()) return
        if (player.skills.prayerPoints <= 0.0 || player.getAttribute(GameAttributes.PRAYER_LOCK, false)) {
            if (player.skills.prayerPoints <= 0.0) player.prayer.outOfPrayer() else player.prayer.reset()
            return
        }
        val multiplier = (1.0 + player.properties.bonuses[12] / 30.0).coerceAtLeast(1.0 / 30.0)
        player.skills.decrementPrayerPoints(active.sumOf { 1.0 / (it.drainTicks * multiplier) })
        if (player.skills.prayerPoints <= 0.0) player.prayer.outOfPrayer()
    }

    /**
     * Returns the offensive or defensive bonus contributed by active curses.
     */
    fun skillBonus(skill: Int): Double {
        if (!isSelected) return 0.0
        if (CurseType.TURMOIL in active) {
            val base = when (skill) {
                Skills.ATTACK, Skills.DEFENCE -> 0.15
                Skills.STRENGTH -> 0.23
                else -> return 0.0
            }
            return base + turmoilAmount(skill).toDouble() / CurseEffects.level(player, skill).coerceAtLeast(1)
        }
        val curse = active.firstOrNull { it.isLeech && skill in it.affectedSkills() } ?: return 0.0
        return (5 + progress[curse.ordinal].coerceAtMost(5)) / 100.0
    }

    private fun turmoilAmount(skill: Int): Int {
        val opponent = target ?: return 0
        val percentage = when (skill) {
            Skills.ATTACK, Skills.DEFENCE -> 15
            Skills.STRENGTH -> 10
            else -> return 0
        }
        return opponent.skills.getStaticLevel(skill).coerceIn(0, 99) * percentage / 100
    }

    /**
     * Processes a successful direct combat hit.
     */
    fun onHit(victim: Entity, damage: Int) {
        if (!isSelected || active.isEmpty() || damage <= 0 || DeathTask.isDead(player)) return
        if (target !== victim) {
            target = victim
            progress.fill(0)
        }
        lastHit = GameWorld.ticks
        if (CurseType.SOUL_SPLIT in active) {
            val heal = damage / 5
            val drain = if (victim is Player) damage / 4 else 0
            if (heal > 0 || drain > 0) {
                if (heal > 0) player.skills.heal(heal)
                if (drain > 0) victim.skills.decrementPrayerPoints(drain.toDouble())
                sendSoulSplit(victim, heal > 0)
            }
        }
        if (!DeathTask.isDead(victim)) {
            val candidates = active.filter { (it.isSap || it.isLeech) && (it.affectedSkills().isNotEmpty() || victim is Player) }
            if (candidates.isNotEmpty() && Random.nextInt(5) == 0) applyDrain(candidates.random(), victim)
        }
        syncStats()
    }

    /**
     * Sends the Soul Split projectile to the target, followed by its impact and return flight.
     * Projectile delays and end cycles are relative to the same client cycle.
     */
    private fun sendSoulSplit(victim: Entity, returns: Boolean) {
        val projectile = SpotAnimations.MAH4_REWARD_SPOT_SOULSPLIT_PROJ_2263
        val height = 11
        val flight = 20 + (player.location.getDistance(victim.location) * 5).toInt()
        Projectile.create(player, victim, projectile, height, height, 0, flight, 0, 0).send()
        victim.graphics(Graphics(SpotAnimations.MAH4_REWARD_SPOT_SOULSPLIT_IMPACT_2264, 0, flight))
        if (returns) {
            val returnDelay = flight + 5
            Projectile.create(victim, player, projectile, height, height, returnDelay, returnDelay + flight, 0, 0).send()
        }
    }

    private fun applyDrain(curse: CurseType, victim: Entity) {
        val affected = curse.affectedSkills()
        val boostsSkill = curse.isLeech && progress[curse.ordinal] < 5
        if (affected.isNotEmpty()) {
            val maximum = if (curse.isSap) 20 else 25
            val amount = (10 + progress[curse.ordinal]).coerceAtMost(maximum)
            for (skill in affected) CurseEffects.apply(victim, skill, amount, curse.isLeech)
            progress[curse.ordinal] = (progress[curse.ordinal] + 1).coerceAtMost(maximum - 10)
        } else if (victim is Player) {
            when (curse) {
                CurseType.SAP_SPIRIT, CurseType.LEECH_SPECIAL_ATTACK -> {
                    val drain = min(10, victim.settings.specialEnergy)
                    if (drain <= 0) return
                    victim.settings.setSpecialEnergy(victim.settings.specialEnergy - drain)
                    if (curse.isLeech) player.settings.setSpecialEnergy((player.settings.specialEnergy + drain).coerceAtMost(100))
                }
                CurseType.LEECH_ENERGY -> {
                    val drain = min(10.0, victim.settings.runEnergy)
                    if (drain <= 0) return
                    victim.settings.updateRunEnergy(drain)
                    player.settings.updateRunEnergy(-drain)
                }
                else -> return
            }
        }
        if (curse.isLeech) {
            val message = when (curse) {
                CurseType.LEECH_SPECIAL_ATTACK -> "You leech some special attack energy from your enemy."
                CurseType.LEECH_ENERGY -> "You leech some run energy from your enemy."
                else -> if (boostsSkill && affected.isNotEmpty()) {
                    val skill = Skills.SKILL_NAME[affected[0]]
                    "Your curse drains $skill from the enemy, boosting your $skill."
                } else {
                    "Your leech curse drains your enemy."
                }
            }
            player.sendMessage(message)
        }
        curse.drainGraphics()?.let { gfx ->
            effect(if (curse.isSap) Animations.MAH4_REWARD_PLAYER_SAP_12569 else Animations.MAH4_REWARD_PLAYER_LEECH_12575, gfx[0])
            spawnProjectile(player, victim, gfx[1])
            victim.graphics(Graphics.create(gfx[2]))
        }
    }

    /**
     * Records damage before protection for a later deflection at impact time.
     */
    fun prepareDeflection(state: BattleState, rawHit: Int) {
        if (rawHit >= 10) pendingDeflections[state] = (pendingDeflections[state] ?: 0) + rawHit / 10
    }

    /**
     * Reflects eligible damage once the corresponding combat swing resolves.
     */
    fun deflect(attacker: Entity, state: BattleState) {
        val damage = pendingDeflections.remove(state) ?: return
        val style = state.style ?: return
        val curse = if (attacker is Familiar && this[CurseType.DEFLECT_SUMMONING]) CurseType.DEFLECT_SUMMONING else CurseType.protection(style)
        if (!this[curse] || DeathTask.isDead(player) || DeathTask.isDead(attacker) || !attacker.isAttackable(player, style, false) || !attacker.isAttackable(player, CombatStyle.MAGIC, false)) return
        if (Random.nextInt(2) != 0) return
        val gfx = when (curse) {
            CurseType.DEFLECT_SUMMONING -> SpotAnimations.MAH4_REWARD_DEFLECT_SPOTANIM_1_2227
            CurseType.DEFLECT_MAGIC -> SpotAnimations.MAH4_REWARD_DEFLECT_SPOTANIM_2_2228
            CurseType.DEFLECT_MISSILES -> SpotAnimations.MAH4_REWARD_DEFLECT_SPOTANIM_3_2229
            else -> SpotAnimations.MAH4_REWARD_DEFLECT_SPOTANIM_4_2230
        }
        effect(Animations.MAH4_REWARD_DEFLECT_12573, gfx)
        attacker.impactHandler.manualHit(player, damage, HitsplatType.NORMAL)
    }

    /**
     * Damages eligible targets within two tiles when the player dies with Wrath.
     */
    fun wrath(killer: Entity) {
        val location = player.location
        player.graphics(Graphics.create(SpotAnimations.MAH4_REWARD_MUSHROOM_CLOUD_SPOTANIM_2259))
        val maximum = player.skills.getStaticLevel(Skills.PRAYER) / 4
        if (maximum < 1) return
        val targets = LinkedHashSet<Entity>()
        if (killer !== player) targets.add(killer)
        if (player.properties.isMultiZone) {
            targets.addAll(RegionManager.getLocalPlayers(location, 3))
            targets.addAll(RegionManager.getLocalNpcs(location, 3))
        }
        for (victim in targets) {
            if (victim === player || DeathTask.isDead(victim) || !victim.location.withinMaxnormDistance(location, 2)) continue
            if (victim.location.z != location.z || !victim.isAttackable(player, CombatStyle.MAGIC, false)) continue
            spawnProjectile(player, victim, SpotAnimations.MAH4_REWARD_MUSHROOM_CLOUD_PROJANIM_2261)
            victim.impactHandler.manualHit(player, Random.nextInt(1, maximum + 1), HitsplatType.NORMAL)
        }
    }

    private fun effect(animation: Int, graphic: Int) {
        animate(player, animation)
        player.graphics(Graphics.create(graphic))
    }

    private fun sync() {
        val requestedIcon = CurseType.resolveHeadIcon(active)
        val icon = if (requestedIcon == -1 || requestedIcon < headIconCount) requestedIcon else -1
        if (player.appearance.headIcon != icon) {
            player.appearance.headIcon = icon
            player.appearance.sync()
        }
        setVarc(player, Vars.VARC_PRAYER_ACTIVE_182, if (hasActive) 1 else 0)
        syncStats()
    }

    /**
     * Synchronizes the curse stat modifiers consumed by the 578 Prayer tab.
     */
    fun syncStats() {
        if (!isSelected) return
        val skills = intArrayOf(Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE, Skills.RANGE, Skills.MAGIC)
        for ((index, skill) in skills.withIndex()) {
            val boost = active.firstOrNull { it.isLeech && skill in it.affectedSkills() }?.let {
                player.skills.getStaticLevel(skill) * progress[it.ordinal].coerceAtMost(5) / 100
            } ?: 0
            val drained = CurseEffects.drainAmount(player, skill)
            val leeched = CurseEffects.isLeeched(player, skill)
            updateVarbit(6847 + index, if (drained > 0 && !leeched) 1 else 0)
            updateVarbit(6852 + index, if (drained > 0 && leeched) 1 else 0)
            updateVarbit(6857 + index, (30 + boost - drained).coerceIn(0, 63))
            if (index < 3) updateVarbit(6844 + index, if (CurseType.TURMOIL in active) turmoilAmount(skill) else 0)
        }
        initialized = true
    }

    private fun updateVarbit(id: Int, value: Int) {
        if (!initialized || getVarbit(player, id) != value) setVarbit(player, id, value)
    }

    companion object {
        /**
         * Reads the sprite frame count from the active cache to avoid invalid client indices.
         */
        private val headIconCount: Int by lazy {
            val manager = Cache.getIndexes().getOrNull(8)
            val data = manager?.getFileData(manager.getArchiveId("headicons_prayer"), 0)
            val count = if (data != null && data.size >= 7) {
                val frames = ((data[data.size - 2].toInt() and 0xFF) shl 8) or
                    (data.last().toInt() and 0xFF)
                if (frames <= (data.size - 7) / 8) frames else 0
            } else 0
            if (count <= CurseType.SOUL_SPLIT.headIcon) {
                log(AncientCurses::class.java, Log.WARN, "Incomplete prayer head icons in cache: $count frames.")
            }
            count
        }
    }
}
