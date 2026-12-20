package content.region.karamja.tbw.quest.junglepotion.plugin

import content.data.Quests
import content.global.skill.herblore.herb.HerbItem

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Scenery
import core.game.node.scenery.Scenery as SceneryNode

/**
 * Handles the Jungle Potion quest interactions.
 */
class JunglePotionListener : InteractionListener {

    /**
     * Data on objects to be searched in the quest.
     */
    enum class Herb(
        val objectId: Int,
        herb: HerbItem,
        val stage: Int,
        val clue: String,
        val animationId: Int = Animations.CAGED_800,
    ) {
        JUNGLE_VINE(
            Scenery.MARSHY_JUNGLE_VINE_2575, HerbItem.SNAKE_WEED, 10,
            "It grows near vines in an area to the south west where the ground turns soft and the water kisses your feet.",
            Animations.HUMAN_OPENINGCHEST_MID_2094
        ),
        PALM_TREE(
            Scenery.PALM_TREE_2577, HerbItem.ARDRIGAL, 20,
            "You are looking for Ardrigal. It is related to the palm and grows in its brothers shady profusion."
        ),
        SITO_FOIL(
            Scenery.SCORCHED_EARTH_2579, HerbItem.SITO_FOIL, 30,
            "You are looking for Sito Foil, and it grows best where the ground has been blackened by the living flame."
        ),
        VOLENCIA_MOSS(
            Scenery.ROCK_2581, HerbItem.VOLENCIA_MOSS, 40,
            "You are looking for Volencia Moss. It clings to rocks for its existence. It is difficult to see, so you must search for it well."
        ),
        ROGUES_PURSE(
            Scenery.FUNGUS_COVERED_CAVERN_WALL_32106, HerbItem.ROGUES_PUSE, 50,
            "It inhabits the darkness of the underground, and grows in the caverns to the north. A secret entrance to the caverns is set into the northern cliffs, be careful Bwana.",
            Animations.HUMAN_PICK_WALL_MIDDLE_2097
        );

        val herbId: Int = herb.herb.id
        val productId: Int = herb.product.id

        /**
         * The higher the value, the harder it is to find the herb.
         */
        val successChance: Int get() = if (this == ROGUES_PURSE) 4 else 3

        companion object {
            private val BY_ID = values().associateBy { it.objectId }
            private val BY_STAGE = values().associateBy { it.stage }

            fun forId(id: Int): Herb? = BY_ID[id]
            fun forStage(stage: Int): Herb? = BY_STAGE[stage]
        }
    }

    override fun defineListeners() {

        /*
         * Handles searching the jungle scenery for herbs.
         */

        on(HERB_OBJECTS, IntType.SCENERY, "search") { player, node ->
            val herb = Herb.forId(node.id) ?: return@on true
            val scenery = node.asScenery()

            if (getQuestStage(player, Quests.JUNGLE_POTION.questName) < herb.stage) {
                sendMessage(player, "Unfortunately, you find nothing of interest.", 1)
                return@on true
            }

            searchForHerb(player, scenery, herb)
            return@on true
        }

        /*
         * Handles searching the rocks.
         */

        on(Scenery.ROCKS_2584, IntType.SCENERY, "search") { player, _ ->
            openDialogue(player, "jogre_dialogue")
            return@on true
        }

        /*
         * Handles climbing the hand holds.
         */

        on(Scenery.HAND_HOLDS_2585, IntType.SCENERY, "climb") { player, _ ->
            openDialogue(player, "jogre_dialogue", true, true)
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, Scenery.HAND_HOLDS_2585) { _, _ ->
            Location.create(2830, 9521, 0)
        }
    }

    /**
     * Repeats the search attempt.
     */
    private fun searchForHerb(player: Player, scenery: SceneryNode, herb: Herb) {
        val animation = Animation.create(herb.animationId)

        queueScript(player, 0, QueueStrength.WEAK) {
            if (!scenery.isActive || getQuestStage(player, Quests.JUNGLE_POTION.questName) < herb.stage) {
                return@queueScript stopExecuting(player)
            }
            if (!clockReady(player, Clocks.SKILLING)) return@queueScript false

            if (freeSlots(player) < 1) {
                sendMessage(player, "You don't have enough inventory space.")
                return@queueScript stopExecuting(player)
            }

            player.animate(animation)
            sendMessage(player, "You search the area...")

            if (RandomFunction.random(herb.successChance) == 1) {
                if (addItem(player, herb.herbId)) {
                    replaceScenery(scenery, scenery.id + 1, 80)
                    sendItemDialogue(player, herb.herbId, "You find a grimy herb.")
                }
                return@queueScript stopExecuting(player)
            }

            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
        }
    }

    companion object {
        private val HERB_OBJECTS = Herb.values().map { it.objectId }.toIntArray()
    }
}
