package content.region.asgarnia.falador.quest.black_knights_fortress.plugin

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.world.map.Location
import shared.consts.*

/**
 * @author 'Vexia (original BKFortressPlugin)
 */
class BlackKnightsFortressPlugin : InteractionListener {

    private val LARGE_DOOR_ID = intArrayOf(Scenery.LARGE_DOOR_74, Scenery.LARGE_DOOR_73)
    private val CABBAGE_ID = intArrayOf(Items.CABBAGE_1965, Items.CABBAGE_1967)

    override fun defineListeners() {
        on(LARGE_DOOR_ID, IntType.SCENERY, "open") { player, node ->
            if (player.location.x == 3008) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else {
                sendMessage(player, "You can't open this door.")
            }
            return@on true
        }

        on(Scenery.STURDY_DOOR_2337, IntType.SCENERY, "open") { player, node ->
            when (player.location.y) {
                3514 -> {
                    if (allInEquipment(player, Items.BRONZE_MED_HELM_1139, Items.IRON_CHAINBODY_1101)) {
                        DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                    } else {
                        findNPC(4604)?.let { player.dialogueInterpreter.open(4605, it, true) }
                    }
                }

                3515 -> DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            }
            return@on true
        }

        on(Scenery.DOOR_2338, IntType.SCENERY, "open") { player, node ->
            if (player.location.x > 3019) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else {
                findNPC(4605)?.let { player.dialogueInterpreter.open(4605, it, true, true) }
            }
            return@on true
        }


        on(Scenery.WALL_2341, IntType.SCENERY, "push") { player, node ->
            sendMessage(player, "You push against the wall. You find a secret passage.")
            DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            return@on true
        }

        onUseWith(IntType.SCENERY, CABBAGE_ID, Scenery.HOLE_2336) { player, used, _ ->
            when {
                getQuestStage(player, Quests.BLACK_KNIGHTS_FORTRESS.questName) < 20 -> {
                    sendPlayerDialogue(player, "Why exactly would I want to do that?", Chathead.THINKING)
                }
                getQuestStage(player, Quests.BLACK_KNIGHTS_FORTRESS.questName) >= 30 -> {
                    sendPlayerDialogue(player, "Looks like my work here is done.")
                }
                used.id == Items.CABBAGE_1967 -> {
                    sendDialogue(player,"This is the wrong sort of cabbage!")
                    runTask(player, 3){
                        sendPlayerDialogue(player,"I'm not supposed to be HELPING the witch you know...")
                    }
                }
                else -> {
                    openDialogue(player, 992752973, true, true)
                }
            }
            return@onUseWith true
        }

        on(Scenery.GRILL_2342, IntType.SCENERY, "listen-at") { player, _ ->
            if (getQuestStage(player, Quests.BLACK_KNIGHTS_FORTRESS.questName) < 1) {
                sendPlayerDialogue(player, "Why exactly would I want to do that?")
                return@on true
            }

            lock(player, 10)
            animate(player, Animations.DTTD_BEND_TO_LISTEN_AT_DOOR_4195)

            queueScript(player, 1, QueueStrength.SOFT) {
                animate(player, Animations.BKF_BENT_TO_LISTEN_AT_DOOR_IDLE_4552)
                if (getQuestStage(player, Quests.BLACK_KNIGHTS_FORTRESS.questName) >= 30) {
                    openDialogue(player, AfterSabotageDialogue())
                } else {
                    openDialogue(player, 992752973)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(Items.DOSSIER_9589, IntType.ITEM, "read") { player, node ->
            if (removeItem(player, node.asItem())) {
                lock(player, 1)
                queueScript(player, 1, QueueStrength.NORMAL) { stage: Int ->
                    when (stage) {
                        0 -> {
                            visualize(player, Animations.EXPLODING_DOSSIER_4551, 770)
                            sendDialogueLines(player, "Infiltrate fortress... sabotage secret weapon... self", "destruct in 3...2...ARG!")
                            setAttribute(player, GameAttributes.QUEST_BKF_DOSSIER_INTER, true)
                            return@queueScript delayScript(player, animationCycles(Animations.EXPLODING_DOSSIER_4551))
                        }

                        1 -> {
                            closeChatBox(player)
                            resetAnimator(player)
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, Scenery.GRILL_2342) { _, _ ->
            return@setDest Location.create(3026, 3507, 0)
        }
    }
}

private class AfterSabotageDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when(stage) {
            0 -> sendNPCDialogue(player!!, NPCs.WITCH_611, "It's RUINED! All that work, FIVE years down the drain, who was it! I'll find them and when I do....", Chathead.ANGRY).also { stage++ }
            1 -> sendNPCDialogue(player!!, NPCs.BLACK_KNIGHT_CAPTAIN_610, "Erm.. maybe we can save some of it?", Chathead.THINKING).also { stage++ }
            2 -> sendNPCDialogue(player!!, NPCs.WITCH_611, "SAVE some of it? Are you mad!? That cabbage was a normal cabbage, it spoilt the whole thing and now I have to start all over again!", Chathead.ANGRY).also { stage++ }
            3 -> sendNPCDialogue(player!!, NPCs.BLACK_KNIGHT_CAPTAIN_610, "No need to... get upset... you're scaring the cat.", Chathead.CALM).also { stage++ }
            4 -> sendNPCDialogue(player!!, NPCs.WITCH_611, "'The CAT'? She's not 'THE CAT'!", Chathead.SAD).also { stage++ }
            5 -> sendNPCDialogue(player!!, NPCs.WITCH_611, "She's Maemi... aren't you dear....", Chathead.CALM).also { stage++ }
            6 -> sendNPCDialogue(player!!, NPCs.BLACK_CAT_4607, "Purrr....", Chathead.CHILD_FRIENDLY).also { stage++ }
            7 -> {
                end()
                animate(player!!, Animations.DTTD_STANDING_AFTER_LISTEN_AT_DOOR_4197)
            }
        }
    }
}