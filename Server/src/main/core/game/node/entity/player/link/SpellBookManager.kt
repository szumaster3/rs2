package core.game.node.entity.player.link

import core.game.node.entity.combat.spell.CombatSpell
import content.global.skill.magic.spells.ModernSpells
import core.api.setVarbit
import core.game.component.Component
import core.game.node.entity.combat.spell.MagicSpell
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Vars

/**
 * Manages a player's spellbook, allowing switching between different magic spellbooks.
 * @author Vexia
 */
class SpellBookManager {
    /**
     * The currently active spellbook, defaulting to Modern.
     */
    var spellBook: Int = SpellBook.MODERN.interfaceId

    /**
     * Sets the spellbook to a new type.
     * @param book The spellbook to switch to.
     */
    fun setSpellBook(book: SpellBook) {
        this.spellBook = book.interfaceId
    }

    /**
     * Updates the player's interface to reflect the currently selected spellbook.
     * @param player The player whose interface should be updated.
     */
    @JvmOverloads
    fun update(player: Player, component: Component? = null) {
        val book = SpellBook.forInterface(spellBook) ?: return
        if (!player.interfaceManager.isTabRemoved(6)) {
            player.interfaceManager.openTab(6, component ?: Component(book.interfaceId))
        } else {
            setVarbit(player, Vars.VARBIT_MAGIC_SPELLBOOK_357, book.ordinal)
        }
    }

    /**
     * Represents different spellbooks available to a player.
     * @property interfaceId The interface id associated with the spellbook.
     * @author 'Vexia
     * @author Emperor
     */
    enum class SpellBook(
        val interfaceId: Int,
    ) {
        MODERN(Components.MAGIC_192),
        ANCIENT(Components.MAGIC_ZAROS_193),
        LUNAR(Components.MAGIC_LUNAR_430)
        ;

        /**
         * Stores registered spells for this spellbook, mapped by button id.
         */
        private val spells: HashMap<Int, MagicSpell> = HashMap()

        /**
         * Registers a spell in this spellbook.
         * @param buttonId The button id associated with the spell.
         * @param spell The spell to register.
         */
        fun register(
            buttonId: Int,
            spell: MagicSpell,
        ) {
            spell.spellId = buttonId
            spells[buttonId] = spell
        }

        /**
         * Retrieves a spell by its button id.
         * @param buttonId The button id of the spell.
         * @return The spell associated with the button id, or null if not found.
         */
        fun getSpell(buttonId: Int): MagicSpell? = spells[buttonId]

        /**
         * Reads combat spells stored before native component IDs became the spell IDs.
         * Player saves keep their original numeric format; spell dispatch never uses it.
         */
        fun getSavedCombatSpell(id: Int): CombatSpell? {
            val button = when (this) {
                MODERN -> savedModernCombatIds[id]
                ANCIENT -> if (id in 0..19) id + 20 else null
                LUNAR -> null
            } ?: return null
            return getSpell(button) as? CombatSpell
        }

        /**
         * Returns the compatible combat spell id used in character saves.
         */
        fun getSavedCombatId(button: Int): Int? = when (this) {
            MODERN -> savedModernCombatIds.entries.firstOrNull { it.value == button }?.key
            ANCIENT -> if (button in 20..39) button - 20 else null
            LUNAR -> null
        }

        companion object {
            private val savedModernCombatIds = mapOf(
                1 to ModernSpells.AIR_STRIKE,
                2 to ModernSpells.CONFUSE,
                4 to ModernSpells.WATER_STRIKE,
                6 to ModernSpells.EARTH_STRIKE,
                8 to ModernSpells.FIRE_STRIKE,
                10 to ModernSpells.AIR_BOLT,
                11 to ModernSpells.WEAKEN,
                12 to ModernSpells.BIND,
                14 to ModernSpells.WATER_BOLT,
                17 to ModernSpells.EARTH_BOLT,
                19 to ModernSpells.CURSE,
                20 to ModernSpells.FIRE_BOLT,
                22 to ModernSpells.CRUMBLE_UNDEAD,
                24 to ModernSpells.AIR_BLAST,
                27 to ModernSpells.WATER_BLAST,
                29 to ModernSpells.IBAN_BLAST,
                30 to ModernSpells.SNARE,
                31 to ModernSpells.MAGIC_DART,
                33 to ModernSpells.EARTH_BLAST,
                38 to ModernSpells.FIRE_BLAST,
                41 to ModernSpells.SARADOMIN_STRIKE,
                42 to ModernSpells.CLAWS_OF_GUTHIX,
                43 to ModernSpells.FLAMES_OF_ZAMORAK,
                45 to ModernSpells.AIR_WAVE,
                48 to ModernSpells.WATER_WAVE,
                50 to ModernSpells.VULNERABILITY,
                52 to ModernSpells.EARTH_WAVE,
                53 to ModernSpells.ENFEEBLE,
                55 to ModernSpells.FIRE_WAVE,
                56 to ModernSpells.ENTANGLE,
                57 to ModernSpells.STUN,
                63 to ModernSpells.TELEBLOCK,
                64 to ModernSpells.AIR_SURGE,
                65 to ModernSpells.WATER_SURGE,
                66 to ModernSpells.EARTH_SURGE,
                67 to ModernSpells.FIRE_SURGE,
            )

            /**
             * Finds a spellbook based on its interface id.
             * @param id The interface id to look for.
             * @return The corresponding spellbook, or null if not found.
             */
            @JvmStatic
            fun forInterface(id: Int): SpellBook? = when (id) {
                MODERN.interfaceId -> MODERN
                ANCIENT.interfaceId -> ANCIENT
                LUNAR.interfaceId -> LUNAR
                else -> null
            }
        }
    }
}