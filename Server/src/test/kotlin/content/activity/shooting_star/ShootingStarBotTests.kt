package content.activity.shooting_star

import TestUtils
import content.global.activity.shooting_star.ShootingStar
import content.global.activity.shooting_star.ShootingStarType
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class ShootingStarBotTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun onlyStarsThatCrashedAboveLevelFiveShouldGetHelpers() {
        for (type in ShootingStarType.values()) {
            val star = ShootingStar(type)
            val expected = if (type <= ShootingStarType.LEVEL_5) 0 else 3
            Assertions.assertEquals(expected, star.helpersNeeded(), type.name)
            star.level = ShootingStarType.LEVEL_1
            Assertions.assertEquals(expected, star.helpersNeeded(), type.name)
        }
    }

    @Test fun eachRealMinerShouldReplaceOneHelperUntilLeaving() {
        val star = ShootingStar(ShootingStarType.LEVEL_6)
        TestUtils.getMockPlayer("star-bot", isBot = true).use { bot ->
            star.notifyNewPlayer(bot)
            Assertions.assertEquals(3, star.helpersNeeded())
        }
        TestUtils.getMockPlayer("star-one").use { first ->
            TestUtils.getMockPlayer("star-two").use { second ->
                TestUtils.getMockPlayer("star-three").use { third ->
                    star.notifyNewPlayer(first)
                    star.notifyNewPlayer(first)
                    Assertions.assertEquals(2, star.helpersNeeded())
                    star.notifyNewPlayer(second)
                    Assertions.assertEquals(1, star.helpersNeeded())
                    star.notifyNewPlayer(third)
                    Assertions.assertEquals(0, star.helpersNeeded())
                    star.notifyPlayerLeave(second)
                    Assertions.assertEquals(1, star.helpersNeeded())
                    star.notifyPlayerLeave(first)
                    star.notifyPlayerLeave(third)
                    Assertions.assertEquals(3, star.helpersNeeded())
                }
            }
        }
    }
}
