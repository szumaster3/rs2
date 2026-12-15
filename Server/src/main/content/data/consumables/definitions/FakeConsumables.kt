package content.data.consumables.definitions

import core.game.consumable.Consumable
import core.game.consumable.FakeConsumable
import shared.consts.Items

/**
 * Non-consumable item definitions with consumption feedback.
 */
internal enum class FakeConsumables(val consumable: Consumable) {
    SEAWEED_SANDWICH(FakeConsumable(intArrayOf(Items.SEAWEED_SANDWICH_3168), "You really, really do not want to eat that.")),
    POISONED_CHEESE(FakeConsumable(intArrayOf(Items.POISONED_CHEESE_6768), "Ummm... let me think about this one.....No! That would be stupid.")),
    BLACK_MUSHROOM(FakeConsumable(intArrayOf(Items.BLACK_MUSHROOM_4620), "Eugh! It tastes horrible, and stains your fingers black.")),
    TENTI_PINEAPPLE(FakeConsumable(intArrayOf(Items.TENTI_PINEAPPLE_1851), "Try using a knife to slice it into pieces.")),
    PINEAPPLE(FakeConsumable(intArrayOf(Items.PINEAPPLE_2114), "Try using a knife to slice it into pieces.")),
    WATERMELON(FakeConsumable(intArrayOf(Items.WATERMELON_5982), "You can't eat it whole; maybe you should cut it up.")),
    ASGOLDIAN_ALE(FakeConsumable(intArrayOf(Items.ASGOLDIAN_ALE_7508), "I don't think I'd like gold in beer thanks. Leave it for the dwarves.")),
    BLAMISH_OIL(FakeConsumable(intArrayOf(Items.BLAMISH_OIL_1582), "You know... I'd really rather not.")),
    SERUM_207(FakeConsumable(intArrayOf(Items.SERUM_207_4_3408, Items.SERUM_207_3_3410, Items.SERUM_207_2_3412, Items.SERUM_207_1_3414), "You cannot drink this liquid.")),
    SERUM_208(FakeConsumable(intArrayOf(Items.SERUM_208_4_3416, Items.SERUM_208_3_3417, Items.SERUM_208_2_3418, Items.SERUM_208_1_3419), "You cannot drink this liquid.")),
    OLIVE_OIL(FakeConsumable(intArrayOf(Items.OLIVE_OIL_4_3422, Items.OLIVE_OIL_3_3424, Items.OLIVE_OIL_2_3426, Items.OLIVE_OIL_1_3428), "You cannot drink this liquid.")),
    SACRED_OIL(FakeConsumable(intArrayOf(Items.SACRED_OIL_4_3430, Items.SACRED_OIL_3_3432, Items.SACRED_OIL_2_3434, Items.SACRED_OIL_1_3436), "You cannot drink this liquid."));
}