package content.minigame.shades_of_mortton

import content.data.Quests
import core.api.*
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC as GameNPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Scenery as SceneryIds

/**
 * Handles funeral pyres, catacomb doors and shade key chests.
 * @author oftheshire
 */
class MorttonPyrePlugin : InteractionListener {
    private data class Pyre(val owner: Player, val base: Scenery, val log: LogType, val stand: Location,
                            val logsId: Int, val remainsId: Int, var shade: Int = -1,
                            var deadline: Int = 0, var burning: Boolean = false, var rewarded: Boolean = false,
                            var spirit: GameNPC? = null)

    private val pyres = HashMap<Location, Pyre>()
    private val logs = LogType.values().associateBy { it.pyreLogId }

    override fun defineListeners() {
        onUseWith(IntType.SCENERY, logs.keys.toIntArray(), *emptyPyres) { player, used, with ->
            val node = with.asScenery()
            val log = logs[used.id] ?: return@onUseWith false
            if (getDynLevel(player, Skills.FIREMAKING) < log.requiredLevel) {
                sendMessage(player, "You need a Firemaking level of ${log.requiredLevel} to light this pyre.")
                return@onUseWith true
            }
            if (pyres.containsKey(node.location) || pyres.values.any { it.owner === player }) {
                sendMessage(player, "You can only use one pyre at a time.")
                return@onUseWith true
            }
            val stand = findStand(node) ?: run {
                sendMessage(player, "This funeral pyre is unavailable.")
                return@onUseWith true
            }
            if (!node.isActive || !removeItem(player, Item(used.id))) return@onUseWith true
            val index = emptyPyres.indexOf(node.id)
            val state = Pyre(player, node, log, stand, loadedPyres[index], readyPyres[index], deadline = getWorldTicks() + TIMEOUT)
            if (!replacePyre(node, state.logsId)) {
                addItemOrDrop(player, used.id, 1)
                return@onUseWith true
            }
            pyres[node.location] = state
            registerLogoutListener(player, PYRE_LOGOUT) {
                clearPyre(state, logout = true)
            }
            submitWorldPulse(object : Pulse(1) {
                override fun pulse(): Boolean {
                    if (pyres[node.location] !== state) return true
                    if (!state.owner.isActive || state.owner.session?.isActive != true ||
                        getWorldTicks() >= state.deadline) {
                        clearPyre(state)
                        return true
                    }
                    return false
                }
            })
            sendMessage(player, "You put some logs on the pyre.")
            return@onUseWith true
        }

        onUseWith(IntType.SCENERY, shadeRemains, *loadedPyres) { player, used, with ->
            val node = with.asScenery()
            val state = pyres[node.location]
            if (state == null || state.owner !== player || state.burning || state.shade != -1 || node.id != state.logsId || !node.isActive) {
                sendMessage(player, "This is not your pyre.")
                return@onUseWith true
            }
            val index = shadeRemains.indexOf(used.id)
            if (index < 0 || state.log.prayerExperience[index] < 0) {
                sendMessage(player, "These logs are not powerful enough to burn this shade.")
                return@onUseWith true
            }
            if (removeItem(player, Item(used.id))) {
                if (!replacePyre(node, state.remainsId)) {
                    addItemOrDrop(player, used.id, 1)
                    return@onUseWith true
                }
                state.shade = index
                state.deadline = getWorldTicks() + TIMEOUT
                sendMessage(player, "You place the shades remains on the logs.")
            }
            return@onUseWith true
        }
        onUseWith(IntType.SCENERY, Items.TINDERBOX_590, *readyPyres) { player, _, with ->
            lightPyre(player, with.asScenery())
            return@onUseWith true
        }
        on(readyPyres, IntType.SCENERY, "light") { player, node ->
            lightPyre(player, node.asScenery())
            return@on true
        }

        on(SceneryIds.WOODEN_DOORS_31294, IntType.SCENERY, "open") { player, node ->
            if (!isQuestComplete(player, Quests.SHADES_OF_MORTTON.questName)) {
                sendMessage(player, "You need to complete the Shades of Mort'ton Quest to access this.")
            } else if (allKeys.none { inInventory(player, it) }) {
                sendMessage(player, "You need a Shade key to unlock the doors.")
            } else if (validArrival(entrance, SceneryIds.SOLID_BRONZE_DOOR_34947)) {
                val door = node.asScenery()
                if (!door.isActive) return@on true
                val origin = player.location
                val duration = animationDuration(core.game.world.update.flag.context.Animation(Animations.HUMAN_OPENHIGHCUPBOARD_542)) + 1
                player.locks.lockStationaryAnimation(duration + 1)
                animate(player, Animations.HUMAN_OPENHIGHCUPBOARD_542)
                playAudio(player, Sounds.DOOR_OPEN_62)
                replaceScenery(door, SceneryIds.WOODEN_DOORS_31295, maxOf(5, duration + 1))
                sendMessage(player, "You use your Shade key to unlock the doors.")
                submitWorldPulse(object : Pulse(duration) {
                    override fun pulse(): Boolean {
                        if (player.isActive && player.session?.isActive == true && player.location == origin &&
                            isQuestComplete(player, Quests.SHADES_OF_MORTTON.questName) &&
                            allKeys.any { inInventory(player, it) } && validArrival(entrance, SceneryIds.SOLID_BRONZE_DOOR_34947)) {
                            teleport(player, entrance)
                        }
                        return true
                    }
                })
            } else sendMessage(player, "The entrance to the tombs is unavailable.")
            return@on true
        }
        on(SceneryIds.SOLID_BRONZE_DOOR_34947, IntType.SCENERY, "open") { player, _ ->
            if (validArrival(exit, SceneryIds.WOODEN_DOORS_31294)) {
                sendMessage(player, "You make your way back out of the Shade tombs.")
                teleport(player, exit)
            } else sendMessage(player, "The exit from the tombs is unavailable.")
            return@on true
        }
        for (tier in tombDoors.indices) {
            on(tombDoors[tier], IntType.SCENERY, "open") { player, node ->
                if (allKeys.drop(tier * 5).none { inInventory(player, it) }) {
                    sendMessage(player, "You need a ${keyTypes[tier]} key or better to open this door.")
                } else {
                    val door = node.asScenery()
                    if (door.isActive && DoorActionHandler.handleAutowalkDoor(player, door,
                            DoorActionHandler.getEndLocation(player, door), null, door.id, -1)) {
                        sendMessage(player, "You open the ominous tomb door.")
                    }
                }
                return@on true
            }
        }
        for (index in closedChests.indices) {
            on(closedChests[index], IntType.SCENERY, "open") { player, node ->
                val chest = node.asScenery()
                val key = allKeys[index]
                if (!chest.isActive) return@on true
                if (!inInventory(player, key)) {
                    sendMessage(player, "You need a ${keyTypes[index / 5]} key with a ${keyColors[index % 5]} trim to open this chest.")
                    return@on true
                }
                val reward = ShadeChestRewards.generateLoot(ChestTier.values()[index / 5], KeyLoop.values()[index % 5], player)
                if (reward.isEmpty() || !removeItem(player, Item(key))) return@on true
                replaceScenery(chest, openChests[index], 2)
                playAudio(player, Sounds.CHEST_OPEN_52)
                reward.forEach { addItemOrDrop(player, it.id, it.amount) }
                val coins = reward.drop(1).firstOrNull { it.id == Items.COINS_995 }
                val paste = reward.drop(1).firstOrNull { it.id == Items.SWAMP_PASTE_1941 }
                val message = "You find some treasure${if (coins != null) " and ${coins.amount} gold coins" else ""}. The key strangely dissolves in the chest lock."
                if (coins == null) sendItemDialogue(player, reward.first(), message)
                else sendDoubleItemDialogue(player, reward.first(), Item(Items.COINS_6964), message)
                if (paste != null) addDialogueAction(player) { p, _ ->
                    sendItemDialogue(p, Items.SWAMP_PASTE_1941, "You find ${paste.amount} doses of swamp paste at the bottom of the chest.")
                }
                return@on true
            }
        }
    }

    private fun lightPyre(player: Player, node: Scenery) {
        val state = pyres[node.location]
        if (state == null || state.owner !== player || state.burning || state.shade < 0 || node.id != state.remainsId || !node.isActive) {
            sendMessage(player, "This is not your pyre.")
            return
        }
        if (!inInventory(player, Items.TINDERBOX_590)) {
            sendMessage(player, "You do not have the required items to light this.")
            return
        }
        if (getDynLevel(player, Skills.FIREMAKING) < state.log.requiredLevel) {
            sendMessage(player, "You need a Firemaking level of ${state.log.requiredLevel} to light this pyre.")
            return
        }
        state.burning = true
        state.deadline = getWorldTicks() + 15
        player.locks.lockStationaryAnimation(12)
        animate(player, Animations.HUMAN_CREATEFIRE_733)
        sendMessage(player, "You attempt to light the funeral pyre.")
        var ticks = 0
        submitWorldPulse(object : Pulse(1) {
            override fun pulse(): Boolean {
                if (pyres[node.location] !== state || !player.isActive || player.session?.isActive != true ||
                    player.location.z != node.location.z || !player.location.withinDistance(node.location, 5)) {
                    clearPyre(state)
                    return true
                }
                when (++ticks) {
                    4 -> {
                        resetAnimator(player)
                        sendGraphics(shared.consts.Graphics.TEMPLE_PYRE_FIRE_292, node.centerLocation)
                    }
                    6 -> {
                        state.spirit = GameNPC.create(NPCs.SHADE_HEAVEN_1242, node.centerLocation).also {
                            it.isWalks = false
                            it.init()
                        }
                        playAudio(player, Sounds.SHADE_SIGH748)
                    }
                    10 -> {
                        shadeKeyReward(player, shadeRemains[state.shade], state.stand)
                        state.rewarded = true
                        rewardXP(player, Skills.FIREMAKING, state.log.experience)
                        rewardXP(player, Skills.PRAYER, state.log.prayerExperience[state.shade])
                    }
                    11 -> {
                        clearPyre(state)
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun clearPyre(state: Pyre, logout: Boolean = false) {
        val loc = state.base.location
        if (pyres[loc] !== state) return
        pyres.remove(loc)
        if (!logout) clearLogoutListener(state.owner, PYRE_LOGOUT)
        state.spirit?.clear()
        state.spirit = null
        val current = objectAt(loc, state.remainsId) ?: objectAt(loc, state.logsId)
        if (current != null) replacePyre(current, state.base.id)
        if (!state.rewarded) {
            addItemOrBank(state.owner, state.log.pyreLogId)
            if (state.shade >= 0) addItemOrBank(state.owner, shadeRemains[state.shade])
            if (!logout && state.owner.session?.isActive == true) {
                sendMessage(state.owner, "The unused pyre materials have been returned to you.")
            }
        }
    }

    private fun replacePyre(node: Scenery, id: Int): Boolean =
        SceneryBuilder.replace(node, node.transform(id, node.rotation, node.location), true, true)

    private fun objectAt(location: Location, id: Int): Scenery? =
        RegionManager.getObject(location.z, location.x, location.y, id)

    private fun hasStand(loc: Location): Boolean = standIds.any { objectAt(loc, it) != null }

    private fun findStand(node: Scenery): Location? {
        pyreLocs.firstOrNull { it[0] == node.location }?.get(1)?.let {
            if (hasStand(it)) return it
        }
        // New map variants may move the origin. Require an unambiguous nearby stand.
        val origin = node.centerLocation
        if (node.location.x !in 3460..3512 || node.location.y !in 3264..3299 || node.location.z != 0) return null
        val candidates = ArrayList<Location>()
        for (dx in -3..3) for (dy in -3..3) {
            val candidate = origin.transform(dx, dy, 0)
            if (hasStand(candidate)) candidates.add(candidate)
        }
        val ordered = candidates.sortedBy { it.getDistance(origin) }
        val nearest = ordered.firstOrNull() ?: return null
        return if (ordered.size == 1 || nearest.getDistance(origin) < ordered[1].getDistance(origin)) nearest else null
    }

    private fun validArrival(loc: Location, doorId: Int): Boolean {
        if (!RegionManager.isLandscape(loc) || RegionManager.isClipped(loc)) return false
        for (dx in -5..5) for (dy in -5..5) {
            if (objectAt(loc.transform(dx, dy, 0), doorId) != null) return true
        }
        return false
    }

    companion object {
        private const val TIMEOUT = 50
        private const val PYRE_LOGOUT = "mortton:pyre"
        private val emptyPyres = intArrayOf(SceneryIds.FUNERAL_PYRE_4093, SceneryIds.FUNERAL_PYRE_30467)
        private val loadedPyres = intArrayOf(SceneryIds.FUNERAL_PYRE_4094, SceneryIds.FUNERAL_PYRE_30468)
        private val readyPyres = intArrayOf(SceneryIds.FUNERAL_PYRE_4100, SceneryIds.FUNERAL_PYRE_30478)
        private val standIds = intArrayOf(SceneryIds.STONE_STAND_4065, SceneryIds.STONE_STAND_30488)
        private val entrance = Location.create(3493, 9725, 0)
        private val exit = Location.create(3484, 3323, 0)
        private val tombDoors = intArrayOf(SceneryIds.SOLID_BRONZE_DOOR_4106, SceneryIds.SOLID_STEEL_DOOR_4107, SceneryIds.SOLID_BLACK_DOOR_4108, SceneryIds.SOLID_SILVER_DOOR_4109)
        private val closedChests = (4111..4130).toList().toIntArray()
        private val openChests = intArrayOf(SceneryIds.BRONZE_CHEST_4131) + (10607..10625).toList().toIntArray()
        private val keyTypes = arrayOf("bronze", "steel", "black", "silver")
        private val keyColors = arrayOf("red", "brown", "crimson", "black", "purple")
        private val allKeys = (3450..3469).toList().toIntArray()
        private val shadeKeysBronze = allKeys.copyOfRange(0, 5)
        private val shadeKeysSteel = allKeys.copyOfRange(5, 10)
        private val shadeKeysBlack = allKeys.copyOfRange(10, 15)
        private val shadeKeysSilver = allKeys.copyOfRange(15, 20)
        private val shadeRemains = intArrayOf(Items.LOAR_REMAINS_3396, Items.PHRIN_REMAINS_3398,
            Items.RIYL_REMAINS_3400, Items.ASYN_REMAINS_3402, Items.FIYR_REMAINS_3404)

        private val pyreLocs = arrayOf(
            // first loc is pyre location, second loc is its stone stand location
            arrayOf(Location(3465, 3295, 0), Location(3465, 3298, 0)), // pyre 00
            arrayOf(Location(3462, 3294, 0), Location(3461, 3294, 0)), // pyre 01
            arrayOf(Location(3465, 3291, 0), Location(3465, 3290, 0)), // pyre 02
            arrayOf(Location(3466, 3294, 0), Location(3469, 3294, 0)), // pyre 03

            arrayOf(Location(3465, 3283, 0), Location(3465, 3286, 0)), // pyre 04
            arrayOf(Location(3462, 3282, 0), Location(3461, 3282, 0)), // pyre 05
            arrayOf(Location(3465, 3279, 0), Location(3465, 3278, 0)), // pyre 06
            arrayOf(Location(3466, 3282, 0), Location(3469, 3282, 0)), // pyre 07

            arrayOf(Location(3467, 3271, 0), Location(3467, 3274, 0)), // pyre 08
            arrayOf(Location(3464, 3270, 0), Location(3463, 3270, 0)), // pyre 09
            arrayOf(Location(3467, 3267, 0), Location(3467, 3266, 0)), // pyre 10
            arrayOf(Location(3468, 3270, 0), Location(3471, 3270, 0)), // pyre 11

            arrayOf(Location(3476, 3269, 0), Location(3476, 3272, 0)), // pyre 12
            arrayOf(Location(3473, 3268, 0), Location(3472, 3268, 0)), // pyre 13
            arrayOf(Location(3476, 3265, 0), Location(3476, 3264, 0)), // pyre 14
            arrayOf(Location(3477, 3268, 0), Location(3480, 3268, 0)), // pyre 15

            arrayOf(Location(3500, 3269, 0), Location(3500, 3272, 0)), // pyre 16
            arrayOf(Location(3497, 3268, 0), Location(3496, 3268, 0)), // pyre 17
            arrayOf(Location(3500, 3265, 0), Location(3500, 3264, 0)), // pyre 18
            arrayOf(Location(3501, 3268, 0), Location(3504, 3268, 0)), // pyre 19

            arrayOf(Location(3507, 3276, 0), Location(3507, 3279, 0)), // pyre 20
            arrayOf(Location(3504, 3275, 0), Location(3503, 3275, 0)), // pyre 21
            arrayOf(Location(3507, 3272, 0), Location(3507, 3271, 0)), // pyre 22
            arrayOf(Location(3508, 3275, 0), Location(3511, 3275, 0)), // pyre 23
        )

        // rewards the shade key or coins from burning the shade
        // My source was OSRS (ugh) and sanity checking against period youtube videos. https://oldschool.runescape.wiki/w/Shades_of_Mort%27ton_(minigame)
        private fun shadeKeyReward(player: Player, shadeId: Int, standLoc: Location) {
            val roll = RandomFunction.random(1000)
            var rewardId = -1
            var rewardAmount = 1

            // note: all of these random selects do NOT go to the top number. (200, 301) gives you a number from 200-300

            when (shadeId) {
                Items.LOAR_REMAINS_3396 -> {
                    // rewards: 21% chance of 200-300 coins, 79% chance of bronze key red/brown/crimson
                    if (roll < 210) {
                        rewardId = Items.COINS_995
                        rewardAmount = RandomFunction.random(200, 301)
                    } else {
                        rewardId = shadeKeysBronze[RandomFunction.random(0, 3)]
                    }
                }

                Items.PHRIN_REMAINS_3398 -> {
                    // rewards: 21% chance of 400-500 coins, 12.5% chance of bronze key black/purple, 66.5% chance of steel key red/brown/crimson
                    if (roll < 210) {
                        rewardId = Items.COINS_995
                        rewardAmount = RandomFunction.random(400, 501)
                    } else if (roll < 335) { // 210 + 125 = 335
                        rewardId = shadeKeysBronze[RandomFunction.random(3, 5)]
                    } else {
                        rewardId = shadeKeysSteel[RandomFunction.random(0, 3)]
                    }
                }

                Items.RIYL_REMAINS_3400 -> {
                    // rewards: 21% chance of 600-700 coins, 12.5% chance of steel key black/purple, 66.5% chance of black key red/brown/crimson
                    if (roll < 210) {
                        rewardId = Items.COINS_995
                        rewardAmount = RandomFunction.random(600, 701)
                    } else if (roll < 335) { // 210 + 125 = 335
                        rewardId = shadeKeysSteel[RandomFunction.random(3, 5)]
                    } else {
                        rewardId = shadeKeysBlack[RandomFunction.random(0, 3)]
                    }
                }

                Items.ASYN_REMAINS_3402 -> {
                    // rewards: 21% chance of 800-900 coins, 28.2% chance of black key crimson/black/purple, 50.8% chance of silver key red/brown
                    if (roll < 210) {
                        rewardId = Items.COINS_995
                        rewardAmount = RandomFunction.random(800, 901)
                    } else if (roll < 492) { // 210 + 282 = 492
                        rewardId = shadeKeysBlack[RandomFunction.random(2, 5)]
                    } else {
                        rewardId = shadeKeysSilver[RandomFunction.random(0, 2)]
                    }
                }

                Items.FIYR_REMAINS_3404 -> {
                    // rewards: 21% chance of 2000-4000 coins, 79% chance of silver key red/brown/black/crimson/purple
                    if (roll < 210) {
                        rewardId = Items.COINS_995
                        rewardAmount = RandomFunction.random(2000, 4001)
                    } else {
                        rewardId = shadeKeysSilver[RandomFunction.random(0, 5)]
                    }
                }
            }

            // spawn the grounditem reward
            if (rewardId != -1) {
                // Use the existing ground item lifetime.
                produceGroundItem(player, rewardId, rewardAmount, standLoc)
                sendGraphics(Graphics(shared.consts.Graphics.SMOKEPUFF_2_86, 100), standLoc) // Upstream smoke effect.
            }
        }

    }
}
