package content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc

import core.game.node.entity.player.link.SpellBookManager.SpellBook
import content.global.skill.magic.spells.ModernSpells
import content.data.Quests

import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

class DagannothMotherNPC(id: Int = 0, location: Location? = null, session: DagannothSession? = null) : AbstractNPC(id, location) {

    private val airSpells = intArrayOf(ModernSpells.AIR_STRIKE, ModernSpells.AIR_BOLT, ModernSpells.AIR_BLAST, ModernSpells.AIR_WAVE)
    private val waterSpells = intArrayOf(ModernSpells.WATER_STRIKE, ModernSpells.WATER_BOLT, ModernSpells.WATER_BLAST, ModernSpells.WATER_WAVE)
    private val earthSpells = intArrayOf(ModernSpells.EARTH_STRIKE, ModernSpells.EARTH_BOLT, ModernSpells.EARTH_BLAST, ModernSpells.EARTH_WAVE)
    private val fireSpells = intArrayOf(ModernSpells.FIRE_STRIKE, ModernSpells.FIRE_BOLT, ModernSpells.FIRE_BLAST, ModernSpells.FIRE_WAVE)

    val session: DagannothSession?

    var type: DagannothType?


    init {
        this.isWalks = true
        this.session = session
        this.isRespawn = false
        type = DagannothType.forId(id)
    }

    override fun init() {
        super.init()
        if (session != null) announcePhase()
    }

    private fun announcePhase() {
        val player = session?.player ?: return
        type?.sendMessage?.let { sendMessage(player, it) }
        type?.sendChat?.let { sendChat(it) }
    }

    override fun handleTickActions() {
        if (session != null && !session.isCurrent()) {
            session.close()
            return
        }
        super.handleTickActions()
        if (session == null || !isActive || skills.lifepoints <= 0) return
        if (!properties.combatPulse.isAttacking) properties.combatPulse.attack(session.player)
        if (RandomFunction.random(35) == 5) {
            type?.transform(this)
            playAudio(session.player, Sounds.DAGGANOTH_CHANGES_1617)
        }
    }

    override fun checkImpact(state: BattleState) {
        val attacker = state.attacker
        val victim = state.victim

        if (victim !== this) return
        if (attacker !is Player || attacker !== session?.player) {
            state.neutralizeHits()
            return
        }

        val npcId = type?.npcId ?: return

        val dagannothPhases = mapOf(
            NPCs.DAGANNOTH_MOTHER_1351 to (CombatStyle.MAGIC to airSpells),
            NPCs.DAGANNOTH_MOTHER_1352 to (CombatStyle.MAGIC to waterSpells),
            NPCs.DAGANNOTH_MOTHER_1353 to (CombatStyle.MAGIC to fireSpells),
            NPCs.DAGANNOTH_MOTHER_1354 to (CombatStyle.MAGIC to earthSpells),
            NPCs.DAGANNOTH_MOTHER_1355 to (CombatStyle.RANGE to null),
            NPCs.DAGANNOTH_MOTHER_1356 to (CombatStyle.MELEE to null)
        )

        val (requiredStyle, allowedSpells) = dagannothPhases[npcId] ?: return

        if (state.style != requiredStyle) {
            state.neutralizeHits()
            return
        }

        if (requiredStyle == CombatStyle.MAGIC) {
            val spellId = state.spell?.spellId
            if (state.spell?.book != SpellBook.MODERN || spellId == null || allowedSpells?.contains(spellId) == false) {
                state.neutralizeHits()
                return
            }
        }

        state.estimatedHit = state.maximumHit
    }

    override fun finalizeDeath(killer: Entity?) {
        val victory = session != null && session.isCurrent() && session.player === killer
        if (killer != null) super.finalizeDeath(killer) else clear()
        session?.close()
        if (victory && killer is Player) {
            teleport(killer, Location(2515, 10000, 1), TeleportManager.TeleportType.INSTANT)
            if (!hasAnItem(killer, Items.RUSTY_CASKET_3849).exists()) {
                addItemOrBank(killer, Items.RUSTY_CASKET_3849)
            }
            finishQuest(killer, Quests.HORROR_FROM_THE_DEEP.questName)
        }
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = DagannothMotherNPC(id, location, null)

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        if (session == null) {
            return false
        }
        return session.player == entity
    }

    override fun canSelectTarget(target: Entity): Boolean = session?.player === target

    override fun getIds(): IntArray =
        intArrayOf(
            NPCs.DAGANNOTH_MOTHER_1351,
            NPCs.DAGANNOTH_MOTHER_1352,
            NPCs.DAGANNOTH_MOTHER_1353,
            NPCs.DAGANNOTH_MOTHER_1354,
            NPCs.DAGANNOTH_MOTHER_1355,
            NPCs.DAGANNOTH_MOTHER_1356,
        )

    enum class DagannothType(var npcId: Int, var sendChat: String?, var sendMessage: String?) {
        WHITE(NPCs.DAGANNOTH_MOTHER_1351, "Tktktktktktkt", null),
        BLUE(NPCs.DAGANNOTH_MOTHER_1352, "Krrrrrrk", "the dagannoth changes to blue..."),
        RED(NPCs.DAGANNOTH_MOTHER_1353, "Sssssrrrkkkkk", "the dagannoth changes to red..."),
        BROWN(NPCs.DAGANNOTH_MOTHER_1354, "Krrrrrrssssssss", "the dagannoth changes to brown..."),
        GREEN(NPCs.DAGANNOTH_MOTHER_1355, "Krkrkrkrkrkrkrkr", "the dagannoth changes to green..."),
        ORANGE(NPCs.DAGANNOTH_MOTHER_1356, "Chkhkhkhkhk", "the dagannoth changes to orange..."),
        ;

        fun transform(dagannoth: DagannothMotherNPC) {
            val newType = next()
            val oldHp = dagannoth.getSkills().lifepoints
            dagannoth.type = newType
            dagannoth.transform(newType.npcId)
            dagannoth.skills.isLifepointsUpdate = false
            dagannoth.announcePhase()
            dagannoth.getSkills().updateHitpoints(oldHp)
        }

        operator fun next(): DagannothType = values().filter { it != this }.random()

        companion object {
            fun forId(id: Int): DagannothType? {
                for (type in values()) {
                    if (type.npcId == id) {
                        return type
                    }
                }
                return null
            }
        }
    }
}
