package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.RegionManager.getLocalEntitys
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

@Initializable
class SpiritKalphiteNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_KALPHITE_6994) :
    BurdenBeast(owner, id, 2200, Items.SPIRIT_KALPHITE_POUCH_12063, 6, 6, WeaponInterface.STYLE_DEFENSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return SpiritKalphiteNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (!isOwnerAttackable) {
            return false
        }
        val entitys = getLocalEntitys(owner, 6)
        visualize(Animation.create(Animations.LORE_KALPHITE_SANDSTORM_8517), Graphics.create(Gfx.LORE_WOLF_HOWL_SPOT_2_1350))
        Pulser.submit(object : Pulse(1, owner) {
            override fun pulse(): Boolean {
                var count = 0
                for (entity in entitys) {
                    if (count > 5) {
                        return true
                    }
                    if (!canCombatSpecial(entity)) {
                        continue
                    }
                    Projectile.magic(this@SpiritKalphiteNPC, entity, 1349, 40, 36, 50, 5).send()
                    sendFamiliarHit(entity, 20)
                    count++
                }
                return true
            }
        })
        return false
    }

    public override fun getText(): String {
        return "Hsssss!"
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_KALPHITE_6994, NPCs.LORE_KALPHITE_COMBAT_6995)
    }
}
