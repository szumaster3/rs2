package content.global.plugins.iface.tab

import content.data.Quests
import content.global.plugins.iface.tab.ObjectiveInterface.Objective
import core.api.getVarbit
import core.api.getVarp
import core.cache.def.impl.DataMap
import core.cache.def.impl.QuestDefinition
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld

/**
 * Selects attainable quest and skill objectives from the native quest and skill-guide data.
 */
internal object ObjectiveSuggestions {
    private const val SKILL = 1
    private const val QUEST = 2
    private val skills = StatsTabInterface.Companion.SkillConfig.values()
    private val byStat = skills.associateBy { it.skillID }
    private val skillQuests = mapOf(
        Skills.RUNECRAFTING to Quests.RUNE_MYSTERIES.id,
        Skills.HERBLORE to Quests.DRUIDIC_RITUAL.id,
        Skills.SUMMONING to Quests.WOLF_WHISTLE.id,
    )

    private data class QuestGoal(
        val slot: Int,
        val definition: QuestDefinition,
        val stage: Int,
        val missing: Map<Int, Int>,
        val otherRequirementsMet: Boolean,
        val difficulty: Int,
    )

    private data class Ranked(val objective: Objective, val priority: Int, val cost: Int)

    private fun members(): Boolean = GameWorld.settings?.isMembers == true

    private fun skillUnlocked(player: Player, stat: Int): Boolean =
        skillQuests[stat]?.let { player.questRepository.getStage(it) >= 100 } ?: true

    private fun canTrain(player: Player, config: StatsTabInterface.Companion.SkillConfig): Boolean =
        ObjectiveInterface.skillAvailable(config) && skillUnlocked(player, config.skillID)

    /**
     * Builds a mixed list of quest and skill goals, ranked by progress and achievable unlocks.
     */
    fun choices(player: Player): List<Objective> {
        val quests = questGoals(player)
        val active = ObjectiveInterface.current(player)
        val rankedQuests = quests.asSequence().filter { it.stage > 0 || it.otherRequirementsMet && it.missing.isEmpty() }
            .map { goal ->
                val unlocksSkill = goal.definition.id in skillQuests.values
                val priority = when {
                    goal.stage > 0 -> 0
                    unlocksSkill -> 1
                    ObjectiveInterface.questHasOverview(goal.slot) -> 2
                    else -> 4
                }
                Ranked(Objective(QUEST, goal.slot), priority, goal.difficulty)
            }.filterNot { sameTarget(it.objective, active) }.toList()
        val rankedSkills = skills.mapNotNull { config ->
            val stat = config.skillID
            val level = player.skills.getStaticLevel(stat)
            if (level >= 99 || !canTrain(player, config)) return@mapNotNull null
            val xp = player.skills.getExperience(stat).toInt()
            val nearLimit = (level + 10).coerceAtMost(99)
            val blockedQuest = quests.asSequence()
                .filter { it.stage == 0 && it.otherRequirementsMet && it.missing.size == 1 }
                .mapNotNull { it.missing[stat] }.filter { it in (level + 1)..nearLimit }.minOrNull()
            val unlock = ObjectiveSkillUnlocks.forSkill(config.configID, members())
                .firstOrNull { it.level in (level + 1)..nearLimit }?.level
            val target = blockedQuest ?: unlock ?: (level + 5).coerceAtMost(99)
            val goal = Objective(SKILL, config.configID, target, xp)
            if (sameTarget(goal, active)) return@mapNotNull null
            Ranked(goal, if (blockedQuest != null) 1 else if (unlock != null) 3 else 5,
                (player.skills.getExperienceByLevel(target) - xp).coerceAtLeast(0))
        }
        val order = compareBy<Ranked> { it.priority }.thenBy { it.cost }
        val questQueue = ArrayDeque(rankedQuests.shuffled().sortedWith(order))
        val skillQueue = ArrayDeque(rankedSkills.shuffled().sortedWith(order))
        // Keep both kinds of objective represented while either queue still has entries.
        return buildList {
            while (questQueue.isNotEmpty() || skillQueue.isNotEmpty()) {
                val q = questQueue.firstOrNull()
                val s = skillQueue.firstOrNull()
                if (q != null && (s == null || order.compare(q, s) <= 0)) {
                    add(questQueue.removeFirst().objective)
                    if (skillQueue.isNotEmpty()) add(skillQueue.removeFirst().objective)
                } else {
                    add(skillQueue.removeFirst().objective)
                    if (questQueue.isNotEmpty()) add(questQueue.removeFirst().objective)
                }
            }
        }
    }

    fun sameTarget(first: Objective, second: Objective?): Boolean =
        second != null && first.type == second.type && first.id == second.id && first.level == second.level

    fun canSelect(player: Player, objective: Objective): Boolean = when (objective.type) {
        QUEST -> questGoals(player).any { it.slot == objective.id && (it.stage > 0 || it.otherRequirementsMet && it.missing.isEmpty()) }
        SKILL -> skills.firstOrNull { it.configID == objective.id }?.let { canTrain(player, it) } == true
        else -> false
    }

    /**
     * Describes a quest requirement or a skill-guide unlock within the selected level range.
     */
    fun skillDescription(player: Player, configId: Int, from: Int, to: Int): String? {
        val stat = skills.firstOrNull { it.configID == configId }?.skillID ?: return null
        val quest = questGoals(player).asSequence().filter { it.stage == 0 && it.otherRequirementsMet }
            .mapNotNull { goal -> goal.missing[stat]?.takeIf { it in (from + 1)..to }?.let { goal to it } }
            .sortedWith(compareBy<Pair<QuestGoal, Int>> { it.first.missing.size }.thenByDescending { it.second })
            .firstOrNull()
        if (quest != null) {
            val (goal, level) = quest
            val name = Skills.SKILL_NAME[stat]
            return if (goal.missing.size == 1) "Level $level $name is the last skill requirement for ${goal.definition.name}."
            else "Level $level $name is a requirement for ${goal.definition.name}."
        }
        val unlock = ObjectiveSkillUnlocks.forSkill(configId, members()).asSequence()
            .filter { it.level in (from + 1)..to }.sortedWith(compareByDescending<ObjectiveSkillUnlocks.Unlock> { it.level }
                .thenBy { it.members }).firstOrNull()
        return unlock?.let { "Skill guide: ${it.name} (level ${it.level})." }
    }

    private fun questGoals(player: Player): List<QuestGoal> =
        DataMap.get(2252).dataStore.keys.sorted().mapNotNull { slot ->
            val definition = QuestDefinition.forSlot(slot) ?: return@mapNotNull null
            val struct = ObjectiveInterface.questStruct(slot) ?: return@mapNotNull null
            // Seasonal events and the tutorial are not normal quest objectives.
            if (struct.getParam(856, 0) !in 0..1 || !ObjectiveInterface.questAvailableInWorld(slot, definition) ||
                player.questRepository.forIndex(definition.id) == null) return@mapNotNull null
            val stage = player.questRepository.getStage(definition.id)
            if (stage >= 100) return@mapNotNull null
            val required = mutableMapOf<Int, Int>()
            fun requireSkill(stat: Int, level: Int) {
                if (stat in byStat && level in 1..99) required[stat] = maxOf(required[stat] ?: 0, level)
            }
            definition.skills.forEach { requireSkill(it.skill, it.level) }
            for (param in 871..893 step 2) requireSkill(struct.getParam(param, -1), struct.getParam(param + 1, 0))
            val missing = required.filter { (stat, level) -> player.skills.getStaticLevel(stat) < level }
            val prereqsMet = definition.prerequisiteQuests.all { player.questRepository.getStage(it) >= 100 } &&
                (859..870).all { param ->
                    val requiredSlot = struct.getParam(param, -1)
                    requiredSlot == -1 || QuestDefinition.forSlot(requiredSlot)?.let { player.questRepository.getStage(it.id) >= 100 } == true
                }
            val pointsMet = player.questRepository.points >= maxOf(definition.requiredQuestPoints, struct.getParam(895, 0))
            val levels = player.skills
            val attackStrengthMet = struct.getParam(897, 0) != 1 ||
                levels.getStaticLevel(Skills.ATTACK) + levels.getStaticLevel(Skills.STRENGTH) >= 130
            val combatMet = combatLevel(player) >= struct.getParam(896, 0)
            val rangesMet = definition.varpRequirements.all { getVarp(player, it.variable) in it.minimum..it.maximum } &&
                definition.varbitRequirements.all { getVarbit(player, it.variable) in it.minimum..it.maximum }
            val specialMet = struct.getParam(898, 0) != 1 || specialRequirements(player, struct.getParam(847, slot))
            QuestGoal(slot, definition, stage, missing, prereqsMet && pointsMet && attackStrengthMet && combatMet && rangesMet && specialMet,
                struct.getParam(848, definition.difficulty))
        }

    private fun combatLevel(player: Player): Int {
        val skills = player.skills
        fun level(stat: Int) = skills.getStaticLevel(stat)
        val offence = maxOf(level(Skills.ATTACK) + level(Skills.STRENGTH), level(Skills.RANGE) * 3 / 2, level(Skills.MAGIC) * 3 / 2)
        return (offence * 13 / 10 + level(Skills.DEFENCE) + level(Skills.HITPOINTS) + level(Skills.PRAYER) / 2 +
            if (members()) level(Skills.SUMMONING) / 2 else 0) / 4
    }

    /**
     * Additional quest-list requirements from ql4_special_requirements and CS2 2656.
     */
    private fun specialRequirements(player: Player, slot: Int): Boolean = when (slot) {
        79 -> getVarbit(player, 888) != 0
        144 -> getVarbit(player, 5394) != 0
        145 -> getVarbit(player, 4310) >= 10
        35 -> getVarbit(player, 0) != 0
        120 -> getVarbit(player, 1895) >= 110
        157 -> getVarbit(player, 3637) >= 125
        156 -> {
            fun bit(id: Int) = getVarbit(player, id)
            val progress = bit(6113) + (1 + bit(6114)) / 2 + bit(6115) / 2 + bit(6116) / 2 +
                (6117..6121).sumOf { bit(it) } + (6122..6125).sumOf { bit(it) / 2 } + (6151..6155).sumOf { bit(it) }
            progress * 4 >= 100
        }
        163 -> getVarbit(player, 5686) != 0
        else -> true
    }
}
