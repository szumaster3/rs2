package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.world.map.RegionManager.getLocalEntitys
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Vexia
 * @author Aero
 */
@Initializable
class SpiritKalphiteNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_KALPHITE_6994) :
    BurdenBeast(owner, id, 2200, Items.SPIRIT_KALPHITE_POUCH_12063, 6, 6, WeaponInterface.STYLE_DEFENSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return SpiritKalphiteNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (!isOwnerAttackable) return false
        val targets = getLocalEntitys(owner, 6).asSequence()
            .filter { it !== this && it !== owner && canCombatSpecial(it, false) }
            .filter { properties.isMultiZone && it.properties.isMultiZone || it === properties.combatPulse.getVictim() || it === owner.properties.combatPulse.getVictim() || it.properties.combatPulse.getVictim() === owner }
            .take(5).toList()
        if (targets.isEmpty()) return false
        visualize(Animation.create(Animations.LORE_KALPHITE_SANDSTORM_8517), Graphics.create(Gfx.LORE_WOLF_HOWL_SPOT_2_1350))
        for (target in targets) {
            Projectile.magic(this, target, 1349, 40, 36, 50, 5).send()
            sendFamiliarHit(target, 2, null, CombatStyle.MAGIC, null)
        }
        return true
    }

    public override fun getText(): String {
        return "Hsssss!"
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_KALPHITE_6994, NPCs.LORE_KALPHITE_COMBAT_6995)
    }
}
