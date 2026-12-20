package content.region.wilderness.npc

import content.global.skill.summoning.familiar.Familiar
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.tools.secondsToTicks

class CorpController : MapArea, TickListener {

    companion object {
        var activePlayers = ArrayList<Player>()
        var corpBeast: NPC? = null
        var borders = ZoneBorders(2974, 4369, 3007, 4400)
    }

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(borders)

    override fun getRestrictions(): Array<ZoneRestriction> = arrayOf(ZoneRestriction.GRAVES, ZoneRestriction.RANDOM_EVENTS)

    override fun areaEnter(entity: Entity) {
        if (entity is Player) {
            if (!activePlayers.contains(entity)) activePlayers.add(entity)
            if (entity.familiarManager.hasFamiliar()) {
                entity.familiarManager.familiar.call()
            }
        } else if (entity is Familiar) {
            entity.setAttribute("corp-time-remaining", secondsToTicks(10))
        } else if (entity is NPC && entity.behavior is CorporealBeastNPC) {
            corpBeast = entity
        }
    }

    override fun areaLeave(
        entity: Entity,
        logout: Boolean,
    ) {
        if (entity is Player) {
            activePlayers.remove(entity)
        }
    }

    override fun tick() {
        if (activePlayers.size == 0) {
            corpBeast?.let {
                if (it.isActive && !DeathTask.isDead(it)) {
                    it.skills.lifepoints = it.skills.maximumLifepoints
                }
                val behavior = it.behavior as CorporealBeastNPC
                if (behavior.darkEnergyCore != null) {
                    behavior.darkEnergyCore!!.clear()
                    behavior.darkEnergyCore = null
                }
            }
        }

        if (corpBeast?.let { it.isActive && !DeathTask.isDead(it) } == true && activePlayers.isNotEmpty()) {
            for (player in activePlayers.toTypedArray()) {
                val familiar = player.familiarManager.familiar ?: continue
                val timeRemaining = getAttribute(familiar, "corp-time-remaining", -1)
                if (timeRemaining < 0 || !borders.insideBorder(familiar)) continue
                if (timeRemaining == 0) {
                    val healBy = familiar.skills.lifepoints / 4
                    player.familiarManager.dismiss()
                    corpBeast?.skills?.heal(healBy)
                    sendMessage(familiar.owner, "The Beast devoured your familiar!")
                    continue
                }
                setAttribute(familiar, "corp-time-remaining", timeRemaining - 1)
            }
        }
    }
}
