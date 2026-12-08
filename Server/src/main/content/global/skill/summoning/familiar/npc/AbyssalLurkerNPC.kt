package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.sendMessage
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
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
class AbyssalLurkerNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_ABYSSAL_LURKER_6820) :
    BurdenBeast(owner, id, 4100, Items.ABYSSAL_LURKER_POUCH_12037, 3, 7, WeaponInterface.STYLE_CAST) {
    override fun construct(owner: Player, id: Int): Familiar {
        return AbyssalLurkerNPC(owner, id)
    }

    override fun isAllowed(owner: Player, item: Item): Boolean {
        if (item.id != Items.RUNE_ESSENCE_1436 && item.id != Items.PURE_ESSENCE_7936) {
            sendMessage(owner, "Your familiar can only hold unnoted essence.")
            return false
        }
        return super.isAllowed(owner, item)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        visualize(Animation.create(Animations.LORE_ABYSSAL_CRANE_SPECIAL_7682), Graphics.create(Gfx.WC_UPDATE09_WOODCUTTING_CHIPPINGS_SPOTANIM_0))
        owner.getSkills().updateLevel(Skills.AGILITY, 4)
        owner.getSkills().updateLevel(Skills.THIEVING, 4)
        return true
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics(Gfx.LORE_BOOST_RECEIVE_2_1296))
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_ABYSSAL_LURKER_6820, NPCs.LORE_ABYSSAL_LURKER_COMBAT_6821)
    }
}
