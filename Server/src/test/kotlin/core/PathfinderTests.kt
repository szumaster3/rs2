package core

import TestUtils
//import content.global.skill.gathering.GatheringPlugin
import content.global.skill.gather.woodcutting.WoodcuttingPlugin
import core.api.log
import core.cache.def.impl.NPCDefinition
import core.game.interaction.*
import core.game.node.Node
import core.game.node.entity.impl.PulseType
import core.game.node.entity.npc.NPC
import core.game.node.entity.skill.Skills
import core.game.system.timer.impl.SkillRestore
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.repository.Repository
import core.game.system.config.NPCConfigParser
import core.plugin.Plugin
import core.tools.Log
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class PathfinderTests {
    companion object {
        init {
            TestUtils.preTestSetup()
            //GatheringPlugin().defineListeners()
            WoodcuttingPlugin().defineListeners()
        }

        val NPC_TEST_LOC = ServerConstants.HOME_LOCATION!!.transform(2, 10, 0)
    }

    @Test fun getOccupiedTilesShouldReturnCorrectSetOfTilesThatAnObjectOccupiesAtAllRotations() {
        // clay fireplace - 13609 - sizex: 1, sizey: 2
        val scenery = Scenery(13609, Location.create(50, 50, 0))

        scenery.rotation = 0
        val occupiedAt0 = scenery.occupiedTiles.toTypedArray()
        Assertions.assertArrayEquals(arrayOf(Location.create(50, 50), Location.create(50, 51)), occupiedAt0)

        scenery.rotation = 1
        val occupiedAt1 = scenery.occupiedTiles.toTypedArray()
        Assertions.assertArrayEquals(arrayOf(Location.create(50, 50), Location.create(51, 50)), occupiedAt1)

        scenery.rotation = 2
        val occupiedAt2 = scenery.occupiedTiles.toTypedArray()
        Assertions.assertArrayEquals(arrayOf(Location.create(50, 50), Location.create(50, 49)), occupiedAt2)

        scenery.rotation = 3
        val occupiedAt3 = scenery.occupiedTiles.toTypedArray()
        Assertions.assertArrayEquals(arrayOf(Location.create(50, 50), Location.create(49, 50)), occupiedAt3)
    }

    @Test fun movementPulseShouldStopEarlyIfNextToATileOccupiedByTargetObject() {
        val start = Location.create(2731, 3481)
        val dest = RegionManager.getObject(0, 2720, 3475, 1307)
        val p = TestUtils.getMockPlayer("treefindtest")
        p.location = start
        p.init()

        Assertions.assertEquals(true, InteractionListeners.run(1307, IntType.SCENERY, "chop-down", p, dest!!))
        TestUtils.advanceTicks(20, false)
        Assertions.assertEquals(Location.create(2722, 3475, 0), p.location)
    }

    @Test fun movementInteractionShouldTrigger() {
        val npc = NPC.create(0, NPC_TEST_LOC)
        npc.init()

        var intListenerRan = false
        InteractionListeners.add(
            0,
            IntType.NPC.ordinal,
            arrayOf("testoptlistener"),
            method = { player: Player, node: Node ->
                intListenerRan = true
                return@add true
            },
        )

        var pluginRan = false
        val option = Option("testoption", 4)
        val option2 = Option("testoptlistener", 0)
        val testHandler =
            object : OptionHandler() {
                override fun newInstance(arg: Any?): Plugin<Any> {
                    NPCDefinition.forId(0).handlers["option:testoption"] = this
                    return this
                }

                override fun handle(
                    player: Player?,
                    node: Node?,
                    option: String?,
                ): Boolean {
                    pluginRan = true
                    return true
                }
            }
        testHandler.newInstance(null)
        npc.interaction.set(option)
        npc.interaction.set(option2)
        option.handler = testHandler

        TestUtils.getMockPlayer("interactionTest").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            TestUtils.simulateInteraction(p, npc, 0)
            TestUtils.advanceTicks(10, false)
            Assertions.assertEquals(true, intListenerRan)
            p.location = ServerConstants.HOME_LOCATION
            TestUtils.simulateInteraction(p, npc, 4)
            TestUtils.advanceTicks(10, false)
            Assertions.assertEquals(true, pluginRan)
        }
    }

    @Test fun entityMovingToStationaryNPCShouldNotIdleIndefinitely() {
        TestUtils.getMockPlayer("idlenpcdest").use { p ->
            val startLoc = ServerConstants.HOME_LOCATION
            p.location = startLoc
            val npc = NPC.create(0, NPC_TEST_LOC)
            npc.isNeverWalks = true
            npc.init()
            GameWorld.Pulser.submit(
                object : MovementPulse(p, npc) {
                    override fun pulse(): Boolean = true
                },
            )
            TestUtils.advanceTicks(10, false)
            Assertions.assertNotEquals(startLoc, p.location)
        }
    }

    @Test fun entityTargetMovementPulseShouldNotStopOnSameTileAsEntity() {
        TestUtils.getMockPlayer("entitystoptest").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            val npc = NPC.create(0, NPC_TEST_LOC)
            npc.isNeverWalks = true
            npc.init()
            GameWorld.Pulser.submit(
                object : MovementPulse(p, npc) {
                    override fun pulse(): Boolean = true
                },
            )
            TestUtils.advanceTicks(10, false)
            Assertions.assertNotEquals(p.location, npc.location)
            Assertions.assertEquals(1.0, p.location.getDistance(npc.location))
        }
    }

    @Test fun entityTargetMovementPulseWithExplicitParamsShouldNotStopOnSameTile() {
        TestUtils.getMockPlayer("entitystoptest2").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            val npc = NPC.create(0, NPC_TEST_LOC)
            npc.isNeverWalks = true
            npc.init()
            GameWorld.Pulser.submit(
                object : MovementPulse(p, npc, DestinationFlag.ENTITY) {
                    override fun pulse(): Boolean = true
                },
            )
            TestUtils.advanceTicks(10, false)
            Assertions.assertNotEquals(p.location, npc.location)
            Assertions.assertEquals(1.0, p.location.getDistance(npc.location))
        }
    }

    @Test fun doubleMovementPulseToEntityShouldNotStopOnSameTile() {
        TestUtils.getMockPlayer("entitystoptest3").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            val npc = NPC.create(0, NPC_TEST_LOC)
            npc.isNeverWalks = true
            npc.init()
            p.pulseManager.run(
                object : MovementPulse(p, npc) {
                    override fun pulse(): Boolean = true
                },
            )
            p.pulseManager.run(
                object : MovementPulse(p, npc) {
                    override fun pulse(): Boolean = true
                },
                PulseType.STANDARD,
            )
            TestUtils.advanceTicks(10, false)
            Assertions.assertNotEquals(ServerConstants.HOME_LOCATION, p.location)
            Assertions.assertNotEquals(p.location, npc.location)
            Assertions.assertEquals(1.0, p.location.getDistance(npc.location))
        }
    }

    @Test fun simulatedInteractionPacketWithMovementFromPluginShouldNotEndOnSameTile() {
        val testHandler =
            object : OptionHandler() {
                override fun newInstance(arg: Any?): Plugin<Any> {
                    NPCDefinition.forId(0).handlers["option:testoption"] = this
                    return this
                }

                override fun handle(
                    player: Player?,
                    node: Node?,
                    option: String?,
                ): Boolean {
                    log(this::class.java, Log.ERR, "Interaction triggered")
                    return true
                }
            }
        testHandler.newInstance(null)
        val npc = NPC.create(0, NPC_TEST_LOC)
        val option = Option("testoption", 4)
        npc.interaction.set(option)
        option.handler = testHandler

        TestUtils.getMockPlayer("entitystoptest4").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            npc.isNeverWalks = true
            npc.init()
            TestUtils.simulateInteraction(p, npc, 4)
            TestUtils.advanceTicks(20, false)
            Assertions.assertNotEquals(ServerConstants.HOME_LOCATION, p.location)
            Assertions.assertNotEquals(p.location, npc.location)
            Assertions.assertEquals(1.0, p.location.getDistance(npc.location))
        }
    }

    @Test fun simulatedInteractionPacketWithMovementFromListenerShouldNotEndOnSameTile() {
        val npc = NPC.create(0, NPC_TEST_LOC)
        npc.isNeverWalks = true
        npc.init()

        InteractionListeners.add(
            0,
            IntType.NPC.ordinal,
            arrayOf("testoptlistener2"),
            method = { player: Player, node: Node ->
                return@add true
            },
        )
        val opt = Option("testoptlistener2", 1)
        npc.interaction.set(opt)

        TestUtils.getMockPlayer("entitystoptest5").use { p ->
            p.location = ServerConstants.HOME_LOCATION
            TestUtils.simulateInteraction(p, npc, 1)
            TestUtils.advanceTicks(20, false)
            Assertions.assertNotEquals(ServerConstants.HOME_LOCATION, p.location)
            Assertions.assertNotEquals(p.location, npc.location)
            Assertions.assertEquals(1.0, p.location.getDistance(npc.location))
        }
    }

    @Test fun npcShouldReliablyReturnToSpawnLocationIfTooFar() {
        val home = requireNotNull(ServerConstants.HOME_LOCATION)
        TestUtils.getMockPlayer("areatest").use { p ->
            p.location = home
            val npc = NPC(1, Location.create(3240, 3226, 0))
            npc.init()
            try {
                npc.isWalks = true
                npc.isNeverWalks = false
                npc.walkRadius = 5
                npc.combatRange = 7
                npc.properties.spawnLocation = home
                Assertions.assertTrue(npc.viewport.region!!.isActive)
                TestUtils.advanceTicks(5, false)
                Assertions.assertEquals(true, npc.getAttribute("return-to-spawn", false))
                TestUtils.advanceTicks(50, false)
                Assertions.assertEquals(true, npc.location.getDistance(home) <= 9)
            } finally {
                npc.clear()
            }
        }
    }

    @Test fun npcShouldReliablyReturnToSpawnEvenIfRegionUnloaded() {
        val home = requireNotNull(ServerConstants.HOME_LOCATION)
        val p = TestUtils.getMockPlayer("areaunloadtest")
        val npc = NPC(1, Location.create(3240, 3226, 0))
        try {
            p.location = home
            npc.init()
            npc.isWalks = true
            npc.isNeverWalks = false
            npc.walkRadius = 5
            npc.combatRange = 7
            npc.properties.spawnLocation = home
            Assertions.assertTrue(npc.viewport.region!!.isActive)
            TestUtils.advanceTicks(3, false)
            Assertions.assertEquals(true, npc.getAttribute("return-to-spawn", false))
            p.close()
            val beforeUnload = npc.location
            val health = npc.skills.lifepoints
            RegionManager.forId(npc.location.regionId).flagInactive(true)
            Assertions.assertEquals(beforeUnload, npc.location)
            Assertions.assertEquals(health, npc.skills.lifepoints)
            TestUtils.advanceTicks(50, false)
            Assertions.assertEquals(false, npc.getAttribute("return-to-spawn", false))
            Assertions.assertEquals(true, npc.location.getDistance(home) <= 5)
            Assertions.assertEquals(npc.location.regionId, npc.viewport.region!!.id)
            Assertions.assertFalse(npc.locks.isMovementLocked())
        } finally {
            if (npc.viewport.region != null) npc.clear()
            if (p.isActive) p.close()
        }
    }

    @Test fun npcShouldUpdateRegionMembershipAfterOffscreenTeleport() {
        val spawn = requireNotNull(ServerConstants.HOME_LOCATION)
        val npc = NPC(1, spawn)
        npc.init()
        try {
            npc.isNeverWalks = true
            npc.isWalks = false
            val previous = requireNotNull(npc.viewport.currentPlane)
            val destination = spawn.transform(64, 0, 1)
            npc.teleport(destination)
            TestUtils.advanceTicks(2, false)
            val current = requireNotNull(npc.viewport.currentPlane)
            Assertions.assertEquals(destination, npc.location)
            Assertions.assertEquals(destination.regionId, current.region.id)
            Assertions.assertEquals(destination.z, current.plane)
            Assertions.assertFalse(previous.getNpcs().contains(npc))
            Assertions.assertTrue(current.getNpcs().contains(npc))
        } finally {
            npc.clear()
        }
    }

    @Test fun npcCombatRangeShouldNotDependOnWanderingRadius() {
        val spawn = requireNotNull(ServerConstants.HOME_LOCATION)
        val npc = NPC(1, spawn)
        val target = NPC(1, spawn.transform(6, 0, 0))
        npc.properties.spawnLocation = spawn
        npc.combatRange = 5
        npc.properties.combatPulse.style = core.game.node.entity.combat.CombatStyle.MELEE
        npc.walkRadius = 3
        Assertions.assertTrue(npc.canPursue(target))
        npc.walkRadius = 64
        Assertions.assertEquals(5, npc.combatRange)
        Assertions.assertTrue(npc.canPursue(target))
        target.location = spawn.transform(7, 0, 0)
        Assertions.assertFalse(npc.canPursue(target))
    }

    @Test fun npcHealthShouldRegenerateGraduallyOutsideCombat() {
        val spawn = Location.create(2800, 3400, 0)
        val region = RegionManager.forId(spawn.regionId)
        val npc = NPC(1, spawn)
        val attacker = NPC(1, spawn.transform(1, 0, 0))
        npc.init()
        try {
            npc.isNeverWalks = true
            npc.isWalks = false
            npc.combatRange = 0
            npc.skills.setStaticLevel(Skills.HITPOINTS, 20)
            npc.skills.lifepoints = 10
            val rate = npc.definition.getConfiguration(NPCConfigParser.REGEN_RATE, 25).coerceAtLeast(1)
            val timer = npc.timers.getTimer<SkillRestore>() ?: SkillRestore().also { npc.timers.registerTimer(it) }
            region.flagInactive(true)
            Assertions.assertFalse(region.isActive)
            Assertions.assertFalse(Repository.renderableNpcs.contains(npc))

            // TimerManager activates newly registered timers at the end of the first tick.
            TestUtils.advanceTicks(1, false)
            timer.ticksSinceLastRestore[Skills.HITPOINTS] = 0
            val tick = GameWorld.ticks
            attacker.properties.combatPulse.setCombatFlags(npc)
            Assertions.assertEquals(tick, attacker.properties.combatPulse.lastSentAttack)
            Assertions.assertEquals(tick, npc.properties.combatPulse.lastReceivedAttack)
            TestUtils.advanceTicks(8, false)
            Assertions.assertEquals(tick + 8, GameWorld.ticks)
            Assertions.assertEquals(0, timer.ticksSinceLastRestore[Skills.HITPOINTS])
            Assertions.assertEquals(10, npc.skills.lifepoints)
            TestUtils.advanceTicks(rate, false)
            Assertions.assertEquals(rate, timer.ticksSinceLastRestore[Skills.HITPOINTS])
            Assertions.assertEquals(10, npc.skills.lifepoints)
            TestUtils.advanceTicks(1, false)
            Assertions.assertEquals(11, npc.skills.lifepoints)
            Assertions.assertEquals(0, timer.ticksSinceLastRestore[Skills.HITPOINTS])
            TestUtils.advanceTicks(rate + 1, false)
            Assertions.assertEquals(12, npc.skills.lifepoints)
            Assertions.assertFalse(region.isActive)
        } finally {
            npc.clear()
        }
    }

    @Test fun npcShouldTickAndResetOncePerWorldTickInInactiveRegion() {
        val spawn = Location.create(2800, 3400, 0)
        val region = RegionManager.forId(spawn.regionId)
        var ticks = 0
        var resets = 0
        val npc = object : NPC(1, spawn) {
            override fun tick() {
                ticks++
                super.tick()
            }

            override fun reset() {
                resets++
                super.reset()
            }
        }
        npc.init()
        try {
            npc.isNeverWalks = true
            npc.isWalks = false
            npc.combatRange = 0
            region.flagInactive(true)
            Assertions.assertFalse(region.isActive)
            Assertions.assertFalse(Repository.renderableNpcs.contains(npc))
            val before = GameWorld.ticks
            TestUtils.advanceTicks(10, false)
            Assertions.assertEquals(before + 10, GameWorld.ticks)
            Assertions.assertEquals(10, ticks)
            Assertions.assertEquals(10, resets)
            region.flagActive()
            Assertions.assertTrue(Repository.renderableNpcs.contains(npc))
            TestUtils.advanceTicks(10, false)
            Assertions.assertEquals(before + 20, GameWorld.ticks)
            Assertions.assertEquals(20, ticks)
            Assertions.assertEquals(20, resets)
        } finally {
            npc.clear()
            region.flagInactive(true)
        }
    }
}
