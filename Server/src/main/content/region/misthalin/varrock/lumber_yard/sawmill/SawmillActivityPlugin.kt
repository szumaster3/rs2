package content.region.misthalin.varrock.lumber_yard.sawmill

import content.data.GameAttributes
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillTrainingArea.Companion.sawmillWoodIds
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillTrainingArea.Companion.insideMill
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.LOG
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.PLANK
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.JILL
import content.region.misthalin.varrock.lumber_yard.sawmill.BoardType.Companion.boards
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillCut.Companion.NO_PLANKS
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillCut.Companion.hasSaw
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BOARD
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.BENCH
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.CART
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.SIDE
import core.api.*
import content.global.skill.summoning.pets.Pets
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.tools.cyclesToTicks
import core.game.interaction.IntType
import core.game.interaction.QueueStrength
import core.game.world.map.RegionManager
import core.game.node.scenery.Scenery
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.global.action.DoorActionHandler
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery as Locs

// https://runescape.wiki/w/Sawmill_training?oldid=2092750

// https://www.youtube.com/watch?v=nK54rUsY-qk
// https://www.youtube.com/watch?v=tRyF-mmPLJc
// https://www.youtube.com/watch?v=0TrmuB1DXwQ
// https://www.youtube.com/watch?v=_lLnkn8OQNM
// https://www.youtube.com/watch?v=0uTaU5x5U8M
// https://www.youtube.com/watch?v=78IWy0ZxGdE
// https://www.youtube.com/watch?v=cqPIKWUTmBs
// https://www.youtube.com/watch?v=EFQ7mA302mY
// https://www.youtube.com/watch?v=ExHnL_zEx1o
// https://www.youtube.com/watch?v=DEuYaN_07Is
// https://www.youtube.com/watch?v=nK54rUsY-qk
// https://www.youtube.com/watch?v=E_bBiDOewkU
// https://www.youtube.com/watch?v=pGYB7MJujtY
// https://www.youtube.com/watch?v=Udpvr9P-F08
// https://www.youtube.com/watch?v=0TrmuB1DXwQ
// https://www.youtube.com/watch?v=E_bBiDOewkU
// https://www.youtube.com/watch?v=pGYB7MJujtY
// https://www.youtube.com/watch?v=Udpvr9P-F08

class SawmillActivityPlugin : InteractionListener {
    companion object {
        private const val JOB_BOARD = Locs.JOB_BOARD_46296
        private const val LOG_STACK = Locs.STACK_OF_LOGS_46297
        private val CONVEYORS = Locs.CONVEYOR_BELT_46298..Locs.CONVEYOR_BELT_46299
        private const val WORKBENCH = Locs.WORKBENCH_46300
        private const val WAGON = Locs.CART_46303
        private const val HOPPER = Locs.CONVEYOR_BELT_HOPPER_46304
        private const val INNER_DOOR = Locs.DOOR_46306
        private const val ENTRANCE_DOOR = Locs.DOOR_46307
        private val PLANK_PILES = IntArray(8) { 46309 + it }
        private const val SAW_CRATE = Locs.SAW_CRATE_46317
        private const val CONVEYOR_ANIMATION = Animations.WC_UPDATE09_CONVEYER_EXTENDED_12395
        private const val PLANK_PILE_ANIMATION = Animations.WC_UPDATE09_PLANK_PILE_12397
        private const val LOAD_LOG_ANIMATION = Animations.WC_UPDATE09_PLAYER_DEPOSIT_LOGS_IN_HOPPER_12398
        private const val HOPPER_ANIMATION = Animations.WC_UPDATE09_PLAYER_DEPOSIT_LOGS_IN_HOPPER_MAP_SPOT_12401
    }
    override fun defineListeners() {

        /*
         * Handles entering and leaving the Sawmill Training area.
         */

        on(ENTRANCE_DOOR, IntType.SCENERY, "open") { player, node ->
            val door = node.asScenery()
            val destination = DoorActionHandler.getEndLocation(player, door)
            val startsInside = insideMill(player)
            val endsInside = insideMill(destination)
            if (!startsInside && endsInside &&
                (GameWorld.settings?.isMembers != true || getStatLevel(player, Skills.WOODCUTTING) < 80 ||
                    player.familiarManager.hasFamiliar() || Pets.hasPet(player) ||
                    inEquipmentOrInventory(player, Items.ICE_AMULET_14596) ||
                    inEquipmentOrInventory(player, Items.ICE_AMULET_14599))) {
                sendMessage(player, "I dont think I'll be able to get through this.")
                return@on true
            }
            if (startsInside && !endsInside && sawmillWoodIds.any { inInventory(player, it) }) {
                openDialogue(player, SawmillExitDialogue(door, player.location))
                return@on true
            }
            DoorActionHandler.handleAutowalkDoor(player, door, destination)
            return@on true
        }

        /*
         * Handles opening the internal sawmill door.
         */

        on(INNER_DOOR, IntType.SCENERY, "open") { player, node ->
            DoorActionHandler.handleDoor(player, node.asScenery())
            return@on true
        }

        /*
         * Handles taking a saw from the crate.
         */

        on(SAW_CRATE, IntType.SCENERY, "take-saw") { p, _ ->
            when {
                p.hasSaw() -> Unit
                freeSlots(p) == 0 -> sendMessage(p, "Your inventory is full.")
                addItem(p, Items.SAW_8794) -> sendMessage(p, "In the crate you find a saw.")
            }
            return@on true
        }

        /*
         * Handles talking to the overseer and completing jobs.
         */

        on(JILL, IntType.NPC, "talk-to", "finish job") { p, node ->
            val finish = getUsedOption(p) == "finish job"
            if (finish && requireJob(p) == null) return@on true
            openDialogue(p, OverseerDialogue(finish), node.asNpc())
            return@on true
        }

        /*
         * Handles viewing and accepting jobs from the job board.
         */

        on(JOB_BOARD, IntType.SCENERY, "look-at", "take-job(quick)", "take-job(large)") { p, _ ->
            val job = SawmillJob(p)
            when (getUsedOption(p)) {
                "take-job(quick)" -> job.accept(false)
                "take-job(large)" -> job.accept(true)
                else -> {
                    if (job.active) return@on true
                    openInterface(p, BOARD)
                    for ((child, big) in listOf(24 to true, 33 to false)) {
                        val offer = job.offer(big)
                        val lines = boards.joinToString("<br>") { "${offer[it.ordinal]} x ${it.label} Plank" }
                        sendString(p, lines, BOARD, child)
                    }
                }
            }
            return@on true
        }

        /*
         * Handles taking and returning logs at the log stack.
         */

        on(LOG_STACK, IntType.SCENERY, "take-logs(many)", "take-log", "return-logs") { p, _ ->
            val job = requireJob(p) ?: return@on true
            when (getUsedOption(p)) {
                "return-logs" -> removeAll(p, LOG)
                "take-log" -> take(job, LOG, true)
                else -> take(job, LOG, false)
            }
            return@on true
        }

        /*
         * Handles using logs on the log stack to return them.
         */

        onUseWith(IntType.SCENERY, LOG, LOG_STACK) { p, _, _ ->
            if (requireJob(p) != null) removeAll(p, LOG)
            return@onUseWith true
        }

        /*
         * Handles loading logs into the hopper.
         */

        on(HOPPER, IntType.SCENERY, "load-logs(many)", "load-log") { p, hopper ->
            val job = requireJob(p) ?: return@on true
            load(job, hopper.asScenery(), getUsedOption(p) == "load-log")
            return@on true
        }

        /*
         * Handles using logs on the hopper.
         */

        onUseWith(IntType.SCENERY, LOG, HOPPER) { p, _, hopper ->
            val job = requireJob(p) ?: return@onUseWith true
            load(job, hopper.asScenery(), false)
            return@onUseWith true
        }

        /*
         * Handles collecting planks from the plank piles.
         */

        on(PLANK_PILES, IntType.SCENERY, "take-plank(many)", "take-plank") { p, _ ->
            val job = requireJob(p) ?: return@on true
            take(job, PLANK, getUsedOption(p) == "take-plank")
            return@on true
        }

        /*
         * Handles opening the plank cutting interface.
         */

        on(WORKBENCH, IntType.SCENERY, "cut-planks") { p, bench ->
            showBench(p, bench.location)
            return@on true
        }

        /*
         * Handles using planks or saws on the workbench.
         */

        onUseWith(IntType.SCENERY, intArrayOf(PLANK, Items.SAW_8794, Items.CRYSTAL_SAW_9625), WORKBENCH) { p, _, bench ->
            showBench(p, bench.location)
            return@onUseWith true
        }

        /*
         * Handles inspecting the wagon and opening its storage interface.
         */

        on(WAGON, IntType.SCENERY, "inspect") { p, _ ->
            val job = requireJob(p) ?: return@on true
            openInterface(p, CART)
            if (p.interfaceManager.opened?.id != CART) return@on true
            openSingleTab(p, SIDE)
            runcs2(p, 150, SIDE shl 16, 93, 4, 7, 0, -1, "Store-1", "Store-5", "Store-10", "Store-All", "Store-X", "", "", "", "")
            val settings = IfaceSettingsBuilder().enableOptions(0, 1, 2, 3, 4).build()
            p.packetDispatch.sendIfaceSettings(settings, 0, SIDE, 0, p.inventory.capacity() - 1)
            job.sendCartCounts()
            return@on true
        }

        /*
         * Handles storing cut planks by using them on the wagon.
         */

        onUseWith(IntType.SCENERY, boards.map { it.item }.toIntArray(), WAGON) { p, used, _ ->
            val job = requireJob(p) ?: return@onUseWith true
            job.transfer(boards.first { it.item == used.id }, Int.MAX_VALUE, true)
            return@onUseWith true
        }

        /*
         * Handles discarding sawmill materials within the training area.
         */

        on(sawmillWoodIds, IntType.ITEM, "drop") { p, item ->
            if (!insideMill(p)) return@on false
            removeItem(p, item.id)
            return@on true
        }
    }

    private fun requireJob(player: Player): SawmillJob? {
        val job = SawmillJob(player)
        if (job.active) return job.takeIf { it.canWork }
        sendItemDialogue(player, Items.SCROLL_6758, "You should get a job from the job board first.")
        return null
    }

    private fun take(job: SawmillJob, item: Int, single: Boolean) {
        val p = job.player
        val takingPlanks = item == PLANK

        fun hasInventorySpace(): Boolean {
            if (freeSlots(p) > 0) return true
            sendMessage(p, "Your inventory is full.")
            return false
        }

        if (!hasInventorySpace() || (takingPlanks && job.tray == 0)) return
        if (single && !takingPlanks) {
            if (addItem(p, LOG)) animate(p, Animations.HUMAN_PICKUPFLOOR_827)
            return
        }
        if (!takingPlanks) sendMessage(p, "You start selecting suitable logs from the pile.")
        queueScript(p, if (takingPlanks) 1 else 2, QueueStrength.WEAK) {
            if (!job.canWork) return@queueScript stopExecuting(p)
            if (takingPlanks && job.tray == 0) return@queueScript stopExecuting(p)
            if (!hasInventorySpace() || !addItem(p, item)) return@queueScript stopExecuting(p)
            animate(p, Animations.HUMAN_PICKUPFLOOR_827)
            if (takingPlanks) job.tray--
            if (single || !hasInventorySpace() || (takingPlanks && job.tray == 0)) return@queueScript stopExecuting(p)
            delayScript(p, 2)
        }
    }

    private fun load(job: SawmillJob, hopper: Scenery, single: Boolean) {
        val p = job.player

        fun canLoad(): Boolean {
            val message = when {
                !inInventory(p, LOG) -> "You have no logs to put on the conveyor belt."
                job.tray > SawmillJob.TRAY_CAPACITY - 2 -> "There's no space for more planks at the end of the conveyor belt."
                else -> return true
            }
            sendMessage(p, message)
            return false
        }

        if (!canLoad()) return
        queueScript(p, 3, QueueStrength.WEAK) { stage ->
            if (!job.canWork) return@queueScript stopExecuting(p)
            if (!canLoad() || !removeItem(p, LOG)) return@queueScript stopExecuting(p)
            job.tray += 2
            animate(p, LOAD_LOG_ANIMATION)
            if (stage == 0) {
                animateScenery(p, hopper, HOPPER_ANIMATION)
                for (scenery in RegionManager.getLocalScenery(hopper.location, 15)) {
                    when (scenery.id) {
                        in CONVEYORS -> animateScenery(p, scenery, CONVEYOR_ANIMATION)
                        in PLANK_PILES -> animateScenery(p, scenery, PLANK_PILE_ANIMATION)
                    }
                }
            }
            if (single || !canLoad()) return@queueScript stopExecuting(p)
            delayScript(p, cyclesToTicks(50))
        }
    }

    private fun showBench(player: Player, location: Location) {
        if (requireJob(player) == null) return
        when {
            !player.hasSaw() -> return
            !inInventory(player, PLANK) -> sendMessage(player, NO_PLANKS)
            else -> {
                openInterface(player, BENCH)
                if (player.interfaceManager.opened?.id == BENCH) {
                    setAttribute(player, GameAttributes.SAWMILL_BENCH, location)
                }
            }
        }
    }
}
