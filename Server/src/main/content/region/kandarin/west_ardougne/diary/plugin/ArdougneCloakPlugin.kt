package content.region.kandarin.west_ardougne.diary.plugin

import content.data.GameAttributes
import core.ServerStore.Companion.getArchive
import core.ServerStore.Companion.getBoolean
import core.api.*
import core.game.diary.DiaryLevel
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import shared.consts.Items
import java.util.Locale

class ArdougneCloakPlugin : InteractionListener {
    override fun defineListeners() {
        on(CLOAKS, IntType.ITEM, "kandarin monastery") { player, node ->
            travel(player, node.id, false)
            true
        }
        on(intArrayOf(CLOAKS[1], CLOAKS[2]), IntType.ITEM, "ardougne farm") { player, node ->
            travel(player, node.id, true)
            true
        }
        on(CLOAKS, IntType.ITEM, "teleports", "operate") { player, node ->
            if (node.id == CLOAKS[0]) travel(player, node.id, false)
            else openDialogue(player, CloakTeleport(node.id))
            true
        }
    }

    private class CloakTeleport(private val cloak: Int) : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            val p = player ?: return
            when (stage) {
                0 -> {
                    sendOptions(p, "Where would you like to teleport to?", "Kandarin Monastery.", "Ardougne Farm.")
                    stage++
                }
                1 -> {
                    end()
                    when (buttonID) {
                        1 -> travel(p, cloak, false)
                        2 -> travel(p, cloak, true)
                    }
                }
            }
        }
    }

    companion object {
        private val CLOAKS = intArrayOf(Items.ARDOUGNE_CLOAK_1_15345, Items.ARDOUGNE_CLOAK_2_15347, Items.ARDOUGNE_CLOAK_3_15349)

        fun hasReward(player: Player, level: DiaryLevel): Boolean {
            val type = DiaryType.ARDOUGNE
            val index = type.levelIndex(level)
            if (index < 0) return false
            return (index until type.rewards.size).any { Diary.hasClaimedLevelRewards(player, type, it) }
        }

        fun equippedTier(player: Player): Int = CLOAKS.indexOfFirst { inEquipment(player, it) } + 1

        fun carriesCloak(player: Player): Boolean = CLOAKS.any { inEquipmentOrInventory(player, it) }

        private const val LEVER_PROTECTION = "ardougne:lever-protection-until"
        private const val LEVER_PROTECTION_TICKS = 17

        /**
         * Grants ten seconds of attack protection after arriving through the Ardougne lever.
         */
        @JvmStatic
        fun grantLeverProtection(player: Player) {
            if (equippedTier(player) < 2) return
            setAttribute(player, LEVER_PROTECTION, getWorldTicks() + LEVER_PROTECTION_TICKS)
        }

        @JvmStatic
        fun hasLeverProtection(player: Player): Boolean =
            getAttribute(player, LEVER_PROTECTION, 0) > getWorldTicks()

        /**
         * Returns the relative success multiplier for stealing or pickpocketing.
         */
        fun thievingMultiplier(player: Player, location: Location, pickpocket: Boolean): Double {
            val tier = equippedTier(player)
            if (tier == 0) return 1.0
            if (tier == 3) return 1.10
            val inArdougne = location.regionId in intArrayOf(10035, 10291, 10547, 10292, 10548)
            return if (inArdougne && (!pickpocket || tier >= 2)) 1.10 else 1.0
        }

        fun catDeathRuneReward(player: Player): Int = if (CLOAKS.any { inEquipment(player, it) }) 200 else 100

        private fun travel(player: Player, cloak: Int, farm: Boolean) {
            if (cloak !in CLOAKS || !inEquipmentOrInventory(player, cloak)) return
            if (farm && (cloak == CLOAKS[0] || !hasReward(player, DiaryLevel.MEDIUM))) return
            if (hasTimerActive(player, GameAttributes.TELEBLOCK_TIMER)) {
                sendMessage(player, "A magical force has stopped you from teleporting.")
                return
            }
            val store = getArchive("daily-ardougne-farm-teleport")
            val key = player.username.lowercase(Locale.ROOT)
            val unlimited = hasReward(player, DiaryLevel.ELITE)
            if (farm && !unlimited && store.getBoolean(key)) {
                sendMessage(player, "This can only be done once per day.")
                return
            }
            val destination = if (farm) Location.create(2677, 3375, 0) else Location.create(2606, 3217, 0)
            if (player.teleporter.send(Location.getRandomLocation(destination, 1, true), TeleportManager.TeleportType.RANDOM_EVENT_OLD, 1) && farm && !unlimited) {
                store.addProperty(key, true)
            }
        }
    }
}
