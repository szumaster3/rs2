package content.minigame.great_orb_project

import content.global.skill.runecrafting.Altar
import core.api.*
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery as WorldScenery
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * Provides Great Orb Project locations, visual effects and team equipment operations.
 */
object GOPUtils {

    const val ATTR_GOP_TEAM = "gop_team"
    const val ATTR_ACTIVE_BARRIER = "gop_active_barrier"

    // region IDs for the guild and each altar, in the same order as GOPSession.altars
    val validRegions = intArrayOf(
        6741,  // RC Guild
        11339, // Air
        11083, // Mind
        13899, // Water
        10571, // Earth
        10315, // Fire
        10059, // Body
        9035,  // Chaos
        9547   // Nature
    )

    val orbIds = intArrayOf(GOPDefinition.GREEN_ORB_8025, GOPDefinition.YELLOW_ORB_8021)

    /**
     * Synchronises the native orb morph with the equipped wand.
     */
    fun syncWand(player: Player) {
        val state = when (getItemFromEquipment(player, EquipmentSlot.WEAPON)?.id) {
            GOPDefinition.GREEN_ATTRACTOR_13645, GOPDefinition.YELLOW_ATTRACTOR_13643 -> 1
            GOPDefinition.GREEN_REPELLER_13646, GOPDefinition.YELLOW_REPELLER_13644 -> 2
            else -> 0
        }
        if (getVarbit(player, GOPDefinition.ORB_WAND_VARBIT) != state) {
            setVarbit(player, GOPDefinition.ORB_WAND_VARBIT, state)
        }
    }

    // animations for players and orbs
    const val USE_WAND = Animations.RCGUILD_PLAYER_ATTRACT_READY_10132
    const val BARRIER_UP = Animations.ELEMENTAL_UPDATE_ICE_IMMUNE_SPOTANIM_10172
    const val BARRIER_DOWN = Animations.RCGUILD_PLAYER_WAND_ATTRACT_10173

    // orbs fading in and out
    const val ORB_FADE_OUT = Animations.RCGUILD_ORB_DESPAWN_10135
    const val ORB_FADE_IN = Animations.RCGUILD_ORB_SPAWN_10137

    // graphics for players and orbs
    const val GREEN_ATTRACT = Gfx.RCGUILD_ATTRACT_READY_1_1753
    const val GREEN_REPEL = Gfx.RCGUILD_REPEL_READY_1_1754
    const val YELLOW_ATTRACT = Gfx.RCGUILD_ATTRACT_READY_2_1755
    const val YELLOW_REPEL = Gfx.RCGUILD_REPEL_READY_2_1756
    const val GREEN_PROJ = Gfx.RCGUILD_ATTRACT_PROJ_1_1757
    const val YELLOW_PROJ = Gfx.RCGUILD_ATTRACT_PROJ_2_1758

    // the altars played
    @JvmField
    val orbProjAltars = arrayOf(
        Altar.AIR,
        Altar.MIND,
        Altar.WATER,
        Altar.EARTH,
        Altar.FIRE,
        Altar.BODY,
        Altar.CHAOS,
        Altar.NATURE
    )

    // the start/end location for the game
    val guildStartLoc = Location(1696, 5473, 2)

    /**
     * Clears team equipment and interface state, optionally returning the player to the guild.
     */
    fun removeFromTeamAndTeleportGuild(player: Player, returnToGuild: Boolean = true) {
        removeBarriers(player)
        clearHintIcon(player)
        if (player.interfaceManager.overlay?.id == GOPOverlay.GOP_OVERLAY) closeOverlay(player)

        // remove green team gear
        removeItem(player, GOPDefinition.GREEN_ATTRACTOR_13645, container = Container.INVENTORY)
        removeItem(player, GOPDefinition.GREEN_ATTRACTOR_13645, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.GREEN_REPELLER_13646, container = Container.INVENTORY)
        removeItem(player, GOPDefinition.GREEN_REPELLER_13646, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.GREEN_BARRIER_GENERATOR_13647)
        removeItem(player, GOPDefinition.RUNECRAFTER_HAT_13613, container = Container.EQUIPMENT)

        // remove yellow team gear
        removeItem(player, GOPDefinition.YELLOW_ATTRACTOR_13643, container = Container.INVENTORY)
        removeItem(player, GOPDefinition.YELLOW_ATTRACTOR_13643, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.YELLOW_REPELLER_13644, container = Container.INVENTORY)
        removeItem(player, GOPDefinition.YELLOW_REPELLER_13644, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.YELLOW_BARRIER_GENERATOR_13648)
        removeItem(player, GOPDefinition.RUNECRAFTER_HAT_13612, container = Container.EQUIPMENT)

        removeItem(player, GOPDefinition.GREEN_REPELLER_13646, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.YELLOW_REPELLER_13644, container = Container.EQUIPMENT)
        removeItem(player, GOPDefinition.RUNECRAFTER_HAT_13613, container = Container.INVENTORY)
        removeItem(player, GOPDefinition.RUNECRAFTER_HAT_13612, container = Container.INVENTORY)
        removeAttribute(player, ATTR_GOP_TEAM)
        setVarbit(player, GOPDefinition.ORB_WAND_VARBIT, 0)
        setVarbit(player, GOPDefinition.TEAM_VARBIT, 0)
        setVarbit(player, GOPDefinition.ACTIVITY_VARBIT, 0)

        // wiki says you are booted back to guild if you leave team.
        if (returnToGuild) teleport(player, guildStartLoc)
    }

    /**
     * Exchanges the equipped attractor or repeller with the matching inventory wand.
     */
    fun swapWand(player: Player, wantedId: Int): Boolean {
        val current = getItemFromEquipment(player, EquipmentSlot.WEAPON) ?: return false
        if (current.id == wantedId) {
            syncWand(player)
            return true
        }
        val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)
        val wands = when (team) {
            Team.GREEN -> intArrayOf(GOPDefinition.GREEN_ATTRACTOR_13645, GOPDefinition.GREEN_REPELLER_13646)
            Team.YELLOW -> intArrayOf(GOPDefinition.YELLOW_ATTRACTOR_13643, GOPDefinition.YELLOW_REPELLER_13644)
            Team.NONE -> return false
        }
        if (current.id !in wands || wantedId !in wands || !removeItem(player, wantedId)) return false
        val previous = replaceSlot(player, EquipmentSlot.WEAPON.ordinal, Item(wantedId), container = Container.EQUIPMENT)
        if (previous == null) {
            replaceSlot(player, EquipmentSlot.WEAPON.ordinal, current, container = Container.EQUIPMENT)
            addItem(player, wantedId)
            return false
        }
        addItem(player, previous.id)
        syncWand(player)
        return true
    }

    /**
     * Checks whether a barrier is still registered at its original location.
     */
    fun isPresent(barrier: WorldScenery): Boolean {
        val loc = barrier.location
        return RegionManager.getObject(loc.z, loc.x, loc.y, barrier.id) === barrier
    }

    /**
     * Removes the player's current barrier and clears its tracking attribute.
     */
    fun removeBarriers(player: Player) {
        getAttribute<core.game.node.scenery.Scenery?>(player, ATTR_ACTIVE_BARRIER, null)?.let { barrier ->
            if (isPresent(barrier)) removeScenery(barrier)
            removeAttribute(player, ATTR_ACTIVE_BARRIER)
        }
    }
}

/**
 * Identifies the two teams and the absence of a team.
 */
enum class Team { GREEN, YELLOW, NONE }
