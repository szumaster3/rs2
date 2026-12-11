package core.game.node.entity.player.link.prayer

import content.data.GameAttributes
import core.api.getAttribute
import core.api.playAudio
import core.api.sendDialogue
import core.api.setVarbit
import core.cache.def.impl.DataMap
import core.cache.def.impl.Struct
import core.game.event.PrayerActivatedEvent
import core.game.event.PrayerDeactivatedEvent
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.audio.Audio
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillBonus
import core.game.node.entity.skill.Skills
import core.game.world.map.zone.ZoneBorders
import shared.consts.Sounds

/**
 * Represents standard prayers.
 *
 * @property config The legacy prayer configuration id.
 * @property button The legacy prayer button id.
 * @property varbit The activation varbit id.
 * @author Vexia, Emperor, jamix77
 */
enum class PrayerType(
    val level: Int,
    val drain: Int,
    val config: Int,
    val button: Int,
    val varbit: Int,
    val restriction: PrayerCategory,
    soundId: Int,
    vararg val bonuses: SkillBonus,
    val secondRestriction: PrayerCategory? = null,
    val defenceReq: Int = 1,
) {
    THICK_SKIN(1, 12, 83, 5, 5942, PrayerCategory.LIGHT_BLUE, Sounds.THICK_SKIN_2690, SkillBonus(Skills.DEFENCE, 0.05)),
    BURST_OF_STRENGTH(4, 12, 84, 7, 5943, PrayerCategory.GREEN, Sounds.STRENGTH_BURST_2688, SkillBonus(Skills.STRENGTH, 0.05)),
    CLARITY_OF_THOUGHT(7, 12, 85, 9, 5944, PrayerCategory.PINK, Sounds.CLARITY_2664, SkillBonus(Skills.ATTACK, 0.05)),
    SHARP_EYE(8, 12, 862, 11, 5960, PrayerCategory.LIME_GREEN, Sounds.SHARP_EYE_2685, SkillBonus(Skills.RANGE, 0.05)),
    MYSTIC_WILL(9, 12, 863, 13, 5961, PrayerCategory.LIME_GREEN, Sounds.MYSTIC_WILL_2670, SkillBonus(Skills.MAGIC, 0.05)),
    ROCK_SKIN(10, 6, 86, 15, 5945, PrayerCategory.LIGHT_BLUE, Sounds.ROCK_SKIN_2684, SkillBonus(Skills.DEFENCE, 0.1)),
    SUPERHUMAN_STRENGTH(13, 6, 87, 17, 5946, PrayerCategory.GREEN, Sounds.SUPERHUMAN_STRENGTH_2689, SkillBonus(Skills.STRENGTH, 0.1)),
    IMPROVED_REFLEXES(16, 6, 88, 19, 5947, PrayerCategory.PINK, Sounds.IMPROVED_REFLEXES_2662, SkillBonus(Skills.ATTACK, 0.1)),
    RAPID_RESTORE(19, 26, 89, 21, 5948, PrayerCategory.PURPLE, Sounds.RAPID_RESTORE_2679),
    RAPID_HEAL(22, 18, 90, 23, 5949, PrayerCategory.PURPLE, Sounds.RAPID_HEAL_2678),
    PROTECT_ITEMS(25, 18, 91, 25, 5950, PrayerCategory.DARK_GREEN, Sounds.PROTECT_ITEMS_1982),
    HAWK_EYE(26, 6, 864, 27, 5962, PrayerCategory.LIME_GREEN, Sounds.HAWK_EYE_2666, SkillBonus(Skills.RANGE, 0.1)),
    MYSTIC_LORE(27, 6, 865, 29, 5963, PrayerCategory.LIME_GREEN, Sounds.MYSTIC_2668, SkillBonus(Skills.MAGIC, 0.1)),
    STEEL_SKIN(28, 3, 92, 31, 5951, PrayerCategory.LIGHT_BLUE, Sounds.STEEL_SKIN_2687, SkillBonus(Skills.DEFENCE, 0.15)),
    ULTIMATE_STRENGTH(31, 3, 93, 33, 5952, PrayerCategory.GREEN, Sounds.ULTIMATE_STRENGTH_2691, SkillBonus(Skills.STRENGTH, 0.15)),
    INCREDIBLE_REFLEXES(34, 3, 94, 35, 5953, PrayerCategory.PINK, Sounds.INCREDIBLE_REFLEXES_2667, SkillBonus(Skills.ATTACK, 0.15)),
    PROTECT_FROM_SUMMONING(35, 2, 1168, 53, 5966, PrayerCategory.DARK_BROWN, 4262, secondRestriction = PrayerCategory.MAGENTA),
    PROTECT_FROM_MAGIC(37, 3, 95, 37, 5954, PrayerCategory.LIGHT_BROWN, Sounds.PROTECT_FROM_MAGIC_2675),
    PROTECT_FROM_MISSILES(40, 3, 96, 39, 5955, PrayerCategory.LIGHT_BROWN, Sounds.PROTECT_FROM_MISSILES_2677),
    PROTECT_FROM_MELEE(43, 4, 97, 41, 5956, PrayerCategory.LIGHT_BROWN, Sounds.PROTECT_FROM_MELEE_2676),
    EAGLE_EYE(44, 3, 866, 43, 5964, PrayerCategory.LIME_GREEN, Sounds.EAGLE_EYE_2665, SkillBonus(Skills.RANGE, 0.15)),
    MYSTIC_MIGHT(45, 3, 867, 45, 5965, PrayerCategory.LIME_GREEN, Sounds.MYSTIC_MIGHT_2669, SkillBonus(Skills.MAGIC, 0.15)),
    RETRIBUTION(46, 12, 98, 47, 5957, PrayerCategory.LIGHT_BROWN, 2682, secondRestriction = PrayerCategory.MAGENTA),
    REDEMPTION(49, 6, 99, 49, 5958, PrayerCategory.LIGHT_BROWN, 2680, secondRestriction = PrayerCategory.MAGENTA),
    SMITE(52, 2, 100, 51, 5959, PrayerCategory.LIGHT_BROWN, 2686, secondRestriction = PrayerCategory.MAGENTA),
    CHIVALRY(60, 2, 1052, 55, 5967, PrayerCategory.PINK, Sounds.KR_CHIVALRY_3826, SkillBonus(Skills.DEFENCE, 0.2), SkillBonus(Skills.STRENGTH, 0.18), SkillBonus(Skills.ATTACK, 0.15), defenceReq = 65),
    PIETY(70, 2, 1053, 57, 5968, PrayerCategory.PINK, Sounds.KR_PIETY_3825, SkillBonus(Skills.DEFENCE, 0.25), SkillBonus(Skills.STRENGTH, 0.23), SkillBonus(Skills.ATTACK, 0.2), defenceReq = 70);

    val sound = Audio(soundId)

    /**
     * Checks Prayer, Defence and Knight Waves requirements before activation.
     * Requirement messages are read from the prayer struct selected by cache
     * enum 2279 (revision 578, parameter 738). Enum order matches the client slots.
     */
    fun permitted(player: Player): Boolean {
        val questLocked = (this == CHIVALRY || this == PIETY) &&
            !getAttribute(player, GameAttributes.KW_COMPLETE, false)
        if (!questLocked && player.skills.getStaticLevel(Skills.PRAYER) >= level &&
            player.skills.getStaticLevel(Skills.DEFENCE) >= defenceReq
        ) return true

        if (!questLocked) playAudio(player, Sounds.PRAYER_OFF_2673)
        val structId = DataMap.get(2279).dataStore[ordinal] as? Int
        val message = structId?.let { Struct.get(it).getParam(738, null as String?) }
        sendDialogue(player, message?.takeIf { it.isNotBlank() } ?: "You do not meet the requirements to use this prayer.")
        return false
    }

    /**
     * Updates the active prayer, overhead icon, sound and activation event.
     */
    fun toggle(player: Player, on: Boolean): Boolean {
        setVarbit(player, varbit, if (on) 1 else 0)
        if (on) {
            flag(player, this)
            player.prayer.active.add(this)
            iconify(player, getIcon(player, this))
            playAudio(player, sound.id)

            if (this == PIETY && ZoneBorders(2732, 3467, 2739, 3471, 0).insideBorder(player)) {
                player.achievementDiaryManager.finishTask(player, DiaryType.SEERS_VILLAGE, 2, 3)
            }
            player.dispatch(PrayerActivatedEvent(this))
        } else {
            player.prayer.active.remove(this)
            playAudio(player, Sounds.CANCEL_PRAYER_2663)
            findNextIcon(player)
            player.dispatch(PrayerDeactivatedEvent(this))
        }
        return true
    }

    /**
     * Deactivates prayers with conflicting categories or combat bonuses.
     */
    fun flag(player: Player, type: PrayerType) {
        val active = player.prayer.active
        val remove = arrayOfNulls<PrayerType>(active.size + 10)
        var index = 0
        for (prayer in active) {
            if (prayer.restriction == type.restriction ||
                prayer.secondRestriction != null && type.secondRestriction != null && prayer.secondRestriction == type.secondRestriction
            ) {
                remove[index++] = prayer
                continue
            }
            for (bonus in prayer.bonuses) {
                for (other in type.bonuses) {
                    val skill = bonus.skillId
                    val otherSkill = other.skillId
                    if (otherSkill == skill ||
                        (skill == Skills.STRENGTH || skill == Skills.ATTACK) && (otherSkill == Skills.MAGIC || otherSkill == Skills.RANGE) ||
                        (skill == Skills.RANGE || skill == Skills.MAGIC) && (otherSkill == Skills.ATTACK || otherSkill == Skills.STRENGTH) ||
                        (skill == Skills.DEFENCE && otherSkill == Skills.DEFENCE)
                    ) {
                        remove[index++] = prayer
                    }
                }
            }
        }
        for (i in 0 until index) {
            remove[i]!!.toggle(player, false)
        }
    }

    /**
     * Updates the player's overhead prayer icon when an icon is available.
     */
    fun iconify(player: Player, icon: Int): Boolean {
        if (icon == -1) return false
        player.appearance.headIcon = icon
        player.appearance.sync()
        return false
    }

    /**
     * Restores the remaining overhead icon after a prayer is deactivated.
     */
    fun findNextIcon(player: Player) {
        if (!hasIcon(player)) {
            player.appearance.headIcon = -1
            player.appearance.sync()
        }
        if ((this == PROTECT_FROM_MELEE || this == PROTECT_FROM_MISSILES || this == PROTECT_FROM_MAGIC) && player.prayer[PROTECT_FROM_SUMMONING]) {
            iconify(player, 7)
        } else if (this == PROTECT_FROM_SUMMONING) {
            for (type in player.prayer.active) {
                iconify(player, getIcon(player, type))
            }
            if (player.appearance.headIcon == 7) {
                player.appearance.headIcon = -1
                player.appearance.sync()
            }
        }
    }

    /**
     * Resolves the overhead icon, including combined protection prayers.
     */
    fun getIcon(player: Player, type: PrayerType): Int {
        val active = player.prayer.active
        return when (type) {
            REDEMPTION -> 5
            RETRIBUTION -> 3
            SMITE -> 4
            PROTECT_FROM_MAGIC -> if (PROTECT_FROM_SUMMONING in active) 10 else 2
            PROTECT_FROM_MELEE -> if (PROTECT_FROM_SUMMONING in active) 8 else 0
            PROTECT_FROM_MISSILES -> if (PROTECT_FROM_SUMMONING in active) 9 else 1
            PROTECT_FROM_SUMMONING -> when {
                PROTECT_FROM_MELEE in active -> 8
                PROTECT_FROM_MISSILES in active -> 9
                PROTECT_FROM_MAGIC in active -> 10
                else -> 7
            }
            else -> -1
        }
    }

    /**
     * Checks whether any active prayer supplies an overhead icon.
     */
    fun hasIcon(player: Player): Boolean = player.prayer.active.any { getIcon(player, it) != -1 }

    companion object {
        private val TYPES = values()
        private val BY_BUTTON = TYPES.reversed().associateBy { it.button }

        /**
         * Returns the prayer for a slot in revision 578 cache enum_2279.
         */
        @JvmStatic
        fun fromSlot(slot: Int): PrayerType? = when (slot) {
            0 -> THICK_SKIN
            1 -> BURST_OF_STRENGTH
            2 -> CLARITY_OF_THOUGHT
            3 -> SHARP_EYE
            4 -> MYSTIC_WILL
            5 -> ROCK_SKIN
            6 -> SUPERHUMAN_STRENGTH
            7 -> IMPROVED_REFLEXES
            8 -> RAPID_RESTORE
            9 -> RAPID_HEAL
            10 -> PROTECT_ITEMS
            11 -> HAWK_EYE
            12 -> MYSTIC_LORE
            13 -> STEEL_SKIN
            14 -> ULTIMATE_STRENGTH
            15 -> INCREDIBLE_REFLEXES
            16 -> PROTECT_FROM_SUMMONING
            17 -> PROTECT_FROM_MAGIC
            18 -> PROTECT_FROM_MISSILES
            19 -> PROTECT_FROM_MELEE
            20 -> EAGLE_EYE
            21 -> MYSTIC_MIGHT
            22 -> RETRIBUTION
            23 -> REDEMPTION
            24 -> SMITE
            25 -> CHIVALRY
            26 -> PIETY
            else -> null
        }

        /**
         * Returns the prayer associated with the legacy button ID.
         */
        @JvmStatic
        fun get(button: Int): PrayerType? = BY_BUTTON[button]

        /**
         * Returns prayers providing Attack or Strength bonuses.
         */
        @JvmStatic
        fun getMeleeTypes(): Array<PrayerType?> = getByBonus(Skills.ATTACK, Skills.STRENGTH)

        /**
         * Returns prayers providing Ranged bonuses.
         */
        @JvmStatic
        fun getRangeTypes(): Array<PrayerType?> = getByBonus(Skills.RANGE)

        /**
         * Returns prayers providing Magic bonuses.
         */
        @JvmStatic
        fun getMagicTypes(): Array<PrayerType?> = getByBonus(Skills.MAGIC)

        /**
         * Returns matching prayers in enum order, retaining the legacy fixed-size
         * array, repeated matches and null padding.
         */
        @JvmStatic
        fun getByBonus(vararg ids: Int): Array<PrayerType?> {
            val types = arrayOfNulls<PrayerType>(TYPES.size)
            var count = 0
            for (type in TYPES) {
                for (bonus in type.bonuses) {
                    for (id in ids) {
                        if (id == bonus.skillId) types[count++] = type
                    }
                }
            }
            return types
        }
    }
}
