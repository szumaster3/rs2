package content.global.ame.event.surprise_exam

import content.data.GameAttributes
import content.global.plugin.iface.ExperienceInterface
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs

/**
 * Handles the pattern recognition interactions.
 */
class PatternRecognitionPlugin : InteractionListener {

    override fun defineListeners() {
        on(MORDAUT, IntType.NPC, "talk-to") { player, node ->
            face(player, Location.create(1886, 5024, 0))
            val examComplete = getAttribute(player, GameAttributes.RE_PATTERN_CORRECT, 0) == 3
            openDialogue(player, MordautDialogue(examComplete), node.asNpc())
            return@on true
        }

        on(SurpriseExamUtils.SE_DOORS, IntType.SCENERY, "open") { player, node ->
            val correctDoor = getAttribute(player, GameAttributes.RE_PATTERN_OBJ, -1)

            if (correctDoor == -1) {
                sendDialogue(player, "I should probably speak with Mr. Mordaut first.")
                return@on true
            }

            if (node.id == correctDoor) {
                SurpriseExamUtils.cleanup(player)
                return@on true
            }

            sendDialogue(player, "The door won't budge. Perhaps I should, ask for directions.")
            return@on true
        }

        on(BOOK_OF_KNOWLEDGE, IntType.ITEM, "read") { player, _ ->
            setAttribute(player, "caller") { skill: Int, p: Player ->
                if (p.inventory.remove(Item(BOOK_OF_KNOWLEDGE))) {
                    val level = p.skills.getStaticLevel(skill)
                    val experience = level * 15.0
                    p.skills.addExperience(skill, experience)
                }
            }
            openInterface(player, ExperienceInterface.COMPONENT_ID)
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, MORDAUT) { _, _ ->
            return@setDest Location.create(1886, 5025, 0)
        }
    }

    companion object {
        private const val MORDAUT = NPCs.MR_MORDAUT_6117
        private const val BOOK_OF_KNOWLEDGE = Items.BOOK_OF_KNOWLEDGE_11640
    }
}
