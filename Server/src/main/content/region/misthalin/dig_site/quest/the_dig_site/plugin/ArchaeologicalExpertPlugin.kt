package content.region.misthalin.dig_site.quest.the_dig_site.plugin

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.START_DIALOGUE
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author qmqz (original ArchaeologistcalExpertUsedOnDialogueFile)
 */
class ArchaeologicalExpertPlugin : InteractionListener {

    companion object {
        val ITEMS = intArrayOf(
            Items.ANCIENT_STAFF_4675,
            Items.UNIDENTIFIED_LIQUID_702,
            Items.NITROGLYCERIN_703,
            Items.CHEMICAL_POWDER_700,
            Items.AMMONIUM_NITRATE_701,
            Items.NUGGETS_680,
            Items.NEEDLE_1733,
            Items.ROTTEN_APPLE_1984,
            Items.BROKEN_GLASS_1469,
            Items.BROKEN_ARROW_687,
            Items.PANNING_TRAY_677,
            Items.BONES_526,
            Items.BUTTONS_688,
            Items.CRACKED_SAMPLE_674,
            Items.OLD_TOOTH_695,
            Items.RUSTY_SWORD_686,
            Items.BROKEN_STAFF_689,
            Items.BROKEN_ARMOUR_698,
            Items.DAMAGED_ARMOUR_697,
            Items.CERAMIC_REMAINS_694,
            Items.BELT_BUCKLE_684,
            Items.ANIMAL_SKULL_671,
            Items.ANCIENT_TALISMAN_681,
            Items.SPECIAL_CUP_672,
            Items.TEDDY_673,
            Items.STONE_TABLET_699
        )
    }

    override fun defineListeners() {
        onUseAnyWith(IntType.NPC, NPCs.ARCHAEOLOGICAL_EXPERT_619) { player, used, with ->
            if (used.id == Items.ETCHINGS_4654 && getQuestStage(player, Quests.DESERT_TREASURE.questName) == 1) {
                openDialogue(player, NPCs.ARCHAEOLOGICAL_EXPERT_619, with.asNpc())
                return@onUseAnyWith true
            }
            openDialogue(player, ArchaeologicalExpertListenerDialogueFile(used.id), with as NPC)
            return@onUseAnyWith true
        }
    }
}

/**
 * Represents Archaeological Expert dialogue.
 */
class ArchaeologicalExpertListenerDialogueFile(val it: Int, ) : DialogueFile() {

    companion object {
        fun replaceAll(player: Player, originalItem: Int, newItem: Int, ) {
            for (a in 0..amountInInventory(player, originalItem)) {
                if (inInventory(player, originalItem)) {
                    replaceSlot(
                        player,
                        player.inventory.getSlot(Item(originalItem)),
                        Item(newItem),
                    )
                }
            }
        }
    }

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                when (it) {
                    Items.UNIDENTIFIED_LIQUID_702 -> {
                        player(Chathead.THINKING, "Do you know what this is?")
                        stage = 1
                    }

                    Items.NITROGLYCERIN_703 -> {
                        player(Chathead.THINKING, "Can you tell me any more about this?")
                        stage = 10
                    }

                    Items.CHEMICAL_POWDER_700 -> {
                        player(Chathead.THINKING, "Do you know what this powder is?")
                        stage = 20
                    }

                    Items.ANCIENT_TALISMAN_681 -> {
                        if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) !in 6..7) {
                            npcl(Chathead.FRIENDLY, "Unusual... A ceremonial ornament to the god Zaros.")
                            stage = END_DIALOGUE
                            return
                        }
                        npcl(Chathead.FRIENDLY, "Unusual... This object doesn't appear right...")
                        stage = 30
                    }

                    Items.STONE_TABLET_699 -> {
                        if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 11) {
                            npcl(Chathead.FRIENDLY, "An ancient tablet bearing the name of Zaros.")
                            stage = END_DIALOGUE
                            return
                        }
                        playerl(Chathead.FRIENDLY, "I found this in a hidden cavern beneath the site.")
                        stage = 50
                    }

                    else -> {
                        npcl(Chathead.FRIENDLY, "I don't think that has any archaeological significance.")
                        stage = 100
                    }
                }
            }

            1 -> {
                npcl(Chathead.WORRIED, "Where did you get this?")
                stage = 2
            }

            2 -> {
                player("From one of the barrels at the digsite.")
                stage = 3
            }

            3 -> {
                npcl(
                    Chathead.WORRIED,
                    "This is a VERY dangerous liquid called nitroglycerin. Be careful how you handle it. Don't drop it or it will explode!",
                )
                stage = 4
            }

            4 -> {
                replaceAll(player!!, Items.UNIDENTIFIED_LIQUID_702, Items.NITROGLYCERIN_703)
                end()
            }

            10 -> {
                npcl(
                    Chathead.WORRIED,
                    "Nitroglycerin! This is a dangerous substance. This is normally mixed with other chemicals to produce a potent compound.",
                )
                stage = 11
            }

            11 -> {
                npcl(Chathead.WORRIED, "Be sure not to drop it! That stuff is highly volatile...")
                stage = 12
            }

            12 -> end()

            20 -> {
                npcl(
                    Chathead.WORRIED,
                    "Really, you do find the most unusual items. I know what this is - it's a strong chemical called ammonium nitrate. Why you want this I'll never know...",
                )
                stage = 21
            }

            21 -> {
                replaceAll(player!!, Items.CHEMICAL_POWDER_700, Items.AMMONIUM_NITRATE_701)
                end()
            }

            30 -> {
                npcl(Chathead.FRIENDLY, "Hmmm...")
                stage = 31
            }

            31 -> {
                npcl(Chathead.FRIENDLY, "I wonder... Let me check my guide... Could it be? Surely not!")
                stage = 32
            }

            32 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "From the markings on it, it seems to be a ceremonial ornament to a god named...",
                )
                stage = 33
            }

            33 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "...Zaros? I haven't heard much about him before. This is a great discovery; we know very little of the ancient gods that people worshipped.",
                )
                stage = 34
            }

            34 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "There is some strange writing embossed upon it - it says, 'Zaros will return and wreak his vengeance upon Zamorak the pretender.'",
                )
                stage = 35
            }

            35 -> {
                npcl(Chathead.FRIENDLY, "I wonder what it means by that. Some silly superstition, probably.")
                stage = 36
            }

            36 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Still, I wonder what this is doing around here. I'll tell you what; as you have found this, I will allow you to use the private dig shafts.",
                )
                stage = 37
            }

            37 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "You obviously have a keen eye. Take this letter and give it to one of the workmen, and they will allow you to use them.",
                )
                stage = 38
            }

            38 -> {
                val questStage = getQuestStage(player!!, Quests.THE_DIG_SITE.questName)
                if (questStage in 6..7 && hasAnItem(player!!, Items.INVITATION_LETTER_696).container == null &&
                    removeItem(player!!, Items.ANCIENT_TALISMAN_681)) {
                    addItemOrDrop(player!!, Items.INVITATION_LETTER_696)
                    if (questStage == 6) setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 7)
                }
                end()
            }

            50 -> {
                npcl(Chathead.FRIENDLY, "Incredible!")
                stage = 51
            }

            51 -> {
                playerl(Chathead.FRIENDLY, "There is an altar down there. The place is crawling with skeletons!")
                stage = 52
            }

            52 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Yuck! This is an amazing discovery! All this while we were convinced that no other race had lived here.",
                )
                stage = 53
            }

            53 -> {
                npcl(
                    "It seems the followers of Saradomin have tried to cover up the evidence of this Zaros altar. This whole city must have been built over it!",
                )
                stage = 54
            }

            54 -> {
                npcl(
                    "Thanks for your help; your sharp eyes have spotted what many have missed. Here, take this gold as your reward.",
                )
                stage = 55
            }

            55 -> {
                sendItemDialogue(player!!,Items.GOLD_BAR_2357, "The expert gives you two gold bars as payment.")
                stage = 56
            }

            56 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 11 && removeItem(player!!, Items.STONE_TABLET_699)) {
                    end()
                    finishQuest(player!!, Quests.THE_DIG_SITE.questName)
                    return
                }
                end()
            }

            100 -> end()
        }
    }
}
