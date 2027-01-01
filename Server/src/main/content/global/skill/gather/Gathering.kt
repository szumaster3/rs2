package content.global.skill.gather

import content.data.skill.SkillingTool
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.Clocks
import core.game.node.entity.player.Player
import core.game.world.repository.Repository
import core.tools.Log
import kotlin.math.ceil

internal const val ROLL = 2

internal inline fun readyToGather(player: Player, state: Int, delay: () -> Int, swing: () -> Unit): Boolean {
    if (state >= ROLL) return true
    val remaining = player.clocks[Clocks.SKILLING] - getWorldTicks()
    if (state == 0 && remaining < 0) return delayClock(player, Clocks.SKILLING, delay())
    swing()
    if (remaining <= 0) return true
    setCurrentScriptState(player, ROLL)
    return delayScript(player, remaining - 1)
}

internal fun delayAttempt(player: Player, ticks: Int): Boolean {
    setCurrentScriptState(player, ROLL)
    delayClock(player, Clocks.SKILLING, ticks + 1)
    return delayScript(player, ticks)
}

internal fun rewardGatheringXP(player: Player, skill: Int, tool: SkillingTool, xp: Double) {
    if (xp <= 0.0) return
    val volatile = when (tool) {
        SkillingTool.SACRED_CLAY_AXE, SkillingTool.SACRED_CLAY_PICKAXE -> false
        SkillingTool.VOLATILE_CLAY_AXE, SkillingTool.VOLATILE_CLAY_PICKAXE -> true
        else -> return rewardXP(player, skill, xp)
    }
    val capacity = if (volatile) 29340 else 24450
    val equipped = getItemFromEquipment(player, EquipmentSlot.WEAPON)?.takeIf { it.id == tool.id }
    val item = equipped ?: findItem(player, tool.id) ?: return rewardXP(player, skill, xp)
    // New items have charge 1000. Track spent bonus XP above this initial value.
    val remaining = (capacity - (getCharge(item) - 1000).coerceAtLeast(0)).coerceAtLeast(0)
    val bonus = minOf(remaining.toDouble(), if (volatile) xp * 1.2 else xp)
    val cost = ceil(bonus).toInt()
    if (remaining <= cost) {
        removeItem(player, item, if (equipped != null) Container.EQUIPMENT else Container.INVENTORY)
        sendMessage(player, "Your ${item.name.lowercase()} crumbles to dust.")
    } else {
        setCharge(item, 1000 + capacity - remaining + cost)
    }
    rewardXP(player, skill, xp + bonus)
}

internal fun respawnTicks(base: Int): Int {
    val population = Repository.players.size.coerceAtMost(2000)
    return (4000 - population) * base / 4000
}

/*
 * Extend explicit mappings only when the cache variant has a unique resource and depleted model.
 */

internal fun <N : Any, T : Any> registerVariants(
    nodes: MutableMap<Int, N>,
    depleted: Set<Int>,
    vararg actions: String,
    template: (N) -> Pair<T, Int>?,
    create: (Int, Int, T) -> N,
) {
    val definitions = SceneryDefinition.getDefinitions()
    val morphs = HashSet<Int>()
    for (definition in definitions.values) {
        definition.childrenIds?.forEach { if (it >= 0) morphs.add(it) }
    }
    val templates = HashMap<List<Any?>, MutableSet<Pair<T, Int>>>()
    val candidates = mutableMapOf<Int, List<Any?>>()
    val unknown = sortedSetOf<Int>()
    for ((id, definition) in definitions) {
        if (actions.none { definition.hasAction(it) }) continue
        if (id in depleted && id !in nodes) continue
        if (id !in nodes) unknown.add(id)
        if (id in morphs || definition.childrenIds != null || definition.name == "null") continue
        val models = definition.modelIds ?: continue
        val key = listOf(
            definition.name.lowercase(), models.toList(), definition.modelConfiguration?.toList(),
            definition.originalColors?.toList(), definition.modifiedColors?.toList(),
            definition.getRetextureSource()?.toList(), definition.getRetextureDestination()?.toList(),
            definition.getRecolourPaletteIndices()?.toList(),
        )
        val node = nodes[id]
        if (node == null) {
            candidates[id] = key
        } else {
            val mapping = template(node) ?: continue
            templates.getOrPut(key) { mutableSetOf() }.add(mapping)
        }
    }
    for ((id, key) in candidates) {
        val (type, empty) = templates[key]?.singleOrNull() ?: continue
        nodes[id] = create(id, empty, type)
        unknown.remove(id)
    }
    if (unknown.isNotEmpty()) {
        log(SceneryDefinition::class.java, Log.WARN, "Unmapped ${actions.first()} scenery (including scripted objects): ${unknown.joinToString()}")
    }
}
