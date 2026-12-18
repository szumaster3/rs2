package content.region.karamja.brimhaven.dialogue

import core.game.dialogue.Chathead
import core.ServerStore
import core.api.note
import core.game.dialogue.Dialogue
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import java.util.Locale

/**
 * Handles Dell Monti's daily Karamja diary reward.
 */
@Initializable
class DellMontiDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val recipient = player ?: return false
        when (stage) {
            0 -> {
                if (!Diary.hasClaimedLevelRewards(recipient, DiaryType.KARAMJA, 0)) {
                    npcl(Chathead.NEUTRAL, "Hello. Have you tried completing the Karamja Achievement Diary?")
                    stage = END_DIALOGUE
                } else {
                    npcl(Chathead.NEUTRAL, "Hello! Would you like your daily allowance of pineapples?")
                    stage = 1
                }
            }
            1 -> {
                options("Yes, please.", "No, thanks.")
                stage = 2
            }
            2 -> {
                if (buttonId == 1) {
                    val store = ServerStore.getArchive("daily-karamja-pineapples")
                    val key = recipient.username.lowercase(Locale.ROOT)
                    val reward = note(Item(Items.PINEAPPLE_2114, 40))
                    when {
                        !Diary.hasClaimedLevelRewards(recipient, DiaryType.KARAMJA, 0) -> npc("You haven't earned that reward yet.")
                        store[key]?.asBoolean == true -> npc("You've already had your pineapples today.")
                        !recipient.inventory.hasSpaceFor(reward) || !recipient.inventory.add(reward) -> npc("Come back when you have some room in your inventory.")
                        else -> {
                            store.addProperty(key, true)
                            npc("Here you are. Forty pineapples, free of charge!")
                        }
                    }
                } else {
                    end()
                    return true
                }
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DellMontiDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DELL_MONTI_3227)
}
