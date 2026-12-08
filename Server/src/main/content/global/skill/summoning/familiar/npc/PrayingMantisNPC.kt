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
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Aero
 */
@Initializable
class PrayingMantisNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_PRAYING_MANTIS_6798) :
    Familiar(owner, id, 6900, Items.PRAYING_MANTIS_POUCH_12011, 6, WeaponInterface.STYLE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return PrayingMantisNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        faceTemporary(target, 2)
        visualize(Animation.create(Animations.LORE_MANTIS_STRIKE_SPELL_8071), Graphics.create(Gfx.LORE_MANTIS_SPOT_ANIM_1379))
        projectile(target, Gfx.LORE_MANTIS_SPOT_ANIM_PROJECTILE_1380)
        val maxHit = CombatStyle.MAGIC.swingHandler.calculateHit(this, target, 1.0).coerceAtLeast(1)
        sendFamiliarHit(target, maxHit, null, CombatStyle.MAGIC) {
            target.walkingQueue.reset()
            target.locks.lockMovement(9)
            if (target is Player) target.skills.decrementPrayerPoints(target.skills.prayerPoints * 0.05)
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_PRAYING_MANTIS_6798, NPCs.LORE_PRAYING_MANTIS_COMBAT_6799)
    }
}
