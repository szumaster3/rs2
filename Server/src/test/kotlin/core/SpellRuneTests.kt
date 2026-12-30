package core

import TestUtils
import MockSession
import core.net.packet.ServerProt
import core.net.packet.PacketWriteQueue
import content.global.skill.magic.SpellUtils
import content.global.skill.magic.item.ChargeOrbSpell
import content.global.skill.magic.spells.modern.EnchantSpell
import content.global.skill.magic.spells.ancient.AncientSpell
import core.game.node.entity.skill.Skills
import core.api.inventoryTransaction
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.player.Player
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class SpellRuneTests {
    init {
        TestUtils.preTestSetup()
    }

    private fun withPlayer(test: (Player) -> Unit) {
        TestUtils.getMockPlayer("spell-runes").use { player ->
            player.inventory.clear(false)
            player.equipment.clear(false)
            test(player)
        }
    }

    @Test fun partialBaseRunesAreIncludedInCost() = withPlayer { player ->
        player.inventory.add(Item(Items.WATER_RUNE_555, 20), Item(Items.MIST_RUNE_4695, 10))
        val cost = SpellUtils.runeCost(player, arrayOf(Item(Items.WATER_RUNE_555, 30)), false)!!
        assertEquals(mapOf(Items.WATER_RUNE_555 to 20, Items.MIST_RUNE_4695 to 10),
            cost.associate { it.id to it.amount })
        assertTrue(inventoryTransaction(player) { cost.all { removeItem(it) } })
        assertEquals(0, player.inventory.getAmount(Items.WATER_RUNE_555))
        assertEquals(0, player.inventory.getAmount(Items.MIST_RUNE_4695))
    }

    @Test fun combinationRunesProvideBothElementsOnce() = withPlayer { player ->
        player.inventory.add(Item(Items.MUD_RUNE_4698, 5))
        val cost = SpellUtils.runeCost(player, arrayOf(
            Item(Items.EARTH_RUNE_557, 5), Item(Items.WATER_RUNE_555, 3)
        ), false)!!
        assertEquals(1, cost.size)
        assertEquals(Items.MUD_RUNE_4698, cost.single().id)
        assertEquals(5, cost.single().amount)
    }

    @Test fun sameElementCannotUseTheSameCombinationRuneTwice() = withPlayer { player ->
        player.inventory.add(Item(Items.MUD_RUNE_4698, 3))
        val requirements = arrayOf(Item(Items.EARTH_RUNE_557, 2), Item(Items.EARTH_RUNE_557, 2))
        assertNull(SpellUtils.runeCost(player, requirements, false))
        assertEquals(3, player.inventory.getAmount(Items.MUD_RUNE_4698))
    }

    @Test fun legacyCostListDoesNotReserveAnExistingStackTwice() = withPlayer { player ->
        player.inventory.add(Item(Items.WATER_RUNE_555, 3))
        val cost = mutableListOf<Item?>()
        assertTrue(SpellUtils.hasRune(player, Item(Items.WATER_RUNE_555, 2), cost, false))
        assertFalse(SpellUtils.hasRune(player, Item(Items.WATER_RUNE_555, 2), cost, false))
        assertEquals(2, cost.single()!!.amount)
    }

    @Test fun staffSubstitutesOnlyItsOwnElementsAndIsRechecked() = withPlayer { player ->
        player.equipment.replace(Item(Items.MUD_BATTLESTAFF_6562), EquipmentContainer.SLOT_WEAPON)
        player.inventory.add(Item(Items.COSMIC_RUNE_564, 3), Item(Items.UNPOWERED_ORB_567))
        val requirements = arrayOf(Item(Items.EARTH_RUNE_557, 30), Item(Items.WATER_RUNE_555, 30),
            Item(Items.COSMIC_RUNE_564, 3), Item(Items.UNPOWERED_ORB_567))
        val cost = SpellUtils.runeCost(player, requirements, false)!!
        assertEquals(mapOf(Items.COSMIC_RUNE_564 to 3, Items.UNPOWERED_ORB_567 to 1),
            cost.associate { it.id to it.amount })
        assertNull(SpellUtils.runeCost(player, arrayOf(Item(Items.FIRE_RUNE_554)), false))
        player.equipment.replace(null, EquipmentContainer.SLOT_WEAPON)
        assertNull(SpellUtils.runeCost(player, requirements, false))
    }

    @Test fun allMissingRuneAmountsAreReportedTogether() = withPlayer { player ->
        player.inventory.add(Item(Items.COSMIC_RUNE_564), Item(Items.WATER_RUNE_555, 20))
        val session = player.details.session as MockSession
        session.clear()
        assertNull(SpellUtils.runeCost(player, arrayOf(
            Item(Items.COSMIC_RUNE_564, 3), Item(Items.WATER_RUNE_555, 30)
        ), true))
        PacketWriteQueue.flush()
        val messages = session.getPacketsWithOpcode(ServerProt.MESSAGE_GAME)
            .map { it.toString(Charsets.ISO_8859_1) }
        assertTrue(messages.any { "2 more cosmic runes" in it && "10 more water runes" in it })
    }

    @Test fun nonRuneRequirementCannotBeSubstituted() = withPlayer { player ->
        player.inventory.add(Item(Items.ELEMENTAL_RUNE_12850, 30))
        assertNull(SpellUtils.runeCost(player, arrayOf(Item(Items.UNPOWERED_ORB_567)), false))
    }

    @Test fun listenerReplacesStaleCostAndClearsFailedRequirements() = withPlayer { player ->
        val listener = ChargeOrbSpell()
        player.inventory.add(Item(Items.WATER_RUNE_555, 4))
        listener.requires(player, runes = arrayOf(Item(Items.WATER_RUNE_555, 2)))
        listener.requires(player, runes = arrayOf(Item(Items.WATER_RUNE_555, 3)))
        assertEquals(3, player.getAttribute("spell:runes", ArrayList<Item>()).single().amount)
        assertThrows(IllegalStateException::class.java) {
            listener.requires(player, runes = arrayOf(Item(Items.WATER_RUNE_555, 5)))
        }
        assertTrue(player.getAttribute("spell:runes", ArrayList<Item>()).isEmpty())
        assertEquals(4, player.inventory.getAmount(Items.WATER_RUNE_555))
    }

    @Test fun failedProductDoesNotConsumeRunesOrMaterials() = withPlayer { player ->
        val listener = ChargeOrbSpell()
        player.inventory.add(Item(Items.COSMIC_RUNE_564, 4), Item(Items.UNPOWERED_ORB_567))
        player.inventory.add(Item(Items.LOGS_1511, player.inventory.freeSlots()))
        listener.requires(player, runes = arrayOf(Item(Items.COSMIC_RUNE_564, 3)))
        assertFalse(listener.transactRunes(player) {
            removeItem(Items.UNPOWERED_ORB_567) && addItem(Items.WATER_ORB_571, 2)
        })
        assertEquals(4, player.inventory.getAmount(Items.COSMIC_RUNE_564))
        assertEquals(1, player.inventory.getAmount(Items.UNPOWERED_ORB_567))
        assertEquals(0, player.inventory.getAmount(Items.WATER_ORB_571))
    }

    @Test fun combatBaseSpellConsumesSharedCombinationCostAtomically() = withPlayer { player ->
        val spell = EnchantSpell(runes = arrayOf(Item(Items.EARTH_RUNE_557, 3), Item(Items.WATER_RUNE_555, 3)))
        player.inventory.add(Item(Items.MUD_RUNE_4698, 3))
        assertTrue(spell.meetsRequirements(player, false, false))
        assertEquals(3, player.inventory.getAmount(Items.MUD_RUNE_4698))
        assertTrue(spell.meetsRequirements(player, false, true))
        assertEquals(0, player.inventory.getAmount(Items.MUD_RUNE_4698))
        assertFalse(spell.meetsRequirements(player, false, true))
    }

    @Test fun ancientCombatSpellUsesTheSameCostPlanner() = withPlayer { player ->
        val spell = AncientSpell()
        player.skills.setStaticLevel(Skills.MAGIC, 99)
        player.skills.setLevel(Skills.MAGIC, 99)
        val runes = spell.castRunes!!.filterNotNull()
        for (rune in runes) player.inventory.add(rune.copy())
        assertTrue(spell.meetsRequirements(player, false, false))
        assertTrue(spell.meetsRequirements(player, false, true))
        for (rune in runes) assertEquals(0, player.inventory.getAmount(rune.id))
        assertFalse(spell.meetsRequirements(player, false, true))
    }

    @Test fun trapdoorConsumesCostWithoutCreatingAnOrb() = withPlayer { player ->
        val listener = ChargeOrbSpell()
        player.inventory.add(Item(Items.COSMIC_RUNE_564, 3), Item(Items.WATER_RUNE_555, 30),
            Item(Items.UNPOWERED_ORB_567))
        listener.requires(player, runes = arrayOf(Item(Items.COSMIC_RUNE_564, 3), Item(Items.WATER_RUNE_555, 30)))
        assertTrue(listener.transactRunes(player) { removeItem(Items.UNPOWERED_ORB_567) })
        assertEquals(0, player.inventory.getAmount(Items.UNPOWERED_ORB_567))
        assertEquals(0, player.inventory.getAmount(Items.COSMIC_RUNE_564))
        assertEquals(0, player.inventory.getAmount(Items.WATER_ORB_571))
    }
}
