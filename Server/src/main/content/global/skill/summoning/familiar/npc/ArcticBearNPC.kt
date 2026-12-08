package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillBonus
import core.game.node.entity.skill.Skills
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 */
@Initializable
class ArcticBearNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_POLAR_BEAR_6839) :
    Familiar(owner, id, 2800, Items.ARCTIC_BEAR_POUCH_12057, 6, WeaponInterface.STYLE_CONTROLLED) {

    init {
        boosts.add(SkillBonus(Skills.HUNTER, 7.0))
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return ArcticBearNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        animate(Animation.create(Animations.BEAR_REWORK_CUB_ATTACK_4926))
        graphics(Graphics.create(Gfx.LORE_POLAR_BEAR_ARC_BLAST_SPOT_1405))
        val p = Projectile.magic(this, target, 1406, 40, 40, 1, 10)
        p.speed = 25
        p.send()
        sendFamiliarHit(target, 15, Graphics.create(Gfx.LORE_POLAR_BEAR_ARC_BLAST_IMPACT_1407))
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_POLAR_BEAR_6839, NPCs.LORE_POLAR_BEAR_COMBAT_6840)
    }
}
