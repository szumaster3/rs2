import core.api.finishQuest
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.player.link.quest.QuestRepository
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class QuestTests {
    lateinit var testPlayer: MockPlayer

    init {
        TestUtils.preTestSetup()
        testPlayer = TestUtils.getMockPlayer("test")
    }

    class TestQuest : Quest(0, 0, 0, 1, 1, 0, 1, 2) {
        override fun newInstance(`object`: Any?): Quest = this
    }

    private companion object {
        val sharedTestQuest = TestQuest()
    }

    val testQuest = sharedTestQuest

    @Test fun getIndexShouldNotThrowException() {
        Assertions.assertDoesNotThrow {
            testQuest.index
        }
    }

    @Test fun registerShouldMakeQuestImmediatelyAvailable() {
        QuestRepository.register(testQuest)
        Assertions.assertNotNull(QuestRepository.getQuests()[testQuest.name])
    }

    @Test fun registerShouldMakeQuestImmediatelyAvailableToInstances() {
        QuestRepository.register(testQuest)
        val instance = QuestRepository(testPlayer)
        Assertions.assertNotNull(instance.getQuest(testQuest.name))
    }

    @Test fun getStageOnUnstartedQuestShouldNotThrowException() {
        QuestRepository.register(testQuest)
        val instance = QuestRepository(testPlayer)
        Assertions.assertDoesNotThrow {
            instance.getStage(testQuest)
        }
    }

    @Test fun setStageOnUnstartedQuestShouldNotThrowException() {
        QuestRepository.register(testQuest)
        val instance = QuestRepository(testPlayer)
        Assertions.assertDoesNotThrow {
            instance.setStage(testQuest, 10)
        }
    }

    @Test fun completeQuestShouldThrowExceptionIfAlreadyComplete() {
        Assertions.assertThrows(
            IllegalStateException::class.java,
            {
                QuestRepository.register(testQuest)
                finishQuest(testPlayer, testQuest.name)
                finishQuest(testPlayer, testQuest.name)
            },
            "Quest completed twice without throwing an exception or threw wrong exception!",
        )
    }
}