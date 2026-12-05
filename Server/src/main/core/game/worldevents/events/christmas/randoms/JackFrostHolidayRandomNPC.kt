package core.game.worldevents.events.christmas.randoms

import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.world.map.path.Pathfinder
import core.game.world.update.flag.context.Graphics
import core.game.worldevents.events.HolidayRandomEventNPC
import core.tools.minutesToTicks
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Graphics as Gfx

class JackFrostHolidayRandomNPC : HolidayRandomEventNPC(NPCs.XMAS08_JACK_VISIBLE_8517) {
    override fun init() {
        ticksLeft = minutesToTicks(1)
        spawnLocation = getPathableRandomLocalCoordinate(this, 3, player.location)
        super.init()
    }

    override fun tick() {
        if (getWorldTicks() % 5 == 0) {
            if (this.location.withinDistance(player.location, 1) ||
                this.location.getDistance(player.location).toInt() > 3
            ) {
                val path = Pathfinder.find(this, getPathableRandomLocalCoordinate(this, 3, player.location))
                path.walkValidated(this)
            } else {
                throwSnowball()
            }
        }
        super.tick()
    }

    override fun talkTo(npc: NPC) {
        sendMessage(player, "He does not seem interested in talking.")
    }

    override fun follow() {
    }

    private fun throwSnowball() {
        queueScript(this, 0, QueueStrength.SOFT) { stage: Int ->
            when (stage) {
                0 -> {
                    face(this, player)
                    visualize(this, 7530, -1)
                    return@queueScript delayScript(this, 1)
                }

                1 -> {
                    Projectile.create(this, player, 861, 30, 10).send()
                    return@queueScript delayScript(this, this.location.getDistance(player.location).toInt())
                }

                2 -> {
                    player.graphics(Graphics(Gfx.GUB_XMAS_HUMAN_SNOWBALL_IMPACT_2_1282))
                    playGlobalAudio(player.location, Sounds.GUBLINCH_SNOWBALL_3295)
                    return@queueScript stopExecuting(this)
                }

                else -> return@queueScript stopExecuting(this)
            }
        }
    }
}
