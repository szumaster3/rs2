package content.global.skill.construction.decoration.menagerie

import content.global.skill.construction.BuildHotspot
import content.global.skill.construction.HouseManager
import content.global.skill.construction.Menagerie
import content.global.skill.summoning.pets.Pet
import content.global.skill.summoning.pets.PetDetails
import content.global.skill.summoning.pets.Pets
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.DialogueInterpreter
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import core.tools.RandomFunction

/**
 * Stores resident pets independently of the active follower.
 */
object MenageriePets {
    private const val STORED = "con:menagerie:pets"
    private const val RESIDENTS = "con:menagerie:residents"

    @JvmStatic
    fun storedItems(player: Player): List<Item> = getAttribute(player, STORED, "")
        .split(',').mapNotNull { entry ->
            val hash = entry.toIntOrNull() ?: return@mapNotNull null
            Item(hash ushr 16, 1, hash and 0xffff)
        }

    @JvmStatic
    fun hasStored(player: Player): Boolean = storedItems(player).isNotEmpty()

    private fun save(player: Player, items: List<Item>) {
        if (items.isEmpty()) removeAttribute(player, STORED)
        else setAttribute(player, "/save:$STORED", items.joinToString(",") { it.idHash.toString() })
    }

    fun capacity(player: Player, scenery: Scenery): Int {
        val house = player.houseManager
        if (Menagerie.builtHotspot(player, scenery)?.hotspot != BuildHotspot.PET_HOUSE) return 0
        val room = house.getRoom(scenery.location) ?: return 0
        val shelter = room.getHotspot(BuildHotspot.PET_HOUSE)?.decorationIndex ?: -1
        val feeder = room.getHotspot(BuildHotspot.PET_FEEDER)?.decorationIndex ?: -1
        val houseLimit = when (shelter) {
            0 -> 5
            1 -> 10
            2 -> 15
            in 3..5 -> 30
            else -> return 0
        }
        // Each shelter requires at least its corresponding feeder tier.
        if (feeder !in minOf(shelter, 2)..2) return 0
        return minOf(houseLimit, feederCapacity(feeder))
    }

    /**
     * Maximum pets supported by a built feeder, in decoration order.
     */
    internal fun feederCapacity(decorationIndex: Int): Int = when (decorationIndex) {
        0 -> 5
        1 -> 10
        2 -> 30
        else -> 0
    }

    fun deposit(player: Player, item: Item, scenery: Scenery) {
        val limit = capacity(player, scenery)
        if (limit == 0) {
            sendMessage(player, "You need a pet house and pet feeder in your own menagerie.")
            return
        }
        val id = Pets.menagerieNpcId(item.id)
        if (id <= 0) {
            sendMessage(player, "This pet cannot be placed in the menagerie.")
            return
        }
        val items = storedItems(player).toMutableList()
        if (items.size >= limit) {
            sendMessage(player, "Your pet house is full.")
            return
        }
        val tiles = spawnLocations(player.houseManager)
        if (tiles.isEmpty()) {
            sendMessage(player, "There is no room for your pet here.")
            return
        }
        val inventory = player.inventory
        val slot = item.slot
        if (slot !in 0 until inventory.capacity() || inventory.get(slot)?.idHash != item.idHash) return
        val manager = player.familiarManager
        val stored = Item(item.id, 1, item.charge)
        // A pet's individual identifier must not be shared with another member of its family.
        val family = Pets.forId(item.id)
        val otherItems = items + inventory.toArray().filterNotNull().filter { it.slot != slot } +
            player.bank.toArray().filterNotNull() + listOfNotNull((manager.familiar as? Pet)?.let {
                Item(it.itemId, 1, it.details.individual)
            })
        val familyCharges = otherItems.filter {
            if (family == null) it.id == item.id else Pets.forId(it.id) == family
        }.map { it.charge }.toHashSet()
        val originalDetails = if (otherItems.any { it.idHash == stored.idHash }) null else manager.petDetails[stored.idHash]
        if (stored.charge in familyCharges) {
            val free = (0..0xffff).firstOrNull { charge ->
                charge !in familyCharges && ((item.id shl 16) or charge) !in manager.petDetails
            } ?: return
            stored.charge = free
        }
        if (!inventory.remove(Item(item.id, 1, item.charge), slot, true)) return
        if (family != null) {
            if (originalDetails != null && stored.idHash != item.idHash) manager.petDetails.remove(item.idHash)
            val details = originalDetails ?: PetDetails(if (family.growthRate == 0.0) 100.0 else 0.0)
            details.individual = stored.charge
            details.feedFully()
            manager.petDetails[stored.idHash] = details
        }
        items.add(stored)
        save(player, items)
        syncResidents(player, items, tiles)
        val overgrown = Pets.isOvergrownCat(stored.id)
        sendMessage(player, when {
            Pets.isWilyCat(stored.id) -> "Your wily cat jumps into the pet house!"
            overgrown -> "It's a tight fit, but your overgrown cat squeezes into the pet house."
            else -> "Your pet clambers into the pet house."
        })
    }

    fun withdraw(player: Player, resident: MenageriePetNPC) {
        if (resident.owner !== player || !canInteract(player, resident)) {
            sendMessage(player, "This isn't your pet.")
            return
        }
        val items = storedItems(player).toMutableList()
        val index = items.indexOfFirst { it.idHash == resident.itemHash }
        if (index < 0) return
        take(player, items, index)
    }

    /**
     * Withdraws the exact stored item selected in the pet house interface.
     */
    fun withdraw(player: Player, scenery: Scenery, slot: Int, itemHash: Int) {
        if (!player.location.withinDistance(scenery.location, 3) ||
            Menagerie.builtHotspot(player, scenery)?.hotspot != BuildHotspot.PET_HOUSE) return
        val items = storedItems(player).toMutableList()
        if (items.getOrNull(slot)?.idHash != itemHash) return
        take(player, items, slot)
    }

    private fun take(player: Player, items: MutableList<Item>, index: Int) {
        val item = items[index]
        if (player.inventory.freeSlots() == 0 || !player.inventory.add(item)) {
            sendMessage(player, "You don't have enough room in your inventory.")
            return
        }
        items.removeAt(index)
        save(player, items)
        Pets.forId(item.id)?.let { family ->
            val details = player.familiarManager.petDetails.getOrPut(item.idHash) {
                PetDetails(if (family.growthRate == 0.0) 100.0 else 0.0)
            }
            details.individual = item.charge
            details.feedFully()
        }
        val active = getAttribute<List<MenageriePetNPC>>(player, RESIDENTS, emptyList())
        val remaining = active.filter { resident ->
            if (resident.itemHash != item.idHash) true
            else {
                if (resident.isActive) resident.clear()
                false
            }
        }
        if (remaining.isEmpty()) removeAttribute(player, RESIDENTS)
        else setAttribute(player, RESIDENTS, remaining)
        val overgrown = Pets.isOvergrownCat(item.id)
        sendMessage(player, when {
            Pets.isWilyCat(item.id) -> "Your wily cat jumps out of the menagerie!"
            overgrown -> "With a lot of strain, you take your overgrown cat out of the menagerie."
            else -> "You take your pet out of the menagerie."
        })
    }

    private fun canInteract(player: Player, resident: MenageriePetNPC): Boolean =
        resident.isActive && resident.owner.houseManager.isInHouse(player) &&
            player.location.regionId == resident.location.regionId &&
            player.location.z == resident.location.z &&
            resident.location.regionId == resident.owner.houseManager.houseRegion?.id &&
            getAttribute<List<MenageriePetNPC>>(resident.owner, RESIDENTS, emptyList()).any { it === resident }

    fun interact(player: Player, resident: MenageriePetNPC) {
        if (!canInteract(player, resident)) return
        if (resident.owner === player) {
            openDialogue(player, ResidentDialogue(resident), resident)
        } else {
            talk(player, resident)
        }
    }

    private fun talk(player: Player, resident: MenageriePetNPC) {
        if (!canInteract(player, resident)) return
        val dialogueId = Pets.menagerieDialogueNpcId(resident.itemHash ushr 16)
        if (dialogueId > 0 && DialogueInterpreter.contains(dialogueId)) {
            openDialogue(player, dialogueId, resident)
        } else {
            // Use the server's standard unhandled-interaction feedback until a dialogue is available.
            sendMessage(player, "Nothing interesting happens.")
        }
    }

    private class ResidentDialogue(private val resident: MenageriePetNPC) : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            val p = player ?: return
            when (stage) {
                0 -> options("Talk-to", "Take pet out of the menagerie").also { stage++ }
                1 -> {
                    end()
                    if (!canInteract(p, resident)) return
                    when (buttonID) {
                        1 -> talk(p, resident)
                        2 -> withdraw(p, resident)
                    }
                }
            }
        }
    }

    private fun spawnLocations(house: HouseManager): List<Location> {
        val room = Menagerie.findRoom(house) ?: return emptyList()
        val region = house.houseRegion ?: return emptyList()
        val base = region.baseLocation.transform(room[0] * 8, room[1] * 8, 0)
        val tiles = mutableListOf<Location>()
        for (x in 1..6) for (y in 1..6) {
            val tile = base.transform(x, y, 0)
            if (!RegionManager.isClipped(tile)) tiles.add(tile)
        }
        return tiles
    }

    /**
     * The house region has been rebuilt, so all residents must be recreated.
     */
    fun refresh(player: Player) {
        clear(player)
        syncResidents(player, storedItems(player), spawnLocations(player.houseManager))
    }

    /**
     * Storage changes in the same region must not reset existing residents.
     */
    private fun syncResidents(player: Player, items: List<Item>, tiles: List<Location>) {
        val house = player.houseManager
        val regionId = house.houseRegion?.id
        val expected = items.map { it.idHash }.toHashSet()
        val existing = mutableMapOf<Int, MenageriePetNPC>()
        for (resident in getAttribute<List<MenageriePetNPC>>(player, RESIDENTS, emptyList())) {
            if (resident.isActive && resident.owner === player && regionId != null &&
                resident.location.regionId == regionId && resident.itemHash in expected &&
                resident.itemHash !in existing) {
                existing[resident.itemHash] = resident
            } else if (resident.isActive) {
                resident.clear()
            }
        }

        val residents = mutableListOf<MenageriePetNPC>()
        for ((index, item) in items.withIndex()) {
            val current = existing[item.idHash]
            if (current != null) {
                residents.add(current)
                continue
            }
            val id = Pets.menagerieNpcId(item.id)
            if (id <= 0 || tiles.isEmpty()) continue
            val location = Location.create(tiles[index % tiles.size])
            val resident = MenageriePetNPC(player, item.idHash, id, location)
            resident.init()
            resident.setRespawn(false)
            resident.setAggressive(false)
            resident.setCombatRange(0)
            resident.setWalkRadius(5)
            val stationary = Pets.isStationaryResident(item.id)
            resident.setNeverWalks(stationary)
            resident.setWalks(!stationary)
            residents.add(resident)
        }
        if (residents.isEmpty()) removeAttribute(player, RESIDENTS)
        else setAttribute(player, RESIDENTS, residents)
    }

    fun clear(player: Player) {
        for (npc in getAttribute<List<MenageriePetNPC>>(player, RESIDENTS, emptyList())) {
            if (npc.isActive) npc.clear()
        }
        removeAttribute(player, RESIDENTS)
    }
}

/**
 * A house resident is not an active summoning familiar.
 */
class MenageriePetNPC(val owner: Player, val itemHash: Int, id: Int, location: Location) : NPC(id, location) {
    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean = false

    override fun getMovementDestination(): Location {
        val house = owner.houseManager
        val current = location
        if (Pets.isStationaryResident(itemHash ushr 16) || current.regionId != house.houseRegion?.id) return current
        repeat(8) {
            val dx = RandomFunction.randomInclusive(-3, 3)
            val dy = RandomFunction.randomInclusive(-3, 3)
            if (dx == 0 && dy == 0) return@repeat

            val next = current.transform(dx, dy, 0)
            if (next.regionId != current.regionId || house.getRoom(next) == null || RegionManager.isClipped(next)) {
                return@repeat
            }

            val path = Pathfinder.find(this, next, false, Pathfinder.DIRECT)
            if (path.isSuccessful && !path.isMoveNear) return next
        }
        return current
    }
}
