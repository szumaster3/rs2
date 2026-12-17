package core.game.system.command.sets

import content.data.GameAttributes
import content.data.RespawnPoint
import content.global.activity.jobs.JobManager
import content.global.plugins.item.EmptyOptionPlugin
import content.global.skill.construction.decoration.bookcase.BookcaseInterface
import content.minigame.morttonquest.ChestTier
import content.minigame.morttonquest.KeyLoop
import content.minigame.morttonquest.LogType
import content.minigame.morttonquest.ShadeChestRewards
import content.global.activity.phoenix.PhoenixSpawnCutscene
import content.global.skill.summoning.SummoningPouch
import content.region.kandarin.baxtorian.BarbarianTraining
import content.region.kandarin.piscatoris.quest.phoenix.custcene.FuneralPyreCutscene
import content.region.kandarin.piscatoris.quest.phoenix.custcene.WoundedPhoenixCutscene
import content.region.kandarin.witchaven.quest.seaslug.cutscene.KennithCutscene
import content.region.other.tutorial_island.plugin.TutorialStage
import core.api.*
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.ConfigFileDefinition
import core.game.node.Node
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.player.link.HintIconManager
import core.game.node.entity.player.link.SpellBookManager
import core.game.node.entity.player.link.warning.WarningType
import core.game.node.entity.player.link.diary.DiaryType
import core.game.system.command.Privilege
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.build.DynamicRegion
import core.game.world.repository.Repository
import core.plugin.Initializable
import core.tools.GREEN
import core.tools.Log
import core.tools.RED
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import shared.consts.Items

@Initializable
class DevelopmentCommandSet : CommandSet(Privilege.ADMIN) {

    override fun defineCommands() {
        define(
            name = "testchatbox",
            privilege = Privilege.ADMIN,
            usage = "::testchatbox [message]",
            description = "Tests a client-side chatbox message (CS2 102).",
        ) { player, args ->
            sendChatboxMessage(player, text(args, 1, "This is a client-side chatbox message."))
        }

        define(
            name = "testchatboxdelay",
            privilege = Privilege.ADMIN,
            usage = "::testchatboxdelay [ticks] [message]",
            description = "Tests a delayed chatbox message (CS2 102).",
        ) { player, args ->
            test(player) {
                val delay = intArg(args, 1, 5)
                require(delay >= 0) { "Delay must not be negative." }
                sendChatboxMessage(player, text(args, 2, "This message was delayed by $delay ticks."), delay)
            }
        }

        define(
            name = "testprivateinput",
            privilege = Privilege.ADMIN,
            usage = "::testprivateinput <lt>receiver<gt>",
            description = "Tests the private message input prompt (CS2 107).",
        ) { player, args ->
            val receiver = args.drop(1).joinToString(" ").trim()
            if (receiver.isEmpty()) return@define reject(player, "Usage: ::testprivateinput receiver")
            sendPrivateMessageInput(player, receiver)
        }

        define(
            name = "testnumeric",
            privilege = Privilege.ADMIN,
            usage = "::testnumeric",
            description = "Tests numeric input (CS2 108).",
        ) { player, _ ->
            sendInputDialogue(player, true, "Enter a number:") { value ->
                sendMessage(player, "Numeric input received: $value")
            }
        }

        define(
            name = "testamount",
            privilege = Privilege.ADMIN,
            usage = "::testamount",
            description = "Tests amount input and its server-side callback.",
        ) { player, _ ->
            sendAmountInput(player, "Enter an amount (e.g. 10K):") { amount ->
                sendMessage(player, "Amount received: $amount")
            }
        }

        define(
            name = "testnameinput",
            privilege = Privilege.ADMIN,
            usage = "::testnameinput",
            description = "Tests name input (CS2 109).",
        ) { player, _ ->
            sendNameInput(player, "Enter a player name:") { name ->
                sendMessage(player, "Name received: $name")
            }
        }

        define(
            name = "testtextinput",
            privilege = Privilege.ADMIN,
            usage = "::testtextinput",
            description = "Tests text input (CS2 110).",
        ) { player, _ ->
            sendTextInput(player, "Enter some text:") { value ->
                sendMessage(player, "Text received: $value")
            }
        }

        define(
            name = "testeditableinput",
            privilege = Privilege.ADMIN,
            usage = "::testeditableinput [initial text]",
            description = "Tests editable text input (CS2 2463).",
        ) { player, args ->
            sendEditableTextInput(player, "Edit this text:", text(args, 1, "Example note")) { value ->
                sendMessage(player, "Edited text received: $value")
            }
        }

        define(
            name = "testwarning",
            privilege = Privilege.ADMIN,
            usage = "::testwarning [message]",
            description = "Tests the warning dialogue (interface 798).",
        ) { player, args ->
            test(player) {
                sendWarningDialogue(player, text(args, 1, "You are about to enter a dangerous area."))
            }
        }

        define(
            name = "testplainoverlay",
            privilege = Privilege.ADMIN,
            usage = "::testplainoverlay [message]",
            description = "Tests the text-only overlay dialogue (interface 896).",
        ) { player, args ->
            test(player) {
                sendPlainOverlayDialogue(player, text(args, 1, "This is a plain overlay dialogue. ".repeat(12).trim()))
            }
        }

        define(
            name = "testitemoverlay",
            privilege = Privilege.ADMIN,
            usage = "::testitemoverlay [itemId] [width] [height] [message]",
            description = "Tests the item overlay dialogue (interface 896).",
        ) { player, args ->
            test(player) {
                val item = intArg(args, 1, 1277)
                val width = intArg(args, 2, 70)
                val height = intArg(args, 3, 70)
                require(item >= 0) { "Invalid item ID: $item." }
                sendItemOverlayDialogue(player, item, text(args, 4, "Item overlay test: $item."), width, height)
            }
        }

        define(
            name = "testspriteoverlay",
            privilege = Privilege.ADMIN,
            usage = "::testspriteoverlay [spriteId] [width] [height] [message]",
            description = "Tests the sprite overlay dialogue (interface 896).",
        ) { player, args ->
            test(player) {
                val sprite = intArg(args, 1, 1204)
                val width = intArg(args, 2, 70)
                val height = intArg(args, 3, 70)
                require(sprite >= 0) { "Invalid sprite ID: $sprite." }
                sendSpriteOverlayDialogue(player, sprite, text(args, 4, "Sprite overlay test: $sprite."), width, height)
            }
        }

        define(
            name = "testdoublemodel",
            privilege = Privilege.ADMIN,
            usage = "::testdoublemodel [firstModel] [secondModel]",
            description = "Tests the double model overlay (interface 760).",
        ) { player, args ->
            test(player) {
                val first = intArg(args, 1, 46958)
                val second = intArg(args, 2, 46959)
                sendDoubleModelOverlay(player, first, second)
            }
        }

        define(
            name = "testtutorialinstruction",
            privilege = Privilege.ADMIN,
            usage = "::testtutorialinstruction [message]",
            description = "Tests the side instruction panel (interface 893).",
        ) { player, args ->
            test(player) {
                sendTutorialInstruction(player, "Instructions", text(args, 1, "Follow the instructions to continue."), "Click here", "Test footer")
            }
        }

        define(
            name = "testhintinstruction",
            privilege = Privilege.ADMIN,
            usage = "::testhintinstruction [message]",
            description = "Tests the hint-arrow instruction panel (interface 893).",
        ) { player, args ->
            test(player) {
                sendHintArrowInstruction(player, text(args, 1, "Follow the hint-arrow on your minimap."))
            }
        }

        define(
            name = "testinstruction",
            privilege = Privilege.ADMIN,
            usage = "::testinstruction [message]",
            description = "Tests the instruction dialogue (interface 894).",
        ) { player, args ->
            test(player) {
                sendInstructionDialogue(player, "Instructions", text(args, 1, "Follow the instructions to continue."), "Click here", "Test footer")
            }
        }

        define(
            name = "testanimatedmodel",
            privilege = Privilege.ADMIN,
            usage = "::testanimatedmodel [modelId] [animationId] [message]",
            description = "Tests the animated model overlay (interface 898).",
        ) { player, args ->
            test(player) {
                val model = intArg(args, 1, 5201)
                val animation = intArg(args, 2, 1317)
                sendAnimatedModelOverlay(player, text(args, 3, "Please follow the instructions below."), model, animation)
            }
        }

        define(
            name = "testtutorialcutscene",
            privilege = Privilege.ADMIN,
            usage = "::testtutorialcutscene <lt>stage<gt>",
            description = "Tests a predefined tutorial cutscene (interface 899).",
        ) { player, args ->
            if (args.size < 2) return@define reject(player, "Usage: ::testtutorialcutscene stage")
            test(player) {
                val stage = intArg(args, 1, 0)
                sendTutorialCutscene(player, stage)
            }
        }

        /*
         * Command for changing a player's rights.
         */

        define(
            name = "setrights",
            privilege = Privilege.ADMIN,
            usage = "::setrights <lt>USERNAME<gt> <lt>RIGHTS<gt>",
            description = "Sets the rights of a player. 1 = admin, 2 = moderator, 3 = player.",
        ) { player, args ->
            if (args.size < 3) {
                reject(player, "Usage: ::setrights <username> <1-3>")
                return@define
            }

            val username = args[1].lowercase().replace(" ", "_")

            val rights = when (args[2].toIntOrNull()) {
                1 -> Rights.ADMINISTRATOR
                2 -> Rights.PLAYER_MODERATOR
                3 -> Rights.REGULAR_PLAYER
                else -> {
                    reject(player, "Invalid rights: ${args[2]}. Use 1 (admin), 2 (moderator) or 3 (player).")
                    return@define
                }
            }

            val target = Repository.getPlayerByName(username)

            val storage = GameWorld.accountStorage
            val info = try {
                if (storage.checkUsernameTaken(username)) storage.getAccountInfo(username) else null
            } catch (e: Exception) {
                log(javaClass, Log.ERR, "Failed to load account $username: ${e.message}")
                reject(player, "Could not load account: $username")
                return@define
            }
            if (info == null || info.username.isBlank()) {
                reject(player, "Invalid username: $username")
                return@define
            }

            val previousRights = info.rights
            info.rights = rights.toInteger()
            try {
                storage.update(info)
            } catch (e: Exception) {
                info.rights = previousRights
                log(javaClass, Log.ERR, "Failed to update rights for $username: ${e.message}")
                reject(player, "Could not save rights for $username.")
                return@define
            }

            if (target != null) {
                target.details.accountInfo.setPersistedRights(rights.toInteger())
                notify(target, "Your rights have been set to ${rights.name.lowercase()}. Log out and back in to refresh your client rank.")
            }
            if (target !== player) notify(player, "Updated rights for $username to ${rights.name.lowercase()}.")
        }

        /*
         * Command for changing the prayer book.
         */

        define(
            "prayerbook",
            privilege = Privilege.ADMIN,
            usage = "::prayerbook",
            description = "Switches between standard prayers and Ancient Curses."
        ) { player, _ ->
            val curses = !player.prayer.curses.isSelected
            player.prayer.curses.select(curses)
            notify(player, if (curses) "Ancient Curses selected." else "Standard prayers selected.")
        }

        /*
         * Command for adding all bookcase books to the bank.
         */

        define(
            name = "addbooks",
            privilege = Privilege.ADMIN,
            usage = "::addbooks",
            description = "Adds all bookcase books to the bank."
        ) { player, _ ->
            val books = BookcaseInterface.catalogueItemIds()
            val added = books.count { addItem(player, it, 1, Container.BANK) }
            player.debug("Added $added of ${books.size} books to your bank.")
        }

        /*
         * Command for adding Mort'ton materials, remains, oils, logs, and keys to the bank.
         */

        define("shadekit", privilege = Privilege.ADMIN, description = "Adds Mort'ton materials and keys to the bank.") { player, _ ->
            val items = mutableSetOf(Items.TINDERBOX_590, Items.HAMMER_2347, Items.FLAMTAER_HAMMER_3678, Items.TIMBER_BEAM_8837, Items.LIMESTONE_BRICK_3420, Items.SWAMP_PASTE_1941, Items.PLANK_960, Items.LOAR_REMAINS_3396, Items.PHRIN_REMAINS_3398, Items.RIYL_REMAINS_3400, Items.ASYN_REMAINS_3402, Items.FIYR_REMAINS_3404)
            items.addAll(Items.BRONZE_KEY_RED_3450..Items.SILVER_KEY_PURPLE_3469)
            for (liquid in listOf(content.data.consumables.Consumables.SERUM_207, content.data.consumables.Consumables.SERUM_208,
                content.data.consumables.Consumables.OLIVE_OIL, content.data.consumables.Consumables.SACRED_OIL)) {
                items.addAll(liquid.consumable.ids.toList())
            }
            for (log in LogType.values()) {
                items.add(log.logId)
                items.add(log.pyreLogId)
            }
            items.forEach { addItem(player, it, 1000, Container.BANK) }
            notify(player, "Added Mort'ton items to the bank.")
            openBankAccount(player)
        }

        /*
         * Command for adding emptyable items to the bank.
         */

        define("emptyoption", privilege = Privilege.ADMIN, description = "Adds emptyable items to the bank.") { player, _ ->
            EmptyOptionPlugin.EmptyItem.emptyItemList.distinct().forEach { addItem(player, it, 10, Container.BANK) }
            openBankAccount(player)
        }

        /*
         * Command for rolling shade chest rewards and displaying the generated loot.
         */

        define("shaderoll", privilege = Privilege.ADMIN, usage = "::shaderoll <key_tier> <amount>", description = "Rolls shade chest rewards.") { player, args ->
            val name = args.getOrNull(1)?.split('_') ?: emptyList()
            val tier = ChestTier.values().firstOrNull { it.name.equals(name.getOrNull(0), true) }
            val color = KeyLoop.values().firstOrNull { it.name.equals(name.getOrNull(1), true) }
            val amount = args.getOrNull(2)?.toIntOrNull()
            if (tier == null || color == null || amount == null || amount !in 1..10000) {
                notify(player, "Usage: ::shaderoll bronze_red 100 (1-10000 rolls).")
                return@define
            }
            val container = player.dropLog
            container.clear()
            repeat(amount) {
                ShadeChestRewards.generateLoot(tier, color, player).forEach { container.add(it, false) }
            }
            container.open(player)
        }

        /*
         * Command for allowing to load a dynamic region and move to it.
         */

        define(
            name = "loadregion",
            privilege = Privilege.ADMIN,
            usage = "::loadregion <id>",
            description = "Load a dynamic region."
        ) { player, args ->

            if (args.size < 2) {
                notify(player, "Usage: ::loadregion <region_id>")
                return@define
            }

            val regionId = args[1].toIntOrNull()
            if (regionId == null) {
                notify(player, "Invalid region id.")
                return@define
            }

            val dyn = DynamicRegion.create(regionId)
            dyn.add(player)
            registerLogoutListener(player, "before-teleport") {
                player.location = Location.create(3222,3218,0)
            }
            teleport(player, dyn.baseLocation)

            notify(player, "Dynamic region $regionId loaded.")
        }

        /*
         * Command for spawning items for summoning pouches creation.
         */

        define(
            name = "additempouch",
            privilege = Privilege.ADMIN,
            usage = "::additempouch <lt>slot id<gt>",
            description = "Adds all items needed to create summoning pouches for interface slot id."
        ) { player, args ->
            if (args.size < 2) {
                notify(player, "Usage: ::additempouch slotId")
                return@define
            }

            val pouchId = args[1].toIntOrNull()
            if (pouchId == null) {
                player.debug("Pouch id must be a valid number.")
                return@define
            }

            val pouch = SummoningPouch.values().find { it.slot == pouchId }
            if (pouch == null) {
                notify(player, "No pouch for id=$pouchId.")
                return@define
            }
            player.debug("----Pouch=[${pouch.pouchId}] for NPC=[${pouch.npcId}](Slot=${pouch.slot})-----")
            pouch.items.forEach { item ->
                player.inventory.add(item)
                player.debug("-> [${item.id}][${item.name}]:[${item.amount}]")
            }
        }

        define(name = "unlock", privilege = Privilege.ADMIN, usage = "::unlock", description = "") { p, _ ->
            p.unlock()
        }

        /*
         * Command for resetting warnings.
         */

        define(
            name = "resetwarnings",
            privilege = Privilege.ADMIN,
            usage = "::resetwarnings",
            description = "Resets all warnings"
        ) { player, _ ->
            val resetList = mutableListOf<WarningType>()

            WarningType.values.forEach { warning ->
                val currentValue = getVarbit(player, warning.varbit)
                if (currentValue != 0) {
                    setVarbit(player, warning.varbit, 0)
                    resetList.add(warning)
                }
            }

            if (resetList.isEmpty()) {
                player.debug("You don't have any.")
            } else {
                player.debug("Reset ${resetList.size} warnings:")
                resetList.forEach { w ->
                    player.debug(" - ${w.name}")
                }
            }
        }

        /*
         * Command to enable barehand fishing.
         */

        define(name = "barehand", Privilege.ADMIN) { p, _ ->
            val newState = !getAttribute(p, GameAttributes.BARBARIAN_BAREHAND_FISHING, false)
            setAttribute(p, GameAttributes.BARBARIAN_BAREHAND_FISHING, newState)
            p.savedData.activityData.barbarianBarehandFishing = newState
            p.debug("Barehand fishing ${if (newState) "$GREEN enabled" else "$RED disabled"}</col>.")
        }

        /*
         * Command to complete tutorial.
         */

        define(name = "exit", Privilege.ADMIN) { p, _ ->
            TutorialStage.completeTutorial(p)
        }

        /*
         * Command to send model on the interface.
         */

        define(
            name = "model",
            privilege = Privilege.ADMIN,
            usage = "::model <lt>interfaceId<gt> <lt>componentId<gt> <lt>modelId<gt> <lt>zoom<gt>",
            description = "Send a model on the interface component."
        ) { player, args ->
            if (args.size < 4) {
                return@define reject(player, "Usage: ::model interfaceId componentId modelId (optional zoom)")
            }

            val interfaceId = args[1].toIntOrNull()
            val componentId = args[2].toIntOrNull()
            val modelId = args[3].toIntOrNull()
            val zoom = args.getOrNull(4)?.toIntOrNull() ?: 800

            if (interfaceId == null || componentId == null || modelId == null) {
                return@define reject(player, "All arguments must be valid integers.")
            }

            player.packetDispatch.sendModelOnInterface(modelId, interfaceId, componentId, zoom)
            player.debug("model=[$modelId], iface=[$interfaceId], comp=[$componentId], zoom=[$zoom].")
        }

        /*
         * Command to send animation on the interface.
         */

        define(
            name = "com",
            privilege = Privilege.ADMIN,
            usage = "::com <lt>interfaceId<gt> <lt>animationId<gt> <lt>componentId<gt> <lt>loop (optional)<gt>",
            description = "Send an animation on the interface component. Use optional 'loop' to repeat.",
        ) { player, args ->
            if (args.size < 4) {
                return@define reject(player, "Usage: ::com interfaceId animationId componentId (loop optional)")
            }

            val interfaceId = args[1].toIntOrNull()
            val animationIdStart = args[2].toIntOrNull()
            val componentId = args[3].toIntOrNull()
            val loop = args.getOrNull(4)?.toBooleanStrictOrNull() ?: false

            if (interfaceId == null || animationIdStart == null || componentId == null) {
                return@define reject(player, "All arguments must be valid integers.")
            }

            var animationId = animationIdStart

            val pulse = object : Pulse(3) {
                override fun pulse(): Boolean {
                    player.packetDispatch.sendAnimationInterface(animationId, interfaceId, componentId)
                    player.debug("Played animation [$animationId] on interface [$interfaceId] component [$componentId].")

                    if (loop) {
                        animationId++
                        return false
                    }

                    return true
                }
            }

            (player.attributes.remove("com_pulse") as? Pulse)?.stop()

            if (loop) {
                player.attributes["com_pulse"] = pulse
            }

            submitWorldPulse(pulse)
        }

        define(
            name = "stopcom",
            privilege = Privilege.ADMIN,
            usage = "::stopcom",
            description = "Stops the looped interface animation started with ::com.",
        ) { player, _ ->
            val pulse = player.attributes.remove("com_pulse") as? Pulse
            if (pulse != null) {
                pulse.stop()
                player.debug("Animation loop stopped.")
            } else {
                player.debug( "No animation loop was running.")
            }
        }

        /*
         * Command to spawn all Ancient Pages into the inventory.
         */

        define(
            name = "addancientpages",
            privilege = Privilege.ADMIN,
            usage = "::addancientpages",
            description = "Add all ancient pages into the inventory.",
        ) { player, _ ->
            for (pages in (Items.ANCIENT_PAGE_11341..Items.ANCIENT_PAGE_11366).toIntArray())
            addItem(player, pages)
            addItem(player, Items.MY_NOTES_11339)
            player.debug("Ancient pages added to the inventory.")
            return@define
        }

        /*
         * Command to toggle all display cases in Varrock Museum.
         */

        define(
            name = "displaycase",
            privilege = Privilege.ADMIN,
            usage = "::displaycase",
            description = "Toggle all display cases at Varrock Museum.",
        ) { player, _ ->
            val displayCaseVarbit =
                intArrayOf(5091, 3661, 3660, 3657, 3655, 3652, 3651, 3650, 3649, 3648, 3647, 3646, 3645, 3644, 3643)
            for (varbit in displayCaseVarbit) {
                setVarbit(player, varbit, 1)
            }
            player.debug("Toggled display cases on.")
            return@define
        }

        /*
         * Command to register a hint icon on a node or at a location.
         */

        define(
            name = "hinticon",
            privilege = Privilege.ADMIN,
            usage = "::hinticon <lt>npcId<gt> or <lt>x<gt> <lt>y<gt> <lt>height<gt>",
            description = "Register a hint icon on a node or at a location."
        ) { player, args ->
            when (args.size - 1) {
                1 -> { // node
                    val nodeId = args[1].toIntOrNull() ?: reject(player, "Please provide a valid npc ID")
                    val node = Repository.findNPC(nodeId as Int) ?: reject(player, "Node not found for ID $nodeId")
                    setAttribute(player, "tutorial:hinticon", HintIconManager.registerHintIcon(player, node as Node))
                    player.debug("Registered hint icon on node $nodeId")
                }
                3 -> { // location
                    val x = args[1].toIntOrNull() ?: reject(player, "Invalid x coord")
                    val y = args[2].toIntOrNull() ?: reject(player, "Invalid y coord")
                    val height = args[3].toIntOrNull() ?: reject(player, "Invalid height")
                    val location = Location.create(x as Int, y  as Int, height as Int)
                    setAttribute(player, "tutorial:hinticon", HintIconManager.registerHintIcon(player, location, 1, -1, player.hintIconManager.freeSlot(), height, 3))
                    player.debug("Registered hint icon at location $x,$y,$height")
                }
                else -> reject(player, "Invalid usage. Use ::hinticon <npcId> or ::hinticon <x> <y> <height>")
            }
        }

        /*
         * Command to remove all active hint icons for a player.
         */

        define(
            name = "hintclear",
            privilege = Privilege.ADMIN,
            usage = "::hintclear",
            description = "Removes all active hint icons."
        ) { player, _ ->
            player.hintIconManager.clear()
            player.debug("All hint icons have been removed.")
        }

        /*
         * Command for setting tutorial stages.
         */

        define(
            name = "settutorialstage",
            privilege = Privilege.ADMIN,
            usage = "::settutorialstage <lt>stage<gt>",
            description = "Set tutorial stage."
        ) { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::tutorialstage stage")
            }

            val stage = args[1].toIntOrNull() ?: reject(player, "Please use a valid integer.")
            setAttribute(player, GameAttributes.TUTORIAL_STAGE, stage)
            player.debug("Stage set to [${getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)}]")
        }

        /*
         * Command for check tutorial stage.
         */

        define(
            name = "tutorialstage",
            privilege = Privilege.ADMIN,
            usage = "::tutorialstage",
            description = "Check which tutorial stage you on."
        ) { player, _ ->
            getAttribute(player, GameAttributes.TUTORIAL_STAGE, -1)
            player.debug("Tutorial stage=${getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)}")
        }

        /*
         * Command for buying a house at Rimmington (+10M cash).
         */

        define(
            name = "buyhouse",
            privilege = Privilege.ADMIN,
            usage = "::buyhouse",
            description = "Allows you to buy house.",
        ) { player, _ ->
            player.houseManager.createNewHouseAt(content.global.skill.construction.HouseLocation.RIMMINGTON)
            player.debug(RED + "The house has been bought.")
            addItem(player, Items.COINS_995, 10000000)
        }

        /*
         * Command to execute CS2 scripts dynamically.
         */

        define(
            name = "cs2",
            privilege = Privilege.ADMIN,
            usage = "::cs2 id args",
            description = "Allows you to call arbitrary cs2 scripts during runtime",
        ) { player, args ->
            var scriptArgs = ArrayList<Any>()
            if (args.size == 2) {
                runcs2(player, args[1].toIntOrNull() ?: return@define)
                return@define
            } else if (args.size > 2) {
                for (i in 2 until args.size) {
                    scriptArgs.add(args[i].toIntOrNull() ?: args[i])
                }
                runcs2(
                    player,
                    args[1].toIntOrNull() ?: return@define,
                    *(scriptArgs.toTypedArray().also { player.debug(it.contentToString()) }),
                )
            }
        }

        /*
         * Command for clearing all achievement diaries.
         */

        define(
            name = "cleardiary",
            privilege = Privilege.ADMIN,
            usage = "::cleardiary",
            description = "Clear all the achievements.",
        ) { player, _ ->
            for (type in DiaryType.values()) {
                val diary = player.achievementDiaryManager.getDiary(type)
                if (diary != null) {
                    for (level in 0 until diary.levelStarted.size) {
                        for (task in 0 until diary.taskCompleted[level].size) {
                            diary.resetTask(player, level, task)
                        }
                    }
                }
            }
            player.debug("All achievement diaries cleared successfully.")
        }

        /*
         * Command to clear the player's current job assignment.
         */

        define(
            name = "clearjob",
            privilege = Privilege.ADMIN,
            usage = "::clearjob",
            description = "Clear the actually job.",
        ) { player, _ ->
            val playerJobManager = JobManager.getInstance(player)
            playerJobManager.job = null
            playerJobManager.jobAmount = -1
            playerJobManager.jobOriginalAmount = -1

            player.debug("Job cleared successfully.")
        }

        /*
         * Command for printing the player's current Region ID.
         */

        define(
            name = "region",
            privilege = Privilege.ADMIN,
            usage = "::region",
            description = "Prints your current Region ID.",
        ) { player, _ ->
            notify(player, "Region ID: ${player.viewport.region!!.regionId}")
        }

        /*
         * Command for swapping the spellbook.
         */

        define(
            name = "spellbook",
            privilege = Privilege.ADMIN,
            usage = "::spellbook <lt>book ID<gt> (0 = MODERN, 1 = ANCIENTS, 2 = LUNARS)",
            description = "Swaps your spellbook to the given book ID.",
        ) { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::spellbook [int]. 0 = MODERN, 1 = ANCIENTS, 2 = LUNARS")
            }
            val spellBook = SpellBookManager.SpellBook.values()[args[1].toInt()]
            player.spellBookManager.setSpellBook(spellBook)
            player.spellBookManager.update(player)
        }

        /*
         * Command that instantly kills the player by dealing damage equal to their current life points.
         */

        define(
            name = "killme",
            privilege = Privilege.ADMIN,
            usage = "::killme",
            description = "Does exactly what it says on the tin.",
        ) { player, _ ->
            player.impactHandler.manualHit(player, player.skills.lifepoints, HitsplatType.NORMAL)
        }

        /*
         * Command for rolling the drop table of a specified NPC a given number of times.
         */

        define(
            name = "rolldrops",
            privilege = Privilege.ADMIN,
            usage = "::rolldrops <lt>NPC ID<gt> <lt>AMOUNT<gt>",
            description = "Rolls the given NPC drop table AMOUNT times.",
        ) { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::rolldrops npcid amount")
            }

            val container = player.dropLog
            val npcId = args[1].toInt()
            val amount = args[2].toInt()

            container.clear()
            val drops =
                NPCDefinition
                    .forId(npcId)
                    .dropTables.table
                    .roll(player, amount)
            for (drop in drops) container.add(drop, false)
            container.open(player)
        }

        /*
         * Command for listing all varbits assigned to a given varp ID.
         */

        define(
            name = "varbits",
            privilege = Privilege.ADMIN,
            usage = "::varbits <lt>Varp ID<gt>",
            description = "Lists all the varbits assigned to the given varp.",
        ) { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::varbits varpIndex")
            }

            val varp = args[1].toIntOrNull() ?: reject(player, "Please use a valid int for the varpIndex.")
            GlobalScope.launch {
                player.debug("========== Found Varbits for Varp $varp ==========")
                for (id in 0 until 10000) {
                    val def = ConfigFileDefinition.forId(id)
                    if (def.varpId == varp) {
                        player.debug( "${def.id} -> [offset: ${def.startBit}, upperBound: ${def.endBit}]")
                    }
                }
                player.debug("=========================================")
            }
        }

        /*
         * Historical diagnostic: revision 578 has no verified arbitrary interface reset packet.
         */

        define(name = "testpacket", Privilege.ADMIN, usage = "::testpacket <interfaceId>") { player, args ->
            val interfaceId = args.getOrNull(1)?.toIntOrNull() ?: return@define reject(player, "Please provide a valid interface ID.")
            if (!player.interfaceManager.resetInterfaceAnimations(interfaceId)) {
                return@define reject(player, "Interface $interfaceId is not open or cannot be reopened safely.")
            }
            notify(player, "Queued an animation reset for interface $interfaceId.")
        }

        /*
         * Command for searching NPCs by name, including child NPCs.
         */

        define(
            name = "npcsearch",
            privilege = Privilege.ADMIN,
            usage = "npcsearch name",
            description = "Searches for NPCs that match the name either in main or children.",
        ) { player, strings ->
            val name = strings.slice(1 until strings.size).joinToString(" ").lowercase()
            for (id in 0 until 9000) {
                val def = NPCDefinition.forId(id)
                if (def.name.isNotBlank() &&
                    (
                        def.name
                            .lowercase()
                            .contains(name) ||
                            name.contains(def.name.lowercase())
                    )
                ) {
                    notify(player, "$id - ${def.name}")
                } else {
                    for ((childId, index) in def.childNPCIds?.withIndex() ?: continue) {
                        val childDef = NPCDefinition.forId(childId)
                        if (childDef.name.lowercase().contains(name) || name.contains(childDef.name.lowercase())) {
                            notify(player, "$childId child($id) index $index - ${childDef.name}")
                        }
                    }
                }
            }
        }

        /*
         * Command for searching items by name.
         */

        define(
            name = "itemsearch",
            privilege = Privilege.ADMIN,
            usage = "::itemsearch",
            description = "Search for items by name",
        ) { player, args ->
            val itemName = args.copyOfRange(1, args.size).joinToString(" ").lowercase()
            for (i in 0 until 15000) {
                val name = getItemName(i).lowercase()
                if (name.contains(itemName) || itemName.contains(name)) {
                    notify(player, "$i: $name")
                }
            }
        }

        /*
         * Command for toggling the visualization of chunk borders.
         */

        define(
            name = "drawchunks",
            privilege = Privilege.ADMIN,
            usage = "::drawchunks",
            description = "Draws the border of the chunk you're standing in",
        ) { player, _ ->
            setAttribute(player, "chunkdraw", !getAttribute(player, "chunkdraw", false))
        }

        /*
         * Command for toggling the visualization of clipping flags in the current region.
         */

        define(
            name = "drawclipping",
            privilege = Privilege.ADMIN,
            usage = "::drawclipping",
            description = "Draws the clipping flags of the region you're standing in",
        ) { player, _ ->
            setAttribute(player, "clippingdraw", !getAttribute(player, "clippingdraw", false))
        }

        /*
         * Command for toggling the visualization of region borders.
         */

        define(
            name = "drawregions",
            privilege = Privilege.ADMIN,
            usage = "::drawregions",
            description = "Draws the border of the region you're standing in",
        ) { player, _ ->
            setAttribute(player, "regiondraw", !getAttribute(player, "regiondraw", false))
        }

        /*
         * Command for visualizing the player's movement path.
         */

        define(
            name = "drawroute",
            privilege = Privilege.ADMIN,
            usage = "::drawroute",
            description = "Visualizes the path your player is taking",
        ) { player, _ ->
            setAttribute(player, "routedraw", !getAttribute(player, "routedraw", false))
        }

        /*
         * Command for setting the starting location for a movement feature.
         */

        define(
            name = "fmstart",
            privilege = Privilege.ADMIN,
            usage = "::fmstart",
            description = "Set the starting location for a movement feature",
        ) { player, _ ->
            setAttribute(player, "fmstart", Location.create(player.location))
        }

        /*
         * Command for setting the ending location for a movement feature.
         */

        define(
            name = "fmend",
            privilege = Privilege.ADMIN,
            usage = "::fmend",
            description = "Set the ending location for a movement feature",
        ) { player, _ ->
            setAttribute(player, "fmend", Location.create(player.location))
        }

        /*
         * Command for setting the movement speed for a movement feature.
         */

        define(
            name = "fmspeed",
            privilege = Privilege.ADMIN,
            usage = "::fmspeed",
            description = "Set the speed for a movement feature",
        ) { player, args ->
            setAttribute(player, "fmspeed", args[1].toIntOrNull() ?: 10)
        }

        /*
         * Command for setting the ending speed for a movement feature.
         */

        define(
            name = "fmspeedend",
            privilege = Privilege.ADMIN,
            usage = "::fmspeedend",
            description = "Set the ending speed for a movement feature",
        ) { player, args ->
            setAttribute(player, "fmspeedend", args[1].toIntOrNull() ?: 10)
        }

        /*
         * Command for testing the movement features.
         */

        define(
            name = "testfm",
            privilege = Privilege.ADMIN,
            usage = "::testfm",
            description = "Test the movement feature with specified parameters",
        ) { player, _ ->
            val start = getAttribute(player, "fmstart", Location.create(player.location))
            val end = getAttribute(player, "fmend", Location.create(player.location))
            val speed = getAttribute(player, "fmspeed", 10)
            val speedEnd = getAttribute(player, "fmspeedend", 10)
            val ani = getAttribute(player, "fmanim", -1)
            forceMove(player, start, end, speed, speedEnd, anim = ani)
        }

        /*
         * Command for setting the animation for the movement feature.
         */

        define(
            name = "fmanim",
            privilege = Privilege.ADMIN,
            usage = "::fmanim",
            description = "Set the animation for the movement feature",
        ) { player, args ->
            setAttribute(player, "fmanim", args[1].toIntOrNull() ?: -1)
        }

        /*
         * Command for visualizing the predicted intersection point with an NPC.
         */

        define(
            name = "drawintersect",
            privilege = Privilege.ADMIN,
            usage = "::drawintersect",
            description = "Visualizes the predicted intersection point with an NPC",
        ) { player, _ ->
            setAttribute(player, "draw-intersect", !getAttribute(player, "draw-intersect", false))
        }

        /*
         * Command for printing out the player's active and new timers.
         */

        define(
            name = "timers",
            privilege = Privilege.ADMIN,
            usage = "::timers",
            description = "Print out timers",
        ) { player, _ ->
            notify(player, "Active timers:")
            for (timer in player.timers.activeTimers) {
                notify(player, "  ${timer.identifier} ${timer.nextExecution}")
            }
            notify(player, "New timers:")
            for (timer in player.timers.newTimers) {
                notify(player, "  ${timer.identifier}")
            }
        }

        /*
         * Command for opening an overlay interface using a specified ID.
         */

        define(name = "overlay", privilege = Privilege.ADMIN, usage = "::overlay <lt>Overlay ID<gt>") { player, args ->
            val overlayInt = args[1].toInt()
            openOverlay(player, overlayInt)
        }

        /*
         * Command for toggling the completion status of Barbarian Firemaking training.
         */

        define(
            name = "barbfm",
            privilege = Privilege.ADMIN,
            usage = "::barbfm",
            description = "Completes barbarian fm training.",
        ) { player: Player, _ ->
            if (getAttribute(player, BarbarianTraining.FM_FULL, false)) {
                removeAttribute(player, BarbarianTraining.FM_FULL)
                notify(player, "Barbarian firemaking method:%R Disabled.")
            } else {
                setAttribute(player, BarbarianTraining.FM_FULL, true)
                notify(player, "Barbarian firemaking method:%DP Enabled.")
            }
        }

        /*
         * Command for testing the respawn points.
         */

        define(
            name = "respawn",
            privilege = Privilege.ADMIN,
            usage = "::respawn <point>",
            description = "Change the player's respawn point.",
        ) { player, args ->

            if (args.isEmpty()) {
                player.debug("Please specify a respawn point. Usage: ::respawn <lumbridge|falador|camelot>")
                return@define
            }

            val respawnPoint =
                when (args[1].lowercase()) {
                    "lumbridge" -> RespawnPoint.LUMBRIDGE
                    "falador" -> RespawnPoint.FALADOR
                    "camelot" -> RespawnPoint.CAMELOT
                    else -> {
                        player.debug("Invalid respawn point. Valid options are: lumbridge, falador, camelot.")
                        return@define
                    }
                }

            player.setRespawnLocation(respawnPoint)

            player.debug("Your respawn point has been set to: [${respawnPoint.name}]")
        }
    }

    private fun text(args: Array<String>, start: Int, default: String): String =
        args.drop(start).joinToString(" ").trim().ifEmpty { default }

    private fun intArg(args: Array<String>, index: Int, default: Int): Int {
        val value = args.getOrNull(index) ?: return default
        return requireNotNull(value.toIntOrNull()) { "Invalid integer: $value." }
    }

    private fun test(player: Player, action: () -> Unit) {
        try {
            action()
        } catch (e: IllegalArgumentException) {
            reject(player, e.message ?: "Invalid dialogue arguments.")
        }
    }
}
