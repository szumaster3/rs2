package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 * @author Vexia
 */
@Initializable
class VampireBatNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_VAMPIRE_BAT_6835) :
    Familiar(owner, id, 3300, Items.VAMPIRE_BAT_POUCH_12053, 4, WeaponInterface.STYLE_CONTROLLED) {
    override fun construct(owner: Player, id: Int): Familiar {
        return VampireBatNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        } else {
            if (RandomFunction.random(10) < 4) {
                owner.getSkills().heal(2)
            }
            visualize(Animation.create(Animations.LORE_BAT_ATTACK_8275), Graphics.create(Gfx.LORE_VAMPIRE_BAT_SPOT_1323))
            target.impactHandler.manualHit(this, RandomFunction.random(12), HitsplatType.NORMAL)
            return true
        }
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_VAMPIRE_BAT_6835, NPCs.LORE_VAMPIRE_BAT_COMBAT_6836)
    }

}
