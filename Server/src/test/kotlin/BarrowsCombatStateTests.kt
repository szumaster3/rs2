import content.minigame.barrows.BarrowsCombat
import content.minigame.barrows.BarrowsSession
import core.api.getVarp
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.equipment.ArmourSet
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import shared.consts.NPCs
import shared.consts.Vars

class BarrowsCombatStateTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    @Test
    fun customEffectsExcludeGenericArmourEffects() {
        val location = Location.create(3554, 9713, 3)
        assertNull(BarrowsCombat.melee.getArmourSet(NPC.create(NPCs.BARROWS_GUTHAN_2027, location)))
        assertNull(BarrowsCombat.melee.getArmourSet(NPC.create(NPCs.BARROWS_TORAG_2029, location)))
        assertEquals(ArmourSet.VERAC, BarrowsCombat.melee.getArmourSet(NPC.create(NPCs.BARROWS_VERAC_2030, location)))
        assertEquals(21, BarrowsCombat.ranged.calculateHit(null, null, 1.0))
    }

    @Test
    fun protectionPrayersBlockAllBrothersExceptVeracsSetEffect() {
        TestUtils.getMockPlayer("barrows_prayer").use { player ->
            val cases = listOf(
                NPCs.BARROWS_AHRIM_2025 to CombatStyle.MAGIC,
                NPCs.BARROWS_DHAROK_2026 to CombatStyle.MELEE,
                NPCs.BARROWS_GUTHAN_2027 to CombatStyle.MELEE,
                NPCs.BARROWS_KARIL_2028 to CombatStyle.RANGE,
                NPCs.BARROWS_TORAG_2029 to CombatStyle.MELEE,
                NPCs.BARROWS_VERAC_2030 to CombatStyle.MELEE,
            )
            for ((id, style) in cases) {
                val brother = NPC.create(id, Location.create(3554, 9713, 3))
                val state = BattleState(brother, player).also { it.style = style }
                player.prayer.active.clear()
                assertEquals(12.0, brother.getFormattedHit(state, 12))
                player.prayer.active.add(style.protectionPrayer)
                assertEquals(0.0, brother.getFormattedHit(state, 12))
                if (id == NPCs.BARROWS_VERAC_2030) {
                    state.armourEffect = ArmourSet.VERAC
                    assertEquals(12.0, brother.getFormattedHit(state, 12))
                }
            }
            player.prayer.active.clear()
        }
    }

    @Test
    fun rewardPotentialDoesNotOverlapKillCountOrChestFlag() {
        TestUtils.getMockPlayer("barrows_state").use { player ->
            player.location = Location.create(3552, 9695, 0)
            repeat(6) { BarrowsSession.recordBrotherKill(player, it) }
            repeat(8) { BarrowsSession.recordCreatureKill(player, 52) }
            val config = getVarp(player, Vars.VARP_BARROWS_CHEST_AND_BROTHERS_STATE_453)
            assertEquals(1012, (config ushr 6) and 0x3ff)
            assertEquals(14, config ushr 17)
            assertEquals(0, (config ushr 16) and 1)
            assertEquals(0x3f, config and 0x3f)
        }
    }
}
