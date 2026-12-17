package content.minigame.mage_arena.npc

import content.global.skill.magic.spells.ModernSpells
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.MagicSwingHandler
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.NPCs

/**
 * Represents a Kolodion NPC used in the Mage Arena minigame.
 *
 * @property session The Kolodion session associated with this NPC.
 * @property type The current type/form of Kolodion.
 * @property isCommenced Flag indicating if the fight has started.
 * @author Vexia
 */
class KolodionNPC(id: Int = 0, location: Location? = null, session: KolodionSession? = null) :
    AbstractNPC(id, location) {

    val session: KolodionSession?
    var type: KolodionType?
    var isCommenced: Boolean = false

    init {
        this.isWalks = true
        this.session = session
        this.isRespawn = false
        this.type = KolodionType.forId(id)
    }

    /**
     * Initializes the NPC by setting a random spell.
     */
    override fun init() {
        super.init()
        properties.combatPulse.style = CombatStyle.MAGIC
        setRandomSpell()
    }

    /**
     * Handles periodic NPC actions each game tick.
     */
    override fun handleTickActions() {
        super.handleTickActions()
        if (session == null) return
        if (!session.isCurrent() || !session.player.isActive || DeathTask.isDead(session.player)) {
            session.close()
            return
        }
        if (isCommenced && !properties.combatPulse.isAttacking) {
            setRandomSpell()
            properties.combatPulse.attack(session.player)
        }
    }

    /**
     * Handles the death of the NPC.
     *
     * @param killer The entity that killed the NPC.
     */
    override fun startDeath(killer: Entity) {
        if (session != null && killer === session.player) {
            if (isCommenced && type != KolodionType.END) type?.transform(this, session.player)
            return
        }
        super.startDeath(killer)
    }

    /**
     * Sets a random magic spell from spell ids to the NPC.
     */
    fun setRandomSpell() {
        val spell = SpellBook.MODERN.getSpell(SPELL_IDS[RandomFunction.random(SPELL_IDS.size)]) as CombatSpell?
        properties.spell = spell
        properties.autocastSpell = spell
    }

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = SWING_HANDLER

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC =
        KolodionNPC(id, location, null)

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        return isCommenced && style == CombatStyle.MAGIC && session != null && session.player === entity &&
            session.isCurrent() && super.isAttackable(entity, style, message)
    }

    override fun canSelectTarget(target: Entity): Boolean =
        isCommenced && session != null && session.isCurrent() && target === session.player

    override fun canStartCombat(victim: Entity): Boolean = canSelectTarget(victim)

    override fun getIds(): IntArray =
        intArrayOf(
            NPCs.KOLODION_907,
            NPCs.KOLODION_908,
            NPCs.KOLODION_909,
            NPCs.KOLODION_910,
            NPCs.KOLODION_911
        )

    /**
     * @author Vexia
     */
    enum class KolodionType(val npcId: Int, private val appearAnimation: Int?, private val graphicId: Int, private val appearMessage: String?) {
        HUMAN(NPCs.KOLODION_907, Animations.PLAYER_REAPPEARS_6941, Graphics.SMOKEPUFF_2_86, "You must prove yourself... now!"),
        OGRE(NPCs.KOLODION_908, Animations.PLAYER_REAPPEARS_6941, Graphics.SMOKEPUFF_4_188, "This is only the beginning; you can't beat me!"),
        SPIDER(NPCs.KOLODION_909, Animations.CLAN_SKILL_CRAFTING_TIER_7_SPOOL_TOWER_1B_NULL_5324, Graphics.PLAYER_PULL_RAF_CRACKER_190, "Foolish mortal; I am unstoppable."),
        GHOST(NPCs.KOLODION_910, Animations.ECO_VINE_CREATURE_BURROW_DOWN_715, Graphics.SMOKEPUFF_4_188, "Now you feel it.. The dark energy."),
        DEMON(NPCs.KOLODION_911, Animations.QIP_DS_DELRITH_SUMMONED_4623, Graphics.PLAYER_PULL_RAF_CRACKER_190, "Aaaaaaaarrgghhhh! The power!"),
        END(NPCs.KOLODION_906, Animations.PLAYER_REAPPEARS_6941, Graphics.SMOKEPUFF_4_188, null);

        fun transform(npc: KolodionNPC, player: Player) {
            val newType = next()
            val session = npc.session ?: return
            if (!session.isCurrent()) return
            npc.isCommenced = false
            npc.lock(8)
            npc.properties.combatPulse.stop()
            npc.pulseManager.clear()
            npc.walkingQueue.reset()
            npc.impactHandler.disabledTicks = 50
            player.lock(if (newType == END) 8 else 2)
            Pulser.submit(
                object : Pulse(1, npc, player) {
                    var counter: Int = 0

                    override fun pulse(): Boolean {
                        if (!session.isCurrent() || DeathTask.isDead(player)) {
                            session.close()
                            return true
                        }
                        when (++counter) {
                            1 ->
                                if (newType != GHOST)
                                    npc.animator.forceAnimation(npc.properties.deathAnimation)
                            3 ->
                                if (newType == GHOST)
                                    npc.animator.forceAnimation(npc.properties.deathAnimation)
                            4 -> {
                                player.packetDispatch.sendPositionedGraphic(newType.graphicId, 100, 0, npc.getLocation())
                                newType.appearAnimation?.let { npc.animate(Animation.create(it)) }
                            }
                            5 -> {
                                npc.unlock()
                                npc.animator.reset()
                                npc.type = newType
                                npc.transform(newType.npcId)
                                npc.fullRestore()
                                if (newType != END) {
                                    player.savedData.activityData.mageArenaBoss = newType.ordinal
                                    npc.properties.combatPulse.style = CombatStyle.MAGIC
                                    npc.setRandomSpell()
                                    npc.impactHandler.disabledTicks = 1
                                    npc.isCommenced = true
                                    npc.properties.combatPulse.attack(player)
                                }
                            }
                            6 -> {
                                newType.appearMessage?.let { npc.sendChat(it) }
                                if (newType == END) return false
                                return true
                            }
                            7 -> {
                                session.finish()
                                return true
                            }
                        }
                        return false
                    }
                },
            )
        }

        fun next(): KolodionType = types[ordinal + 1]

        companion object {
            private val types = values()

            fun forId(id: Int): KolodionType? = types.firstOrNull { it.npcId == id }
        }
    }

    companion object {
        private val SPELL_IDS =
            intArrayOf(
                ModernSpells.SARADOMIN_STRIKE,
                ModernSpells.CLAWS_OF_GUTHIX,
                ModernSpells.FLAMES_OF_ZAMORAK,
            )

        private val SWING_HANDLER: CombatSwingHandler =
            object : MagicSwingHandler() {
                override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
                    super.impact(entity, victim, state)
                    if (RandomFunction.random(10) < 4) {
                        (entity as KolodionNPC?)!!.setRandomSpell()
                    }
                }
            }
    }
}
