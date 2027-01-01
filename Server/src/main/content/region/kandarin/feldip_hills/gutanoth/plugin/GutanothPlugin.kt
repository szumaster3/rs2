package content.region.kandarin.feldip_hills.gutanoth.plugin

import content.global.skill.gather.SkillUtils
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.npc.BrentleVahnNPC
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.npc.SlashBashNPC
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery as WorldScenery
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.BLUE
import core.tools.RandomFunction
import shared.consts.*

/**
 * Handles Gutanoth cave interactions.
 */
class GutanothPlugin : InteractionListener {

    companion object {
        private val OGRE_DOORS = intArrayOf(Scenery.OGRE_STONE_DOOR_6871, Scenery.OGRE_STONE_DOOR_6872)
        private val COFFIN = intArrayOf(Scenery.OGRE_COFFIN_6848, Scenery.OGRE_COFFIN_6850)
        private const val STAIRS_TO_JIGGIG = Scenery.STAIRS_6842
        private const val STAIRS_TO_CRYPT = Scenery.STAIRS_6841
        private const val BROKEN_LECTURN = Scenery.BROKEN_LECTURN_6846
        private const val SPAWNED_ZOMBIE = NPCs.ZOMBIE_1826
        private const val SKELETON = Scenery.SKELETON_6893
        private const val QUEST_COFFIN = Scenery.OGRE_COFFIN_6844
        private const val QUEST_COFFIN_2 = Scenery.OGRE_COFFIN_6845
        private const val BLACK_PRISM = Items.BLACK_PRISM_4808
        private const val TORN_PAGE = Items.TORN_PAGE_4809
        private const val DRAGON_TANKARD = Items.DRAGON_INN_TANKARD_4811
        private const val BACKPACK = Items.RUINED_BACKPACK_4810
        private const val STAND = Scenery.STAND_6897
    }

    override fun defineListeners() {

        /*
         * Handles climbing down into the crypt using stairs.
         */

        on(STAIRS_TO_CRYPT, IntType.SCENERY, "climb-down") { player, node ->
            submitWorldPulse(
                object : Pulse() {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            0 -> openInterface(player, Components.EADGAR_FADE_TO_BLACK_115)
                            3 -> {
                                openInterface(player, Components.FADE_FROM_BLACK_170)
                                sendMessage(player, "You climb down the steps.")
                                playAudio(player, Sounds.DOWN_STONE_STAIRS_1952, 1)
                                teleport(
                                    player,
                                    if (node.location == Location(2443, 9417, 2)) {
                                        Location(2442, 9418, 0)
                                    } else {
                                        Location(2477, 9437, 2)
                                    },
                                )
                                return true
                            }
                        }
                        return false
                    }
                },
            )
            return@on true
        }

        /*
         * Handles climbing up the stairs to exit the crypt.
         */

        on(STAIRS_TO_JIGGIG, IntType.SCENERY, "climb-up") { player, node ->
            teleport(
                player,
                if (node.location == Location(2443, 9417, 0)) {
                    Location(2446, 9417, 2)
                } else {
                    Location(2485, 3045, 0)
                },
                TeleportManager.TeleportType.INSTANT
            )
            sendMessage(player, "You climb up the steps.")
            return@on true
        }

        /*
         * Handles searching the broken lectern.
         */

        on(BROKEN_LECTURN, IntType.SCENERY, "search") { player, _ ->
            if (player.inCombat()) {
                sendMessage(player, "You're in mortal danger, you don't have time to search!")
                return@on true
            }

            animate(player, Animation(Animations.HUMAN_PICKUPFLOOR_827))
            sendMessage(player, "You search the broken down lecturn.")
            if (inInventory(player, TORN_PAGE) || getAttribute(player, ZogreUtils.TORN_PAGE_ACQUIRED, false)) {
                sendMessage(player, "You find nothing here this time.")
            } else {
                setAttribute(player, ZogreUtils.TORN_PAGE_ACQUIRED, true)
                sendItemDialogue(
                    player,
                    TORN_PAGE,
                    "You find a half torn page...it has spidery writing all over it."
                )
                addItemOrDrop(player, TORN_PAGE)
            }
            return@on true
        }

        /*
         * Handles searching skeletons inside the crypt.
         */

        on(SKELETON, IntType.SCENERY, "search") { player, _ ->
            if (getAttribute(player, ZogreUtils.ZOMBIE_NPC_ACTIVE, false)) {
                sendMessage(player, "You find nothing on the corpse.")
            } else if (player.inCombat()) {
                sendMessage(player, "You're in mortal danger, you don't have time to search!")
            } else {
                sendMessage(player, "Something screams into life right in front of you.")
                BrentleVahnNPC.spawnHumanZombie(player)
            }
            return@on true
        }

        /*
         * Handles talking to the spawned zombie.
         */

        on(SPAWNED_ZOMBIE, IntType.NPC, "talk-to") { _, node ->
            val npc = node.asNpc()
            sendChat(npc, "Raaarrrggghhh")
            return@on true
        }

        /*
         * Handles picking locks on ogre coffins.
         */

        on(COFFIN, IntType.SCENERY, "pick-lock") { player, node ->
            val scenery = node.asScenery()
            val coffin = OgreCoffin.forId(scenery.id) ?: return@on false
            if (!canAccessCoffin(player)) return@on true
            if (!canPickCoffin(player)) return@on true

            if (!getAttribute(player, "/save:zogre:coffin-warning", false)) {
                openDialogue(player, object : DialogueFile() {
                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {
                            0 -> dialogue("You see a sign nearby which catches your attention.").also { stage++ }
                            1 -> dialogue("<col=000080>~ All yous creatures leaves dem dead-uns boxes alone...else yous", "gonna get bashed and shoved down da under-earth wiv da zogries,", "yous gonna get da sickies by da zogries and end up a <col=800000>dead-un<col=000080>! ~").also { stage++ }
                            2 -> options("Yes, I'll continue picking the lock.", "No, I've had second thoughts.", title = "Are you sure you want to pick the lock?").also { stage++ }
                            3 -> {
                                end()
                                if (buttonID == 1 && scenery.isActive && canPickCoffin(player)) {
                                    setAttribute(player, "/save:zogre:coffin-warning", true)
                                    pickCoffin(player, scenery, coffin)
                                }
                            }
                        }
                    }
                })
            } else {
                pickCoffin(player, scenery, coffin)
            }
            return@on true
        }

        on(COFFIN, IntType.SCENERY, "open") { player, node ->
            val scenery = node.asScenery()
            val coffin = OgreCoffin.forId(scenery.id) ?: return@on false
            if (!canAccessCoffin(player)) return@on true
            if (!inInventory(player, Items.OGRE_COFFIN_KEY_4850)) {
                sendDialogue(player, "The lid to the coffin feels very solid, it won't budge. However, you can see a very crude lock mechanism, maybe a key will open it?")
                return@on true
            }
            lock(player, 3)
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            sendMessage(player, "You unlock the coffin with your zogre coffin key...")
            queueScript(player, 2, QueueStrength.NORMAL) {
                if (scenery.isActive && removeItem(player, Items.OGRE_COFFIN_KEY_4850)) {
                    sendMessage(player, "The key crumbles in the lock!")
                    lootCoffin(player, scenery, coffin)
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        /*
         * Handles searching the quest coffin.
         */

        on(QUEST_COFFIN, IntType.SCENERY, "search") { player, _ ->
            openDialogue(
                player,
                object : DialogueFile() {
                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {
                            0 -> sendDialogueLines(
                                player,
                                "You search the coffin and find a small geometrically shaped hole in",
                                "the side. It looks as if this hole was made with a considerable amount",
                                "of force, maybe the thing which made the hole is still inside?"
                            ).also { stage++ }

                            1 -> sendDialogueLines(
                                player,
                                "The lock looks quite crude, with some skill and a slender blade, you",
                                "may be able to force it."
                            ).also { stage++ }

                            2 -> {
                                end()
                            }
                        }
                    }
                },
            )
            return@on true
        }

        /*
         * Handles using knife on the quest coffin to unlock and open it.
         */

        onUseWith(IntType.SCENERY, Items.KNIFE_946, QUEST_COFFIN) { player, _, _ ->
            openDialogue(
                player,
                object : DialogueFile() {
                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {
                            0 -> sendItemDialogue(
                                player,
                                Items.KNIFE_5605,
                                "With some skill you manage to slide the blade along the lock edge and click into place the teeth of the primitive mechanism."
                            ).also { stage++ }

                            1 -> sendDialogue(
                                player,
                                "The lid looks heavy, but now that you've unlocked it, you may be able to lift it. You prepare yourself."
                            ).also { stage++ }

                            2 -> {
                                player("Urrrgggg.")
                                sendChat(player, "Urrrgggg.")
                                stage++
                            }

                            3 -> {
                                player("Aarrrgghhh!")
                                sendChat(player, "Aarrrgghhh!")
                                stage++
                            }

                            4 -> {
                                player("Raarrrggggg! Yes!")
                                sendChat(player, "Raarrrggggg! Yes!")
                                stage++
                            }

                            5 -> {
                                end()
                                sendDialogue(player, "You eventually manage to lift the lid.")
                                setAttribute(player, ZogreUtils.BLACK_PRISM_ACQUIRED, 0)
                                setVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488, 3, true)
                            }
                        }
                    }
                },
            )
            return@onUseWith true
        }

        /*
         * Handles finding the Black Prism inside the quest coffin.
         */

        on(QUEST_COFFIN_2, IntType.SCENERY, "search") { player, _ ->
            if (inInventory(player, BLACK_PRISM) || getAttribute(player, ZogreUtils.BLACK_PRISM_ACQUIRED, 0) > 3) {
                sendMessage(player, "You find nothing inside this time.")
            } else {
                sendItemDialogue(player, BLACK_PRISM, "You find a creepy looking black prism inside.")
                player.incrementAttribute(ZogreUtils.BLACK_PRISM_ACQUIRED)
                if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) < 3) {
                    setVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 3, true)
                }
                addItemOrDrop(player, BLACK_PRISM)
            }
            return@on true
        }

        /*
         * Handles opening the backpack found during the quest.
         * Contains the Dragon Tankard, Knife, and Rotten Food.
         */

        on(BACKPACK, IntType.ITEM, "open") { player, _ ->
            if (freeSlots(player) < 3) {
                sendMessage(player, "You don't have enough room in your inventory for the contents of this bag.")
                return@on false
            }
            openDialogue(
                player,
                object : DialogueFile() {
                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {
                            0 -> {
                                sendItemDialogue(
                                    player,
                                    BACKPACK,
                                    "Just before you open the backpack, you notice a small leather patch with the monkier: 'B.Uahn', on it."
                                ).also { stage++ }
                            }

                            1 -> {
                                if (!removeItem(player, BACKPACK)) {
                                    end()
                                    return
                                }
                                addItemOrDrop(player, DRAGON_TANKARD)
                                addItemOrDrop(player, Items.KNIFE_946)
                                addItemOrDrop(player, Items.ROTTEN_FOOD_2959)
                                setAttribute(player, ZogreUtils.DRAGON_TANKARD_ACQUIRED, true)
                                sendItemDialogue(
                                    player,
                                    DRAGON_TANKARD,
                                    "You find an interesting looking tankard."
                                ).also { stage++ }
                            }

                            2 -> {
                                end()
                                sendMessage(player, "You find a knife and some rotten food.")
                                sendMessage(player, "You find an interesting looking tankard.")
                                sendDoubleItemDialogue(
                                    player,
                                    Items.KNIFE_5605,
                                    Items.ROTTEN_FOOD_2959,
                                    "You find a knife and some rotten food, the backpack is ripped to shreds."
                                )
                            }
                        }
                    }
                },
            )
            return@on true
        }

        /*
         * Handles examining quest items.
         */

        on(BLACK_PRISM, IntType.ITEM, "look-at") { player, _ ->
            sendDialogue(
                player,
                "It looks like a smokey black gem of some sort...very creepy. Some magical force must have prevented it from being shattered when it hit the coffin."
            )
            return@on true
        }
        on(DRAGON_TANKARD, IntType.ITEM, "look-at") { player, _ ->
            sendDialogue(
                player,
                "A stout ceramic tankard with a Dragon Emblem on the side, the words, $BLUE'Ye Olde Dragon Inn' are inscribed in the bottom.'</col>."
            )
            return@on true
        }
        on(TORN_PAGE, IntType.ITEM, "read") { player, _ ->
            sendDialogue(
                player,
                "You don't manage to understand all of it as there is only a half page here. But it seems the spell was used to place a curse on an area and for all time raise the dead."
            )
            runTask(player, 3) {
                sendDialogue(player, "If you look very carefully, you see what looks like a guild emblem.")
            }
            return@on true
        }

        /*
         * Handles opening the tomb gates with the required key.
         */

        on(OGRE_DOORS, IntType.SCENERY, "open") { player, node ->
            if (!inInventory(player, Items.OGRE_GATE_KEY_4839) || !getAttribute(
                    player,
                    ZogreUtils.RECEIVED_KEY_FROM_GRISH,
                    false
                )
            ) {
                sendMessage(player, "These gates are locked, you don't seem to be able to open them.")
            } else {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                when {
                    player.location.y < 9434 -> sendMessage(player, "You push the gates open.")
                    else -> sendMessage(player, "You use the Ogre Tomb Key to unlock the door.")
                }
            }
            return@on true
        }

        /*
         * Handles searching the stand to spawn the Slash Bash boss.
         */

        on(STAND, IntType.SCENERY, "search") { player, _ ->
            sendDialogue(player, "You search the plinth...")
            when {
                getAttribute(player, ZogreUtils.SLASH_BASH_ACTIVE, false) -> return@on false
                else -> if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) in 8..12 && !inInventory(player, Items.OGRE_ARTEFACT_4818) && !inBank(player, Items.OGRE_ARTEFACT_4818)) {
                    SlashBashNPC.spawnSlashBash(player)
                }
            }
            return@on true
        }
    }

    private fun canAccessCoffin(player: Player): Boolean {
        if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14) return true
        sendNPCDialogue(player, NPCs.ZOGRE_OGRE_GUARD_2042,
            "Yous best not touch dem till yous chat wiv Grish - use look at dem again more when yous do stuff for Grish.", Chathead.OLD_DEFAULT)
        return false
    }

    private fun canPickCoffin(player: Player): Boolean {
        if (freeSlots(player) == 0) {
            sendMessage(player, "You have no space in your inventory for any loot you might find.")
            return false
        }
        if (player.inCombat()) {
            sendMessage(player, "You're in mortal danger, thieving is the last thing on your mind.")
            return false
        }
        if (getDynLevel(player, Skills.THIEVING) < 20) {
            sendDialogue(player, "You need a Thieving level of at least 20 to do this.")
            return false
        }
        return true
    }

    private fun pickCoffin(player: Player, scenery: WorldScenery, coffin: OgreCoffin) {
        lock(player, 3)
        animate(player, Animations.HUMAN_PICKUPTABLE_832)
        sendMessage(player, "You attempt to pick the lock on the coffin.")
        queueScript(player, 2, QueueStrength.NORMAL) {
            if (!scenery.isActive) return@queueScript stopExecuting(player)
            val hasLockpick = inInventory(player, Items.LOCKPICK_1523)
            // TODO: 578 Source https://x.com/JagexAsh/status/1807725729582301427
            val success = SkillUtils.statRandom(player, Skills.THIEVING, 0, if (hasLockpick) 191 else 127)
            if (RandomFunction.random(100) < 5) {
                sendMessage(player, "Your clumsiness releases a disease ridden spore cloud.")
                applyDisease(player)
            }
            if (success) {
                sendMessage(player, "You unlock the coffin...")
                rewardXP(player, Skills.THIEVING, 27.0)
                lootCoffin(player, scenery, coffin)
            } else {
                sendMessage(player, "You fail to pick the lock - your fingers get numb from fumbling with the lock.")
                player.skills.updateLevel(Skills.THIEVING, -(1..4).random(), 0)
                rewardXP(player, Skills.THIEVING, 0.5)
                // TODO source
            }
            return@queueScript stopExecuting(player)
        }
    }

    private fun lootCoffin(player: Player, scenery: WorldScenery, coffin: OgreCoffin) {
        val newId = if (scenery.id == Scenery.OGRE_COFFIN_6848) Scenery.OGRE_COFFIN_6890 else Scenery.OGRE_COFFIN_6851
        replaceScenery(scenery, newId, 2)
        val bones = coffin.bones.roll(player).firstOrNull()
        val loot = coffin.table.roll(player).firstOrNull()
        var foundBones = false
        if (bones != null) {
            if (addItem(player, bones.id, bones.amount)) {
                val type = if (bones.id == Items.ZOGRE_BONES_4812) "standard" else "ancestral"
                val message = "You find some $type ${getItemName(bones.id)}."
                sendMessage(player, message)
                sendItemDialogue(player, bones.id, message)
                foundBones = true
            } else {
                sendMessage(player, "You have no more inventory space for the items you found.")
            }
        }
        if (loot != null) {
            if (!addItem(player, loot.id, loot.amount)) {
                sendMessage(player, "You have no more inventory space for the items you found.")
            } else if (!foundBones) {
                sendItemDialogue(player, if (loot.id == Items.COINS_995) Items.COINS_8897 else loot.id, "You find something...")
            }
        }
    }

}