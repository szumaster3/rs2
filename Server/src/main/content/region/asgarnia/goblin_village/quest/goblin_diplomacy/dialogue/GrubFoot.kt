package content.region.asgarnia.goblin_village.quest.goblin_diplomacy.dialogue

import core.api.getVarp
import core.api.setVarp
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Vars

/**
 * Enum representing different GrubFoot types.
 * @author Vexia
 */
enum class GrubFoot(val id: Int, val value: Int, val mail: Item) {
    NORMAL(4495, 1, Item(Items.GOBLIN_MAIL_288)),
    ORANGE(4497, 4, Item(Items.ORANGE_GOBLIN_MAIL_286)),
    BLUE(4498, 5, Item(Items.BLUE_GOBLIN_MAIL_287)),
    BROWN(4496, 6, Item(Items.GOBLIN_MAIL_288));

    /**
     * Sets the config.
     *
     * @param player The player.
     */
    fun setConfig(player: Player) {
        setVarp(player, Vars.VARP_QUEST_GOBLIN_DIPLOMACY_QUEST_PROGRESS_62, value)
    }

    companion object {
        /**
         * Gets next GrubFoot from config.
         */
        @JvmStatic
        fun forConfig(player: Player): GrubFoot {
            val config = getVarp(player, Vars.VARP_QUEST_GOBLIN_DIPLOMACY_QUEST_PROGRESS_62)
            val index = values().indexOfFirst { it.value == config }
            return if (index == -1 || index == values().lastIndex) NORMAL else values()[index + 1]
        }
    }
}