package content.global.activity.creature_creation

import content.data.Quests
import content.region.kandarin.east_ardougne.diary.plugin.ArdougneCloakPlugin
import core.game.node.item.Item
import core.tools.RandomFunction

import core.api.*
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.scenery.Scenery as SceneryNode
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.music.MusicEntry
import core.game.world.map.Location
import core.game.world.map.RegionManager
import shared.consts.*

/**
 * Handles interactions related to creature creation.
 */
class CreatureCreationPlugin : InteractionListener {

    private val allMaterialIds = CreatureCreation.values().flatMap { it.materials }.distinct().toIntArray()

    override fun defineListeners() {

        /*
         * Handles entrance to creature creation area.
         */

        on(Scenery.TRAPDOOR_21921, IntType.SCENERY, "open") { player, _ ->
            if (!hasRequirement(player, Quests.TOWER_OF_LIFE.questName, false)) {
                sendDialogue(player, "The trapdoor won't open.")
                return@on true
            }
            playAudio(player,  Sounds.TRAP_DOOR_OPEN_89)
            setVarbit(player, Vars.VARBIT_TOL_TRAPDOOR_3372, 1)
            sendMessage(player, "You open the trapdoor.")
            return@on true
        }

        /*
         * Handles close the trapdoor.
         */

        on(Scenery.TRAPDOOR_21922, IntType.SCENERY, "close") { player, _ ->
            playAudio(player,  Sounds.TRAP_DOOR_CLOSE_88)
            setVarbit(player, Vars.VARBIT_TOL_TRAPDOOR_3372, 0)
            sendMessage(player, "You close the trapdoor.")
            return@on true
        }

        /*
         * Handles interaction with the symbol of life scenery.
         */

        on(Scenery.SYMBOL_OF_LIFE_21893, IntType.SCENERY, "inspect") { player, node ->
            CreatureCreation.forLocation(node.location)?.let { symbol ->
                val altarCharge = getAltarCharge(node.asScenery())
                val placedItems = symbol.materials.filter { itemId -> (altarCharge and (1 shl itemId)) != 0 }
                if (placedItems.isNotEmpty()) {
                    sendMessage(player, "You already placed the ${placedItems.joinToString(", ") { getItemName(it) }} on the altar!")
                }

                sendDialogue(player, "You see some text scrolled above the altar on a symbol...")
                addDialogueAction(player) { _, _ ->
                    sendDoubleItemDialogue(
                        player,
                        symbol.materials.elementAt(0),
                        symbol.materials.elementAt(1),
                        "${symbol.description}..."
                    )
                }
            }
            return@on true
        }

        /*
         * Handles add the resources to symbol of life
         */

        onUseWith(IntType.SCENERY, allMaterialIds, Scenery.SYMBOL_OF_LIFE_21893) { player, used, with ->
            val item = used.asItem()
            val altar = with.asScenery()
            val symbol = CreatureCreation.forItemId(item.id) ?: return@onUseWith true
            if (altar.location != symbol.location || !isCurrentAltar(altar)) {
                sendMessage(player, "You can't reach.")
                return@onUseWith true
            }

            val currentCharge = getAltarCharge(altar)
            val materialBit = 1 shl item.id
            val itemName = getItemName(item.id).lowercase()

            if (currentCharge and materialBit != 0) {
                sendMessage(player, "You already placed the $itemName on the altar!")
            } else if (removeItem(player, item.id)) {
                player.lock(1)
                animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                sendDialogueLines(player, "You place the $itemName on the altar.")
                setCharge(altar, currentCharge or materialBit)
            }
            return@onUseWith true
        }

        /*
         * Handles activating the symbol of life scenery.
         */

        on(Scenery.SYMBOL_OF_LIFE_21893, IntType.SCENERY, "activate") { player, node ->
            val altar = node.asScenery()
            val symbol = CreatureCreation.forLocation(altar.location)
            if (symbol != null) {
                if (hasMaterials(altar, symbol)) {
                    activateAltar(player, symbol, altar)
                } else {
                    sendNPCDialogue(player, NPCs.HOMUNCULUS_5581, "You no haveee the two materials need.", Chathead.OLD_NORMAL)
                }
            }
            return@on true
        }

        /*
         * Handles climb to 2nd floor of tower of life.
         */

        on(Scenery.STAIRS_21871, IntType.SCENERY, "climb-up") { player, _ ->
            val musicId = Music.WORK_WORK_WORK_237
            player.musicPlayer.play(MusicEntry.forId(musicId))
            if (!player.musicPlayer.hasUnlocked(musicId)) {
                player.musicPlayer.unlock(musicId)
            }
            return@on true
        }
    }

    /**
     * Activates the altar with the provided materials.
     */
    private fun activateAltar(player: Player, symbol: CreatureCreation, altar: SceneryNode) {
        sendNPCDialogue(player, NPCs.HOMUNCULUS_5581, "You have the materials needed. Here goes!", Chathead.OLD_NORMAL)
        addDialogueAction(player) { _, button ->
            if (button >= 5) {
                if (!isCurrentAltar(altar) || !hasMaterials(altar, symbol)) {
                    sendMessage(player, "Nothing interesting happens.")
                    return@addDialogueAction
                }
                player.lock(2)
                setCharge(altar, 0)
                animateScenery(altar, Animations.TOL_LIFESYMBOL_GLOW_5844)
                spawnCreature(player, symbol)
            } else {
                player.sendMessage("Nothing interesting happens.")
            }
        }
    }

    /**
     * Spawns the npc for the given symbol.
     */
    private fun spawnCreature(player: Player, symbol: CreatureCreation) {
        val spawnLocation = if (symbol.location == UNICOW_SPAWN_BASE)
            Location.getRandomLocation(UNICOW_SPAWN_RANDOM_BASE, 2, true)
        else
            Location.create(symbol.location.x - 1, symbol.location.y - 3, 0)

        val creature = core.game.node.entity.npc.NPC.create(symbol.npcId, spawnLocation)
        playAudio(player, Sounds.TOL_CREATURE_APPEAR_3417)
        runTask(player, 2) {
            creature.isWalks = true
            creature.isNeverWalks = false
            creature.isAggressive = true
            creature.isRespawn = false
            creature.init()
            creature.attack(player)
        }
    }

    private fun isCurrentAltar(altar: SceneryNode): Boolean {
        val location = altar.location
        return altar.isActive && RegionManager.getObject(location.z, location.x, location.y, altar.id) === altar
    }

    private fun getAltarCharge(altar: SceneryNode): Int =
        getCharge(altar).let { if (it == DEFAULT_SCENERY_CHARGE) 0 else it }

    private fun hasMaterials(altar: SceneryNode, symbol: CreatureCreation): Boolean {
        val charge = getAltarCharge(altar)
        return charge and symbol.materialMask == symbol.materialMask
    }

    companion object {
        private const val DEFAULT_SCENERY_CHARGE = 1000
        private val UNICOW_SPAWN_BASE = Location(3018, 4410, 0)
        private val UNICOW_SPAWN_RANDOM_BASE = Location(3022, 4403, 0)

        /**
         * Converts eligible creature products to notes according to the equipped Ardougne cloak.
         * Ordinary drops, including bones and charms, are left unchanged.
         */
        @JvmStatic
        fun applyCloakReward(npcId: Int, player: Player, drops: MutableList<Item>) {
            val creature = CreatureCreation.values().firstOrNull { it.npcId == npcId } ?: return
            val chance = when (ArdougneCloakPlugin.equippedTier(player)) {
                1 -> 25
                2 -> 50
                3 -> 100
                else -> return
            }
            for (index in drops.indices) {
                val item = drops[index]
                if (item.id !in creature.materials || !item.definition.isUnnoted || item.definition.noteId < 0) continue
                if (RandomFunction.random(100) < chance) drops[index] = note(item)
            }
        }
    }
}

/**
 * Represents the creature creation combinations.
 */
private enum class CreatureCreation(
    val npcId: Int,
    val location: Location,
    val materials: Set<Int>,
    val description: String
) {
    NEWROOST(   NPCs.TOL_NEWTROOST_5597,  Location(3058, 4410, 0), setOf(Items.FEATHER_314, Items.EYE_OF_NEWT_221), "Feather of chicken and eye of newt"),
    UNICOW(     NPCs.TOL_UNICOW_5603,     Location(3018, 4410, 0), setOf(Items.COWHIDE_1739, Items.UNICORN_HORN_237), "Horn of unicorn and hide of cow"),
    SPIDINE(    NPCs.TOL_SPIDINE_5594,    Location(3043, 4361, 0), setOf(Items.RED_SPIDERS_EGGS_223, Items.RAW_SARDINE_327), "Red spiders' eggs and a sardine raw"),
    SWORDCHICK( NPCs.TOL_SWORDCHICK_5595, Location(3034, 4361, 0), setOf(Items.RAW_SWORDFISH_371, Items.RAW_CHICKEN_2138), "Swordfish raw and chicken uncooked"),
    JUBSTER(    NPCs.TOL_JUBSTER_5596,    Location(3066, 4380, 0), setOf(Items.RAW_JUBBLY_7566, Items.RAW_LOBSTER_377), "Raw meat of jubbly bird and a lobster raw"),
    FROGEEL(    NPCs.TOL_FROGEEL_5593,    Location(3012, 4380, 0), setOf(Items.GIANT_FROG_LEGS_4517, Items.RAW_CAVE_EEL_5001), "Legs of giant frog and a cave eel uncooked");

    val materialMask = materials.fold(0) { mask, itemId -> mask or (1 shl itemId) }

    companion object {
        private val definitions = values()
        private val byItem = HashMap<Int, CreatureCreation>().apply {
            for (definition in definitions) {
                for (itemId in definition.materials) putIfAbsent(itemId, definition)
            }
        }

        fun forItemId(itemId: Int): CreatureCreation? = byItem[itemId]

        fun forLocation(location: Location): CreatureCreation? = definitions.firstOrNull { it.location == location }
    }
}