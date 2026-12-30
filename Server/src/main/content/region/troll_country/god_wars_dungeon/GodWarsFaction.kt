package content.region.troll_country.god_wars_dungeon

import content.data.God
import core.api.getAttribute
import core.api.getVarp
import core.api.hasGodItem
import core.api.removeAttribute
import core.api.setAttribute
import core.cache.def.impl.ConfigFileDefinition
import core.game.node.entity.player.Player
import shared.consts.NPCs

/**
 * Represents a God Wars faction.
 * @property npcRange The npc id.
 * @property god The god associated with this faction.
 * @author Emperor
 */
enum class GodWarsFaction(val npcRange: IntRange, private val god: God, private val killCountVarbit: Int) {
    ARMADYL(NPCs.KREEARRA_6222..NPCs.AVIANSIE_6246, God.ARMADYL, 3939),
    BANDOS(NPCs.GENERAL_GRAARDOR_6260..NPCs.GODWARS_GOBLIN5_6283, God.BANDOS, 3941),
    SARADOMIN(NPCs.COMMANDER_ZILYANA_6247..NPCs.GODWARS_SARADOMIN_KNIGHT_2_6259, God.SARADOMIN, 3938),
    ZAMORAK(NPCs.KRIL_TSUTSAROTH_6203..NPCs.GODWARS_SPIRITUAL_ZAMORAK_MAGE_6221, God.ZAMORAK, 3942);

    companion object {
        private val factions = values()

        /**
         * Gets the faction for npc id.
         * @param npcId the npc id
         * @return The [GodWarsFaction], or null if none match.
         */
        @JvmStatic
        fun forId(npcId: Int): GodWarsFaction? =
            factions.firstOrNull { npcId in it.npcRange }

        /**
         * Increases (or decreases) the kill count of a player for a gwd faction.
         * @param player The player.
         * @param faction The [GodWarsFaction] to modify.
         * @param increase The amount.
         */
        @JvmStatic
        fun increaseKillCount(player: Player, faction: GodWarsFaction?, increase: Int) {
            if (faction == null) return

            val amount = (faction.getKillCount(player) + increase).coerceIn(0, 4000)
            setAttribute(player, faction.killCountAttribute, amount)
            refreshKillCounts(player)
        }

        @JvmStatic
        fun refreshKillCounts(player: Player) {
            // Varp 1048 also carries persistent dungeon settings such as the tied ropes.
            val values = mutableMapOf<Int, Int>()
            for (faction in factions) {
                val definition = ConfigFileDefinition.forId(faction.killCountVarbit)
                val value = values.getOrPut(definition.varpId) { getVarp(player, definition.varpId) }
                val mask = definition.mask shl definition.startBit
                val kills = faction.getKillCount(player) and definition.mask
                values[definition.varpId] = (value and mask.inv()) or (kills shl definition.startBit)
            }
            for ((varp, value) in values) player.packetDispatch.sendVarp(varp, value)
        }

        @JvmStatic
        fun clearKillCounts(player: Player) {
            for (faction in factions) removeAttribute(player, faction.killCountAttribute)
            refreshKillCounts(player)
        }

        /**
         * Counts how many protection items the player has for this faction.
         * @param player The player to check.
         * @return The number of protection items equipped.
         */
        @JvmStatic
        fun getProtectionItemAmount(player: Player, god: God): Int {
            var count = 0
            for (item in player.equipment.toArray()) {
                if (item != null && god.validItems.contains(item.id)) {
                    count++
                }
            }
            return count
        }
    }

    private val killCountAttribute = "gwd_kc_${name.lowercase()}"

    fun getKillCount(player: Player): Int = getAttribute(player, killCountAttribute, 0)

    /**
     * Checks if the player has god item.
     * @param player The player to check.
     * @return true if the player has the item.
     */
    fun isProtected(player: Player): Boolean = hasGodItem(player, god)

    /**
     * Gets the [God] for [GodWarsFaction].
     * @return The [God] corresponding to this faction.
     */
    fun getGod(): God = god
}