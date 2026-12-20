package content.region.tirannwn.isafdar.lletya.quest.roving_elves.dialogue

import content.data.Quests

import content.region.tirannwn.isafdar.lletya.quest.roving_elves.RovingElves
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs
import core.tools.END_DIALOGUE

/**
 * Represents the Eluned dialogue.
 * @author Splinter
 */
class ElunedDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        if (getQuestStage(player, Quests.ROVING_ELVES.questName) == 10) {
            player(Chathead.HALF_GUILTY, "Hey there... Islwyn said you may be able to help me.", "He told me you know how to consecrate ground for an", "elven burial. I need to reconsecrate Glarial's resting", "place.")
            stage = 0
        } else {
            player(Chathead.HALF_GUILTY, "Good day.")
            stage = 1000
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HALF_GUILTY, "That I do... It is elvish tradition to plant a specially", "enchanted crystal seed at the graves of our ancestors.", "The seed will create guardians to protect the area.").also  { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Unfortunately the crystal seed must be tuned to the", "person it's protecting... a new seed won't do. But you", "should be able to recover the seed from her old tomb.").also  { stage++ }
            2 -> npc(Chathead.HALF_GUILTY, "The tomb's guardian will be protecting the seed, you'll", "need to defeat him to get it. Once you have it, return", "here and I will re-enchant it.").also  { stage++ }
            3 -> player(Chathead.HALF_GUILTY, "OK... I'll be back as soon as I have it.").also  { stage++ }
            4 -> {
                setQuestStage(player, Quests.ROVING_ELVES.questName, 15)
                end()
            }
            5 -> sendItemDialogue(player, RovingElves.CONSECRATION_SEED, "You hand the crystal seed to Eluned.").also  { stage++ }
            6 -> player(Chathead.HALF_GUILTY, "How odd. I can see her lips moving... But there's no", "sound.").also { stage++ }
            7 -> {
                if (removeItem(player, RovingElves.CONSECRATION_SEED)) {
                    addItem(player, RovingElves.CONSECRATION_SEED_CHARGED)
                } else {
                    end()
                    return true
                }
                sendItemDialogue(player, RovingElves.CONSECRATION_SEED_CHARGED, "Eluned hands you an enchanted crystal seed.").also { stage++ }
            }
            8  -> npc(Chathead.HALF_GUILTY, "Plant this seed in Glarial's new tomb, close to her", "remains and she will rest in peace.").also { stage++ }
            9  -> player(Chathead.HALF_GUILTY, "OK.").also { stage = END_DIALOGUE }
            10 -> player(Chathead.HALF_GUILTY, "Yes, it's done.").also { stage++ }
            11 -> npc(Chathead.HALF_GUILTY, "Well done... You should go see Islwyn, but I'd guess he", "already knows.").also { stage = END_DIALOGUE }

            1000 -> {
                if (getQuestStage(player, Quests.ROVING_ELVES.questName) == 15 && !inInventory(player, RovingElves.CONSECRATION_SEED_CHARGED, 1)) {
                    npc(Chathead.HALF_GUILTY, "Hello, any luck finding the consecration seed?")
                    stage = 1002
                } else if (getQuestStage(player, Quests.ROVING_ELVES.questName) == 15 && inInventory(player, RovingElves.CONSECRATION_SEED_CHARGED, 1)) {
                    npc(Chathead.HALF_GUILTY, "You still have the charged seed with you, I can feel it.", "Hurry adventurer, go plant the seed and free", "my grandmother's spirit.").also { stage = END_DIALOGUE }
                } else if (getQuestStage(player, Quests.ROVING_ELVES.questName) == 15 && inInventory(player, RovingElves.CONSECRATION_SEED, 1)) {
                    npc(Chathead.HALF_GUILTY, "Hello, any luck finding the consecration seed?")
                    stage = 1002
                } else if (getQuestStage(player, Quests.ROVING_ELVES.questName) == 20) {
                    npc(Chathead.HALF_GUILTY, "Hey... how's it going? Have you managed to", "reconsecrate Glarial's resting place?")
                    stage = 10
                } else {
                    npc(Chathead.HALF_GUILTY, "Hello there, it's a lovely day for a walk in the woods.", "So what can I help you with?")
                    stage = 1001
                }
            }

            1001 -> stage = if (getQuestStage(player, Quests.ROVING_ELVES.questName) >= 100 && inInventory(player, Items.TINY_ELF_CRYSTAL_6103, 1)) {
                player(Chathead.HALF_GUILTY, "I am looking to recharge teleportation crystals.")
                1200
            } else {
                player(Chathead.HALF_GUILTY, "I'm just looking around.")
                END_DIALOGUE
            }

            1002 ->
                stage =
                    if (inInventory(player, RovingElves.CONSECRATION_SEED, 1)) {
                        player(Chathead.HALF_GUILTY, "Yes, I have it here.")
                        5
                    } else {
                        player(Chathead.HALF_GUILTY, "I forgot what you told me to do.")
                        1003
                    }

            1003 -> npc(Chathead.HALF_GUILTY, "Re-enter Glarial's tomb and defeat the tomb's guardian.", "Take the consecration seed it is guarding and", "bring it back to me.").also { stage = END_DIALOGUE }
            1200 -> {
                val timesRecharged = player.getAttribute("rovingelves:crystal-teleport-recharges", 0)
                val price = crystalTeleportPrice(timesRecharged)
                npc(Chathead.HALF_GUILTY, "Very well. I'll recharge your teleportation", String.format("crystal for %d gold. What do you say?", price))
                stage = 1202
            }

            1202 -> options("Recharge a crystal", "Nevermind").also { stage++ }
            1203 ->
                when (buttonId) {
                    1 -> {
                        stage = 1204
                        val timesRecharged = player.getAttribute("rovingelves:crystal-teleport-recharges", 0)
                        var price = crystalTeleportPrice(timesRecharged)
                        if (!player.inventory.contains(995, price)) {
                            player(Chathead.HALF_GUILTY, "Actually, I don't have enough coins.")
                        } else {
                            sendDialogue(
                                player,
                                String.format("Eluned recharges your elven teleportation crystal for %d gold.", price),
                            )
                            if (removeItem(player, Items.TINY_ELF_CRYSTAL_6103) &&
                                removeItem(player, Item(Items.COINS_995, price))
                            ) {
                                player.inventory.add(Item(Items.TELEPORT_CRYSTAL_4_6099, 1))
                                player.incrementAttribute("/save:rovingelves:crystal-teleport-recharges", 1)
                            }
                        }
                    }
                    2 -> player(Chathead.HALF_GUILTY, "Nevermind, I really must be going.").also { stage = END_DIALOGUE }
                }

            1204 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ELUNED_1679, NPCs.ELUNED_404, 2376)

    private fun crystalTeleportPrice(timesRecharged: Int): Int = (750 - 150 * timesRecharged).coerceAtLeast(150)
}
