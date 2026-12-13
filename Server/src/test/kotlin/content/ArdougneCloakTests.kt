package content

import TestUtils
import content.global.plugins.iface.tab.EquipmentTabInterface
import content.region.kandarin.west_ardougne.diary.plugin.ArdougneCloakPlugin
import core.ServerStore.Companion.getArchive
import core.game.component.Component
import core.game.container.impl.EquipmentContainer
import core.game.diary.DiaryLevel
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.interaction.InterfaceListeners
import core.game.interaction.InterfaceOperation
import core.game.interaction.QueueStrength
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Components
import shared.consts.Items

class ArdougneCloakTests {
    companion object {
        private val cloaks = intArrayOf(Items.ARDOUGNE_CLOAK_1_15345, Items.ARDOUGNE_CLOAK_2_15347, Items.ARDOUGNE_CLOAK_3_15349)

        init {
            TestUtils.preTestSetup()
            ArdougneCloakPlugin().defineListeners()
            EquipmentTabInterface().defineInterfaceListeners()
        }
    }

    @Test
    fun wornCloaksExposeOnlyTheirCacheDefinedTeleportListeners() {
        for (id in cloaks) {
            assertNotNull(InteractionListeners.get(id, IntType.ITEM.ordinal, "kandarin monastery"))
            assertNotNull(InteractionListeners.get(id, IntType.ITEM.ordinal, "teleports"))
        }
        assertNull(InteractionListeners.get(cloaks[0], IntType.ITEM.ordinal, "ardougne farm"))
        for (id in cloaks.drop(1)) {
            assertNotNull(InteractionListeners.get(id, IntType.ITEM.ordinal, "ardougne farm"))
        }
    }

    @Test
    fun wornMonasteryOptionStartsTeleportForEveryCloak() {
        for ((tier, id) in cloaks.withIndex()) {
            TestUtils.getMockPlayer("ardmon${tier + 1}").use { player ->
                player.equipment.replace(Item(id), EquipmentContainer.SLOT_CAPE)
                assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
                assertTrue(InterfaceListeners.runNative(player, Component(Components.WORNITEMS_387), InterfaceOperation.OP2, 11, -1, id))
                assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            }
        }
    }

    @Test
    fun wornFarmOptionUsesExistingDailyTeleportForCloakTwoAndThree() {
        val store = getArchive("daily-ardougne-farm-teleport")
        for ((tier, id) in cloaks.drop(1).withIndex()) {
            val name = "ardfarm${tier + 2}"
            val previous = store.remove(name)
            try {
                TestUtils.getMockPlayer(name).use { player ->
                    val diary = player.achievementDiaryManager.getDiary(DiaryType.ARDOUGNE)!!
                    diary.setLevelRewarded(DiaryType.ARDOUGNE.levelIndex(DiaryLevel.MEDIUM))
                    player.equipment.replace(Item(id), EquipmentContainer.SLOT_CAPE)
                    assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
                    assertTrue(InterfaceListeners.runNative(player, Component(Components.WORNITEMS_387), InterfaceOperation.OP3, 11, -1, id))
                    assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
                    assertTrue(store.get(name)?.asBoolean == true)
                }
            } finally {
                store.remove(name)
                if (previous != null) store.add(name, previous)
            }
        }
    }
}
