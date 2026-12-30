package content.global.travel.balloon_transport_system

import content.data.Quests
import content.global.travel.balloon_transport_system.BalloonUtils.BalloonMove
import content.global.travel.balloon_transport_system.BalloonUtils.ROUTE_ATTRIBUTE
import content.global.travel.balloon_transport_system.BalloonUtils.progressAttribute
import content.global.travel.balloon_transport_system.BalloonUtils.stepAttribute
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
            BalloonUtils.discardStageModelState(player)
            closeSingleTab(player)
            showMinimap(player)
            return@onClose true
        }

        onOpen(Components.ZEP_INTERFACE_470) { player, _ ->
            openSingleTab(player, Components.ZEP_INTERFACE_SIDE_471)
            hideMinimap(player)

            val routeId = getAttribute(player, ROUTE_ATTRIBUTE, 1)
            setAttribute(player, ROUTE_ATTRIBUTE, routeId)

            val stepAttr = stepAttribute(routeId)
            val step = getAttribute(player, stepAttr, 1)
            setAttribute(player, stepAttr, step)
            val route = BalloonRouteConfiguration.ROUTES[routeId] ?: return@onOpen true
            refresh(player, routeId, route)

            return@onOpen true
        }

        onNative(Components.ZEP_INTERFACE_SIDE_471) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val move = BalloonMove.fromSideButton(button) ?: return@onNative false

            val routeId = getAttribute(player, ROUTE_ATTRIBUTE, -1)
            if (routeId == -1) return@onNative true

            val routeData = BalloonRouteConfiguration.ROUTES[routeId] ?: return@onNative true
            val stepAttr = stepAttribute(routeId)
            val step = getAttribute(player, stepAttr, 1)

            val stage = routeData.stages.getOrNull(step - 1) ?: return@onNative true

            val progressAttr = progressAttribute(routeId, step)
            val index = getAttribute(player, progressAttr, 0)

            registerLogoutListener(player, "balloon-control-panel") {
                BalloonUtils.clearBalloonState(player, routeId, step)
            }

            val sequence = stage.sequence

            if (move == BalloonMove.BAIL) {
                clearAbortedFlight(player, routeId, step)
                closeInterface(player)
                closeSingleTab(player)
                sendMessage(player, "You bail, but land safely on Entrana.")
                return@onNative true
            }

            if (move.sequenceCode != sequence.getOrNull(index)) {
                clearAbortedFlight(player, routeId, step)
                when (RandomFunction.random(1)) {
                    0 -> BalloonCrashHandler.crashAtOceanSite(player)
                    else -> BalloonCrashHandler.crashAtWoodlandSite(player, BalloonCrashHandler.WoodlandExit.values().random())
                }

                return@onNative true
            }

            move.sound?.let { playAudio(player, it) }
            BalloonUtils.drawBalloon(player, move, routeId, step)

            val newIndex = index + 1
            setAttribute(player, progressAttr, newIndex)
            BalloonUtils.debugNextMove(player, sequence, step, newIndex)
            if (newIndex < sequence.size) return@onNative true

            BalloonUtils.clearStageModels(player)
            removeAttribute(player, progressAttr)
            BalloonUtils.updateScreen(player, routeId, step, routeData)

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

            setAttribute(player, ROUTE_ATTRIBUTE, routeId)
            setAttribute(player, "zep_current_stage", 1)
            setAttribute(player, stepAttribute(routeId), 1)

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

    private fun clearAbortedFlight(player: Player, routeId: Int, step: Int) {
        BalloonUtils.clearBalloonState(player, routeId, step)
        BalloonUtils.clearStageModels(player)
    }

    private fun refresh(player: Player, routeId: Int, routeData: RouteData) {
        val step = getAttribute(player, stepAttribute(routeId), 1)
        val stage = routeData.stages.getOrNull(step - 1) ?: return

        BalloonUtils.drawBaseBalloon(player, routeId, step)

        stage.overlay.invoke(player, Components.ZEP_INTERFACE_470)

        BalloonUtils.debugNextMove(player, stage.sequence, step, 0)
    }
}
