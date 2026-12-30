package content.region.asgarnia.burthorpe.quest.troll_stronghold.plugin

import content.data.Quests

import content.global.skill.gather.SkillUtils
import content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue.DadDialogueFile
import core.api.*
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery
import shared.consts.Animations

class TrollStrongholdPlugin : InteractionListener {

    override fun defineListeners() {
        on(intArrayOf(Scenery.ARENA_ENTRANCE_3782, Scenery.ARENA_ENTRANCE_3783), IntType.SCENERY, "open") { player, node ->
            if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) == 1) {
                val dad = findNPC(NPCs.DAD_1125) ?: return@on true
                openDialogue(player, DadDialogueFile(1), dad)
            }

            if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) > 0) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else {
                sendMessage(player, "You need to start the Troll Stronghold quest.")
            }
            return@on true
        }

        on(intArrayOf(Scenery.ARENA_EXIT_3785, Scenery.ARENA_EXIT_3786), IntType.SCENERY, "open") { player, node ->
            if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) < 5) {
                val dad = findNPC(NPCs.DAD_1125) ?: return@on true
                openDialogue(player, DadDialogueFile(1), dad)
            } else {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            }
            return@on true
        }

        on(Scenery.PRISON_DOOR_3780, IntType.SCENERY, "unlock") { player, node ->
            if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) >= 8) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else {
                if (inInventory(player, Items.PRISON_KEY_3135)) {
                    if (DoorActionHandler.handleAutowalkDoor(player, node.asScenery()) &&
                        removeItem(player, Items.PRISON_KEY_3135)
                    ) {
                        if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) == 5) {
                            setQuestStage(player, Quests.TROLL_STRONGHOLD.questName, 8)
                        }
                        sendMessage(player, "You unlock the prison door.")
                    }
                } else {
                    sendMessage(player, "The prison door is locked.")
                }
            }
            return@on true
        }

        pickpocketNPCs.forEach { data ->
            val npcId = data[0] as Int
            val failTransform = data[1] as Int
            val keyItem = data[2] as Int

            on(npcId, IntType.NPC, "pickpocket") { player, node ->
                val npc = node.asNpc()
                queueScript(player,1,QueueStrength.NORMAL) { stage ->
                    when (stage) {
                        0 -> {
                            if (!hasLevelDyn(player, Skills.THIEVING, 30)) {
                                sendMessage(player, "You need to be a level 30 thief to pickpocket ${npc.name}.")
                                return@queueScript stopExecuting(player)
                            }
                            animate(player, Animation(Animations.HUMAN_PICKPOCKET_881))
                            return@queueScript delayScript(player, 3)
                        }
                        1 -> {
                            val success = SkillUtils.success(player, Skills.THIEVING)
                            if (success) {
                                if (isQuestInProgress(player, Quests.TROLL_STRONGHOLD.questName, 8, 10)) {
                                    if (addItem(player, keyItem)) {
                                        sendMessage(player, "You find a small key on ${npc.name}.")
                                    } else {
                                        sendMessage(player, "You don't have enough inventory space.")
                                    }
                                } else {
                                    sendMessage(player, "You find nothing on ${npc.name}.")
                                }
                            } else {
                                sendChat(npc, "What you think you doing?")
                                transformNpc(npc, failTransform, 50)
                                npc.attack(player)
                            }
                            return@queueScript stopExecuting(player)
                        }
                        else -> return@queueScript stopExecuting(player)
                    }
                }
                return@on true
            }
        }

        onUseWith(IntType.SCENERY, Items.CELL_KEY_1_3136, Scenery.CELL_DOOR_3765) { player, _, with ->
            unlockCellDoor(player, with, Items.CELL_KEY_1_3136, NPCs.TROLL_EADGAR_1113, mapOf(8 to 9, 10 to 11), "Thanks! I'm off back home!")
            return@onUseWith true
        }

        on(Scenery.CELL_DOOR_3765, IntType.SCENERY, "unlock") { player, node ->
            unlockCellDoor(player, node, Items.CELL_KEY_1_3136, NPCs.TROLL_EADGAR_1113, mapOf(8 to 9, 10 to 11), "Thanks! I'm off back home!")
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.CELL_KEY_2_3137, Scenery.CELL_DOOR_3767) { player, _, with ->
            unlockCellDoor(player, with, Items.CELL_KEY_2_3137, NPCs.TROLL_GODRIC_1114, mapOf(8 to 10, 9 to 11), "Thank you, my friend.")
            return@onUseWith true
        }
        on(Scenery.CELL_DOOR_3767, IntType.SCENERY, "unlock") { player, node ->
            unlockCellDoor(player, node, Items.CELL_KEY_2_3137, NPCs.TROLL_GODRIC_1114, mapOf(8 to 10, 9 to 11), "Thank you, my friend.")
            return@on true
        }

        on(Scenery.EXIT_3761, IntType.SCENERY, "open") { player, _ ->
            player.properties.teleportLocation = Location.create(2827, 3646, 0)
            return@on true
        }

        on(Scenery.SECRET_DOOR_3762, IntType.SCENERY, "open") { player, _ ->
            if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) >= 8) {
                player.properties.teleportLocation = Location.create(2824, 10050, 0)
            } else {
                sendMessage(player, "You don't know how to open the secret door.")
            }
            return@on true
        }
    }

    private fun unlockCellDoor(player: Player, node: Node, keyItem: Int, npcId: Int, questStageMapping: Map<Int, Int>, npcMessage: String) {
        if (!inInventory(player, keyItem)) {
            sendMessage(player, "The cell door is locked.")
            return
        }

        val npc = findNPC(npcId) ?: return
        sendMessage(player, "You unlock the cell door.")

        val currentStage = getQuestStage(player, Quests.TROLL_STRONGHOLD.questName)
        questStageMapping[currentStage]?.let { setQuestStage(player, Quests.TROLL_STRONGHOLD.questName, it) }

        sendNPCDialogue(player, npcId, npcMessage)
        val originalCombatRange = npc.combatRange
        npc.walkRadius = 40
        npc.combatRange = 0

        submitWorldPulse(object : Pulse(1) {
            var count = 0
            var stage = 0
            var trigger = true
            var targetLocation = Location(0, 0, 0)

            override fun pulse(): Boolean {
                if (npc.location == targetLocation) {
                    stage++
                    trigger = true
                }

                if (trigger) {
                    trigger = false
                    when (stage) {
                        0 -> {
                            forceWalk(npc, Location(2831, if (npcId == NPCs.TROLL_EADGAR_1113) 10082 else 10078, 0), "direct")
                            npc.walkRadius = 11
                            npc.combatRange = originalCombatRange
                            npc.isWalks = false
                            targetLocation = Location(2831, if (npcId == NPCs.TROLL_EADGAR_1113) 10082 else 10078, 0)
                        }
                        1 -> {
                            DoorActionHandler.handleAutowalkDoor(npc, node.asScenery())
                            targetLocation = Location(2832, if (npcId == NPCs.TROLL_EADGAR_1113) 10082 else 10078, 0)
                        }
                        4 -> {
                            forceWalk(npc, Location(2836, if (npcId == NPCs.TROLL_EADGAR_1113) 10082 else 10078, 0), "direct")
                            targetLocation = Location(2836, if (npcId == NPCs.TROLL_EADGAR_1113) 10082 else 10078, 0)
                        }
                        5 -> {
                            forceWalk(npc, Location(2836, 10061, 0), "direct")
                            targetLocation = Location(2836, 10061, 0)
                        }
                        6 -> {
                            forceWalk(npc, Location(2824, 10050, 0), "direct")
                            targetLocation = Location(2824, 10050, 0)
                        }
                        7 -> {
                            npc.teleport(Location(2823, 10035, 0))
                            npc.startDeath(null)
                            npc.isWalks = true
                            return true
                        }
                    }
                }

                if (count++ > 100) {
                    npc.startDeath(null)
                    npc.isWalks = true
                    return true
                }
                return false
            }
        })
    }


    companion object {
        val pickpocketNPCs = listOf(listOf(NPCs.TWIG_1128, NPCs.TWIG_1126, Items.CELL_KEY_1_3136), listOf(NPCs.BERRY_1129, NPCs.BERRY_1127, Items.CELL_KEY_2_3137))
    }
}
