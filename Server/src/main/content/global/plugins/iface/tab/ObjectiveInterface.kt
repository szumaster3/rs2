package content.global.plugins.iface.tab

import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.QuestDefinition
import core.cache.def.impl.Struct
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld

class ObjectiveInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(ID, 32) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            replace(player, null)
            true
        }
        onNative(ID, 33) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            if (player.interfaceManager.openComponent(SELECTOR) != null) {
                removeAttribute(player, SEEN_CHOICES)
                showChoices(player)
            }
            true
        }
        onNative(SELECTOR) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            when (button) {
                2 -> player.interfaceManager.close()
                7 -> showChoices(player)
                else -> {
                    val index = CARDS.indexOfFirst { it.button == button }
                    val choices = getAttribute(player, CHOICES, emptyList<Objective>())
                    val objective = choices.getOrNull(index) ?: return@onNative false
                    if (!available(player, objective) || !ObjectiveSuggestions.canSelect(player, objective)) {
                        removeAttribute(player, SEEN_CHOICES)
                        showChoices(player)
                        return@onNative true
                    }
                    if (!player.interfaceManager.close()) return@onNative true
                    replace(player, if (objective.type == SKILL) objective.copy(
                        startXp = player.skills.getExperience(skill(objective)).toInt()) else objective)
                    player.interfaceManager.setViewedTab(7)
                }
            }
            true
        }
        onClose(SELECTOR) { player, _ ->
            removeAttribute(player, CHOICES)
            removeAttribute(player, SEEN_CHOICES)
            true
        }
    }

    internal data class Objective(val type: Int, val id: Int, val level: Int = 0, val startXp: Int = 0)
    private data class Card(val button: Int, val title: Int, val description: Int, val icon: Int)

    companion object {
        const val ID = 891
        private const val SELECTOR = 764
        internal const val ATTRIBUTE = "player-objective"
        private const val CHOICES = "objective-choices"
        private const val SEEN_CHOICES = "objective-choices-seen"
        private const val DESCRIPTION = "objective-description"
        private const val SKILL = 1
        private const val QUEST = 2
        private const val TYPE_VARBIT = 6503
        private const val ID_VARBIT = 6505
        private const val MAP_QUEST_VARBIT = 6913
        private const val QUEST_LIST_SELECTION_VARBIT = 697
        private const val OVERVIEW_CHECKBOX_VARBIT = 6924
        private const val COMPLETION = "objective-completed"
        private const val GOAL_XP_VARC = 1021
        private const val PROGRESS_VARC = 1023
        private const val QUEST_STRUCTS = 2252
        private val CARDS = listOf(Card(8, 12, 13, 14), Card(15, 51, 52, 53),
            Card(19, 48, 49, 50), Card(23, 27, 28, 29), Card(30, 34, 35, 36), Card(37, 45, 46, 47))

        // enum_681 uses the skill-guide order, not the server's stat indices.
        private val SKILLS = StatsTabInterface.Companion.SkillConfig.values().associateBy { it.configID }
        // enum_1478 gives the icon order; graphic.sym supplies the corresponding clean sprites.
        private val SKILL_ICONS = intArrayOf(-1, 1478, 1479, 1481, 1483, 1480, 1484, 1482,
            1485, 1486, 1487, 1488, 1496, 1490, 1491, 1492, 1493, 1494, 1495, 1489,
            1497, 1498, 1502, 1501, 1503)

        internal fun current(player: Player): Objective? = getAttribute<Objective?>(player, ATTRIBUTE, null)
        private fun skill(objective: Objective) = SKILLS.getValue(objective.id).skillID
        private fun quest(objective: Objective) = QuestDefinition.forSlot(objective.id)
        internal fun questStruct(slot: Int): Struct? = (DataMap.get(QUEST_STRUCTS).dataStore[slot] as? Int)?.let { Struct.get(it) }
        private fun valid(objective: Objective): Boolean = when (objective.type) {
            SKILL -> objective.id in SKILLS && objective.level in 2..99 && objective.startXp in 0..200000000
            QUEST -> quest(objective)?.name != null
            else -> false
        }

        internal fun restore(player: Player, objective: Objective) {
            if (valid(objective)) {
                player.setAttribute(ATTRIBUTE, objective)
                removeAttribute(player, DESCRIPTION)
            }
        }

        internal fun slotForQuest(id: Int): Int? = DataMap.get(QUEST_STRUCTS).dataStore.keys
            .firstOrNull { QuestDefinition.forSlot(it)?.id == id }

        fun questHasOverview(slot: Int): Boolean = questStruct(slot)?.getParam(694, 0) == 1

        fun enableQuestOptions(player: Player) {
            // ql4_init_general assigns Set Objective as OP2 or OP3 depending on param_694.
            sendIfaceSettings(player, 6, 18, 190, 0, 166)
            for (slot in DataMap.get(QUEST_STRUCTS).dataStore.keys) {
                if (questHasOverview(slot)) sendIfaceSettings(player, 14, 18, 190, slot, slot)
            }
        }

        internal fun skillAvailable(config: StatsTabInterface.Companion.SkillConfig): Boolean =
            GameWorld.settings?.isMembers == true || config.configID !in setOf(8, 9, 10, 19, 20, 21, 22, 23, 24)

        fun promptSkill(player: Player, config: StatsTabInterface.Companion.SkillConfig) {
            if (player.interfaceManager.getComponent(ID) == null || !skillAvailable(config)) return
            val level = player.skills.getStaticLevel(config.skillID)
            if (level >= 99) {
                sendMessage(player, "You have already reached level 99 in this skill.")
                return
            }
            sendInputDialogue(player, true, "Enter your target ${Skills.SKILL_NAME[config.skillID]} level:") { input ->
                if (player.interfaceManager.getComponent(320) == null || player.interfaceManager.getComponent(ID) == null) return@sendInputDialogue
                val target = (input as? Number)?.toInt() ?: return@sendInputDialogue
                val currentLevel = player.skills.getStaticLevel(config.skillID)
                if (target !in (currentLevel + 1)..99) {
                    sendMessage(player, "Choose a level between ${currentLevel + 1} and 99.")
                    return@sendInputDialogue
                }
                replace(player, Objective(SKILL, config.configID, target, player.skills.getExperience(config.skillID).toInt()))
                player.interfaceManager.setViewedTab(7)
            }
        }

        fun selectQuest(player: Player, slot: Int, viewTab: Boolean = true): Boolean {
            val objective = Objective(QUEST, slot)
            if (!available(player, objective)) {
                sendMessage(player, "This quest is already completed or is not available.")
                return false
            }
            if (current(player) != objective) replace(player, objective)
            if (viewTab) player.interfaceManager.setViewedTab(7)
            return true
        }

        internal fun toggleQuest(player: Player, slot: Int) {
            if (current(player)?.let { it.type == QUEST && it.id == slot } == true) replace(player, null)
            else selectQuest(player, slot, false)
        }

        internal fun syncOverview(player: Player, slot: Int) {
            val selected = current(player)?.let { it.type == QUEST && it.id == slot && !completed(player, it) } == true
            setVarbit(player, OVERVIEW_CHECKBOX_VARBIT, if (selected) 1 else 0)
        }

        private fun available(player: Player, objective: Objective): Boolean {
            if (!valid(objective)) return false
            return when (objective.type) {
                SKILL -> skillAvailable(SKILLS.getValue(objective.id)) && player.skills.getStaticLevel(skill(objective)) < objective.level
                QUEST -> quest(objective)?.let {
                    (questAvailableInWorld(objective.id, it)) &&
                        player.questRepository.forIndex(it.id) != null && player.questRepository.getStage(it.id) < 100
                } == true
                else -> false
            }
        }

        internal fun questAvailableInWorld(slot: Int, definition: QuestDefinition): Boolean =
            GameWorld.settings?.isMembers == true || (!definition.members && questStruct(slot)?.getParam(856, 0) == 0)

        private fun completed(player: Player, objective: Objective): Boolean = when (objective.type) {
            SKILL -> player.skills.getStaticLevel(skill(objective)) >= objective.level
            QUEST -> quest(objective)?.let { player.questRepository.getStage(it.id) >= 100 } == true
            else -> false
        }

        private fun replace(player: Player, objective: Objective?) {
            if (objective == null) removeAttribute(player, ATTRIBUTE) else player.setAttribute(ATTRIBUTE, objective)
            player.setAttribute(COMPLETION, false)
            removeAttribute(player, DESCRIPTION)
            sync(player)
        }

        private fun startLevel(player: Player, objective: Objective): Int {
            var low = 1
            var high = 99
            while (low < high) {
                val mid = (low + high + 1) / 2
                if (player.skills.getExperienceByLevel(mid) <= objective.startXp) low = mid else high = mid - 1
            }
            return low
        }

        private fun title(player: Player, objective: Objective): String = when (objective.type) {
            SKILL -> "Increase ${Skills.SKILL_NAME[skill(objective)]} from level ${startLevel(player, objective)} to level ${objective.level}"
            else -> "Complete ${quest(objective)?.name.orEmpty()}"
        }

        private fun description(player: Player, objective: Objective): String {
            if (objective.type == QUEST) {
                val definition = quest(objective) ?: return ""
                if (completed(player, objective)) return "You have completed this quest."
                if (player.questRepository.getStage(definition.id) == 0) {
                    questStruct(objective.id)?.getParam(948, null as String?)?.let { return it }
                }
                return "Follow the quest journal to complete this quest."
            }
            return ObjectiveSuggestions.skillDescription(player, objective.id, startLevel(player, objective), objective.level)
                ?: "Train this skill to reach your target level."
        }

        private fun icon(objective: Objective): Int = when (objective.type) {
            SKILL -> SKILL_ICONS[objective.id]
            else -> questStruct(objective.id)?.getParam(952, -1)?.takeIf { it >= 0 } ?: quest(objective)?.icon ?: -1
        }

        private fun showChoices(player: Player) {
            val seen = getAttribute(player, SEEN_CHOICES, emptyList<Objective>())
            val candidates = ObjectiveSuggestions.choices(player)
            val remaining = candidates.filterNot { candidate -> seen.any { ObjectiveSuggestions.sameTarget(candidate, it) } }
            val choices = remaining.take(CARDS.size)
            player.setAttribute(CHOICES, choices)
            if (choices.isEmpty()) {
                player.interfaceManager.close()
                sendMessage(player, if (candidates.isEmpty()) "There are no more objectives available to you."
                    else "You have viewed all of your available objectives.")
                return
            }
            player.setAttribute(SEEN_CHOICES, seen + choices)
            setComponentVisibility(player, SELECTOR, 3, seen.isNotEmpty())
            for ((index, card) in CARDS.withIndex()) {
                val objective = choices.getOrNull(index)
                setComponentVisibility(player, SELECTOR, card.button, objective == null)
                if (objective == null) {
                    sendIfaceSettings(player, 0, card.button, SELECTOR, -1, -1)
                    continue
                }
                sendString(player, title(player, objective), SELECTOR, card.title)
                sendString(player, description(player, objective), SELECTOR, card.description)
                val sprite = icon(objective)
                setComponentVisibility(player, SELECTOR, card.icon, sprite !in 0..65534)
                if (sprite in 0..65534) player.packetDispatch.sendComponentSprite(SELECTOR, card.icon, sprite)
                sendIfaceSettings(player, 2, card.button, SELECTOR, -1, -1)
            }
            setComponentVisibility(player, SELECTOR, 4, remaining.size <= CARDS.size)
            sendIfaceSettings(player, if (remaining.size > CARDS.size) 2 else 0, 7, SELECTOR, -1, -1)
            sendIfaceSettings(player, 2, 2, SELECTOR, -1, -1)
        }

        /**
         * Called after IF_OPENSUB and when the tracked skill or quest changes.
         */
        fun sync(player: Player) {
            val objective = current(player)
            val activeQuest = objective?.takeIf { it.type == QUEST && !completed(player, it) }?.id ?: 0
            // Cache map elements use these independent selectors; the client renders their polygons.
            setVarbitIfChanged(player, MAP_QUEST_VARBIT, activeQuest)
            setVarbitIfChanged(player, QUEST_LIST_SELECTION_VARBIT, activeQuest)
            setVarbitIfChanged(player, TYPE_VARBIT, objective?.type ?: 0)
            setVarbitIfChanged(player, ID_VARBIT, objective?.id ?: 0)
            if (objective != null) {
                val done = completed(player, objective)
                if (done && !getAttribute(player, COMPLETION, true)) {
                    sendMessage(player, "Congratulations! You have completed your objective.")
                }
                player.setAttribute(COMPLETION, done)
            }
            if (player.interfaceManager.getComponent(ID) == null) return
            setComponentVisibility(player, ID, 5, objective == null)
            setComponentVisibility(player, ID, 6, objective != null)
            setComponentVisibility(player, ID, 32, objective == null)
            setComponentVisibility(player, ID, 3, true)
            sendIfaceSettings(player, 2, 4, ID, -1, -1)
            sendIfaceSettings(player, 2, 33, ID, -1, -1)
            sendIfaceSettings(player, if (objective == null) 0 else 2, 32, ID, -1, -1)
            if (objective == null) {
                setVarc(player, GOAL_XP_VARC, 0)
                setVarc(player, PROGRESS_VARC, 0)
                return
            }
            sendString(player, title(player, objective), ID, 15)
            val description = if (objective.type == SKILL) {
                getAttribute<String?>(player, DESCRIPTION, null) ?: description(player, objective).also {
                    player.setAttribute(DESCRIPTION, it)
                }
            } else description(player, objective)
            sendString(player, description, ID, 16)
            val sprite = icon(objective)
            setComponentVisibility(player, ID, 14, sprite !in 0..65534)
            if (sprite in 0..65534) player.packetDispatch.sendComponentSprite(ID, 14, sprite)
            val progress: Int
            val label: String
            if (objective.type == SKILL) {
                val target = player.skills.getExperienceByLevel(objective.level)
                val gained = player.skills.getExperience(skill(objective)).toInt() - objective.startXp
                progress = if (target <= objective.startXp) 100 else
                    (gained.toLong() * 100 / (target - objective.startXp)).toInt().coerceIn(0, 100)
                label = "$progress%"
                setVarc(player, GOAL_XP_VARC, target)
                setComponentVisibility(player, ID, 23, true)
                setComponentVisibility(player, ID, 24, progress == 0)
            } else {
                val stage = player.questRepository.getStage(quest(objective)!!.id)
                progress = if (stage >= 100) 100 else 0
                label = when { stage >= 100 -> "Completed"; stage > 0 -> "Started"; else -> "Not Started" }
                setVarc(player, GOAL_XP_VARC, 0)
                setComponentVisibility(player, ID, 23, stage <= 0 || stage >= 100)
                setComponentVisibility(player, ID, 24, stage < 100)
            }
            // Component 10 has a varc_1023 transmit listener (CS2 2602).
            setVarc(player, PROGRESS_VARC, progress)
            sendString(player, label, ID, 28)
        }

        private fun setVarbitIfChanged(player: Player, id: Int, value: Int) {
            if (getVarbit(player, id) != value) setVarbit(player, id, value)
        }

        fun skillChanged(player: Player, skillId: Int) {
            val objective = current(player) ?: return
            if (objective.type == SKILL && skill(objective) == skillId) sync(player)
        }

        fun questChanged(player: Player) {
            removeAttribute(player, DESCRIPTION)
            // Also restore/clear map selectors after login when no objective is set.
            sync(player)
        }
    }
}
