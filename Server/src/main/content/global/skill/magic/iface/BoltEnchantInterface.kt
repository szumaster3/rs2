package content.global.skill.magic.iface

import content.global.skill.magic.SpellUtils
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.spell.Runes
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds

/**
 * Represents the bolt enchant interface.
 * @author Emperor, SonicForce41
 */
class BoltEnchantInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.XBOWS_ENCHANT_BOLT_432) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // interface_432 labels each static slot Enchant and supplies the rune costs through xbows_init.
            val bolts = Bolts.boltMap[button] ?: return@onNative false
            if (!player.interfaceManager.close()) return@onNative true

            queueScript(player, 1, QueueStrength.SOFT) {
                if (getStatLevel(player, Skills.MAGIC) < bolts.level) {
                    sendMessage(player, "You need a level of ${bolts.level} to cast this spell.")
                    return@queueScript stopExecuting(player)
                }

                val owned = amountInInventory(player, bolts.bolt)
                val count = minOf(owned, 10)
                if (count == 0) {
                    sendMessage(player, "You don't have any bolts to enchant.")
                    return@queueScript stopExecuting(player)
                }
                val enchanted = Item(bolts.enchanted, count)
                if (owned > count && !hasSpaceFor(player, enchanted)) {
                    sendMessage(player, "Not enough space in your inventory.")
                    return@queueScript stopExecuting(player)
                }

                val runes = mutableListOf<Item?>()
                if (!bolts.runes.all { SpellUtils.hasRune(player, it, runes, message = true) }) {
                    return@queueScript stopExecuting(player)
                }
                val inputs = (runes.filterNotNull() + Item(bolts.bolt, count)).toTypedArray()
                if (!player.inventory.containsItems(*inputs) || !player.inventory.remove(*inputs)) {
                    return@queueScript stopExecuting(player)
                }

                visualize(player, Animations.HUMAN_XBOW_ENCHANT_ARROWTIP_4462, 759)
                addItemOrDrop(player, enchanted.id, enchanted.amount)
                rewardXP(player, Skills.MAGIC, bolts.exp)
                playAudio(player, Sounds.ENCHANTED_TIPPING_2921)
                sendMessage(player, "The magic of the runes coaxes out the true nature of the gem tips.")
                stopExecuting(player)
            }
            true
        }
    }

    /**
     * Enum representing different types of bolts that can be enchanted.
     *
     * @property button The button id in the interface.
     * @property bolt The base bolt item id.
     * @property level Required Magic level to enchant.
     * @property runes Required runes and their quantities.
     * @property exp Experience gained from enchanting.
     * @property enchanted The enchanted bolt item id.
     * @property modelComponent The component displaying the base bolt.
     * @author SonicForce41
     */
    enum class Bolts(val button: Int, val bolt: Int, val level: Int, val runes: Array<Item>, val exp: Double, val enchanted: Int, val modelComponent: Int) {
        OPAL(14, Items.OPAL_BOLTS_879, 4, arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.AIR_RUNE.id, 2)), 9.0, Items.OPAL_BOLTS_E_9236, 17),
        SAPPHIRE(29, Items.SAPPHIRE_BOLTS_9337, 7, arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.MIND_RUNE.id, 1), Item(Runes.WATER_RUNE.id, 1)), 17.0, Items.SAPPHIRE_BOLTS_E_9240, 31),
        JADE(18, Items.JADE_BOLTS_9335, 14, arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.EARTH_RUNE.id, 2)), 19.0, Items.JADE_BOLTS_E_9237, 21),
        PEARL(22, Items.PEARL_BOLTS_880, 24, arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.WATER_RUNE.id, 2)), 29.0, Items.PEARL_BOLTS_E_9238, 25),
        EMERALD(32, Items.EMERALD_BOLTS_9338, 27, arrayOf(Item(Runes.NATURE_RUNE.id, 1), Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.AIR_RUNE.id, 3)), 37.0, Items.EMERALD_BOLTS_E_9241, 34),
        RED_TOPAZ(26, Items.TOPAZ_BOLTS_9336, 29, arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.FIRE_RUNE.id, 2)), 33.0, Items.TOPAZ_BOLTS_E_9239, 28),
        RUBY(35, Items.RUBY_BOLTS_9339, 49, arrayOf(Item(Runes.BLOOD_RUNE.id, 1), Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.FIRE_RUNE.id, 5)), 59.0, Items.RUBY_BOLTS_E_9242, 37),
        DIAMOND(38, Items.DIAMOND_BOLTS_9340, 57, arrayOf(Item(Runes.LAW_RUNE.id, 2), Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.EARTH_RUNE.id, 10)), 67.0, Items.DIAMOND_BOLTS_E_9243, 40),
        DRAGONSTONE(41, Items.DRAGON_BOLTS_9341, 68, arrayOf(Item(Runes.SOUL_RUNE.id, 1), Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.EARTH_RUNE.id, 15)), 78.0, Items.DRAGON_BOLTS_E_9244, 43),
        ONYX(44, Items.ONYX_BOLTS_9342, 87, arrayOf(Item(Runes.DEATH_RUNE.id, 1), Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.FIRE_RUNE.id, 20)), 97.0, Items.ONYX_BOLTS_E_9245, 46),
        ;

        companion object {
            /**
             * Mapping from button to corresponding bolt enchantment.
             */
            val boltMap = HashMap<Int, Bolts>()

            init {
                for (bolts in values()) {
                    boltMap[bolts.button] = bolts
                }
            }
        }
    }
}
