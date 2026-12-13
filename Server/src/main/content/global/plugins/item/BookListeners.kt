package content.global.plugins.item

import content.data.GameAttributes
import content.data.Quests
import content.global.plugins.iface.BookInterface
import content.region.kandarin.baxtorian.BarbarianTraining
import content.region.kandarin.seers_village.quest.elemental_quest_2.plugin.EW2Utils
import content.region.karamja.brimhaven.plugin.BrimhavenPlugin.Companion.success
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InteractionListeners
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.config.BookConfigParser
import core.game.world.update.flag.context.Animation
import core.tools.END_DIALOGUE
import java.util.Locale
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

class BookListeners : InteractionListener {
    companion object {
        private const val ANIMAL_BONES_MODEL_0 = 10569
        private const val ANIMAL_BONES_MODEL_1 = 10570
        private const val ANIMAL_BONES_MODEL_2 = 10571
        private const val ANIMAL_BONES_MODEL_3 = 10572
        private const val BOWL_OF_WATER_MODEL = 2367
        private const val BUCKET_OF_WATER_MODEL = 2504
        private const val BITTERNUTS_MODEL = 15726
        private const val SWEETGRUBS_MODEL = 2436
        private const val SCRAPEY_TREE_BARK_MODEL = 2625
        private const val LIT_TORCH_MODEL = 2671
        private const val WATER_PUMP_MODEL = 15725
        private const val LUMBER_PATCHES_MODEL = 15785
        private const val BRIDGE_SECTION_MODEL = 15727
        private const val TRICORN_HAT_MODEL = 15743
        private const val NAVAL_T_SHIRT_MODEL = 15735
        private const val NAVAL_PANTS_MODEL = 15736
        private const val THE_STUFF = 15741
        private const val BUCKET_MODEL = 2397
        private const val GLASSBLOWING_PIPE_MODEL = 2570
        private const val SEAWEED_MODEL = 2370
        private const val SODA_ASH_MODEL = 2742
        private const val CAT_SPEAK_AMULET_MODEL = 6440
    }

    override fun defineListeners() {
        on(Items.DIARY_3846, IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "ancient_diary")) {
                BookInterface.settings(player, hasPagination = false)
            }
            true
        }

        on(Items.QUEEN_HELP_BOOK_10562, IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "barbarian_assault_guide")) {
                BookInterface.settings(player, hasPagination = false)
            }
            true
        }

        on(Items.JOURNAL_3845, IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "jossik_journal")) {
                BookInterface.settings(player, showPageNumbers = false)
            }
            true
        }

        on(Items.LIFT_MANUAL_7972, IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "lift_manual")) {
                BookInterface.settings(player, showPageNumbers = false)
            }
            true
        }

        on(Items.MANUAL_3847, IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "lighthouse_manual")) {
                BookInterface.settings(player, showPageNumbers = false)
            }
            true
        }

        on(intArrayOf(Items.ARENA_BOOK_6891), IntType.ITEM, "read") { player, _ ->
            if (!BookInterface.openBook(player, "arena_book")) return@on true
            BookInterface.setModelOnPage(player, ANIMAL_BONES_MODEL_0, 7, 700, 300, 0, slot = 22)
            BookInterface.setModelOnPage(player, ANIMAL_BONES_MODEL_1, 8, 600, 300, 0, slot = 2)
            BookInterface.setModelOnPage(player, ANIMAL_BONES_MODEL_2, 8, 600, 300, 0, slot = 9)
            BookInterface.setModelOnPage(player, ANIMAL_BONES_MODEL_3, 8, 800, 600, 0, slot = 18)
            return@on true
        }

        on(intArrayOf(Items.ASTRONOMY_BOOK_600), IntType.ITEM, "read") { player, _ ->
            if (!BookInterface.openBook(player, "astronomy_book")) return@on true
            BookInterface.setModelOnPage(player, 27071, 2, 1020, 0, 0, slot = 13)
            BookInterface.setModelOnPage(player, 27069, 4, 1224, 0, 0, slot = 5)
            return@on true
        }

        on(Items.BARBARIAN_SKILLS_11340, IntType.ITEM, "read") { player, _ ->
            val barbarianAttributes = mapOf(
                BarbarianTraining.FISHING_BASE to GuideType.FISH_BASE,
                BarbarianTraining.FISHING_FULL to GuideType.FISH_FULL,
                BarbarianTraining.FM_BASE to GuideType.FM_BASE,
                BarbarianTraining.FM_FULL to GuideType.FM_FULL,
                BarbarianTraining.PYRESHIP_BASE to GuideType.PS_BASE,
                BarbarianTraining.PYRESHIP_FULL to GuideType.PS_FULL,
                BarbarianTraining.HERBLORE_BASE to GuideType.H_BASE,
                BarbarianTraining.HERBLORE_FULL to GuideType.H_FULL,
                BarbarianTraining.SPEAR_BASE to GuideType.SMITH_N_REQS,
                BarbarianTraining.SPEAR_FULL to GuideType.SMITH_S_FULL,
                BarbarianTraining.HASTA_FULL to GuideType.SMITH_H_FULL,
            )

            val attributes = barbarianAttributes.entries.firstOrNull { getAttribute(player, it.key, false) }
                ?.let { it.key to it.value }

            val guideType = when {
                attributes == null -> GuideType.DEFAULT
                attributes.first == BarbarianTraining.FISHING_FULL && getAttribute(
                    player,
                    BarbarianTraining.FM_FULL,
                    false,
                ) -> GuideType.FISH_FM_FULL

                attributes.first == BarbarianTraining.FM_FULL && getAttribute(
                    player,
                    BarbarianTraining.PYRESHIP_BASE,
                    false,
                ) -> GuideType.PS_FULL

                attributes.first == BarbarianTraining.HERBLORE_FULL && getAttribute(
                    player, BarbarianTraining.FISHING_FULL, false
                ) && getAttribute(
                    player, BarbarianTraining.FM_FULL, false
                ) -> GuideType.FISH_FM_H_FULL

                attributes.first == BarbarianTraining.SPEAR_BASE && getAttribute(
                    player,
                    BarbarianTraining.FISHING_FULL,
                    false,
                ) -> GuideType.SMITH_M_REQS

                attributes.first == BarbarianTraining.SPEAR_FULL && getAttribute(
                    player,
                    BarbarianTraining.HASTA_BASE,
                    false,
                ) -> GuideType.SMITH_H_BASE

                else -> attributes.second
            }

            if (BookInterface.openBook(player, "barbarian_book", guideType.name.lowercase(Locale.ROOT))) {
                BookInterface.settings(player, hasPagination = false)
            }
            return@on true
        }

        on(intArrayOf(Items.BOOK_ON_BAXTORIAN_292), IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, "baxtorian_book") { reader, _ ->
                if (getQuestStage(reader, Quests.WATERFALL_QUEST.questName) == 20) {
                    setQuestStage(reader, Quests.WATERFALL_QUEST.questName, 30)
                }
            }
            return@on true
        }

        on(intArrayOf(Items.BEATEN_BOOK_9717), IntType.ITEM, "read") { player, _ ->
            if (getAttribute(player, EW2Utils.foundBook, 0) == 1) {
                addItemOrDrop(player, Items.SCROLL_9721)
                sendMessage(player, "The book has two parts; an introduction and an instruction section.")
                sendMessage(player, "You flip the book open to the introduction and start reading.")
                player.dialogueInterpreter.sendItemMessage(
                    Items.SCROLL_9721,
                    "You find a slip of paper that has been used for a",
                    "bookmark. You put it in your pack to study later.",
                )
                setAttribute(player, EW2Utils.foundBook, 2)
                setVarbit(player, EW2Utils.EW2_KEY_VARBIT, 3, true)
                runTask(player, 2) {
                    BookInterface.openBook(player, "beaten_book")
                    setQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName, 2)
                }
            } else {
                BookInterface.openBook(player, "beaten_book")
            }
            return@on true
        }

        on(intArrayOf(Items.BREWIN_GUIDE_8989), IntType.ITEM, "read") { player, _ ->
            if (!BookInterface.openBook(player, "brewing_guide")) return@on true
            BookInterface.setModelOnPage(player, BOWL_OF_WATER_MODEL, 2, 600, 100, 0, slot = 3)
            BookInterface.setModelOnPage(player, BUCKET_OF_WATER_MODEL, 2, 500, 200, 1800, slot = 6)
            BookInterface.setModelOnPage(player, BITTERNUTS_MODEL, 3, 200, 300, 1800, slot = 2)
            BookInterface.setModelOnPage(player, SWEETGRUBS_MODEL, 4, 600, 500, 100, slot = 21)
            BookInterface.setModelOnPage(player, SCRAPEY_TREE_BARK_MODEL, 5, 500, 500, 100, slot = 21)
            BookInterface.setModelOnPage(player, LIT_TORCH_MODEL, 8, 500, 200, 0, slot = 27)
            BookInterface.setModelOnPage(player, WATER_PUMP_MODEL, 9, 700, 200, 1700, slot = 13)
            BookInterface.setModelOnPage(player, LUMBER_PATCHES_MODEL, 9, 700, 200, 0, slot = 23)
            BookInterface.setModelOnPage(player, BRIDGE_SECTION_MODEL, 9, 1100, 200, 300, slot = 26)
            BookInterface.setModelOnPage(player, TRICORN_HAT_MODEL, 12, 300, 200, 200, slot = 7)
            BookInterface.setModelOnPage(player, NAVAL_T_SHIRT_MODEL, 12, 600, 400, 100, slot = 21)
            BookInterface.setModelOnPage(player, NAVAL_PANTS_MODEL, 12, 800, 400, 800, slot = 24)
            BookInterface.setModelOnPage(player, THE_STUFF, 13, 500, 300, 200, slot = 20)
            return@on true
        }

        on(intArrayOf(Items.CONSTRUCTION_GUIDE_8463), IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, "construction_guide")
            return@on true
        }

        on(intArrayOf(Items.GLASSBLOWING_BOOK_11656), IntType.ITEM, "read") { player, _ ->
            if (!BookInterface.openBook(player, "glassblowing_guide")) return@on true
            BookInterface.setModelOnPage(player, BUCKET_MODEL, 1, 500, 200, 0, slot = 3)
            BookInterface.setModelOnPage(player, GLASSBLOWING_PIPE_MODEL, 1, 600, 200, 100, slot = 13)
            BookInterface.setModelOnPage(player, SEAWEED_MODEL, 2, 900, 500, 100, slot = 2)
            BookInterface.setModelOnPage(player, SODA_ASH_MODEL, 2, 600, 500, 100, slot = 15)
            return@on true
        }

        on(intArrayOf(Items.BOOK_OF_H_A_M_4829), IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, "ham_book")
            if (player.interfaceManager.close()) {
                openDialogue(
                    player,
                    object : DialogueFile() {
                        override fun handle(componentID: Int, buttonID: Int, ) {
                            when (stage) {
                                0 -> sendDialogue(player, "You read this book for a while, it seems to be some sort of political manifesto about how the king doesn't do enough to safeguard the citizens of the realm from the monsters that still thrive within the borders. It sends out a rallying cry to all people who would want to stop monsters, to join the HAM movement.").also { stage++ }
                                1 -> sendPlayerDialogue(player, "Hmmm, Sithik must really hate monsters then, I wonder if he hates ogres in particular?").also { stage = END_DIALOGUE }
                            }
                        }
                    },
                )
            }
            return@on true
        }

        /*
         * Handles read the sandy diaries.
         */

        /*
         * Found by searching Sandy's desk in Brimhaven during
         * the Body of Clarence miniquest after the Back to my Roots quest.
         * Sources: https://youtu.be/WBtwZhnibJA?si=2VfUMB6R4b1zwCCw&t=458
         * Authentic state.
         */
        on(intArrayOf(Items.UNLOCKED_DIARY_11762), IntType.ITEM, "read") { player, _ ->
            if (BookInterface.openBook(player, "locked_diary")) {
                BookInterface.settings(player, showPageNumbers = false)
            }
            return@on true
        }

        /*
         * Handles unlock the possibility to read the book.
         */

        on(Items.LOCKED_DIARY_11761, IntType.ITEM, "unlock") { player, node ->
            val success = success(player, Skills.THIEVING)
            if (removeItemFromSlot(player, node.asItem())) {
                if (success) {
                    sendMessage(player, "You carefully unlock the diary.")
                    addItemOrDrop(player, Items.UNLOCKED_DIARY_11762, 1)
                } else {
                    sendMessage(player, "You fail to open the diary.")
                    val damage = (getDynLevel(player, Skills.HITPOINTS) * 0.5).toInt()
                    impact(player, damage, ImpactHandler.HitsplatType.NORMAL)
                }
            }
            return@on true
        }

        /*
         * Handles retrieve locked diary.
         */

        on(Scenery.SANDYS_DESK_10805, IntType.SCENERY, "search") { player, _ ->
            val questStage = getQuestStage(player, Quests.THE_HAND_IN_THE_SAND.questName)
            val varbitProgress = getVarbit(player, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527)

            if (questStage == 5 || varbitProgress == 2) {
                when {
                    freeSlots(player) == 0 -> {
                        sendDialogue(player, "I'd better make room in my inventory first!")
                    }

                    inInventory(player, Items.SANDYS_ROTA_6948) -> {
                        sendDialogue(player, "You already have Sandy's original work rota.")
                    }

                    else -> {
                        sendDialogue(
                            player,
                            "You quickly sift through some of the papers on Sandy's desk and find a work rota for Bert."
                        )
                        addItem(player, Items.SANDYS_ROTA_6948)
                    }
                }
                return@on true
            }

            if (!inInventory(player, Items.LOCKED_DIARY_11761) && !inBank(player, Items.LOCKED_DIARY_11761) &&
                !inInventory(player, Items.UNLOCKED_DIARY_11762) && !inBank(player, Items.UNLOCKED_DIARY_11762) && getAttribute(
                    player,
                    GameAttributes.RETURNING_CLARENCE_CHECKPOINT,
                    false
                )
            ) {
                if (freeSlots(player) == 0) {
                    sendDialogue(player, "I'd better make room in my inventory first!")
                    return@on true
                }
                player.animate(Animation(Animations.HUMAN_PICKUPTABLE_832))
                sendMessage(player, "You search through the papers on the table and find a locked diary.")
                addItem(player, Items.LOCKED_DIARY_11761, 1)
            } else {
                sendMessage(player, "You search through the papers on the table and find nothing.")
            }

            return@on true
        }

        on(Scenery.BOOKSHELVES_25046, IntType.SCENERY, "Search") { player, _ ->
            val randomIndex = BookConfigParser.get("melzar_notes").contents.indices.random()
            if (BookInterface.openBook(player, "melzar_notes", spreadIndex = randomIndex)) {
                BookInterface.settings(player, hasPagination = false)
            }
            return@on true
        }

        /*
         * The necromancy book is used during the Zogre Flesh Eaters quest.
         * It is found in the room of Sithik Ints, in the cupboards. Using
         * the Torn page on the book reveals that it comes from this book.
         */
        on(intArrayOf(Items.NECROMANCY_BOOK_4837), IntType.ITEM, "read") { player, _ ->
            if (getAttribute(player, "zfe:missed-page", false)) {
                BookInterface.openBook(player, "necromancy_book")
            } else {
                sendItemDialogue(
                    player,
                    Items.NECROMANCY_BOOK_4837,
                    "This book uses very strange language and some incomprehensible symbols. It has a very dark feeling to it. As you're looking through the book, you notice that one of the pages has been torn and half of it is missing.",
                )
            }
            return@on true
        }

        on(Scenery.SHRINE_41979, IntType.SCENERY, "read-book") { player, _ ->
            BookInterface.openBook(player, "phoenix_book")
            return@on true
        }

        on(Items.BOOK_OF_PORTRAITURE_4817, IntType.ITEM, "read") { player, _ ->
            sendItemDialogue(
                player,
                Items.BOOK_OF_PORTRAITURE_4817,
                "All interested artisans should really consider taking up the hobby of portraiture. To do so, one uses a piece of papyrus on the intended subject to initiate a likeness drawing activity.",
            )
            return@on true
        }

        on(intArrayOf(Items.BOOK_6767), IntType.ITEM, "read") { player, _ ->
            if (!BookInterface.openBook(player, "ratpit_manual")) return@on true
            BookInterface.setModelOnPage(player, CAT_SPEAK_AMULET_MODEL, 2, 200, 200, 0, slot = 11)
            return@on true
        }

        on(intArrayOf(Items.BOOK_757), IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, "shieldof_arrav_book") { reader, pageNum ->
                if (BookInterface.isLastPage(pageNum, BookConfigParser.get("shieldof_arrav_book").contents.size)) {
                    if (getQuestStage(reader, Quests.SHIELD_OF_ARRAV.questName) == 10) {
                        setQuestStage(reader, Quests.SHIELD_OF_ARRAV.questName, 20)
                    }
                }
            }
            return@on true
        }

        on(intArrayOf(Items.SLASHED_BOOK_9715, Items.BATTERED_BOOK_2886), IntType.ITEM, "read") { player, _ ->
            sendMessage(player, "The book has two parts: an introduction and an instruction section.")
            sendMessage(player, "You flip the book open to the introduction and start reading.")
            BookInterface.openBook(player, "slashed_book")
            return@on true
        }

        on(intArrayOf(Items.TZHAAR_TOURIST_GUIDE_13244), IntType.ITEM, "read") { player, _ ->
            openDialogue(player, TouristGuideDialogue())
            return@on true
        }

        on(intArrayOf(Items.VARMENS_NOTES_4616), IntType.ITEM, "read") { player, _ ->
            setAttribute(player, "/save:the-golem:varmen-notes-read", true)
            BookInterface.openBook(player, "varmens_notes")
            return@on true
        }

        on(intArrayOf(Items.DIARY_2408), IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, "witches_diary_book") { reader, pageNum ->
                if (BookInterface.isLastPage(pageNum, BookConfigParser.get("witches_diary_book").contents.size)) {
                    setAttribute(reader, "/save:readWitchsBook", true)
                }
            }
            return@on true
        }

        val registered = mutableSetOf<Int>()
        for ((book, data) in BookConfigParser.all()) {
            val itemId = data.itemId ?: continue
            if (data.stages.isNotEmpty()) continue
            require(itemId !in registered) { "Duplicate book interaction: $itemId read" }
            if (InteractionListeners.get(itemId, IntType.ITEM.ordinal, "read") != null) continue
            registered.add(itemId)
            on(itemId, IntType.ITEM, "read") { player, _ ->
                BookInterface.openBook(player, book)
                true
            }
        }
    }

    private enum class GuideType {
        FISH_BASE,
        FISH_FULL,
        BARE_H_BASE,
        BARE_H_FULL,
        FM_BASE,
        FM_FULL,
        PS_BASE,
        PS_FULL,
        H_BASE,
        H_FULL,
        FISH_FM_FULL,
        FISH_FM_H_FULL,
        SMITH_N_REQS,
        SMITH_M_REQS,
        SMITH_S_FULL,
        SMITH_H_BASE,
        SMITH_H_FULL,
        DEFAULT
    }

    private inner class TouristGuideDialogue : DialogueFile() {

        init { stage = 0 }

        override fun handle(componentID: Int, buttonID: Int) {
            when(stage) {
                0 -> {
                    sendDialogueLines(player!!, "You open a book and see that there is note stuck to the inside of", "the cover.")
                    stage = 1
                }
                1 -> {
                    setTitle(player!!, 2)
                    options("Read the book.", "Read the note.")
                    stage = 2
                }
                2 -> {
                    when(buttonID) {
                        1 -> end().also { BookInterface.openBook(player!!, "tz_haar_tourist_guide_book") }
                        2 -> end().also { openInterface(player!!, Components.DILLO_TZHAAR_NUMBER_SCROLL_739) }
                    }
                }
            }
        }
    }
}
