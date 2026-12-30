package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.dialogue

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.finishQuest
import core.api.getQuestStage
import core.api.openDialogue
import core.api.sendMessage
import core.game.dialogue.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager
import core.plugin.Initializable
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents Azzanadra dialogue.
 */
@Initializable
class AzzanadraDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        openDialogue(player!!, AzzanadraDialogueFile(), npc)
        return false
    }

    override fun newInstance(player: Player?): Dialogue {
        return AzzanadraDialogue(player)
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.AZZANADRA_1970, NPCs.AZZANADRA_REAL_1971)
    }
}

class AzzanadraDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                if (getQuestStage(player!!, DesertTreasure.questName) != 10) {
                    end()
                    return
                }
                npcl(Chathead.OLD_DEFAULT, "I knew they could not trap me here for long!")
                stage = 1
            }

            1 -> {
                npcl(Chathead.OLD_DEFAULT, "Well done, soldier, tell me, how goes the battle?")
                stage = 2
            }

            2 -> {
                playerl(Chathead.THINKING, "Battle?")
                stage = 3
            }

            3 -> {
                npcl(Chathead.OLD_DEFAULT, "You do not know of the battle?")
                stage = 4
            }

            4 -> {
                npcl(Chathead.OLD_DEFAULT, "More time must have passed than I had thought...")
                stage = 5
            }

            5 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "Tell me, what news of great Paddewwa? Do the shining spires of Lassar still stand? And what of glorious Annakarl? The fortress is still intact?"
                )
                stage = 6
            }

            6 -> {
                player("Uh...", "Sorry, I've never heard of them...")
                stage = 7
            }

            7 -> {
                npcl(Chathead.OLD_SAD, "No!")
                stage = 8
            }

            8 -> {
                npcl(Chathead.OLD_SAD, "My lord... What has become of you? I cannot hear your voice in my mind anymore!")
                stage = 9
            }

            9 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "My thanks to you brave warrior for your help in freeing me from this accursed tomb, but it seems I have much to do to make amends."
                )
                stage = 10
            }

            10 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "If the shining cities no longer stand, then it means that we must have failed my lord..."
                )
                stage = 11
            }

            11 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "How long have I been trapped here? Master... Have you truly been dispatched from this world?"
                )
                stage = 12
            }

            12 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "Warrior, for your efforts in freeing me, I offer you the gift of knowledge."
                )
                stage = 13
            }

            13 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "I bestow upon you the ancient magicks, taught me by my Lord before his disappearance, may you use them well in battle for our people!"
                )
                stage = 14
            }

            14 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "They will replace the knowledge you previously had, but you may switch between them by praying at the altar in this room at any time."
                )
                stage = 15
            }

            15 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "I trust that we shall meet again adventurer, I offer you the blessings of myself and my master in all of your endeavours!"
                )
                stage = 16
            }

            16 -> {
                npcl(
                    Chathead.OLD_DEFAULT,
                    "Now, I must leave you, for there must be some trace of my master's power left somewhere. Feel free to use the portal I shall create to return here easily in the future!"
                )
                stage = 17
            }

            17 -> {
                end()
                if (getQuestStage(player!!, DesertTreasure.questName) == 10) {
                    sendMessage(player!!, "A strange wisdom has filled your mind...")
                    finishQuest(player!!, DesertTreasure.questName)
                    player!!.spellBookManager.setSpellBook(SpellBookManager.SpellBook.ANCIENT)
                    player!!.spellBookManager.update(player!!)
                }
            }
        }
    }
}