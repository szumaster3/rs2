package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Aero
 */
@Initializable
class TalonBeastNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_NAIL_BEAST_7347) :
    Familiar(owner, id, 4900, Items.TALON_BEAST_POUCH_12794, 6, WeaponInterface.STYLE_AGGRESSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return TalonBeastNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        faceTemporary(target, 2)
        visualize(Animation.create(Animations.NAIL_BEAST_DEADLY_CLAW_8043), Graphics.create(Gfx.NAIL_BEAST_DEADLY_CLAW_SPOTANIM_1519))
        projectile(target, Gfx.NAIL_BEAST_DEADLY_CLAW_PROJANIM_1520)
        repeat(3) { sendFamiliarHit(target, 8, null, CombatStyle.MAGIC, null) }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_NAIL_BEAST_7347, NPCs.LORE_NAIL_BEAST_COMBAT_7348)
    }
}
