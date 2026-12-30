@file:Suppress("unused", "MemberVisibilityCanBePrivate", "PropertyName")

package content.global.skill.hunter

import core.api.*
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Base handler for Hunter tracking interactions (e.g. kebbit tracking).
 * @author Ceikry
 */
abstract class HunterTracking : OptionHandler() {

    /**
     * Successful catch animation using the noose wand.
     */
    var catchingKebbitAnimation = Animation(Animations.HUNTING_NOOSE_DESERT_5257)

    /**
     * Failed catch animation.
     */
    private val catchingFailAnimation = Animation(Animations.HUNTING_NOOSE_CATCH_5255)

    /**
     * Maximum number of possible trail spots to generate.
     */
    var trailLimit = 0

    /**
     * Player attribute name storing the generated trail.
     */
    var attribute = ""

    /**
     * Player attribute name storing the current trail index.
     */
    var indexAttribute = ""

    /**
     * Rewards given when the player successfully completes the trail.
     */
    var rewards: Array<Item> = emptyArray()

    /**
     * Locations considered tunnel entrances.
     */
    var tunnelEntrances: Array<Location> = emptyArray()

    /**
     * Map of objectId -> possible initial trails.
     */
    var initialMap = hashMapOf<Int, ArrayList<TrailDefinition>>()

    /**
     * All linking trails used to extend paths.
     */
    var linkingTrails = arrayListOf<TrailDefinition>()

    /**
     * Experience granted on success.
     */
    var experience = 0.0

    /**
     * Minimum Hunter level required to start tracking.
     */
    var requiredLevel = 1

    /**
     * Builds a complete route before displaying its first segment. Only a
     * hiding place can end a route. Tunnels lead to another nearby exit.
     *
     * @author Ceikry
     */
    private fun generateTrail(start: Scenery, player: Player): Boolean {
        val path = arrayListOf<TrailDefinition>()
        val endpoints = initialMap.values.flatten().map { it.startLocation }.toSet()
        fun extend(remaining: Int): Boolean {
            val last = path.last()
            if (remaining == 0) return last.type != TrailType.TUNNEL && last.endLocation !in endpoints
            val candidates = linkingTrails.filter { next ->
                if (path.any { it.varbit == next.varbit }) return@filter false
                if (last.type == TrailType.TUNNEL) {
                    next.startLocation in tunnelEntrances && next.startLocation != last.endLocation &&
                        last.endLocation.withinDistance(next.startLocation, 5)
                } else {
                    next.startLocation == last.endLocation
                }
            }
            for (next in candidates.shuffled()) {
                path.add(next)
                if (extend(if (next.type == TrailType.TUNNEL) remaining else remaining - 1)) return true
                path.removeAt(path.lastIndex)
            }
            return false
        }

        for (length in trailLimit downTo 2) {
            for (first in initialMap[start.id].orEmpty().shuffled()) {
                path.clear()
                path.add(first)
                if (extend(length - 1)) {
                    player.setAttribute(attribute, path)
                    player.setAttribute(indexAttribute, 0)
                    updateTrail(player)
                    return true
                }
            }
        }
        return false
    }

    /**
     * Adds each reverse link once, including polar routes through tunnels.
     *
     * @author Ceikry
     */
    fun addExtraTrails() {
        if (this is PolarKebbitHunting) linkingTrails.addAll(initialMap.values.flatten())
        for (trail in linkingTrails.toList()) {
            linkingTrails.add(TrailDefinition(
                trail.varbit,
                if (trail.startLocation in tunnelEntrances) TrailType.TUNNEL else TrailType.LINKING,
                !trail.inverted,
                trail.endLocation,
                trail.startLocation,
                if (trail.triggerObjectLocation == trail.endLocation) trail.startLocation else trail.triggerObjectLocation,
            ))
        }
    }

    /**
     * Clears only the footprints used by the current route.
     * @author Ceikry
     */
    fun clearTrail(player: Player) {
        val trail = player.getAttribute(attribute, arrayListOf<TrailDefinition>())
        player.removeAttribute(attribute)
        player.removeAttribute(indexAttribute)
        trail.forEach { setVarbit(player, it.varbit, 0) }
    }

    /**
     * Returns whether the player has an active trail in this hunting area.
     */
    private fun hasTrail(player: Player): Boolean =
        player.getAttribute<List<TrailDefinition>>(attribute)?.isNotEmpty() == true

    /**
     * Gives rewards (or plays fail animation) and schedules post-animation logic.
     * @author Ceikry
     */
    fun reward(player: Player, success: Boolean) {
        player.lock()
        player.animator.animate(if (success) catchingKebbitAnimation else catchingFailAnimation)
        playAudio(player, Sounds.HUNTING_NOOSE_2637)

        GameWorld.Pulser.submit(
            object : Pulse(catchingKebbitAnimation.duration) {
                override fun pulse(): Boolean {
                    if (hasTrail(player) && success) {
                        rewards.forEach { item ->
                            val reward = Item(item.id, item.amount)
                            if (!player.inventory.add(reward)) GroundItemManager.create(reward, player)
                        }
                        player.skills.addExperience(Skills.HUNTER, experience)
                        clearTrail(player)
                    }
                    player.unlock()
                    return true
                }
            },
        )
    }

    /**
     * Updates varbits for trail progression up to the player.
     * @author Ceikry
     */
    private fun updateTrail(player: Player) {
        val trail = player.getAttribute(attribute, arrayListOf<TrailDefinition>())
        val trailIndex = player.getAttribute(indexAttribute, 0)
        if (trailIndex !in trail.indices) return
        for (index in 0..trailIndex) {
            val trl = trail[index]
            setVarbit(player, trl.varbit, (if (trl.inverted) 1 else 0) or (1 shl 2))
        }
    }

    /**
     * Handles interactions (attack / inspect / search) with tracking nodes.
     * @author Ceikry
     */
    override fun handle(player: Player?, node: Node?, option: String?): Boolean {
        node ?: return true
        player ?: return true

        val trail = player.getAttribute(attribute, arrayListOf<TrailDefinition>())
        val currentIndex = player.getAttribute(indexAttribute, 0)

        if (!hasTrail(player) && !initialMap.containsKey(node.id)) {
            sendDialogue(player, "You search but find nothing.")
            return true
        }

        val currentTrail = trail.getOrNull(currentIndex + 1) ?: trail.getOrNull(currentIndex)

        when (option) {
            "attack" -> {
                if (!hasNooseWand(player)) {
                    sendDialogue(player, "You need a noose wand to catch the kebbit.")
                    return true
                }
                if (currentIndex == trail.lastIndex && currentTrail?.endLocation == node.location) {
                    reward(player, true)
                } else {
                    reward(player, false)
                }
            }

            "inspect", "search" -> {
                if (currentTrail == null) {
                    if (player.skills.getLevel(Skills.HUNTER) < requiredLevel) {
                        sendDialogue(player, "You need a Hunter level of $requiredLevel to track these.")
                        return true
                    }
                    if (!generateTrail(node.asScenery(), player)) {
                        sendMessage(player, "You search but find nothing of interest.")
                    }
                } else {
                    if (currentTrail.triggerObjectLocation == node.location || (currentIndex == trail.lastIndex && currentTrail.endLocation == node.location)) {
                        if (currentIndex == trail.lastIndex) {
                            sendDialogue(player, "It looks like something is moving around in there.")
                        } else {
                            sendDialogue(player, "You discover some tracks nearby.")
                            player.setAttribute(indexAttribute, currentIndex + 1)
                            updateTrail(player)
                        }
                    } else {
                        sendDialogue(player, "You search but find nothing of interest.")
                    }
                }
            }
        }
        return true
    }

    /**
     * Whether the player has a noose wand in equipment or inventory.
     */
    private fun hasNooseWand(player: Player): Boolean =
        inEquipment(player, Items.NOOSE_WAND_10150, 1) || inInventory(player, Items.NOOSE_WAND_10150, 1)
}

/**
 * Represents a hunting trail that can be tracked by the player.
 *
 * @property varbit the variable bit associated with this trail
 * @property type the type of the trail (LINKING, INITIAL, TUNNEL)
 * @property inverted whether the trail is inverted
 * @property startLocation the starting location of the trail
 * @property endLocation the ending location of the trail
 * @property triggerObjectLocation the location of the object that triggers this trail; defaults to [endLocation]
 */
class TrailDefinition(
    val varbit: Int,
    val type: TrailType,
    var inverted: Boolean,
    val startLocation: Location,
    val endLocation: Location,
    val triggerObjectLocation: Location = endLocation,
) {
    override fun toString(): String =
        "$startLocation $endLocation [varbit: $varbit] [${type.name}] [inverted: $inverted]"
}

/**
 * Enum representing the type of hunting trail.
 */
enum class TrailType {
    /**
     * A trail that links other trails.
     */
    LINKING,

    /**
     * The initial trail that starts a tracking sequence.
     */
    INITIAL,

    /**
     * A trail that represents a tunnel, such as for certain creatures.
     */
    TUNNEL,
}
