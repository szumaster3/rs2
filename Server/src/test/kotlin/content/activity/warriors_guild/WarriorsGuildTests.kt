package content.activity.warriors_guild

import TestUtils
import content.region.asgarnia.burthorpe.warriors_guild.dialogue.ClaimTokenDialogue
import content.region.asgarnia.burthorpe.warriors_guild.plugin.AnimatedRoomPlugin.ArmourSet
import content.region.asgarnia.burthorpe.warriors_guild.plugin.BarrelRoomPlugin
import content.region.asgarnia.burthorpe.warriors_guild.plugin.CyclopesRoomPlugin
import content.region.asgarnia.burthorpe.warriors_guild.plugin.ShotPutRoomPlugin
import content.region.asgarnia.burthorpe.warriors_guild.plugin.WarriorsGuildPlugin
import core.api.addItem
import core.api.amountInInventory
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.NPCs

class WarriorsGuildTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun eitherSkillCapeOrCombinedLevelShouldGrantEntry() {
        assertTrue(WarriorsGuildPlugin.meetsRequirement(99, 1))
        assertTrue(WarriorsGuildPlugin.meetsRequirement(1, 99))
        assertTrue(WarriorsGuildPlugin.meetsRequirement(65, 65))
        assertFalse(WarriorsGuildPlugin.meetsRequirement(98, 31))
    }

    @Test fun defendersShouldProgressFromBronzeAndStopAtRune() {
        assertEquals((8844..8850).toList() + 8850, (-1..6).map { CyclopesRoomPlugin.nextDefender(it) })
    }

    @Test fun lobbyAndLowerFloorsShouldBeOutsideTheEnclosure() {
        assertFalse(CyclopesRoomPlugin.inEnclosure(Location(2846, 3540, 2)))
        assertTrue(CyclopesRoomPlugin.inEnclosure(Location(2847, 3540, 2)))
        assertFalse(CyclopesRoomPlugin.inEnclosure(Location(2847, 3540, 1)))
        assertFalse(CyclopesRoomPlugin.inEnclosure(Location(2854, 3546, 0)))
    }

    @Test fun everyArmourPieceShouldIdentifyItsOwnSet() {
        val sets = ArmourSet.values()
        assertEquals(listOf(5, 10, 15, 20, 25, 30, 40), sets.map { it.tokenAmount })
        for (set in sets) {
            assertEquals(3, set.pieces.toSet().size)
            for (piece in set.pieces) assertEquals(set, ArmourSet.forItem(piece))
        }
    }

    @Test fun kegLocationsShouldMatchTheFiveVarbitsInOrder() {
        val kegs = listOf(2870 to 3542, 2867 to 3536, 2871 to 3536, 2877 to 3540, 2866 to 3539)
        assertEquals(listOf(1, 2, 4, 8, 16), kegs.map { (x, y) -> BarrelRoomPlugin.kegBit(x, y) })
        assertEquals(0, BarrelRoomPlugin.kegBit(2870, 3541))
    }

    @Test fun shotWeightShouldDetermineTheBonusPerThrow() {
        assertEquals(6, ShotPutRoomPlugin.tokens(5, true))
        assertEquals(8, ShotPutRoomPlugin.tokens(5, false))
    }

    @Test fun fullInventoryShouldPreserveTokensUntilAClaimSucceeds() {
        TestUtils.getMockPlayer("wg-claim").use { p ->
            val data = p.savedData.activityData
            val teacher = NPC(NPCs.WARGUILD_AJJAT_4288, p.location)
            val chat = p.dialogueInterpreter
            fun claim() {
                chat.open(ClaimTokenDialogue(teacher), teacher)
                repeat(2) { chat.handle(p.interfaceManager.chatbox!!.id, 1) }
                chat.close()
            }

            data.warriorGuildTokens = 27
            p.inventory.clear()
            repeat(28) { addItem(p, Items.LOGS_1511) }
            claim()
            assertEquals(27, data.warriorGuildTokens)
            assertEquals(0, amountInInventory(p, Items.WARRIOR_GUILD_TOKEN_8851))
            p.inventory.clear()
            claim()
            assertEquals(0, data.warriorGuildTokens)
            assertEquals(27, amountInInventory(p, Items.WARRIOR_GUILD_TOKEN_8851))
        }
    }
}
