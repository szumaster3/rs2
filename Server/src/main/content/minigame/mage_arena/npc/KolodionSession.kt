package content.minigame.mage_arena.npc

import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.NPCs

/**
 * Manages the player Kolodion encounter and introduction.
 * @author Vexia
 */
class KolodionSession private constructor(val player: Player) {
    private val data = player.savedData.activityData
    private val form = KolodionNPC.KolodionType.values().getOrNull(data.mageArenaBoss)
        ?.takeUnless { it == KolodionNPC.KolodionType.END } ?: KolodionNPC.KolodionType.HUMAN
    private val kolodion = KolodionNPC(form.npcId, Location.getRandomLocation(Location(3104, 3932, 0), 2, true), this)
    private var spawned = false
    private var introducing = false
    private var closed = false

    /**
     * Runs the NPC-driven teleport independently of interruptible actions.
     */
    fun start(caster: NPC) {
        if (closed || introducing || spawned) return
        introducing = true
        data.mageArenaStage = 1
        data.mageArenaBoss = form.ordinal

        lock(player, 8)
        stopWalk(caster)

        queueScript(player, 1, QueueStrength.SOFT) { stage ->
            if (!isCurrent() || !player.isActive || DeathTask.isDead(player)) {
                close()
                return@queueScript stopExecuting(player)
            }

            when (stage) {
                0 -> {
                    caster.face(player)
                    caster.animate(Animation(Animations.HUMAN_CASTING_811))
                    if (!teleport(player, ARENA_TILE, TeleportManager.TeleportType.NORMAL)) {
                        close()
                        return@queueScript stopExecuting(player)
                    }
                    return@queueScript delayScript(player, 6)
                }

                1 -> {
                    if (player.location != ARENA_TILE) {
                        close()
                        return@queueScript stopExecuting(player)
                    }

                    resetAnimator(player)
                    kolodion.init()
                    spawned = true
                    face(kolodion, player, 1)
                }

                2 -> sendChat(kolodion, if (form == KolodionNPC.KolodionType.HUMAN) {
                    "You must prove yourself... now!"
                } else {
                    "Let us continue with our battle."
                })

                3 -> {
                    introducing = false
                    unlock(player)
                    kolodion.isCommenced = true
                    kolodion.setRandomSpell()
                    kolodion.properties.combatPulse.attack(player)
                    return@queueScript stopExecuting(player)
                }
            }

            return@queueScript delayScript(player, 1)
        }
    }

    /**
     * Checks whether this encounter still belongs to the player.
     */
    fun isCurrent(): Boolean = !closed && getSession(player) === this

    /**
     * Completes the duel and returns the player to the chamber.
     */
    fun finish() {
        if (!isCurrent()) return
        data.mageArenaStage = 2
        data.mageArenaBoss = KolodionNPC.KolodionType.END.ordinal
        teleport(player, RETURN_TILE)
        unlock(player)
        close()

        runTask(player, 1) {
            val npc = findLocalNPC(player, NPCs.KOLODION_905) ?: return@runTask
            stopWalk(npc)
            npc.faceLocation(player.location)
            openDialogue(player, NPCs.KOLODION_905, npc, true)
        }
    }

    /**
     * Removes the encounter without resetting the saved boss progress.
     */
    fun close() {
        if (closed) return
        val current = isCurrent()
        closed = true
        if (current) player.removeExtension(KolodionSession::class.java)
        if (spawned && kolodion.isActive) kolodion.clear()
        if (current && introducing && !DeathTask.isDead(player)) unlock(player)
        introducing = false
    }

    companion object {
        private val ARENA_TILE = Location(3105, 3934, 0)
        val RETURN_TILE = Location(2540, 4717, 0)

        fun create(player: Player): KolodionSession {
            getSession(player)?.close()
            return KolodionSession(player).also { player.addExtension(KolodionSession::class.java, it) }
        }

        fun getSession(player: Player): KolodionSession? = player.getExtension(KolodionSession::class.java)
    }
}
