package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.SummoningScroll
import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.sendMessage
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.LogType
import core.game.node.entity.player.info.PlayerMonitor.log
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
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
class PackYakNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_PACK_YAK_6873) :
    BurdenBeast(owner, id, 5800, Items.PACK_YAK_POUCH_12093, 12, 30, WeaponInterface.STYLE_AGGRESSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return PackYakNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val player = owner ?: return false
        val selected = special.item ?: return false
        val slot = selected.index
        if (player.inventory[slot] !== selected) return false
        val item = Item(selected.id, 1, selected.charge)

        if (item.id == SummoningScroll.WINTER_STORAGE_SCROLL.itemId) {
            return false
        }

        if (!item.definition.getConfiguration(ItemConfigParser.BANKABLE, true)) {
            sendMessage(player, "A magical force prevents you from banking this item.")
            return false
        }

        val bankItem = if (!item.definition.isUnnoted) {
            Item(item.noteChange, 1, item.charge).takeIf { it.definition.isUnnoted } ?: item
        } else {
            item
        }
        if (!player.bank.hasSpaceFor(bankItem)) {
            sendMessage(player, "The pack yak can't send that item to your bank.")
            return false
        }
        if (!player.inventory.remove(item, slot, false)) return false
        if (!player.bank.add(bankItem, false)) {
            if (!player.inventory.add(item, false, slot)) {
                log(player, LogType.DUPE_ALERT, "Failed to restore an item after Winter Storage was rejected")
                core.game.node.item.GroundItemManager.create(item, player)
            }
            player.inventory.update()
            sendMessage(player, "The pack yak can't send that item to your bank.")
            return false
        }
        player.inventory.update()
        player.bank.update()
        player.dialogueInterpreter.close()
        graphics(Graphics.create(Gfx.LORE_WINTER_STORAGE_SPOT_1358))
        sendMessage(player, "The pack yak has sent an item to your bank.")
        return true
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation.create(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics.create(Gfx.LORE_HUMAN_ANIMAL_SPECIAL_SPOT_1316))
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_PACK_YAK_6873, NPCs.LORE_PACK_YAK_COMBAT_6874)
    }

    override fun getText(): String {
        return "Baroo!"
    }
}
