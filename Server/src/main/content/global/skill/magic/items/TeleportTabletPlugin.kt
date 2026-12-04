package content.global.skill.magic.items

import content.data.Quests

import content.data.GameAttributes
import content.global.skill.construction.HouseOptionInterface
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.player.link.quest.QuestReq
import core.game.node.entity.player.link.quest.QuestRequirements
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.Sounds

/**
 * Represents teleport tablet items.
 */
private enum class TeleportTablet(val item: Int, val location: Location, val exp: Double) {
    ARDOUGNE_TELEPORT(    Items.ARDOUGNE_TELEPORT_8011,            Location.create(2662, 3307, 0), 61.0),
    AIR_ALTAR_TELEPORT(   Items.AIR_ALTAR_TELEPORT_13599,          Location.create(2978, 3296, 0), 0.0),
    ASTRAL_ALTAR_TELEPORT(Items.ASTRAL_ALTAR_TELEPORT_13611,       Location.create(2156, 3862, 0), 0.0),
    BLOOD_ALTAR_TELEPORT( Items.BLOOD_ALTAR_TELEPORT_13610,        Location.create(3559, 9778, 0), 0.0),
    BODY_ALTAR_TELEPORT(  Items.BODY_ALTAR_TELEPORT_13604,         Location.create(3055, 3443, 0), 0.0),
    CAMELOT_TELEPORT(     Items.CAMELOT_TELEPORT_8010,             Location.create(2757, 3477, 0), 55.5),
    CHAOS_ALTAR_TELEPORT( Items.CHAOS_ALTAR_TELEPORT_13606,        Location.create(3058, 3593, 0), 0.0),
    COSMIC_ALTAR_TELEPORT(Items.COSMIC_ALTAR_TELEPORT_13605,       Location.create(2411, 4380, 0), 0.0),
    DEATH_ALTAR_TELEPORT( Items.DEATH_ALTAR_TELEPORT_13609,        Location.create(1863, 4639, 0), 0.0),
    EARTH_ALTAR_TELEPORT( Items.EARTH_ALTAR_TELEPORT_13602,        Location.create(3304, 3472, 0), 0.0),
    FALADOR_TELEPORT(     Items.FALADOR_TELEPORT_8009,             Location.create(2966, 3380, 0), 47.0),
    FIRE_ALTAR_TELEPORT(  Items.FIRE_ALTAR_TELEPORT_13603,         Location.create(3311, 3252, 0), 0.0),
    LAW_ALTAR_TELEPORT(   Items.LAW_ALTAR_TELEPORT_13608,          Location.create(2857, 3378, 0), 0.0),
    LUMBRIDGE_TELEPORT(   Items.LUMBRIDGE_TELEPORT_8008,           Location.create(3222, 3218, 0), 41.0),
    MIND_ALTAR_TELEPORT(  Items.MIND_ALTAR_TELEPORT_13600,         Location.create(2979, 3510, 0), 0.0),
    NATURE_ALTAR_TELEPORT(Items.NATURE_ALTAR_TELEPORT_13607,       Location.create(2868, 3013, 0), 0.0),
    VARROCK_TELEPORT(     Items.VARROCK_TELEPORT_8007,             Location.create(3212, 3423, 0), 35.00),
    WATCH_TOWER_TELEPORT( Items.WATCHTOWER_TPORT_8012,       Location.create(2548, 3114, 0), 68.00),
    WATER_ALTAR_TELEPORT( Items.WATER_ALTAR_TELEPORT_13601,        Location.create(3182, 3162, 0), 0.0),
    RC_GUILD_TELEPORT(    Items.RUNECRAFTING_GUILD_TELEPORT_13598, Location.create(1696, 5463, 2), 0.0),
    ;

    companion object {
        val idMap = values().associateBy { it.item }

        /**
         * Gets the tablet by item id.
         */
        fun forId(id: Int): TeleportTablet? = idMap[id]
    }

}

/**
 * Handles the break option on teleport tablets.
 */
class TeleportTabletPlugin : InteractionListener {

    companion object {
        /**
         * Get all teleport tablet item ids.
         */
        private val TABLET_ID = TeleportTablet.values().map { it.item }.toIntArray()

        /**
         * Requirements map for tablet item.
         */
        val teleportRequirements: Map<Int, (Player) -> Boolean> = mapOf(
            Items.ARDOUGNE_TELEPORT_8011      to { p -> hasRequirement(p, QuestReq(QuestRequirements.PLAGUE_CITY)) },
            Items.WATCHTOWER_TPORT_8012 to { p -> hasRequirement(p, QuestReq(QuestRequirements.WATCHTOWER))},
            Items.ASTRAL_ALTAR_TELEPORT_13611 to { p -> hasRequirement(p, QuestReq(QuestRequirements.LUNAR_DIPLOMACY)) },
            Items.COSMIC_ALTAR_TELEPORT_13605 to { p -> isQuestComplete(p, Quests.LOST_CITY.questName) },
            Items.DEATH_ALTAR_TELEPORT_13609  to { p -> hasRequirement(p, QuestReq(QuestRequirements.MEP_2)) },
            Items.BLOOD_ALTAR_TELEPORT_13610  to { p -> hasRequirement(p, QuestReq(QuestRequirements.SEERGAZE)) }
        )
    }

    override fun defineListeners() {
        on(TABLET_ID, IntType.ITEM, "break") { player, node ->
            val tab = node.id
            val tabEnum = TeleportTablet.forId(tab)

            if (tabEnum != null && inInventory(player, tab)) {
                val destination = tabEnum.location

                if (inInventory(player, tab)) {

                    val requirementCheck = teleportRequirements[tab]
                    if (requirementCheck != null && !requirementCheck(player)) {
                        sendMessage(player, "You haven't learnt how to use this yet.")
                        return@on true
                    }

                    if (tab == Items.LAW_ALTAR_TELEPORT_13608 && !ItemDefinition.canEnterEntrana(player)) {
                        sendMessage(player, "You can't take weapons and armour into the law rift.")
                        return@on true
                    }

                    val soundEffect = if(node.name.contains("altar", true)) {
                        965
                    } else {
                        Sounds.POH_TABLET_BREAK_979
                    }

                    playGlobalAudio(player.getLocation(), soundEffect)
                    if (teleport(player, destination, TeleportManager.TeleportType.TELETABS)) {
                        removeItem(player, Item(node.id, 1))
                    }
                }
            }
            return@on true
        }


        on(Items.TELEPORT_TO_HOUSE_8013, IntType.ITEM, "break") { player, node ->
            val house = player.houseManager
            val portal = house.location.exitLocation
            if (portal == null) {
                sendMessage(player, "You must have a house to teleport to before attempting that.")
                return@on false
            }
            if (hasTimerActive(player, GameAttributes.TELEBLOCK_TIMER)) {
                sendMessage(player, "A magical force has stopped you from teleporting.")
                return@on true
            }
            closeInterface(player)
            player.locks.lockComponent(8)
            player.lock(8)
            if (inInventory(player, node.id)) {
                val outside = getVarbit(player, HouseOptionInterface.TELEPORT_OUTSIDE_VARBIT) == 1
                if (!outside) house.preEnter(player, false)
                val location = if (outside) portal else house.enterLocation
                if (teleport(player, location, TeleportManager.TeleportType.TELETABS)) {
                    removeItem(player, Item(node.id, 1))
                    if (!outside) house.postEnter(player, false)
                }
            }
            return@on true
        }
    }
}
