package content.region.kandarin.seers_village.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Vexia (original TheLadyOfTheLake)
 * @author Splinter (original TheLadyOfTheLake)
 * @author pain (original TheLadyOfTheLake)
 */
@Initializable
class LadyOfTheLakeDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val canSeekSword = getQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName) >= 40
        val missingSword = !player!!.hasItem(Item(Items.EXCALIBUR_35, 1))

        if (!isQuestComplete(player, Quests.MERLINS_CRYSTAL.questName)) {
            when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Good day to you sir.").also { stage++ }
                1 -> showTopics(
                    Topic(Chathead.NEUTRAL, "Who are you?", 2),
                    Topic(Chathead.NEUTRAL, "Good day.", 5),
                    IfTopic(Chathead.NEUTRAL, "I seek the sword Excalibur.", 10, canSeekSword),
                )
                2 -> npcl(Chathead.NEUTRAL, "I am the Lady of the Lake.").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.NEUTRAL, "Good day to you ${if (player!!.isMale) "sir" else "madam"}.").also { stage = END_DIALOGUE }
                10 -> npcl(Chathead.NEUTRAL, "Aye, I have that artefact in my possession.").also { stage++ }
                11 -> npcl(Chathead.NEUTRAL, "'Tis very valuable, and not an artefact to be given away lightly.").also { stage++ }
                12 -> npcl(Chathead.NEUTRAL, "I would want to give it away only to one who is worthy and good.").also { stage++ }
                13 -> playerl(Chathead.NEUTRAL, "And how am I meant to prove that?").also { stage++ }
                14 -> npcl(Chathead.NEUTRAL, "I shall set a test for you.").also { stage++ }
                15 -> npcl(Chathead.NEUTRAL, "First I need you to travel to Port Sarim. Then go to the upstairs room of the jeweller's shop there.").also { stage++ }
                16 -> playerl(Chathead.NEUTRAL, "Ok. That seems easy enough.").also {
                    setAttribute(player!!, GameAttributes.ATTR_STATE_TALK_LADY, true)
                    setAttribute(player!!, GameAttributes.ATTR_STATE_TALK_BEGGAR, false)
                    stage = 58
                }
                58 -> end()
                END_DIALOGUE -> end()
            }
        } else {
            when (stage) {
                0 -> {
                    if (Diary.hasClaimedLevelRewards(player, DiaryType.SEERS_VILLAGE, 2) && inEquipmentOrInventory(player, Items.EXCALIBUR_35)) {
                        npcl(Chathead.HAPPY, "I am the Lady of the Lake.")
                        stage = 110
                    } else {
                        npc("Good day to you, " + (if (player!!.isMale) "sir" else "madam") + ".")
                        stage = 1
                    }
                }
                110 -> player("And I'm-").also { stage++ }
                111 -> npc("You're " + player!!.username + ". I see that you have", "earned the trust of Sir Kay.").also { stage++ }

                112 -> player("It was nothing.. really...").also { stage++ }
                113 -> npc("You shall be rewarded handsomely!").also { stage++ }
                114 -> {
                    val recipient = player ?: return false
                    if (!Diary.hasClaimedLevelRewards(recipient, DiaryType.SEERS_VILLAGE, 2)) {
                        npc("You have not yet claimed Sir Kay's reward.")
                        stage = END_DIALOGUE
                        return true
                    }
                    val slot = recipient.inventory.getSlot(Item(Items.EXCALIBUR_35))
                    val weapon = recipient.equipment[EquipmentContainer.SLOT_WEAPON]
                    when {
                        slot >= 0 -> recipient.inventory.replace(Item(Items.ENHANCED_EXCALIBUR_14632), slot)
                        weapon?.id == Items.EXCALIBUR_35 -> {
                            val reward = Item(Items.ENHANCED_EXCALIBUR_14632)
                            if (!recipient.inventory.hasSpaceFor(reward)) {
                                npc("Make some room in your inventory first.")
                                stage = END_DIALOGUE
                                return true
                            }
                            if (!recipient.equipment.remove(weapon)) {
                                stage = END_DIALOGUE
                                return true
                            }
                            if (!recipient.inventory.add(reward)) {
                                addItemOrDrop(recipient, Items.EXCALIBUR_35)
                                stage = END_DIALOGUE
                                return true
                            }
                        }
                        else -> {
                            npc("You must bring Excalibur to me first.")
                            stage = END_DIALOGUE
                            return true
                        }
                    }
                    interpreter!!.sendItemMessage(Items.ENHANCED_EXCALIBUR_14632, "The Lady of the Lake reaches out and touches the", "blade Excalibur which seems to vibrate with new power.")
                    stage++
                }
                115 -> player("What does this do then?").also { stage++ }
                116 -> npc("I made the blade more powerful, and also gave it a", "rather healthy effect when you use the special.").also { stage++ }
                117 -> player("Thanks!").also { stage = 58 }
                1 -> showTopics(
                    Topic(Chathead.NEUTRAL, "Who are you?", 2),
                    Topic(Chathead.NEUTRAL, "Good day.", 5),
                    IfTopic(Chathead.NEUTRAL, "I seek the sword Excalibur.", 50, missingSword),
                )
                2 -> npcl(Chathead.NEUTRAL, "I am the Lady of the Lake.").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.NEUTRAL, "Good day to you ${if (player!!.isMale) "sir" else "madam"}.").also { stage = 58 }
                50 -> npc("... But you have already proved thyself to be worthy", "of wielding it once already. I shall return it to you", "if you can prove yourself to still be worthy.").also { stage++ }
                51 -> player("... And how can I do that?").also { stage++ }
                52 -> npc("Why, by proving yourself to be above material goods.").also { stage++ }
                53 -> npc("500 coins ought to do it.").also { stage++ }
                54 -> if (player!!.inventory.contains(Items.COINS_995, 500)) {
                    player("Ok, here you go.").also { stage = 56 }
                } else {
                    player("I don't have that kind of money...").also { stage = 55 }
                }

                55 -> npc("Well, come back when you do.").also { stage = END_DIALOGUE }
                56 -> if (player!!.inventory.freeSlots() == 0) {
                    player("Sorry, I don't seem to have enough inventory space.").also { stage = END_DIALOGUE }
                } else {
                    if (player!!.hasItem(Item(Items.EXCALIBUR_35, 1)) ||
                        !player!!.inventory.remove(Item(Items.COINS_995, 500))) {
                        stage = END_DIALOGUE
                        return true
                    }
                    if (!player!!.inventory.add(Item(Items.EXCALIBUR_35, 1))) {
                        addItemOrDrop(player!!, Items.COINS_995, 500)
                        stage = END_DIALOGUE
                        return true
                    }
                    npc("You are still worthy to wield Excalibur! And thanks", "for the cash! I felt like getting a new haircut!")
                    stage++
                }
                57 -> interpreter!!.sendDialogue("The lady of the Lake hands you Excalibur.").also { stage++ }
                58 -> end()
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LadyOfTheLakeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LADYOFTHELAKE_250)
}
