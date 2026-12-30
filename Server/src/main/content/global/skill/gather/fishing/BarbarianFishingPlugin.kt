package content.global.skill.gather.fishing

import content.region.kandarin.baxtorian.BarbarianTraining
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Ceikry (original BarbFishingPulse)
 * @author Bishop (original BarbFishingPulse)
 */
class BarbarianFishingPlugin : InteractionListener {
    override fun defineListeners() {
        defineInteraction(IntType.NPC, intArrayOf(NPCs.FISHING_SPOT_1176), "fish", allowedDistance = 1) { player, node, _ ->
            BarbarianFishingTask(player, node.asNpc()).start()
            true
        }
    }
}

private enum class LeapingFish(
    val id: Int,
    val fishing: Int,
    val agilityAndStrength: Int,
    val fishingXP: Double,
    val sharedXP: Double,
) {
    TROUT(Items.LEAPING_TROUT_11328, 48, 15, 50.0, 5.0),
    SALMON(Items.LEAPING_SALMON_11330, 58, 30, 70.0, 6.0),
    STURGEON(Items.LEAPING_STURGEON_11332, 70, 45, 80.0, 7.0);

    fun canCatch(player: Player): Boolean =
        getDynLevel(player, Skills.FISHING) >= fishing &&
            getDynLevel(player, Skills.AGILITY) >= agilityAndStrength &&
            getDynLevel(player, Skills.STRENGTH) >= agilityAndStrength
}

private class BarbarianFishingTask(
    player: Player,
    private val npc: NPC,
) : SkillingTask<NPC>(
    player, npc, cycleTicks = 5, strength = QueueStrength.WEAK, resetAnimation = true, interactionRange = 1,
) {
    override fun onStart() {
        sendMessage(player, "You cast out your line...")
    }

    override fun playAnimation() {
        player.animate(Animation(Animations.HUMAN_FISHING_CASTING_622))
    }

    override fun process(): Boolean {
        val bait = findBait(player) ?: return true
        val fish = LeapingFish.values().filter { it.canCatch(player) }.randomOrNull() ?: return true
        val level = getDynLevel(player, Skills.FISHING) + player.familiarManager.getBoost(Skills.FISHING)
        val chance = level.toDouble() / (fish.fishing + 10)
        if (Math.random() >= chance.coerceIn(0.05, 0.95)) return false
        val caught = inventoryTransaction(player) {
            removeItem(bait) && addItem(fish.id)
        }
        if (!caught) return true

        rewardXP(player, Skills.FISHING, fish.fishingXP)
        rewardXP(player, Skills.AGILITY, fish.sharedXP)
        rewardXP(player, Skills.STRENGTH, fish.sharedXP)
        player.dispatch(ResourceProducedEvent(fish.id, 1, npc))
        sendMessage(player, "You catch a ${getItemName(fish.id).lowercase()}.")

        if (!getAttribute(player, BarbarianTraining.FISHING_BASE, false)) {
            sendDialogueLines(
                player,
                "You feel you have learned more of barbarian ways.",
                "Otto might wish to talk to you more."
            )
            setAttribute(player, BarbarianTraining.FISHING_BASE, true)
            player.savedData.activityData.barbarianFishing = true
        }
        return !canContinue()
    }

    override fun canContinue(): Boolean {
        val fishing = getDynLevel(player, Skills.FISHING)
        val agility = getDynLevel(player, Skills.AGILITY)
        val strength = getDynLevel(player, Skills.STRENGTH)

        if (fishing < 48) {
            sendMessage(player, "You need a Fishing level of at least 48 to fish here.")
            return false
        }

        if (agility < 15 || strength < 15) {
            val stat = when {
                agility < 15 && strength < 15 -> "agility and strength"
                agility < 15 -> "agility"
                else -> "strength"
            }
            sendMessage(player, "You need a $stat level of at least 15 to fish here.")
            return false
        }

        if (!getAttribute(player, BarbarianTraining.FISHING_START, false)) {
            sendDialogue(
                player,
                "You must begin the relevant section of Otto Godblessed's barbarian training."
            )
            return false
        }

        if (!inInventory(player, Items.BARBARIAN_ROD_11323)) {
            sendMessage(player, "You need a barbarian rod to fish here.")
            return false
        }

        if (findBait(player) == null) {
            sendMessage(player, "You don't have any bait to fish with.")
            return false
        }

        if (player.inventory.isFull) {
            sendMessage(player, "You don't have enough space in your inventory.")
            return false
        }

        return true
    }

    private val baitItems = listOf(
        Items.FISHING_BAIT_313,
        Items.FEATHER_314,
        Items.STRIPY_FEATHER_10087,
        Items.RED_FEATHER_10088,
        Items.BLUE_FEATHER_10089,
        Items.YELLOW_FEATHER_10090,
        Items.ORANGE_FEATHER_10091,
        Items.FISH_OFFCUTS_11334,
        Items.ROE_11324,
        Items.CAVIAR_11326
    )

    private fun findBait(player: Player): Int? =
        baitItems.firstOrNull { inInventory(player, it) }
}

/**
 * All potential spawn locations
 */
private val locations = listOf(
    Location.create(2506, 3494, 0),
    Location.create(2504, 3497, 0),
    Location.create(2500, 3506, 0),
    Location.create(2500, 3509, 0),
    Location.create(2500, 3512, 0),
    Location.create(2504, 3516, 0),
)

/**
 * Manages barbarian fishing spots.
 * @author Ceikry (original SpotManager)
 */
class BarbarianFishSpotManager : StartupListener {
    override fun startup() {
        val occupied = mutableSetOf<Location>()
        for (loc in locations.shuffled().take(5)) {
            occupied.add(loc)
            BarbarianFishingSpot(loc, occupied).init()
        }
    }
}

/**
 * Represents a single barbarian fishing spot NPC.
 */
private class BarbarianFishingSpot(
    private var loc: Location,
    private val occupied: MutableSet<Location>,
) : NPC(NPCs.FISHING_SPOT_1176) {
    private var ttl = RandomFunction.random(400, 2000)

    init {
        location = loc
    }

    override fun handleTickActions() {
        if (--ttl <= 0) {
            val next = locations.filterNot { it in occupied }.randomOrNull()
            if (next != null) {
                occupied.remove(loc)
                loc = next
                occupied.add(next)
            }
            ttl = RandomFunction.random(400, 2000)
        }
        if (location != loc) properties.teleportLocation = loc
    }
}
