package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.game.node.entity.Entity
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import kotlin.math.floor
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 * @author Vexia
 */
@Initializable
class EvilTurnipNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_TURNIP_6833) :
    Forager(owner, id, 3000, Items.EVIL_TURNIP_POUCH_12051, 6, WeaponInterface.STYLE_RANGE_ACCURATE, EVIL_TURNIP) {
    override fun construct(owner: Player, id: Int): Familiar {
        return EvilTurnipNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        val ticks = 2 + floor(getLocation().getDistance(target.location) * 0.5).toInt()
        getSkills().heal(2)
        faceTemporary(target, 2)
        sendFamiliarHit(target, 10)
        animate(Animation.create(Animations.LORE_TURNIP_FIREBREATH_ATTACK_8251))
        target.graphics(Graphics.create(Gfx.LORE_FIREBAT_LAVA_IMPACT_1_1329), ticks)
        target.getSkills().updateLevel(Skills.MAGIC, -1, 0)
        Projectile.magic(this, target, 1330, 40, 36, 51, 10).send()
        return true
    }

    override fun getRandom(): Int {
        return 20
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_TURNIP_6833, NPCs.LORE_TURNIP_COMBAT_6834)
    }

    companion object {
        private val EVIL_TURNIP = Item(Items.OBJ_2_3_EVIL_TURNIP_12136)
    }
}
