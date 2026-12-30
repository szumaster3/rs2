package content.region.karamja.ape_atoll.dialogue

import content.data.Quests

import content.region.kandarin.gnome_stronghold.quest.monkey_madness.cutscene.DungeonPlanCutscene
import core.api.*
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.item.Item
import core.game.world.update.flag.context.Graphics
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items

class ZooknockAfterBattleDialogueFile : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> end()
        }
    }
}

/**
 * @author qmqz
 */
class ZooknockDialogueFile(private val itemUsed: Int, private val offered: Item? = null) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val owner = player ?: return
        val zooknock = npc ?: return end()
        if (!zooknock.isActive || !owner.location.withinMaxnormDistance(zooknock.location, 1)) return end()

        when (stage) {
            0 -> when {
                getAttribute(owner, "mm:amulet-pending", false) && getQuestStage(owner, Quests.MONKEY_MADNESS.questName) in 30..31 -> {
                    npc(Chathead.OLD_CALM_TALK1, "Nicely done.").also { stage = 17 }
                }
                offered != null -> {
                    val (key, next) = when (itemUsed) {
                        Items.GOLD_BAR_2357 -> "mm:gold-given" to 15
                        Items.MAMULET_MOULD_4020 -> "mm:mould-given" to 20
                        Items.MONKEY_DENTURES_4006 -> "mm:dentures-given" to 30
                        else -> return end()
                    }
                    if (getAttribute(owner, key, false)) {
                        npc("You've already given me that.").also { stage = END_DIALOGUE }
                        return
                    }
                    if (!inInventory(owner, offered) || offered.id != itemUsed ||
                        !inventoryTransaction(owner) { removeFromSlot(offered) }) return end()
                    setAttribute(owner, "/save:$key", true)
                    if (validateAmuletItemsGiven() == null) setAttribute(owner, "/save:mm:amulet-pending", true)
                    playerl(Chathead.HALF_ASKING, "What do you think of this?")
                    stage = next
                }

                itemUsed == Items.MONKEY_BONES_3179 && !getAttribute(player!!, "/save:mm:bones-given", false) -> {
                    if (!removeItem(owner, Items.MONKEY_BONES_3179)) return end()
                    setAttribute(player!!, "/save:mm:bones-given", true)
                    sendItemDialogue(player!!, Items.MONKEY_BONES_3179, "You hand Zooknock the monkey remains.")
                    stage = 3
                }

                itemUsed == Items.MONKEY_TALISMAN_4023 && !getAttribute(player!!, "/save:mm:talisman-given", false) -> {
                    if (!removeItem(owner, Items.MONKEY_TALISMAN_4023)) return end()
                    setAttribute(player!!, "/save:mm:talisman-given", true)
                    sendItemDialogue(player!!, Items.MONKEY_TALISMAN_4023, "You hand Zooknock the monkey talisman.")
                    stage = 3
                }
                else -> end()
            }

            2 -> npcl(Chathead.ASKING, "Nicely done!").also { stage++ }
            3 -> if (validateTalismanItemsGiven() != null) {
                npcl(Chathead.OLD_CALM_TALK1, validateTalismanItemsGiven()).also { stage = END_DIALOGUE }
            } else {
                npcl("Excellent!").also { stage = 5 }
            }
            5 -> npcl("Bear with me human: I must now cast an extremely powerful spell. It is not often we are successful in investing shapeshifting powers within objects.").also { stage++ }
            6 -> sendItemDialogue(player!!, Items.MONKEY_GREEGREE_4024, "Zooknock hands you back the talisman. It seems to glow slightly.").also {
                addItemOrDrop(player!!, Items.MONKEY_GREEGREE_4024, 1)
                npc!!.graphics(Graphics(shared.consts.Graphics.NECKLACE_TELEPORT_REWORK_SPOTANIM_NPC_2_134, 96))
                stage = 8
            }
            8 -> npcl("I am afraid I have not been able to fully invest my powers in that talisman. You may use it, but it will continue to draw its energy directly from me.").also { stage++ }
            9 -> npcl("The range at which I will be able to sustain it is limited. I cannot ensure it will be effective off the atoll.").also { stage++ }
            10 -> npcl("Furthermore, you will not be able to attack whilst using this, so be careful. Perhaps when I refine my spells I could look into making this possible.").also {
                end()
                DungeonPlanCutscene(player!!).start()
                setQuestStage(player!!, Quests.MONKEY_MADNESS.questName, 32)
                stage = 14
            }
            14 -> {
                val componentId = Components.QUESTSCROLL_VER3_277
                player!!.interfaceManager.open(Component(componentId))
                drawReward(player!!, Items.MSPEAK_AMULET_4022)
                for (i in 0..17) {
                    when (i) {
                        3 -> sendString(player!!, "Monkey Madness: Chapter 3", componentId, i)
                        9 -> sendString(player!!, "In which our ${if (player!!.isMale) "hero finds himself" else "heroine finds herself"} contending with life as a", componentId, i)
                        10 -> sendString(player!!, "monkey.", componentId, i)
                        else -> sendString(player!!, "", componentId, i)
                    }
                }
                stage = 99
            }
            15 -> sendItemDialogue(player!!, Items.GOLD_BAR_2357, "You hand Zooknock the gold bar.").also { stage++ }
            16 -> npc(Chathead.OLD_CALM_TALK1, "Nicely done.").also { stage++ }
            17 -> {
                if (validateAmuletItemsGiven() != null) {
                    npcl(Chathead.OLD_CALM_TALK1, validateAmuletItemsGiven()).also { stage = END_DIALOGUE }
                } else {
                    npcl(Chathead.OLD_CALM_TALK1, "Now listen closely, human. I will cast a spell to enchant this gold bar with the power contained in these monkey dentures.").also { stage = 40 }
                }
            }

            20 -> sendItemDialogue(player!!, Items.MAMULET_MOULD_4020, "You hand Zooknock the monkey amulet mould.").also { stage++ }
            21 -> npc(Chathead.OLD_CALM_TALK1, "Good work.").also { stage++ }
            22 -> {
                if (validateAmuletItemsGiven() != null) {
                    npcl(Chathead.OLD_CALM_TALK1, validateAmuletItemsGiven()).also { stage = END_DIALOGUE }
                } else {
                    npcl(Chathead.OLD_CALM_TALK1, "Now listen closely, human. I will cast a spell to enchant this gold bar with the power contained in these monkey dentures.").also { stage = 40 }
                }
            }
            30 -> sendItemDialogue(player!!, Items.MONKEY_DENTURES_4006, "You hand Zooknock the magical monkey dentures.").also { stage++ }
            31 -> npc(Chathead.OLD_CALM_TALK1, "Nicely done.").also { stage++ }
            32 -> {
                if (validateAmuletItemsGiven() != null) {
                    npcl(Chathead.OLD_CALM_TALK1, validateAmuletItemsGiven()).also { stage = END_DIALOGUE }
                } else {
                    npcl(Chathead.OLD_CALM_TALK1, "Now listen closely, human. I will cast a spell to enchant this gold bar with the power contained in these monkey dentures.").also { stage = 40 }
                }
            }
            40 -> npcl(Chathead.OLD_CALM_TALK1, "You must then smith the gold using the monkey amulet mould. However, unless you do this in a place of religious significance to the monkeys, the spirits").also { stage++ }
            41 -> npcl(Chathead.OLD_CALM_TALK2, "contained within will likely depart.").also { stage++ }
            42 -> playerl(Chathead.FRIENDLY, "Where do I find a place of religious significance to monkeys?").also { stage++ }
            43 -> npcl(Chathead.OLD_CALM_TALK1, "Somewhere in the village. It out to be obvious. Now give me a moment.").also {
                npc!!.graphics(Graphics(shared.consts.Graphics.NECKLACE_TELEPORT_REWORK_SPOTANIM_NPC_2_134, 96))
                stage++
            }

            44 -> {
                if (!getAttribute(owner, "mm:amulet-pending", false) || validateAmuletItemsGiven() != null ||
                    getQuestStage(owner, Quests.MONKEY_MADNESS.questName) !in 30..31) return end()
                owner.removeAttribute("mm:amulet-pending")
                addItemOrDrop(player!!, Items.ENCHANTED_BAR_4007, 1)
                addItemOrDrop(player!!, Items.MAMULET_MOULD_4020, 1)
                sendDoubleItemDialogue(player!!, Items.ENCHANTED_BAR_4007, Items.MAMULET_MOULD_4020, "Zooknock hands you back the gold bar and the monkey amulet mould.").also { stage = 99 }
            }

            99 -> end()
        }
    }

    private fun validateAmuletItemsGiven(): String? {
        val missingItems = mutableListOf<Item>()

        if (!getAttribute(player!!, "/save:mm:gold-given", false)) {
            missingItems.add(Item(Items.GOLD_BAR_2357))
        }
        if (!getAttribute(player!!, "/save:mm:mould-given", false)) {
            missingItems.add(Item(Items.MAMULET_MOULD_4020))
        }
        if (!getAttribute(player!!, "/save:mm:dentures-given", false)) {
            missingItems.add(Item(Items.MONKEY_DENTURES_4006))
        }

        return when {
            missingItems.isEmpty() -> null
            missingItems.size == 1 -> "We still need the ${missingItems.first().name}."
            missingItems.size == 2 -> "We still need the ${missingItems.first().name} and ${missingItems.last().name}."
            else -> {
                "We still need the ${Item(Items.GOLD_BAR_2357).name}, ${Item(Items.MAMULET_MOULD_4020).name} and the ${Item(Items.MONKEY_DENTURES_4006).name}."
            }
        }
    }

    private fun validateTalismanItemsGiven(): String? {
        val missingItems = mutableListOf<Item>()

        if (!getAttribute(player!!, "/save:mm:bones-given", false)) {
            missingItems.add(Item(Items.MONKEY_BONES_3179))
        }
        if (!getAttribute(player!!, "/save:mm:talisman-given", false)) {
            missingItems.add(Item(Items.MONKEY_TALISMAN_4023))
        }

        return when {
            missingItems.isEmpty() -> null
            missingItems.size == 1 -> "We still need the ${missingItems.first().name}."
            else -> {
                "We still need the ${
                    Item(Items.MONKEY_BONES_3179).name
                } and the ${Item(Items.MONKEY_TALISMAN_4023).name}."
            }
        }
    }
}
