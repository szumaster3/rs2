package content.global.skill.cooking.cookables

import core.game.node.item.Item
import shared.consts.Items

/**
 * Dairy preparation and churning products.
 */
internal object Dairy {
    val CHOCOLATEY_MILK = RecipeDefinition(Items.CHOCOLATE_DUST_1975, Items.BUCKET_OF_MILK_1927, Items.CHOCOLATEY_MILK_1977, 4, message = "You mix the chocolate dust into the milk.")

    /**
     * Represents dairy products.
     */
    enum class Churnable(val product: Item, val level: Int, val xp: Double) {
        BUCKET_OF_MILK(Item(Items.BUCKET_OF_MILK_1927), 1, 0.0),
        CREAM(Item(Items.POT_OF_CREAM_2130), 21, 23.0),
        BUTTER(Item(Items.PAT_OF_BUTTER_6697), 38, 40.0),
        CHEESE(Item(Items.CHEESE_1985), 48, 64.0);

        override fun toString(): String = name.lowercase().replace("_", " ").replace("bucket of ", "")


        companion object {

            /**
             * Returns the production time in game ticks, rounded up to a whole tick.
             */
            fun getChurnDelay(ingredient: Churnable, product: Churnable): Int = when (ingredient) {
                BUCKET_OF_MILK -> when (product) {
                    CREAM -> 10
                    BUTTER -> 20
                    CHEESE -> 27
                    else -> 0
                }

                CREAM -> when (product) {
                    BUTTER -> 10
                    CHEESE -> 17
                    else -> 0
                }

                BUTTER -> if (product == CHEESE) 7 else 0
                CHEESE -> 0
            }
        }
    }
}
