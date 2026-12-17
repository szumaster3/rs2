package content.region.other.tutorial_island.plugin

import content.data.GameAttributes
import content.region.other.tutorial_island.dialogue.BankerGuideDialogue
import core.api.*
import core.game.dialogue.FaceAnim
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.system.config.DoorConfigLoader
import core.game.node.scenery.Scenery as WorldScenery
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.repository.Repository
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author Ceikry (original TutorialListeners)
 */
class TutorialPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles first doors at tutorial island.
         */

        on(RS_GUIDE_DOOR, IntType.SCENERY, "open") { player, node ->
            val tutorialStage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)

            if (tutorialStage != 3) {
                if(player.location.x < 3097) {
                    sendChatboxMessage(player, "You need to talk to the ${GameWorld.settings?.name ?: "Gielinor"} Guide before you are allowed to proceed through this door.")
                } else {
                    sendChatboxMessage(player, "You've already done that. Perhaps you should move on.")
                }
                return@on false
            }


            return@on cross(player, node.asScenery(), 4, Location.create(3098, 3107, 0))
        }

        /*
         * Handles wooden gate after survival tasks.
         */

        on(WOODEN_GATE, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 16) {
                sendPlainDialogue(player,false,
                    "",
                    "You need to talk to the Survival Guide and",
                    "complete her tasks before you are allowed to",
                    "proceed through this gate."
                )
                return@on false
            }
            return@on cross(player, node.asScenery(), 17, fencePair = true)
        }

        /*
         * Handles cook guide door during tutorial.
         */

        on(COOK_GUIDE_DOOR, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 17) {
                sendPlainDialogue(player,false, "You may not pass this door yet. Try following the instructions.")
                return@on false
            }
            return@on cross(player, node.asScenery(), 18)
        }

        /*
         * Handles cook guide door exit during tutorial.
         */

        on(COOK_GUIDE_DOOR_EXIT, IntType.SCENERY, "open") { player, node ->
            val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)

            when {
                stage < 22 -> {
                    sendPlainDialogue(player,false, "You need to finish the Master Chef's tasks first.")
                    return@on false
                }

                stage == 22 -> {
                    return@on cross(player, node.asScenery(), 23)
                }

                else -> {
                    sendPlainDialogue(player, false, "Follow the path to the home of the quest guide.")
                    return@on false
                }
            }
        }

        /*
         * Handles quest guide door during tutorial.
         */

        on(QUEST_GUIDE_DOOR, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 26) {
                sendPlainDialogue(player,false, "You need to finish the Master Chef's tasks first.")
                return@on false
            }
            return@on cross(player, node.asScenery(), 27)
        }

        /*
         * Handles ladder down to next (mining) area.
         */

        on(QUEST_LADDER_DOWN, IntType.SCENERY, "climb-down") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) < 29) {
                sendNPCDialogue(player, NPCs.NEWBIE_QUEST_INSTRUCTOR_949, "I don't think you're ready to go down there yet.", FaceAnim.HALF_GUILTY)
                return@on false
            }

            val initial = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
            if (!ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-down")) return@on false
            if (initial == 29) awaitArrival(player, 29, 30) { it.y in 9472..9535 }
            return@on true
        }

        /*
         * Handles ladder up from mining area.
         */

        on(QUEST_LADDER_UP, IntType.SCENERY, "climb-up") { player, node ->
            ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-up")
            queueScript(player, delay = 2, strength = QueueStrength.WEAK) { _ ->
                val questTutor = Repository.findNPC(NPCs.NEWBIE_QUEST_INSTRUCTOR_949) ?: return@queueScript stopExecuting(player)
                sendChat(questTutor, "What are you doing, ${player.username}? Get back down the ladder.")
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        /*
         * Handles combat gate during tutorial.
         */

        on(COMBAT_GATE, IntType.SCENERY, "open") { player, node ->
            val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, -1)
            if (stage < 43) {
                sendPlainDialogue(player,false, "You need to finish with Mining and Smithing first.")
                return@on false
            }
            if (stage >= 44) {
                sendPlainDialogue(player,false, "Follow the path to the Combat Instructor.")
                return@on false
            }
            return@on cross(player, node.asScenery(), 44)
        }

        /*
         * Handles giant rat gates during combat tutorial.
         */

        on(GIANT_RAT_GATE, IntType.SCENERY, "open") { player, node ->
            val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
            val gate = node.asScenery()
            val destination = DoorActionHandler.getEndLocation(player, gate)
            // Rat spawn tiles are west of the east-side entrance (x=3111).
            val leaving = destination.x > player.location.x
            if (leaving) return@on cross(player, gate, null, destination)
            if (stage == 54) {
                sendNPCDialogueLines(player, NPCs.NEWBIE_COMBAT_INSTRUCTOR_944, FaceAnim.ANNOYED, false, "No, don't enter the pit. Range the rats from outside the cage.")
                return@on false
            }
            if (stage !in 50..53) {
                sendNPCDialogueLines(player, NPCs.NEWBIE_COMBAT_INSTRUCTOR_944, FaceAnim.ANNOYED, false, "Oi, get away from there!", "Don't enter my rat pen unless I say so!")
                return@on false
            }
            return@on cross(player, gate, if (stage == 50) 51 else null, destination)
        }

        /*
         * Handles combat ladder climb up.
         */

        on(COMBAT_LADDER, IntType.SCENERY, "climb-up") { player, _ ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 55) {
                sendPlainDialogue(player,false,
                    "You're not ready to continue yet. You need to know",
                    "about combat before you go on.",
                )
                return@on false
            }

            val destination = Location.create(3111, 3127, 0)
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, destination)
            awaitArrival(player, 55, 56) { it == destination }
            return@on true
        }

        /*
         * Handles ladder down from bank area after combat tutorial.
         */

        on(Scenery.LADDER_3031, IntType.SCENERY, "climb-down") { player, _ ->
            sendChatboxMessage(player, "You've already done that. Perhaps you should move on.")
            return@on false
        }

        /*
         * Handles bank guide dialogue.
         */

        on(NPCs.NOOBBANKER_953, IntType.NPC, "talk-to") { player, _ ->
            openDialogue(player, BankerGuideDialogue())
            return@on true
        }

        /*
         * Handles use the bank booth.
         */

        on(Scenery.BANK_BOOTH_3045, IntType.SCENERY, "use") { player, _ ->
            openDialogue(player, BankerGuideDialogue())
            return@on true
        }

        /*
         * Handles bank guide door during tutorial.
         */

        on(BANK_GUIDE_DOOR, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 57) {
                sendPlainDialogue(player,false, "", "You need to open your bank first.", "")
                return@on false
            }
            return@on cross(player, node.asScenery(), 58)
        }

        /*
         * Handles finance guide doors.
         */

        on(FINANCE_GUIDE_DOOR, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 59) {
                sendPlainDialogue(player,false,
                    "You should complete your objective before",
                    "talking to Finance Advisor."
                )
                return@on false
            }
            return@on cross(player, node.asScenery(), 60)
        }


        /*
         * Handles exit from church.
         */

        on(CHURCH_DOOR_EXIT, IntType.SCENERY, "open") { player, node ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 66) {
                sendPlainDialogue(player,false,
                    "You need to finish Brother Brace's tasks before you",
                    "are allowed to proceed through this door.",
                )
                return@on false
            }
            return@on cross(player, node.asScenery(), 67)
        }

        /*
         * Handles restriction with wielding weapons/tools on tutorial island.
         */

        onEquip(intArrayOf(BRONZE_AXE, BRONZE_PICKAXE, BRONZE_DAGGER)) { player, item ->
            if (getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) return@onEquip true
            val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
            if (stage == 39 || stage < 46 || (stage == 46 && item.id != BRONZE_DAGGER)) {
                sendChatboxMessage(player,"You'll be told how to equip items later.")
                return@onEquip false
            }
            return@onEquip true
        }

        /*
         * Handles prospecting the tin ore.
         */

        on(Scenery.ROCKS_3043, IntType.SCENERY, "prospect") { player, _ ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 31) {
                return@on true
            }
            setAttribute(player, GameAttributes.TUTORIAL_STAGE, 32)
            TutorialStage.load(player, 32)
            return@on true
        }

        /*
         * Handles prospecting the copper ore.
         */

        on(Scenery.ROCKS_3042, IntType.SCENERY, "prospect") { player, _ ->
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != 33) {
                return@on true
            }
            setAttribute(player, GameAttributes.TUTORIAL_STAGE, 34)
            TutorialStage.load(player, 34)
            return@on true
        }
    }

    private fun cross(
        player: Player,
        door: WorldScenery,
        nextStage: Int?,
        destination: Location = DoorActionHandler.getEndLocation(player, door),
        fencePair: Boolean = false
    ): Boolean {
        val previous = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
        val second = DoorActionHandler.getSecondDoor(door)
        if (fencePair && second == null) return false
        val config = DoorConfigLoader.forId(door.id)
        val paired = second?.let { DoorConfigLoader.forId(it.id) }
        val useReplacement = !fencePair && config?.isFence == true && paired?.isFence == true
        val firstId = if (useReplacement) config!!.replaceId else door.id
        val secondId = if (useReplacement) paired!!.replaceId else second?.id ?: -1
        return DoorActionHandler.handleAutowalkDoor(player, door, destination, second, firstId, secondId) {
            if (nextStage != null && !getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false) &&
                getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) == previous) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, nextStage)
                TutorialStage.load(player, nextStage)
            }
        }
    }

    private fun awaitArrival(player: Player, previous: Int, next: Int, arrived: (Location) -> Boolean) {
        queueScript(player, 1, QueueStrength.SOFT) { tick ->
            if (!player.isActive || getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) != previous) {
                return@queueScript stopExecuting(player)
            }
            if (arrived(player.location) && player.properties.teleportLocation == null) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, next)
                TutorialStage.load(player, next)
                return@queueScript stopExecuting(player)
            }
            return@queueScript tick >= 10
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, intArrayOf(NPCs.NOOBBANKER_953), "talk-to") { _, npc ->
            return@setDest npc.location.transform(npc.direction, 2)
        }
    }

    companion object {
        private const val RS_GUIDE_DOOR = Scenery.DOOR_3014
        private const val COOK_GUIDE_DOOR = Scenery.DOOR_3017
        private const val COOK_GUIDE_DOOR_EXIT = Scenery.DOOR_3018
        private const val QUEST_GUIDE_DOOR = Scenery.DOOR_3019
        private const val QUEST_LADDER_DOWN = Scenery.LADDER_3029
        private const val QUEST_LADDER_UP = Scenery.LADDER_3028
        private const val COMBAT_LADDER = Scenery.LADDER_3030
        private const val BANK_GUIDE_DOOR = Scenery.DOOR_3024
        private const val FINANCE_GUIDE_DOOR = Scenery.DOOR_3025
        private const val CHURCH_DOOR_EXIT = Scenery.DOOR_3026
        private const val BRONZE_AXE = Items.BRONZE_HATCHET_1351
        private const val BRONZE_PICKAXE = Items.BRONZE_PICKAXE_1265
        private const val BRONZE_DAGGER = Items.BRONZE_DAGGER_1205
        private val WOODEN_GATE = intArrayOf(Scenery.GATE_3015, Scenery.GATE_3016)
        private val COMBAT_GATE = intArrayOf(Scenery.GATE_3020, Scenery.GATE_3021)
        private val GIANT_RAT_GATE = intArrayOf(Scenery.GATE_3022, Scenery.GATE_3023)
    }

}
