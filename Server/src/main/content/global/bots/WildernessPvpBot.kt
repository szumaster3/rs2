package content.global.bots

import content.data.GameAttributes
import content.data.consumables.Consumables
import content.data.consumables.definitions.PotionConsumables
import core.ServerConstants
import core.game.bots.AIPlayer
import core.game.bots.GeneralBotCreator
import core.game.bots.Script
import core.game.bots.ScriptDescription
import core.game.bots.ScriptIdentifier
import core.game.bots.ScriptName
import core.game.container.impl.EquipmentContainer
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.equipment.Ammunition
import core.game.node.entity.combat.equipment.RangeWeapon
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Animator
import core.game.node.entity.combat.equipment.WeaponInterface.AttackStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import core.game.world.map.zone.impl.WildernessZone
import core.game.world.repository.Repository
import core.game.world.update.flag.context.Animation
import shared.consts.Items
import kotlin.math.sign
import kotlin.random.Random


data class PvpWeapon(val id: Int, val type: WeaponInterface.WeaponInterfaces, val styleIndex: Int, val cost: Int = 0, val twoHanded: Boolean = false, )
private val WHIP     = PvpWeapon(Items.ABYSSAL_WHIP_4151, WeaponInterface.WeaponInterfaces.WHIP, 0)
private val SCIMITAR = PvpWeapon(Items.DRAGON_SCIMITAR_4587, WeaponInterface.WeaponInterfaces.SCIMITAR, 1)
private val CROSSBOW = PvpWeapon(Items.RUNE_CROSSBOW_9185, WeaponInterface.WeaponInterfaces.CROSSBOW, 1)
private val DAGGER   = PvpWeapon(Items.DRAGON_DAGGER_1215, WeaponInterface.WeaponInterfaces.SWORD_DAGGER, 1, cost = 25)
private val CLAWS    = PvpWeapon(Items.DRAGON_CLAWS_14484, WeaponInterface.WeaponInterfaces.CLAWS, 1, cost = 50, twoHanded = true)
private val AGS      = PvpWeapon(Items.ARMADYL_GODSWORD_11694, WeaponInterface.WeaponInterfaces.TWO_H_SWORD, 1, cost = 50, twoHanded = true)
enum class PvpVariant(val levels: Map<Int, Int>, val main: PvpWeapon, val spec: PvpWeapon, val worn: IntArray, val shield: Int?, val meleeBody: Int, val meleeLegs: Int, val rangeBody: Int, val rangeLegs: Int, val ammo: Int, val potions: IntArray, val meleePrayers: List<PrayerType>, ) {
    STANDARD(levels(85, 85, 85, 85, 85, 70), WHIP, DAGGER, intArrayOf(Items.RUNE_FULL_HELM_1163, Items.AMULET_OF_POWER_1731), Items.RUNE_KITESHIELD_1201, Items.RUNE_CHAINBODY_1113, Items.RUNE_PLATELEGS_1079, Items.BLACK_DHIDE_BODY_2503, Items.BLACK_DHIDE_CHAPS_2497, Items.ADAMANT_BOLTS_9143, STAT_POTIONS, listOf(PrayerType.PIETY)),
    PURE(levels(60, 99, 1, 90, 90, 52), SCIMITAR, CLAWS, intArrayOf(Items.COIF_1169, Items.AMULET_OF_GLORY_4_1712, Items.CLIMBING_BOOTS_3105), null, Items.MONKS_ROBE_544, Items.MONKS_ROBE_542, Items.LEATHER_BODY_1129, Items.BLACK_DHIDE_CHAPS_2497, Items.ADAMANT_BOLTS_9143, intArrayOf(Items.SUPER_ATTACK_4_2436, Items.SUPER_STRENGTH_4_2440, Items.RANGING_POTION_4_2444), listOf(PrayerType.ULTIMATE_STRENGTH, PrayerType.INCREDIBLE_REFLEXES)),
    MAX(levels(99, 99, 99, 99, 99, 99), WHIP, CLAWS, intArrayOf(Items.HELM_OF_NEITIZNOT_10828, Items.AMULET_OF_FURY_6585, Items.FIRE_CAPE_6570, Items.DRAGON_BOOTS_11732, Items.GLOVES_7462, Items.BERSERKER_RING_6737), Items.RUNE_DEFENDER_8850, Items.BANDOS_CHESTPLATE_11724, Items.BANDOS_TASSETS_11726, Items.ARMADYL_CHESTPLATE_11720, Items.ARMADYL_PLATESKIRT_11722, Items.DIAMOND_BOLTS_E_9243, STAT_POTIONS, listOf(PrayerType.PIETY)),
    AGS_MAX(MAX.levels, WHIP, AGS, MAX.worn, MAX.shield, MAX.meleeBody, MAX.meleeLegs, MAX.rangeBody, MAX.rangeLegs, MAX.ammo, STAT_POTIONS, MAX.meleePrayers),
}
private val STAT_POTIONS get() = intArrayOf(Items.SUPER_ATTACK_4_2436, Items.SUPER_STRENGTH_4_2440, Items.SUPER_DEFENCE_4_2442, Items.RANGING_POTION_4_2444)
private fun levels(attack: Int, strength: Int, defence: Int, hitpoints: Int, range: Int, prayer: Int) = mapOf(
    Skills.ATTACK    to attack,
    Skills.STRENGTH  to strength,
    Skills.DEFENCE   to defence,
    Skills.HITPOINTS to hitpoints,
    Skills.RANGE     to range,
    Skills.PRAYER    to prayer,
)

@ScriptName("Wilderness PVP bots")
@ScriptDescription("Spawn using a command or enable via the config wild_pvp_enabled = true")
@ScriptIdentifier("wild_bots")
class WildernessPvpBot(private val variant: PvpVariant, private val preferredStyle: CombatStyle = CombatStyle.RANGE) : Script() {
    private val ai get() = bot as AIPlayer
    private val combat get() = bot.properties.combatPulse
    private val weaponId get() = bot.equipment.getAsId(EquipmentContainer.SLOT_WEAPON)

    private val eatThreshold = Random.nextInt(45, 59)
    private val specialThreshold = Random.nextInt(40, 56)
    private var nextSearch = 0
    private var nextSwitch = 0
    private var nextPrayer = 0
    private var nextSpecial = 0
    private var specialUntil = 0
    private var opponent: Entity? = null
    private var reservedBy: WildernessPvpBot? = null
    private var dying = false
    private var inactiveTicks = 0
    private var nextTaunt = 0
    private var moveAt = 0
    private var lastShot = 0
    private var kiteDistance = 5

    private var syncedWeapon = -1
    private var syncedStyle: AttackStyle? = null
    private var syncedAnimation: Animation? = null

    init {
        skills.putAll(variant.levels)

        val ranged = preferredStyle == CombatStyle.RANGE
        val start = intArrayOf(
            if (ranged) CROSSBOW.id else variant.main.id,
            if (ranged) variant.rangeBody else variant.meleeBody,
            if (ranged) variant.rangeLegs else variant.meleeLegs,
        )
        val spare = intArrayOf(
            if (ranged) variant.main.id else CROSSBOW.id,
            if (ranged) variant.meleeBody else variant.rangeBody,
            if (ranged) variant.meleeLegs else variant.rangeLegs,
        )
        (variant.worn + start).forEach { equipment.add(Item(it)) }
        variant.shield?.let { equipment.add(Item(it)) }
        equipment.add(Item(variant.ammo, 120))

        spare.filter { it !in start }.forEach { inventory.add(Item(it)) }
        inventory.add(Item(variant.spec.id))
        variant.potions.forEach { inventory.add(Item(it)) }
        repeat(2) { inventory.add(Item(Items.PRAYER_POTION_4_2434)) }
        repeat(27 - inventory.size) { inventory.add(Item(Items.SHARK_385)) }
    }

    override fun init(isPlayer: Boolean) {
        super.init(isPlayer)
        require(!isPlayer) { "WildernessPvpBot works only with AI players" }
        bot.properties.isRetaliating = false
        bot.setAttribute(GameAttributes.KW_COMPLETE, true)
        bot.setAttribute(SCRIPT_KEY, this)
        bot.fullRestore()
        bot.equipment.refresh()
        synchronizeWeapon()
        bot.appearance.sync()
        nextSearch = GameWorld.ticks + Random.nextInt(3, 8)

        GameWorld.Pulser.submit(object : Pulse(1) {
            override fun pulse(): Boolean {
                if (!running) return true
                if (!bot.isActive) return ++inactiveTicks > 5
                inactiveTicks = 0
                think()
                return !running
            }
        })
    }

    override fun tick() {}

    override fun newInstance(): Script = WildernessPvpBot(variant, preferredStyle)

    private fun think() {
        if (DeathTask.isDead(bot) || bot.skills.lifepoints <= 0) {
            if (!dying) {
                dying = true
                say(DEATH_LINES)
                releaseOpponent()
            }
            return
        }
        if (dying) {
            running = false
            return
        }
        if (GameWorld.settings?.wild_pvp_enabled != true || !inWilderness(bot)) {
            disengage()
            return
        }
        if (bot.locks.isInteractionLocked()) return

        keepRunning()
        val now = GameWorld.ticks
        if (weaponId == CROSSBOW.id && !canRange()) {
            cancelSpecial()
            if (!equip(variant.main.id, EquipmentContainer.SLOT_WEAPON)) {
                if (combat.isAttacking) combat.stop()
                return
            }
            equipArmour(CombatStyle.MELEE)
        }
        ensureWeaponStyle()

        var target = opponent
        if (target != null && !validTarget(target)) {
            if (DeathTask.isDead(target) || target.skills.lifepoints <= 0) say(KILL_LINES)
            releaseOpponent()
            target = null
        }
        if (target == null) {
            target = incomingAttacker()?.takeIf(::validTarget)
                ?: incomingFighter()?.bot?.takeIf(::validTarget)
            if (target == null) {
                if (combat.isAttacking) combat.stop()
                if (bot.prayer.hasActivePrayers) bot.prayer.reset()
                if (eatIfNeeded() || drinkIfNeeded()) {
                    nextSearch = maxOf(nextSearch, now + 2)
                    return
                }
                if (now < nextSearch) return
                nextSearch = now + Random.nextInt(3, 7)
                target = findTarget() ?: return
            }
            setOpponent(target)
        }

        val ate = eatIfNeeded()
        val weaponBefore = weaponId
        if (!ate) {
            drinkIfNeeded()
            updateWeapon(target, now)
        }
        updatePrayers(target, now)
        taunt(FIGHT_LINES, now)
        if (retreat(target, now)) return
        if (ate) return
        if (weaponId != weaponBefore && !validTarget(target)) {
            releaseOpponent()
            return
        }
        if (hesitate(target, now)) return
        if (!combat.isAttacking || combat.getVictim() !== target) bot.attack(target)
        chase(target)
    }

    private fun taunt(lines: List<String>, now: Int) {
        if (now < nextTaunt) return
        nextTaunt = now + Random.nextInt(15, 40)
        say(lines)
    }

    private fun say(lines: List<String>) {
        if (Random.nextInt(100) < TAUNT_CHANCE) bot.sendChat(lines.random())
    }

    private fun keepRunning() {
        if (!bot.settings.isRunToggled) bot.settings.isRunToggled = true
        if (bot.settings.runEnergy < 50.0) bot.settings.runEnergy = 100.0
    }

    private fun retreat(target: Entity, now: Int): Boolean {
        if (weaponId != CROSSBOW.id || bot.locks.isMovementLocked()) return false
        if (combat.lastSentAttack != lastShot) {
            lastShot = combat.lastSentAttack
            moveAt = now + randomReaction()
            kiteDistance = Random.nextInt(4, 7)
        }
        if (now < moveAt || combat.getNextAttack() <= now + 1 ||
            !bot.location.withinDistance(target.location, kiteDistance - 1)
        ) {
            return false
        }
        if (!combat.isAttacking && bot.walkingQueue.isMoving) return true

        val dx = (bot.location.x - target.location.x).sign
        val dy = (bot.location.y - target.location.y).sign
        val directions = if (dx == 0 && dy == 0) listOf(-1 to 0, 1 to 0)
        else listOf(dx to dy, dx to 0, 0 to dy).shuffled() + listOf(-dy to dx, dy to -dx).shuffled()
        val step = Random.nextInt(1, 4)

        for ((x, y) in directions) {
            if (x == 0 && y == 0) continue
            val tile = bot.location.transform(x * step, y * step, 0)
            if (!WildernessZone.isInZone(tile) || RegionManager.isClipped(tile)) continue
            val path = Pathfinder.find(bot, tile)
            if (!path.isSuccessful || path.isMoveNear) continue
            if (combat.isAttacking) combat.stop()
            path.walk(bot)
            return true
        }
        return false
    }

    private fun randomReaction(): Int = Random.nextInt(0, 3)

    private fun hesitate(target: Entity, now: Int): Boolean {
        if (weaponId == CROSSBOW.id || now >= moveAt || bot.location.withinDistance(target.location, 1)) return false
        if (combat.isAttacking) combat.stop()
        return true
    }

    private fun chase(target: Entity) {
        if (weaponId == CROSSBOW.id || bot.walkingQueue.isMoving || bot.locks.isMovementLocked() ||
            bot.location.withinDistance(target.location, 1)
        ) return
        Pathfinder.find(bot, target).walk(bot)
    }

    private fun scriptOf(entity: Entity?): WildernessPvpBot? =
        (entity as? AIPlayer)?.getAttribute<WildernessPvpBot?>(SCRIPT_KEY, null)

    private fun findTarget(): Player? {
        if (!inFightZone(bot)) return null
        var closest: Player? = null
        var best = Double.MAX_VALUE
        for (player in RegionManager.getLocalPlayers(bot, SEARCH_RADIUS)) {
            if (player === bot) continue
            val other = scriptOf(player) ?: continue
            val distance = bot.location.getDistance(player.location)
            if (distance >= best || !other.isFreeFor(bot) || !validTarget(player)) continue
            closest = player
            best = distance
        }
        return closest
    }

    private fun isFreeFor(seeker: Player): Boolean {
        if (!running || dying) return false
        if (opponent != null && opponent !== seeker) return false
        val fighter = incomingFighter()
        if (fighter != null && fighter.bot !== seeker) return false
        val attacker = incomingAttacker()
        if (attacker != null && attacker !== seeker) return false
        return !combat.isAttacking || combat.getVictim() === seeker
    }

    private fun validTarget(target: Entity): Boolean {
        if (target === bot || !target.isActive || DeathTask.isDead(target) ||
            target.skills.lifepoints <= 0 || target.location.z != bot.location.z ||
            !target.location.withinDistance(bot.location, CHASE_RADIUS)
        ) return false
        when (target) {
            is Player -> {
                if (!target.isPlaying || !inFightZone(bot) || !inFightZone(target)) return false
                val other = scriptOf(target)
                if (other != null && (!other.running || other.dying)) return false
            }

            is NPC -> if (target.isHidden(bot)) return false
            else -> return false
        }
        return target.isAttackable(bot, combat.style, false) &&
                bot.zoneMonitor.continueAttack(target, combat.style, false)
    }

    private fun incomingAttacker(): Entity? {
        val attacker = bot.getAttribute<Entity?>("combat-attacker", null) ?: return null
        if (!bot.inCombat() || !attacker.isActive || DeathTask.isDead(attacker)) return null
        return attacker
    }

    private fun incomingFighter(): WildernessPvpBot? {
        val fighter = reservedBy ?: return null
        if (!fighter.bot.isActive || !fighter.running || fighter.dying || fighter.opponent !== bot) {
            reservedBy = null
            return null
        }
        return fighter
    }

    private fun setOpponent(target: Entity) {
        opponent = target
        scriptOf(target)?.reservedBy = this
        nextPrayer = 0
    }

    private fun releaseOpponent() {
        val previous = scriptOf(opponent)
        if (previous != null && previous.reservedBy === this) previous.reservedBy = null
        opponent = null
        cancelSpecial()
        if (combat.isAttacking || combat.getVictim() != null) {
            combat.stop()
            bot.walkingQueue.reset()
        }
    }

    private fun inWilderness(player: Player): Boolean =
        player.skullManager.isWilderness && !player.skullManager.isWildernessDisabled && WildernessZone.isInZone(player)

    private fun inFightZone(player: Player): Boolean =
        inWilderness(player) && !player.skullManager.hasWildernessProtection()

    private fun eatIfNeeded(): Boolean {
        if (bot.skills.lifepoints * 100 > bot.skills.maximumLifepoints * eatThreshold ||
            bot.clocks[Clocks.NEXT_CONSUME] >= GameWorld.ticks || bot.clocks[Clocks.NEXT_EAT] >= GameWorld.ticks
        ) return false
        val food = ai.getItemById(Items.SHARK_385) ?: return false
        if (!InteractionListeners.run(food.id, IntType.ITEM, "eat", bot, food) ||
            bot.clocks[Clocks.NEXT_EAT] < GameWorld.ticks
        ) return false
        combat.setNextAttack(maxOf(3, combat.getNextAttack() - GameWorld.ticks))
        return true
    }

    private fun drinkIfNeeded(): Boolean {
        if (bot.clocks[Clocks.NEXT_CONSUME] >= GameWorld.ticks || bot.clocks[Clocks.NEXT_DRINK] >= GameWorld.ticks) return false
        if (bot.skills.prayerPoints <= 18.0 && drink(PotionConsumables.PRAYER)) return true
        if (needsBoost(Skills.STRENGTH) && drink(PotionConsumables.SUPER_STRENGTH)) return true
        if (needsBoost(Skills.ATTACK) && drink(PotionConsumables.SUPER_ATTACK)) return true
        if (needsBoost(Skills.DEFENCE) && drink(PotionConsumables.SUPER_DEFENCE)) return true
        return needsBoost(Skills.RANGE) && drink(PotionConsumables.RANGING)
    }

    private fun needsBoost(skill: Int): Boolean = bot.skills.getLevel(skill) <= bot.skills.getStaticLevel(skill) + 2

    private fun drink(potion: PotionConsumables): Boolean {
        for (id in potion.consumable.ids) {
            val item = ai.getItemById(id) ?: continue
            if (Consumables.getConsumableById(item.id) == null) continue
            return InteractionListeners.run(item.id, IntType.ITEM, "drink", bot, item) &&
                    bot.clocks[Clocks.NEXT_DRINK] >= GameWorld.ticks
        }
        return false
    }

    private fun canRange(): Boolean {
        val weapon = crossbowData ?: return false
        val ammo = bot.equipment[weapon.ammunitionSlot] ?: return false
        return ammo.amount > 0 && ammo.id in weapon.ammunition && Ammunition.get(ammo.id)?.projectile != null
    }

    private fun protects(target: Entity, type: PrayerType): Boolean = target is Player && target.prayer[type]

    private fun updateWeapon(target: Entity, now: Int) {
        if (combat.lastSentAttack == now || (bot.animator.isAnimating &&
                    bot.animator.animation?.id == bot.properties.attackAnimation.id)
        ) return
        val weapon = weaponId
        val targetHealth = target.skills.lifepoints * 100 / target.skills.maximumLifepoints.coerceAtLeast(1)
        val specialOpportunity = targetHealth <= specialThreshold &&
                (!protects(target, PrayerType.PROTECT_FROM_MELEE) || targetHealth <= 25) &&
                bot.location.withinDistance(target.location, SPEC_RUSH_DISTANCE)

        val spec = variant.spec
        if (weapon == spec.id && bot.settings.isSpecialToggled && bot.settings.specialEnergy >= spec.cost &&
            specialOpportunity && now <= specialUntil
        ) return
        if (bot.settings.isSpecialToggled) cancelSpecial()

        val canSpecial = now >= nextSpecial && bot.settings.specialEnergy >= spec.cost && specialOpportunity &&
                combat.getNextAttack() <= now + 1 && CombatStyle.MELEE.swingHandler.getSpecial(spec.id) != null
        if (canSpecial && equip(spec.id, EquipmentContainer.SLOT_WEAPON)) {
            equipArmour(CombatStyle.MELEE)
            bot.settings.isSpecialToggled = true
            taunt(SPEC_LINES, now)
            specialUntil = maxOf(now, combat.getNextAttack()) + 4
            bot.walkingQueue.reset()
            moveAt = now + randomReaction()
            nextSpecial = now + Random.nextInt(4, 7)
            return
        }

        val rangedAvailable = canRange()
        if (now < nextSwitch && weapon != spec.id && (weapon != CROSSBOW.id || rangedAvailable)) return
        val style = when {
            !rangedAvailable -> CombatStyle.MELEE
            protects(target, PrayerType.PROTECT_FROM_MELEE) -> CombatStyle.RANGE
            protects(target, PrayerType.PROTECT_FROM_MISSILES) -> CombatStyle.MELEE
            weapon == spec.id -> preferredStyle
            weapon == CROSSBOW.id -> CombatStyle.RANGE
            else -> CombatStyle.MELEE
        }
        if (equip(if (style == CombatStyle.RANGE) CROSSBOW.id else variant.main.id, EquipmentContainer.SLOT_WEAPON)) {
            if (style == CombatStyle.MELEE && weapon == CROSSBOW.id) {
                bot.walkingQueue.reset()
                moveAt = now + randomReaction()
            }
            equipArmour(style)
        }
        nextSwitch = now + Random.nextInt(6, 11)
    }

    private fun cancelSpecial() {
        if (bot.settings.isSpecialToggled) bot.settings.isSpecialToggled = false
        specialUntil = 0
    }

    private fun equipArmour(style: CombatStyle) {
        val ranged = style == CombatStyle.RANGE
        equip(if (ranged) variant.rangeBody else variant.meleeBody, EquipmentContainer.SLOT_CHEST)
        equip(if (ranged) variant.rangeLegs else variant.meleeLegs, EquipmentContainer.SLOT_LEGS)
        val shield = variant.shield ?: return
        if (!(weaponId == variant.spec.id && variant.spec.twoHanded)) equip(shield, EquipmentContainer.SLOT_SHIELD)
    }

    private fun equip(id: Int, slot: Int): Boolean {
        if (bot.equipment.getAsId(slot) == id) return true
        val item = ai.getItemById(id) ?: return false
        InteractionListeners.run(item.id, IntType.ITEM, "equip", bot, item)
        if (bot.equipment.getAsId(slot) != id) return false
        if (slot == EquipmentContainer.SLOT_WEAPON) {
            synchronizeWeapon()
            nextPrayer = 0
        }
        return true
    }

    private fun synchronizeWeapon() {
        val weapon = bot.equipment[EquipmentContainer.SLOT_WEAPON] ?: return
        val data = listOf(CROSSBOW, variant.main, variant.spec).firstOrNull { it.id == weapon.id } ?: return
        val interfaceType = data.type
        val index = data.styleIndex
        if (bot.settings.attackStyleIndex != index) bot.settings.toggleAttackStyleIndex(index)
        bot.properties.attackStyle = interfaceType.attackStyles[index]
        combat.updateStyle()
        val animations =
            weapon.definition.getConfiguration(ItemConfigParser.ATTACK_ANIMS, WeaponInterface.DEFAULT_ANIMS)
        val configured = animations.getOrElse(index) { WeaponInterface.DEFAULT_ANIMS[0] }
        bot.properties.attackAnimation = if (weapon.id == CROSSBOW.id) {
            val rangedAnimation = crossbowData?.animation?.id ?: 4230
            if (configured.id == rangedAnimation) configured else Animation(rangedAnimation, Animator.Priority.HIGH)
        } else configured

        syncedWeapon = weapon.id
        syncedStyle = bot.properties.attackStyle
        syncedAnimation = bot.properties.attackAnimation
    }

    private fun ensureWeaponStyle() {
        val expected = if (weaponId == CROSSBOW.id) CombatStyle.RANGE else CombatStyle.MELEE
        if (weaponId != syncedWeapon || combat.style != expected ||
            bot.properties.attackStyle !== syncedStyle || bot.properties.attackAnimation !== syncedAnimation
        ) synchronizeWeapon()
    }

    private fun updatePrayers(target: Entity, now: Int) {
        if (now < nextPrayer || bot.skills.prayerPoints <= 0) return
        nextPrayer = now + Random.nextInt(2, 5)
        val ranged = weaponId == CROSSBOW.id
        val rangePrayers = listOf(PrayerType.EAGLE_EYE)
        (if (ranged) variant.meleePrayers else rangePrayers).forEach { setPrayer(it, false) }
        (if (ranged) rangePrayers else variant.meleePrayers).forEach { setPrayer(it, true) }
        setPrayer(target.properties.combatPulse.style.protectionPrayer, true)
        setPrayer(PrayerType.PROTECT_ITEMS, true)
    }

    private fun setPrayer(type: PrayerType, active: Boolean) {
        if (bot.prayer[type] != active) bot.prayer.toggle(type)
    }

    private fun disengage() {
        releaseOpponent()
        if (bot.prayer.hasActivePrayers) bot.prayer.reset()
    }

    companion object {
        private const val SCRIPT_KEY = "wilderness-pvp-script"
        private const val SEARCH_RADIUS = 12
        private const val CHASE_RADIUS = 18
        private const val SPEC_RUSH_DISTANCE = 6
        private const val TAUNT_CHANCE = 40
        private val KILL_LINES = listOf(
            "sit the fuck down",
            "sit u fucking rat",
            "absolute fucking garbage",
            "ty for ur entire bank",
            "back to lumby bitch",
            "get fucking deleted",
            "rest in piss",
            "imagine being this shit",
            "ur bank was fucking pathetic",
            "free loot you clown",
            "sit down and stay down",
            "uninstall this game",
            "actual fucking bot",
            "nice account waste",
            "even goblins hit harder",
            "all that gear for nothing",
            "fucking walking lootbag",
            "cry in lumby",
            "get buried idiot",
            "stick to woodcutting",
            "ur bones arent even worth picking up",
            "waste of a skull",
            "fucking embarrassing",
            "ez clap dogshit"
        )

        private val DEATH_LINES = listOf(
            "fucking lag",
            "rng carried ur ass",
            "lucky little rat",
            "nice fucking pid",
            "dirty fucking safer",
            "zero skill rng monkey",
            "fucking broken combat",
            "eat more you fat rat",
            "enjoy my fucking junk",
            "absolute bullshit",
            "next round ur fucked",
            "keep my loot warm bitch",
            "lucky spec merchant",
            "im coming for that bank",
            "fucking clown game",
            "sit down rng slave"
        )

        private val FIGHT_LINES = listOf(
            "eat faster bitch",
            "nice fucking zeros",
            "ur hits are pathetic",
            "stop fucking safing",
            "panic harder rat",
            "who taught u to pk",
            "ur gear cant fix stupid",
            "fucking food simulator",
            "nice panic clicks",
            "pray harder bitch",
            "ur already fucking dead",
            "what a useless build",
            "stop wasting my specs",
            "ur defence is a joke",
            "even a goblin could pk u",
            "fucking free kill",
            "beg for ur pixels",
            "ur bank is mine",
            "keep eating coward",
            "all that gear and no skill",
            "nice prayer idiot",
            "ur getting fucking farmed",
            "hope u like lumby",
            "ur just expensive bones"
        )

        private val SPEC_LINES = listOf(
            "sit the fuck down",
            "goodnight bitch",
            "get fucking stacked",
            "eat this asshole",
            "lights out fucker",
            "back to lumby rat",
            "dds up ur ass",
            "say goodbye to ur bank",
            "spec and fucking collect",
            "ur fucking done",
            "rest in fucking piss",
            "sweet dreams idiot",
            "get fucking folded",
            "delete this clown",
            "night night dumbass",
            "enjoy the respawn",
            "one way to lumby",
            "fucking obliterated"
        )

        private val CHASE_LINES = listOf(
            "run you fucking rat",
            "where the fuck u going",
            "come back lootbag",
            "tele faster bitch",
            "keep running coward",
            "nice fucking escape plan",
            "stop running dumbass",
            "ur bank isnt escaping",
            "fucking marathon runner",
            "run back to ur safezone",
            "all that panic for nothing",
            "ditch wont save ur ass",
            "caught u little rat",
            "ur fucking trapped",
            "runescape not run away",
            "come donate ur bank",
            "stop delaying ur respawn",
            "walking pile of gp"
        )

        private val crossbowData by lazy { RangeWeapon.get(CROSSBOW.id) }

        fun spawn(
            location: Location,
            variant: PvpVariant,
            style: CombatStyle = CombatStyle.RANGE,
        ): WildernessPvpBot {
            val script = WildernessPvpBot(variant, style)
            GeneralBotCreator(script, location)
            return script
        }

        fun findSpawnLocation(center: Location): Location? {
            if (Repository.players.size >= ServerConstants.MAX_PLAYERS - 1) return null
            val candidates = ArrayList<Location>()
            for (dx in -4..4) {
                for (dy in -3..3) {
                    val tile = center.transform(dx, dy, 0)
                    if (WildernessZone.isInZone(tile) && !RegionManager.isClipped(tile) &&
                        RegionManager.getLocalPlayers(tile, 1).none { it.isActive && it.location == tile }
                    ) {
                        candidates.add(tile)
                    }
                }
            }
            return candidates.randomOrNull()
        }
    }
}