package content.global.plugins.iface.tab

import core.cache.def.impl.QuestDefinition
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.player.link.quest.QuestJournal
import shared.consts.Components

/**
 * Handles the quest tab reward buttons.
 * @author Emperor, Vexia
 */
class QuestTabInterface : InterfaceListener {

    override fun defineInterfaceListeners() {

        /*
         * Handles filter quests.
         */

        intArrayOf(9, 10).forEach { button ->
            onNative(Components.QUESTLIST_V4_190, button) { player, _, operation, _, _, _ ->
                if (operation != InterfaceOperation.OP1) return@onNative false
                setVarbit(player, 4537, 1 - getVarbit(player, 4537))
                return@onNative true
            }
        }

        /*
         * Handles reverse group order.
         */

        intArrayOf(11, 12).forEach { button ->
            onNative(Components.QUESTLIST_V4_190, button) { player, _, operation, _, _, _ ->
                if (operation != InterfaceOperation.OP1) return@onNative false
                setVarbit(player, 4538, 1 - getVarbit(player, 4538))
                return@onNative true
            }
        }

        onNative(Components.QUESTLIST_V4_190, 18) { player, _, operation, _, slot, _ ->
            val definition = QuestDefinition.forSlot(slot) ?: return@onNative false
            val hasOverview = ObjectiveInterface.questHasOverview(slot)
            val objectiveOperation = if (hasOverview) InterfaceOperation.OP3 else InterfaceOperation.OP2
            if (operation == objectiveOperation) {
                if (player.interfaceManager.getComponent(ObjectiveInterface.ID) == null) return@onNative false
                ObjectiveInterface.selectQuest(player, slot)
                return@onNative true
            }
            if (hasOverview) {
                val notStarted = player.questRepository.getStage(definition.id) == 0
                val overviewOperation = if (notStarted) InterfaceOperation.OP1 else InterfaceOperation.OP2
                val journalOperation = if (notStarted) InterfaceOperation.OP2 else InterfaceOperation.OP1
                if (operation == overviewOperation) return@onNative QuestOverviewInterface.open(player, slot)
                if (operation != journalOperation) return@onNative false
            } else if (operation != InterfaceOperation.OP1) return@onNative false
            openJournal(player, slot, definition)
        }

        onNative(Components.QUESTJOURNAL_SCROLL_275, 317) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val questSlot = getAttribute(player, JOURNAL_SLOT, -1)
            if (!ObjectiveInterface.questHasOverview(questSlot)) return@onNative false
            QuestOverviewInterface.open(player, questSlot)
        }
        onClose(Components.QUESTJOURNAL_SCROLL_275) { player, _ ->
            removeAttribute(player, JOURNAL_SLOT)
            true
        }

        onNative(Components.AREA_TASK_259) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val type = DiaryType.forChild(buttonID) ?: return@onNative false
            val diary = player.achievementDiaryManager.getDiary(type) ?: return@onNative false
            val level = type.childIds.indexOf(buttonID) - 1
            diary.open(player, level.takeIf { it >= 0 })
            true
        }
    }

    private companion object {
        const val JOURNAL_SLOT = "quest-journal:slot"

        fun configureJournalOverview(player: Player, slot: Int) {
            player.setAttribute(JOURNAL_SLOT, slot)
            val overview = ObjectiveInterface.questHasOverview(slot)
            setComponentVisibility(player, Components.QUESTJOURNAL_SCROLL_275, 316, !overview)
            sendIfaceSettings(player, if (overview) 2 else 0, 317, Components.QUESTJOURNAL_SCROLL_275, -1, -1)
        }

        fun openJournal(player: Player, slot: Int, definition: QuestDefinition): Boolean {
            val id = definition.id
            player.debug("Quest: ${definition.name}, Slot: $slot, Cache ID: $id (::setqueststage $slot <stage>)")
            val quest = player.questRepository.forIndex(id)
            if (quest == null) {
                val name = definition.name ?: return false
                if (player.interfaceManager.openComponent(Components.QUESTJOURNAL_SCROLL_275) == null) return false
                QuestJournal.clear(player, name)
                var row = 0
                for (requirement in definition.requiredSkills) {
                    val skill = Skills.SKILL_NAME.getOrNull(requirement.skill) ?: continue
                    QuestJournal.writeRow(player, row++, "Level ${requirement.level} $skill")
                }
                for (required in definition.requiredQuests) {
                    val name = QuestDefinition.forId(required)?.name ?: continue
                    QuestJournal.writeRow(player, row++, name)
                }
                if (definition.minimumQuestPoints > 0) QuestJournal.writeRow(player, row++, "${definition.minimumQuestPoints} Quest Points")
                val stage = if (player.questRepository.isAdminStage(id)) player.questRepository.getStage(id) else 0
                val status = when {
                    stage >= 100 -> "Complete"
                    stage > 0 -> "In progress"
                    else -> "Not started"
                }
                QuestJournal.writeRow(player, row++, "Status: $status")
                QuestJournal.writeRow(player, row, "This quest is not implemented.")
                QuestJournal.finish(player)
                configureJournalOverview(player, slot)
                return true
            }
            if (player.interfaceManager.openComponent(Components.QUESTJOURNAL_SCROLL_275) == null) return false
            quest.drawJournal(player, quest.getStage(player))
            QuestJournal.finish(player)
            configureJournalOverview(player, slot)
            return true
        }
    }

}
