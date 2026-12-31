package content.region.kandarin.port_khazard.quest.fight_arena.plugin

import content.data.Quests
import core.tools.ticksToCycles
import kotlin.math.ceil

import content.region.kandarin.port_khazard.quest.fight_arena.FightArena
import content.region.kandarin.port_khazard.quest.fight_arena.cutscene.JeremyRescueCutscene
import content.region.kandarin.port_khazard.quest.fight_arena.dialogue.*
import content.region.kandarin.port_khazard.quest.fight_arena.npc.BouncerNPC
import content.region.kandarin.port_khazard.quest.fight_arena.npc.GeneralKhazardNPC
import content.region.kandarin.port_khazard.quest.fight_arena.npc.KhazardOgreNPC
import content.region.kandarin.port_khazard.quest.fight_arena.npc.KhazardScorpionNPC
import core.api.*
import core.game.dialogue.Chathead
import core.game.system.config.DoorConfigLoader
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.*

/**
 * Handles all Fight Arena quest-related interactions.
 */
class FightArenaPlugin : InteractionListener, MapArea, LoginListener {
    companion object {
        const val KELVIN = NPCs.FIGHTSLAVE_KELVIN_260
        const val JOE = NPCs.FIGHTSLAVE_JOE_261
        const val FIGHT_SLAVE = NPCs.FIGHTSLAVE_262
        const val HENGRAD = NPCs.HENGRAD_263
        const val JEREMY_CELL = NPCs.JEREMY_SERVIL_265

        const val CELL_DOOR_1 = Scenery.PRISON_DOOR_79
        const val CELL_DOOR_2 = Scenery.PRISON_DOOR_80
        const val MAIN_DOOR = Scenery.DOOR_81
        private const val ARENA_DOOR = 82
        private val insideDoor = location(2605, 3153, 0)
        private val outsideDoor = location(2607, 3151, 0)

        private val lazyGuard = intArrayOf(
            NPCs.FIGHT_ARENA_LAZY_GUARD_BEER_7524,
            NPCs.FIGHT_ARENA_LAZY_GUARD_KHALI_BREW_7525,
            NPCs.FIGHT_ARENA_LAZY_GUARD_OUT_COLD_NO_KEYS_7527
        )
        private const val GUARD_WITH_KEYS = NPCs.FIGHT_ARENA_LAZY_GUARD_OUT_COLD_KEYS_7526

        const val FULL_ARMOR_STAND = Scenery.SUIT_OF_ARMOUR_41490

        private const val HELMET = Items.KHAZARD_HELMET_74
        private const val ARMOR = Items.KHAZARD_ARMOUR_75
        private const val CELL_KEY = Items.KHAZARD_CELL_KEYS_76

        val Jeremy = NPC(JEREMY_CELL, Location.create(2616, 3167, 0))
        val General = NPC(NPCs.GENERAL_KHAZARD_7556, Location.create(2605, 3156, 0))

        // Ground-floor walls and gates in l40_49. A single border avoids leave/enter at internal seams.
        private val arena = ZoneBorders(2581, 3151, 2606, 3172, 0, true).apply {
            for (offset in 0..3) {
                addException(ZoneBorders(2581, 3151 + offset, 2584 - offset, 3151 + offset))
                addException(ZoneBorders(2581, 3172 - offset, 2584 - offset, 3172 - offset))
            }
            addException(ZoneBorders(2604, 3151, 2606, 3151))
            addException(ZoneBorders(2605, 3152, 2606, 3152))
            addException(ZoneBorders(2604, 3172, 2606, 3172))
            addException(ZoneBorders(2605, 3171, 2606, 3171))
            addException(ZoneBorders(2606, 3170, 2606, 3170))
        }
        private val entrance = Location.create(2603, 3155, 0)
        private const val ACTIVE_OPPONENT = "fight-arena:target"
        private const val SAVED_OPPONENT = "/save:fight-arena:target-id"

        private fun target(player: Player) = getAttribute<NPC?>(player, ACTIVE_OPPONENT, null)

        private fun requiredTarget(player: Player): Int = when (getQuestStage(player, Quests.FIGHT_ARENA.questName)) {
            68 -> if (getVarbit(player, FightArena.SERVILS) == 1) NPCs.ARENA_OGRE_270 else 0
            88 -> NPCs.ARENA_SCORPION_271
            89 -> if (getVarbit(player, FightArena.BOUNCER_RELEASED) == 1) NPCs.ARENA_BOUNCER_269 else 0
            else -> 0
        }

        private fun resumeRequired(player: Player): Boolean {
            if (!arena.insideBorder(player)) return false
            if (target(player) != null) return true
            when (requiredTarget(player)) {
                NPCs.ARENA_OGRE_270 -> KhazardOgreNPC.spawnOgre(player)
                NPCs.ARENA_SCORPION_271 -> KhazardScorpionNPC.spawnScorpion(player)
                NPCs.ARENA_BOUNCER_269 -> BouncerNPC.spawnBouncer(player)
                0 -> {
                    if (getQuestStage(player, Quests.FIGHT_ARENA.questName) != 89) return false
                    openDialogue(player, JeremyServilDialogueFile())
                }
                else -> return false
            }
            return true
        }

        private fun returnToArena(player: Player) {
            if (!teleport(player, entrance)) return
            submitWorldPulse(object : Pulse(2, player) {
                override fun pulse(): Boolean {
                    if (!DeathTask.isDead(player)) resumeRequired(player)
                    return true
                }
            })
        }

        fun startFight(player: Player, npc: NPC, delay: Int = 0) {
            if (!player.isActive || DeathTask.isDead(player) || !arena.insideBorder(player) || target(player) != null) return
            setAttribute(player, ACTIVE_OPPONENT, npc)
            setAttribute(player, SAVED_OPPONENT, npc.id)
            npc.isRespawn = false
            npc.isActive = false

            fun spawn() {
                if (target(player) !== npc) return
                if (DeathTask.isDead(player) || !arena.insideBorder(player)) {
                    clearFight(player)
                    return
                }
                npc.init()
                npc.attack(player)
                if (npc.id == NPCs.ARENA_OGRE_270) registerHintIcon(player, npc)
                if (npc.id == NPCs.GENERAL_KHAZZARD_7552) sendChat(npc, "You shall die for your insolence.")
            }

            if (delay == 0) {
                spawn()
            } else {
                submitWorldPulse(object : Pulse(delay, player) {
                    override fun pulse(): Boolean {
                        spawn()
                        return true
                    }
                })
            }
        }

        fun defeated(player: Player, npc: NPC): Boolean {
            if (target(player) !== npc) return false
            detach(player, false)
            return true
        }

        private fun detach(player: Player, logout: Boolean) {
            if (!logout && target(player)?.id == NPCs.ARENA_OGRE_270) clearHintIcon(player)
            removeAttribute(player, ACTIVE_OPPONENT)
            if (!logout) removeAttribute(player, SAVED_OPPONENT)
        }

        fun clearFight(player: Player, logout: Boolean = false) {
            val npc = target(player)
            detach(player, logout)
            if (npc?.isActive == true) npc.clear()
        }
    }

    init {
        Jeremy.init()
        Jeremy.isWalks = false

        General.init()
        General.isWalks = false
    }

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(arena)

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity is Player) clearFight(entity, logout && arena.insideBorder(entity) && !DeathTask.isDead(entity))
    }

    override fun areaDeath(entity: Entity, killer: Entity?): Boolean {
        if (entity is Player) clearFight(entity)
        return false
    }

    override fun login(player: Player) {
        val id = getAttribute(player, SAVED_OPPONENT, 0)
        if (id == 0 && !arena.insideBorder(player)) return
        // Login hooks precede player.init() and quest varp synchronization.
        submitWorldPulse(object : Pulse(1, player) {
            override fun pulse(): Boolean {
                if (target(player) != null || getAttribute(player, SAVED_OPPONENT, 0) != id) return true
                removeAttribute(player, SAVED_OPPONENT)
                if (DeathTask.isDead(player) || !arena.insideBorder(player)) return true
                // Older saves have the quest stage and morphs but no opponent ID.
                if (id == 0 || requiredTarget(player) == id) {
                    resumeRequired(player)
                } else if (getQuestStage(player, Quests.FIGHT_ARENA.questName) == 97 &&
                    (id == NPCs.GENERAL_KHAZZARD_7552 || id == GeneralKhazardNPC.GIANT)) {
                    // Only a session interrupted inside the arena can resume the optional fight.
                    GeneralKhazardNPC.startFight(player, General.location, id)
                }
                return true
            }
        })
    }

    override fun defineListeners() {
        on(ARENA_DOOR, IntType.SCENERY, "open") { player, node ->
            val stage = getQuestStage(player, Quests.FIGHT_ARENA.questName)
            when {
                stage < 68 -> sendNPCDialogue(player, NPCs.ARENA_GUARD3_255, "And where do you think you're going? Only General Khazard decides who fights in the arena. Get out of here.", Chathead.ANNOYED)
                stage < 91 -> sendDialogue(player, "This door appears to be locked.")
                else -> {
                    val destination = if (arena.insideBorder(player)) outsideDoor else insideDoor
                    DoorConfigLoader.forId(ARENA_DOOR)?.let { door ->
                        DoorActionHandler.open(node.asScenery(), null, door.replaceId, -1, false, 3, false)
                    }
                    val travel = ticksToCycles(ceil(player.location.getDistance(destination)).toInt())
                    forceMove(player, player.location, destination, 0, travel)
                }
            }
            return@on true
        }

        // The prisoner and the rescued Jeremy both appear as NPC 7531.
        on(intArrayOf(NPCs.JEREMY_SERVIL_TATTY_7531, NPCs.JEREMY_SERVIL_TIDY_7534), IntType.NPC, "talk-to") { player, npc ->
            if (npc.id == JEREMY_CELL) {
                openDialogue(player, JEREMY_CELL, npc)
            } else if (npc.id != NPCs.JEREMY_SERVIL_264 || !resumeRequired(player)) {
                openDialogue(player, JeremyServilDialogueFile(), npc)
            }
            return@on true
        }

        /*
         * Handles dialogue with General Khazard.
         */

        on(NPCs.GENERAL_KHAZARD_7551, IntType.NPC, "talk-to") { player, npc ->
            openDialogue(player, GeneralKhazardDialogue(), npc)
            return@on true
        }

        /*
         * Handles dialogue with Hengrad (fellow prisoner).
         */

        on(HENGRAD, IntType.NPC, "talk-to") { player, npc ->
            if (getQuestStage(player, Quests.FIGHT_ARENA.questName) !in 72..88) return@on true
            openDialogue(player, HengradDialogue(), npc)
            return@on true
        }

        /*
         * Handles dialogue with the lazy Khazard guard.
         */

        on(lazyGuard, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, ALazyGuardDialogue(), node.asNpc())
            return@on true
        }

        /*
         * Handles borrowing Khazard armor from the stand.
         */

        on(intArrayOf(41498, FULL_ARMOR_STAND, Scenery.SUIT_OF_ARMOUR_41506, Scenery.SUIT_OF_ARMOUR_41507), IntType.SCENERY, "borrow") { player, _ ->
            if (getQuestStage(player, Quests.FIGHT_ARENA.questName) <= 0) return@on true

            val state = getVarbit(player, FightArena.ARMOUR_STAND)
            val takeArmor = (state == FightArena.FULL || state == FightArena.HELMET_MISSING) && !inEquipmentOrInventory(player, ARMOR)
            val takeHelmet = (state == FightArena.FULL || state == FightArena.BODY_MISSING) && !inEquipmentOrInventory(player, HELMET)
            if (!takeArmor && !takeHelmet) {
                sendMessage(player, "The suit of armour is being used.")
                return@on true
            }

            val slots = if (takeArmor && takeHelmet) 2 else 1
            if (freeSlots(player) < slots) {
                sendMessage(player, "You could borrow this suit of armour if you had space in your inventory.")
                return@on true
            }

            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            if (takeArmor) addItem(player, ARMOR)
            if (takeHelmet) addItem(player, HELMET)
            val borrowed = when {
                takeArmor && takeHelmet -> "full suit of armour"
                takeArmor -> "armour"
                else -> "helmet"
            }
            sendMessage(player, "You borrow the $borrowed. It looks like it's just your size.")
            val nextState = when {
                state != FightArena.FULL || (takeArmor && takeHelmet) -> FightArena.EMPTY
                takeArmor -> FightArena.BODY_MISSING
                else -> FightArena.HELMET_MISSING
            }
            FightArena.borrowArmour(player, nextState)
            return@on true
        }

        /*
         * Handles stealing Khazard cell keys from the sleeping guard.
         */

        on(GUARD_WITH_KEYS, IntType.NPC, "steal-keys") { player, node ->
            if (!allInEquipment(player, HELMET, ARMOR)) return@on true
            if (getQuestStage(player, Quests.FIGHT_ARENA.questName) !in 50..67 ||
                getVarbit(player, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627) != 2) return@on true
            if (inEquipmentOrInventory(player, CELL_KEY) || inBank(player, CELL_KEY)) {
                setQuestStage(player, Quests.FIGHT_ARENA.questName, 68)
                if (!inInventory(player, CELL_KEY)) sendMessage(player, "Your Khazard cell keys are in the bank.")
                return@on true
            }
            if (!addItem(player, CELL_KEY)) {
                sendMessage(player, "You need some free inventory space.")
                return@on true
            }
            face(player, node.location.transform(2, 1, 0))
            sendGraphics(Graphics.DREAM_ZEDS_1056, node.location.transform(1, 1, 0))
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            setQuestStage(player, Quests.FIGHT_ARENA.questName, 68)
            sendMessage(player, "You pick up the keys from the table.")
            return@on true
        }

        /*
         * Handles the main gate interaction inside the arena.
         */

        on(MAIN_DOOR, IntType.SCENERY, "open") { player, node ->
            val hasArmour = allInEquipment(player, HELMET, ARMOR)
            when (player.location.y) {
                3171 -> DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                3172 -> if (hasArmour) {
                    openDialogue(player, DoorSupportDialogue(node.asScenery()))
                } else {
                    sendPlayerDialogue(player, "This door appears to be locked.")
                }
            }
            when (player.location.x) {
                2585 -> DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                2584 -> if (hasArmour) {
                    openDialogue(player, DoorSupportDialogue(node.asScenery()))
                } else {
                    sendPlayerDialogue(player, "This door appears to be locked.")
                }
            }
            return@on true
        }

        /*
         * Handles using Khazard cell keys on Jeremy cell door.
         */

        onUseWith(IntType.SCENERY, CELL_KEY, CELL_DOOR_2) { player, _, _ ->
            if (!allInEquipment(player, HELMET, ARMOR)) return@onUseWith true
            when (getQuestStage(player, Quests.FIGHT_ARENA.questName)) {
                68 -> if (getVarbit(player, FightArena.SERVILS) == 1) {
                    returnToArena(player)
                } else {
                    JeremyRescueCutscene(player).start()
                }
                72, 88, 89, 91 -> returnToArena(player)
            }
            return@onUseWith true
        }

        /*
         * Handles using Khazard cell keys on the wrong cell.
         */

        onUseWith(IntType.SCENERY, CELL_KEY, CELL_DOOR_1) { player, _, _ ->
            if (getQuestStage(player, Quests.FIGHT_ARENA.questName) >= 68) {
                sendDialogue(player, "I don't want to attract too much attention by freeing all the prisoners. I need to find Jeremy and he's not in this cell.")
            } else {
                sendMessage(player, "The cell gate is securely locked.")
            }
            return@onUseWith true
        }

        /*
         * Handles attempting to open cell doors without keys.
         */

        on(CELL_DOOR_1, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "the cell gate is securely locked.")
            return@on true
        }
        on(CELL_DOOR_2, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "the cell gate is securely locked.")
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, ARENA_DOOR) { entity, _ ->
            if (arena.insideBorder(entity)) insideDoor else outsideDoor
        }

        /*
         * Handles destination for talking to Jeremy Servil in his cell.
         */

        setDest(IntType.NPC, JEREMY_CELL) { _, _ ->
            return@setDest Location.create(2617, 3167, 0)
        }

        /*
         * Handles destination pathing for fight slave NPCs.
         */

        setDest(IntType.NPC, intArrayOf(FIGHT_SLAVE), "talk-to") { player, node ->
            if (node.id == NPCs.JUSTIN_SERVIL_267) return@setDest node.location
            if (inBorders(player, 2585, 3139, 2605, 3148)) {
                return@setDest Location.create(2595, 3141, 0)
            } else if (inBorders(player, 2616, 3162, 2617, 3165)) {
                return@setDest Location.create(2617, 3163, 0)
            } else {
                return@setDest Location.create(2617, 3159, 0)
            }
        }

        /*
         * Handles destination for Kelvin NPC interaction.
         */

        setDest(IntType.NPC, intArrayOf(KELVIN), "talk-to") { _, _ ->
            return@setDest Location.create(2589, 3141, 0)
        }

        /*
         * Handles destination for Joe NPC interaction.
         */

        setDest(IntType.NPC, intArrayOf(JOE), "talk-to") { _, _ ->
            return@setDest Location.create(2589, 3141, 0)
        }

        /*
         * Approach the keys on the east side of the guard.
         */

        setDest(IntType.NPC, intArrayOf(GUARD_WITH_KEYS), "steal-keys") { _, node ->
            return@setDest node.location.transform(3, 0, 0)
        }
    }
}
