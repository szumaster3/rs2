package content.familiar.special

import TestUtils
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.npc.BloatedLeechNPC
import core.api.addItem
import core.api.amountInInventory
import core.api.applyPoison
import core.api.getOrStartTimer
import core.api.hasTimerActive
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.timer.impl.Disease
import core.game.system.timer.impl.Poison
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.NPCs

class BloodDrainTests {
    init {
        TestUtils.preTestSetup()
    }

    private fun spawnLeech(player: Player): BloatedLeechNPC {
        player.skills.setStaticLevel(Skills.SUMMONING, 49)
        val npc = BloatedLeechNPC(player, NPCs.LORE_LEECH_6843)
        val location = requireNotNull(npc.spawnLocation) { "No free tile for Bloated Leech." }
        player.familiarManager.familiar = npc
        npc.init(location, false)
        Assertions.assertTrue(npc.isCurrentFamiliar, "Bloated Leech must be the player's active familiar.")
        return npc
    }

    @Test fun bloodDrainRequiresCurrentFamiliar() {
        TestUtils.getMockPlayer("bloodDrainInactive").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            val npc = spawnLeech(p)
            p.familiarManager.familiar = null
            try {
                Assertions.assertFalse(npc.executeSpecialMove(FamiliarSpecial(p)))
                Assertions.assertEquals(1, amountInInventory(p, Items.BLOOD_DRAIN_SCROLL_12444))
            } finally {
                p.familiarManager.familiar = npc
            }
        }
    }

    @Test fun bloodDrainShouldNotRestorePrayer() {
        TestUtils.getMockPlayer("bloodDrainPrayer").use { p ->
            p.skills.setStaticLevel(Skills.PRAYER, 99)
            p.skills.prayerPoints = 5.0
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)

            val npc = spawnLeech(p)
            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            Assertions.assertEquals(5.0, p.skills.prayerPoints)
            Assertions.assertEquals(0, amountInInventory(p, Items.BLOOD_DRAIN_SCROLL_12444))
        }
    }

    @Test fun bloodDrainShouldDamageOwner() {
        TestUtils.getMockPlayer("bloodDrainHealth").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            val npc = spawnLeech(p)

            val npcBaseline = npc.skills.lifepoints
            val ownerBaseline = p.skills.lifepoints

            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            TestUtils.advanceTicks(1, false)

            Assertions.assertEquals(npcBaseline, npc.skills.lifepoints)
            Assertions.assertEquals(true, p.skills.lifepoints < ownerBaseline)
        }
    }

    @Test fun bloodDrainShouldNotHeal() {
        TestUtils.getMockPlayer("bloodDrainHealth2").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            p.skills.setStaticLevel(Skills.HITPOINTS, 30)
            p.skills.setLevel(Skills.HITPOINTS, 10)

            val npc = spawnLeech(p)

            val ownerBaseline = p.skills.lifepoints

            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            TestUtils.advanceTicks(1, false)

            Assertions.assertEquals(true, p.skills.lifepoints < ownerBaseline)
        }
    }

    @Test fun bloodDrainShouldOnlyRestorePercentOfStats() {
        TestUtils.getMockPlayer("bloodDrainStats").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            val npc = spawnLeech(p)

            p.skills.setStaticLevel(Skills.STRENGTH, 99)
            p.skills.setStaticLevel(Skills.FARMING, 99)
            p.skills.setLevel(Skills.STRENGTH, 1)
            p.skills.setLevel(Skills.FARMING, 1)

            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            Assertions.assertEquals(21, p.skills.getLevel(Skills.STRENGTH))
            Assertions.assertEquals(21, p.skills.getLevel(Skills.FARMING))
        }
    }

    @Test fun bloodDrainShouldNotBoostStats() {
        TestUtils.getMockPlayer("bloodDrainStats2").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            val npc = spawnLeech(p)

            p.skills.setStaticLevel(Skills.STRENGTH, 99)
            p.skills.setStaticLevel(Skills.FARMING, 99)
            p.skills.setLevel(Skills.STRENGTH, 98)
            p.skills.setLevel(Skills.FARMING, 98)

            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            Assertions.assertEquals(99, p.skills.getLevel(Skills.STRENGTH))
            Assertions.assertEquals(99, p.skills.getLevel(Skills.FARMING))
        }
    }

    @Test fun bloodDrainCuresPoisonAndDisease() {
        TestUtils.getMockPlayer("bloodDrainAilments").use { p ->
            addItem(p, Items.BLOOD_DRAIN_SCROLL_12444)
            val npc = spawnLeech(p)

            applyPoison(p, p, 40)
            Assertions.assertNotNull(getOrStartTimer<Disease>(p, 40))
            Assertions.assertEquals(true, hasTimerActive<Poison>(p))
            Assertions.assertEquals(true, hasTimerActive<Disease>(p))
            Assertions.assertEquals(true, npc.executeSpecialMove(FamiliarSpecial(p)))
            Assertions.assertEquals(false, hasTimerActive<Poison>(p))
            Assertions.assertEquals(false, hasTimerActive<Disease>(p))
        }
    }
}
