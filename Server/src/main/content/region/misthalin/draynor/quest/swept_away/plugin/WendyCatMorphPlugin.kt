package content.region.misthalin.draynor.quest.swept_away.plugin

import content.data.Quests

import content.global.skill.summoning.pets.Pets
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * Only the ordinary cat families (kitten, cat, overgrown...) can be made purple.
 */
private fun isRegularCat(petData: Pets): Boolean = petData != Pets.PURPLE_CAT && petData.name.startsWith("CAT")

private val purpleCats = intArrayOf(
    Items.PET_KITTEN_14089,
    Items.PET_CAT_14090,
    Items.LAZY_CAT_14091,
    Items.OVERGROWN_CAT_14092,
    Items.WILY_CAT_14093,
)

/**
 * Handles Wendy transforming a player cat into a purple cat.
 */
class WendyCatMorphPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using cats on Wendy NPC (Purple cats mini-quest).
         */

        onUseAnyWith(IntType.NPC, NPCs.SWEPT_WENDY_8201) { player, item, node ->
            val petData = Pets.forId(item.id)
            if (petData == null) {
                sendMessage(player, "I can't do anything with that.")
                return@onUseAnyWith false
            }

            if (player.familiarManager.hasPet()) {
                sendMessage(player, "You need to pick up your pet first to do that.")
                return@onUseAnyWith false
            }

            val isPurpleCat = item.id in purpleCats

            if (!isQuestComplete(player, Quests.SWEPT_AWAY.questName)) {
                sendMessage(player, "You can't use your cat on Wendy yet.")
                return@onUseAnyWith false
            }

            val npc = node.asNpc()

            npc.resetWalk()
            npc.lock(10)
            npc.faceTemporary(player, 10)

            if (isPurpleCat) {
                openDialogue(player, WendyPurpleCatDialogueExtension())
            } else if (isRegularCat(petData)) {
                openDialogue(player, WendyRegularCatDialogueExtension(item.id))
            } else {
                sendMessage(player, "Wendy only seems interested in cats.")
            }

            return@onUseAnyWith true
        }
    }
}

private class WendyRegularCatDialogueExtension(private val usedItemId: Int) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.SWEPT_WENDY_8201)

        when (stage) {
            0 -> player("Could you make this cat purple for me?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "I can, but I should warn you: I can make cats purple, but I don't know how to change them back. It's a permanent change! Is that okay?").also { stage++ }
            2 -> options("Yes, please make my cat permanently purple.", "No, I think I'll hold off for the time being.").also { stage++ }
            3 -> when (buttonID) {
                1 -> player("Yes, please make my cat permanently purple.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "No, I think I'll hold off for the time being.").also { stage = 6 }
            }
            4 -> {
                val petData = Pets.forId(usedItemId)
                if (petData == null || !inInventory(player!!, usedItemId)) {
                    end()
                    return
                }

                val purpleCatID = when (usedItemId) {
                    petData.babyItemId -> Pets.PURPLE_CAT.babyItemId
                    petData.grownItemId -> Pets.PURPLE_CAT.grownItemId
                    petData.overgrownItemId -> Pets.PURPLE_CAT.overgrownItemId
                    // petData.lazyItemId -> Pets.CAT_6.lazyItemId
                    // petData.wilyItemId -> Pets.CAT_6.wilyItemId
                    else -> -1
                }

                if (purpleCatID == -1) {
                    npcl(Chathead.STRUGGLE, "Hmm, I'm afraid I can't do anything with this one.")
                    stage = 7
                    return
                }

                if (!removeItem(player!!, usedItemId)) {
                    end()
                    return
                }
                val spawnTile = player?.location
                player?.familiarManager?.morphPet(Item(purpleCatID), false, spawnTile)

                val newFamiliar = player?.familiarManager?.familiar
                if (newFamiliar != null) {
                    runTask(player!!, 1) {
                        player?.face(newFamiliar)
                        player?.animate(Animation(Animations.HUMAN_PICKUPFLOOR_827))
                        newFamiliar.graphics(core.game.world.update.flag.context.Graphics(Graphics.WILDERNESS_MAGIC_ATTACK_PROJ_1276), 1)
                        newFamiliar.sendChat("Miaow!", 1)
                    }
                }
                finishDiaryTask(player!!, DiaryType.VARROCK, 1, VarrockAchievementDiary.Companion.MediumTasks.SELECT_KITTEN_COLOR)

                npcl(Chathead.HAPPY, "There you go! Oh, such a beautiful colour.")
                stage = 5
            }
            5 -> player("Thank you.").also { stage = 7 }
            6 -> npcl(Chathead.FRIENDLY, "Okay. If you change your mind, let me know.").also { stage++ }
            7 -> end()
        }
    }
}

private class WendyPurpleCatDialogueExtension : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.SWEPT_WENDY_8201)
        when (stage) {
            0 -> sendDialogue(player!!, "You show your purple cat to Wendy.").also { stage++ }
            1 -> npc("Oh, what a lovely cat you have there. Hello, kitty!").also { stage++ }
            2 -> options("Can you change this cat back to its normal colour?", "Thank you.").also { stage++ }
            3 -> when (buttonID) {
                1 -> player("Can you change this cat back to its normal colour?").also { stage++ }
                2 -> player("Thank you.").also { stage = 6 }
            }
            4 -> npcl(Chathead.STRUGGLE, "Um, did I forget to mention...once the spell is cast, it's cast for good. I can't undo the purple.").also { stage++ }
            5 -> player(Chathead.HALF_CRYING, "Ah, right. Hmm.").also { stage = 6 }
            6 -> end()
        }
    }
}
