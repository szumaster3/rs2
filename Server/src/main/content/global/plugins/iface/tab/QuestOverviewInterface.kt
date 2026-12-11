package content.global.plugins.iface.tab

import core.api.*
import core.cache.def.impl.QuestDefinition
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.net.packet.PacketProcessor

/**
 * Represents the quest overview and NPC quest offers.
 * [Source](https://runescape.wiki/w/Quest_Overview?oldid=2053153) (20 December 2009)
 */
class QuestOverviewInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val view = getAttribute<View?>(player, VIEW, null) ?: return@onNative false
            val definition = QuestDefinition.forSlot(view.slot) ?: return@onNative false
            when (button) {
                17 -> player.interfaceManager.close()
                64, 65 -> {
                    ObjectiveInterface.toggleQuest(player, view.slot)
                    ObjectiveInterface.syncOverview(player, view.slot)
                }
                62, 63 -> {
                    if (player.questRepository.getStage(definition.id) != 0) return@onNative false
                    val offer = view.offer
                    if (offer != null && !offer.isCurrent(player)) return@onNative false
                    if (button == 62 && (!ObjectiveInterface.questAvailableInWorld(view.slot, definition) ||
                            player.questRepository.forIndex(definition.id)?.hasRequirements(player) != true)) {
                        sendMessage(player, "You do not meet the requirements to start this quest.")
                        return@onNative true
                    }
                    if (!player.interfaceManager.close()) return@onNative true
                    if (offer != null) {
                        if (offer.isCurrent(player)) {
                            if (button == 62) offer.accept() else offer.decline()
                        }
                    } else if (button == 62) {
                        val journal = definition.journal ?: return@onNative true
                        if (journal.overviewStartNpc < 0 || !PacketProcessor.talkToVisibleNpc(player, journal.overviewStartNpc)) {
                            journal.overviewStart?.takeIf { it.isNotBlank() }?.let { sendMessage(player, it) }
                        }
                    }
                }
                else -> return@onNative false
            }
            true
        }
        onClose(ID) { player, _ ->
            removeAttribute(player, VIEW)
            true
        }
    }

    private data class Offer(val dialogue: Dialogue, val file: DialogueFile?, val stage: Int, val accept: () -> Unit, val decline: () -> Unit) {
        fun isCurrent(player: Player): Boolean {
            val owner = player.dialogueInterpreter.dialogue ?: return false
            return owner === dialogue && owner.file === file && (owner.file?.stage ?: owner.stage) == stage
        }
    }
    private data class View(val slot: Int, val offer: Offer?)

    companion object {
        const val ID = 178
        private const val VIEW = "quest-overview:view"

        /**
         * Keeps the owning NPC dialogue active while answering or tracking its quest offer.
         */
        internal fun preservesDialogue(player: Player, button: Int, operation: Int, slot: Int): Boolean {
            if (operation != InterfaceOperation.OP1 || slot != -1 || button !in 62..65) return false
            val view = getAttribute<View?>(player, VIEW, null) ?: return false
            return view.offer?.isCurrent(player) == true
        }

        /**
         * Opens the overview from the quest tab or journal, including the start prompt for unstarted quests.
         */
        fun open(player: Player, slot: Int): Boolean = open(player, slot, null)

        /**
         * Offers a quest from its existing NPC dialogue without allowing remote quest starts.
         */
        fun offer(player: Player, questId: Int, accept: () -> Unit, decline: () -> Unit): Boolean {
            val slot = ObjectiveInterface.slotForQuest(questId) ?: return false
            val dialogue = player.dialogueInterpreter.dialogue ?: return false
            if (player.questRepository.getStage(questId) != 0) return false
            return open(player, slot, Offer(dialogue, dialogue.file, dialogue.file?.stage ?: dialogue.stage, accept, decline))
        }

        private fun open(player: Player, slot: Int, offer: Offer?): Boolean {
            val definition = QuestDefinition.forSlot(slot) ?: return false
            val journal = definition.journal ?: return false
            if (!journal.hasOverview) return false
            if (player.interfaceManager.openComponent(ID) == null) return false
            player.setAttribute(VIEW, View(slot, offer))
            val stage = player.questRepository.getStage(definition.id)
            val requirements = buildList {
                if (!ObjectiveInterface.questAvailableInWorld(slot, definition)) add("Members only")
                for (requirement in definition.requiredSkills) {
                    val name = Skills.SKILL_NAME.getOrNull(requirement.skill) ?: continue
                    val colour = if (player.skills.getStaticLevel(requirement.skill) >= requirement.level) "00ff00" else "ff0000"
                    add("<col=$colour>Level ${requirement.level} $name</col>")
                }
                for (required in definition.requiredQuests) {
                    val name = QuestDefinition.forId(required)?.name ?: continue
                    val colour = if (player.questRepository.getStage(required) >= 100) "00ff00" else "ff0000"
                    add("<col=$colour>$name</col>")
                }
                if (definition.minimumQuestPoints > 0) add("${definition.minimumQuestPoints} Quest Points")
            }.ifEmpty { listOf("None") }.joinToString("<br>")
            val items = journal.overviewItems ?: "None"
            sendString(player, definition.name.orEmpty(), ID, 24)
            sendString(player, journal.overviewStart.orEmpty(), ID, 39)
            sendString(player, requirements, ID, 42)
            sendString(player, items, ID, 45)
            sendString(player, journal.overviewCombat ?: "None", ID, 48)
            sendString(player, journal.overviewRewards.orEmpty(), ID, 51)
            player.packetDispatch.sendRunScript(2827, "s", requirements)
            player.packetDispatch.sendRunScript(2828, "s", items)
            val icon = journal.overviewIcon.takeIf { it >= 0 } ?: definition.icon
            setComponentVisibility(player, ID, 68, icon !in 0..65534)
            if (icon in 0..65534) player.packetDispatch.sendComponentSprite(ID, 68, icon)
            val notStarted = stage == 0
            val canOffer = notStarted && player.questRepository.forIndex(definition.id) != null &&
                ObjectiveInterface.questAvailableInWorld(slot, definition)
            // Interface 178 has separate start (53) and status (54) containers.
            // The objective checkbox belongs to 53; keep it visible for started quests.
            setComponentVisibility(player, ID, 53, stage >= 100)
            setComponentVisibility(player, ID, 54, stage < 100)
            setComponentVisibility(player, ID, 62, !canOffer)
            setComponentVisibility(player, ID, 63, !canOffer)
            when {
                stage >= 100 -> sendString(player, "Completed", ID, 58)
                canOffer -> sendString(player, "Start this quest?", ID, 61)
                else -> sendString(player, "Quest progress: ${if (notStarted) "Not Started" else "Started"}", ID, 61)
            }
            val canTrack = stage < 100 && player.questRepository.forIndex(definition.id) != null &&
                ObjectiveInterface.questAvailableInWorld(slot, definition)
            for (child in intArrayOf(64, 65)) {
                setComponentVisibility(player, ID, child, !canTrack)
                sendIfaceSettings(player, if (canTrack) 2 else 0, child, ID, -1, -1)
            }
            for (child in intArrayOf(62, 63)) sendIfaceSettings(player, if (canOffer) 2 else 0, child, ID, -1, -1)
            sendIfaceSettings(player, 2, 17, ID, -1, -1)
            ObjectiveInterface.syncOverview(player, slot)
            return true
        }
    }
}
