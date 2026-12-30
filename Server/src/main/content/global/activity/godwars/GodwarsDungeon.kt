package content.global.activity.godwars

import core.api.*
import core.game.component.Component
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.global.action.DoorActionHandler
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items

/**
 * Handles the God Wars Dungeon area and its interactions.
 * @author Emperor (original GodwarsMapzone)
 * @author Emperor (original GodwarsMapzone.GodWarsFaction)
 */
class GodwarsDungeon : MapArea, InteractionListener {

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(
        ZoneBorders(2816, 5248, 2943, 5375),
    )

    override fun getRestrictions(): Array<ZoneRestriction> = arrayOf(
        ZoneRestriction.RANDOM_EVENTS, ZoneRestriction.CANNON,
    )

    override fun areaEnter(entity: Entity) {
        if (entity !is Player) return
        openKillCountOverlay(entity, killCountOverlay(entity))
        if (entity.details.rights == Rights.ADMINISTRATOR) {
            for (faction in GodWarsFaction.values()) {
                GodWarsFaction.increaseKillCount(entity, faction, 40)
            }
        }
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (logout) {
            entity.location = getAttribute(entity, "cross_bridge_loc", entity.location)
        } else if (entity is Player) {
            entity.interfaceManager.closeOverlay()
            GodWarsFaction.clearKillCounts(entity)
            entity.removeAttribute("gwd:altar-recharge")
        }
    }

    override fun areaDeath(entity: Entity, killer: Entity?): Boolean {
        if (entity is NPC && killer is Player) {
            GodWarsFaction.increaseKillCount(killer, GodWarsFaction.forId(entity.id), 1)
        }
        return false
    }

    override fun areaLocationUpdate(entity: Entity, lastLocation: Location) {
        if (entity !is Player) return
        val componentId = killCountOverlay(entity)
        if (entity.interfaceManager.overlay?.id != componentId) {
            openKillCountOverlay(entity, componentId)
        }
    }

    override fun defineListeners() {

        for ((id, altar) in ALTARS) {
            on(id, IntType.SCENERY, "pray-at") { player, _ ->
                if (!inZone(player, ZONE_NAME)) return@on false
                if (getAttribute(player, "gwd:altar-recharge", 0L) > System.currentTimeMillis()) {
                    sendMessage(player, "The gods blessed you recently - this time they ignore your prayers.")
                    return@on true
                }
                if (player.inCombat()) {
                    sendMessage(player, "You can't use the altar while in combat.")
                    return@on true
                }
                if (player.skills.prayerPoints >= getStatLevel(player, Skills.PRAYER)) {
                    sendMessage(player, "You already have full Prayer points.")
                    return@on true
                }
                player.lock(2)
                val total = player.skills.getStaticLevel(Skills.PRAYER) + GodWarsFaction.getProtectionItemAmount(player, altar.first.getGod())
                player.animate(Animation(Animations.HUMAN_PRAY_645))
                player.skills.decrementPrayerPoints(player.skills.prayerPoints - total)
                sendMessage(player, "You recharge your Prayer points.")
                setAttribute(player, "/save:gwd:altar-recharge", System.currentTimeMillis() + 600_000L)
                return@on true
            }
            on(id, IntType.SCENERY, "teleport") { player, _ ->
                if (!inZone(player, ZONE_NAME)) return@on false
                player.properties.teleportLocation = altar.second
                return@on true
            }
        }

        on(shared.consts.Scenery.ROPE_26293, IntType.SCENERY, "climb") { player, _ ->
            if (!inZone(player, ZONE_NAME)) return@on false
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2915, 3746, 0))
            return@on true
        }

        on(intArrayOf(shared.consts.Scenery.ROCK_26295, shared.consts.Scenery.ROCK_26299), IntType.SCENERY, "climb-down") { player, node ->
            if (!inZone(player, ZONE_NAME)) return@on false
            val destination = if (node.id == 26295) Location.create(2915, 5300, 1) else Location.create(2919, 5274, 0)
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), destination)
            return@on true
        }

        on(intArrayOf(shared.consts.Scenery.ROCK_26296, shared.consts.Scenery.ROCK_26300), IntType.SCENERY, "tie-rope") { player, node ->
            if (!inZone(player, ZONE_NAME)) return@on false
            if (getStatLevel(player, Skills.AGILITY) < 70) {
                sendMessage(player, "You need an agility level of 70 to enter here.")
                return@on true
            }
            if (!removeItem(player, Items.ROPE_954)) {
                sendMessage(player, "You don't have a rope to tie on this rock.")
                return@on true
            }
            setRopeSetting(player, if (node.id == 26296) 1 else 2)
            return@on true
        }

        on(shared.consts.Scenery.ROPE_26297, IntType.SCENERY, "climb-up") { player, node ->
            if (!inZone(player, ZONE_NAME)) return@on false
            val destination = if (node.location.y == 5300) Location.create(2912, 5300, 2) else Location.create(2920, 5276, 1)
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), destination)
            return@on true
        }

        on(shared.consts.Scenery.BIG_DOOR_26384, IntType.SCENERY, "bang") { player, node ->
            if (getStatLevel(player, Skills.STRENGTH) < 70) {
                sendMessage(player, "You need a Strength level of 70 to enter here.")
                return@on true
            }

            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendMessage(player, "You need a hammer to bang on the door.")
                return@on true
            }

            val scenery = node.asScenery()
            val animation = Animation(Animations.GODWARS_HAMMER_GONG_7002)
            val animDelay = animationDuration(animation)

            queueScript(player, 1, QueueStrength.SOFT) { stage ->
                when (stage) {
                    0 -> {
                        if (!finishedMoving(player)) {
                            return@queueScript keepRunning(player)
                        }

                        face(player, scenery)
                        lock(player, animDelay)
                        sendMessage(player, "You bang on the big door.")
                        animate(player, Animations.GODWARS_HAMMER_GONG_7002)

                        return@queueScript delayScript(player, animDelay)
                    }

                    1 -> {
                        DoorActionHandler.handleDoor(player, scenery)
                        return@queueScript stopExecuting(player)
                    }

                    else -> return@queueScript stopExecuting(player)
                }
            }

            return@on true
        }

        on(shared.consts.Scenery.ICE_BRIDGE_26439, IntType.SCENERY, "climb-off") { player, node ->
            if (!inZone(player, ZONE_NAME)) return@on false
            val scenery = node.asScenery()
            if (getStatLevel(player, Skills.HITPOINTS) < 70) {
                sendMessage(player, "You need 70 Hitpoints to cross this bridge.")
                return@on true
            }
            player.lock(7)
            GameWorld.Pulser.submit(object : Pulse(1, player) {
                override fun pulse(): Boolean {
                    player.visualize(Animation.create(Animations.GODWARS_HUMAN_SWIM_DOUBLE_6988), Graphics.create(shared.consts.Graphics.WATERSPLASH_1_68))
                    val diffY = if (scenery.location.y == 5344) -2 else 2
                    player.properties.teleportLocation = player.location.transform(0, diffY, 0)
                    player.interfaceManager.openOverlay(Component(115))
                    setAttribute(player, "cross_bridge_loc", player.location)
                    GameWorld.Pulser.submit(object : Pulse(1, player) {
                        private var counter = 0

                        override fun pulse(): Boolean {
                            when (counter++) {
                                4 -> {
                                    player.properties.teleportLocation = if (scenery.location.y == 5333) Location.create(2885, 5345, 2) else Location.create(2885, 5332, 2)
                                    player.direction = Direction.get((player.direction.toInteger() + 2) % 4)
                                }
                                5 -> {
                                    setMinimapState(player, 0)
                                    player.interfaceManager.close()
                                    removeAttribute(player, "cross_bridge_loc")
                                    sendMessage(player, "Dripping, you climb out of the water.")
                                    if (player.location.y > 5340) {
                                        player.skills.decrementPrayerPoints(100.0)
                                        sendMessage(player, "The extreme evil of this area leaves your Prayer drained.")
                                    }
                                    return true
                                }
                            }
                            return false
                        }
                    })
                    return true
                }
            })
            return@on true
        }
    }

    /**
     * Sets the persistent rope setting.
     */
    private fun setRopeSetting(player: Player, setting: Int) {
        setVarbit(player, if (setting == 1) 3933 else 3934, 1, true)
        GodWarsFaction.refreshKillCounts(player)
    }

    private fun killCountOverlay(player: Player): Int {
        val resizable = player.interfaceManager.isResizable
        if (ZAMORAK_FORTRESS.insideBorder(player.location.x, player.location.y)) {
            return if (resizable) 598 else Components.GODWARS_OVERLAY_DARKNESS1_599
        }
        return if (resizable) 597 else Components.GODWARS_OVERLAY_601
    }

    private fun openKillCountOverlay(player: Player, componentId: Int) {
        GodWarsFaction.refreshKillCounts(player)
        openOverlay(player, componentId)
    }

    private companion object {
        const val ZONE_NAME = "GodwarsDungeon"

        val ALTARS = mapOf(
            shared.consts.Scenery.ZAMORAK_ALTAR_26286   to (GodWarsFaction.ZAMORAK   to Location.create(2925, 5332, 2)),
            shared.consts.Scenery.SARADOMIN_ALTAR_26287 to (GodWarsFaction.SARADOMIN to Location.create(2908, 5265, 0)),
            shared.consts.Scenery.ARMADYL_ALTAR_26288   to (GodWarsFaction.ARMADYL   to Location.create(2839, 5295, 2)),
            shared.consts.Scenery.BANDOS_ALTAR_26289    to (GodWarsFaction.BANDOS    to Location.create(2863, 5354, 2)),
        )
        val ZAMORAK_FORTRESS = ZoneBorders(2880, 5317, 2944, 5362).apply {
            addException(ZoneBorders(2880, 5317, 2904, 5338))
        }
    }
}
