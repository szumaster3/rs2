package content.activity.eviltree

import content.region.kandarin.gnome_village.dialogue.SpiritTreeDialogue
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class SpiritTreeDialogueTests {
    @Test fun forecastShouldChangeAtEachSpawnThreshold() {
        val thresholds = listOf(
            60 to "over an hour",
            30 to "over half an hour",
            15 to "just under half an hour",
            4 to "less than 15 minutes",
            0 to "about to sprout",
        )
        for ((upper, lower) in thresholds.zipWithNext()) {
            val boundary = upper.first * 60_000L
            Assertions.assertTrue(SpiritTreeDialogue.waitingMessage(boundary + 1).contains(upper.second))
            Assertions.assertTrue(SpiritTreeDialogue.waitingMessage(boundary).contains(lower.second))
        }
        Assertions.assertTrue(SpiritTreeDialogue.waitingMessage(0L).contains("about to sprout"))
    }
}
