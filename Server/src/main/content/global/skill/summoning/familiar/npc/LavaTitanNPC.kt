package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillBonus
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Aero
 */
@Initializable
class LavaTitanNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_LAVA_TITAN_7341) :
    Familiar(owner, id, 6100, Items.LAVA_TITAN_POUCH_12788, 4, WeaponInterface.STYLE_AGGRESSIVE) {

    init {
        boosts.add(SkillBonus(Skills.MINING, 10.0))
        boosts.add(SkillBonus(Skills.FIREMAKING, 10.0))
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return LavaTitanNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        faceTemporary(target, 2)
        visualize(Animation.create(Animations.LORE_LAVA_TYTN_OBSIDIAN_THUNDER_7986), Graphics.create(Gfx.LORE_LAVA_TYTN_OB_THUNDER_SPOT_1492))
        projectile(target, Gfx.LORE_LAVA_TYTN_OB_THUNDER_PROJ_1493)
        val maxHit = CombatStyle.MAGIC.swingHandler.calculateHit(this, target, 1.0).coerceAtLeast(1)
        sendFamiliarHit(target, maxHit, Graphics.create(Gfx.LORE_LAVA_TYTN_OB_THUNDER_IMPACT_1494), CombatStyle.MAGIC) {
            if (target is Player) target.settings.specialEnergy = (target.settings.specialEnergy - 10).coerceAtLeast(0)
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_LAVA_TITAN_7341, NPCs.LORE_LAVA_TITAN_COMBAT_7342)
    }
}
