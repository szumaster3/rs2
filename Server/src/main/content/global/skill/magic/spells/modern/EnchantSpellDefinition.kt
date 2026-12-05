package content.global.skill.magic.spells.modern

import content.global.skill.magic.spells.ModernSpells
import content.global.skill.magic.items.Enchantments
import core.game.node.entity.combat.spell.Runes
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents configuration of jewelry enchantment spells.
 */
enum class EnchantSpellDefinition(val buttonId: Int, val level: Int, val experience: Double, val jewellery: Map<Int, Item>, val runes: Array<Item?>) {
    SAPPHIRE(ModernSpells.ENCHANT_SAPPHIRE, 7, 17.5, jewellery = Enchantments.LVL_1.mapValues { Item(it.value) }, runes = arrayOf(Item(Items.COSMIC_RUNE_564, 1), Item(Items.WATER_RUNE_555, 1))),
    EMERALD(ModernSpells.ENCHANT_EMERALD, 27, 37.0, jewellery = Enchantments.LVL_2.mapValues { Item(it.value) }, runes = arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.AIR_RUNE.id, 3))),
    RUBY(ModernSpells.ENCHANT_RUBY, 49, 59.0, jewellery = Enchantments.LVL_3.mapValues { Item(it.value) }, runes = arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.FIRE_RUNE.id, 5))),
    DIAMOND(ModernSpells.ENCHANT_DIAMOND, 57, 67.0, jewellery = Enchantments.LVL_4.mapValues { Item(it.value) }, runes = arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.EARTH_RUNE.id, 10))),
    DRAGON(ModernSpells.ENCHANT_DRAGONSTONE, 68, 78.0, jewellery = Enchantments.LVL_5.mapValues { Item(it.value) }, runes = arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.WATER_RUNE.id, 15), Item(Runes.EARTH_RUNE.id, 15))),
    ONYX(ModernSpells.ENCHANT_ONYX, 87, 97.0, jewellery = Enchantments.LVL_6.mapValues { Item(it.value) }, runes = arrayOf(Item(Runes.COSMIC_RUNE.id, 1), Item(Runes.FIRE_RUNE.id, 20), Item(Runes.EARTH_RUNE.id, 20)));

    companion object {
        val orbs = arrayOf(Items.CUBE_6899, Items.CYLINDER_6898, Items.ICOSAHEDRON_6900, Items.PENTAMID_6901, Items.DRAGONSTONE_6903).associateWith { Item(Items.ORB_6902) }
    }
}