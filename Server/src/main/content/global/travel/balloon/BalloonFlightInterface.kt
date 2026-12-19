package content.global.travel.balloon

import content.data.Quests

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.system.command.Privilege
import core.tools.RandomFunction
import shared.consts.Components

class BalloonFlightInterface : InterfaceListener, Commands {

    override fun defineInterfaceListeners() {

        onClose(Components.ZEP_INTERFACE_470) { player, _ ->
            closeSingleTab(player)
            showMinimap(player)
            return@onClose true
        }

        onOpen(Components.ZEP_INTERFACE_470) { player, _ ->
            openSingleTab(player, Components.ZEP_INTERFACE_SIDE_471)
            hideMinimap(player)

            val routeId = getAttribute(player, "zep_current_route", 1)
            setAttribute(player, "zep_current_route", routeId)

            val stepAttr = "zep_current_step_$routeId"
            val step = getAttribute(player, stepAttr, 1)
            setAttribute(player, stepAttr, step)
            BalloonRouteConfiguration.ROUTES[routeId]?.let {
                refresh(player, routeId, it)
            }

            return@onOpen true
        }

        onNative(Components.ZEP_INTERFACE_SIDE_471) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val buttonID = when (button) {
                9 -> 4   // Sandbags
                5 -> 9   // Logs
                25 -> 5  // Relax
                27 -> 6  // Tug
                19 -> 10 // Emergency tug
                16 -> 8  // Bail
                else -> return@onNative false
            }

            val routeId = getAttribute(player, "zep_current_route", -1)
            if (routeId == -1) return@onNative true

            val routeData = BalloonRouteConfiguration.ROUTES[routeId] ?: return@onNative true
            val stepAttr = "zep_current_step_$routeId"
            val step = getAttribute(player, stepAttr, 1)

            val stage = routeData.stages.getOrNull(step - 1) ?: return@onNative true

            val progressAttr = "zep_sequence_progress_${routeId}_$step"
            val index = getAttribute(player, progressAttr, 0)

            registerLogoutListener(player, "balloon-control-panel") {
                BalloonUtils.clearBalloonState(player, routeId, step)
            }

            val sequence = stage.sequence

            val move = when (buttonID) {
                4 ->  BalloonUtils.BalloonMove.SANDBAG
                9 ->  BalloonUtils.BalloonMove.LOGS
                5 ->  BalloonUtils.BalloonMove.RELAX
                6 ->  BalloonUtils.BalloonMove.TUG
                10 -> BalloonUtils.BalloonMove.EMERGENCY_TUG
                else -> null
            }

            /*
             * Bail out.
             */

            if (buttonID == 8) {
                BalloonUtils.clearBalloonState(player, routeId, step)
                BalloonUtils.reset(player, Components.ZEP_INTERFACE_470)
                closeInterface(player)
                closeSingleTab(player)
                sendMessage(player, "You bail, but land safely on Entrana.")
                return@onNative true
            }

            /*
             * Wrong sequence.
             */

            if (buttonID != sequence.getOrNull(index) || move == null) {
                BalloonUtils.clearBalloonState(player, routeId, step)
                BalloonUtils.reset(player, Components.ZEP_INTERFACE_470)
                when (RandomFunction.random(1)) {
                    0 -> BalloonCrashHandler.crashAtOceanSite(player)
                    else -> BalloonCrashHandler.crashAtWoodlandSite(player, BalloonCrashHandler.WoodlandExit.values().random())
                }

                return@onNative true
            }

            BalloonUtils.getSoundForButton(player, buttonID)
            BalloonUtils.drawBalloon(player, move, routeId, step)

            val newIndex = index + 1
            setAttribute(player, progressAttr, newIndex)
            BalloonUtils.debugNextMove(player, sequence, step, newIndex)
            val isLastStage = step >= routeData.stages.size

            if (newIndex >= sequence.size) {
                BalloonUtils.reset(player, Components.ZEP_INTERFACE_470)
                removeAttribute(player, progressAttr)

                BalloonUtils.updateScreen(player, routeId, step, routeData)
                refresh(player, routeId, routeData)

                if (!isLastStage) {
                    // Reset already clears the model grid explicitly. Reopening uses
                    // native IF_CLOSESUB / IF_OPENSUB and the existing onOpen redraw.
                    val flight = player.interfaceManager.opened
                    val session = player.session
                    val nextStep = step + 1
                    runTask(player, 1) {
                        if (session.isActive && player.session === session &&
                            flight?.id == Components.ZEP_INTERFACE_470 && player.interfaceManager.opened === flight &&
                            getAttribute(player, "zep_current_route", -1) == routeId &&
                            getAttribute(player, stepAttr, -1) == nextStep) {
                            openInterface(player, Components.ZEP_INTERFACE_470)
                        }
                    }
                }

                return@onNative true
            }

            return@onNative true
        }
    }

    override fun defineCommands() {

        define(
            name = "balloon",
            privilege = Privilege.ADMIN,
            usage = "::balloon <routeId>",
            description = "Opens balloon interface for tests."
        ) { player, args ->

            if (args.size < 2) {
                reject(player, "Syntax: ::balloon <routeId>")
                return@define
            }

            val routeId = args[1].toIntOrNull()
            if (routeId == null || !BalloonRouteConfiguration.ROUTES.containsKey(routeId)) {
                reject(player, "Invalid routeId. Available: ${BalloonRouteConfiguration.ROUTES.keys}")
                return@define
            }

            val route = BalloonRouteConfiguration.ROUTES[routeId]!!

            setAttribute(player, "zep_current_route", routeId)
            setAttribute(player, "zep_current_stage", 1)
            setAttribute(player, "zep_current_step_$routeId", 1)

            openInterface(player, Components.ZEP_INTERFACE_470)

            refresh(player, routeId, route)

            player.debug("Opened balloon route: $routeId")
        }

        define(
            name = "finbal",
            privilege = Privilege.ADMIN,
            usage = "::finbal",
            description = "Enable balloon traveling."
        ) { player, _ ->
            finishQuest(player, Quests.ENLIGHTENED_JOURNEY.questName)
        }
    }

    private fun refresh(player: Player, routeId: Int, routeData: RouteData)
    {
        val step = getAttribute(player, "zep_current_step_$routeId", 1)
        val stage = routeData.stages.getOrNull(step - 1) ?: return

        BalloonUtils.drawBaseBalloon(player, routeId, step)

        stage.overlay.invoke(player, Components.ZEP_INTERFACE_470)

        BalloonUtils.debugNextMove(player, stage.sequence, step, 0)
    }
}
