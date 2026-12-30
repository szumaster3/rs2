package content.region.realms.zanaris.quest.lost_city.dialogue

import content.data.Quests

import content.region.realms.zanaris.quest.lost_city.plugin.LostCityPlugin
import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Shamus dialogue.
 *
 * Relations:
 * - [Lost City quest][content.region.realms.zanaris.quest.lost_city.plugin.LostCity]
 * @author lila
 * @author Vexia
 */
@Initializable
class ShamusDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npcl(Chathead.OLD_ANGRY1, "Ay yer big elephant! Yer've caught me, to be sure! What would an elephant like yer be wanting wid ol' Shamus then?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getQuestStage(player, Quests.LOST_CITY.questName)) {
            0 -> when (stage++) {
                0 -> playerl(Chathead.THINKING, "I'm not sure.")
                1 -> npcl(Chathead.OLD_ANGRY1, "Well you'll have to be catchin' me again when yer are, elephant!")
                2 -> end().also { LostCityPlugin.disappearShamus() }
            }

            10 -> when (stage++) {
                0 -> playerl(Chathead.NEUTRAL, "I want to find Zanaris.")
                1 -> npcl(Chathead.OLD_DEFAULT, "Zanaris is it now? Well well well... Yer'll be needing to be going to that funny little shed out there in the swamp, so you will.")
                2 -> playerl(Chathead.THINKING, "...but... I thought... Zanaris was a city?")
                3 -> npcl(Chathead.OLD_DEFAULT, "Aye that it is!")
                4 -> playerl(Chathead.THINKING, "...How does it fit in a shed then?")
                5 -> npcl(Chathead.OLD_NORMAL, "Ah yer stupid elephant! The city isn't IN the shed! The doorway to the shed is being a portal to Zanaris, so it is.")
                6 -> playerl(Chathead.HALF_THINKING, "So I just walk into the shed and end up in Zanaris then?")
                7 -> npcl(Chathead.OLD_NORMAL, "Oh, was I fergetting to say? Yer need to be carrying a Dramenwood staff to be getting there! Otherwise Yer'll just be ending up in the shed.")
                8 -> playerl(Chathead.ASKING, "So where would I get a staff?")
                9 -> npcl(Chathead.OLD_NORMAL, "Dramenwood staffs are crafted from branches of the Dramen tree, so they are. I hear there's a Dramen tree over on the island of Entrana in a cave.")
                10 -> npcl(Chathead.OLD_DEFAULT, "or some such. There would be probably be a good place for an elephant like yer to be starting looking I reckon.")
                11 -> npcl(Chathead.OLD_NORMAL, "The monks are running a ship from Port Sarim to Entrana, I hear too. Now leave me alone yer elephant!")
                12 -> end().also {
                    LostCityPlugin.disappearShamus()
                    sendDialogue("The leprechaun magically disappears.")
                    setQuestStage(player, Quests.LOST_CITY.questName, 20)
                }
            }

            else -> when (stage++) {
                0 -> playerl(Chathead.THINKING, "I'm not sure.")
                1 -> {
                    val pronoun = if (player.isMale) "he" else "she"
                    npcl(Chathead.OLD_NORMAL, "HA! Look at yer! Look at the stupid elephant who tries to go catching a leprechaun when $pronoun don't even be knowing what $pronoun wants!")
                }

                2 -> end().also { LostCityPlugin.disappearShamus() }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SHAMUS_654)
}
