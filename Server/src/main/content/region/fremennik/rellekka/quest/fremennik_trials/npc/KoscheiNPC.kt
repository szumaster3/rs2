package content.region.fremennik.rellekka.quest.fremennik_trials.npc

import core.api.addItemOrDrop
import core.api.submitWorldPulse
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.repository.Repository
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents Koschei the Deathless NPC.
 * @author NixWigton
 */
class KoscheiNPC(id: Int = 0, location: Location? = null, session: KoscheiSession? = null) : AbstractNPC(id, location) {
    val session: KoscheiSession?
    var type: KoscheiType?
    private var isCommenced = false
    private var ending = false

    init {
        this.isWalks = true
        this.session = session
        this.isRespawn = false
        type = KoscheiType.forId(id)
    }

    override fun init() {
        super.init()
        if (session != null && session.isCurrent) {
            submitWorldPulse(KoscheiSpawnPulse(session.player, this))
        } else {
            session?.close()
        }
    }

    override fun handleTickActions() {
        super.handleTickActions()
        if (session == null) {
            return
        }
        if (!session.isCurrent) {
            session.close()
            return
        }
        if (isCommenced && !properties.combatPulse.isAttacking) {
            properties.combatPulse.attack(session.player)
        }
    }

    override fun startDeath(killer: Entity?) {
        val fight = session
        val form = type
        if (fight == null || form == null || killer !== fight.player) {
            super.startDeath(killer)
            return
        }
        if (!fight.isCurrent || ending || !isCommenced) return
        isCommenced = false
        if (form != KoscheiType.FOURTH_FORM) {
            form.transform(this, fight.player)
            return
        }
        ending = true
        if (fight.awardVote()) {
            fight.player.sendMessage("Congratulations! You have completed the warriors trial!")
            addItemOrDrop(fight.player, Items.FREMENNIK_BLADE_3757, 1)
        }
        fight.close()
    }

    override fun sendImpact(state: BattleState?) {
        if (state == null) return
        val fight = session
        if (fight == null || !fight.isCurrent || !isCommenced || state.victim !== fight.player) {
            state.neutralizeHits()
            return
        }
        val player = fight.player
        if (type == KoscheiType.FOURTH_FORM) {
            val hp = player.skills.lifepoints
            if (hp <= 0) {
                state.neutralizeHits()
                return
            }
            if (hp == 1) {
                ending = true
                isCommenced = false
                state.neutralizeHits()
                properties.combatPulse.stop()
                player.properties.combatPulse.stop()
                player.fullRestore()
                submitWorldPulse(FightEndPulse(player, this))
                return
            }
            player.skills.decrementPrayerPoints(player.skills.prayerPoints)
            // Leave the player alive for the scripted defeat on the next swing.
            state.estimatedHit = state.estimatedHit.coerceAtMost(hp - 1)
            state.secondaryHit = state.secondaryHit.coerceAtMost(hp - 1 - state.estimatedHit.coerceAtLeast(0))
        }
        super.sendImpact(state)
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = KoscheiNPC(id, location, null)

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        return canSelectTarget(entity)
    }

    override fun canSelectTarget(target: Entity): Boolean =
        isCommenced && session != null && session.isCurrent && target === session.player

    override fun getIds(): IntArray =
        intArrayOf(
            NPCs.KOSCHEI_THE_DEATHLESS_1290,
            NPCs.KOSCHEI_THE_DEATHLESS_1291,
            NPCs.KOSCHEI_THE_DEATHLESS_1292,
            NPCs.KOSCHEI_THE_DEATHLESS_1293,
        )

    /**
     * Enum representing the transformation phases of Koschei NPC.
     * @author NixWigton
     */
    enum class KoscheiType(var npcId: Int, var appearMessage: String?, vararg var appearDialogues: String?) {
        FIRST_FORM(NPCs.KOSCHEI_THE_DEATHLESS_1290, "You must prove yourself... now!"),
        SECOND_FORM(NPCs.KOSCHEI_THE_DEATHLESS_1291, "This is only the beginning; you can't beat me!", "It seems you have some idea of combat after all,", "outerlander! I will not hold back so much this time!"),
        THIRD_FORM(NPCs.KOSCHEI_THE_DEATHLESS_1292, "Foolish mortal; I am unstoppable.", "Impressive start... But now we fight for real!"),
        FOURTH_FORM(NPCs.KOSCHEI_THE_DEATHLESS_1293, "Aaaaaaaarrgghhhh! The power!", "You show some skill at combat... I will hold back no", "longer! This time you lose your prayer however, and", "fight like a warrior!"),
        ;

        fun transform(koschei: KoscheiNPC, player: Player) {
            val newType = next()
            koschei.lock()
            player.properties.combatPulse.stop()
            koschei.properties.combatPulse.stop()
            koschei.walkingQueue.queue.clear()
            koschei.animate(Animation(Animations.SANCTUARY_1057))
            koschei.type = newType
            koschei.transform(newType.npcId)
            submitWorldPulse(KoscheiSpawnPulse(player, koschei))
        }

        operator fun next(): KoscheiType = values()[ordinal + 1]

        companion object {
            /**
             * Returns the [KoscheiType] matching a given NPC id.
             */
            fun forId(id: Int): KoscheiType? {
                for (type in values()) {
                    if (type.npcId == id) {
                        return type
                    }
                }
                return null
            }
        }
    }

    /**
     * Pulse that handles Koschei's spawn intro sequence.
     */
    class KoscheiSpawnPulse(val player: Player, val koschei: KoscheiNPC) : Pulse(1, player, koschei) {
        private var counter = 0

        override fun pulse(): Boolean {
            val fight = koschei.session ?: return true
            val form = koschei.type ?: return true
            if (!fight.isCurrent || koschei.ending) return true
            when (counter++) {
                0 -> {
                    koschei.face(player)
                    koschei.unlock()
                    player.face(koschei)
                }
                1 -> if (form.appearDialogues.isNotEmpty()) {
                    player.dialogueInterpreter.sendDialogues(
                        form.npcId,
                        core.game.dialogue.Chathead.NEUTRAL,
                        *form.appearDialogues,
                    )
                } else {
                    counter = 4
                }
                4 -> {
                    koschei.isCommenced = true
                    koschei.attack(player)
                    form.appearMessage?.let { koschei.sendChat(it) }
                    fight.showHint()
                    return true
                }
            }
            return false
        }
    }

    /**
     * Pulse that triggers when the fight ends due to player's near-death in fourth form.
     */
    class FightEndPulse(val player: Player, val koschei: KoscheiNPC) : Pulse(1, player) {
        private var counter = 0
        private var locked = false

        override fun pulse(): Boolean {
            val fight = koschei.session ?: return true
            if (counter <= 3 && !fight.isCurrent) return true
            when (counter++) {
                0 -> {
                    player.lock()
                    locked = true
                    player.animate(Animation(Animations.VIKING_DROP_TO_KNEE_AND_BACKTOREADY_1332))
                    player.sendMessage("Oh dear you are...")
                }
                1 -> if (!fight.awardVote()) return true
                3 -> {
                    fight.close()
                    player.teleport(Location.create(2666, 3694, 0))
                }
                4 -> player.sendMessage("...still alive somehow?")
                6 -> player.dialogueInterpreter.open(
                    NPCs.VIKING_THORVALD_1289,
                    Repository.findNPC(NPCs.VIKING_THORVALD_1289),
                    this,
                )
                7 -> {
                    player.sendMessage("Congratulations! You have passed the warrior's trial!")
                    return true
                }
            }
            return false
        }

        override fun stop() {
            super.stop()
            koschei.session?.close()
            if (locked) {
                locked = false
                player.unlock()
            }
        }
    }
}
