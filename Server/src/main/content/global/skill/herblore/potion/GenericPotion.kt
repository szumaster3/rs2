package content.global.skill.herblore.potion

/**
 * Represents a generic potion.
 * @author 'Vexia
 */
class GenericPotion(
    val base: Int, val ingredient: Int, val level: Int, val experience: Double, val product: Int?
) {

    companion object {

        /**
         * Creates a [GenericPotion] from an unfinished potion.
         *
         * @param potion The unfinished potion.
         * @return The generic potion.
         */
        fun transform(potion: UnfinishedPotion): GenericPotion = potion.recipe

        /**
         * Creates a [GenericPotion] from a finished potion.
         *
         * @param potion The finished potion.
         * @return The generic potion.
         */
        fun transform(potion: FinishedPotion): GenericPotion = potion.recipe
    }
}