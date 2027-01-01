package content.global.skill.agility.courses.skullball

import content.global.skill.agility.AgilityHandler
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Scenery as Locs

class SkullballNPC : NPCBehavior(NPCs.WAA_SKULLBALL_1659) {
    override fun tick(self: NPC): Boolean {
        val player = getAttribute<Player?>(self, "target", null) ?: return true
        if (getAttribute<NPC?>(player, SkullballCourse.BALL, null) !== self) {
            self.clear()
            return false
        }
        val course = SkullballCourse.active(player)
        if (!AgilityHandler.alive(player) || course == null || getWorldTicks() >= getAttribute(self, "skullball-expiry", Int.MAX_VALUE)) {
            SkullballCourse.clearBall(player)
            return false
        }
        val index = course.nextObstacle
        val goals = SkullballCourse.goals
        if (self.location == goals.last() && index != goals.lastIndex) {
            if (!getAttribute(self, "skullball-incomplete", false)) sendMessage(player, "You did not score all the goals.")
            setAttribute(self, "skullball-incomplete", true)
            return true
        }
        removeAttribute(self, "skullball-incomplete")
        if (self.location != goals.getOrNull(index)) return true
        if (index == 0) setAttribute(player, SkullballCourse.START_TIME, getWorldTicks())
        course.flag(index)
        if (index == goals.lastIndex) return false
        if (index == 0) sendMessage(player, "The clock has started. Finish within four minutes for the full reward.")
        if (index == goals.lastIndex - 1) sendMessage(player, "All ten goals scored! Shoot into the final goal.")
        getScenery(self.location)?.takeIf { it.id == Locs.GOAL_5146 }?.let { animateScenery(it, Animations.WAA_GOAL_FORWARD_1598) }
        SkullballCourse.showGoal(player)
        findLocalNPCs(player, intArrayOf(NPCs.WEREWOLF_TRAINER_1_1662))
            .minByOrNull { it.location.getDistance(self.location) }?.let {
                sendChat(it, listOf(
                    "You have truly gifted paws!",
                    "I've never seen anything like it!",
                    "Claws first - think later.",
                    "You need a few more skullball lessons.",
                    "Keep it up!",
                    "Don't give up the day job!",
                    "Pathetic!",
                    "What - a - goal !!!",
                    "That was just plain lucky."
                ).random())
            }

        return true
    }
}
