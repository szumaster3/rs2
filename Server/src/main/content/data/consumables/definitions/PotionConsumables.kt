package content.data.consumables.definitions

import content.data.consumables.effects.*
import core.game.consumable.*
import core.game.node.entity.skill.Skills
import core.tools.minutesToTicks
import core.tools.secondsToTicks
import shared.consts.Items

/**
 * Potion consumable definitions.
 */
internal enum class PotionConsumables(val consumable: Consumable) {
    RECOVER_SPECIAL(RecoverSpecialPotion(intArrayOf(Items.RECOVER_SPECIAL_4_15300, Items.RECOVER_SPECIAL_3_15301, Items.RECOVER_SPECIAL_2_15302, Items.RECOVER_SPECIAL_1_15303))),
    SUPER_ANTIFIRE(Potion(intArrayOf(Items.SUPER_ANTIFIRE_4_15304, Items.SUPER_ANTIFIRE_3_15305, Items.SUPER_ANTIFIRE_2_15306, Items.SUPER_ANTIFIRE_1_15307), AddTimerEffect("dragonfire:immunity", 600, true, true))),
    EXTREME_ATTACK(ExtremePotion(intArrayOf(Items.EXTREME_ATTACK_4_15308, Items.EXTREME_ATTACK_3_15309, Items.EXTREME_ATTACK_2_15310, Items.EXTREME_ATTACK_1_15311), extremeBoosts[0])),
    EXTREME_STRENGTH(ExtremePotion(intArrayOf(Items.EXTREME_STRENGTH_4_15312, Items.EXTREME_STRENGTH_3_15313, Items.EXTREME_STRENGTH_2_15314, Items.EXTREME_STRENGTH_1_15315), extremeBoosts[1])),
    EXTREME_DEFENCE(ExtremePotion(intArrayOf(Items.EXTREME_DEFENCE_4_15316, Items.EXTREME_DEFENCE_3_15317, Items.EXTREME_DEFENCE_2_15318, Items.EXTREME_DEFENCE_1_15319), extremeBoosts[2])),
    EXTREME_MAGIC(ExtremePotion(intArrayOf(Items.EXTREME_MAGIC_4_15320, Items.EXTREME_MAGIC_3_15321, Items.EXTREME_MAGIC_2_15322, Items.EXTREME_MAGIC_1_15323), extremeBoosts[3])),
    EXTREME_RANGING(ExtremePotion(intArrayOf(Items.EXTREME_RANGING_4_15324, Items.EXTREME_RANGING_3_15325, Items.EXTREME_RANGING_2_15326, Items.EXTREME_RANGING_1_15327), extremeBoosts[4])),
    SUPER_PRAYER(Potion(intArrayOf(Items.SUPER_PRAYER_4_15328, Items.SUPER_PRAYER_3_15329, Items.SUPER_PRAYER_2_15330, Items.SUPER_PRAYER_1_15331), PrayerEffect(7.0, 0.35))),
    OVERLOAD(ExtremePotion(intArrayOf(Items.OVERLOAD_4_15332, Items.OVERLOAD_3_15333, Items.OVERLOAD_2_15334, Items.OVERLOAD_1_15335), OverloadEffect())),
    MAGIC_ESSENCE(Potion(intArrayOf(Items.MAGIC_ESSENCE_4_9021, Items.MAGIC_ESSENCE_3_9022, Items.MAGIC_ESSENCE_2_9023, Items.MAGIC_ESSENCE_1_9024), SkillEffect(Skills.MAGIC, 3.0, 0.0))),
    STRENGTH(Potion(intArrayOf(Items.STRENGTH_POTION_4_113, Items.STRENGTH_POTION_3_115, Items.STRENGTH_POTION_2_117, Items.STRENGTH_POTION_1_119), SkillEffect(Skills.STRENGTH, 3.0, 0.1))),
    ATTACK(Potion(intArrayOf(Items.ATTACK_POTION_4_2428, Items.ATTACK_POTION_3_121, Items.ATTACK_POTION_2_123, Items.ATTACK_POTION_1_125), SkillEffect(Skills.ATTACK, 3.0, 0.1))),
    DEFENCE(Potion(intArrayOf(Items.DEFENCE_POTION_4_2432, Items.DEFENCE_POTION_3_133, Items.DEFENCE_POTION_2_135, Items.DEFENCE_POTION_1_137), SkillEffect(Skills.DEFENCE, 3.0, 0.1))),
    RANGING(Potion(intArrayOf(Items.RANGING_POTION_4_2444, Items.RANGING_POTION_3_169, Items.RANGING_POTION_2_171, Items.RANGING_POTION_1_173), SkillEffect(Skills.RANGE, 4.0, 0.1))),
    MAGIC(Potion(intArrayOf(Items.MAGIC_POTION_4_3040, Items.MAGIC_POTION_3_3042, Items.MAGIC_POTION_2_3044, Items.MAGIC_POTION_1_3046), SkillEffect(Skills.MAGIC, 4.0, 0.1))),
    SUPER_STRENGTH(Potion(intArrayOf(Items.SUPER_STRENGTH_4_2440, Items.SUPER_STRENGTH_3_157, Items.SUPER_STRENGTH_2_159, Items.SUPER_STRENGTH_1_161), SkillEffect(Skills.STRENGTH, 5.0, 0.15))),
    SUPER_ATTACK(Potion(intArrayOf(Items.SUPER_ATTACK_4_2436, Items.SUPER_ATTACK_3_145, Items.SUPER_ATTACK_2_147, Items.SUPER_ATTACK_1_149), SkillEffect(Skills.ATTACK, 5.0, 0.15))),
    SUPER_DEFENCE(Potion(intArrayOf(Items.SUPER_DEFENCE_4_2442, Items.SUPER_DEFENCE_3_163, Items.SUPER_DEFENCE_2_165, Items.SUPER_DEFENCE_1_167), SkillEffect(Skills.DEFENCE, 5.0, 0.15))),
    ANTIPOISON(Potion(intArrayOf(Items.ANTIPOISON_4_2446, Items.ANTIPOISON_3_175, Items.ANTIPOISON_2_177, Items.ANTIPOISON_1_179), AddTimerEffect("poison:immunity", secondsToTicks(90)))),
    ANTIPOISON_(Potion(intArrayOf(Items.ANTIPOISON_PLUS_4_5943, Items.ANTIPOISON_PLUS_3_5945, Items.ANTIPOISON_PLUS_2_5947, Items.ANTIPOISON_PLUS_1_5949), AddTimerEffect("poison:immunity", minutesToTicks(9)))),
    ANTIPOISON__(Potion(intArrayOf(Items.ANTIPOISON_PLUS_PLUS_4_5952, Items.ANTIPOISON_PLUS_PLUS_3_5954, Items.ANTIPOISON_PLUS_PLUS_2_5956, Items.ANTIPOISON_PLUS_PLUS_1_5958), AddTimerEffect("poison:immunity", minutesToTicks(12)))),
    SUPER_ANTIP(Potion(intArrayOf(Items.SUPER_ANTIPOISON_4_2448, Items.SUPER_ANTIPOISON_3_181, Items.SUPER_ANTIPOISON_2_183, Items.SUPER_ANTIPOISON_1_185), AddTimerEffect("poison:immunity", minutesToTicks(6)))),
    RELICYM(Potion(intArrayOf(Items.RELICYMS_BALM_4_4842, Items.RELICYMS_BALM_3_4844, Items.RELICYMS_BALM_2_4846, Items.RELICYMS_BALM_1_4848), MultiEffect(CureDiseaseEffect()))),
    AGILITY(Potion(intArrayOf(Items.AGILITY_POTION_4_3032, Items.AGILITY_POTION_3_3034, Items.AGILITY_POTION_2_3036, Items.AGILITY_POTION_1_3038), SkillEffect(Skills.AGILITY, 3.0, 0.0))),
    HUNTER(Potion(intArrayOf(Items.HUNTER_POTION_4_9998, Items.HUNTER_POTION_3_10000, Items.HUNTER_POTION_2_10002, Items.HUNTER_POTION_1_10004), SkillEffect(Skills.HUNTER, 3.0, 0.0))),
    RESTORE(Potion(intArrayOf(Items.RESTORE_POTION_4_2430, Items.RESTORE_POTION_3_127, Items.RESTORE_POTION_2_129, Items.RESTORE_POTION_1_131), RestoreEffect(10.0, 0.3))),
    SARA_BREW(Potion(intArrayOf(Items.SARADOMIN_BREW_4_6685, Items.SARADOMIN_BREW_3_6687, Items.SARADOMIN_BREW_2_6689, Items.SARADOMIN_BREW_1_6691), MultiEffect(PercentHeal(0, 0.15), SkillEffect(Skills.ATTACK, 0.0, -0.10), SkillEffect(Skills.STRENGTH, 0.0, -0.10), SkillEffect(Skills.MAGIC, 0.0, -0.10), SkillEffect(Skills.RANGE, 0.0, -0.10), SkillEffect(Skills.DEFENCE, 0.0, 0.25)), "You drink some of the foul liquid.")),
    SUMMONING(Potion(intArrayOf(Items.SUMMONING_POTION_4_12140, Items.SUMMONING_POTION_3_12142, Items.SUMMONING_POTION_2_12144, Items.SUMMONING_POTION_1_12146), MultiEffect(RestoreSummoningSpecial(), SummoningEffect(7.0, 0.25)))),
    COMBAT(Potion(intArrayOf(Items.COMBAT_POTION_4_9739, Items.COMBAT_POTION_3_9741, Items.COMBAT_POTION_2_9743, Items.COMBAT_POTION_1_9745), MultiEffect(SkillEffect(Skills.STRENGTH, 3.0, 0.1), SkillEffect(Skills.ATTACK, 3.0, 0.1)))),
    ENERGY(Potion(intArrayOf(Items.ENERGY_POTION_4_3008, Items.ENERGY_POTION_3_3010, Items.ENERGY_POTION_2_3012, Items.ENERGY_POTION_1_3014), MultiEffect(EnergyEffect(10)))),
    FISHING(Potion(intArrayOf(Items.FISHING_POTION_4_2438, Items.FISHING_POTION_3_151, Items.FISHING_POTION_2_153, Items.FISHING_POTION_1_155), SkillEffect(Skills.FISHING, 3.0, 0.0))),
    CRAFTING(Potion(intArrayOf(Items.CRAFTING_POTION_4_14838, Items.CRAFTING_POTION_3_14840, Items.CRAFTING_POTION_2_14842, Items.CRAFTING_POTION_1_14844), SkillEffect(Skills.CRAFTING, 3.0, 0.0))),
    FLETCHING(Potion(intArrayOf(Items.FLETCHING_POTION_4_14846, Items.FLETCHING_POTION_3_14848, Items.FLETCHING_POTION_2_14850, Items.FLETCHING_POTION_1_14852), SkillEffect(Skills.FLETCHING, 3.0, 0.0))),
    PRAYER(Potion(intArrayOf(Items.PRAYER_POTION_4_2434, Items.PRAYER_POTION_3_139, Items.PRAYER_POTION_2_141, Items.PRAYER_POTION_1_143), PrayerEffect(7.0, 0.25))),
    SUPER_RESTO(Potion(intArrayOf(Items.SUPER_RESTORE_4_3024, Items.SUPER_RESTORE_3_3026, Items.SUPER_RESTORE_2_3028, Items.SUPER_RESTORE_1_3030), MultiEffect(RestoreEffect(8.0, 0.25, true), PrayerEffect(8.0, 0.25), SummoningEffect(8.0, 0.25)))),
    ZAMMY_BREW(Potion(intArrayOf(Items.ZAMORAK_BREW_4_2450, Items.ZAMORAK_BREW_3_189, Items.ZAMORAK_BREW_2_191, Items.ZAMORAK_BREW_1_193), MultiEffect(DamageEffect(10.0, true), SkillEffect(Skills.ATTACK, 0.0, 0.25), SkillEffect(Skills.STRENGTH, 0.0, 0.15), SkillEffect(Skills.DEFENCE, 0.0, -0.1), RandomPrayerEffect(0, 10)))),
    ANTIFIRE(Potion(intArrayOf(Items.ANTIFIRE_4_2452, Items.ANTIFIRE_3_2454, Items.ANTIFIRE_2_2456, Items.ANTIFIRE_1_2458), AddTimerEffect("dragonfire:immunity", 600, true))),
    GUTH_REST(Potion(intArrayOf(Items.GUTHIX_REST_4_4417, Items.GUTHIX_REST_3_4419, Items.GUTHIX_REST_2_4421, Items.GUTHIX_REST_1_4423), GuthixRestEffect())),
    MAGIC_ESS(Potion(intArrayOf(Items.MAGIC_ESS_MIX_2_11489, Items.MAGIC_ESS_MIX_1_11491), SkillEffect(Skills.MAGIC, 3.0, 0.0))),
    SANFEW(Potion(intArrayOf(Items.SANFEW_SERUM_4_10925, Items.SANFEW_SERUM_3_10927, Items.SANFEW_SERUM_2_10929, Items.SANFEW_SERUM_1_10931), MultiEffect(RestoreEffect(8.0, 0.25, true), AddTimerEffect("poison:immunity", secondsToTicks(90), RemoveTimerEffect("disease"))))),
    SUPER_ENERGY(Potion(intArrayOf(Items.SUPER_ENERGY_4_3016, Items.SUPER_ENERGY_3_3018, Items.SUPER_ENERGY_2_3020, Items.SUPER_ENERGY_1_3022), EnergyEffect(20))),
    SC_PRAYER(Potion(intArrayOf(Items.PRAYER_POTION_5_14207, Items.PRAYER_POTION_4_14209, Items.PRAYER_POTION_3_14211, Items.PRAYER_POTION_2_14213, Items.PRAYER_POTION_1_14215), PrayerEffect(7.0, 0.25))),
    SC_ENERGY(Potion(intArrayOf(Items.ENERGY_POTION_5_14217, Items.ENERGY_POTION_4_14219, Items.ENERGY_POTION_3_14221, Items.ENERGY_POTION_2_14223, Items.ENERGY_POTION_1_14225), EnergyEffect(20))),
    SC_ATTACK(Potion(intArrayOf(Items.SUPER_ATTACK_5_14227, Items.SUPER_ATTACK_4_14229, Items.SUPER_ATTACK_3_14231, Items.SUPER_ATTACK_2_14233, Items.SUPER_ATTACK_1_14235), SkillEffect(Skills.ATTACK, 3.0, 0.2))),
    SC_STRENGTH(Potion(intArrayOf(Items.SUPER_STRENGTH_5_14237, Items.SUPER_STRENGTH_4_14239, Items.SUPER_STRENGTH_3_14241, Items.SUPER_STRENGTH_2_14243, Items.SUPER_STRENGTH_1_14245), SkillEffect(Skills.STRENGTH, 3.0, 0.2))),
    SC_RANGE(Potion(intArrayOf(Items.RANGING_POTION_5_14247, Items.RANGING_POTION_4_14249, Items.RANGING_POTION_3_14251, Items.RANGING_POTION_2_14253, Items.RANGING_POTION_1_14255), SkillEffect(Skills.RANGE, 3.0, 0.1))),
    SC_DEFENCE(Potion(intArrayOf(Items.DEFENCE_POTION_5_14257, Items.DEFENCE_POTION_4_14259, Items.DEFENCE_POTION_3_14261, Items.DEFENCE_POTION_2_14263, Items.DEFENCE_POTION_1_14265), SkillEffect(Skills.DEFENCE, 3.0, 0.1))),
    SC_MAGIC(Potion(intArrayOf(Items.MAGIC_POTION_5_14267, Items.MAGIC_POTION_4_14269, Items.MAGIC_POTION_3_14271, Items.MAGIC_POTION_2_14273, Items.MAGIC_POTION_1_14275), SkillEffect(Skills.MAGIC, 3.0, 0.1))),
    SC_SUMMONING(Potion(intArrayOf(Items.SUMMONING_POTION_5_14277, Items.SUMMONING_POTION_4_14279, Items.SUMMONING_POTION_3_14281, Items.SUMMONING_POTION_2_14283, Items.SUMMONING_POTION_1_14285), SummoningEffect(7.0, 0.25)));
}
