package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.Entity
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations

/**
 * @author Aero
 */
@Initializable
class SpiritJellyNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_JELLY_6992) :
    Familiar(owner, id, 4300, Items.SPIRIT_JELLY_POUCH_12027, 6, WeaponInterface.STYLE_AGGRESSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return SpiritJellyNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        faceTemporary(target, 2)
        sendFamiliarHit(target, 13)
        animate(Animation.create(Animations.JELLY_UPDATE_WALK_8575))
        Projectile.magic(this, target, 1360, 40, 36, 51, 10).send()
        target.getSkills().updateLevel(Skills.ATTACK, -3, target.getSkills().getStaticLevel(Skills.ATTACK) - 3)
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_JELLY_6992, NPCs.LORE_JELLY_COMBAT_6993)
    }
}
