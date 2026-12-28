package content

import TestUtils
import content.data.consumables.Consumables
import content.data.consumables.effects.OverloadTimer
import core.game.node.entity.skill.Skills
import content.global.skill.herblore.CoconutProcessingPlugin
import content.global.skill.herblore.GrindItemPlugin
import content.global.skill.herblore.HerbTarMixingPlugin
import content.global.skill.herblore.BarbarianMixingPlugin
import content.global.skill.herblore.PotionMixingPlugin
import content.global.skill.herblore.FinishedPotion
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class HerbloreTests {
    private fun handler(first: Int, second: Int) = InteractionListeners.get(first, second, IntType.ITEM.ordinal)

    @Test fun recipeListenersRegisterOnlyValidPairs() {
        TestUtils.preTestSetup()
        PotionMixingPlugin().defineListeners()
        BarbarianMixingPlugin().defineListeners()
        HerbTarMixingPlugin().defineListeners()
        GrindItemPlugin().defineListeners()

        assertNotNull(handler(Items.CLEAN_TORSTOL_269, Items.EXTREME_MAGIC_3_15321))
        assertNotNull(handler(Items.CLEAN_TORSTOL_269, Items.EXTREME_ATTACK_3_15309))
        assertNull(handler(Items.CLEAN_TORSTOL_269, Items.EXTREME_ATTACK_2_15310))

        assertNotNull(handler(Items.RUBIUM_12630, Items.GUAM_POTION_UNF_91))
        assertNull(handler(Items.RUBIUM_12630, Items.RANARR_POTION_UNF_99))
        assertNotNull(handler(Items.CLEAN_IRIT_259, Items.COCONUT_MILK_5935))
        assertNull(handler(Items.CLEAN_GUAM_249, Items.COCONUT_MILK_5935))
        assertNotNull(handler(Items.ATTACK_POTION_2_123, Items.ROE_11324))
        assertNotNull(handler(Items.ATTACK_POTION_2_123, Items.CAVIAR_11326))
        assertNull(handler(Items.ENERGY_POTION_2_3012, Items.ROE_11324))
        assertNotNull(handler(Items.ENERGY_POTION_2_3012, Items.CAVIAR_11326))
        assertNotNull(handler(Items.CLEAN_GUAM_249, Items.SWAMP_TAR_1939))
        assertNotNull(handler(Items.CLEAN_GUAM_249, Items.PESTLE_AND_MORTAR_233))
    }

    @Test fun overloadRequiresAllFivePotionsAndReturnsFourVials() {
        TestUtils.preTestSetup()
        val recipe = FinishedPotion.OVERLOAD.recipe
        TestUtils.getMockPlayer("overload").use { player ->
            val inv = player.inventory
            inv.clear(false)
            val inputs = listOf(Items.CLEAN_TORSTOL_269, Items.EXTREME_ATTACK_3_15309, Items.EXTREME_DEFENCE_3_15317,
                Items.EXTREME_STRENGTH_3_15313, Items.EXTREME_MAGIC_3_15321)
            for (id in inputs) assertTrue(inv.add(Item(id)))
            assertEquals(0, recipe.available(player))
            assertFalse(recipe.mix(player))
            for (id in inputs) assertEquals(1, inv.getAmount(id))
            assertTrue(inv.add(Item(Items.EXTREME_RANGING_3_15325)))
            assertEquals(1, recipe.available(player))
            assertTrue(recipe.mix(player))
            for (id in inputs) assertEquals(0, inv.getAmount(id))
            assertEquals(0, inv.getAmount(Items.EXTREME_RANGING_3_15325))
            assertEquals(4, inv.getAmount(Items.VIAL_229))
            assertEquals(1, inv.getAmount(Items.OVERLOAD_3_15333))
        }
    }

    @Test fun extremeRangingUsesFiveSpikesPerPotion() {
        TestUtils.preTestSetup()
        val recipe = FinishedPotion.EXTREME_RANGING.recipe
        TestUtils.getMockPlayer("spikes").use { player ->
            val inv = player.inventory
            inv.clear(false)
            assertTrue(inv.add(Item(recipe.base), Item(recipe.base), Item(Items.GRENWALL_SPIKES_12539, 9)))
            assertEquals(1, recipe.available(player))
            assertTrue(recipe.mix(player))
            assertFalse(recipe.mix(player))
            assertEquals(4, inv.getAmount(Items.GRENWALL_SPIKES_12539))
            assertEquals(1, inv.getAmount(recipe.base))
        }
    }

    @Test fun sanfewPreservesDosesAndAwardsXpAtEachStep() {
        TestUtils.preTestSetup()
        val recipes = FinishedPotion.values().map { it.recipe }
        val bases = listOf(Items.SUPER_RESTORE_1_3030, Items.SUPER_RESTORE_2_3028, Items.SUPER_RESTORE_3_3026, Items.SUPER_RESTORE_4_3024)
        val products = listOf(Items.SANFEW_SERUM_1_10931, Items.SANFEW_SERUM_2_10929, Items.SANFEW_SERUM_3_10927, Items.SANFEW_SERUM_4_10925)
        for ((index, base) in bases.withIndex()) {
            var current = base
            var total = 0.0
            for (ingredient in listOf(Items.UNICORN_HORN_DUST_235, Items.CLEAN_SNAKE_WEED_1526, Items.NAIL_BEAST_NAILS_10937)) {
                val recipe = recipes.single { it.base == current && it.ingredient == ingredient }
                assertTrue(recipe.xp > 0)
                total += recipe.xp
                current = recipe.product
            }
            assertEquals(products[index], current)
            assertEquals(96.0 + index * 32, total)
        }
    }

    @Test fun overloadChecksHealthAndExpiresAfterFiveMinutes() {
        TestUtils.preTestSetup()
        TestUtils.getMockPlayer("overdose").use { player ->
            val inv = player.inventory
            inv.clear(false)
            val skills = player.skills
            for (id in listOf(Skills.HITPOINTS, Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE, Skills.RANGE, Skills.MAGIC)) {
                skills.setStaticLevel(id, 99)
                skills.setLevel(id, 99)
            }
            assertTrue(inv.add(Item(Items.OVERLOAD_3_15333)))
            val potion = Consumables.OVERLOAD.consumable
            skills.updateHitpoints(50)
            potion.consume(requireNotNull(inv[0]), player)
            assertEquals(Items.OVERLOAD_3_15333, inv[0]?.id)
            skills.updateHitpoints(99)
            potion.consume(requireNotNull(inv[0]), player)
            val timer = requireNotNull(player.timers.getTimer<OverloadTimer>())
            potion.consume(requireNotNull(inv[0]), player)
            assertEquals(Items.OVERLOAD_2_15334, inv[0]?.id)
            assertEquals(125, skills.getLevel(Skills.ATTACK))
            assertEquals(122, skills.getLevel(Skills.RANGE))
            assertEquals(106, skills.getLevel(Skills.MAGIC))
            for (hp in listOf(89, 89, 79, 79, 69, 69, 59, 59, 49, 49)) {
                assertTrue(timer.run(player))
                assertEquals(hp, skills.lifepoints)
            }
            skills.setLevel(Skills.ATTACK, 99)
            repeat(15) { assertTrue(timer.run(player)) }
            assertEquals(125, skills.getLevel(Skills.ATTACK))
            repeat(474) { assertTrue(timer.run(player)) }
            assertFalse(timer.run(player))
            assertEquals(99, skills.lifepoints)
            assertEquals(99, skills.getLevel(Skills.ATTACK))
            assertEquals(99, skills.getLevel(Skills.MAGIC))
        }
    }

    @Test fun pouringCoconutMilkPreservesBothSlots() {
        TestUtils.preTestSetup()
            CoconutProcessingPlugin().defineListeners()
        TestUtils.getMockPlayer("coconut").use { player ->
            val inv = player.inventory
            inv.clear(false)
            assertTrue(inv.add(Item(Items.COCONUT_5976), Item(Items.VIAL_229)))
            val pour = requireNotNull(handler(Items.COCONUT_5976, Items.VIAL_229))
            assertTrue(pour(player, requireNotNull(inv[0]), requireNotNull(inv[1])))
            assertEquals(Items.COCONUT_SHELL_5978, inv[0]?.id)
            assertEquals(Items.COCONUT_MILK_5935, inv[1]?.id)
        }
    }
}
