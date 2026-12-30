package content.region.misthalin.varrock.quest.shield_of_arrav.dialogue

import content.data.Quests

import content.region.misthalin.varrock.quest.shield_of_arrav.ShieldofArrav
import core.api.finishQuest
import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

private val CERTIFICATE = Item(Items.CERTIFICATE_769)

/**
 * Represents the dialogue file for King Roald.
 *
 * # Relations
 * - [Shield of Arrav][content.region.misthalin.varrock.quest.shield_of_arrav.ShieldofArrav]
 */
class KingRoaldDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (!player!!.inventory.containsItem(CERTIFICATE) && (player!!.inventory.containsItem(ShieldofArrav.PHOENIX_SHIELD) || player!!.inventory.containsItem(ShieldofArrav.BLACKARM_SHIELD))) {
            when (stage) {
                START_DIALOGUE -> player("Your majesty, I have recovered the Shield of Arrav; I", "would like to claim the reward.").also { stage++ }
                1 -> npc("The Shield of Arrav, eh? Yes, I do recall my father,", "King Roald, put a reward out for that.").also { stage++ }
                2 -> npc("Very well.").also { stage++ }
                3 -> npc("If you get the authenticity of the shield verified by the", "curator at the museum and then return here with", "authentication, I will grant your reward.").also { stage = END_DIALOGUE }
            }
        } else if (!player!!.inventory.containsItem(CERTIFICATE) && (player!!.inventory.contains(ShieldofArrav.BLACKARM_CERTIFICATE.id, 1) || player!!.inventory.contains(ShieldofArrav.PHOENIX_CERTIFICATE.id, 1))) {
            when (stage) {
                START_DIALOGUE -> player("Your majesty, I have come to claim the reward for the", "return of the Shield of Arrav.").also { stage++ }
                1 -> interpreter!!.sendItemMessage(if (player!!.inventory.contains(ShieldofArrav.BLACKARM_CERTIFICATE.id, 1)) {
                        ShieldofArrav.BLACKARM_CERTIFICATE.id
                    } else {
                        ShieldofArrav.PHOENIX_CERTIFICATE.id
                    }, "You show the certificate to the king.",).also {
                        stage++
                    }
                2 -> npc("I'm  afraid that's only half the reward certificate. You'll", "have to get the other half and join them together if you", "want to claim the reward.").also { stage = END_DIALOGUE }
            }
        } else if (player!!.inventory.containsItem(CERTIFICATE)) {
            when (stage) {
                START_DIALOGUE -> player("Your majesty, I have come to claim the reward for the", "return of the Shield of Arrav.").also { stage++ }
                1 -> interpreter!!.sendItemMessage(CERTIFICATE.id, "You show the certificate to the king.").also { stage++ }
                2 -> npc("My goodness! This claim is for the reward offered by", "my father many years ago!").also { stage++ }
                3 -> npc("I never thought I would live to see the day when", "someone came forward to claim this reward!").also { stage++ }

                4 -> npc("I heard that you found half the shield, so I will give", "you half of the bounty. That comes to exactly 600 gp!").also { stage++ }
                5 -> {
                    if (isQuestComplete(player!!, Quests.SHIELD_OF_ARRAV.questName)) {
                        stage = END_DIALOGUE
                        return
                    }
                    interpreter!!.sendItemMessage(CERTIFICATE.id, "You hand over a certificate. The king gives you 600 gp.")
                    if (player!!.inventory.remove(CERTIFICATE)) {
                        if (!player!!.inventory.add(Item(Items.COINS_995, 600))) {
                            GroundItemManager.create(Item(Items.COINS_995, 600), player!!)
                        }
                        finishQuest(player!!, Quests.SHIELD_OF_ARRAV.questName)
                        stage = END_DIALOGUE
                    }
                }
            }
        } else {
            abandonFile()
        }
    }
}
