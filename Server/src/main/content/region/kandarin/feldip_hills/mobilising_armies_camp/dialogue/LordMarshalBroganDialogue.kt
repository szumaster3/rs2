package content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue

import core.api.addItem
import core.api.getVarp
import core.api.inInventory
import core.api.openInterface
import core.api.removeItem
import core.api.setVarp
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Lord Marshal Brogan dialogue.
 * [Imbuing Source](https://youtu.be/LqEy_MjVR6c?t=87) (27.12.2009)
 */
class LordMarshalBroganDialogue(override var stage: Int = 0) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.HALF_GUILTY, "P-p-permission to speak freely, sir.").also { stage++ }
            1 -> npcl(Chathead.NEUTRAL, "Go ahead.").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.ASKING, "May I ask: how long have you worked here?", 10),
                Topic(Chathead.ASKING, "Please may I exchange my reward credits?", 30),
                Topic(Chathead.ASKING, "Can I change my rank prefix please?", 60),
                Topic(Chathead.NEUTRAL, "Sorry, permission to leave, sir.", 70),
            )

            10 -> npcl(Chathead.NEUTRAL, "It seems you have earned it. I've been here 41 years; A.R.M.S. is my life and all I know.").also { stage++ }
            11 -> playerl(Chathead.ASKING, "Sir, do you mind me asking questions?").also { stage++ }
            12 -> npcl(Chathead.NEUTRAL, "That's fine. I do rather enjoy sharing my knowledge and experience.").also { stage++ }
            13 -> playerl(Chathead.ASKING, "That's most kind, sir. Did you found the organisation?").also { stage++ }
            14 -> npcl(Chathead.NEUTRAL, "That I did. I fought in many battles years ago, when things were a lot less stable than today.").also { stage++ }
            15 -> npcl(Chathead.NEUTRAL, "When the battles ended, I asked my fellow war veterans if they'd fancy using their expertise to explore distant lands.").also { stage++ }
            16 -> npcl(Chathead.NEUTRAL, "The problem was that it was hard to find a leader and few had any money.").also { stage++ }
            17 -> npcl(Chathead.NEUTRAL, "So, A.R.M.S. was the natural solution, where anyone could command and be given enough resources to fund an expedition.").also { stage++ }
            18 -> playerl(Chathead.ASKING, "And it was popular, Lord Marshal?").also { stage++ }
            19 -> npcl(Chathead.NEUTRAL, "Far too popular! So many people were interested that it quickly changed from non-violent expeditions to funded battles but, as veterans of war, nobody minded.").also { stage++ }
            20 -> playerl(Chathead.NEUTRAL, "Very interesting. Thank you sir.").also { stage = END_DIALOGUE }

            30 -> npcl(Chathead.HALF_ASKING, "That you may. What are you looking for in particular?").also { stage++ }

            31 -> showTopics(
                Topic("Reward items.", 32),
                Topic("Spoils of war.", 33),
                Topic("Imbue rings.", 40),
                Topic("Leave.", 70),
            )
            32 -> {
                end()
                openInterface(player!!, 41)
            }
            33 -> {
                end()
                openInterface(player!!, 848)
            }

            40 -> npcl(Chathead.HALF_ASKING, "I can imbue a few rings to give additional combat boosts. Which would you like?").also { stage++ }
            41 -> showTopics(
                Topic("Onyx ring (144,100 reward credits)", 42, true),
                Topic("Archer's ring (205,900 reward credits)", 43, true),
                Topic("Seer's ring (205,900 reward credits)", 44, true),
                Topic("Warrior ring (205,900 reward credits)", 45, true),
                Topic("More", 46, true),
            )

            42 -> playerl(Chathead.NEUTRAL, "Onyx ring, please.").also { stage = 50 }
            43 -> playerl(Chathead.NEUTRAL, "Archer's ring, please.").also { stage = 51 }
            44 -> playerl(Chathead.NEUTRAL, "Seer's ring, please.").also { stage = 52 }
            45 -> playerl(Chathead.NEUTRAL, "Warrior ring, please.").also { stage = 53 }

            46 -> showTopics(
                Topic("Previous", 41, true),
                Topic("Berserker ring (205,900 reward credits)", 47, true),
                Topic("Can you remove the enchantment from my item?", 57),
            )

            47 -> playerl(Chathead.NEUTRAL, "Berserker ring, please.").also { stage = 54 }

            50 -> imbueRing(Items.ONYX_RING_6575,      Items.ONYX_RING_I_15017, 144100)
            51 -> imbueRing(Items.ARCHERS_RING_6733,   Items.ARCHERS_RING_I_15019, 205900)
            52 -> imbueRing(Items.SEERS_RING_6731,     Items.SEERS_RING_I_15018, 205900)
            53 -> imbueRing(Items.WARRIOR_RING_6735,   Items.WARRIOR_RING_I_15020, 205900)
            54 -> imbueRing(Items.BERSERKER_RING_6737, Items.BERSERKER_RING_I_15220, 205900)

            55 -> npc(Chathead.NEUTRAL, "There you go! If you want to remove the effect, come", "back and I'll do it for free.").also { stage = END_DIALOGUE }
            56 -> npcl(Chathead.NEUTRAL, "You don't have enough reward credits.").also { stage = END_DIALOGUE }

            57 -> showTopics(
                Topic("Onyx ring (i)", 90, true),
                Topic("Archer's ring (i)", 91, true),
                Topic("Seer's ring (i)", 92, true),
                Topic("Warrior ring (i)", 93, true),
                Topic("Berserker ring (i)", 94, true),
            )

            60 -> npcl(Chathead.HALF_ASKING, "Of course. What rank prefix would you like?").also { stage++ }
            61 -> {
                end()
                // Open the rank prefix selection interface.
            }

            70 -> playerl(Chathead.NEUTRAL, "Sorry, permission to leave, sir.").also { stage++ }
            71 -> npcl(Chathead.NEUTRAL, "You may.").also { stage = END_DIALOGUE }

            90 -> disenchantRing(Items.ONYX_RING_I_15017,      Items.ONYX_RING_6575)
            91 -> disenchantRing(Items.ARCHERS_RING_I_15019,   Items.ARCHERS_RING_6733)
            92 -> disenchantRing(Items.SEERS_RING_I_15018,     Items.SEERS_RING_6731)
            93 -> disenchantRing(Items.WARRIOR_RING_I_15020,   Items.WARRIOR_RING_6735)
            94 -> disenchantRing(Items.BERSERKER_RING_I_15220, Items.BERSERKER_RING_6737)
        }
    }

    /**
     * Exchanges a ring and reward credits for its imbued variant.
     */
    private fun imbueRing(itemId: Int, imbuedId: Int, cost: Int) {
        val player = player ?: return
        val credits = getVarp(player, REWARD_CREDITS_VARP)

        if (!inInventory(player, itemId)) {
            npcl(Chathead.NEUTRAL, "You don't have the ring I need to imbue.")
            stage = END_DIALOGUE
            return
        }

        if (credits < cost) {
            stage = 56
            handle(0, 0)
            return
        }

        if (!removeItem(player,itemId)) {
            end()
            return
        }

        if (!addItem(player,imbuedId)) {
            addItem(player,itemId)
            end()
            return
        }

        setVarp(player, REWARD_CREDITS_VARP, credits - cost, true)

        stage = 55
        handle(0, 0)
    }

    /**
     * Removes the enchantment from an imbued ring free of charge.
     */
    private fun disenchantRing(imbuedId: Int, itemId: Int) {
        val player = player ?: return

        if (!inInventory(player, imbuedId)) {
            npcl(Chathead.NEUTRAL, "You don't have the ring I need to disenchant.")
            stage = END_DIALOGUE
            return
        }

        if (!removeItem(player, imbuedId)) {
            end()
            return
        }

        if (!addItem(player, itemId)) {
            addItem(player, imbuedId)
            end()
            return
        }

        npcl(Chathead.NEUTRAL, "There you go! I've removed the enchantment from your ring.")
        stage = END_DIALOGUE
    }

    companion object {
        private const val REWARD_CREDITS_VARP = 1448
    }
}