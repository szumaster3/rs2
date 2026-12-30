package content.global.skill.thieving

import content.data.Quests
import content.global.skill.thieving.BlackjackUnconsciousTimer.Companion.BLACKJACK_UNCONSCIOUS
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.MeleeSwingHandler
import core.game.node.entity.combat.equipment.Weapon
import core.game.node.entity.impl.PulseType
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.skill.Skills
import core.game.system.timer.RSTimer
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import core.tools.secondsToTicks
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

class BlackjackPlugin : InteractionListener {

    companion object {
        val npcs =
            (BlackjackNPC.values().flatMap { it.npcIds.asList() } + BlackjackNPC.WRAPPER_IDS.asList()).toIntArray()
    }

    override fun defineListeners() {
        on(npcs, IntType.NPC, "lure") { player, node ->
            if (canBlackjack(player)) BlackjackUtils.lure(player, node.asNpc())
            // TODO
            //Lure
            //Player: Psst. come here, I want to show you something.

            // If the bandit is fooled:
            //Bandit: What is it?
            //Player: It's a surprise! Follow me.

            // If the bandit is not fooled:
            //Bandit: Go away! I'm busy.
            return@on true
        }

        on(npcs, IntType.NPC, "knock-out", "talk-to") { player, node ->
            val npc = node.asNpc()

            if (BlackjackUtils.isUnconscious(npc)) {
                BlackjackUtils.notify(player, npc)
                return@on true
            }

            // TODO
            //  If there is another bandit or brigand around:
            // "Perhaps I shouldn't do this just yet. I think another bandit will see me."

            if (getUsedOption(player) != "knock-out") return@on false

            if (canBlackjack(player)) BlackjackUtils.knockOut(player, npc)
            return@on true
        }
    }

    private fun canBlackjack(player: Player): Boolean =
        player.rights == Rights.ADMINISTRATOR || hasRequirement(player, Quests.THE_FEUD.questName)
}

enum class BlackjackNPC(val npcIds: IntArray, val thievingLevel: Int, val xp: Double, val damage: Int) {
    VILLAGERS(intArrayOf(NPCs.FEUD_VILLAGER_1_2_1889, NPCs.FEUD_VILLAGER_1_3_1890, NPCs.FEUD_VILLAGER_2_2_1893, NPCs.FEUD_VILLAGER_2_3_1894, NPCs.FEUD_VILLAGER_3_2_1897, NPCs.FEUD_VILLAGER_3_3_1898), 30, 65.0, 3),
    BANDIT(intArrayOf(NPCs.BANDIT_1881, NPCs.BANDIT_6388), 45, 65.0, 4),
    MENAPHITE_THUG(intArrayOf(NPCs.MENAPHITE_THUG_1905), 65, 137.5, 5);

    companion object {
        /**
         * Wrapper (multi-state) NPC ids. The real NPC is picked by a varbit per player,
         * so the listener has to be registered on them too.
         */
        val WRAPPER_IDS = intArrayOf(1879, 1887, 1891, 1895, 1896)

        private val byId = HashMap<Int, BlackjackNPC>().apply {
            for (npc in BlackjackNPC.values()) {
                for (id in npc.npcIds) putIfAbsent(id, npc)
            }
        }

        fun forId(id: Int): BlackjackNPC? = byId[id]
    }
}

enum class BlackjackType(
    val itemIds: IntArray,
    val thievingLevel: Int,
    val attackLevel: Int = 1,
    val defenceLevel: Int = 1,
    val damageBonus: Int
) {
    ORDINARY(itemIds = intArrayOf(Items.OAK_BLACKJACK_4599, Items.WILLOW_BLACKJACK_4600, Items.MAPLE_BLACKJACK_6416), thievingLevel = 30, damageBonus = 1),
    OFFENSIVE(itemIds = intArrayOf(Items.OAK_BLACKJACK_O_6408, Items.WILLOW_BLACKJACK_O_6412, Items.MAPLE_BLACKJACK_O_6418), thievingLevel = 30, attackLevel = 30, damageBonus = 6),
    DEFENSIVE(itemIds = intArrayOf(Items.OAK_BLACKJACK_D_6410, Items.WILLOW_BLACKJACK_D_6414, Items.MAPLE_BLACKJACK_D_6420), thievingLevel = 30, defenceLevel = 30, damageBonus = 0);

    companion object {
        private val byId = HashMap<Int, BlackjackType>().apply {
            for (type in BlackjackType.values()) {
                for (id in type.itemIds) putIfAbsent(id, type)
            }
        }

        fun fromItem(id: Int): BlackjackType? = byId[id]

        /**
         * Stun length (ticks) granted by the blackjack's wood: oak = 1, willow = 2, maple = 3.
         * The wood is the position of the item in [itemIds] (oak, willow, maple in every type).
         */
        fun stunTicks(itemId: Int): Int {
            val type = fromItem(itemId) ?: return 0
            return type.itemIds.indexOf(itemId) + 1
        }
    }
}

object BlackjackUtils {

    private const val LURE_SECONDS = 10
    private const val FAIL_STUN_TICKS = 3
    private const val KNOCK_OUT_ANIMATION = 393

    /**
     * Definition of the NPC the player actually sees (resolves wrapper NPCs through their varbit).
     */
    private fun shownDefinition(player: Player, npc: NPC) = npc.definition.getChildNPC(player)

    private fun shownName(player: Player, npc: NPC) = shownDefinition(player, npc).name.lowercase()

    /**
     * Whether the NPC is currently knocked out (timer running).
     */
    fun isUnconscious(npc: NPC): Boolean = hasTimerActive<BlackjackUnconsciousTimer>(npc)

    /**
     * Attempt to lure the NPC.
     */
    fun lure(player: Player, npc: NPC) {
        if (player.inCombat() || isUnconscious(npc)) return
        sendMessage(player, "You attempt to lure the ${shownName(player, npc)}.")
        npc.walkingQueue.reset()
        npc.pulseManager.run(getFollowPulse(npc, player), PulseType.STANDARD)
    }

    /**
     * Makes the NPC follow [target] for [durationSeconds].
     */
    private fun getFollowPulse(npc: NPC, target: Player, durationSeconds: Int = LURE_SECONDS): MovementPulse {
        val maxTicks = secondsToTicks(durationSeconds)
        return object : MovementPulse(npc, target) {
            var ticks = 0

            override fun pulse(): Boolean {
                ticks++
                return ticks >= maxTicks
            }
        }
    }

    /**
     * Attempt to knock out the NPC with a blackjack.
     */
    fun knockOut(player: Player, npc: NPC) {
        if (player.inCombat() || isUnconscious(npc)) return

        if (getEquippedBlackjack(player) == null) {
            sendPlayerDialogue(player, "I need a different weapon to do this." + "I want to knock them out, not kill them.")
            return
        }

        val npcData = BlackjackNPC.forId(shownDefinition(player, npc).id) ?: run {
            sendMessage(player, "You can't do that.")
            return
        }

        if (isStunned(player)) {
            sendMessage(player, "You're stunned!")
            return
        }

        val level = getDynLevel(player, Skills.THIEVING)
        if (level < npcData.thievingLevel) {
            sendMessage(player, "You need a Thieving level of ${npcData.thievingLevel} to do this.")
            return
        }

        player.animate(Animation(KNOCK_OUT_ANIMATION))

        if (RandomFunction.random(100) >= knockOutChance(level, npcData)) {
            fail(player, npc, npcData)
            return
        }

        // The stun keeps the NPC in place for as long as the timer keeps it "asleep".
        stun(npc, BlackjackUnconsciousTimer.DEFAULT_TICKS, false)
        registerTimer(
            npc,
            spawnTimer<BlackjackUnconsciousTimer>(
                BlackjackUnconsciousTimer.DEFAULT_TICKS,
                BlackjackUnconsciousTimer.DEFAULT_PICKPOCKETS
            )
        )

        rewardXP(player, Skills.THIEVING, npcData.xp)
        sendMessage(player, "You smack the ${shownName(player, npc)} over the head and render them unconscious.")
    }

    /**
     * Notify when another player interacts with an NPC that is currently knocked out.
     */
    fun notify(player: Player, npc: NPC) {
        if (!canPickpocket(npc)) return

        RegionManager.getLocalPlayers(npc, 1)
            .filter { it != player }
            .forEach {
                sendMessage(it, "I'm teaching coshing here, not pickpocketing.")
                it.lock(1)
            }
    }

    /**
     * Determines knock-out success chance (percent).
     */
    private fun knockOutChance(level: Int, npcData: BlackjackNPC): Int =
        if (npcData == BlackjackNPC.MENAPHITE_THUG) {
            31 + (level.coerceIn(1, 99) - 1) * 63 / 98
        } else {
            (50 + (level - npcData.thievingLevel) * 2).coerceIn(5, 95)
        }

    /**
     * Handle a failed knockout attempt.
     */
    private fun fail(player: Player, npc: NPC, npcData: BlackjackNPC) {
        npc.faceLocation(player.location)
        npc.sendChat("I'll kill you for that!")
        npc.animator.animate(Animation(Animations.HUMAN_AXE_HACK_395))
        impact(player, npcData.damage)
        stun(player, FAIL_STUN_TICKS, false)
        sendMessage(player, "You blow only glances off the ${shownName(player, npc)}'s head.")
    }

    /**
     * Returns the blackjack equipped by the player, if any.
     */
    private fun getEquippedBlackjack(player: Player): BlackjackType? =
        BlackjackType.fromItem(player.equipment.getId(EquipmentContainer.SLOT_WEAPON))

    /**
     * Returns whether the NPC can currently be pickpocketed.
     */
    fun canPickpocket(npc: NPC): Boolean {
        val timer = getTimer<BlackjackUnconsciousTimer>(npc)
        return timer != null && timer.remainingTicks > 0 && timer.pickpocketsLeft > 0
    }

    /**
     * Called when a player successfully pickpockets the NPC.
     */
    fun onPickpocket(npc: NPC) {
        val timer = getTimer<BlackjackUnconsciousTimer>(npc) ?: return
        timer.pickpocketsLeft--
        if (timer.pickpocketsLeft <= 0) {
            removeTimer(npc, BLACKJACK_UNCONSCIOUS)
        }
    }
}

@Initializable
class BlackjackSwingHandler : MeleeSwingHandler(), Plugin<Any> {

    override fun newInstance(arg: Any?): Plugin<Any> {
        BlackjackType.values()
            .flatMap { it.itemIds.asList() }
            .forEach { CombatStyle.MELEE.swingHandler.register(it, this) }
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any = Unit

    override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
        val player = entity as? Player ?: return -1
        val target = victim ?: return -1
        val combatState = state ?: return -1
        val weaponItem = player.equipment[EquipmentContainer.SLOT_WEAPON] ?: return -1

        combatState.weapon = Weapon(weaponItem)
        combatState.style = CombatStyle.MELEE

        val max = calculateHit(player, target, 1.0)
        combatState.maximumHit = max

        val hit = if (isAccurateImpact(player, target, CombatStyle.MELEE)) RandomFunction.random(max + 1) else 0
        combatState.estimatedHit = hit

        if (hit > 0 && !target.isPlayer) {
            val lifepoints = target.skills.lifepoints
            val nearDeath = lifepoints <= hit
            if (nearDeath || RandomFunction.random(hit + 1) > RandomFunction.random(lifepoints + 1)) {
                stun(target, BlackjackType.stunTicks(weaponItem.id), false)
            }
        }

        return 1
    }
}

/**
 * Keeps an NPC "unconscious" for [remainingTicks] ticks or until it was pickpocketed [pickpocketsLeft] times.
 * Create it with `spawnTimer<BlackjackUnconsciousTimer>(ticks, pickpockets)`.
 */
class BlackjackUnconsciousTimer : RSTimer(
    runInterval = 1,
    identifier = BLACKJACK_UNCONSCIOUS,
    isSoft = false
) {

    var remainingTicks: Int = DEFAULT_TICKS
    var pickpocketsLeft: Int = DEFAULT_PICKPOCKETS

    override fun getInitialRunDelay(): Int = 1

    override fun onRegister(entity: Entity) {
        if (entity !is NPC) return
        entity.animator.animate(Animation(Animations.HUMAN_UNCONSCIOUS_838))
        entity.sendChat("Zzzzzzz")
        entity.walkingQueue.reset()
    }

    override fun run(entity: Entity): Boolean {
        if (entity !is NPC) return false
        remainingTicks--
        return remainingTicks > 0
    }

    override fun onRemoval(entity: Entity) {
        if (entity !is NPC) return
        entity.animator.reset()
        entity.sendChat("Arghh my head.")
    }

    override fun getTimer(vararg args: Any): RSTimer = BlackjackUnconsciousTimer().also {
        it.remainingTicks = args.getOrNull(0) as? Int ?: DEFAULT_TICKS
        it.pickpocketsLeft = args.getOrNull(1) as? Int ?: DEFAULT_PICKPOCKETS
    }

    companion object {
        const val BLACKJACK_UNCONSCIOUS = "blackjack_unconscious"
        const val DEFAULT_TICKS = 8
        const val DEFAULT_PICKPOCKETS = 2
    }
}
