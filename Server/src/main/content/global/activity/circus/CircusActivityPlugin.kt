package content.global.activity.circus

import core.api.*
import core.api.utils.PlayerCamera
import core.game.container.access.InterfaceContainer
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.command.Privilege
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.*
import kotlin.random.Random

/**
 * Handles Balthazar Beauregard's Big Top Bonanza weekly event.
 */
class CircusActivityPlugin : InteractionListener, InterfaceListener, MapArea, StartupListener, Commands {

    enum class Act(val skill: Int, val experience: DoubleArray) {
        MAGIC(
            Skills.MAGIC,
            doubleArrayOf(970.0, 2055.0, 2059.0, 2133.0, 2206.0, 2647.0, 2794.0, 3088.0, 3525.0, 3529.0)
        ),
        RANGED(
            Skills.RANGE,
            doubleArrayOf(687.5, 1455.0, 1458.5, 1510.5, 1562.5, 1875.0, 1979.0, 2187.5, 2495.0, 2500.0)
        ),
        AGILITY(
            Skills.AGILITY,
            doubleArrayOf(350.0, 578.0, 805.5, 1033.5, 1261.0, 1489.0, 1716.5, 1944.5, 2172.0, 2400.0)
        ),
    }

    private class Performance(val act: Act, val week: Long) {
        var attempts = 0
        var score = 0
        var experience = 0.0
        var emotes = 0
        var lastTrick = ""
        var requested = Random.nextInt(10)
        var nextTrickTick = 0
        val successfulLevels = mutableSetOf<Int>()
        val shots = IntArray(2)
        var rangedWeapon = -1
        var popinjayWeapon = -1
    }

    override fun defineCommands() {
        /*
         * Command for instant teleport to the circus activity.
         */

        define(
            name = "tocircus",
            privilege = Privilege.ADMIN,
            usage = "::tocircus",
            description = "Teleports to the current circus location."
        ) { player, _ ->
            updateVendor()
            val location = vendor?.location ?: LOCATIONS[currentLocationIndex()]
            teleport(player, location.transform(2, 0, 0))
        }
    }

    override fun startup() {
        updateVendor()
        spawnBarkers()
        Pulser.submit(object : Pulse(100) {
            override fun pulse(): Boolean {
                updateVendor()
                return false
            }
        })
    }

    override fun defineAreaBorders() = Array(4) { ZoneBorders(3520, 5568, 3583, 5631, it) }

    override fun getRestrictions() =
        arrayOf(ZoneRestriction.RANDOM_EVENTS, ZoneRestriction.CANNON, ZoneRestriction.FOLLOWERS)

    override fun areaEnter(entity: Entity){
        if (entity is Player) {
            if (!getAttribute(entity, ADMITTED, false) || !inInventory(entity, TICKET)) {
                removeItem(entity, TICKET)
                clearPerformanceEquipment(entity)
                teleport(entity, returnLocation(entity))
            } else entity.musicPlayer.unlock(Music.HOMESCAPE_621)
        }
    }

    override fun areaLeave(entity: Entity, logout: Boolean){
        if (entity !is Player) return
        finish(entity)
        removeItem(entity, TICKET)
        clearPerformanceEquipment(entity)
        removeAttribute(entity, ADMITTED)
        if (logout) entity.location = returnLocation(entity)
        closeAcrobatTab(entity)
    }

    override fun defineListeners() {
        on(intArrayOf(NPCs.CIRCUS_BARKER_8079, NPCs.CIRCUS_BARKER_8080, NPCs.CIRCUS_BARKER_8081), NPC, "talk-to") { player, node ->
            openDialogue(player, CircusBarkerDialogue(), node.asNpc())
            return@on true
        }

        /*
         * Handles entrance to the circus and a welcome scene from the ringmaster.
         */

        on(NPCs.CRCS_TICKET_TENT_8088, NPC, "go-to") { player, _ ->
            if (inInventory(player, TICKET) || addItem(player, TICKET)) {
                sendItemDialogue(player, TICKET,"The vendor hands you a ticket.")
                queueScript(player, 1, QueueStrength.SOFT){ stage ->
                    when(stage) {
                        0 -> {
                            openOverlay(player, Components.FADE_TO_BLACK_120)
                            return@queueScript delayScript(player,4)
                        }
                        1 -> {
                            setAttribute(player, "/save:circus:return-x", player.location.x)
                            setAttribute(player, "/save:circus:return-y", player.location.y)
                            setAttribute(player, ADMITTED, true)
                            teleport(player, ENTRANCE)
                            return@queueScript delayScript(player, 4)
                        }
                        2 -> {
                            openOverlay(player, Components.FADE_FROM_BLACK_170)
                            return@queueScript delayScript(player, 6)
                        }
                        3 -> {
                            val cam = PlayerCamera(player)
                            cam.setPosition(34,30,300)
                            cam.panTo(38, 30, 500, 100)
                            cam.rotateTo(30,30, 300,100)
                            return@queueScript delayScript(player, 3)
                        }
                        4 -> {
                            val ringNPC = findLocalNPC(player, NPCs.CRCS_RINGMASTER_INSIDE_8085)
                            ringNPC?.walkingQueue?.reset()
                            ringNPC?.pulseManager?.clear()
                            ringNPC?.faceLocation(player.location)
                            ringNPC?.animate(Animation(Animations.CRCS_RINGMASTER_WELCOME_10314))
                            return@queueScript stopExecuting(player)
                        }
                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }
            else sendMessage(player, "You need a free inventory slot for your ticket.")
            return@on true
        }

        on(NPCs.CRCS_TICKET_TENT_8088, NPC, "scoreboard") { player, _ ->
            openInterface(player, Components.CRCS_SCOREBOARD_788)
            val scores = CircusWeeklyEvent.scores()
            repeat(50) { sendString(player, scores.getOrNull(it) ?: "", Components.CRCS_SCOREBOARD_788, 16 + it) }
            return@on true
        }

        on(TICKET, ITEM, "tear", "destroy") { player, _ ->
            if (inside(player)) {
                finish(player)
                teleport(player, returnLocation(player))
                visualize(player, Animations.CRCS_TEARING_TICKET_TELEPORT_10271, shared.consts.Graphics.CRCS_TEARING_TICKET_TELEPORT_SPOTANIM_1803)
            } else removeItem(player, TICKET)
            return@on true
        }

        on(NPCs.CRCS_RINGMASTER_INSIDE_8085, NPC, "talk-to") { player, node ->
            openDialogue(player, RingmasterDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.CRCS_RINGMASTER_INSIDE_8085, NPC, "rewards") { player, node ->
            openDialogue(player, RingmasterDialogue(true), node.asNpc())
            return@on true
        }

        on(NPCs.CRCS_AGILITY_ASSISTANT_8082, NPC, "talk-to") { player, node ->
            openDialogue(player, AgilityAssistantDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.CRCS_MAGIC_ASSISTANT_8083, NPC, "talk-to") { player, node ->
            openDialogue(player, MagicAssistantDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.CRCS_RANGED_ASSISTANT_8084, NPC, "talk-to") { player, node ->
            openDialogue(player, RangedAssistantDialogue(), node.asNpc())
            return@on true
        }

        val elementalProps = (Scenery.BOOK_LEVEL_10_APPROX_38639..Scenery.ARMOUR_LEVEL_50_APPROX_38643).toIntArray()
        val levitationProps = (Scenery.RAT_LEVEL_10_APPROX_38649..Scenery.ORK_LEVEL_50_APPROX_38653).toIntArray()
        val alchemyTeleportProps = (Scenery.ARMOUR_LEVEL_60_APPROX_38654..Scenery.ANVIL_LEVEL_99_APPROX_38658).toIntArray()

        on(Scenery.MAGIC_EQUIPMENT_38632, SCENERY, "open") { player, node ->
            animate(player, Animations.PLAYER_OPENING_CHEST_3334)
            replaceScenery(node.asScenery(), node.id - 1, 80)
            return@on true
        }

        on(Scenery.MAGIC_EQUIPMENT_38631, SCENERY, "search", "close") { player, node ->
            when(getUsedOption(player)) {
                "close" -> replaceScenery(node.asScenery(), node.id + 1, -1)
                else    -> if (available(player, Act.MAGIC)) showEquipment(player, Act.MAGIC)
            }
            return@on true
        }

        on(elementalProps, SCENERY, "cast", "cast-alchemy", "cast-teleport") { player, node ->
            castSpell(player, node, ELEMENTAL_SPELL)
            return@on true
        }

        on(levitationProps, SCENERY, "cast", "cast-alchemy", "cast-teleport") { player, node ->
            castSpell(player, node, LEVITATION_SPELL)
            return@on true
        }

        on(levitationProps, SCENERY, "levitate") { player, node ->
            if (castSpell(player, node, LEVITATION_SPELL)) {
                val animation = when (node.id) {
                    Scenery.RAT_LEVEL_10_APPROX_38649     -> Animations.CRCS_LEVITATION_RAT_LEVITATE_10331
                    Scenery.CAT_LEVEL_20_APPROX_38650     -> Animations.CRCS_LEVITATION_CAT_LEVITATE_10323
                    Scenery.BOWL_LEVEL_30_APPROX_38651    -> Animations.CRCS_LEVITATION_OBJECT_LEVITATE_10325
                    Scenery.PENGUIN_LEVEL_40_APPROX_38652 -> Animations.CRCS_LEVITATION_PENGUIN_LEVITATE_10329
                    Scenery.ORK_LEVEL_50_APPROX_38653     -> Animations.CRCS_LEVITATION_ORK_LEVITATE_10327
                    else -> return@on true
                }
                animateScenery(node.asScenery(), animation)
            }

            return@on true
        }
        on(alchemyTeleportProps, SCENERY, "cast", "cast-alchemy", "cast-teleport") { player, node ->
            val spell = listOf(ALCHEMY_SPELL, TELEPORT_SPELL)
                .firstOrNull { inInventory(player, it) } ?: ALCHEMY_SPELL

            if (castSpell(player, node, spell)) {
                animateScenery(node.asScenery(), Animations.CRCS_ALCHEMY_ACT_GOLD_INVISIBLE_10333)
            }

            return@on true
        }

        on((Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38523..Scenery.SHOOTING_SPOT_LEVEL_99_APPROX_38532).toIntArray() +
                (Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38539..Scenery.SHOOTING_SPOT_LEVEL_99_APPROX_38548).toIntArray(), SCENERY, "choose") { player, node ->
            val lane = if (node.id < Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38539) 0 else 1
            val index = node.id - if (lane == 0) Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38523 else Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38539
            if (available(player, Act.RANGED)) chooseWeapon(player, node, lane, index)
            return@on true
        }

        on(Scenery.AGILITY_CHANGING_ROOM_38552, SCENERY, "change") { player, _ ->
            if (hasPerformed(player, Act.AGILITY)) {
                sendNPCDialogue(player, NPCs.CRCS_RINGMASTER_INSIDE_8085, AGILITY_COMPLETED)
            } else if (begin(player, Act.AGILITY) != null) {
                // The performance starts as soon as the player is taken to the rope.
                setAttribute(player, ACROBAT, true)
                setAttribute(player, "render-anim-override", 330)
                teleport(player, ROPE)
                player.appearance.sync()
                openSingleTab(player, Components.CRCS_TIGHTROPE_783)
            }
            return@on true
        }

        on(Scenery.LADDER_38549, SCENERY, "climb-down") { player, _ ->
            closeAcrobatTab(player)
            finishAgility(player)
            teleport(player, Location(3551, 5593, 0))
            return@on true
        }

        on(Scenery.JUGGLING_EQUIPMENT_38551, SCENERY, "open") { player, node ->
            animate(player, Animations.PLAYER_OPENING_CHEST_3334)
            replaceScenery(node.asScenery(), node.id - 1, 80)
            return@on true
        }

        on(Scenery.JUGGLING_EQUIPMENT_38550, SCENERY, "search", "close") { player, node ->
            when(getUsedOption(player)) {
                "close" -> replaceScenery(node.asScenery(), node.id + 1, -1)
                else    -> if (available(player, Act.AGILITY)) showEquipment(player, Act.AGILITY)
            }
            return@on true
        }

        on(Scenery.RANGED_EQUIPMENT_38504, SCENERY, "open") { player, node ->
            animate(player, Animations.PLAYER_OPENING_CHEST_3334)
            replaceScenery(node.asScenery(), node.id - 1, 80)
            return@on true
        }

        on(Scenery.RANGED_EQUIPMENT_38503, SCENERY, "search", "close") { player, node ->
            when(getUsedOption(player)) {
                "close" -> replaceScenery(node.asScenery(), node.id + 1, -1)
                else    -> if (available(player, Act.RANGED)) showEquipment(player, Act.RANGED)
            }
            return@on true
        }

        setDest(SCENERY, (Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38523..Scenery.SHOOTING_SPOT_LEVEL_99_APPROX_38532).toIntArray() + (Scenery.SHOOTING_SPOT_LEVEL_10_APPROX_38539..Scenery.SHOOTING_SPOT_LEVEL_99_APPROX_38548).toIntArray(), "choose") { _, node -> node.location }

        (alchemyTeleportProps + levitationProps + elementalProps).forEach {
            setDest(IntType.SCENERY, it) { p,_->
                val destination = if(p.location.x > 3551) Location.create(3557, 5605, 0) else Location.create(3546, 5605, 0)
                return@setDest destination
            }
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.CRCS_TIGHTROPE_783) { player, _, operation, button, _, _ ->
            if (onRope(player)) {
                if (operation == InterfaceOperation.OP1 && button in 1..10) {
                    trick(player, Act.AGILITY, button - 1, "Acrobatics", ACROBAT_ANIMATIONS[button - 1])
                }
            }
            return@onNative true
        }

        onNative(Components.CRCS_EQUIPMENT_786, 16) { player, _, operation, _, slot, itemId ->
            if (!inside(player) || player.interfaceManager.opened?.id != Components.CRCS_EQUIPMENT_786) return@onNative true
            val act = Act.values().firstOrNull { equipment(it).getOrNull(slot) == itemId } ?: return@onNative true
            when (operation) {
                InterfaceOperation.OP1  -> takeEquipment(player, act, itemId, 1)
                InterfaceOperation.OP2  -> takeEquipment(player, act, itemId, 5)
                InterfaceOperation.OP3  -> takeEquipment(player, act, itemId, 10)
                InterfaceOperation.OP10 -> itemDefinition(itemId).examine?.let { sendMessage(player, it) }

            }
            return@onNative true
        }

        onNative(Components.CRCS_REWARDS_785, 15) { player, _, operation, _, slot, itemId ->
            if (operation == InterfaceOperation.OP10) {
                itemDefinition(itemId).examine?.let { sendMessage(player, it) }
                return@onNative true
            }

            if (operation != InterfaceOperation.OP1 || !inside(player) ||
                player.interfaceManager.opened?.id != Components.CRCS_REWARDS_785
            ) return@onNative true

            if (earnedRewards(player).sorted().getOrNull(slot) != itemId) return@onNative true

            if (inInventory(player, itemId) || inEquipment(player, itemId) || inBank(player, itemId)) {
                sendMessage(player, "You already have this costume piece.")
            } else giveReward(player, itemId)

            return@onNative true
        }
    }

    /**
     * Opens the equipment chest for the given act.
     */
    private fun showEquipment(player: Player, act: Act) {
        if (!available(player, act)) return
        openInterface(player, Components.CRCS_EQUIPMENT_786)
        InterfaceContainer.generateItems(
            player,
            equipment(act).map { Item(it) },
            listOf("Take-10", "Take-5", "Take"),
            Components.CRCS_EQUIPMENT_786,
            16,
            4,
            3
        )
    }

    /**
     * Gives the requested amount of an item from the chest.
     */
    private fun takeEquipment(player: Player, act: Act, itemId: Int, requested: Int) {
        if (!available(player, act)) return
        val stackable = itemDefinition(itemId).isStackable
        val amount = if (stackable) requested else minOf(requested, freeSlots(player))
        if (amount < 1 || !hasSpaceFor(player, itemId, amount) || !addItem(player, itemId, amount)) {
            sendMessage(player, "You don't have enough inventory space.")
        }
    }

    /**CRCS_ALCHEMY_ACT_TURN_TO_GOLD_10332
     * Performs a spell on a prop and uses up one tablet.
     */
    private fun castSpell(player: Player, node: Node, spell: Int): Boolean {
        if (!inInventory(player, spell)) {
            sendMessage(player, "You need a spell from the magic equipment chest to do that.")
            return false
        }

        val type = when (spell) {
            ELEMENTAL_SPELL -> "Elemental"
            LEVITATION_SPELL -> "Levitation"
            ALCHEMY_SPELL -> "Alchemy"
            else -> "Teleport"
        }

        val index = node.id - if (spell == ELEMENTAL_SPELL)
            Scenery.BOOK_LEVEL_10_APPROX_38639
        else
            Scenery.RAT_LEVEL_10_APPROX_38649

        faceLocation(player, node.location)

        if (!trick(player, Act.MAGIC, index, type, Animations.SUROK_SUROK_SPELL_CASTING_1084)) {
            return false
        }

        removeItem(player, Item(spell, 1))
        return true
    }

    /**
     * Selects the weapon used for the next shot.
     */
    private fun chooseWeapon(player: Player, node: Node, lane: Int, index: Int) {
        val equipped = getItemFromEquipment(player, EquipmentSlot.WEAPON)?.id?.takeIf { it in WEAPONS }
        val preferred = session(player)?.takeIf { it.act == Act.RANGED }
            ?.let { WEAPONS.getOrNull(if (lane == POPINJAY_LANE && it.popinjayWeapon >= 0) it.popinjayWeapon else it.rangedWeapon) }
            ?.takeIf { inInventory(player, it) }
        val weapons = (equipped ?: preferred)?.let { listOf(it) } ?: WEAPONS.filter { inInventory(player, it) }
        when (weapons.size) {
            0 -> sendMessage(player, "You need a weapon from the ranged equipment chest.")
            1 -> shoot(player, weapons.first(), lane, index)
            else -> {
                sendOptions(player, "Choose your weapon", *weapons.map { getItemName(it) }.toTypedArray())
                addDialogueAction(player) { p, button ->
                    closeDialogue(p)
                    val weapon = weapons.getOrNull(button - 1) ?: return@addDialogueAction
                    if (p.location.withinDistance(node.location, 3)) shoot(p, weapon, lane, index)
                }
            }
        }
    }

    /**
     * Shoots at a target and uses up one piece of ammunition.
     */
    private fun shoot(player: Player, weapon: Int, lane: Int, index: Int) {
        val ammo = if (weapon == Items.PERFORMANCE_SHORTBOW_13719) PERFORMANCE_ARROW else weapon
        val wornAmmo = player.equipment.getAmount(ammo) > 0
        if (!wornAmmo && !inInventory(player, ammo)) {
            sendMessage(player, if (ammo == PERFORMANCE_ARROW) "You need some performance arrows." else "You have nothing to throw.")
            return
        }
        val performance = begin(player, Act.RANGED) ?: return
        if (performance.shots[lane] >= 5) {
            sendMessage(player, "You have used all five shots at this target.")
            return
        }
        val weaponIndex = equipment(Act.RANGED).indexOf(weapon)
        // The popinjay only accepts the first weapon used on it; the bullseye accepts any.
        if (lane == POPINJAY_LANE && performance.popinjayWeapon >= 0 && performance.popinjayWeapon != weaponIndex) {
            sendMessage(player, "You can't use ${getItemName(weapon)} in this performance.")
            return
        }
        performance.rangedWeapon = weaponIndex
        faceLocation(player, if (lane == 0) Location(3543, 5602, 0) else Location(3539, 5591, 0))
        player.appearance.sync()
        val animation = intArrayOf(
            Animations.CRCS_BULLSEYE_BOW_FIRING_10260,
            Animations.CRCS_BULLSEYE_KNIFE_THROWING_10261,
            Animations.CRCS_BULLSEYE_AXE_THROWING_10262
        )[performance.rangedWeapon]
        if (trick(player, Act.RANGED, index, "Target $lane", animation)) {
            performance.shots[lane]++
            if (lane == POPINJAY_LANE) performance.popinjayWeapon = weaponIndex
            removeItem(player, Item(ammo, 1), if (wornAmmo) Container.EQUIPMENT else Container.INVENTORY)
        }
    }

    companion object {
        /**
         * Checks if the player is performing the given act this week.
         */
        fun isActive(player: Player, act: Act): Boolean =
            session(player)?.let { it.act == act && it.week == week() } == true

        /**
         * Checks if the Magic performance is in progress.
         */
        fun isMagicActive(player: Player): Boolean = isActive(player, Act.MAGIC)

        /**
         * Checks if the Magic performance is already done this week.
         */
        fun hasPerformedMagic(player: Player): Boolean = hasPerformed(player, Act.MAGIC)

        /**
         * Checks if the act was finished or used up this week.
         */
        fun hasPerformed(player: Player, act: Act): Boolean = !isActive(player, act) && (CircusWeeklyEvent.hasStarted(player, act) || getAttribute(player, weeklyKey(act), -1L) == week())

        /**
         * Checks if audience feedback is on for the act.
         */
        fun feedbackEnabled(player: Player, act: Act): Boolean = getAttribute(player, feedbackKey(act), true)

        /**
         * Turns audience feedback on or off for the act.
         */
        fun setFeedback(player: Player, act: Act, enabled: Boolean) {
            setAttribute(player, feedbackKey(act), enabled)
        }

        /**
         * Checks if Magic audience feedback is on.
         */
        fun magicFeedback(player: Player): Boolean = feedbackEnabled(player, Act.MAGIC)

        /**
         * Turns Magic audience feedback on or off.
         */
        fun setMagicFeedback(player: Player, enabled: Boolean) = setFeedback(player, Act.MAGIC, enabled)

        /**
         * Returns the saved attribute key for the feedback setting.
         */
        private fun feedbackKey(act: Act) = "/save:circus:${act.name.lowercase()}-feedback"

        /**
         * @param weapon index of the chosen weapon: 0 bow, 1 knives, 2 axes.
         */
        fun startRanged(player: Player, weapon: Int) {
            if (session(player)?.let { it.week == week() && it.act != Act.RANGED } == true) {
                sendMessage(player, "You can only do one performance at a time.")
                return
            }
            begin(player, Act.RANGED)?.rangedWeapon = weapon
        }

        const val AGILITY_COMPLETED = "You've already completed your Agility performance this week. You don't need to risk your life again."

        /**
         * Ends an active Agility performance and shows the summary.
         */
        fun finishAgility(player: Player) {
            if (isActive(player, Act.AGILITY)) finish(player, true)
        }

        /**
         * Ends an active Ranged performance and shows the summary.
         */
        fun finishRanged(player: Player) {
            if (isActive(player, Act.RANGED)) finish(player, true)
        }

        /**
         * Ends an active Magic performance and shows the summary.
         */
        fun finishMagic(player: Player) {
            if (isMagicActive(player)) finish(player, true)
        }
        /**
         * Starts the Magic performance.
         */
        fun startMagic(player: Player) {
            if (session(player)?.let { it.week == week() && it.act != Act.MAGIC } == true) {
                sendMessage(player, "Ya can only do one performance at a time.")
                return
            }
            begin(player, Act.MAGIC)
        }

        /**
         * Performs a juggling trick with the selected item.
         */
        @JvmStatic
        fun juggle(player: Player, itemId: Int) {
            if (itemId !in Items.BALLS_LEVEL_10_APPROX_13709..Items.CHINCHOMPAS_LEVEL_99_APPROX_13718 || !onRope(player) || !inInventory(player, itemId)) return
            trick(player, Act.AGILITY, itemId - Items.BALLS_LEVEL_10_APPROX_13709, "Juggle", Animations.CRCS_TIGHTROPE_JUGGLE_MISC_10303)
        }

        /**
         * Removes circus items from the inventory and equipment.
         */
        private fun clearPerformanceEquipment(player: Player) {
            for (id in Items.BALLS_LEVEL_10_APPROX_13709..Items.ELEMENTAL_SPELL_13726) {
                val carried = amountInInventory(player, id)
                if (carried > 0) removeItem(player, Item(id, carried))
                val worn = player.equipment.getAmount(id)
                if (worn > 0) removeItem(player, Item(id, worn), Container.EQUIPMENT)
            }
        }

        /**
         * Rolls a trick and updates the score and experience. Returns false if it could not be performed.
         */
        private fun trick(player: Player, act: Act, index: Int, type: String, animation: Int): Boolean {
            val p = begin(player, act) ?: return false
            if (getWorldTicks() < p.nextTrickTick) return false
            val level = difficulty(index)
            val skillLevel = getStatLevel(player, act.skill)
            val success = Random.nextInt(100) < (75 + skillLevel - level).coerceIn(10, 95)
            val key = "$type-$index"
            p.attempts++
            val juggling = act == Act.AGILITY && type == "Juggle"
            val sequence = if (!success && juggling) Animations.CRCS_TIGHTROPE_JUGGLE_MISC_FAIL_10305 else if (!success && act == Act.AGILITY) Animations.CRCS_TIGHTROPE_FALL_10290 else animation
            val duration = maxOf(3, animationDuration(getAnimation(sequence)))
            p.nextTrickTick = getWorldTicks() + duration
            lock(player, duration)
            animate(player, sequence)
            if (juggling) player.graphics(Graphics(JUGGLE_GRAPHICS[index] + if (success) 0 else 1))
            if (success) {
                val costume = (Items.GIANTS_HAND_13666..Items.SHOES_13706).count { inEquipment(player, it) }
                p.score += level + 35 + costume * 5 + (if (p.requested == index) 8 else 0) - (if (p.lastTrick == key) 10 else 0)
                if (p.successfulLevels.add(index)) {
                    val xpIndex = if (skillLevel >= level) index else ((skillLevel / 2) / 10 - 1).coerceIn(0, 9)
                    val xp = act.experience[xpIndex]
                    val before = player.skills.getExperience(act.skill)
                    rewardXP(player, act.skill, xp)
                    p.experience += player.skills.getExperience(act.skill) - before
                } else sendMessage(player, "You already received XP for doing that move.")
                sendMessage(player, when {
                    act == Act.RANGED -> "You hit the target."
                    skillLevel < level -> "You succeed, but just barely."
                    else -> ""
                })
            } else sendMessage(player, if (act == Act.RANGED) "You miss the target." else "Audience dislikes your repetitive performance.")
            if (feedbackEnabled(player, act) && p.lastTrick == key) {
                sendMessage(player, "The audience enjoys your varied performance.")
            }
            p.lastTrick = key
            p.requested = Random.nextInt(10)

            if (p.attempts == 10) finish(player, true)
            return true
        }

        private const val POPINJAY_LANE = 1
        private const val TICKET        = Items.CIRCUS_TICKET_13663
        private const val SESSION       = "circus:performance"
        private const val ADMITTED      = "circus:admitted"
        private const val ACROBAT       = "circus:acrobat"
        private const val REWARDS       = "/save:circus:rewards"

        private const val TELEPORT_SPELL    = Items.TELEPORT_SPELL_13723
        private const val LEVITATION_SPELL  = Items.LEVITATION_SPELL_13724
        private const val ALCHEMY_SPELL     = Items.ALCHEMY_SPELL_13725
        private const val ELEMENTAL_SPELL   = Items.ELEMENTAL_SPELL_13726
        private const val PERFORMANCE_ARROW = Items.PERFORMANCE_ARROW_13722
        private val WEAPONS = (Items.PERFORMANCE_SHORTBOW_13719..Items.PERFORMANCE_THROWING_AXE_13721).toList()

        private val ENTRANCE = Location(3554, 5598, 0)
        private val ROPE     = Location(3551, 5590, 2)

        private val LOCATIONS = arrayOf(
            Location(3255, 3410, 0), Location(3148, 3440, 0), Location(2976, 3379, 0),
            Location(2948, 3451, 0), Location(2805, 3440, 0), Location(2707, 3476, 0),
            Location(2663, 3307, 0), Location(2533, 3307, 0), Location(2452, 3441, 0),
            Location(3290, 3180, 0), Location(3105, 3240, 0), Location(2980, 3209, 0),
        )
        val LOCATION_NAMES = arrayOf("Varrock", "the Cooking Guild", "Falador", "Taverley", "Catherby", "Seers' Village", "East Ardougne", "West Ardougne", "the Tree Gnome Stronghold", "Al Kharid", "the road north of the Wizards' Tower", "Rimmington")
        private val BARKER_LOCATIONS = arrayOf(Location(3216, 3425, 0), Location(2960, 3379, 0), Location(2661, 3301, 0))
        private val ACROBAT_ANIMATIONS = intArrayOf(Animations.CRCS_TIGHTROPE_SMALL_HOP_10292, Animations.CRCS_TIGHTROPE_ONE_LEG_BALANCE_10291, Animations.CRCS_TIGHTROPE_TWIRL_10296, Animations.CRCS_TIGHTROPE_HANDSTAND_01_10293, Animations.CRCS_TIGHTROPE_CARTWHEEL_10295, Animations.CRCS_TIGHTROPE_SMALL_LEAP_10297, Animations.CRCS_TIGHTROPE_NO_HANDED_CARTWHEEL_10299, Animations.CRCS_TIGHTROPE_FORWARD_ROLL_10300, Animations.CRCS_TIGHTROPE_LARGE_LEAP_10298, Animations.CRCS_TIGHTROPE_BACK_FLIP_10301)
        private val JUGGLE_GRAPHICS = intArrayOf(
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_MISC_SPOT_1_1781,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_MISC_SPOT_3_1789,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_MISC_SPOT_5_1797,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_KNIVES_SPOT_1_1783,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_KNIVES_SPOT_2_1793,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_KNIVES_SPOT_3_1795,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_MISC_SPOT_4_1791,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_MISC_SPOT_2_1787,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_TORCH_SPOT_1785,
            shared.consts.Graphics.CRCS_TIGHTROPE_JUGGLE_CHINCHOMPAS_SPOT_1799
        )
        private var vendor: NPC? = null
        private var vendorIndex = -1

        /**
         * Returns the current event week.
         */
        private fun week(): Long = CircusWeeklyEvent.week()

        /**
         * Returns the index of this week's circus location.
         */
        fun currentLocationIndex(): Int = CircusWeeklyEvent.currentLocationIndex(LOCATIONS.size)

        /**
         * Returns where the player is sent after leaving.
         */
        private fun returnLocation(player: Player): Location {
            val fallback = LOCATIONS[currentLocationIndex()]
            return Location(
                getAttribute(player, "/save:circus:return-x", fallback.x),
                getAttribute(player, "/save:circus:return-y", fallback.y),
                0
            )
        }

        /**
         * Returns the recommended level for a trick index.
         */
        private fun difficulty(index: Int) = if (index == 9) 99 else (index + 1) * 10

        /**
         * Returns the items offered for the act.
         */
        private fun equipment(act: Act) = when (act) {
            Act.AGILITY -> (Items.BALLS_LEVEL_10_APPROX_13709..Items.CHINCHOMPAS_LEVEL_99_APPROX_13718).toList()
            Act.MAGIC   -> (Items.TELEPORT_SPELL_13723..Items.ELEMENTAL_SPELL_13726).toList()
            Act.RANGED  -> (Items.PERFORMANCE_SHORTBOW_13719..PERFORMANCE_ARROW).toList()
        }

        /**
         * Checks if the player is inside the circus.
         */
        private fun inside(player: Player) = player.location.x in 3520..3583 && player.location.y in 5568..5631

        /**
         * Checks if the player is on the tightrope with a ticket.
         */
        private fun onRope(player: Player) = player.location.x in 3550..3552 && player.location.y in 5589..5608 && player.location.z == 2 && inInventory(player, TICKET)

        /**
         * Checks if the acrobat costume should be drawn.
         */
        @JvmStatic
        fun wearsAcrobatCostume(player: Player): Boolean = getAttribute(player, ACROBAT, false) && onRope(player)

        /**
         * Returns the weapon to draw during a Ranged performance. */
        @JvmStatic
        fun performanceWeapon(player: Player): Item? {
            val performance = session(player) ?: return null
            if (!inside(player) || performance.act != Act.RANGED) return null
            val weapon = equipment(Act.RANGED).getOrNull(performance.rangedWeapon) ?: return null
            return Item(weapon)
        }

        /**
         * Returns the player's current performance, if any.
         */
        private fun session(player: Player): Performance? = getAttribute<Performance?>(player, SESSION, null)

        /**
         * Returns the saved attribute key for the act's week.
         */
        private fun weeklyKey(act: Act) = "/save:circus:${act.name.lowercase()}:week"

        /**
         * Spawns the circus barkers.
         */
        private fun spawnBarkers() {
            BARKER_LOCATIONS.forEachIndexed { index, location ->
                NPC.create(NPCs.CIRCUS_BARKER_8079 + index, location).also { it.init(); it.setWalkRadius(2) }
            }
        }

        /**
         * Respawns the ticket vendor when the location changes.
         */
        private fun updateVendor() {
            val index = currentLocationIndex()
            if (vendorIndex == index) return
            vendor?.clear()
            val anchor = LOCATIONS[index]
            val location = (-3..3).flatMap { x -> (-3..3).map { y -> anchor.transform(x, y, 0) } }
                .sortedBy { it.getDistance(anchor) }
                .firstOrNull { candidate ->
                    (0..1).all { x ->
                        (0..1).all { y ->
                            !RegionManager.isClipped(
                                candidate.transform(
                                    x,
                                    y,
                                    0
                                )
                            )
                        }
                    }
                } ?: anchor
            vendor = NPC.create(NPCs.CRCS_TICKET_TENT_8088, location).also { it.init(); it.setNeverWalks(true) }
            vendorIndex = index
        }

        /**
         * Checks if the player may perform the act now.
         */
        private fun available(player: Player, act: Act): Boolean {
            if (!inside(player) || !inInventory(player, TICKET)) return false
            val existing = session(player)
            if (existing?.act == act && existing.week == week()) return true
            if (CircusWeeklyEvent.hasStarted(player, act) || getAttribute(player, weeklyKey(act), -1L) == week()) {
                sendMessage(player, "You have already performed this act this week.")
                return false
            }
            return true
        }

        /**
         * Returns the current performance for the act or starts a new one.
         */
        private fun begin(player: Player, act: Act): Performance? {
            if (!available(player, act)) return null
            val existing = session(player)
            if (existing?.act == act && existing.week == week()) return existing
            if (existing != null && existing.week == week() && (act == Act.MAGIC || existing.act == Act.MAGIC)) {
                sendMessage(player, "You can only do one performance at a time.")
                return null
            }
            if (existing != null) finish(player)
            val performance = Performance(act, week())
            CircusWeeklyEvent.markStarted(player, act)
            setAttribute(player, weeklyKey(act), performance.week)
            setAttribute(player, SESSION, performance)
            return performance
        }

        /**
         * Adds points for an emote, up to ten per performance.
         */
        @JvmStatic
        fun recordEmote(player: Player) {
            val p = session(player) ?: return
            if (!inside(player) || p.week != week()) return
            if (p.emotes < 10) {
                p.emotes++
                p.score += 3
            } else sendMessage(player, "You have reached the maximum number of scored emotes for this performance.")
        }

        /**
         * Removes the costume look and closes the tightrope tab.
         */
        private fun closeAcrobatTab(player: Player) {
            if (getAttribute(player, ACROBAT, false)) {
                removeAttribute(player, ACROBAT)
                removeAttribute(player, "render-anim-override")
                player.appearance.sync()
            }
            if (player.interfaceManager.singleTab?.id == Components.CRCS_TIGHTROPE_783) {
                closeSingleTab(player)
                restoreTabs(player)
            }
        }

        /**
         * Ends the performance, records the score and gives a reward.
         */
        private fun finish(player: Player, showSummary: Boolean = false) {
            val p = session(player) ?: return
            removeAttribute(player, SESSION)
            if (p.act == Act.RANGED) player.appearance.sync()
            CircusWeeklyEvent.recordScore(
                "${player.username} - ${
                    p.act.name.lowercase().replaceFirstChar { it.uppercase() }
                }: ${p.score}"
            )
            val earned = earnedRewards(player)
            val tier = when {
                p.score >= 1201 -> (Items.RINGMASTER_HAT_13672..Items.MEGA_PHONUS_13676).toList()
                p.score >= 1001 -> (Items.CLOWN_HAT_13667..Items.TAMBOURINE_13671).toList()
                p.score >= 501  -> if (player.appearance.isMale) (Items.ACROBAT_SHIRT_13677..Items.ACROBAT_HOOD_13680).toList() else (Items.ACROBAT_SHIRT_13681..Items.ACROBAT_HOOD_13684).toList()
                p.score > 0     -> listOf(Items.GIANTS_HAND_13666) + if (player.appearance.isMale) (Items.A_STYLISH_HAT_13685..Items.A_STYLISH_HAT_13687).toList() + (Items.SHIRT_13691..Items.SHIRT_13693).toList() + (Items.LEGGINGS_13697..Items.LEGGINGS_13699).toList() + (Items.SHOES_13703..Items.SHOES_13704).toList() else (Items.A_STYLISH_HAT_13688..Items.A_STYLISH_HAT_13690).toList() + (Items.SHIRT_13694..Items.SHIRT_13696).toList() + (Items.SKIRT_13700..Items.SKIRT_13702).toList() + (Items.SHOES_13705..Items.SHOES_13706).toList()
                else            -> emptyList()
            }
            val reward = tier.filterNot { it in earned }.randomOrNull()
            if (reward != null) {
                earned.add(reward)
                setAttribute(player, REWARDS, earned.joinToString(","))
                giveReward(player, reward)
                sendMessage(player, "The Ringmaster awards you ${getItemName(reward)}.")
            }
            if (p.act == Act.RANGED && p.score > 0) {
                sendMessage(player, "Congratulations! You scored ${p.score} points in your Ranged performance.")
            }
            if (showSummary) sendSummary(player, p, reward != null)
            else sendMessage(player, "Your act is over. You earned ${p.score} points and ${p.experience} experience.")
        }

        /**
         * Shows the end of performance dialogue.
         */
        private fun sendSummary(player: Player, p: Performance, rewarded: Boolean) {
            val actName = p.act.name.lowercase().replaceFirstChar { it.uppercase() }
            val congratulations = "Congratulations! You scored ${p.score} in your $actName performance. You received ${p.experience} experience points."
            if (p.score <= 0) {
                sendNPCDialogue(player, NPCs.CRCS_RINGMASTER_INSIDE_8085, "I'm sorry, but that performance just wasn't good enough for a reward. Try again next week.")
                addDialogueAction(player) { target, _ ->
                    sendDialogue(target, "Oh no! You didn't score anything in your $actName performance. You received 0 experience points.")
                }
            } else if (p.act == Act.AGILITY && rewarded) {
                sendNPCDialogue(player, NPCs.CRCS_RINGMASTER_INSIDE_8085, "Well, you tried hard, didn't you? I can't let you leave empty handed.")
                addDialogueAction(player) { target, _ -> sendDialogue(target, congratulations) }
            } else sendDialogue(player, congratulations)
        }

        /**
         * Returns the costume pieces the player has earned.
         */
        private fun earnedRewards(player: Player) =
            getAttribute(player, REWARDS, "").split(',').mapNotNull { it.toIntOrNull() }.toMutableSet()

        /**
         * Opens the interface for reclaiming costume pieces.
         */
        fun showRewards(player: Player) {
            if (!inside(player)) return
            openInterface(player, Components.CRCS_REWARDS_785)
            InterfaceContainer.generateItems(player, earnedRewards(player).sorted().map { Item(it) }, listOf("Reclaim"), Components.CRCS_REWARDS_785, 15, 7, 5)
        }

        /**
         * Adds a costume piece to the inventory or bank.
         */
        private fun giveReward(player: Player, id: Int) {
            if (addItem(player, id)) return
            if (addItem(player, id, container = Container.BANK)) sendMessage(player, "Your costume piece has been sent to your bank.")
            else sendMessage(player, "Your inventory and bank are full. You can reclaim this costume piece from the Ringmaster.")
        }
    }
}