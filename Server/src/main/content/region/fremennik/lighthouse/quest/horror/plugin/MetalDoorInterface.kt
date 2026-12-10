package content.region.fremennik.lighthouse.quest.horror.plugin

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.interaction.InterfaceListener
import shared.consts.Components
import shared.consts.Sounds

class MetalDoorInterface : InterfaceListener {
    companion object {
        private const val UNLOCK_DOOR_THRESHOLD = 5
        private const val QUEST_STAGE_OPEN_DOOR = 50

        private val runeComponents = mapOf(
            GameAttributes.QUEST_HFTD_USE_FIRE_RUNE  to 2,
            GameAttributes.QUEST_HFTD_USE_AIR_RUNE   to 3,
            GameAttributes.QUEST_HFTD_USE_EARTH_RUNE to 4,
            GameAttributes.QUEST_HFTD_USE_WATER_RUNE to 5,
            GameAttributes.QUEST_HFTD_USE_ARROW      to 6,
            GameAttributes.QUEST_HFTD_USE_SWORD      to 7,
        )
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.HORROR_METALDOOR_142) { player, component ->
            val quest = Quests.HORROR_FROM_THE_DEEP.questName
            if (isQuestComplete(player, quest)) return@onOpen true

            component.afterOpen = {
                if (getQuestStage(player, quest) < QUEST_STAGE_OPEN_DOOR &&
                    getAttribute(player, GameAttributes.QUEST_HFTD_UNLOCK_DOOR, 0) > UNLOCK_DOOR_THRESHOLD
                ) {
                    closeInterface(player)
                    sendMessage(player, "You hear the sound of something moving within the wall.")
                    playAudio(player, Sounds.STRANGEDOOR_SOUND_1627, 1)
                    setQuestStage(player, quest, QUEST_STAGE_OPEN_DOOR)
                } else {
                    runeComponents.forEach { (attribute, componentIndex) ->
                        val used = getAttribute(player, attribute, 0) == 1
                        setComponentVisibility(player, component.id, componentIndex, !used)
                    }
                }
            }
            return@onOpen true
        }
    }
}
