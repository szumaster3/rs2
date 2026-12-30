package content.activity.evil_tree

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import content.global.activity.evil_tree.EvilTreeGrowth
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import core.game.world.GameWorld
import core.tools.minutesToTicks
import core.tools.secondsToTicks

class EvilTreeGrowthTests {
    private val start = GameWorld.ticks
    private val data = JsonObject().apply { addProperty("stage", 0) }
    private val growth = EvilTreeGrowth(data)

    @Test fun anUntendedTreeShouldChangeGreetingAfterThreeStagesAndMatureAfterFiveMinutes() {
        Assertions.assertEquals(5, growth.minutesUntilMature(start))
        growth.update(start + (minutesToTicks(3) - 1)) {}
        Assertions.assertTrue(growth.isSapling)
        growth.update(start + minutesToTicks(3)) {}
        Assertions.assertEquals(3, growth.stage)
        Assertions.assertFalse(growth.isSapling)
        growth.update(start + (minutesToTicks(5) - 1)) {}
        Assertions.assertEquals(1, growth.minutesUntilMature(start + (minutesToTicks(5) - 1)))
        Assertions.assertEquals(4, growth.stage)
        growth.update(start + minutesToTicks(5)) {}
        Assertions.assertEquals(0, growth.minutesUntilMature(start + minutesToTicks(5)))
        Assertions.assertEquals(5, growth.stage)
        Assertions.assertEquals(start + minutesToTicks(5), growth.maturedAt)
    }

    @Test fun simultaneousNurturingShouldNotSkipTheMinimumGrowthTime() {
        repeat(5) { phase ->
            val now = start + secondsToTicks(phase + 1)
            repeat(10) { growth.nurture(now) }
            growth.update(now) {}
        }
        Assertions.assertEquals(3, growth.minutesUntilMature(start + secondsToTicks(5)))
        growth.update(start + (minutesToTicks(3) - 1)) {}
        Assertions.assertEquals(4, growth.stage)
        growth.update(start + minutesToTicks(3)) {}
        Assertions.assertEquals(5, growth.stage)
        Assertions.assertEquals(start + minutesToTicks(3), growth.maturedAt)
    }

    @Test fun reloadingShouldPreserveStageButDiscardRuntimeNurturing() {
        growth.nurturers.addProperty("farmer", true)
        growth.nurture(start + secondsToTicks(1))
        growth.update(start + minutesToTicks(1) - secondsToTicks(15)) { Assertions.assertTrue(it.has("farmer")) }
        val saved = JsonParser.parseString(data.toString()).asJsonObject
        val restored = EvilTreeGrowth(saved)
        Assertions.assertEquals(1, restored.stage)
        Assertions.assertEquals(0, restored.nurturers.size())
        Assertions.assertFalse(saved.has("nurturers"))
        Assertions.assertFalse(saved.has("maturedAt"))
        restored.update(start + minutesToTicks(4)) { Assertions.assertFalse(it.has("farmer")) }
        Assertions.assertEquals(5, restored.stage)
    }
}
