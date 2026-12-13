package content.global.plugins.item

import content.global.plugins.iface.ScrollInterface
import content.global.plugins.iface.ScrollLine
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items

class ScrollPlugin : InteractionListener {

    companion object {
        val KNIGHT_NOTES_CONTENT = arrayOf(
            ScrollLine("My friend, you were right to send me to investigate the", 3),
            ScrollLine("dwarf's drunken claims, for I have discovered a treasure", 4),
            ScrollLine("beyond our wildest dreams. The aviantese are alive, and I", 5),
            ScrollLine("suspect they still guard the godsword! Beneath the remnants", 6),
            ScrollLine("of the temple a great battle is being fought between followers", 7),
            ScrollLine("of Bandos, Armadyl, Saradomin and Zamorak. My command was", 8),
            ScrollLine("slaughtered and I am grieviously wounded. YOU MUST PREVENT", 9),
            ScrollLine("THE GODSWORD FROM FALLING INTO THE WRONG HANDS! I do not", 10),
            ScrollLine("know how I am going to get this message to you, why is that", 11),
            ScrollLine("talking skull never around when he's needed? Your comrade,", 12),
            ScrollLine("Sir Gerry.", 13),
        )

        val SCRUMBLED_PAPER_CONTENT = arrayOf(
            ScrollLine("*** Delicious Ugthanki kebab ***", 3),
            ScrollLine("", 4),
            ScrollLine("Ingredients:", 5),
            ScrollLine("Cooked Ugtkanki meat, Flour, Water, Onion, Tomato.", 6),
            ScrollLine("The Ugthanki meat should be nicely grilled.", 7),
            ScrollLine("Next take the flour and water and make some Pitta bread.", 8),
            ScrollLine("You'll need a range to do this.", 9),
            ScrollLine("Take an onion and chop it into a bowl.", 10),
            ScrollLine("Take a tomato and chop it into the onion mixture.", 11),
            ScrollLine("Chop the meat into the Onion and Tomato mixture.", 12),
            ScrollLine("Finally fill the pitta bread with the Ugthanki,", 13),
            ScrollLine("Onion and Tomato mixture to make your delicious Ugthanki", 14),
            ScrollLine("Kebab.", 15),
        )

        val TATTERED_SCROLL_CONTENT = arrayOf(
            ScrollLine("Bervirius, son of King Danthalas, was killed in battle. His", 3),
            ScrollLine("devout Mother Rashiliyia was so heartbroken that she swore", 4),
            ScrollLine("fealty to Zamorak if he would return her son to her. Bervirius", 5),
            ScrollLine("returned as an undead creature and terrorized the King and", 6),
            ScrollLine("Queen. Many guards died fighting the Undead Bervirius.", 7),
            ScrollLine("Eventually the undead Bervirius was set on fire and soon only", 8),
            ScrollLine("the bones remained.His remains were taken far to the South,", 9),
            ScrollLine("and then towards the setting sun to a tomb that is surrounded", 10),
            ScrollLine("by and level with the sea. The only remedy for containing the", 11),
            ScrollLine("spirits of witches and undead.", 12),
        )

        val THINGS_TO_DO_CONTENT = arrayOf(
            ScrollLine("Things to do:", 3),
            ScrollLine("", 4),
            ScrollLine("Take out the rubbish", 5),
            ScrollLine("Buy a new record for the gramophone", 6),
            ScrollLine("Check shrunken ogleroot supply", 7),
            ScrollLine("Feed ogleroots to my darlings", 8),
            ScrollLine("Wash the bedsheets", 9),
            ScrollLine("Hang out the washing", 10),
            ScrollLine("Practice the piano", 11),
            ScrollLine("Terrorise the little brat with the ball again", 12),
            ScrollLine("Trim hedges in the garden", 13),
            ScrollLine("Floss warts", 14),
            ScrollLine("", 15),
            ScrollLine("Plot revenge on Fritz's murder", 16),
        )
    }

    override fun defineListeners() {

        on(Items.SCROLL_7968, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "I, King Vargas, proclaim that the bearer of this<br>scroll is the Regent of Miscellania.", Components.MESSAGESCROLL_HANDWRITING_222, 3)
            return@on true
        }

        on(Items.CRUMPLED_SCROLL_608, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "Rashiliyia's rage went unchecked. She killed<br><br>" + "without mercy for revenge of her son's life. Like<br><br>" + "a spectre through the night she entered houses<br><br>" + "and one by one quietly strangled life from the<br><br>" + "occupants. It is said that only a handful survived,<br><br>" + "protected by the necklace wards to keep the Witch<br><br>" + "Queen at bay.", Components.MESSAGESCROLL_HANDWRITING_222, 2)
            return@on true
        }

        on(Items.DUSTY_SCROLL_7629, IntType.ITEM, "read") { player, _ ->
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "", "You take the scroll and gingerly unravel it. It seems", "very old and the language is not easy to make out.", "You begin to see that it looks like a letter of some kind.").also { stage++ }
                        1 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "My dearest Lantania,", "I know not what these dark hours bring. I will come for", "thee as soon as I am able, I care no longer for the", "possessions which tie me to this wasted land and the").also { stage++ }
                        2 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "living which I earned from it.", "Prepare for leaving soon, I shall be there with haste,", "and with Saradomin's blessings we shall make our way out of Hallowvale westwards over the Salve towards").also { stage++ }
                        3 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "Misthalin and hopefully into the arms of our brethren.", "I also offer up a prayer to Saradomin that he may help", "Queen Efaritay in her hour of need and somehow fight", "these beasts back to the dead place from where they").also { stage++ }
                        4 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "came.", "I cry at the plight of poor Ascertes and offer up a", "prayer for their children in this darkest of hours.", "So make ready your plans and so soon as you see me,").also { stage++ }
                        5 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "so we shall set for Misthalin, bring only what you need.", "We shall need all good fortune and speed in this, our", "last chance at a life together.", "Yours, most faithfully,").also { stage++ }
                        6 -> player.dialogueInterpreter.sendItemMessage(Items.DUSTY_SCROLL_7629, "Sialathin").also { stage = END_DIALOGUE }
                    }
                }
            })
            return@on true
        }

        on(Items.FLIER_956, IntType.ITEM, "read") { player, _ ->
            sendDialogue(player, "Buy from Bob's Brilliant Axes - if you see our prices bettered, let us know and we will best them. Offer subject to availability and at Bob's discretion. Does not affect your legal rights under Lumbridge laws.")
            return@on true
        }

        on(Items.IORWERTHS_MESSAGE_3207, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.KINGS_LETTER_V2_463)
            sendString(player, "Your Majesty King Lathas<br>Your man did well. The path is now open for the dark lord to enter this realm. You will yet live to see Camelot crushed under foot.", Components.KINGS_LETTER_V2_463, 1)
            sendString(player, "Warmaster Iorwerth", Components.KINGS_LETTER_V2_463, 2)
            return@on true
        }

        on(Items.KINGS_MESSAGE_3206, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.KINGS_LETTER_V2_463)
            sendString(player, "Squire ${player.username}<br>You are needed to serve the Kingdom of Kandarin. At last our magi have reopened the well of voyage. We must discuss your next commission.", Components.KINGS_LETTER_V2_463, 1)
            sendString(player, "<col=8A0808>His Majesty King Lathas</col>", Components.KINGS_LETTER_V2_463, 2)
            return@on true
        }

        on(Items.KNIGHTS_NOTES_11734, IntType.ITEM, "read") { player, node ->
            setTitle(player, 2)
            sendOptions(player, "The scroll is sealed. Do you still want to open it?", "Yes", "No")
            addDialogueAction(player) { player, button ->
                val notes = node.asItem()
                if (button == 2 && isInInventorySlot(player, notes)) {
                    replaceSlot(player, notes.slot, Item(Items.KNIGHTS_NOTES_11735))
                    sendMessage(player, "You break the wax seal and open the scroll.")
                    ScrollInterface.scrollSetup(player, Components.MESSAGESCROLL_220, KNIGHT_NOTES_CONTENT)
                }
                return@addDialogueAction
            }
            return@on true
        }

        on(Items.KNIGHTS_NOTES_11735, IntType.ITEM, "read") { player, _ ->
            ScrollInterface.scrollSetup(player, Components.MESSAGESCROLL_220, KNIGHT_NOTES_CONTENT)
            return@on true
        }

        on(Items.SCRUMPLED_PAPER_1847, IntType.ITEM, "read") { player, _ ->
            ScrollInterface.scrollSetup(player, Components.MESSAGESCROLL_220, SCRUMBLED_PAPER_CONTENT)
            return@on true
        }

        on(Items.TATTERED_SCROLL_607, IntType.ITEM, "read") { player, _ ->
            ScrollInterface.scrollSetup(player, Components.MESSAGESCROLL_220, TATTERED_SCROLL_CONTENT)
            return@on true
        }

        on(Items.TO_DO_LIST_11203, IntType.ITEM, "read") { player, _ ->
            ScrollInterface.scrollSetup(player, Components.MESSAGESCROLL_220, THINGS_TO_DO_CONTENT)
            return@on true
        }

        on(Items.NOTE_4598, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "The piece of paper has the word 'Fibonacci'<br>scrawled on it.", Components.MESSAGESCROLL_HANDWRITING_222, 2)
            return@on true
        }

        on(Items.SCRAWLED_NOTE_717, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "Day 1...<br><br>" + "I have prepared the incantations, and will invoke<br>" + "the spirits of my ancestors to pay them homage.<br>" + "octagram of binding.<br><br>" + "Day 2...<br><br>" + "What have I done?<br>" + "My spirit is overthrown by feelings of fear and evil.<br>" + "I feel helpless, and weak... from my teachings, I know -", Components.MESSAGESCROLL_HANDWRITING_222, 2,)
            return@on true
        }

        on(Items.SCRUMPLED_NOTE_719, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "Day 4 ...<br><br>" + "These days come so fleetingly,<br>" + "I have no idea how long I have been here now...<br><br>" + "Day 5...<br><br>" + "A wizened charm will release me,<br>" + "but never magic that would harm ...", Components.MESSAGESCROLL_HANDWRITING_222, 2,)
            return@on true
        }

        on(Items.NOTE_4597, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "These numbers contained within,<br>" + "A sequence age old begin,<br>" + "Have a look,<br>" + "Where do they fit in?<br>" + "1,1,2,3,5....", Components.MESSAGESCROLL_HANDWRITING_222, 2,)
            return@on true
        }
    }
}