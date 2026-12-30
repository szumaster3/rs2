package content.region.kandarin.piscatoris.quest.in_pyre_need.plugin

import content.data.Quests

import content.data.GameAttributes
import content.global.activity.phoenix_lair.PhoenixSpawnCutscene
import content.global.activity.phoenix_lair.PhoenixActivity
import content.global.activity.phoenix_lair.PhoenixInstance
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import content.region.kandarin.piscatoris.quest.in_pyre_need.cutscene.FuneralPyreCutscene
import content.region.kandarin.piscatoris.quest.in_pyre_need.cutscene.LostCutscene
import content.region.kandarin.piscatoris.quest.in_pyre_need.cutscene.WoundedPhoenixCutscene
import content.region.kandarin.piscatoris.quest.in_pyre_need.dialogue.PhoenixEgglingDialogue
import core.api.*
import core.api.utils.PlayerCamera
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

class InPyreNeedPlugin : InteractionListener {

    private companion object {
        // The map stores this wrapper. The visible pyre depends on the player's quest state.
        const val PYRE_WRAPPER = 41911
    }

    override fun defineListeners() {
        /*
         * Handles entering the Phoenix Lair.
         */

        on(Scenery.CAVE_ENTRANCE_41900, IntType.SCENERY, "enter") { player, _ ->
            val familiar = player.familiarManager.familiar

            if (player.familiarManager.hasFamiliar() && familiar != null) {
                when (familiar.id) {
                    NPCs.LORE_PHOENIX_8575, NPCs.LORE_PHOENIX_COMBAT_8576 -> {
                        sendNPCDialogue(player, familiar.id, "${player.username}, this is my lair. You must dismiss my summoned form if you wish to enter; I will only duel you when I am at full strength.", Chathead.CHILD_NEUTRAL)
                        return@on true
                    }

                    NPCs.LORE_PHOENIX_EVIL_EGGLING_8577, NPCs.LORE_PHOENIX_EGGLING_8578 -> {
                        sendNPCDialogue(player, familiar.id, "Why am you bringing me here? I no want to see you fight my mummy! Put me in your bag if you want to go in.", Chathead.CHILD_NEUTRAL)
                        return@on true
                    }
                }
            }

            if (isQuestComplete(player, Quests.IN_PYRE_NEED.questName)) {
                if (PhoenixActivity.pending(player)) {
                    PhoenixInstance.enter(player)
                    return@on true
                }
                if (!PhoenixActivity.canStart(player)) return@on true
                if (amountInInventory(player, Items.PHOENIX_QUILL_14616) >= PhoenixActivity.SKIP_COST) {
                    sendOptions(player, "Enter the Phoenix Lair?", "Enter normally.", "Pay 10 quills to fight immediately.", "Cancel.")
                    addDialogueAction(player) { p, button ->
                        if (!PhoenixActivity.canStart(p)) return@addDialogueAction
                        when (button) {
                            2 -> PhoenixInstance.enter(p)
                            3 -> PhoenixInstance.enter(p, skip = true)
                        }
                    }
                    return@on true
                }
                PhoenixInstance.enter(player)
                return@on true
            }

            if (getQuestStage(player, Quests.IN_PYRE_NEED.questName) < 1) {
                sendNPCDialogue(player, NPCs.PHOENIX_GUTHIX_PRIEST_NONAME_8555, "Hey, wait! I have something to ask you before going down there.", Chathead.FRIENDLY)
                addDialogueAction(player) { p, _ ->
                    sendPlayerDialogue(p, "Maybe I should see what he has to say before entering this dark, scary, and unreasonably warm cave.", Chathead.THINKING)
                }
            } else {
                teleport(player, Location.create(3461, 5218, 0), TeleportManager.TeleportType.INSTANT)
            }
            return@on true
        }

        /*
         * Handles random cave teleportation logic.
         */

        val roostEntrance = Location.create(3535, 5186, 0)
        val caveHandler: (Player, Node) -> Boolean = cave@{ player, _ ->
            val caveLocations = arrayOf(
                Location.create(3466, 5213, 0),
                Location.create(3493, 5186, 0), // Sassafras
                Location.create(3543, 5218, 0),
                Location.create(3476, 5186, 0),
                Location.create(3516, 5224, 0) // Authentic
            )

            val instance = PhoenixInstance.get(player)
            fun crawlIntoCave(targetLocation: Location) {
                lock(player, 3)
                openInterface(player, Components.FADE_TO_BLACK_120)
                player.animate(Animation.create(Animations.MOTWL_PLAYER_CRAWL_INTO_CREVICE_11042), 1)
                queueScript(player, 3, QueueStrength.SOFT) {
                    if (PhoenixInstance.get(player) === instance) teleport(player, targetLocation)
                    if (targetLocation == InPyreNeed.CAVE_EXIT_LOCATION) clearLogoutListener(player, "phoenix-lair-exit")
                    resetAnimator(player)
                    openInterface(player, Components.FADE_FROM_BLACK_170)
                    return@queueScript stopExecuting(player)
                }
            }

            if (instance == null) registerLogoutListener(player, "phoenix-lair-exit") { p ->
                p.location = InPyreNeed.CAVE_EXIT_LOCATION
            }

            if (instance != null && (instance.inChamber() ||
                player.location.withinMaxnormDistance(instance.local(InPyreNeed.PHOENIX_CHAMBER), 8))) {
                sendOptions(player, "Are you sure you want to leave?", "Yes", "No")
                addDialogueAction(player) { p, button ->
                    if (button == 2) {
                        if (PhoenixActivity.hasEgg(p) && PhoenixInstance.get(p)?.inChamber() == true) {
                            LostCutscene(p).start()
                        } else crawlIntoCave(InPyreNeed.CAVE_EXIT_LOCATION)
                    } else closeDialogue(p)
                }
                return@cave true
            }

            val newLocation = when {
                !isQuestComplete(player, Quests.IN_PYRE_NEED.questName) && getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761) == 10 -> InPyreNeed.CAVE_EXIT_LOCATION
                InPyreNeed.TWIG_ID.indices.all { i ->
                    inInventory(player, InPyreNeed.TWIG_ID[i]) || inInventory(player, InPyreNeed.RIBBON_ID[i])
                } -> roostEntrance
                else -> caveLocations.random()
            }

            crawlIntoCave(instance?.local(newLocation) ?: newLocation)

            if (newLocation == roostEntrance) {
                player.musicPlayer?.let { music ->
                    if (!music.hasUnlocked(Music.THE_PHOENIX_596)) {
                        music.unlock(Music.THE_PHOENIX_596)
                    }
                }
            }

            return@cave true
        }
        on(Scenery.CAVE_ENTRANCE_41901, IntType.SCENERY, "enter", handler = caveHandler)
        on(Scenery.CAVE_ENTRANCE_41902, IntType.SCENERY, "look-at", handler = caveHandler)

        /*
         * Handles escaping from the Phoenix lair.
         */

        on(Scenery.CAVE_ENTRANCE_41902, IntType.SCENERY, "escape") { player, _ ->
            if (PhoenixActivity.hasEgg(player) && PhoenixInstance.get(player)?.inChamber() == true) {
                LostCutscene(player).start()
                return@on true
            }
            lock(player, 3)
            openInterface(player, Components.FADE_TO_BLACK_120)
            animate(player, Animations.MOTWL_PLAYER_CRAWL_INTO_CREVICE_11042)
            runTask(player, 3) {
                resetAnimator(player)
                openInterface(player, Components.FADE_FROM_BLACK_170)
                teleport(player, Location.create(2294, 3626, 0))
                clearLogoutListener(player, "phoenix-lair-exit")
                if (!isQuestComplete(player, Quests.IN_PYRE_NEED.questName)) {
                    player.dialogueInterpreter.open(NPCs.BRIAN_TWITCHER_8556)
                }
            }
            return@on true
        }

        /*
         * Handles harvesting twigs from trees.
         */

        on(InPyreNeed.itemMap.keys.toIntArray(), IntType.SCENERY, "harvest-twigs") { player, node ->
            val item = InPyreNeed.itemMap[node.id] ?: Items.MASTIC_TWIGS_14610
            val itemAnimation = if (inInventory(player, Items.MAGIC_SECATEURS_7409)) Animation(Animations.PHOENIX_PLAYER_FAIRY_SECATEURS_11089)
            else Animation(Animations.PHOENIX_PLAYER_SECATEURS_11088)

            if (!player.inventory.contains(item, 1)) {
                lock(player, 3)
                queueScript(player, 1, QueueStrength.SOFT) {
                    player.animate(itemAnimation)
                    addItemOrDrop(player, item, 1)
                    val twigs = getSceneryName(node.id).lowercase().replace("tree", "twigs")
                    sendMessage(player, "You harvest some $twigs.")
                    return@queueScript stopExecuting(player)
                }
            } else {
                sendMessage(player, "You already have ${node.name.lowercase()}.")
            }
            return@on true
        }

        /*
         * Handles weaving ribbons into a basket.
         */

        onUseWith(IntType.SCENERY, InPyreNeed.TWIG_ID, PYRE_WRAPPER, Scenery.PYRE_41908) { player, _, node ->
            if (node.asScenery().getChild(player).id != Scenery.PYRE_41908) return@onUseWith true
            sendMessage(player, "Use a knife on the twigs to make weaving ribbons first.")
            return@onUseWith true
        }

        onUseWith(IntType.SCENERY, InPyreNeed.RIBBON_ID, PYRE_WRAPPER, Scenery.PYRE_41908) { player, _, node ->
            if (node.asScenery().getChild(player).id != Scenery.PYRE_41908) return@onUseWith true
            val progress = getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761)

            if (!isQuestComplete(player, Quests.IN_PYRE_NEED.questName) && (progress < 5 || getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774) != 0)) {
                sendMessage(player, "Nothing interesting happens.")
                return@onUseWith true
            }

            if (isQuestComplete(player, Quests.IN_PYRE_NEED.questName) && (PhoenixInstance.get(player)?.inChamber() != true || !PhoenixActivity.canStart(player))) return@onUseWith true

            if (InPyreNeed.RIBBON_ID.any { !inInventory(player, it) }) {
                sendMessage(player, "You need all 5 types of wooden ribbons to weave the basket.")
                return@onUseWith true
            }

            val anim = if (inInventory(player, Items.MAGIC_SECATEURS_7409))
                Animations.PHOENIX_PLAYER_FAIRY_SECATEURS_11089
            else
                Animations.PHOENIX_PLAYER_SECATEURS_11088

            lock(player, 3)
            animate(player, anim)
            sendMessage(player, "You weave a large basket from the five wooden ribbons and add it to the pyre base.")

            InPyreNeed.RIBBON_ID.forEach {
                removeItem(player, Item(it, 1), Container.INVENTORY)
            }

            if (isQuestComplete(player, Quests.IN_PYRE_NEED.questName)) {
                PhoenixSpawnCutscene(player).start(true)
            } else {
                setVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774, 1, true)
                WoundedPhoenixCutscene(player).start(true)
            }
            return@onUseWith true
        }

        /*
         * Handles lighting the pyre.
         */

        onUseWith(IntType.SCENERY, Items.TINDERBOX_590, PYRE_WRAPPER, Scenery.PYRE_41909) { player, _, node ->
            if (isQuestComplete(player, Quests.IN_PYRE_NEED.questName)) {
                if (!PhoenixActivity.lightPyre(player)) sendMessage(player, "You are not ready to light the pyre yet.")
                return@onUseWith true
            }
            if (getStatLevel(player, Skills.FIREMAKING) < 55) {
                sendMessage(player, "You need at least 55 Firemaking to light the funeral pyre.")
                return@onUseWith true
            }

            val progress = getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761)
            if (node.asScenery().getChild(player).id != Scenery.PYRE_41909 ||
                progress < 5 ||
                getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774) != 1) {
                sendMessage(player, "You are not ready to light the pyre yet.")
                return@onUseWith true
            }

            lock(player, 3)
            animate(player, Animations.HUMAN_CREATEFIRE_733)
            FuneralPyreCutscene(player).start()
            return@onUseWith true
        }

        /*
         * Prevents players from lighting the wounded Phoenix.
         */

        onUseWith(IntType.NPC, Items.TINDERBOX_590, NPCs.PHOENIX_QUESTPHOENIX_8547) { player, _, _ ->
            sendNPCDialogue(player, NPCs.PHOENIX_QUESTPHOENIX_8547, "Light the pyre, not me!", Chathead.CHILD_NEUTRAL)
            return@onUseWith true
        }

        /*
         * Handles fletch twigs into ribbons.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, *InPyreNeed.TWIG_ID) { player, _, with ->
            if (getDynLevel(player, Skills.CRAFTING) < 52) {
                sendMessage(player, "You need at least level 52 Crafting to make these ribbons.")
                return@onUseWith true
            }

            if (hasAnItem(player, with.id).container == player.inventory) {
                lock(player, 3)
                animate(player, Animations.HUMAN_OGRE_FLETCHING_4433)
                queueScript(player, 1, QueueStrength.SOFT) {
                    val index = InPyreNeed.TWIG_ID.indexOf(with.id)
                    if (index != -1 && inventoryTransaction(player) { removeFromSlot(with.asItem()) }) {
                        if (!isQuestComplete(player, Quests.IN_PYRE_NEED.questName) &&
                            getVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761) in 1..4) {
                            setVarbit(player, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761, 5, true)
                        }
                        sendItemDialogue(
                            player, with.id, "You craft the ${with.name.lowercase()} into a weaving ribbon."
                        )
                        addItemOrDrop(player, InPyreNeed.RIBBON_ID[index])
                    }
                    return@queueScript stopExecuting(player)
                }
                return@onUseWith true
            }
            sendMessage(player, "You don't have the required twigs to fletch.")
            return@onUseWith false
        }

        /*
         * Handles interactions with large egg & hatching.
         */

        val eggHandler: (Player, Node) -> Boolean = egg@{ player, node ->
            if (!PhoenixActivity.ownsPet(player, node.asNpc())) return@egg true
            if (node.id == NPCs.PHOENIX_UNHATCHED_EGGLING_8552) {
                sendOptions(
                    player,
                    "What would you like to do?",
                    "Clap at the egg to make it hatch.",
                    "Kick the egg to make it hatch."
                )
                addDialogueAction(player) { _, button ->
                    if (button !in 2..3 || !node.asNpc().isActive) return@addDialogueAction
                    lock(player, 12)
                    queueScript(player, 1, QueueStrength.SOFT) { stage: Int ->
                        when (stage) {
                            0 -> {
                                animate(player, if (button == 2) Animations.PHOENIX_PLAYER_BASKET_11091 else Animations.HUMAN_UNARMEDKICK_423)
                                sendChat(player, "*Gasp!* It's...it's hatching!", 2)
                                return@queueScript delayScript(player, 3)
                            }

                            1 -> {
                                // Camera-independent zoom.
                                PlayerCamera(player).panTo(node.location.x, node.location.y - 4, 300, 100)
                                PlayerCamera(player).rotateTo(node.location.x, node.location.y - 2, 300, 100)
                                return@queueScript delayScript(player, 4)
                            }

                            2 -> {
                                if (node.asNpc().isActive) visualize(node.asNpc(), -1,1974)
                                return@queueScript delayScript(player, 3)
                            }

                            3 -> {
                                if (!PhoenixActivity.ownsPet(player, node.asNpc())) return@queueScript stopExecuting(player)
                                val phoenixEggling = PhoenixActivity.hatch(player)
                                // sendGraphics(0000, phoenixEggling.location)
                                sendChat(phoenixEggling, if (button == 2) "Cheeeep!" else "Bwaaark!", 2)
                                return@queueScript delayScript(player, 4)
                            }

                            4 -> {
                                resetCamera(player)
                                return@queueScript stopExecuting(player)
                            }

                            else -> return@queueScript stopExecuting(player)
                        }
                    }
                }
            } else {
                val cutePet = getAttribute(player, GameAttributes.PHOENIX_LAIR_EGGLING_CUTE, false)
                val meanPet = getAttribute(player, GameAttributes.PHOENIX_LAIR_EGGLING_MEAN, false)
                if (cutePet && meanPet) {
                    sendMessage(player, "You already catch this pet.")
                    if (findLocalNPC(player, node.id) != null) {
                        runTask(player, 1) { node.asNpc().clear() }
                    }
                    sendMessage(player, "The phoenix eggling disappears.")
                    return@egg true
                }
                openDialogue(player, PhoenixEgglingDialogue())
            }
            return@egg true
        }
        on(NPCs.PHOENIX_UNHATCHED_EGGLING_8552, IntType.NPC, "investigate", handler = eggHandler)
        on(NPCs.PHOENIX_EGGLING_CUTSCENE_8550, IntType.NPC, "interact", handler = eggHandler)
    }

}
