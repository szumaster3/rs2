package core.game.node.entity.player.link

import content.global.skill.magic.spells.AncientSpells
import content.global.skill.magic.spells.ModernSpells
import core.api.*
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.player.Player
import shared.consts.Vars

/**
 * Manages autocast spell selection, defensive casting,
 * combat style updates and autocast state restoration.
 *
 * Spell mappings are based on cache enum 729.
 */
object AutocastManager {
    private data class Entry(val id: Int, val book: Int, val button: Int)
    private val entries = listOf(
        Entry(1, 192, ModernSpells.AIR_STRIKE),
        Entry(2, 192, ModernSpells.WATER_STRIKE),
        Entry(3, 192, ModernSpells.EARTH_STRIKE),
        Entry(4, 192, ModernSpells.FIRE_STRIKE),
        Entry(5, 192, ModernSpells.AIR_BOLT),
        Entry(6, 192, ModernSpells.WATER_BOLT),
        Entry(7, 192, ModernSpells.EARTH_BOLT),
        Entry(8, 192, ModernSpells.FIRE_BOLT),
        Entry(9, 192, ModernSpells.AIR_BLAST),
        Entry(10, 192, ModernSpells.WATER_BLAST),
        Entry(11, 192, ModernSpells.EARTH_BLAST),
        Entry(12, 192, ModernSpells.FIRE_BLAST),
        Entry(13, 192, ModernSpells.AIR_WAVE),
        Entry(14, 192, ModernSpells.WATER_WAVE),
        Entry(15, 192, ModernSpells.EARTH_WAVE),
        Entry(16, 192, ModernSpells.FIRE_WAVE),
        Entry(17, 192, ModernSpells.CRUMBLE_UNDEAD),
        Entry(18, 192, ModernSpells.MAGIC_DART),
        Entry(19, 192, ModernSpells.CLAWS_OF_GUTHIX),
        Entry(20, 192, ModernSpells.SARADOMIN_STRIKE),
        Entry(21, 192, ModernSpells.FLAMES_OF_ZAMORAK),
        Entry(22, 192, ModernSpells.IBAN_BLAST),
        Entry(23, 192, ModernSpells.AIR_SURGE),
        Entry(24, 192, ModernSpells.WATER_SURGE),
        Entry(25, 192, ModernSpells.EARTH_SURGE),
        Entry(26, 192, ModernSpells.FIRE_SURGE),
        Entry(31, 193, AncientSpells.SMOKE_RUSH),
        Entry(32, 193, AncientSpells.SHADOW_RUSH),
        Entry(33, 193, AncientSpells.BLOOD_RUSH),
        Entry(34, 193, AncientSpells.ICE_RUSH),
        Entry(35, 193, AncientSpells.SMOKE_BURST),
        Entry(36, 193, AncientSpells.SHADOW_BURST),
        Entry(37, 193, AncientSpells.BLOOD_BURST),
        Entry(38, 193, AncientSpells.ICE_BURST),
        Entry(39, 193, AncientSpells.SMOKE_BLITZ),
        Entry(40, 193, AncientSpells.SHADOW_BLITZ),
        Entry(41, 193, AncientSpells.BLOOD_BLITZ),
        Entry(42, 193, AncientSpells.ICE_BLITZ),
        Entry(43, 193, AncientSpells.SMOKE_BARRAGE),
        Entry(44, 193, AncientSpells.SHADOW_BARRAGE),
        Entry(45, 193, AncientSpells.BLOOD_BARRAGE),
        Entry(46, 193, AncientSpells.ICE_BARRAGE),
        Entry(47, 193, AncientSpells.MIASMIC_RUSH),
        Entry(48, 193, AncientSpells.MIASMIC_BURST),
        Entry(49, 193, AncientSpells.MIASMIC_BLITZ),
        Entry(50, 193, AncientSpells.MIASMIC_BARRAGE)
    )

    fun handle(player: Player, book: Int, button: Int, option: Int): Boolean {
        // All three books expose the same defensive-casting varbit through script1128.
        val defensiveButton = when (book) {
            192 -> 2
            193 -> 18
            430 -> 20
            else -> return false
        }
        if (player.spellBookManager.spellBook != book) return true
        if (button == defensiveButton && option == 0) {
            setVarbit(player, Vars.VARBIT_MAGIC_AUTOCAST_DEFENSIVE_2668, if (getVarbit(player, Vars.VARBIT_MAGIC_AUTOCAST_DEFENSIVE_2668) == 0) 1 else 0)
            if (player.properties.autocastSpell != null) restore(player)
            return true
        }
        if (entries.none { it.book == book && it.button == button }) return false
        if (option != (if (book == 192) 0 else 5)) return true
        if (player.properties.autocastSpell?.let { it.book.interfaceId == book && it.spellId == button } == true) {
            player.getExtension<WeaponInterface>(WeaponInterface::class.java)?.selectAutoSpell(-1, true)
        } else select(player, button)
        return true
    }

    fun select(player: Player, button: Int) {
        val book = player.spellBookManager.spellBook
        val entry = entries.firstOrNull { it.book == book && it.button == button } ?: return
        if (getAttribute(player, "spell:swap", 0) != 0) return
        val spell = SpellBookManager.SpellBook.forInterface(book)?.getSpell(button) as? CombatSpell ?: return
        if (player.skills.getLevel(6) < spell.levelRequirement()) return
        player.properties.autocastSpell = spell
        apply(player, entry)
    }

    fun restore(player: Player) {
        val spell = player.properties.autocastSpell ?: return
        val book = player.spellBookManager.spellBook
        val entry = entries.firstOrNull { it.book == book && it.book == spell.book.interfaceId && it.button == spell.spellId }
        if (entry == null) { clear(player); return }
        apply(player, entry)
    }

    private fun apply(player: Player, entry: Entry) {
        // Preserve the saved melee/ranged style index; magic XP uses the active style.
        player.properties.attackStyle = WeaponInterface.AttackStyle(
            if (getVarbit(player, Vars.VARBIT_MAGIC_AUTOCAST_DEFENSIVE_2668) == 1) WeaponInterface.STYLE_DEFENSIVE_CAST else WeaponInterface.STYLE_CAST,
            WeaponInterface.BONUS_MAGIC
        )
        setVarp(player, Vars.VARP_MAGIC_AUTOCAST_SPELL_108, (entry.id shl 1) or 1)
        player.properties.combatPulse.updateStyle()
        player.sendMessage("Autocast spell selected.")
    }

    fun clear(player: Player) {
        player.properties.autocastSpell = null
        setVarp(player, Vars.VARP_MAGIC_AUTOCAST_SPELL_108, 0)
    }
}
