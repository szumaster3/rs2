package content.global.skill.summoning.familiar.npc

import content.global.skill.crafting.CraftingDefinition
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.api.asItem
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
 * @author Vexia
 */
@Initializable
class MagpieNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_MAGPIE_6824) :
    Forager(owner, id, 3400, Items.MAGPIE_POUCH_12041, 12, *ITEMS) {

    init {
        boosts.add(SkillBonus(Skills.THIEVING, 3.0))
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return MagpieNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        visualize(Animation.create(Animations.LORE_MAGPIE_SPECIAL_8020), Graphics.create(Gfx.LORE_MAGPIE_THIEVING_SPOT_1336))
        return true
    }

    override fun visualizeSpecialMove() {
        owner.getSkills().updateLevel(Skills.THIEVING, 2)
        owner.visualize(Animation(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics(Gfx.LORE_BOOST_RECEIVE_2_1296))
    }

    override fun getRandom(): Int {
        return 14
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_MAGPIE_6824)
    }

    companion object {
        private val ITEMS = arrayOf(
            CraftingDefinition.Gem.SAPPHIRE.uncut.asItem(),
            CraftingDefinition.Gem.EMERALD.uncut.asItem(),
            CraftingDefinition.Gem.RUBY.uncut.asItem(),
            CraftingDefinition.Gem.DIAMOND.uncut.asItem()
        )
    }
}
