package content.global.plugins.iface.tab

import core.api.*
import core.cache.def.impl.EnumType
import core.cache.def.impl.QuestType
import core.cache.def.impl.StructType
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
            if (player.interfaceManager.openComponent(SELECTOR) != null) showChoices(player)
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
                    if (!available(player, objective)) {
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
        private const val SKILL = 1
        private const val QUEST = 2
        private const val TYPE_VARBIT = 6503
        private const val ID_VARBIT = 6505
        private const val GOAL_XP_VARC = 1021
        private const val PROGRESS_VARC = 1023
        private const val PROGRESS_SCRIPT = 2602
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
        private fun quest(objective: Objective) = QuestType.forSlot(objective.id)
        private fun questStruct(slot: Int): StructType? = (EnumType.get(QUEST_STRUCTS).dataStore[slot] as? Int)?.let { StructType.get(it) }
        private fun valid(objective: Objective): Boolean = when (objective.type) {
            SKILL -> objective.id in SKILLS && objective.level in 2..99 && objective.startXp in 0..200000000
            QUEST -> quest(objective)?.name != null
            else -> false
        }

        internal fun restore(player: Player, objective: Objective) {
            if (valid(objective)) player.setAttribute(ATTRIBUTE, objective)
        }

        fun questHasOverview(slot: Int): Boolean = questStruct(slot)?.getParam(694, 0) == 1

        fun enableQuestOptions(player: Player) {
            // ql4_init_general assigns Set Objective as OP2 or OP3 depending on param_694.
            sendIfaceSettings(player, 6, 18, 190, 0, 166)
            for (slot in EnumType.get(QUEST_STRUCTS).dataStore.keys) {
                if (questHasOverview(slot)) sendIfaceSettings(player, 10, 18, 190, slot, slot)
            }
        }

        private fun skillAvailable(config: StatsTabInterface.Companion.SkillConfig): Boolean =
            GameWorld.settings?.isMembers == true || config.configID !in setOf(8, 9, 10, 20, 21, 22, 23, 24)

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

        fun selectQuest(player: Player, slot: Int) {
            val objective = Objective(QUEST, slot)
            if (!available(player, objective)) {
                sendMessage(player, "This quest is already completed or is not available.")
                return
            }
            replace(player, objective)
            player.interfaceManager.setViewedTab(7)
        }

        private fun available(player: Player, objective: Objective): Boolean {
            if (!valid(objective)) return false
            return when (objective.type) {
                SKILL -> skillAvailable(SKILLS.getValue(objective.id)) && player.skills.getStaticLevel(skill(objective)) < objective.level
                QUEST -> quest(objective)?.let {
                    (!it.members || GameWorld.settings?.isMembers == true) &&
                        player.questRepository.forIndex(it.id) != null && player.questRepository.getStage(it.id) < 100
                } == true
                else -> false
            }
        }

        private fun replace(player: Player, objective: Objective?) {
            if (objective == null) removeAttribute(player, ATTRIBUTE) else player.setAttribute(ATTRIBUTE, objective)
            sync(player)
        }

        private fun title(objective: Objective): String = when (objective.type) {
            SKILL -> "Increase ${Skills.SKILL_NAME[skill(objective)]} to level ${objective.level}"
            else -> "Complete ${quest(objective)?.name.orEmpty()}"
        }

        private fun description(objective: Objective): String = when (objective.type) {
            SKILL -> "Train this skill to reach your target level."
            else -> "Follow the quest journal to complete this quest."
        }

        private fun icon(objective: Objective): Int = when (objective.type) {
            SKILL -> SKILL_ICONS[objective.id]
            else -> questStruct(objective.id)?.getParam(952, -1) ?: -1
        }

        private fun showChoices(player: Player) {
            val skills = SKILLS.values.mapNotNull { config ->
                val level = player.skills.getStaticLevel(config.skillID)
                if (level >= 99 || !skillAvailable(config)) null else Objective(SKILL, config.configID, (level + 5).coerceAtMost(99),
                    player.skills.getExperience(config.skillID).toInt())
            }.shuffled()
            val quests = EnumType.get(QUEST_STRUCTS).dataStore.keys.map { Objective(QUEST, it) }
                .filter { available(player, it) }.shuffled()
            val previous = getAttribute(player, CHOICES, emptyList<Objective>())
            val candidates = (skills.take(4) + quests.take(2) + (skills.drop(4) + quests.drop(2)).shuffled()).distinct()
            val choices = (candidates.filterNot { it in previous } + candidates.filter { it in previous }).take(CARDS.size)
            player.setAttribute(CHOICES, choices)
            setComponentVisibility(player, SELECTOR, 3, true) // no verified recommendation ranking
            for ((index, card) in CARDS.withIndex()) {
                val objective = choices.getOrNull(index)
                setComponentVisibility(player, SELECTOR, card.button, objective == null)
                if (objective == null) continue
                sendString(player, title(objective), SELECTOR, card.title)
                sendString(player, description(objective), SELECTOR, card.description)
                val sprite = icon(objective)
                setComponentVisibility(player, SELECTOR, card.icon, sprite !in 0..65534)
                if (sprite in 0..65534) player.packetDispatch.sendComponentSprite(SELECTOR, card.icon, sprite)
                sendIfaceSettings(player, 2, card.button, SELECTOR, -1, -1)
            }
            setComponentVisibility(player, SELECTOR, 4, candidates.size <= CARDS.size)
            sendIfaceSettings(player, 2, 7, SELECTOR, -1, -1)
            sendIfaceSettings(player, 2, 2, SELECTOR, -1, -1)
        }

        /**
         * Called after IF_OPENSUB and when the tracked skill or quest changes.
         */
        fun sync(player: Player) {
            if (player.interfaceManager.getComponent(ID) == null) return
            val objective = current(player)
            setVarbit(player, TYPE_VARBIT, objective?.type ?: 0)
            setVarbit(player, ID_VARBIT, objective?.id ?: 0)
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
            sendString(player, title(objective), ID, 15)
            sendString(player, description(objective), ID, 16)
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
            setVarc(player, PROGRESS_VARC, progress)
            if (progress > 0) player.packetDispatch.sendRunScript(PROGRESS_SCRIPT, "")
            sendString(player, label, ID, 28)
        }

        fun skillChanged(player: Player, skillId: Int) {
            val objective = current(player) ?: return
            if (objective.type == SKILL && skill(objective) == skillId) sync(player)
        }

        fun questChanged(player: Player) {
            if (current(player)?.type == QUEST) sync(player)
        }
    }
}
