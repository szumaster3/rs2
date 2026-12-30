package content.global.skill.thieving

import content.region.kandarin.east_ardougne.diary.plugin.ArdougneCloakPlugin
import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.GameWorld.ticks
import core.game.world.map.zone.impl.BankZone
import core.game.world.update.flag.context.Animation
import shared.consts.*
import shared.consts.Scenery as Objects

/**
 * Handles opening chests and searching them for traps.
 *
 * @author 'Vexia
 */
class ChestThievingPlugin : InteractionListener {
    override fun defineListeners() {
        on(Chests.OBJECT_IDS, IntType.SCENERY, "open") { player, node ->
            Chests.forId(node.id)?.open(player, node as Scenery)
            return@on true
        }

        on(Chests.OBJECT_IDS, IntType.SCENERY, "search for traps") { player, node ->
            Chests.forId(node.id)?.searchTraps(player, node as Scenery)
            return@on true
        }
    }
}

/**
 * Represents the chests available to force open.
 */
private enum class Chests(val objectIds: IntArray, val level: Int, val xp: Double, val rewards: Array<Item>, val respawnTicks: Int) {
    TEN_COIN(intArrayOf(Objects.CHEST_2566), 13, 7.8, arrayOf(Item(Items.COINS_995, 10)), 7),
    NATURE_RUNE(intArrayOf(Objects.CHEST_2567), 28, 25.0, arrayOf(Item(Items.COINS_995, 3), Item(Items.NATURE_RUNE_561, 1)), 8),
    FIFTY_COIN(intArrayOf(Objects.CHEST_2568), 43, 125.0, arrayOf(Item(Items.COINS_995, 50)), 55),
    STEEL_ARROWHEADS(intArrayOf(Objects.CHEST_2573), 47, 150.0, arrayOf(Item(Items.STEEL_ARROWTIPS_41, 5)), 210),
    BLOOD_RUNES(intArrayOf(Objects.CHEST_2569), 59, 250.0, arrayOf(Item(Items.COINS_995, 500), Item(Items.BLOOD_RUNE_565, 2)), 135),
    PALADIN(intArrayOf(Objects.CHEST_2570), 72, 500.0, arrayOf(Item(Items.COINS_995, 1000), Item(Items.RAW_SHARK_383, 1), Item(Items.ADAMANTITE_ORE_449, 1), Item(Items.UNCUT_SAPPHIRE_1623, 1)), 120);

    private var respawnUntil = 0

    private val isRespawning: Boolean
        get() = ticks < respawnUntil

    private fun setRespawn() {
        respawnUntil = ticks + (respawnTicks / 0.6).toInt()
    }

    /**
     * Handles opening the chest.
     * @param player The player attempting to open the chest.
     * @param obj The scenery object representing the chest.
     */
    fun open(player: Player, obj: Scenery) {
        if (isRespawning) {
            sendMessage(player, "It looks like this chest has already been looted.")
        } else {
            lock(player, 2)
            sendMessage(player, "You have activated a trap on the chest.")
            impact(player, hitDamage(player), ImpactHandler.HitsplatType.NORMAL)
        }
    }

    /**
     * Handles searching the chest for traps and opening it.
     * @param player The player attempting to search.
     * @param scenery The scenery object representing the chest.
     */
    fun searchTraps(player: Player, scenery: Scenery) {
        if (!clockReady(player, Clocks.SKILLING)) return
        player.faceLocation(scenery.location)

        if (isRespawning) {
            sendMessage(player, "It looks like this chest has already been looted.")
            return
        }

        if (getStatLevel(player, Skills.THIEVING) < level) {
            animate(player, Animations.HUMAN_OPENCHEST_536, false)
            lock(player, 2)
            sendMessage(player, "You search the chest for traps.")
            sendMessage(player, "You find nothing.", 1)
            return
        }

        if (freeSlots(player) == 0) {
            sendMessage(player, "Not enough inventory space.")
            return
        }

        lock(player, 6)
        animate(player, Animations.HUMAN_OPENCHEST_536, false)
        sendMessage(player, "You find a trap on the chest...")
        player.impactHandler.disabledTicks = 6
        delayClock(player, Clocks.SKILLING, 6)

        queueScript(player, 0, QueueStrength.WEAK) { stage : Int ->
            when(stage){
                0 -> {
                    sendMessage(player, "You disable the trap.")
                    return@queueScript delayScript(player, 2)
                }

                1 -> {
                    animate(player, Animation.create(Animations.HUMAN_OPENCHEST_536))
                    player.faceLocation(scenery.location)
                    sendMessage(player, "You open the chest.")
                    return@queueScript delayScript(player, 2)
                }
                2 -> {
                    rewards.forEach { player.inventory.add(it, player) }
                    sendMessage(player, "You find treasure inside!")
                    rewardXP(player, Skills.THIEVING, xp)
                    if (scenery.isActive) {
                        replaceScenery(scenery, 2574, 3)
                    }
                    setRespawn()
                    if ((this == PALADIN || this == BLOOD_RUNES) && ArdougneCloakPlugin.equippedTier(player) >= 3) {
                        teleport(player, BankZone.ARDOUGNE_EAST_NORTH_BANK.randomWalkableLoc)
                    }
                    return@queueScript stopExecuting(player)
                }

                else -> return@queueScript stopExecuting(player)
            }
        }
    }

    companion object {
        private val byObjectId = HashMap<Int, Chests>().apply {
            for (chest in Chests.values()) {
                for (id in chest.objectIds) putIfAbsent(id, chest)
            }
        }

        fun forId(id: Int): Chests? = byObjectId[id]
        fun hitDamage(player: Player): Int = maxOf(2, player.skills.lifepoints / 12)
        val OBJECT_IDS: IntArray = values().flatMap { it.objectIds.asList() }.toIntArray()
    }
}
