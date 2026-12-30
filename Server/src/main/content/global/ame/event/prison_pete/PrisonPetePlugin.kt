package content.global.ame.event.prison_pete

import core.api.*
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneRestriction
import shared.consts.*

/**
 * Handles the interactions for Prison pete random event.
 * https://www.youtube.com/watch?v=xJA2mNsEYeg
 * @author szu (January 3, 2024)
 */
class PrisonPetePlugin : InteractionListener, MapArea {
    private fun getScore(player: Player): Int =
        getVarbit(player, Vars.VARBIT_PRISON_PETE_KEYS_FOUND_1547)

    private fun setScore(player: Player, value: Int) {
        setVarbit(player, Vars.VARBIT_PRISON_PETE_KEYS_FOUND_1547, value)
    }

    val padlockDoorWrappers = intArrayOf(11177,11178)

    override fun defineListeners() {

        /*
         * Handles basic dialogues.
         */

        on(NPCs.PRISONPETE_BALLOON_L_3118, IntType.NPC, "talk-to") { player, _ ->
            findNPC(NPCs.PRISONPETE_BALLOON_L_3118)?.location?.let { face(player, it) }
            openDialogue(player, PrisonPeteDialogue(0))
            return@on true
        }

        /*
         * Handles key return dialogue.
         */

        on(Items.PRISON_KEY_6966, IntType.ITEM, "return") { player, _ ->
            openDialogue(player, PrisonPeteDialogue(1))
            return@on true
        }


        on(padlockDoorWrappers, IntType.SCENERY, "open") { player, node ->
            if(getScore(player)>= 3){
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery().wrapper)
                queueScript(player, 3, QueueStrength.SOFT) { stage ->
                    when (stage) {
                        0 -> {
                            openOverlay(player, Components.EADGAR_FADE_TO_BLACK_115)
                            PrisonPeteUtils.cleanup(player)
                            return@queueScript delayScript(player, 6)
                        }

                        1 -> {
                            openOverlay(player, Components.FADE_FROM_BLACK_170)
                            sendMessage(player, " ")
                            sendMessage(player, "You quickly escape the prison with Pete.")
                            openDialogue(player, PrisonPeteDialogue(3))
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
            } else {
                sendMessage(player, "The doors won't open.")
            }
            return@on true
        }

        /*
         * Handles lock the south doors.
         */

        on(Scenery.LOCKED_DOOR_26188, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "The doors won't open.")
            return@on true
        }

        /*
         * Opens balloon interface.
         */

        on(Scenery.LEVER_10817, IntType.SCENERY, "pull") { player, _ ->
            animate(player, Animations.HUMAN_BOXLEVER_798)
            openInterface(player, Components.PRISONPETE_273)
            return@on true
        }

        /*
         * Handles interaction with balloons npc.
         */

        on(PrisonPeteUtils.ANIMAL_ID, IntType.NPC, "pop") { player, node ->
            val validTarget = getAttribute(player, PrisonPeteUtils.EXPECTED_NPC, -1)

            if (validTarget == -1) {
                sendMessage(player, "Pull the lever to see which balloon to pop.")
                return@on true
            }

            val currentScore = getScore(player)

            if (currentScore >= 3) {
                sendMessage(player, "You've found all the keys.")
                return@on true
            }

            removeAttribute(player, PrisonPeteUtils.EXPECTED_NPC)

            if (player.location.getDistance(node.location) > 1) {
                forceWalk(player, node.centerLocation, "smart")
                return@on true
            }

            val correct = node.id == validTarget

            if (correct) {
                setScore(player, currentScore + 1)
                removeAttribute(player, PrisonPeteUtils.POP_KEY_FALSE)
            } else {
                setAttribute(player, PrisonPeteUtils.POP_KEY_FALSE, true)
            }

            queueScript(player, 3, QueueStrength.SOFT) { tick ->
                when (tick) {
                    0 -> {
                        playAudio(player, Sounds.POP3_3252)
                        visualize(player, Animations.HUMAN_STAMP_794, Graphics.BALLOON_POP_524)
                        return@queueScript delayScript(player, 1)
                    }
                    1 -> {
                        animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                        if (freeSlots(player) >= 1) {
                            node.asNpc().clear()
                            addItem(player, Items.PRISON_KEY_6966)
                            openDialogue(player, PrisonPeteDialogue(1))
                        } else {
                            sendMessage(player, "You don't have enough inventory space.")
                        }
                        return@queueScript stopExecuting(player)
                    }
                    else -> stopExecuting(player)
                }
            }
            return@on true
        }
    }

    override fun defineAreaBorders() = arrayOf(PrisonPeteUtils.PRISON_ZONE)

    override fun getRestrictions() = arrayOf(ZoneRestriction.RANDOM_EVENTS, ZoneRestriction.CANNON, ZoneRestriction.FOLLOWERS)

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity is Player) {
            if (!logout) {
                PrisonTimer.stop(entity)
            }

            PrisonPeteUtils.cleanup(entity)
        }
    }
}