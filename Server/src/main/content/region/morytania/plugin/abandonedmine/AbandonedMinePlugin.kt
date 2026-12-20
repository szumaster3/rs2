package content.region.morytania.plugin.abandonedmine

import core.api.*
import core.api.utils.Vector
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Music
import shared.consts.Scenery

class AbandonedMinePlugin : InteractionListener, MapArea {

    companion object {
        val STAIRS = intArrayOf(Scenery.STAIRS_4919, Scenery.STAIRS_4923, Scenery.STAIRS_4973)
        val LIFT = intArrayOf(Scenery.LIFT_4937, Scenery.LIFT_4938, Scenery.LIFT_4940, Scenery.LIFT_4942)
        val MINE = intArrayOf(Scenery.CART_TUNNEL_4913, Scenery.CART_TUNNEL_4914, Scenery.CART_TUNNEL_4915)
        val EXIT = intArrayOf(Scenery.CART_TUNNEL_4920, Scenery.CART_TUNNEL_4921, Scenery.CART_TUNNEL_20524)
        const val FUNGUS = Items.GLOWING_FUNGUS_4075
        val CRYSTALS = intArrayOf(Scenery.CRYSTAL_OUTCROP_4926, Scenery.CRYSTAL_OUTCROP_4927, Scenery.CRYSTAL_OUTCROP_4928)
        const val CLIMB_OVER_ANIMATION = Animations.HUMAN_WALK_STYLE_839
        val CLIMB_OVER_DURATION = animationCycles(Animations.HUMAN_WALK_STYLE_839)
    }

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(
        ZoneBorders.forRegion(10822),
        ZoneBorders.forRegion(11077),
        ZoneBorders.forRegion(11078),
        ZoneBorders.forRegion(11079),
        ZoneBorders.forRegion(10821),
    )

    override fun areaEnter(entity: Entity) {
        super.areaEnter(entity)
        if (entity is Player) {
            val player = entity.asPlayer()

            val musicPlayer = player.musicPlayer

            if (!musicPlayer.hasUnlocked(Music.SPOOKY2_11)) {
                musicPlayer.unlock(Music.SPOOKY2_11)
            }

            when (player.location.getRegionId()) {
                11079 -> if (!musicPlayer.hasUnlocked(Music.DEEP_DOWN_278)) {
                    musicPlayer.unlock(Music.DEEP_DOWN_278)
                }

                11078 -> if (!musicPlayer.hasUnlocked(Music.CHAMBER_282)) {
                    musicPlayer.unlock(Music.CHAMBER_282)
                }
            }
        }
    }

    override fun defineListeners() {
        on(Scenery.MINE_CART_4918, IntType.SCENERY, "climb-over") { player, node ->

            val playerLocation = player.location
            val direction = Vector.betweenLocs(player.location, node.location).toDirection()
            val destination = player.location.transform(direction, 2)

            stopWalk(player)
            queueScript(player, 1, QueueStrength.SOFT) { _ ->
                forceMove(
                    player = player,
                    start = playerLocation,
                    dest = destination,
                    startArrive = 0,
                    destArrive = CLIMB_OVER_DURATION,
                    dir = direction,
                    anim = CLIMB_OVER_ANIMATION,
                )
                rewardXP(player, Skills.AGILITY, 1.0)
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(FUNGUS, IntType.ITEM, "drop") { player, node ->
            if (removeItemFromSlot(player, node.asItem())) {
                addItemOrDrop(player, Items.ASHES_592)
                sendMessage(player, "When you drop the fungus it crumbles mysteriously into dust.")
            }
            return@on true
        }

        on(Scenery.MINE_CART_4974, IntType.SCENERY, "search") { player, _ ->
            sendDialogue(player, "The minecart is empty, apart from a few spiders. Yuk!")
            return@on true
        }

        on(CRYSTALS, IntType.SCENERY, "Cut") { player, _ ->
            if (!inInventory(player, Items.CHISEL_1755)) {
                sendMessage(player, "You don't have anything suitable for cutting the crystals.")
                return@on true
            }

            if (freeSlots(player) == 0) {
                sendMessage(player, "You don't have enough inventory space to hold the crystal.")
                return@on true
            }
            sendMessage(player, "You cut a shard from the crystal.")
            addItem(player, Items.SALVE_SHARD_4082)
            return@on true
        }

        on(STAIRS, IntType.SCENERY, "walk-up", "walk-down") { player, _ ->
            val option = getUsedOption(player)
            when (option) {
                "walk-up" -> {
                    crumbleFungus(player)
                    teleport(player, Location.create(3453, 3242, 0))
                }
                else -> teleport(player, Location.create(2791, 4592, 0))
            }
        }

        on(LIFT, IntType.SCENERY, "go-up", "go-down") { player, _ ->
            val option = getUsedOption(player)
            val origin = player.location
            if (option == "go-down") {
                submitWorldPulse(
                    object : Pulse(1, player) {
                        var count = 0

                        override fun pulse(): Boolean {
                            if (!player.isActive || player.session?.isActive != true || (count <= 1 && player.location != origin)) return true
                            when (count++) {
                                0 -> {
                                    sendMessage(player, "The lift descends further into the mines...")
                                    faceLocation(player, Location(player.location.x, player.location.y - 4, 0))
                                }

                                1 -> {
                                    teleport(player, Location(2725, 4456, 0))
                                    animate(player, Animations.HUMAN_WADING_READY_777)
                                }

                                2 -> {
                                    sendMessage(
                                        player,
                                        "...plunging you straight into the middle of a chamber flooded with water.",
                                    )
                                    faceLocation(player, Location(player.location.x, player.location.y - 4, -1))
                                    return true
                                }
                            }
                            return false
                        }
                    },
                )
            } else {
                submitWorldPulse(
                    object : Pulse(1, player) {
                        var count = 0

                        override fun pulse(): Boolean {
                            if (!player.isActive || player.session?.isActive != true || !player.location.withinDistance(origin, 5)) return true
                            when (count++) {
                                0 -> forceWalk(player, player.location.transform(0, 4, 0), "direct")
                                4 -> {
                                    animate(player, Animations.HUMAN_WADING_776)
                                    teleport(player, Location(2807, 4493, 0))
                                    faceLocation(player, Location(player.location.x, player.location.y - 4, -1))
                                    return true
                                }
                            }
                            return false
                        }
                    },
                )
            }
            return@on true
        }

        on(MINE, IntType.SCENERY, "crawl-down") { player, node ->
            val entrance = when (node.id) {
                Scenery.CART_TUNNEL_4913 -> Location.create(3436, 9637, 0)
                Scenery.CART_TUNNEL_4914 -> Location.create(3405, 9631, 0)
                Scenery.CART_TUNNEL_4915 -> Location.create(3409, 9623, 0)
                else -> null
            }

            if (node.id == 4915 && player.location != Location.create(
                    3428, 3225, 0
                ) || (node.id == 4914 && player.location != Location.create(
                    3429, 3233, 0
                ) || (node.id == 4913 && player.location != Location.create(3441, 3232, 0)))
            ) {
                return@on false
            }

            lock(player, 3)
            animate(player, Animations.HUMAN_LONGCRAWL_2796)
            stopWalk(player)
            queueScript(player, 3, QueueStrength.SOFT) {
                entrance?.let {
                    teleport(player, it)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(EXIT, IntType.SCENERY, "crawl-through") { player, node ->
            val exit = when (node.id) {
                Scenery.CART_TUNNEL_4920 -> Location.create(3441, 3232, 0)
                Scenery.CART_TUNNEL_4921 -> Location.create(3429, 3233, 0)
                Scenery.CART_TUNNEL_20524 -> Location.create(3428, 3225, 0)
                else -> null
            }
            stopWalk(player)
            lock(player, 3)
            animate(player, Animations.HUMAN_LONGCRAWL_2796)
            queueScript(player, 3, QueueStrength.SOFT) {
                exit?.let {
                    crumbleFungus(player)
                    teleport(player, it)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }
    }

    private fun crumbleFungus(player: Player) {
        if (inInventory(player, FUNGUS) && removeAll(player, FUNGUS)) {
            addItemOrDrop(player, Items.ASHES_592)
            sendMessage(player, "The fungus you are carrying crumbles to dust.")
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, intArrayOf(Scenery.CART_TUNNEL_4913), "crawl-down") { _, _ -> Location(3441, 3232, 0) }
        setDest(IntType.SCENERY, intArrayOf(Scenery.CART_TUNNEL_4914), "crawl-down") { _, _ -> Location(3429, 3233, 0) }
        setDest(IntType.SCENERY, intArrayOf(Scenery.CART_TUNNEL_4915), "crawl-down") { _, _ -> Location(3428, 3225, 0) }
    }
}
