package content.familiar

import TestUtils
import content.data.Quests
import content.global.plugin.iface.tab.SummoningTabInterface
import content.global.skill.summoning.familiar.npc.BloatedLeechNPC
import content.region.asgarnia.taverley.quest.wolf_whistle.WolfWhistle
import core.api.addItem
import core.api.amountInInventory
import core.api.getVarbit
import core.api.setVarbit
import core.game.component.Component
import core.game.interaction.InterfaceListeners
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.node.entity.skill.Skills
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class SummoningOrbTests {

    init {
        TestUtils.preTestSetup()
        SummoningTabInterface().defineInterfaceListeners()
    }

    @Test
    fun leftClickOptionsOnlyPersistOnConfirmation() {
        TestUtils.getMockPlayer("summoningorb").use { player ->
            val orb = Component(747)
            val manager = player.interfaceManager
            val quest = player.questRepository.getQuest(Quests.WOLF_WHISTLE.questName)
                ?: WolfWhistle().also { QuestRepository.register(it) }
            player.questRepository.setStage(quest, 100)
            setVarbit(player, 6454, 3, true)
            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            val options = requireNotNull(manager.singleTab)
            assertEquals(880, options.id)
            assertEquals(3, getVarbit(player, 6455))

            for (choice in 0..6) {
                for (button in (7 + choice * 2)..(8 + choice * 2)) {
                    assertTrue(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, button, -1, -1))
                    assertEquals(choice, getVarbit(player, 6455))
                    assertEquals(3, getVarbit(player, 6454))
                }
            }
            assertFalse(InterfaceListeners.runNative(player, options, InterfaceOperation.OP10, 21, -1, -1))
            assertFalse(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, 21, 0, -1))
            assertTrue(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, 21, -1, -1))
            assertEquals(6, getVarbit(player, 6454))
            assertEquals(true, player.saveVarp[1493])
            assertNotEquals(true, player.saveVarp[1494])
            assertNull(manager.singleTab)

            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            val reopened = requireNotNull(manager.singleTab)
            assertEquals(6, getVarbit(player, 6455))
            assertTrue(InterfaceListeners.runNative(player, reopened, InterfaceOperation.OP1, 7, -1, -1))
            manager.closeSingleTab()
            assertEquals(6, getVarbit(player, 6454))
            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            assertEquals(6, getVarbit(player, 6455))
            manager.closeSingleTab()
        }
    }

    @Test fun followerDetailsRenewConsumesOneMatchingPouch() {
        TestUtils.getMockPlayer("renewfollower").use { player ->
            val details = Component(662)
            val pouch = Items.BLOATED_LEECH_POUCH_12061
            player.skills.setStaticLevel(Skills.SUMMONING, 99)
            addItem(player, pouch, 2)
            val quest = player.questRepository.getQuest(Quests.WOLF_WHISTLE.questName)
                ?: WolfWhistle().also { QuestRepository.register(it) }
            player.questRepository.setStage(quest, 100)
            assertTrue(InterfaceListeners.runNative(player, details, InterfaceOperation.OP1, 69, -1, -1))
            assertEquals(2, amountInInventory(player, pouch))

            val familiar = BloatedLeechNPC(player)
            val location = requireNotNull(familiar.spawnLocation)
            player.familiarManager.familiar = familiar
            familiar.init(location, false)
            val duration = familiar.ticks
            familiar.handleTickActions()
            assertTrue(familiar.ticks < duration)

            assertFalse(InterfaceListeners.runNative(player, details, InterfaceOperation.OP10, 69, -1, -1))
            assertFalse(InterfaceListeners.runNative(player, details, InterfaceOperation.OP1, 69, 0, -1))
            assertEquals(2, amountInInventory(player, pouch))

            assertTrue(InterfaceListeners.runNative(player, details, InterfaceOperation.OP1, 69, -1, -1))
            assertEquals(1, amountInInventory(player, pouch))
            assertSame(familiar, player.familiarManager.familiar)
            assertEquals(duration, familiar.ticks)
        }
    }
}
