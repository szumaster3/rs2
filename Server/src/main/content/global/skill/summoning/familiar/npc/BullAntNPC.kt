package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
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
class BullAntNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_GIANT_ANT_6867) :
    BurdenBeast(owner, id, 3000, Items.BULL_ANT_POUCH_12087, 12, 9, WeaponInterface.STYLE_CONTROLLED) {
    override fun construct(owner: Player, id: Int): Familiar {
        return BullAntNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (owner.settings.runEnergy >= 100) {
            owner.packetDispatch.sendMessage("You already have full run energy.")
            return false
        }
        val amount = owner.getSkills().getStaticLevel(Skills.AGILITY) / 2
        visualize(Animation.create(Animations.LORE_ANT_ATTACK_7896), Graphics.create(Gfx.LORE_ANT_UNBURDEN_SPOTANIM_1382))
        owner.settings.updateRunEnergy(-amount.toDouble())
        return true
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics(Gfx.LORE_BOOST_RECEIVE_2_1296))
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_GIANT_ANT_6867, NPCs.LORE_GIANT_ANT_COMBAT_6868)
    }
}
