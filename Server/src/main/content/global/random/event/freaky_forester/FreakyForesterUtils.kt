package content.global.random.event.freaky_forester

import content.data.GameAttributes
import content.data.RandomEvent
import content.global.random.event.CostumeReward
import core.api.*
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import shared.consts.Items
import shared.consts.NPCs

/**
 * Utils for Freaky Forester random event.
 */
object FreakyForesterUtils {
    const val FREAK_NPC = NPCs.FREAKY_FORESTER_2458
    val freakArea = ZoneBorders(2587, 4758, 2616, 4788)

    /**
     * Assigns a random kill task to the player.
     */
    fun giveFreakTask(player: Player) {
        val pheasants = arrayOf(
            NPCs.PHEASANT_2459,
            NPCs.PHEASANT_2460,
            NPCs.PHEASANT_2461,
            NPCs.PHEASANT_2462
        )
        setAttribute(player, GameAttributes.RE_FREAK_TASK, pheasants.random())
        openDialogue(player, FreakyForesterDialogue(), FREAK_NPC)
    }

    /**
     * Cleans up the event.
     *
     * @param player The player.
     */
    fun cleanup(player: Player) {
        player.locks.unlockTeleport()
        player.properties.teleportLocation = getAttribute(player, RandomEvent.save(), null)
        removeAttributes(
            player,
            RandomEvent.save(),
            GameAttributes.RE_FREAK_TASK,
            GameAttributes.RE_FREAK_COMPLETE,
            GameAttributes.RE_FREAK_KILLS
        )
        removeAll(player, Items.RAW_PHEASANT_6178)
        removeAll(player, Items.RAW_PHEASANT_6178, Container.BANK)
        removeAll(player, Items.RAW_PHEASANT_6179)
        removeAll(player, Items.RAW_PHEASANT_6179, Container.BANK)
    }

    fun reward(player: Player) {
        val hasHat = CostumeReward.hasEarned(player, Items.LEDERHOSEN_HAT_6182)
        val hasTop = CostumeReward.hasEarned(player, Items.LEDERHOSEN_TOP_6180)
        val hasShort = CostumeReward.hasEarned(player, Items.LEDERHOSEN_SHORTS_6181)
        sendNPCDialogue(player, FREAK_NPC, "You get a lederhosen item as a reward for your help, many thanks!")
        when {
            (!hasHat) -> CostumeReward.earn(player, Items.LEDERHOSEN_HAT_6182)
            (!hasTop) -> CostumeReward.earn(player, Items.LEDERHOSEN_TOP_6180)
            (!hasShort) -> CostumeReward.earn(player, Items.LEDERHOSEN_SHORTS_6181)
            else -> {
                sendNPCDialogue(player, FREAK_NPC, "You get some money for your help, many thanks!")
                addItemOrDrop(player, Items.COINS_995, 500)
            }
        }
    }
}
