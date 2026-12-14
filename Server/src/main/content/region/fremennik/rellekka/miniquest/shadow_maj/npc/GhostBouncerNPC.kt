package content.region.fremennik.rellekka.miniquest.shadow_maj.npc

import content.region.fremennik.rellekka.miniquest.shadow_maj.GeneralShadow
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.*

/**
 * Handles the Ghost Bouncer NPC.
 */
@Initializable
class GhostBouncerNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC =
        GhostBouncerNPC(id, location)

    override fun finalizeDeath(killer: Entity?) {
        val player = killer as? Player ?: return super.finalizeDeath(killer)

        if (GeneralShadow.getShadowProgress(player) != 4 ||
            !getAttribute(player, GeneralShadow.GS_RECEIVED_SEVERED_LEG, false) ||
            !removeItem(player, Items.SEVERED_LEG_10857)
        ) return super.finalizeDeath(killer)

        lock(player, 10)

        val start = Projectile.getLocation(player)
        val target = Location.getRandomLocation(start, 5, true)

        queueScript(player,1,QueueStrength.SOFT) { stage ->
            when (stage) {
                0 -> {
                    sendMessage(player, "You grab the severed leg and throw it to distract the hound.")
                    playAudio(player, Sounds.SEVERED_LEG_ATTACK_3415)
                    spawnProjectile(start, target, Graphics.SHADOW_MAJ_SEVERED_LEG_SPOT_1024, 40, 30, 1, 250, 0)
                    return@queueScript delayScript(player, 1)
                }
                1 -> {
                    sendChat(player, "Away, darn spot!")
                    return@queueScript delayScript(player, 1)
                }
                2 -> {
                    animate(player, Animation(Animations.SHADOW_MAJ_SEVERED_LEG_HUMAN_THROW_5812))
                    return@queueScript delayScript(player, 6)
                }
                3 -> {
                    if (GeneralShadow.getShadowProgress(player) != 4) return@queueScript stopExecuting(player)
                    rewardXP(player, Skills.SLAYER, 2000.0)
                    sendItemDialogue(player, Items.SHADOW_SWORD_10858, "You receive a shadow sword and 2000 Slayer xp.")
                    addItemOrDrop(player, Items.SHADOW_SWORD_10858)
                    GeneralShadow.setShadowProgress(player, 5)
                    return@queueScript stopExecuting(player)
                }
                else -> return@queueScript stopExecuting(player)
            }
        }

        super.finalizeDeath(killer)
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SHADOW_MAJ_BOUNCER_5565)

    companion object {
        @JvmStatic
        fun spawnGhostBouncer(player: Player) {
            val ghostBouncer = GhostBouncerNPC(NPCs.SHADOW_MAJ_BOUNCER_5565).apply {
                location = Location(1761, 4705, 0)
                isRespawn = false
                isWalks = true
                isAggressive = true
                isActive = true
            }

            GameWorld.Pulser.submit(object : Pulse(14, player) {
                override fun pulse(): Boolean {
                    if (player.location.regionId != ghostBouncer.location.regionId ||
                        GeneralShadow.getShadowProgress(player) != 4 ||
                        !inInventory(player, Items.SEVERED_LEG_10857)
                    ) return true
                    ghostBouncer.init()
                    ghostBouncer.attack(player)
                    return true
                }
            })
        }
    }
}
