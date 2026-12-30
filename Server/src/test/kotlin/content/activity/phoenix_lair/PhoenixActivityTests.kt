package content.activity.phoenix_lair

import TestUtils
import core.ServerStore
import content.global.activity.phoenix_lair.PhoenixActivity
import content.global.activity.phoenix_lair.PhoenixNPC
import content.global.activity.phoenix_lair.PhoenixInstance
import core.game.world.map.RegionManager
import content.global.activity.phoenix_lair.PhoenixSwingHandler
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import content.region.kandarin.piscatoris.quest.in_pyre_need.plugin.InPyreNeedPlugin
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.scenery.Scenery
import core.api.amountInInventory
import core.game.node.item.Item
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class PhoenixActivityTests {
    companion object {
        init { TestUtils.preTestSetup() }
        private val quest = InPyreNeed().let { QuestRepository.getQuests()[it.name] ?: it.also(QuestRepository::register) }
    }

    private fun qualify(player: Player) {
        player.questRepository.setStage(quest, 100)
        player.skills.setStaticLevel(Skills.SLAYER, 51)
        player.location = Location.create(3533, 5204, 0)
    }

    @Test fun lookAtAcceptsEachWoodAsTwigsOrRibbon() {
        InPyreNeedPlugin().defineListeners()
        val id = shared.consts.Scenery.CAVE_ENTRANCE_41902
        val lookAt = requireNotNull(InteractionListeners.get(id, IntType.SCENERY.ordinal, "look-at"))
        val escape = requireNotNull(InteractionListeners.get(id, IntType.SCENERY.ordinal, "escape"))
        val roost = Location.create(3535, 5186, 0)
        val start = Location.create(3461, 5218, 0)
        for (ribbons in listOf(0, 2, 5)) {
            TestUtils.getMockPlayer("pyre-$ribbons").use { p ->
                p.questRepository.setStage(quest, 5)
                p.location = start
                for (i in InPyreNeed.TWIG_ID.indices) {
                    p.inventory.add(Item(if (i < ribbons) InPyreNeed.RIBBON_ID[i] else InPyreNeed.TWIG_ID[i]))
                }
                assertTrue(lookAt(p, Scenery(id, start)))
                TestUtils.advanceTicks(6, false)
                assertEquals(roost, p.location)
            }
        }
        TestUtils.getMockPlayer("pyre-daily").use { p ->
            qualify(p)
            PhoenixInstance.enter(p)
            val instance = requireNotNull(PhoenixInstance.get(p))
            TestUtils.advanceTicks(2, false)
            InPyreNeed.TWIG_ID.take(4).forEach { p.inventory.add(Item(it)) }
            p.inventory.add(Item(InPyreNeed.RIBBON_ID.first()))
            assertTrue(lookAt(p, Scenery(id, p.location)))
            TestUtils.advanceTicks(6, false)
            assertNotEquals(instance.local(roost), p.location)
            p.inventory.add(Item(InPyreNeed.RIBBON_ID.last()))
            assertTrue(lookAt(p, Scenery(id, p.location)))
            TestUtils.advanceTicks(6, false)
            assertEquals(instance.local(roost), p.location)
            assertTrue(escape(p, Scenery(id, p.location)))
            TestUtils.advanceTicks(6, false)
            assertEquals(InPyreNeed.CAVE_EXIT_LOCATION, p.location)
        }
    }

    @Test fun requiresCompletedQuestAndUnboostedSlayer() {
        TestUtils.getMockPlayer("phoenix-level").use { p ->
            p.skills.setStaticLevel(Skills.SLAYER, 51)
            p.questRepository.setStage(quest, 99)
            assertFalse(PhoenixActivity.complete(p))
            p.questRepository.setStage(quest, 100)
            p.skills.setStaticLevel(Skills.SLAYER, 50)
            p.skills.setLevel(Skills.SLAYER, 55)
            assertFalse(PhoenixActivity.canFight(p))
            assertFalse(PhoenixActivity.complete(p))
            p.skills.setStaticLevel(Skills.SLAYER, 51)
            assertTrue(PhoenixActivity.canFight(p))
        }
    }

    @Test fun dailyRewardsAndDeferredQuillsSurviveLogout() {
        TestUtils.getMockPlayer("phoenix-daily").use { p ->
            qualify(p)
            val slayer = p.skills.getExperience(Skills.SLAYER)
            assertTrue(PhoenixActivity.complete(p))
            assertFalse(PhoenixActivity.complete(p))
            assertEquals(slayer + 5000.0, p.skills.getExperience(Skills.SLAYER))
            assertEquals(7500.0, p.skills.getExperience(Skills.FIREMAKING))
            assertEquals(3000.0, p.skills.getExperience(Skills.FLETCHING))
            assertEquals(1000.0, p.skills.getExperience(Skills.CRAFTING))
            assertEquals(0, amountInInventory(p, Items.PHOENIX_QUILL_14616))
            p.relog()
            val kills = ServerStore.getArchive("daily-phoenix-lair")
            assertTrue(kills.has(p.username.lowercase()))
            assertFalse(PhoenixActivity.canFight(p))
            assertTrue(PhoenixActivity.pending(p))
            assertTrue(PhoenixActivity.needsPyre(p))
            PhoenixInstance.enter(p)
            TestUtils.advanceTicks(3, false)
            assertFalse(PhoenixActivity.claim(p))
            p.inventory.add(Item(Items.TINDERBOX_590))
            assertTrue(PhoenixActivity.lightPyre(p))
            assertFalse(PhoenixActivity.claim(p))
            TestUtils.advanceTicks(30, false)
            assertFalse(PhoenixActivity.needsPyre(p))
            assertTrue(PhoenixActivity.claim(p))
            assertFalse(PhoenixActivity.claim(p))
            assertEquals(5, amountInInventory(p, Items.PHOENIX_QUILL_14616))
            p.properties.teleportLocation = InPyreNeed.CAVE_EXIT_LOCATION
            TestUtils.advanceTicks(4, false)
            assertFalse(PhoenixActivity.canFight(p))
            kills.remove(p.username.lowercase())
            assertTrue(PhoenixActivity.canFight(p))
            assertTrue(PhoenixActivity.complete(p))
            assertEquals(slayer + 5500.0, p.skills.getExperience(Skills.SLAYER))
        }
    }

    @Test fun dustIgnoresPrayerAndExpiresWithoutRestoringBoosts() {
        TestUtils.getMockPlayer("phoenix-dust").use { p ->
            p.prayer.active.add(CombatStyle.MAGIC.protectionPrayer)
            val skills = listOf(Skills.ATTACK, Skills.MAGIC, Skills.RANGE)
            for (skill in skills) {
                p.skills.setStaticLevel(skill, 80)
                p.skills.setLevel(skill, 95)
            }
            PhoenixSwingHandler.applyDust(p)
            assertEquals(80, p.skills.getLevel(Skills.ATTACK))
            assertEquals(40, p.skills.getLevel(Skills.MAGIC))
            assertEquals(40, p.skills.getLevel(Skills.RANGE))
            TestUtils.advanceTicks(9, false)
            for (skill in skills) assertEquals(80, p.skills.getLevel(skill))
        }
    }

    @Test fun shortcutChargesOnceAndSpawnsBossInsideTheSameInstance() {
        TestUtils.getMockPlayer("phoenix-skip").use { p ->
            qualify(p)
            p.location = InPyreNeed.CAVE_EXIT_LOCATION
            p.inventory.add(Item(Items.PHOENIX_QUILL_14616, 20))
            PhoenixInstance.enter(p, skip = true)
            val instance = requireNotNull(PhoenixInstance.get(p))
            PhoenixInstance.enter(p, skip = true)
            assertEquals(10, amountInInventory(p, Items.PHOENIX_QUILL_14616))
            TestUtils.advanceTicks(15, false)
            assertTrue(instance.inChamber())
            val boss = requireNotNull(p.getAttribute<PhoenixNPC>("phoenix:boss"))
            assertEquals(instance.east.id, boss.location.regionId)
            p.properties.teleportLocation = InPyreNeed.CAVE_EXIT_LOCATION
            TestUtils.advanceTicks(5, false)
            assertFalse(boss.isActive)
            assertNull(PhoenixInstance.get(p))
            assertTrue(PhoenixActivity.canFight(p))
        }
    }

    @Test fun onlyChallengerCanFightAndReceiveRewards() {
        TestUtils.getMockPlayer("phoenix-owner").use { p ->
            TestUtils.getMockPlayer("phoenix-other").use { other ->
                qualify(p)
                qualify(other)
                PhoenixInstance.enter(p)
                PhoenixInstance.enter(other)
                val first = requireNotNull(PhoenixInstance.get(p))
                val second = requireNotNull(PhoenixInstance.get(other))
                assertNotEquals(first.east.id, second.east.id)
                val start = requireNotNull(p.properties.teleportLocation)
                assertNotEquals(start.regionId, requireNotNull(other.properties.teleportLocation).regionId)
                assertNotEquals(13905, start.regionId)
                assertNotEquals(14161, first.east.id)
                assertEquals(5, InPyreNeed.TREE_LOCATION_MAP.map {
                    RegionManager.getObject(first.local(it))?.id
                }.filter { it in InPyreNeed.TREE_SCENERY_ID }.distinct().size)
                p.location = first.local(Location.create(3533, 5204, 0))
                p.properties.teleportLocation = null
                other.location = second.local(Location.create(3533, 5204, 0))
                other.properties.teleportLocation = null
                PhoenixActivity.spawn(p)
                val boss = requireNotNull(p.getAttribute<PhoenixNPC>("phoenix:boss"))
                assertEquals(first.east.id, boss.location.regionId)
                try {
                    assertEquals(255, boss.skills.lifepoints)
                    assertFalse(boss.isRespawn)
                    assertTrue(boss.isAttackable(p, CombatStyle.MELEE, false))
                    assertFalse(boss.isAttackable(other, CombatStyle.RANGE, false))
                    val state = BattleState(boss, p).also { it.style = CombatStyle.MAGIC }
                    p.prayer.active.add(CombatStyle.MAGIC.protectionPrayer)
                    assertEquals(0.0, boss.getFormattedHit(state, 25))
                    assertEquals(25, boss.getSwingHandler(true).calculateHit(boss, p, 1.0))
                    boss.handleDrops(other, other)
                    assertFalse(PhoenixActivity.pending(other))
                    assertFalse(PhoenixActivity.pending(p))
                    boss.handleDrops(p, p)
                    assertTrue(PhoenixActivity.pending(p))
                } finally {
                    p.logoutListeners.getValue("phoenix:instance")(p)
                    assertNull(PhoenixInstance.get(p))
                    assertEquals(InPyreNeed.CAVE_EXIT_LOCATION, p.location)
                    assertSame(second, PhoenixInstance.get(other))
                    other.logoutListeners.getValue("phoenix:instance")(other)
                    TestUtils.advanceTicks(3, false)
                    assertNotSame(first.east, RegionManager.forId(first.east.id))
                    assertNotSame(second.east, RegionManager.forId(second.east.id))
                }
            }
        }
    }
}
