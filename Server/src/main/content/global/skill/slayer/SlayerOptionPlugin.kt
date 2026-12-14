package content.global.skill.slayer

import content.data.Quests

import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import shared.consts.Components
import shared.consts.Scenery
import shared.consts.Sounds
import shared.consts.Graphics as Gfx

/**
 * @author Vexia (original SlayerPlugin)
 */
class SlayerOptionPlugin : InteractionListener {

    companion object {
        private const val FADE_START = Components.EADGAR_FADE_TO_BLACK_115
        private const val FADE_END = Components.FADE_FROM_BLACK_170
        private const val TRAPDOOR = Scenery.TRAPDOOR_8783
        private const val STAIRS = Scenery.STAIRS_96
        private const val STAIRS_2 = Scenery.STAIRS_35121
        private const val CAVE_ENTRANCE = Scenery.CAVE_ENTRANCE_15767
        private val CAVE_EXIT = intArrayOf(Scenery.CAVE_15811, Scenery.CAVE_15812, Scenery.CAVE_23157, Scenery.CAVE_23158)
        private val SWENS_DIG_LOCATIONS = arrayOf(Location(2750, 3735, 0),Location(2749, 3733, 0), Location(2748, 3733, 0), Location(2747, 3733, 0), Location(2747, 3734, 0), Location(2747, 3735, 0), Location(2747, 3736, 0), Location(2748, 3736, 0), Location(2749, 3736, 0))
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, intArrayOf(Scenery.CAVE_23157, Scenery.CAVE_23158), "exit") { _, _ ->
            return@setDest Location(2690, 10124, 0)
        }
        setDest(IntType.SCENERY, intArrayOf(STAIRS), "climb-up") { _, _ ->
            return@setDest Location(2641, 9763, 0)
        }
    }

    /**
     * Handles enter to the brine rat cave.
     */
    private fun enterCavern(player: Player) {
        if (getQuestStage(player, Quests.OLAFS_QUEST.questName) >= 4) {
            lock(player, 6)
            sendMessage(player, "You dig a hole...", 1)
            closeOverlay(player)
            openOverlay(player, FADE_START)
            queueScript(player, 3, QueueStrength.SOFT) { stage ->
                when (stage) {
                    0 -> {
                        teleport(player, Location(2697, 10119, 0), TeleportManager.TeleportType.INSTANT)
                        openInterface(player, FADE_END)
                        keepRunning(player)
                    }

                    1 -> {
                        playAudio(player, Sounds.STUNNED_2727)
                        sendGraphics(Graphics(Gfx.STUNNED_1_80, 96), player.location)
                        sendMessage(player, "...And fall into a dark and slimy pit!")
                        stopExecuting(player)
                    }

                    else -> stopExecuting(player)
                }
            }
        }
    }

    override fun defineListeners() {
        for (location in SWENS_DIG_LOCATIONS) {
            onDig(location) { player: Player ->
                return@onDig enterCavern(player)
            }
        }

        /*
         * Handles trapdoor entrance from plague city house to wizards' tower.
         */

        on(TRAPDOOR, IntType.SCENERY, "open") { player, _ ->
            playAudio(player,  Sounds.TRAP_DOOR_OPEN_89)
            teleport(player, Location(2044, 4649, 0), TeleportManager.TeleportType.INSTANT)
            return@on true
        }

        /*
         * Handles stairs lead from the boots of light room.
         */

        on(STAIRS, IntType.SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, null, Location(2649, 9804, 0))
            return@on true
        }

        /*
         * Handles stairs lead to boots of light room.
         */

        on(STAIRS_2, IntType.SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, null, Location(2641, 9763, 0))
            return@on true
        }

        /*
         * Handles enter to mos le harmless cave.
         */

        on(CAVE_ENTRANCE, IntType.SCENERY, "enter") { player, _ ->
            if (!hasRequirement(player, Quests.CABIN_FEVER.questName)) return@on false
            teleport(player, Location(3748, 9373, 0), TeleportManager.TeleportType.INSTANT)
            return@on true
        }

        /*
         * Handles exits from the mos le harmless cave and the brine rat cave.
         */

        on(CAVE_EXIT, IntType.SCENERY, "exit") { player, node ->
            when (node.id) {
                Scenery.CAVE_23157, Scenery.CAVE_23158 -> {
                    lock(player, 6)
                    sendMessage(player, "You push the boulder.", 1)
                    closeOverlay(player)
                    openOverlay(player, FADE_START)

                    queueScript(player, 3, QueueStrength.SOFT) { stage ->
                        when (stage) {
                            0 -> {
                                sendMessage(player, "You squeeze through the narrow crack in the cliff face.")
                                teleport(player, Location(2729, 3733, 0), TeleportManager.TeleportType.INSTANT)
                                openInterface(player, FADE_END)
                                keepRunning(player)
                            }

                            1 -> {
                                sendMessage(player, "You exit the cave. From this side you can't even make out how to get into the cave!")
                                sendMessage(player, "You'll likely need to dig to get back inside.")
                                stopExecuting(player)
                            }

                            else -> stopExecuting(player)
                        }
                    }
                }

                else -> {
                    teleport(
                        player,
                        Location(3749, 2973, 0),
                        TeleportManager.TeleportType.INSTANT
                    )
                }
            }

            return@on true
        }
    }
}
