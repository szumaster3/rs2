package content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.seers_village.quest.elemental_workshop_2.cutscene.EW2Cutscene
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_ALL_COGS
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_CART_LEVER
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_COG_PIN1
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_COG_PIN2
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_COG_PIN3
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_CRANE_POSN
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_CRANE_STATE
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_TANK_DOOR
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_EXTRACTOR_GUN
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_FAN_LEVER
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_FAN_STATE
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_HATCH
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_JIG_CART
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_MACHINERY
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_PIPE
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_TANK_RACK
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_EAST_VALVE
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_WEST_VALVE
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

class EW2Plugin : InteractionListener {
    companion object {
        val craneStates = intArrayOf(

            Scenery.OLD_CRANE_18638,
            Scenery.OLD_CRANE_18637,
            Scenery.OLD_CRANE_18636,
            Scenery.OLD_CRANE_18635,

            Scenery.OLD_CRANE_18626,
            Scenery.OLD_CRANE_18625,
            Scenery.OLD_CRANE_18624,
            Scenery.OLD_CRANE_18623,

            Scenery.OLD_CRANE_18630,
            Scenery.OLD_CRANE_18629,
            Scenery.OLD_CRANE_18628,
            Scenery.OLD_CRANE_18627,

            Scenery.OLD_CRANE_18634,
            Scenery.OLD_CRANE_18633,
            Scenery.OLD_CRANE_18632,
            Scenery.OLD_CRANE_18631
        )

        val jigCartStates = intArrayOf(
            NPCs.ELEM2_CART_NPC_EMPTY_4913,
            NPCs.ELEM2_CART_NPC_BAR_4914,
            NPCs.ELEM2_CART_NPC_BAR_HOT_4915,
            NPCs.ELEM2_CART_NPC_FLAT_HOT_BAR_4916,
            NPCs.ELEM2_CART_NPC_FLAT_BAR_4917,
            NPCs.ELEM2_CART_NPC_FLAT_BAR_DRY_4918,
        )

        val jigCartLocations = arrayOf(
            Location(1954, 5147, 2),
            Location(1946, 5155, 2),
            Location(1953, 5162, 2),
            Location(1961, 5155, 2)
        )

        val tankDoorStates = intArrayOf(
            Scenery.DOOR_18651,
            Scenery.DOOR_18652,
            Scenery.DOOR_18653,
            Scenery.DOOR_18654,
            Scenery.DOOR_18655,
            Scenery.DOOR_18656,
            Scenery.DOOR_18657,
            Scenery.DOOR_18658,
            Scenery.DOOR_18659
        )

        val steamPressStates = intArrayOf(
            Scenery.STEAM_PRESS_18643,
            Scenery.STEAM_PRESS_18644,
            Scenery.STEAM_PRESS_18645
        )

        fun syncCrane(player: Player) {
            val mat = getVarbit(player, EW2_CRANE_STATE)
            val pos = getVarbit(player, EW2_CRANE_POSN)
            val targetIndex = (mat * 4) + pos
            val newId = craneStates.getOrNull(targetIndex) ?: return

            val craneLoc = toInstance(player, Location(1952, 5143, 2))
            val session = getAttribute<EW2Session?>(player, "ew2-session", null) ?: return
            val currentObject = getScenery(craneLoc) ?: return

            if (!craneStates.contains(currentObject.id)) return
            if (currentObject.id == newId) return

            val currentIndex = craneStates.indexOf(currentObject.id)
            val currentPos = if (currentIndex != -1) currentIndex % 4 else pos

            var animId = -1
            var soundId = -1
            if (currentPos != pos) {
                when {
                    currentPos == 1 && pos == 0 -> {
                        animId = Animations.ELEM2_UP_TO_DOWN_OVERLAVA_4889
                        soundId = Sounds.EW2_CRANE_LOWER_3169
                    }

                    currentPos == 0 && pos == 1 -> {
                        animId = Animations.ELEM2_DOWN_TO_UP_OVERLAVA_4890
                        soundId = Sounds.EW2_CRANE_LOWER_3169
                    }

                    currentPos == 3 && pos == 2 -> {
                        animId = Animations.ELEM2_UP_TO_DOWN_OVERTRACK_4887
                        soundId = Sounds.EW2_CRANE_LOWER_3169
                    }

                    currentPos == 2 && pos == 3 -> {
                        animId = Animations.ELEM2_DOWN_TO_UP_OVERTRACK_4888
                        soundId = Sounds.EW2_CRANE_LOWER_3169
                    }

                    currentPos == 1 && pos == 3 -> {
                        animId = Animations.ELEM2_ROTATE_FROM_OVERTRACK_TO_OVERLAVA_4892
                        soundId = Sounds.EW2_CRANE_TURN_3170
                    }

                    currentPos == 3 && pos == 1 -> {
                        animId = Animations.ELEM2_ROTATE_FROM_OVERTRACK_TO_OVERLAVA_4892
                        soundId = Sounds.EW2_CRANE_TURN_3170
                    }
                }
            }

            queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->
                when (stage) {
                    0 -> {
                        if (animId != -1) {
                            val anim = Animation(animId)
                            animateScenery(player, currentObject, animId)
                            playAudio(player, soundId)
                            return@queueScript delayScript(player, anim.duration)
                        } else return@queueScript delayScript(player, 1)
                    }

                    1 -> {
                        if (getAttribute<EW2Session?>(
                                player,
                                "ew2-session",
                                null
                            ) !== session
                        ) return@queueScript stopExecuting(player)
                        replaceScenery(currentObject, newId, -1)
                        syncCart(player)

                        if (newId == Scenery.OLD_CRANE_18634) {
                            if (!getAttribute(player, GameAttributes.EW2_QUEST_DIPPED, false) &&
                                getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 6
                            ) {
                                setAttribute(player, GameAttributes.EW2_QUEST_DIPPED, true)
                            }
                        }
                        return@queueScript stopExecuting(player)
                    }

                    else -> return@queueScript stopExecuting(player)
                }
            }
            syncCart(player)
        }

        fun syncCart(player: Player) {
            val cartState = getVarbit(player, EW2_JIG_CART)
            val cartPosIndex = getVarbit(player, EW2_CART_LEVER)
            val targetId = jigCartStates.getOrNull(cartState) ?: return
            val targetLocation = toInstance(player, jigCartLocations.getOrNull(cartPosIndex) ?: return)
            val tankState = getVarbit(player, EW2_TANK_RACK)

            val trackCenter = toInstance(player, Location(1953, 5155, 2))
            val existingCart = findLocalNPCs(trackCenter, 15).find { it.id in jigCartStates }
            if (existingCart != null) {
                if (existingCart.id != targetId) {
                    existingCart.transform(targetId)
                }

                if (!existingCart.walkingQueue.isMoving && existingCart.location != targetLocation) {
                    teleport(existingCart, targetLocation)
                }

                if (tankState == 3 || tankState == 4 || tankState == 6 || tankState == 7) {
                    existingCart.clear()
                }

            } else {
                val newCart = NPC.create(targetId, targetLocation)
                newCart.init()

                if (tankState == 3 || tankState == 4 || tankState == 6 || tankState == 7) {
                    newCart.clear()
                }
            }
        }

        val cogRange = (Scenery.COG_18667..Scenery.COG_18684).toList().toIntArray()
        val smallCogs = intArrayOf(Scenery.COG_18673, Scenery.COG_18667, Scenery.COG_18670)
        val medCogs = intArrayOf(Scenery.COG_18674, Scenery.COG_18668, Scenery.COG_18671)
        val largeCogs = intArrayOf(Scenery.COG_18675, Scenery.COG_18669, Scenery.COG_18672)

        fun syncCogs(player: Player) {
            val lever = getVarbit(player, EW2_FAN_LEVER)
            val cogs1 = getScenery(toInstance(player, Location(1959, 5157, 2)))
            val cogs2 = getScenery(toInstance(player, Location(1959, 5156, 2)))

            if (cogs1 != null && cogs2 != null) {
                if (lever == 1) {
                    animateScenery(cogs1, Animations.ELEM2_WIND_COGS_REVERSE_4906)
                    animateScenery(cogs2, Animations.ELEM2_WIND_COGS_REVERSE_4906)
                } else {
                    animateScenery(cogs1, -1)
                    animateScenery(cogs2, -1)
                }
            }
        }

        fun syncSteamPress(player: Player) {
            val pressLoc = toInstance(player, Location(1946, 5155, 2))
            addScenery(core.game.node.scenery.Scenery(steamPressStates[2], pressLoc, 0))
        }

        fun syncTank(player: Player) {
            val waterIn = getVarbit(player, EW2_WEST_VALVE)
            val waterOut = getVarbit(player, EW2_EAST_VALVE)
            val cart = getVarbit(player, EW2_TANK_RACK)
            val tankLoc = toInstance(player, location(1951, 5164, 2))
            val currentObject = getScenery(tankLoc)

            val session = getAttribute<EW2Session?>(player, "ew2-session", null) ?: return
            val waterAttribute = "/save:quest:ew2-water-level"

            if (waterIn == 0 && waterOut == 0) {
                val level = getAttribute(player, waterAttribute, 0)
                if (currentObject == null && level in 1..2) {
                    addScenery(
                        core.game.node.scenery.Scenery(
                            if (level == 1) Scenery.WATER_TANK_18660 else Scenery.WATER_TANK_18661, tankLoc
                        )
                    )
                }
                return
            }
            val targetWater = if (waterIn == 0) 0 else if (waterOut == 0) 2 else 1
            setAttribute(player, waterAttribute, targetWater)

            if (waterIn == 0 && waterOut == 1) {
                if (currentObject != null && currentObject.id == Scenery.WATER_TANK_18661) {
                    queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->
                        when (stage) {
                            0 -> {
                                animateScenery(player, currentObject, Animations.ELEM2_WATERTANK_EMPTY_4903)
                                playAudio(player, Sounds.EW2_WATER_RACK_3184)
                                return@queueScript delayScript(
                                    player,
                                    Animation(Animations.ELEM2_WATERTANK_EMPTY_4903).duration
                                )
                            }

                            1 -> {
                                if (getAttribute<EW2Session?>(player, "ew2-session", null) !== session ||
                                    getVarbit(player, EW2_WEST_VALVE) != waterIn || getVarbit(
                                        player,
                                        EW2_EAST_VALVE
                                    ) != waterOut
                                ) return@queueScript stopExecuting(player)
                                getScenery(tankLoc)?.takeIf { it.id == Scenery.WATER_TANK_18661 }
                                    ?.let { removeScenery(it) }
                                return@queueScript stopExecuting(player)
                            }

                            else -> return@queueScript stopExecuting(player)
                        }
                    }
                }

                if (currentObject != null && currentObject.id == Scenery.WATER_TANK_18660) {
                    removeScenery(currentObject)
                    playAudio(player, Sounds.EW2_WATER_RACK_3184)
                }
            }

            if (waterIn == 1 && waterOut == 0) {
                if (currentObject?.id == Scenery.WATER_TANK_18661) return

                queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->

                    var animTarget = currentObject
                    if (animTarget == null || animTarget.id != Scenery.WATER_TANK_18660) {
                        animTarget = core.game.node.scenery.Scenery(Scenery.WATER_TANK_18660, tankLoc)
                        addScenery(animTarget)
                    }

                    when (stage) {
                        0 -> {
                            animateScenery(player, animTarget, Animations.ELEM2_WATERTANK_FILL_4902)
                            playAudio(player, Sounds.EW2_WATER_FLOW_3183)
                            return@queueScript delayScript(
                                player,
                                Animation(Animations.ELEM2_WATERTANK_FILL_4902).duration
                            )
                        }

                        1 -> {
                            if (getAttribute<EW2Session?>(player, "ew2-session", null) !== session ||
                                getVarbit(player, EW2_WEST_VALVE) != waterIn || getVarbit(
                                    player,
                                    EW2_EAST_VALVE
                                ) != waterOut
                            ) return@queueScript stopExecuting(player)

                            val existing = getScenery(tankLoc)
                            if (existing != null) removeScenery(existing)
                            addScenery(core.game.node.scenery.Scenery(Scenery.WATER_TANK_18661, tankLoc))

                            if (cart == 3 && getVarbit(player, EW2_TANK_RACK) == 3) {
                                setVarbit(player, EW2_TANK_RACK, 6, true)
                                setVarbit(player, EW2_JIG_CART, 4, true)
                                syncTankDoor(player)
                                playAudio(player, Sounds.EW2_COOL_BAR_3168)

                                if (!getAttribute(player, GameAttributes.EW2_QUEST_WATERED, false)
                                    && getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 6
                                ) {
                                    setAttribute(player, GameAttributes.EW2_QUEST_WATERED, true)
                                }
                            }
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }

            if (waterIn == 1 && waterOut == 1) {
                if (currentObject?.id == Scenery.WATER_TANK_18661) {
                    queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->
                        when (stage) {
                            0 -> {
                                animateScenery(player, currentObject, Animations.ELEM2_WATERTANK_EMPTY_4903)
                                playAudio(player, Sounds.EW2_WATER_FLOW_3183)
                                return@queueScript delayScript(
                                    player,
                                    Animation(Animations.ELEM2_WATERTANK_EMPTY_4903).duration
                                )
                            }

                            1 -> {
                                if (getAttribute<EW2Session?>(player, "ew2-session", null) !== session ||
                                    getVarbit(player, EW2_WEST_VALVE) != waterIn || getVarbit(
                                        player,
                                        EW2_EAST_VALVE
                                    ) != waterOut
                                ) return@queueScript stopExecuting(player)
                                getScenery(tankLoc)?.takeIf { it.id == Scenery.WATER_TANK_18661 }
                                    ?.let { removeScenery(it) }
                                addScenery(core.game.node.scenery.Scenery(Scenery.WATER_TANK_18660, tankLoc))
                                return@queueScript stopExecuting(player)
                            }

                            else -> return@queueScript stopExecuting(player)
                        }
                    }
                } else {
                    addScenery(core.game.node.scenery.Scenery(Scenery.WATER_TANK_18660, tankLoc))
                    playAudio(player, Sounds.EW2_WATER_FLOW_3183)
                }
            }
        }

        fun syncTankDoor(player: Player) {
            val session = getAttribute<EW2Session?>(player, "ew2-session", null) ?: return
            val state = getVarbit(player, EW2_TANK_RACK)
            val doorLoc = toInstance(player, Location(1953, 5162, 2))
            val currentObject = getScenery(doorLoc) ?: return
            val targetId = tankDoorStates.getOrNull(state) ?: return

            if (currentObject.id == targetId) return

            var animId = -1
            var soundId = -1

            when {
                (currentObject.id == Scenery.DOOR_18651 && targetId == Scenery.DOOR_18652)
                        || (currentObject.id == Scenery.DOOR_18654 && targetId == Scenery.DOOR_18655)
                        || (currentObject.id == Scenery.DOOR_18657 && targetId == Scenery.DOOR_18658) -> {
                    animId = Animations.CASTLEWARS_BALLISTA_FIRE_4871
                    soundId = Sounds.EW2_DIAL_SPIN_2326
                }

                (currentObject.id == Scenery.DOOR_18652 && targetId == Scenery.DOOR_18651)
                        || (currentObject.id == Scenery.DOOR_18655 && targetId == Scenery.DOOR_18654)
                        || (currentObject.id == Scenery.DOOR_18658 && targetId == Scenery.DOOR_18657) -> {
                    animId = Animations.CASTLEWARS_BALLISTA_READY_4872
                    soundId = Sounds.EW2_DIAL_SPIN_2326
                }

                (currentObject.id == Scenery.DOOR_18652 && targetId == Scenery.DOOR_18653)
                        || (currentObject.id == Scenery.DOOR_18655 && targetId == Scenery.DOOR_18656)
                        || (currentObject.id == Scenery.DOOR_18658 && targetId == Scenery.DOOR_18659) -> {
                    animId = Animations.CASTLEWARS_PLAYER_PLACE_BALLISTA_4873
                    soundId = Sounds.EW2_SCREW_TURN_3182
                }

                (currentObject.id == Scenery.DOOR_18653 && targetId == Scenery.DOOR_18652)
                        || (currentObject.id == Scenery.DOOR_18653 && targetId == Scenery.DOOR_18655)
                        || (currentObject.id == Scenery.DOOR_18656 && targetId == Scenery.DOOR_18652)
                        || (currentObject.id == Scenery.DOOR_18659 && targetId == Scenery.DOOR_18652) -> {
                    animId = Animations.CASTLEWARS_PLAYER_PLACE_FLARE_4874
                    soundId = Sounds.EW2_SCREW_TURN_3182
                }
            }

            val isDroppingCart =
                (currentObject.id == Scenery.DOOR_18656 || currentObject.id == Scenery.DOOR_18659) && targetId == Scenery.DOOR_18652

            queueScript(player, 0, QueueStrength.SOFT) { stage: Int ->
                when (stage) {
                    0 -> {
                        if (isDroppingCart) syncCart(player)

                        if (animId != -1) {
                            animateScenery(player, currentObject, animId)
                            if (soundId != -1) playAudio(player, soundId)
                            return@queueScript delayScript(player, Animation(animId).duration)
                        }
                        return@queueScript delayScript(player, 1)
                    }

                    1 -> {
                        if (getAttribute<EW2Session?>(
                                player,
                                "ew2-session",
                                null
                            ) !== session
                        ) return@queueScript stopExecuting(player)
                        replaceScenery(currentObject, targetId, -1)

                        if (!isDroppingCart) syncCart(player)
                        return@queueScript stopExecuting(player)
                    }

                    else -> return@queueScript stopExecuting(player)
                }
            }
        }

        fun syncFan(player: Player) {
            val fanMachine = getVarbit(player, EW2_FAN_LEVER)
            setVarbit(player, EW2_FAN_STATE, fanMachine, true)
        }

        private fun searchCogCrate(player: Player, cogItem: Int, cogName: String) {
            if (!inInventory(player, cogItem)) {
                addItemOrDrop(player, cogItem)
                sendMessage(player, "You find a $cogName cog.")
            } else {
                sendMessage(player, "It's empty.")
            }
        }

        private fun placeCog(player: Player, item: Item, varbit: Int) {
            if (getVarbit(player, EW2_FAN_LEVER) != 0) return
            val session = getAttribute<EW2Session?>(player, "ew2-session", null) ?: return
            face(player, player.location.transform(1, 0, 0))
            queueScript(player, 1) {
                if (getAttribute<EW2Session?>(player, "ew2-session", null) !== session || getVarbit(
                        player,
                        EW2_FAN_LEVER
                    ) != 0
                ) return@queueScript stopExecuting(player)
                val (cogVal, cogName) = when (item.id) {
                    Items.SMALL_COG_9726 -> 1 to "small"
                    Items.MEDIUM_COG_9725 -> 2 to "medium-sized"
                    Items.LARGE_COG_9724 -> 3 to "big"
                    else -> return@queueScript stopExecuting(player)
                }
                if (getVarbit(player, varbit) == 0 && removeItem(player, item)) {
                    setVarbit(player, varbit, cogVal, true)
                    sendItemDialogue(player, item, "You put the $cogName cog onto the shaft.")
                    animate(player, Animations.HUMAN_LOCKEDCHEST_537)
                    playAudio(player, Sounds.EW2_PLACE_COG_3178)
                    syncCogs(player)
                }
                return@queueScript stopExecuting(player)
            }
        }

        private fun handleValve(player: Player, valveVarbit: Int) {
            val valveState = getVarbit(player, valveVarbit)
            val door = getVarbit(player, EW2_TANK_DOOR)

            if (door == 1) {
                sendMessage(player, "The valve won't turn, maybe the door needs to be closed first.")
                return
            }

            if (valveVarbit == EW2_WEST_VALVE && getVarbit(player, EW2_PIPE) == 0) {
                sendMessage(
                    player,
                    "You turn the valve but nothing happens, maybe the pipe needs to be repaired first."
                )
                return
            }

            lockInteractions(player, 4)
            animate(player, Animations.ELEM1_QIP_TURN_VALVE_4861)

            val nextState = valveState xor 1
            setVarbit(player, valveVarbit, nextState, true)
            queueScript(player, 3, QueueStrength.SOFT) {
                syncTank(player)
                sendDialogue(player, if (nextState == 1) "You open the valve." else "You close the valve.")
                playAudio(player, Sounds.EW2_WATER_VALVE_3185)
                return@queueScript true
            }
        }

        fun toInstance(player: Player, staticLoc: Location): Location {
            val session = player.getAttribute<EW2Session?>("ew2-session", null) ?: return staticLoc
            val offsetX = staticLoc.x - 1920
            val offsetY = staticLoc.y - 5120
            return session.base.transform(offsetX, offsetY, staticLoc.z)
        }
    }

    override fun defineListeners() {
        on(Scenery.BOOKCASE_17382, IntType.SCENERY, "search") { player, _ ->
            if (isQuestComplete(player, Quests.ELEMENTAL_WORKSHOP_I.questName)
                && !hasAnItem(player, Items.BEATEN_BOOK_9717).exists()
                && hasLevelStat(player, Skills.MAGIC, 20)
                && hasLevelStat(player, Skills.SMITHING, 30)
            ) {
                sendItemDialogue(player, Items.BEATEN_BOOK_9717, "You find an old-looking book.")
                addItemOrDrop(player, Items.BEATEN_BOOK_9717)

                if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) == 0) {
                    setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 1)

                    setVarbit(player, EW2_CRANE_POSN, 3, true)
                }
            } else {
                sendMessage(player, "You search the books...")
                sendMessage(player, "You find nothing of interest.")
            }
            return@on true
        }

        on(Items.SCROLL_9721, IntType.ITEM, "read") { player, _ ->
            openInterface(player, 222)
            sendString(player, "", 222, 1)
            sendString(player, "Down", 222, 2)
            sendString(player, "2 N", 222, 3)
            sendString(player, "2 E", 222, 4)
            sendString(player, "2 N", 222, 5)
            sendString(player, "2 E", 222, 6)
            sendString(player, "10 N", 222, 7)
            sendString(player, "4 W", 222, 8)
            sendString(player, "Pipe 3.", 222, 9)

            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) == 2) {
                setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 3)
            }

            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) >= 3 && getVarbit(
                    player,
                    EW2_MACHINERY
                ) == 0
            )
                setVarbit(player, EW2_MACHINERY, 1, true)
            return@on true
        }

        on(Scenery.MACHINERY_18594, IntType.SCENERY, "search") { player, _ ->
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) < 3) return@on true
            if (!hasAnItem(player, Items.KEY_9722).exists()) {
                sendItemDialogue(player, Items.KEY_9722, "You find a key hidden in the third pipe.")
                addItemOrDrop(player, Items.KEY_9722)
            } else {
                sendDialogue(player, "You search the machinery but find nothing.")
            }

            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) == 3) {
                setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 4)
            }
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.KEY_9722, Scenery.HATCH_18595) { player, _, _ ->
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) < 4) return@onUseWith true
            sendItemDialogue(player, Items.KEY_9722, "The key fits the lock in the hatch perfectly.")
            setVarbit(player, EW2_HATCH, 1, true)
            return@onUseWith true
        }

        on(Scenery.HATCH_18595, IntType.SCENERY, "open") { player, _ ->
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) >= 4 && inInventory(
                    player,
                    Items.KEY_9722
                )
            ) {
                sendItemDialogue(player, Items.KEY_9722, "The key fits the lock in the hatch perfectly.")
                setVarbit(player, EW2_HATCH, 1, true)
            } else sendMessage(player, "You're unable to open the locked hatch.")

            return@on true
        }

        on(Scenery.HATCH_18596, IntType.SCENERY, "climb-down") { player, _ ->
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) < 4 || getVarbit(
                    player,
                    EW2_HATCH
                ) != 1
            ) return@on true
            sendMessage(player, "You climb down the stairs.")

            EW2Session(player).start(Location(1955, 5155, 2))

            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) == 4) {
                setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 5)
            }
            return@on true
        }

        on(Scenery.STAIRS_18598, IntType.SCENERY, "climb-up") { player, _ ->

            teleport(player, Location(2720, 9892, 0))
            sendMessage(player, "You climb up the stairs.")
            return@on true
        }

        on(Scenery.STAIRWELL_18597, IntType.SCENERY, "climb-down") { player, _ ->
            teleport(player, toInstance(player, Location(1948, 5158, 0)))
            sendMessage(player, "You climb down the stairs.")
            return@on true
        }

        on(Scenery.STAIRS_18599, IntType.SCENERY, "climb-up") { player, _ ->
            sendMessage(player, "You climb up the stairs.")
            teleport(player, toInstance(player, Location(1948, 5157, 2)))
            return@on true
        }

        on(intArrayOf(Scenery.MIND_DOOR_18698, Scenery.MIND_DOOR_18700), IntType.SCENERY, "open") { player, node ->
            openDoor(player, node.asScenery())
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) == 7) {
                setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 8)
            }
            return@on true
        }

        on(intArrayOf(Scenery.DOOR_18702, Scenery.DOOR_18703), IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "The door is locked.")
            return@on true
        }

        on(
            intArrayOf(Scenery.STAIRS_18610, Scenery.STAIRS_18611),
            IntType.SCENERY,
            "climb-up",
            "climb-down"
        ) { player, _ ->

            val northTop = toInstance(player, Location(1959, 5159, 3))
            val northBottom = toInstance(player, Location(1957, 5159, 2))
            val southTop = toInstance(player, Location(1948, 5149, 3))
            val southBottom = toInstance(player, Location(1950, 5149, 2))

            val climb = Animation(Animations.HUMAN_REACHFORLADDER_828)
            val up = "You climb up the stairs."
            val down = "You climb down the stairs."

            when (player.location) {
                northBottom -> ClimbActionHandler.climb(player, climb, northTop, up)
                southBottom -> ClimbActionHandler.climb(player, climb, southTop, up)
                northTop -> ClimbActionHandler.climb(player, climb, northBottom, down)
                southTop -> ClimbActionHandler.climb(player, climb, southBottom, down)
            }

            return@on true
        }

        on(Scenery.SCHEMATIC_CRATE_18711, IntType.SCENERY, "take-from") { player, _ ->
            sendOptions(player, "There are two schematics here...", "Crane schematic", "Lever schematic")
            addDialogueAction(player) { _, buttonId ->
                when (buttonId) {
                    2 -> {
                        if (!inInventory(player, Items.CRANE_SCHEMATIC_9718)) {
                            addItemOrDrop(player, Items.CRANE_SCHEMATIC_9718)
                            sendItemDialogue(
                                player,
                                Items.CRANE_SCHEMATIC_9718,
                                "You take a copy of the schematic drawing."
                            )
                        } else sendDialogue(player, "You already have this schematic.")
                    }

                    3 -> {
                        if (!inInventory(player, Items.LEVER_SCHEMATIC_9719)) {
                            addItemOrDrop(player, Items.LEVER_SCHEMATIC_9719)
                            sendItemDialogue(
                                player,
                                Items.LEVER_SCHEMATIC_9719,
                                "You take a copy of the schematic drawing."
                            )
                        } else sendDialogue(player, "You already have this schematic.")
                    }
                }
            }
            return@on true
        }

        on(Scenery.LEVER_18620, IntType.SCENERY, "pull") { player, _ ->
            val currentPos = getVarbit(player, EW2_CART_LEVER)
            val cranePos = getVarbit(player, EW2_CRANE_POSN)
            val doorPos = getVarbit(player, EW2_TANK_DOOR)
            val tankState = getVarbit(player, EW2_TANK_RACK)
            val fanState = getVarbit(player, EW2_FAN_LEVER)

            val existingCart = findLocalNPCs(player, jigCartStates, 32).firstOrNull()

            if (existingCart == null) {
                sendMessage(player, "CART MISSING. RE-ENTER THE WORKSHOP TO RESET IT, OR REPORT THIS.")
                return@on true
            }

            if (currentPos == 0 && cranePos == 2) {
                sendMessage(player, "You cannot do that while the claw is down.")
                return@on true
            }

            if (currentPos == 2 && doorPos == 1) {
                sendMessage(player, "You cannot do that while the door is open.")
                return@on true
            }

            if (currentPos == 3 && fanState == 1) {
                sendMessage(player, "You cannot do that while the fan is on.")
                return@on true
            }

            if (existingCart.walkingQueue.isMoving) {
                return@on true
            }

            if (tankState == 3 || tankState == 4 || tankState == 6 || tankState == 7) {
                sendMessage(player, "You cannot do that while the cart is inside the tank.")
                return@on true
            }

            val path = when (currentPos) {
                0 -> arrayOf(Location(1954, 5147, 2), Location(1946, 5147, 2), Location(1946, 5155, 2))
                1 -> arrayOf(Location(1946, 5155, 2), Location(1946, 5162, 2), Location(1953, 5162, 2))
                2 -> arrayOf(Location(1953, 5162, 2), Location(1961, 5162, 2), Location(1961, 5155, 2))
                3 -> arrayOf(Location(1961, 5155, 2), Location(1961, 5147, 2), Location(1954, 5147, 2))

                else -> arrayOf()
            }.map { toInstance(player, it) }.toTypedArray()

            if (path.isNotEmpty()) {
                animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)

                val nextPos = (currentPos + 1) % 4
                setVarbit(player, EW2_CART_LEVER, nextPos, true)

                teleport(existingCart, path[2])
                playAudio(player, Sounds.EW2_CART_LOOP_3167)
            }

            return@on true
        }

        on(jigCartStates, IntType.NPC, "take-from") { player, node ->
            val cartPos = getVarbit(player, EW2_CART_LEVER)

            if (cartPos != 0) {
                sendMessage(player, "I can't reach that.")
                return@on true
            }

            if (jigCartStates.getOrNull(getVarbit(player, EW2_JIG_CART)) != node.id) return@on true
            when (node.id) {
                NPCs.ELEM2_CART_NPC_BAR_4914 -> {
                    addItemOrDrop(player, Items.ELEMENTAL_METAL_2893)
                    sendItemDialogue(player, Items.ELEMENTAL_METAL_2893, "You take the elemental metal.")
                    animate(player, Animations.HUMAN_LOCKEDCHEST_537)
                    setVarbit(player, EW2_JIG_CART, 0, true)
                }

                NPCs.ELEM2_CART_NPC_BAR_HOT_4915 -> sendMessage(player, "The bar is too hot to touch.")
                NPCs.ELEM2_CART_NPC_FLAT_HOT_BAR_4916 -> sendMessage(player, "The bar is too hot to touch.")
                NPCs.ELEM2_CART_NPC_FLAT_BAR_4917 -> sendMessage(
                    player,
                    "You should finish the process before taking the bar."
                )

                NPCs.ELEM2_CART_NPC_FLAT_BAR_DRY_4918 -> {
                    addItemOrDrop(player, Items.PRIMED_BAR_9727)
                    sendItemDialogue(player, Items.PRIMED_BAR_9727, "You take the primed bar.")
                    setVarbit(player, EW2_JIG_CART, 0, true)

                    if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 6) {
                        setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 7)
                    }
                }
            }
            syncCart(player)
            return@on true
        }

        onUseWith(
            IntType.NPC,
            intArrayOf(Items.ELEMENTAL_METAL_2893),
            NPCs.ELEM2_CART_NPC_EMPTY_4913
        ) { player, used, _ ->
            val cranePos = getVarbit(player, EW2_CRANE_POSN)
            val cartPos = getVarbit(player, EW2_CART_LEVER)

            if (cartPos != 0) {
                sendMessage(player, "I can't reach that.")
                return@onUseWith true
            }

            if (cranePos == 2) {
                sendMessage(player, "You cannot place that while the claw is down.")
                return@onUseWith true
            }

            if (getVarbit(player, EW2_JIG_CART) != 0 || !removeItem(player, used)) return@onUseWith true
            setVarbit(player, EW2_JIG_CART, 1, true)
            playAudio(player, Sounds.EW2_PLACE_BAR_3177)
            syncCart(player)

            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 5) {
                setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 6)
            }

            if (!getAttribute(player, GameAttributes.EW2_QUEST_JIGGED, false) && getQuestStage(
                    player,
                    Quests.ELEMENTAL_WORKSHOP_II.questName
                ) <= 6
            ) {
                setAttribute(player, GameAttributes.EW2_QUEST_JIGGED, true)
            }
            return@onUseWith true
        }

        on(Items.CRANE_SCHEMATIC_9718, IntType.ITEM, "read") { player, _ ->
            sendDialogue(
                player,
                "The schematic drawing details the construction and maintenance of a mechanical arm. One of the sections you notice is an explanation of how to make an elemental claw."
            )
            return@on true
        }

        on(Items.LEVER_SCHEMATIC_9719, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.ELEM2_MAINTENANCE_SCROLL_466)
            return@on true
        }

        onUseWith(
            IntType.SCENERY,
            Items.CRANE_CLAW_9720,
            Scenery.OLD_CRANE_18635,
            Scenery.OLD_CRANE_18636,
            Scenery.OLD_CRANE_18637,
            Scenery.OLD_CRANE_18638
        ) { player, used, _ ->

            if (getVarbit(player, EW2_CRANE_STATE) != 0) {
                sendMessage(player, "The crane is already repaired.")
                return@onUseWith true
            }

            if (removeItem(player, used)) {
                sendItemDialogue(player, used, "You replace the broken claw.")
                setVarbit(player, EW2_CRANE_STATE, 1, true)
                playAudio(player, Sounds.EW2_PLACE_PIPE_3179)

                val craneLoc = toInstance(player, Location(1952, 5143, 2))
                val currentObject = getScenery(craneLoc)
                if (currentObject != null) {
                    replaceScenery(currentObject, craneStates[4 + getVarbit(player, EW2_CRANE_POSN)], -1)
                }
            }
            return@onUseWith true
        }

        on(Scenery.AN_OLD_LEVER_18622, IntType.SCENERY, "pull") { player, _ ->
            val currentPos = getVarbit(player, EW2_CRANE_POSN)
            val nextPos = currentPos xor 1
            val craneMat = getVarbit(player, EW2_CRANE_STATE)
            val cartState = getVarbit(player, EW2_JIG_CART)
            val cartPos = getVarbit(player, EW2_CART_LEVER)

            if (currentPos == 3 && nextPos == 2) {
                if (craneMat == 1 && (cartState == 1 || cartState == 2) && cartPos == 0) {
                    setVarbit(player, EW2_CRANE_STATE, cartState + 1, true)
                    setVarbit(player, EW2_JIG_CART, 0, true)
                } else if ((craneMat == 2 || craneMat == 3) && cartState == 0 && cartPos == 0) {
                    setVarbit(player, EW2_JIG_CART, craneMat - 1, true)
                    setVarbit(player, EW2_CRANE_STATE, 1, true)
                }
            }

            if (currentPos == 1 && nextPos == 0) {
                if (craneMat == 2) {
                    setVarbit(player, EW2_CRANE_STATE, 3, true)
                    playAudio(player, Sounds.EW2_CRANE_LOWER_3169)
                }
            }
            setVarbit(player, EW2_CRANE_POSN, nextPos, true)
            lockInteractions(player, 5)
            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
            syncCrane(player)
            return@on true
        }

        on(Scenery.AN_OLD_LEVER_18621, IntType.SCENERY, "pull") { player, _ ->
            val currentPos = getVarbit(player, EW2_CRANE_POSN)

            if (currentPos == 0 || currentPos == 2) {
                sendMessage(player, "The arm cannot be rotated while the claw is down.")
                return@on true
            }

            val nextPos = currentPos xor 2

            setVarbit(player, EW2_CRANE_POSN, nextPos, true)
            lockInteractions(player, 5)
            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
            syncCrane(player)
            return@on true
        }

        on(Scenery.JUNCTION_BOX_18641, IntType.SCENERY, "open") { player, _ ->
            openInterface(player, Components.ELEM_MAGICPRESS_PIPES_262)
            return@on true
        }

        on(Scenery.AN_OLD_LEVER_18640, IntType.SCENERY, "pull") { player, _ ->

            if (JunctionBoxInterface.isSolutionCorrect(player)) {
                val cartState = getVarbit(player, EW2_JIG_CART)
                val cartPos = getVarbit(player, EW2_CART_LEVER)

                if (cartPos == 1) {
                    when (cartState) {
                        0 -> {
                            sendDialogue(
                                player,
                                "You pull the lever and the press responds. The hardy comes down, stopping inches from the jig, then returns to its original position."
                            )
                            playAudio(player, Sounds.EW2_PRESS_BAR_3180)
                            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
                        }

                        1 -> {
                            sendDialogue(
                                player,
                                "You pull the lever and the press responds. The hardy comes down, hitting the elemental bar. The bar is not hot enough to flatten."
                            )
                            playAudio(player, Sounds.EW2_PRESS_BAR_3180)
                            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
                        }

                        2 -> {
                            setVarbit(player, EW2_JIG_CART, 3, true)
                            sendDialogue(
                                player,
                                "You pull the lever and the press responds. The hardy comes down, hitting the elemental bar. The bar has been flattened."
                            )
                            playAudio(player, Sounds.EW2_PRESS_BAR_3180)
                            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
                            syncCart(player)

                            if (!getAttribute(
                                    player,
                                    GameAttributes.EW2_QUEST_FLATTENED,
                                    false
                                ) && getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 6
                            ) {
                                setAttribute(player, GameAttributes.EW2_QUEST_FLATTENED, true)
                            }
                        }

                        else -> {
                            sendDialogue(
                                player,
                                "You pull the lever and the press responds. The hardy comes down, hitting the elemental bar. The bar is already flattened."
                            )
                            playAudio(player, Sounds.EW2_PRESS_BAR_3180)
                            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
                        }
                    }
                } else {
                    sendDialogue(
                        player,
                        "You pull the lever and the press operates, but the jig cart is not underneath it."
                    )
                }
            } else {
                sendDialogue(
                    player,
                    "You pull the lever but nothing happens. Maybe the pipes are connected the wrong way round."
                )
                animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)
            }
            return@on true
        }

        on(Scenery.CRATE_18619, IntType.SCENERY, "search") { player, _ ->
            if (!inInventory(player, Items.PIPE_9723)) {
                addItemOrDrop(player, Items.PIPE_9723)
                sendMessage(player, "You find a pipe.")
            } else sendMessage(player, "It's empty.")
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.PIPE_9723, Scenery.PIPING_18650) { player, item, _ ->
            if (getVarbit(player, EW2_PIPE) == 0 && removeItem(player, item)) {
                animate(player, Animations.HUMAN_LOCKEDCHEST_537)
                sendItemDialogue(player, item, "You replace the section of broken pipe.")
                playAudio(player, Sounds.EW2_PLACE_PIPE_3433)
                setVarbit(player, EW2_PIPE, 1, true)
            }
            return@onUseWith true
        }

        on(Scenery.AN_OLD_LEVER_18648, IntType.SCENERY, "pull") { player, _ ->
            val doorOpen = getVarbit(player, EW2_TANK_DOOR)
            val tankState = getVarbit(player, EW2_TANK_RACK)
            val tankScen = getScenery(toInstance(player, Location(1951, 5164, 2)))

            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)

            if (tankScen != null) {
                sendDialogue(player, "You pull the lever but nothing happens. Maybe the tank needs to be empty first.")
                return@on true
            }

            if (tankState == 2 || tankState == 5 || tankState == 8) {
                sendDialogue(player, "You pull the lever but nothing happens. Maybe the rack needs retracting first.")
                return@on true
            }

            if (doorOpen == 0) {
                setVarbit(player, EW2_TANK_DOOR, 1, true)
            } else {
                setVarbit(player, EW2_TANK_DOOR, 0, true)
            }

            val nextTankState = when (tankState) {
                1 -> 0
                0 -> 1
                4 -> 3
                3 -> 4
                7 -> 6
                6 -> 7
                else -> tankState
            }

            setVarbit(player, EW2_TANK_RACK, nextTankState, true)
            syncTankDoor(player)
            return@on true
        }

        on(Scenery.CORKSCREW_LEVER_18649, IntType.SCENERY, "turn") { player, _ ->
            val cartPos = getVarbit(player, EW2_CART_LEVER)
            val doorStatus = getVarbit(player, EW2_TANK_DOOR)
            val cartState = getVarbit(player, EW2_JIG_CART)
            val tankState = getVarbit(player, EW2_TANK_RACK)

            if (cartPos != 2) {
                sendMessage(player, "The jig cart is not in position to be grabbed.")
                return@on true
            }

            if (doorStatus == 0) {
                sendMessage(player, "The tank door must be open to use the corkscrew.")
                return@on true
            }

            playAudio(player, Sounds.EW2_SCREW_TURN_3182)
            animate(player, Animations.HUMAN_ELEM2_CORKSCREW_4905)

            queueScript(player, 1, QueueStrength.SOFT) {
                when (tankState) {
                    1 -> setVarbit(player, EW2_TANK_RACK, 2, true)
                    2 -> {
                        if (cartState == 3) {
                            setVarbit(player, EW2_TANK_RACK, 4, true)
                        } else {
                            setVarbit(player, EW2_TANK_RACK, 1, true)
                        }
                    }

                    4 -> setVarbit(player, EW2_TANK_RACK, 5, true)
                    5 -> setVarbit(player, EW2_TANK_RACK, 1, true)
                    7 -> setVarbit(player, EW2_TANK_RACK, 8, true)
                    8 -> setVarbit(player, EW2_TANK_RACK, 1, true)
                }
                syncTankDoor(player)
                return@queueScript true
            }
            return@on true
        }

        on(Scenery.WATER_VALVE_18646, IntType.SCENERY, "turn") { player, _ ->
            handleValve(player, EW2_WEST_VALVE)
            return@on true
        }

        on(Scenery.WATER_VALVE_18647, IntType.SCENERY, "turn") { player, _ ->
            handleValve(player, EW2_EAST_VALVE)
            return@on true
        }

        on(intArrayOf(Scenery.CRATE_18507, Scenery.CRATES_18508), IntType.SCENERY, "search") { player, _ ->
            sendMessage(player, "You don't find anything interesting.")
            return@on true
        }

        on(Scenery.CRATE_18618, IntType.SCENERY, "search") { player, _ ->
            searchCogCrate(player, Items.SMALL_COG_9726, "small")
            return@on true
        }

        on(Scenery.CRATES_18617, IntType.SCENERY, "search") { player, _ ->
            searchCogCrate(player, Items.MEDIUM_COG_9725, "medium-sized")
            return@on true
        }

        on(Scenery.CRATE_18616, IntType.SCENERY, "search") { player, _ ->
            searchCogCrate(player, Items.LARGE_COG_9724, "big")
            return@on true
        }

        on(cogRange, IntType.SCENERY, "take") { player, node ->
            if (getVarbit(player, EW2_FAN_LEVER) != 0) return@on true
            face(player, player.location.transform(1, 0, 0))
            val pin = when (node.id) {
                in 18673..18675 -> EW2_COG_PIN1
                in 18667..18669 -> EW2_COG_PIN2
                in 18670..18672 -> EW2_COG_PIN3
                else -> return@on true
            }
            val value = getVarbit(player, pin)
            val expected = when (value) {
                1 -> smallCogs
                2 -> medCogs
                3 -> largeCogs
                else -> return@on true
            }
            if (expected[pin - EW2_COG_PIN1] != node.id) return@on true
            val item = when (value) {
                1 -> Items.SMALL_COG_9726
                2 -> Items.MEDIUM_COG_9725
                else -> Items.LARGE_COG_9724
            }
            setVarbit(player, pin, 0, true)
            addItemOrDrop(player, item)
            syncCogs(player)
            animate(player, 537)
            sendMessage(player, "You remove the cog from the shaft.")
            return@on true
        }

        onUseWith(
            IntType.SCENERY,
            intArrayOf(Items.SMALL_COG_9726, Items.MEDIUM_COG_9725, Items.LARGE_COG_9724),
            Scenery.PIN_18665
        ) { player, item, _ ->
            placeCog(player, item as Item, EW2_COG_PIN1)
            return@onUseWith true
        }

        onUseWith(
            IntType.SCENERY,
            intArrayOf(Items.SMALL_COG_9726, Items.MEDIUM_COG_9725, Items.LARGE_COG_9724),
            Scenery.PIN_18664
        ) { player, item, _ ->
            placeCog(player, item as Item, EW2_COG_PIN2)
            return@onUseWith true
        }

        onUseWith(
            IntType.SCENERY,
            intArrayOf(Items.SMALL_COG_9726, Items.MEDIUM_COG_9725, Items.LARGE_COG_9724),
            Scenery.PIN_18666
        ) { player, item, _ ->
            placeCog(player, item as Item, EW2_COG_PIN3)
            return@onUseWith true
        }

        on(Scenery.AN_OLD_LEVER_18663, IntType.SCENERY, "pull") { player, _ ->
            animate(player, Animations.HUMAN_ELEM2_LEVER_3WAY_RIGHT_4909)

            val allCogs = getVarbit(player, EW2_ALL_COGS)
            val lever = getVarbit(player, EW2_FAN_LEVER)
            val cartpos = getVarbit(player, EW2_CART_LEVER)
            val cartstate = getVarbit(player, EW2_JIG_CART)

            if (allCogs == 57) {
                if (lever == 0) {
                    playAudio(player, Sounds.EW2_MACHINE_RUMBLE_3175)
                    playAudio(player, Sounds.EW2_FANBLADE_3174)
                    setVarbit(player, EW2_FAN_LEVER, 1, true)
                    syncFan(player)
                    syncCogs(player)
                    sendDialogue(player, "The machine starts rumbling. The fan starts to blow.")

                    if (cartpos == 3 && cartstate == 4) {
                        setVarbit(player, EW2_JIG_CART, 5, true)
                        syncCart(player)
                        if (!getAttribute(player, GameAttributes.EW2_QUEST_WINDED, false) && getQuestStage(
                                player,
                                Quests.ELEMENTAL_WORKSHOP_II.questName
                            ) <= 6
                        ) {
                            setAttribute(player, GameAttributes.EW2_QUEST_WINDED, true)
                        }
                    }
                } else {
                    sendDialogue(player, "The machine grinds to a standstill.")
                    setVarbit(player, EW2_FAN_LEVER, 0, true)
                    syncFan(player)
                    syncCogs(player)
                }
            } else {
                sendDialogue(player, "The machine starts up, but the fan does not blow.")
                playAudio(player, Sounds.EW2_MACHINE_RUMBLE_3175)
            }
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.PRIMED_BAR_9727, Scenery.EXTRACTOR_GUN_18693) { player, used, _ ->
            if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) < 7) return@onUseWith true
            if (getVarbit(player, EW2_EXTRACTOR_GUN) == 0 && removeItem(player, used as Item)) {
                setVarbit(player, EW2_EXTRACTOR_GUN, 1, true)
                sendItemDialogue(player, Items.PRIMED_BAR_9727, "You place the primed bar under the device.")
                if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) <= 8) {
                    setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 9)
                }
            }
            return@onUseWith true
        }

        on(intArrayOf(Scenery.EXTRACTOR_GUN_18694), IntType.SCENERY, "take-from") { player, _ ->
            if (getVarbit(player, EW2_EXTRACTOR_GUN) != 1) return@on true
            addItemOrDrop(player, Items.PRIMED_BAR_9727)
            setVarbit(player, EW2_EXTRACTOR_GUN, 0, true)
            sendItemDialogue(player, Items.PRIMED_BAR_9727, "You take the primed bar.")
            return@on true
        }

        on(intArrayOf(Scenery.EXTRACTOR_GUN_18695), IntType.SCENERY, "take-from") { player, _ ->
            if (getVarbit(player, EW2_EXTRACTOR_GUN) != 2) return@on true
            addItemOrDrop(player, Items.ELEMENTAL_MIND_BAR_9728)
            setVarbit(player, EW2_EXTRACTOR_GUN, 0, true)
            sendItemDialogue(player, Items.ELEMENTAL_MIND_BAR_9728, "You take the elemental mind bar.")
            return@on true
        }

        on(Scenery.EXTRACTOR_HAT_18690, IntType.SCENERY, "operate") { player, _ ->

            if (getDynLevel(player, Skills.MAGIC) < 20) {
                sendMessage(player, "You must have a Magic level of 20 and above to use the device.")
                return@on true
            }

            if (getVarbit(player, EW2_EXTRACTOR_GUN) == 1) {
                EW2Cutscene(player, true).start()
            } else {
                EW2Cutscene(player, false).start()
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(
            IntType.SCENERY,
            intArrayOf(
                Scenery.OLD_CRANE_18635,
                Scenery.OLD_CRANE_18636,
                Scenery.OLD_CRANE_18637,
                Scenery.OLD_CRANE_18638
            ),
            "use"
        ) { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1954, 5148, 2))
        }

        setDest(IntType.NPC, intArrayOf(NPCs.ELEM2_CART_NPC_EMPTY_4913), "use") { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1954, 5148, 2))
        }

        setDest(
            IntType.NPC, intArrayOf(
                NPCs.ELEM2_CART_NPC_BAR_4914, NPCs.ELEM2_CART_NPC_BAR_HOT_4915,
                NPCs.ELEM2_CART_NPC_FLAT_HOT_BAR_4916, NPCs.ELEM2_CART_NPC_FLAT_BAR_4917,
                NPCs.ELEM2_CART_NPC_FLAT_BAR_DRY_4918
            ), "take-from"
        ) { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1954, 5148, 2))
        }

        setDest(IntType.SCENERY, intArrayOf(Scenery.PIPING_18650), "use") { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1953, 5167, 3))
        }

        setDest(
            IntType.SCENERY, intArrayOf(
                Scenery.PIN_18664, Scenery.PIN_18665,
                Scenery.COG_18673, Scenery.COG_18674, Scenery.COG_18675,
                Scenery.COG_18667, Scenery.COG_18668, Scenery.COG_18669
            ), "use", "take"
        ) { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1958, 5157, 2))
        }

        setDest(
            IntType.SCENERY, intArrayOf(
                Scenery.PIN_18666,
                Scenery.COG_18670, Scenery.COG_18671, Scenery.COG_18672,
            ), "use", "take"
        ) { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1958, 5156, 2))
        }

        setDest(
            IntType.SCENERY, intArrayOf(
                Scenery.EXTRACTOR_GUN_18693, Scenery.EXTRACTOR_GUN_18694,
                Scenery.EXTRACTOR_GUN_18695, Scenery.EXTRACTOR_GUN_18696
            ), "use", "take-from"
        ) { entity, _ ->
            return@setDest toInstance(entity as Player, Location(1961, 5148, 0))
        }
    }
}
