package content.region.asgarnia.white_wolf_mountain.plugin

import content.data.skill.SkillingTool
import content.region.asgarnia.white_wolf_mountain.dialogue.HoloyDialogue
import content.region.asgarnia.white_wolf_mountain.dialogue.KhorvakDialogue
import content.region.asgarnia.white_wolf_mountain.dialogue.RohakDialogue
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.node.entity.skill.Skills
import shared.consts.NPCs
import shared.consts.Scenery

class WhiteWolfMountainPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles interaction with scenery block for snow queen.
         */

        on(Scenery.ROCK_SLIDE_2634, SCENERY, "mine", "investigate") { player, node ->
            val option = getUsedOption(player)
            val pickaxe = SkillingTool.getPickaxe(player)
            val rockScenery = node as core.game.node.scenery.Scenery

            if (option == "investigate") {
                sendMessage(player, "These rocks contain nothing interesting.")
                sendMessage(player, "They are just in the way.")
                return@on true
            }

            if (getDynLevel(player, Skills.MINING) < 50) {
                sendMessage(player, "You need a Mining level of 50 to mine this rock slide.")
                return@on true
            }

            if (pickaxe == null) {
                sendMessage(player, "You do not have a pickaxe to use.")
                return@on true
            }

            val first = rockScenery.transform(Scenery.ROCKSLIDE_472)
            val second = rockScenery.transform(Scenery.ROCKSLIDE_473)
            if (!SceneryBuilder.replace(rockScenery, first)) return@on true

            lock(player, 6)
            animate(player, pickaxe.animation)
            submitWorldPulse(object : Pulse(2) {
                private var stage = 0

                override fun pulse(): Boolean {
                    when (stage++) {
                        0 -> return !SceneryBuilder.replace(first, second)
                        1 -> {
                            if (!SceneryBuilder.remove(second)) return true
                            if (player.isActive && player.location.withinDistance(rockScenery.location, 3)) {
                                player.walkingQueue.reset()
                                if (player.location.x < 2839) {
                                    player.walkingQueue.addPath(2840, 3517, true)
                                } else {
                                    player.walkingQueue.addPath(2837, 3518, true)
                                }
                            }
                            setDelay(4)
                        }
                        else -> {
                            addScenery(rockScenery)
                            return true
                        }
                    }
                    return false
                }
            })

            return@on true
        }

        /*
         * Handles talking to NPCs around bar.
         */

        on(NPCs.HOLOY_4559, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, HoloyDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DWARFROCK_ENGINEER2_1842, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, KhorvakDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.HUNDRED_DWARF_DAD_ROHAK_3403, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RohakDialogue(), node.asNpc())
            return@on true
        }

    }
}