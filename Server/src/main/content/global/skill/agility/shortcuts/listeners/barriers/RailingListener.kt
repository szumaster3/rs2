package content.global.skill.agility.shortcuts.listeners.barriers

import content.data.Quests
import content.global.skill.agility.shortcuts.canUseShortcut
import content.global.skill.agility.shortcuts.data.Railing
import content.global.skill.agility.shortcuts.forceMoveShortcut
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles squeeze-through shortcuts.
 * @author Vexia
 */
class RailingListener : InteractionListener {
    override fun defineListeners() {
        for (railing in Railing.values()) {
            on(railing.id, IntType.SCENERY, "squeeze-through") { player, _ ->
                val level = railing.level
                if (level != null && !canUseShortcut(player, level)) return@on true
                val start = player.location
                val direction = railing.direction(start)
                forceMoveShortcut(player, start, start.transform(direction, 1), Animation(Animations.RAILING_SQUEEZE_3844), direction) {
                    sendMessage(player, "You squeeze through the loose railing.")
                }
                true
            }
        }

        on(Scenery.LOOSE_RAILING_19171, IntType.SCENERY, "squeeze-through") { player, node ->
            if (!canUseShortcut(player, 1)) return@on true
            val eastbound = player.location.x <= 2522
            val start = if (eastbound) node.location else node.location.transform(1, 0, 0)
            val end = start.transform(if (eastbound) 1 else -1, 0, 0)
            forceMoveShortcut(player, start, end, Animation(Animations.ROGUESDEN_CONTORTION_2240)) {
                player.skills.addExperience(Skills.AGILITY, 1.0, true)
            }
            return@on true
        }

        on(intArrayOf(Scenery.ORNATE_RAILING_9334, Scenery.ORNATE_RAILING_9337), IntType.SCENERY, "squeeze-through") { player, node ->
            if (!isQuestComplete(player, Quests.PRIEST_IN_PERIL.questName)) {
                sendDialogue(player, "You need to have completed Priest in Peril in order to do this.")
                return@on true
            }

            if (!hasShortcutLevel(player, 66)) return@on true

            val direction = when (node.id) {
                Scenery.ORNATE_RAILING_9334 -> Direction.WEST
                Scenery.ORNATE_RAILING_9337 -> if (player.location.y < node.location.y) Direction.NORTH else Direction.SOUTH
                else -> Direction.getLogicalDirection(player.location, node.location)
            }

            val start = if (node.id == Scenery.ORNATE_RAILING_9334) Location(3424, 3476, 0) else player.location

            forceMoveShortcut(
                player,
                start,
                start.transform(direction, 1),
                Animation(Animations.ROGUESDEN_CONTORTION_2240),
                direction
            )

            rewardXP(player, Skills.AGILITY, 1.0)
            true
        }

        on(Scenery.ROCK_PASSAGE_29099, IntType.SCENERY, "squeeze-through") { player, _ ->
            if (!hasShortcutLevel(player, 29)) return@on true

            val start = player.location
            val end = start.transform(0, if (start.y == 2871) -2 else 2, 0)

            forceMoveShortcut(
                player,
                start,
                end,
                Animation(Animations.ROGUESDEN_CONTORTION_2240)
            )
            return@on true
        }
    }
}
