package content.global.skill.agility.courses.penguin

import content.data.Quests
import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.tools.cyclesToTicks
import shared.consts.Graphics
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class PenguinCourseListener : InteractionListener, MapArea {
    private val suits = intArrayOf(Items.CLOCKWORK_SUIT_10595, Items.CLOCKWORK_SUIT_10596)
    private val larry = intArrayOf(NPCs.PENG_LARRY_ICE_5426, NPCs.PENG_LARRY_ZOO_5424)

    override fun defineAreaBorders() = arrayOf(
        ZoneBorders(2624, 3968, 2687, 4095),
        ZoneBorders(2584, 3256, 2604, 3280),
    )

    private fun changeSuit(player: Player) {
        val removing = player.appearance.npcId == NPCs.PENG_SUIT_NPC_5446
        if (!removing) {
            when {
                player.appearance.isNpc -> return sendMessage(player, "You can't change into a penguin right now.")
                !hasRequirement(player, Quests.COLD_WAR.questName) -> return
                !anyInInventory(player, *suits) -> return sendMessage(player, "Bring Larry a clockwork suit so he can shrink you into it.")
                player.equipment.get(EquipmentContainer.SLOT_CAPE) != null ||
                    player.equipment.get(EquipmentContainer.SLOT_WEAPON) != null ||
                    player.equipment.get(EquipmentContainer.SLOT_SHIELD) != null ->
                    return sendMessage(player, "Take off your cape and free both hands before getting into the suit.")
            }
        }
        val origin = player.location
        val animation = if (removing) Animations.PENG_HUMAN_DETRANSMOGRIFY_5716 else Animations.PENG_HUMAN_TRANSMOGRIFY_5714
        val effect = if (removing) Graphics.PENG_DETRANSMOGRIFY_1016 else Graphics.PENG_TRANSMOGRIFY_1015
        val duration = cyclesToTicks(animationCycles(animation))
        lock(player, duration)
        if (removing) removeSuit(player)
        visualize(player, animation, effect)
        runTask(player, duration) {
            if (!AgilityHandler.alive(player) || player.location != origin || player.appearance.isNpc) return@runTask
            if (removing) {
                sendMessage(player, "You return to your normal size.")
            } else if (anyInInventory(player, *suits)) {
                player.appearance.transformNPC(NPCs.PENG_SUIT_NPC_5446)
                sendMessage(player, "Larry shrinks you into the clockwork suit.")
            }
        }
    }

    private fun removeSuit(player: Player) {
        if (player.appearance.npcId != NPCs.PENG_SUIT_NPC_5446) return
        player.appearance.transformNPC(-1)
        (player.getExtension<AgilityCourse>(AgilityCourse::class.java) as? PenguinCourse)?.reset()
    }

    override fun defineListeners() {
        on(larry, IntType.NPC, "tuxedo-time") { player, _ ->
            changeSuit(player)
            true
        }
        onUseWith(IntType.NPC, suits, *larry) { player, _, _ ->
            changeSuit(player)
            true
        }
        on(NPCs.PENG_LARRY_ICE_5426, IntType.NPC, "talk-to") { player, _ ->
            val suited = player.appearance.npcId == NPCs.PENG_SUIT_NPC_5446
            sendOptions(player, "Larry", if (suited) "I'd like to get out of the suit." else "Can you shrink me into my suit?",
                "Where's the agility course?", "Never mind.")
            addDialogueAction(player) { _, button ->
                closeDialogue(player)
                when (button) {
                    2 -> changeSuit(player)
                    3 -> sendNPCDialogue(player, NPCs.PENG_LARRY_ICE_5426,
                        "Wear the suit and investigate the avalanche north of here. Look for the instructor inside.")
                }
            }
            true
        }
        on(NPCs.PENG_LARRY_ICE_5426, IntType.NPC, "travel") { player, _ ->
            removeSuit(player)
            FremennikBoat.sail(player, Travel.ICEBERG_TO_RELLEKKA)
            true
        }
        on(NPCs.PENG_AGILITY_INSTRUCTOR_5447, IntType.NPC, "talk-to") { player, _ ->
            if (PenguinCourse.canTrain(player)) {
                sendNPCDialogue(player, NPCs.PENG_AGILITY_INSTRUCTOR_5447,
                    "Dive in and climb onto the platform. Hop across the stones, tread softly under the icicles and cross the ice. Finish at the gate.")
            }
            true
        }

        on(Scenery.AVALANCHE_21158, IntType.SCENERY, "investigate") { player, _ ->
            if (PenguinCourse.canTrain(player)) {
                sendMessage(player, "You squeeze through a gap in the avalanche.")
                teleport(player, Location(2643, 4033, 1))
            }
            return@on true
        }
        on(Scenery.DOOR_21170, IntType.SCENERY, "open") { player, _ ->
            teleport(player, Location(2638, 4010, 1))
            return@on true
        }
        on(Scenery.ICE_STEPS_21095, IntType.SCENERY, "climb") { player, _ ->
            teleport(player, Location(2637, 4054, 1))
            return@on true
        }
    }

    override fun entityStep(entity: Entity, location: Location, lastLocation: Location) {
        if (entity !is Player || entity.appearance.npcId != NPCs.PENG_SUIT_NPC_5446 || entity.locks.isMovementLocked()) return
        when {
            location == PenguinCourse.entry -> {
                entity.walkingQueue.reset()
                if (!PenguinCourse.canTrain(entity)) return
                sendMessage(entity, "You dive into the icy water.")
                teleport(entity, Location(2634, 4054, 0))
            }
            PenguinCourse.icicles.any { location in it } -> {
                entity.walkingQueue.reset()
                animate(entity, Animations.PENG_ICICLE_WALK_FAIL_5702)
                sendMessage(entity, "An icicle falls on you! Try treading softly.")
                impact(entity, 1)
                teleport(entity, lastLocation)
            }
        }
    }

    override fun areaDeath(entity: Entity, killer: Entity?): Boolean {
        if (entity is Player) removeSuit(entity)
        return false
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity !is Player || entity.appearance.npcId != NPCs.PENG_SUIT_NPC_5446) return
        if (logout && entity.location.y >= 4032) entity.location = Location(2638, 4010, 1)
        removeSuit(entity)
    }
}
