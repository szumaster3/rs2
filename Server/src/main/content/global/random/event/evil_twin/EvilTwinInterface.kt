package content.global.random.event.evil_twin

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import shared.consts.Components
import shared.consts.Sounds
import shared.consts.Animations

/**
 * Handles interfaces for Evil Twin random event.
 * @author Emperor
 */
class EvilTwinInterface : InterfaceListener {

    override fun defineInterfaceListeners() {

        /*
         * Listener for when the crane control interface is opened
         */

        onOpen(Components.CRANE_CONTROL_240) { player, _ ->
            player.lock()
            return@onOpen true
        }

        /*
         * Listener for when the crane control interface is closed
         */

        onClose(Components.CRANE_CONTROL_240) { player, _ ->
            player.unlock()
            return@onClose true
        }

        /*
         * Listener for button interactions within the crane control interface
         */

        onNative(Components.CRANE_CONTROL_240) { player, _, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1 || buttonID !in 28..33) return@onNative false
            if (buttonID == 33) {
                closeTabInterface(player)
                return@onNative true
            }
            if (getAttribute(player,EvilTwinUtils.SUCCESS,false)) return@onNative false
            val region = EvilTwinUtils.getRegion(player)
            val crane = EvilTwinUtils.cranes[player] ?: return@onNative false
            when (buttonID) {
                28 -> {
                    var evilTwinCaught = false
                    for (npc in region.planes[0].npcs) {
                        if (npc.location == crane.location) {
                            evilTwinCaught = EvilTwinUtils.isEvilTwin(npc, player.getAttribute(EvilTwinUtils.RANDOM_EVENT, 0))
                            if (evilTwinCaught) {
                                setAttribute(player,EvilTwinUtils.SUCCESS, true)
                                sendMessage(player, "You caught the Evil twin!")
                            } else {
                                sendMessage(player, "You caught an innocent civilian!")
                            }

                            npc.lock(10)
                            player.locks.lockComponent(15)
                            visualize(npc, 4001, 666)
                            EvilTwinUtils.updateCraneCam(player, 10, 4)
                            GameWorld.Pulser.submit(object : Pulse(5, player) {

                                var counter = 0

                                override fun pulse(): Boolean {

                                    when (counter++) {

                                        0 -> {
                                            animate(player, 4004)

                                            SceneryBuilder.remove(crane)

                                            SceneryBuilder.add(
                                                Scenery(
                                                    66, crane.location, 22, 0
                                                )
                                            )

                                            npc.transform(npc.id + 20)
                                            npc.lock(20)

                                            npc.walkingQueue.reset()
                                            npc.walkingQueue.addPath(
                                                region.baseLocation.x + 10, region.baseLocation.y + 4
                                            )

                                            delay = npc.walkingQueue.queue.size + 1

                                            EvilTwinUtils.craneNPCs[player] = npc
                                        }

                                        1 -> {
                                            EvilTwinUtils.craneNPCs.remove(player)

                                            playAudio(
                                                player, Sounds.TWIN_LOWER_CRANE_2272
                                            )

                                            animate(
                                                npc, Animation.create(Animations.GRAB_EVIL_TWIN_FALLING_4003), true
                                            )

                                            delay = 3
                                        }

                                        2 -> {

                                            npc.reTransform()
                                            npc.faceLocation(player.location)

                                            playAudio(
                                                player, Sounds.TWIN_CRANE_DROP_2271
                                            )

                                            if (evilTwinCaught) {

                                                playJingle(player, 101)

                                                EvilTwinUtils.removeSuspects(player)

                                                npc.animate(
                                                    Animation.create(Animations.EMOTE_ANGRY_859)
                                                )

                                                runTask(player, 16) {
                                                    npc.clear()
                                                }

                                            } else {
                                                npc.sendChat(
                                                    "You're putting me in prison?!"
                                                )
                                            }

                                            val resetCrane = crane.transform(
                                                crane.id, crane.rotation, region.baseLocation.transform(
                                                    14, 12, 0
                                                )
                                            )

                                            EvilTwinUtils.cranes[player] = resetCrane

                                            SceneryBuilder.add(
                                                Scenery(
                                                    14977, resetCrane.location, 22, 0
                                                )
                                            )

                                            SceneryBuilder.add(resetCrane)
                                        }

                                        3 -> {

                                            EvilTwinUtils.updateCraneCam(
                                                player, 14, 12
                                            )

                                            if (evilTwinCaught) {

                                                player.interfaceManager.closeSingleTab()

                                                openDialogue(
                                                    player, MollyDialogue(0), EvilTwinUtils.mollyNPCs[player]!!
                                                )

                                            } else {

                                                EvilTwinUtils.decreaseTries(
                                                    player
                                                )
                                            }

                                            return true
                                        }
                                    }

                                    return false
                                }
                            })

                            player.packetDispatch.sendSceneryAnimation(
                                crane, Animation.create(Animations.GRAB_EVIL_CLAW_GRABBING_4000)
                            )

                            return@onNative true
                        }
                    }

                    EvilTwinUtils.decreaseTries(player)

                    player.packetDispatch.sendSceneryAnimation(
                        crane, Animation.create(Animations.GRAB_EVIL_CLAW_GRABBING_4000)
                    )

                    return@onNative true
                }


                29 -> EvilTwinUtils.moveCrane(player, Direction.SOUTH)
                30 -> EvilTwinUtils.moveCrane(player, Direction.NORTH)
                31 -> EvilTwinUtils.moveCrane(player, Direction.EAST)
                32 -> EvilTwinUtils.moveCrane(player, Direction.WEST)
            }

            playAudio(player, Sounds.TWIN_MOVE_CRANE_2273)
            return@onNative true
        }
    }
}