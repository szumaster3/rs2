package content.global.skill.summoning.familiar.npc

import content.global.skill.farming.patch.FarmingPatch
import content.global.skill.farming.patch.PatchType
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.api.removeItem
import core.api.sendMessage
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import java.util.*

/**
 * @author Aero
 */
@Initializable
class GiantEntNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_ENT_6800) :
    Forager(owner, id, 4900, Items.GIANT_ENT_POUCH_12013, 6, WeaponInterface.STYLE_CONTROLLED, *ITEMS) {
    override fun construct(owner: Player, id: Int): Familiar {
        return GiantEntNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        val targets = mutableListOf(target)
        if (properties.isMultiZone && target.properties.isMultiZone) {
            targets.addAll(core.game.world.map.RegionManager.getLocalEntitys(target, 2).filter {
                it !== target && it.properties.isMultiZone && canCombatSpecial(it, false)
            }.take(2))
        }
        faceTemporary(target, 2)
        animate(Animation.create(Animations.LORE_ENT_NESTING_7858))
        for (victim in targets) {
            projectile(victim, Gfx.LORE_ENT_NESTING_PROJ_1362)
            sendFamiliarHit(victim, 11, Graphics.create(Gfx.LORE_ENT_NESTING_IMPACT_1363), CombatStyle.MAGIC) {
                if (RandomFunction.roll(10)) core.game.node.item.GroundItemManager.create(Item(Items.ACORN_5312), victim.location, owner)
            }
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_ENT_6800, NPCs.LORE_ENT_COMBAT_6801)
    }

    override fun configureFamiliar() {
        val handler = object : UseWithHandler(Items.PURE_ESSENCE_7936) {
            override fun newInstance(arg: Any?): Plugin<Any> = this

            override fun handle(event: NodeUsageEvent): Boolean {
                val player = event.player
                val familiar = event.usedWith as? GiantEntNPC ?: return false
                if (!player.familiarManager.isOwner(familiar) || !familiar.isActive || familiar.isInvisible) return true
                val runeType = if (RandomFunction.random(9) < 4) Items.EARTH_RUNE_557 else Items.NATURE_RUNE_561
                val runes = Item(runeType, 1)
                if (removeItem(player, Item(Items.PURE_ESSENCE_7936, 1))) {
                    player.lock(1)
                    player.inventory.add(runes)
                    sendMessage(player, String.format("The giant ent transmutes the pure essence into a %s.", runes.name.lowercase(Locale.getDefault())))
                }
                return true
            }
        }
        for (id in ids) UseWithHandler.addHandler(id, UseWithHandler.NPC_TYPE, handler)
    }


    fun modifyFarmingReward(fPatch: FarmingPatch, reward: Item) {
        val patchType = fPatch.type
        if (patchType == PatchType.FRUIT_TREE_PATCH || patchType == PatchType.BUSH_PATCH || patchType == PatchType.BELLADONNA_PATCH || patchType == PatchType.CACTUS_PATCH) {
            if (RandomFunction.roll(2)) {
                reward.amount *= 2
            }
        }
    }

    companion object {
        private val ITEMS = arrayOf(Item(Items.OAK_LOGS_1521))
    }
}
