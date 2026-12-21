package content.activity.eviltree

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import content.global.activity.eviltree.EvilTreeGrowth
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class EvilTreeGrowthTests {
    private val start = 1_000_000L
    private val data = JsonObject()
    private val growth = EvilTreeGrowth(data).apply { start(this@EvilTreeGrowthTests.start) }

    @Test fun anUntendedTreeShouldChangeGreetingAfterThreeStagesAndMatureAfterFiveMinutes() {
        Assertions.assertEquals(5, growth.minutesUntilMature(start))
        growth.update(start + 179_999) {}
        Assertions.assertTrue(growth.isSapling)
        growth.update(start + 180_000) {}
        Assertions.assertEquals(3, growth.stage)
        Assertions.assertFalse(growth.isSapling)
        growth.update(start + 299_999) {}
        Assertions.assertEquals(1, growth.minutesUntilMature(start + 299_999))
        Assertions.assertEquals(4, growth.stage)
        growth.update(start + 300_000) {}
        Assertions.assertEquals(0, growth.minutesUntilMature(start + 300_000))
        Assertions.assertEquals(5, growth.stage)
        Assertions.assertEquals(start + 300_000, data.get("maturedAt").asLong)
    }

    @Test fun simultaneousNurturingShouldNotSkipTheMinimumGrowthTime() {
        repeat(5) { phase ->
            val now = start + (phase + 1) * 1000L
            repeat(10) { growth.nurture(now) }
            growth.update(now) {}
        }
        Assertions.assertEquals(3, growth.minutesUntilMature(start + 5000))
        growth.update(start + 179_999) {}
        Assertions.assertEquals(4, growth.stage)
        growth.update(start + 180_000) {}
        Assertions.assertEquals(5, growth.stage)
        Assertions.assertEquals(start + 180_000, data.get("maturedAt").asLong)
    }

    @Test fun reloadingShouldPreserveNurturingAndCreditEachStageOnlyOnce() {
        data.add("nurturers", JsonObject().apply { addProperty("farmer", true) })
        growth.nurture(start + 1000)
        val saved = JsonParser.parseString(data.toString()).asJsonObject
        val restored = EvilTreeGrowth(saved)
        var awards = 0
        restored.update(start + 45_000) { if (it.has("farmer")) awards++ }
        Assertions.assertEquals(1, restored.stage)
        restored.update(start + 400_000) { awards++ }
        Assertions.assertEquals(1, awards)
        Assertions.assertEquals(5, restored.stage)
        Assertions.assertEquals(start + 285_000, saved.get("maturedAt").asLong)
        Assertions.assertEquals(saved.get("maturedAt"), saved.get("lastDamageAt"))
    }
}
