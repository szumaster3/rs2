package content.global.skill.magic.spells.modern

import content.global.skill.magic.spells.SpellProjectile
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.combat.spell.SpellType
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Items

@Initializable
class ModernElementalSpell private constructor(val def: ElementalSpellDefinition) :
    CombatSpell(
        def.type,
        SpellBook.MODERN,
        def.level,
        def.xp,
        def.sound,
        def.sound + 1,
        SpellProjectile.ANIMATION,
        def.start,
        def.projectile,
        def.end,
        *def.runes
    ) {
    constructor() : this(ElementalSpellDefinition.AIR_STRIKE)

    override fun getMaximumImpact(entity: Entity, victim: Entity, state: BattleState): Int {
        val base = when (def.element) {
            ElementalSpellDefinition.Element.AIR    -> def.type.getImpactAmount(entity, victim, 1)
            ElementalSpellDefinition.Element.WATER  -> def.type.getImpactAmount(entity, victim, 2)
            ElementalSpellDefinition.Element.EARTH  -> def.type.getImpactAmount(entity, victim, 3)
            ElementalSpellDefinition.Element.FIRE   -> def.type.getImpactAmount(entity, victim, 4)
        }
        if (def.type != SpellType.SURGE || entity !is Player) return base

        val boostedLevels = (entity.skills.getLevel(Skills.MAGIC, true) - entity.skills.getStaticLevel(Skills.MAGIC)).coerceAtLeast(0)
        val weapon = entity.equipment[EquipmentContainer.SLOT_WEAPON]
        val weaponId = weapon?.let { if (it.definition.lendTemplateId != -1) it.definition.lendId else it.id }
        val staffBonus = if (weaponId != null && weaponId in DAMAGE_BOOSTING_STAVES) 10 else 0
        return base * (100 + 3 * boostedLevels) * (100 + staffBonus) / 10_000
    }

    override fun newInstance(type: SpellType?): Plugin<SpellType?> {
        ElementalSpellDefinition.values().forEach {
            SpellBook.MODERN.register(it.button, ModernElementalSpell(it))
        }
        return this
    }

    companion object {
        /**
         * Staves that increase magic damage by ten percent.
         */
        private val DAMAGE_BOOSTING_STAVES = setOf(
            Items.ANCIENT_STAFF_4675,
            Items.MASTER_WAND_6914,
            Items.VOID_KNIGHT_MACE_8841,
            Items.AHRIMS_STAFF_4710,
            Items.AHRIMS_STAFF_100_4862,
            Items.AHRIMS_STAFF_75_4863,
            Items.AHRIMS_STAFF_50_4864,
            Items.AHRIMS_STAFF_25_4865,
            Items.ZURIELS_STAFF_13867,
            Items.ZURIELS_STAFF_DEG_13869,
            Items.CORRUPT_ZURIELS_STAFF_13941,
            Items.CORRUPT_ZURIELS_STAFF_DEG_13943,
        )
    }
}
