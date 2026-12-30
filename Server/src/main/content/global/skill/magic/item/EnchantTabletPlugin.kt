package content.global.skill.magic.item

import content.global.skill.magic.spells.modern.EnchantSpellEffect
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Sounds

class EnchantTabletPlugin : InteractionListener {

    override fun defineListeners() {
        for ((tablet, itemsMap) in Enchantments.BY_TABLET) {
            onUseWith(IntType.ITEM, tablet, *itemsMap.keys.toIntArray()) { player, used, with ->
                enchantItem(player, used.asItem(), with.asItem())
                return@onUseWith true
            }

            on(tablet, IntType.ITEM, "break") { player, node ->
                val item = node.asItem()

                val target = player.inventory.toArray()
                    .firstOrNull { it != null && itemsMap.containsKey(it.id) }

                if (target != null) {
                    enchantItem(player, item, target)
                } else if (inventoryTransaction(player) {
                        removeFromSlot(item)
                    }
                ) {
                    playAudio(player, Sounds.POH_TABLET_BREAK_979)
                    animate(player, Animations.POH_SMASH_MAGIC_TABLET_4069)
                }

                return@on true
            }
        }
    }

    private fun enchantItem(player: Player, tablet: Item, target: Item) {
        val itemsMap = Enchantments.BY_TABLET[tablet.id] ?: return
        val productId = itemsMap[target.id] ?: return
        val effect = EnchantSpellEffect.fromItemId(target.id)

        if (!inventoryTransaction(player) {
                removeFromSlot(tablet) &&
                        replaceItem(target, Item(productId))
            }
        ) {
            return
        }

        playAudio(player, Sounds.POH_TABLET_BREAK_979)
        animate(player, Animations.POH_SMASH_MAGIC_TABLET_4069)
        lock(player, 5)

        runTask(player, 3) {
            effect?.let {
                playAudio(player, it.sound)
                visualize(player, it.animation, Graphics(it.graphic, 92))
            }
        }
    }
}