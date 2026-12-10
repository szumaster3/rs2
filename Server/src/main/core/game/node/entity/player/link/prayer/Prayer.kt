package core.game.node.entity.player.link.prayer

import core.api.playAudio
import core.api.setVarbit
import core.api.setVarc
import core.game.event.PrayerDeactivatedEvent
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.Graphics as SpotAnimations
import shared.consts.Sounds
import shared.consts.Vars

/**
 * Manages active prayers, curse selection and Prayer point consumption.
 *
 * @author Vexia
 * @author Emperor
 */
class Prayer(val player: Player) {
    val active: MutableList<PrayerType> = ArrayList(20)
    val curses = AncientCurses(player)
    private var prayerActiveTicks = 0

    val hasActivePrayers: Boolean get() = active.isNotEmpty() || curses.hasActive

    /**
     * Toggles a standard prayer or disables its active curse equivalent.
     */
    fun toggle(type: PrayerType): Boolean {
        if (curses.isSelected) {
            val curse = equivalent(type) ?: return false
            return if (curses[curse]) curses.toggle(curse) else false
        }
        if (type in active) return type.toggle(player, false)
        if (player.skills.prayerPoints <= 0 || !type.permitted(player)) return false
        return type.toggle(player, true)
    }

    /**
     * Removes all active prayers and their interface state.
     */
    fun reset() {
        val previous = active.toList()
        active.clear()
        for (type in previous) {
            setVarbit(player, type.varbit, 0, false)
            player.dispatch(PrayerDeactivatedEvent(type))
        }
        prayerActiveTicks = 0
        curses.reset()
        player.appearance.headIcon = -1
        player.appearance.sync()
        setVarc(player, Vars.VARC_PRAYER_ACTIVE_182, 0)
    }

    /**
     * Restores health with Redemption and consumes the remaining Prayer points.
     */
    fun startRedemption() {
        playAudio(player, Sounds.REDEMPTION_HEAL_2681)
        player.graphics(Graphics.create(SpotAnimations.REDEMPTION_SPOTANIM_436))
        player.skills.heal((player.skills.getStaticLevel(Skills.PRAYER) * 0.25).toInt())
        player.skills.updatePrayerPoints(0.0)
        reset()
    }

    /**
     * Applies the active death-triggered prayer at the death location.
     */
    fun startRetribution(source: Entity?) {
        val killer = source ?: player
        if (curses[CurseType.WRATH]) {
            curses.wrath(killer)
            return
        }
        val location = player.location
        for (x in -1..1) for (y in -1..1) {
            if (x != 0 || y != 0) {
                Projectile.create(location, location.transform(x, y, 0), SpotAnimations.FIREBREATH_TRAVEL_2_438, 0, 0, 10, 20, 0, 11).send()
            }
        }
        playAudio(player, Sounds.FIREBREATH_159)
        player.graphics(Graphics.create(SpotAnimations.RETRIBUTION_SPOTANIM_437))
        val maximum = (player.skills.getStaticLevel(Skills.PRAYER) * 0.25).toInt() - 1
        if (maximum < 0) return
        if (killer !== player && killer.location.withinDistance(location, 1)) {
            killer.impactHandler.manualHit(player, 1 + RandomFunction.randomize(maximum), HitsplatType.NORMAL)
        }
        if (player.properties.isMultiZone) {
            val targets: List<Entity> = if (killer is NPC) RegionManager.getSurroundingNPCs(player, player, killer)
                else RegionManager.getSurroundingPlayers(player, player, killer)
            for (entity in targets) if (entity.isAttackable(player, CombatStyle.MAGIC, false)) {
                entity.impactHandler.manualHit(player, 1 + RandomFunction.randomize(maximum), HitsplatType.NORMAL)
            }
        }
    }

    /**
     * Advances Prayer drain and curse combat modifiers by one game tick.
     */
    fun tick() {
        curses.tick()
        if (active.isEmpty()) {
            prayerActiveTicks = 0
            return
        }
        prayerActiveTicks++
        if (prayerActiveTicks % 2 != 0) return
        if (player.skills.prayerPoints <= 0.0) {
            outOfPrayer()
            return
        }
        val bonus = (1 / 30f) * player.properties.bonuses[12]
        player.skills.decrementPrayerPoints(active.sumOf { 0.6 / (it.drain * (1 + bonus)) })
    }

    internal fun outOfPrayer() {
        playAudio(player, Sounds.PRAYER_DRAIN_2672)
        player.sendMessage("You have run out of prayer points; you must recharge at an altar.")
        reset()
    }

    /**
     * Returns the active Prayer modifier for a combat skill.
     */
    fun getSkillBonus(skillId: Int): Double {
        var bonus = curses.skillBonus(skillId)
        for (type in active) for (modifier in type.bonuses) {
            if (modifier.skillId == skillId) bonus += modifier.bonus
        }
        return bonus
    }

    /**
     * Checks a prayer or its equivalent protection or death curse.
     */
    operator fun get(type: PrayerType?): Boolean {
        if (type == null) return false
        return if (curses.isSelected) equivalent(type)?.let { curses[it] } ?: false else type in active
    }

    private fun equivalent(type: PrayerType): CurseType? = when (type) {
        PrayerType.PROTECT_ITEMS -> CurseType.PROTECT_ITEM
        PrayerType.PROTECT_FROM_MAGIC -> CurseType.DEFLECT_MAGIC
        PrayerType.PROTECT_FROM_MISSILES -> CurseType.DEFLECT_MISSILES
        PrayerType.PROTECT_FROM_MELEE -> CurseType.DEFLECT_MELEE
        PrayerType.PROTECT_FROM_SUMMONING -> CurseType.DEFLECT_SUMMONING
        PrayerType.RETRIBUTION -> CurseType.WRATH
        else -> null
    }
}
