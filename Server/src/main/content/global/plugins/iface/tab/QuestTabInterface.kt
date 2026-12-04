package content.global.plugins.iface.tab

import core.cache.def.impl.QuestDefinition
import core.api.openInterface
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
        onNative(190, 18) { player, _, operation, _, slot, _ ->
            val definition = QuestDefinition.forSlot(slot) ?: return@onNative false
            val hasOverview = ObjectiveInterface.questHasOverview(slot)
            val objectiveOperation = if (hasOverview) InterfaceOperation.OP3 else InterfaceOperation.OP2
            if (operation == objectiveOperation) {
                if (player.interfaceManager.getComponent(ObjectiveInterface.ID) == null) return@onNative false
                ObjectiveInterface.selectQuest(player, slot)
                return@onNative true
            }
            if (operation != InterfaceOperation.OP1) return@onNative false
            val id = definition.id
            player.debug("Quest: ${definition.name}, Slot: $slot, Cache ID: $id (::setqueststage $slot <stage>)")
            val quest = player.questRepository.forIndex(id)
            if (quest == null) {
                val name = definition.name ?: return@onNative false
                openInterface(player, Components.QUESTJOURNAL_SCROLL_275)
                QuestJournal.clear(player, name)
                var row = 0
                for (requirement in definition.skills) {
                    QuestJournal.writeRow(player, row++, "Level ${requirement.level} ${requirement.skill}")
                }
                for (required in definition.prerequisiteQuests) {
                    val name = QuestDefinition.forId(required)?.name ?: continue
                    QuestJournal.writeRow(player, row++, name)
                }
                if (definition.requiredQuestPoints > 0) QuestJournal.writeRow(player, row++, "${definition.requiredQuestPoints} Quest Points")
                val stage = if (player.questRepository.isAdminStage(id)) player.questRepository.getStage(id) else 0
                val status = when {
                    stage >= 100 -> "Complete"
                    stage > 0 -> "In progress"
                    else -> "Not started"
                }
                QuestJournal.writeRow(player, row++, "Status: $status")
                QuestJournal.writeRow(player, row, "This quest is not implemented.")
                QuestJournal.finish(player)
                return@onNative true
            }
            openInterface(player, Components.QUESTJOURNAL_SCROLL_275)
            quest.drawJournal(player, quest.getStage(player))
            QuestJournal.finish(player)
            true
        }

        onNative(Components.AREA_TASK_259) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val type = DiaryType.forChild(buttonID) ?: return@onNative false
            val diary = player.achievementDiaryManager.getDiary(type) ?: return@onNative false
            val level = type.childIds.indexOf(buttonID) - 1
            if (type == DiaryType.ARDOUGNE && level == 3 && !diary.isStarted(3)) return@onNative false
            diary.open(player, level.takeIf { it >= 0 })
            true
        }
    }
}
