package content.data.consumables.definitions

import content.data.consumables.effects.*
import core.game.consumable.*
import core.game.node.entity.skill.Skills
import core.tools.minutesToTicks
import core.tools.secondsToTicks
import shared.consts.Items

/**
 * Barbarian mix consumable definitions.
 */
internal enum class BarbarianMixConsumables(val consumable: Consumable) {
    PRAYERMIX(BarbarianMix(intArrayOf(Items.PRAYER_MIX_2_11465, Items.PRAYER_MIX_1_11467), MultiEffect(PrayerEffect(7.0, 0.25), HealingEffect(6)))),
    ZAMMY_MIX(BarbarianMix(intArrayOf(Items.ZAMORAK_MIX_2_11521, Items.ZAMORAK_MIX_1_11523), MultiEffect(DamageEffect(10.0, true), SkillEffect(Skills.ATTACK, 0.0, 0.15), SkillEffect(Skills.STRENGTH, 0.0, 0.25), SkillEffect(Skills.DEFENCE, 0.0, -0.1), RandomPrayerEffect(0, 10)))),
    ATT_MIX(BarbarianMix(intArrayOf(Items.ATTACK_MIX_2_11429, Items.ATTACK_MIX_1_11431), MultiEffect(SkillEffect(Skills.ATTACK, 3.0, 0.1), HealingEffect(3)))),
    ANTIP_MIX(BarbarianMix(intArrayOf(Items.ANTIPOISON_MIX_2_11433, Items.ANTIPOISON_MIX_1_11435), MultiEffect(AddTimerEffect("poison:immunity", secondsToTicks(90)), HealingEffect(3)))),
    RELIC_MIX(BarbarianMix(intArrayOf(Items.RELICYMS_MIX_2_11437, Items.RELICYMS_MIX_1_11439), MultiEffect(CureDiseaseEffect(), HealingEffect(3)))),
    STR_MIX(BarbarianMix(intArrayOf(Items.STRENGTH_MIX_2_11443, Items.STRENGTH_MIX_1_11441), MultiEffect(SkillEffect(Skills.STRENGTH, 3.0, 0.1), HealingEffect(3)))),
    RESTO_MIX(BarbarianMix(intArrayOf(Items.RESTORE_MIX_2_11449, Items.RESTORE_MIX_1_11451), MultiEffect(RestoreEffect(10.0, 0.3), HealingEffect(3)))),
    SUPER_RESTO_MIX(BarbarianMix(intArrayOf(Items.SUP_RESTORE_MIX_2_11493, Items.SUP_RESTORE_MIX_1_11495), MultiEffect(RestoreEffect(8.0, 0.25), PrayerEffect(8.0, 0.25), SummoningEffect(8.0, 0.25), HealingEffect(6)))),
    ENERGY_MIX(BarbarianMix(intArrayOf(Items.ENERGY_MIX_2_11453, Items.ENERGY_MIX_1_11455), MultiEffect(EnergyEffect(10), HealingEffect(6)))),
    DEF_MIX(BarbarianMix(intArrayOf(Items.DEFENCE_MIX_2_11457, Items.DEFENCE_MIX_1_11459), MultiEffect(SkillEffect(Skills.DEFENCE, 3.0, 0.1), HealingEffect(6)))),
    AGIL_MIX(BarbarianMix(intArrayOf(Items.AGILITY_MIX_2_11461, Items.AGILITY_MIX_1_11463), MultiEffect(SkillEffect(Skills.AGILITY, 3.0, 0.0), HealingEffect(6)))),
    COMBAT_MIX(BarbarianMix(intArrayOf(Items.COMBAT_MIX_2_11445, Items.COMBAT_MIX_1_11447), MultiEffect(SkillEffect(Skills.ATTACK, 3.0, 0.1), SkillEffect(Skills.STRENGTH, 3.0, 0.1), HealingEffect(6)))),
    SUPER_ATT_MIX(BarbarianMix(intArrayOf(Items.SUPERATTACK_MIX_2_11469, Items.SUPERATTACK_MIX_1_11471), MultiEffect(SkillEffect(Skills.ATTACK, 5.0, 0.15), HealingEffect(6)))),
    FISH_MIX(BarbarianMix(intArrayOf(Items.FISHING_MIX_2_11477, Items.FISHING_MIX_1_11479), MultiEffect(SkillEffect(Skills.FISHING, 3.0, 0.0), HealingEffect(6)))),
    SUPER_ENERGY_MIX(BarbarianMix(intArrayOf(Items.SUP_ENERGY_MIX_2_11481, Items.SUP_ENERGY_MIX_1_11483), MultiEffect(EnergyEffect(20), HealingEffect(6)))),
    HUNTING_MIX(BarbarianMix(intArrayOf(Items.HUNTING_MIX_2_11517, Items.HUNTING_MIX_1_11519), MultiEffect(SkillEffect(Skills.HUNTER, 3.0, 0.0), HealingEffect(6)))),
    SUPER_STR_MIX(BarbarianMix(intArrayOf(Items.SUP_STR_MIX_2_11485, Items.SUP_STR_MIX_1_11487), MultiEffect(SkillEffect(Skills.STRENGTH, 5.0, 0.15), HealingEffect(6)))),
    ANTIDOTE_PLUS_MIX(BarbarianMix(intArrayOf(Items.ANTIDOTE_PLUS_MIX_2_11501, Items.ANTIDOTE_PLUS_MIX_1_11503), MultiEffect(AddTimerEffect("poison:immunity", minutesToTicks(9)), RandomHealthEffect(3, 7)))),
    ANTIFIRE_MIX(BarbarianMix(intArrayOf(Items.ANTIFIRE_MIX_2_11505, Items.ANTIFIRE_MIX_1_11507), MultiEffect(AddTimerEffect("dragonfire:immunity", 600, true), RandomHealthEffect(3, 7)))),
    ANTIP_SUPERMIX(BarbarianMix(intArrayOf(Items.ANTI_P_SUPERMIX_2_11473, Items.ANTI_P_SUPERMIX_1_11475), MultiEffect(AddTimerEffect("poison:immunity", minutesToTicks(6)), RandomHealthEffect(3, 7))));
}
