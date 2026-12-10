package content.global.random.event.gravedigger

import content.data.GameAttributes
import content.data.RandomEvent
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * Handles interactions for Gravedigger random event.
 * [Source](https://runescape.wiki/w/Gravedigger?oldid=2028737) (14 December 2009)
 */
class GravediggerPlugin : InteractionListener, MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> {
        return arrayOf(ZoneBorders.forRegion(7758))
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        super.areaLeave(entity, logout)

        if (entity is Player && !entity.isArtificial) {
            val player = entity.asPlayer()
            if (getRegion(player) == null) return

            clearGraves(player)
            if (!logout) {
                clearLogoutListener(player, RandomEvent.logout())
                removeAttribute(player, RandomEvent.save())
            }
        }
    }

    /**
     * Represents each coffin content for random event.
     */
    enum class CoffinSet(
        val coffinId: Int,
        val gravestoneId: Int,
        val graveId: Int,
        val emptyGraveId: Int,
        val item: Int,
        val content: List<Int>
    ) {
        LUMBERJACK(
            Items.COFFIN_7587,
            Scenery.GRAVESTONE_12716,
            Scenery.GRAVE_12721,
            Scenery.GRAVE_12726,
            7614,
            listOf(7611, 7598, 7598, 7598, 7598, 7603, 7598, 7605, 7612)
        ),
        COOKS(
            Items.COFFIN_7588,
            Scenery.GRAVESTONE_12717,
            Scenery.GRAVE_12722,
            Scenery.GRAVE_12727,
            7615,
            listOf(7604, 7601, 7598, 7600, 7598, 7611, 7598, 7598, 7598)
        ),
        MINER(
            Items.COFFIN_7589,
            Scenery.GRAVESTONE_12718,
            Scenery.GRAVE_12723,
            Scenery.GRAVE_12728,
            7616,
            listOf(7598, 7598, 7606, 7598, 7597, 7598, 7607, 7598, 7611)
        ),
        FARMER(
            Items.COFFIN_7590,
            Scenery.GRAVESTONE_12719,
            Scenery.GRAVE_12724,
            Scenery.GRAVE_12729,
            7617,
            listOf(7598, 7598, 7610, 7611, 7609, 7598, 7602, 7598, 7598)
        ),
        POTTER(
            Items.COFFIN_7591,
            Scenery.GRAVESTONE_12720,
            Scenery.GRAVE_12725,
            Scenery.GRAVE_12730,
            7618,
            listOf(7598, 7599, 7608, 7613, 7598, 7598, 7598, 7611, 7598)
        )
    }

    companion object {
        data class PlayerGraveMapping(
            val grave: CoffinSet, var coffin: CoffinSet?
        )

        private val playerGraveMappings = mutableMapOf<Player, List<PlayerGraveMapping>>()
        private const val COFFIN_INTERFACE = Components.GRAVEDIGGER_MACRO2_141
        private const val GRAVESTONE_INTERFACE = Components.GRAVEDIGGER_MACRO3_143
        private const val MAUSOLEUM = Scenery.MAUSOLEUM_12731
        private val ANIMATION = Animation(Animations.HUMAN_PICKUPFLOOR_827)
        private val COFFIN_SETS = CoffinSet.values().toList()
        val COFFIN_IDS = COFFIN_SETS.map(CoffinSet::coffinId).toIntArray()

        private val GRAVESTONE_IDS = COFFIN_SETS.map(CoffinSet::gravestoneId).toIntArray()
        private val GRAVE_IDS = COFFIN_SETS.map(CoffinSet::graveId).toIntArray()
        private val EMPTY_GRAVE_IDS = COFFIN_SETS.map(CoffinSet::emptyGraveId).toIntArray()

        private val WOODCUTTING_TOOLS = intArrayOf(
            Items.INFERNO_ADZE_13661,
            Items.DRAGON_HATCHET_6739,
            Items.RUNE_HATCHET_1359,
            Items.ADAMANT_HATCHET_1357,
            Items.MITHRIL_HATCHET_1355,
            Items.BLACK_HATCHET_1361,
            Items.STEEL_HATCHET_1353,
            Items.IRON_HATCHET_1349,
            Items.BRONZE_HATCHET_1351
        )
        private val regions = mutableMapOf<Player, DynamicRegion>()
        private fun generateCoffinShuffle(player: Player) {
            var shuffledCoffins = COFFIN_SETS.shuffled()
            while (COFFIN_SETS.indices.any { COFFIN_SETS[it] == shuffledCoffins[it] }) {
                shuffledCoffins = COFFIN_SETS.shuffled()
            }
            playerGraveMappings[player] = COFFIN_SETS.mapIndexed { index, grave ->
                PlayerGraveMapping(grave, shuffledCoffins[index])
            }
            updateScore(player)
        }

        private fun getPlayerGraveMapping(player: Player, graveId: Int): PlayerGraveMapping? =
            playerGraveMappings[player]?.firstOrNull {
                it.grave.graveId == graveId || it.grave.emptyGraveId == graveId
            }

        fun hasAllCoffinsPlaced(player: Player): Boolean =
            playerGraveMappings[player]?.all { it.coffin != null } == true

        private fun updateScore(player: Player) {
            val score = playerGraveMappings[player]?.count { it.grave == it.coffin } ?: 0
            setAttribute(player, GameAttributes.GRAVEDIGGER_SCORE, score)
        }

        private fun clearGraves(player: Player) {
            removeCoffins(player)
            playerGraveMappings.remove(player)
            removeAttribute(player, GameAttributes.GRAVEDIGGER_SCORE)
            removeAttribute(player, "random:talk-to")
            removeRegion(player)
        }

        fun cleanup(player: Player) {
            if (getRegion(player) == null) return

            player.properties.teleportLocation = getAttribute(player, RandomEvent.save(), player.respawnLocation)
            setMinimapState(player, 0)
            clearLogoutListener(player, RandomEvent.logout())
            removeAttribute(player, RandomEvent.save())
            clearGraves(player)
        }

        fun createRegion(player: Player): DynamicRegion = regions.getOrPut(player) {
            DynamicRegion.create(7758).also { generateCoffinShuffle(player) }
        }

        fun getRegion(player: Player): DynamicRegion? = regions[player]

        private fun removeRegion(player: Player) {
            regions.remove(player)?.clear()
        }

        fun removeCoffins(player: Player) {
            for (id in COFFIN_IDS) {
                removeAll(player, id)
            }
        }
    }

    override fun defineListeners() {

        /*
         * Handles inspect coffin.
         */

        on(COFFIN_IDS, IntType.ITEM, "check") { player, item ->
            COFFIN_SETS.firstOrNull { it.coffinId == item.id }?.let { set ->
                openInterface(player, COFFIN_INTERFACE)
                set.content.forEachIndexed { index, itemId ->
                    sendItemZoomOnInterface(player, COFFIN_INTERFACE, index + 3, itemId)
                }
            }
            return@on true
        }

        /*
         * Handles read the gravestone.
         */

        on(GRAVESTONE_IDS, IntType.SCENERY, "read") { player, node ->
            sendMessage(player, "You examine the gravestone. It shows...")
            queueScript(player, 1, QueueStrength.SOFT) {
                COFFIN_SETS.firstOrNull { it.gravestoneId == node.id }?.let { set ->
                    openInterface(player, GRAVESTONE_INTERFACE)
                    sendItemZoomOnInterface(player, GRAVESTONE_INTERFACE, 2, set.item)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        /*
         * Handles taking a coffin from a grave.
         */

        on(GRAVE_IDS, IntType.SCENERY, "take-coffin") { player, node ->
            val mapping = getPlayerGraveMapping(player, node.id) ?: return@on true
            val coffin = mapping.coffin ?: return@on true
            if (!hasSpaceFor(player, Item(coffin.coffinId))) {
                sendMessage(player, "You need space in your inventory to take the coffin.")
                return@on true
            }

            lock(player, 3)
            player.animate(ANIMATION)
            queueScript(player, 1, QueueStrength.SOFT) {
                if (getPlayerGraveMapping(
                        player,
                        node.id
                    ) === mapping && node.isActive && mapping.coffin == coffin && addItem(player, coffin.coffinId)
                ) {
                    mapping.coffin = null
                    replaceScenery(node.asScenery(), mapping.grave.emptyGraveId, -1)
                    updateScore(player)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        /*
         * Handles placing a coffin into an empty grave.
         */

        onUseWith(IntType.SCENERY, COFFIN_IDS, *EMPTY_GRAVE_IDS) { player, used, target ->
            val coffin = COFFIN_SETS.firstOrNull { it.coffinId == used.id } ?: return@onUseWith true
            val mapping = getPlayerGraveMapping(player, target.id) ?: return@onUseWith true
            if (mapping.coffin != null) return@onUseWith true

            lock(player, 3)
            player.animate(ANIMATION)
            queueScript(player, 1, QueueStrength.SOFT) {
                if (getPlayerGraveMapping(
                        player,
                        target.id
                    ) === mapping && target.isActive && mapping.coffin == null && removeItem(player, used.asItem())
                ) {
                    mapping.coffin = coffin
                    replaceScenery(target.asScenery(), mapping.grave.graveId, -1)
                    updateScore(player)
                    sendMessage(player, "You put the coffin into the grave.")
                }
                return@queueScript stopExecuting(player)
            }
            return@onUseWith true
        }

        /*
         * Handles using other items on graves.
         */

        onUseAnyWith(IntType.SCENERY, *GRAVE_IDS, *EMPTY_GRAVE_IDS) { player, used, _ ->
            if (getRegion(player) == null) return@onUseAnyWith false
            if (used.id !in COFFIN_IDS) {
                sendMessage(player, "Burying that here would be very silly.")
                return@onUseAnyWith true
            }
            return@onUseAnyWith false
        }

        /*
         * Handles use woodcutting tools on dead tree.
         */

        onUseWith(IntType.SCENERY, WOODCUTTING_TOOLS, Scenery.DEAD_TREE_12732) { player, _, _ ->
            if (getRegion(player)?.id == player.location.regionId) {
                sendMessages(
                    player, "You don't need any wood.", "What are you planning on doing, making them a fresh coffin?"
                )
            }
            return@onUseWith true
        }

        /*
         * Handles deposit at mausoleum.
         */

        on(MAUSOLEUM, IntType.SCENERY, "deposit") { player, _ ->
            player.bank.openDepositBox()
            player.bank.refreshDepositBoxInterface()
            return@on true
        }

        /*
         * Handles talk to Leo NPC.
         */

        on(NPCs.LEO_3508, IntType.NPC, "talk-to") { player, npc ->
            openDialogue(player, LeoDialogue(), npc)
            return@on true
        }
    }
}
