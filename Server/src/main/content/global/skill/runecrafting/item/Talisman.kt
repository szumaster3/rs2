package content.global.skill.runecrafting.item

import content.global.skill.runecrafting.MysteriousRuins
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the various talismans used in Runecrafting.
 */
enum class Talisman(val item: Int, private val ruin: MysteriousRuins?) {
    AIR(Items.AIR_TALISMAN_1438, MysteriousRuins.AIR),
    MIND(Items.MIND_TALISMAN_1448, MysteriousRuins.MIND),
    WATER(Items.WATER_TALISMAN_1444, MysteriousRuins.WATER),
    EARTH(Items.EARTH_TALISMAN_1440, MysteriousRuins.EARTH),
    FIRE(Items.FIRE_TALISMAN_1442, MysteriousRuins.FIRE),
    ELEMENTAL(Items.ELEMENTAL_TALISMAN_5516, null),
    BODY(Items.BODY_TALISMAN_1446, MysteriousRuins.BODY),
    COSMIC(Items.COSMIC_TALISMAN_1454, MysteriousRuins.COSMIC),
    CHAOS(Items.CHAOS_TALISMAN_1452, MysteriousRuins.CHAOS),
    NATURE(Items.NATURE_TALISMAN_1462, MysteriousRuins.NATURE),
    LAW(Items.LAW_TALISMAN_1458, MysteriousRuins.LAW),
    DEATH(Items.DEATH_TALISMAN_1456, MysteriousRuins.DEATH),
    BLOOD(Items.BLOOD_TALISMAN_1450, MysteriousRuins.BLOOD),
    SOUL(Items.SOUL_TALISMAN_1460, null),
    ;

    /**
     * Sends the player a message indicating the direction of the associated ruins.
     */
    fun locate(player: Player) {
        if (this == ELEMENTAL || ruin == null) {
            sendMessage(player, "You cannot tell which direction the Talisman is pulling...")
            return
        }
        val loc = ruin.base
        val direction = when {
            player.location.y > loc.y && player.location.x - 1 > loc.x -> "south-west"
            player.location.x < loc.x && player.location.y > loc.y -> "south-east"
            player.location.x > loc.x + 1 && player.location.y < loc.y -> "north-west"
            player.location.x < loc.x && player.location.y < loc.y -> "north-east"
            player.location.y < loc.y -> "north"
            player.location.y > loc.y -> "south"
            player.location.x < loc.x + 1 -> "east"
            player.location.x > loc.x + 1 -> "west"
            else -> "unknown direction"
        }
        sendMessage(player, "The talisman pulls towards the $direction.")
    }

    /**
     * Gets the matching [Tiara] by enum name, if any.
     */
    val tiara: Tiara?
        get() = Tiara.forName(name)

    companion object {
        private val itemMap = values().associateBy { it.item }
        private val nameMap = values().associateBy { it.name }

        /**
         * Finds a [Talisman] by item, or null if not found.
         */
        @JvmStatic
        fun forItem(item: Item): Talisman? = itemMap[item.id]

        /**
         * Finds a [Talisman] by name, or null if not found.
         */
        @JvmStatic
        fun forName(name: String): Talisman? = nameMap[name]
    }
}
