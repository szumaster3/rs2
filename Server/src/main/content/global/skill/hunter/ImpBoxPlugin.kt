package content.global.skill.hunter

import core.api.*
import core.game.component.CloseEvent
import core.game.component.Component
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

class ImpBoxPlugin : InteractionListener, InterfaceListener {
    private data class DepositView(val component: Component, var box: Item)

    companion object {
        private const val VIEW_KEY = "imp-box-deposit"
        private const val INTERFACE = Components.BANK_DEPOSIT_IMP_478
        private const val INSTRUCTIONS = 13
        private const val ITEM_LAYER   = 14
        private val FILLED_BOXES = intArrayOf(Items.IMP_IN_A_BOX_2_10027, Items.IMP_IN_A_BOX_1_10028)

        internal fun open(player: Player, box: Item) {
            if (box.id !in FILLED_BOXES || player.inventory[box.slot] !== box || !canUseBox(player)) return

            val component = player.interfaceManager.open(Component(INTERFACE)) ?: return
            setAttribute(player, VIEW_KEY, DepositView(component, box))
            component.closeEvent = CloseEvent { viewer, _ ->
                removeAttribute(viewer, VIEW_KEY)
                viewer.interfaceManager.restoreTabs()
                true
            }
            player.interfaceManager.removeAllTabs()
            val settings = IfaceSettingsBuilder().enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP2).build()
            player.packetDispatch.sendIfaceSettings(settings, ITEM_LAYER, INTERFACE, 0, player.inventory.capacity() - 1)
            sendInstructions(player, box)
            // 478:14 runs imp_bank_setup on updates to inventory 93.
            player.inventory.refresh()
        }

        private fun sendInstructions(player: Player, box: Item) {
            val remaining = if (box.id == Items.IMP_IN_A_BOX_2_10027) "up to 2 items or stacks" else "1 more item or stack"
            sendString(player, "Select an item or stack of items to deposit.<br>You can deposit $remaining.", INTERFACE, INSTRUCTIONS)
        }

        private fun canUseBox(player: Player): Boolean {
            if (!player.inCombat()) return true
            sendMessage(player, "You can't do this while in combat.")
            return false
        }

        private fun deposit(player: Player, box: Item, item: Item): Item? {
            val inventory = player.inventory
            val nextBoxId = when (box.id) {
                Items.IMP_IN_A_BOX_2_10027 -> Items.IMP_IN_A_BOX_1_10028
                Items.IMP_IN_A_BOX_1_10028 -> Items.MAGIC_BOX_10025
                else -> return null
            }
            val boxSlot = box.slot
            val itemSlot = item.slot
            if (inventory[boxSlot] !== box || box.amount != 1 || inventory[itemSlot] !== item ||
                item.amount <= 0 || !canUseBox(player)) return null

            val bankId = if (item.definition.isUnnoted) item.id else item.noteChange
            if (bankId in FILLED_BOXES || bankId == Items.MAGIC_BOX_10025 || !player.bank.canAdd(item)) {
                sendMessage(player, "A magical force prevents you from banking this item.")
                return null
            }
            val banked = Item(bankId, item.amount, item.charge)
            if (!player.bank.canAdd(banked) || !player.bank.hasSpaceFor(banked)) {
                sendMessage(player, "The imp can't send that item to your bank.")
                return null
            }

            if (!inventory.remove(item, itemSlot, false)) return null
            if (!player.bank.add(banked, false)) {
                inventory.replace(item, itemSlot)
                sendMessage(player, "The imp can't send that item to your bank.")
                return null
            }

            inventory.replace(Item(nextBoxId), boxSlot, false)
            val nextBox = inventory[boxSlot]
            player.bank.update()
            inventory.update()
            return nextBox
        }
    }

    override fun defineListeners() {

        on(FILLED_BOXES, IntType.ITEM, "bank") { player, node ->
            open(player, node.asItem())
            return@on true
        }

        on(FILLED_BOXES, IntType.ITEM, "talk-to") { player, node ->
            val box = node.asItem()
            if (player.inventory[box.slot] !== box) return@on true
            val dialogue = if (box.id == Items.IMP_IN_A_BOX_2_10027) ImpDialogue(box) else ImpDialogueExtension(box)
            openDialogue(player, dialogue)
            return@on true
        }

        onUseWithWildcard(IntType.ITEM, { used, target -> used in FILLED_BOXES || target in FILLED_BOXES }) { player, used, target ->
            val box = (if (used.id in FILLED_BOXES) used else target).asItem()
            val item = (if (used.id in FILLED_BOXES) target else used).asItem()
            val session = player.session
            runWorldTask {
                if (player.session === session) deposit(player, box, item)
            }
            return@onUseWithWildcard true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(INTERFACE, ITEM_LAYER) { player, component, operation, _, slot, itemId ->
            val view = getAttribute<DepositView?>(player, VIEW_KEY, null) ?: return@onNative true
            val box = view.box
            if (view.component !== component || component.isHidden || player.inventory[box.slot] !== box) return@onNative true
            val item = player.inventory[slot]?.takeIf { it.id == itemId } ?: return@onNative true
            when (operation) {
                InterfaceOperation.OP1 -> {
                    val session = player.session
                    runWorldTask {
                        if (player.session !== session || player.interfaceManager.getComponent(INTERFACE) !== component ||
                            component.isHidden || getAttribute<DepositView?>(player, VIEW_KEY, null) !== view ||
                            view.box !== box || player.inventory[slot] !== item) return@runWorldTask

                        val nextBox = deposit(player, box, item) ?: return@runWorldTask
                        if (nextBox.id == Items.MAGIC_BOX_10025) {
                            player.interfaceManager.close(component)
                        } else {
                            view.box = nextBox
                            sendInstructions(player, nextBox)
                        }
                    }
                }
                InterfaceOperation.OP2 -> sendMessage(player, item.definition.examine)
            }
            return@onNative true
        }
    }
}

class ImpDialogue(private val box: Item) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.IMP_708)
        when (stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hey imp, are you still there?").also { stage++ }
            1 -> npcl(Chathead.OLD_DEFAULT, "Of course I can hear ya, ya great big ape. You know, 'veres not even enuf space to swing Bob about in 'ere. How about a breather? You know, stretch me pins for a bit?").also { stage++ }
            2 -> options("No, I'm going to keep you in there.", "It's not that bad.", "Don't I get three wishes?").also { stage++ }
            3 -> when (buttonID) {
                1 -> playerl(Chathead.HALF_GUILTY, "No, I'm going to keep you in there. I might keep you as a pet.").also { stage++ }
                2 -> playerl(Chathead.HALF_GUILTY, "It's not that bad. You've got four big windows, charming company...er...").also { stage = 11 }
                3 -> playerl(Chathead.ASKING, "Don't I get three wishes?").also { stage = 13 }
            }
            4 -> npcl(Chathead.OLD_DEFAULT, "Pet!! Nah mate. I fink you'd find dat you'd be my pet!! We is not makin good pets.").also { stage++ }
            5 -> playerl(Chathead.HALF_GUILTY, "Really? Why not?").also { stage++ }
            6 -> npcl(Chathead.OLD_DEFAULT, "Coz...errr...").also { stage++ }
            7 -> npcl(Chathead.OLD_DEFAULT, "We bite! Yeah we is biting and...and...er...").also { stage++ }
            8 -> npcl(Chathead.OLD_DEFAULT, "We is fire risk! Yeah dat's it! We be burning down your housey and stealin' all ya shiny gems. Oh, and da beads!! Mmmm, beads.").also { stage++ }
            9 -> playerl(Chathead.HALF_GUILTY, "Fire risk? How does that work?").also { stage++ }
            10 -> npcl(Chathead.OLD_DEFAULT, "Is those wizzies. Dey don't like de imps so dey make us go BOOOM!!").also { stage = END_DIALOGUE }
            11 -> npcl(Chathead.OLD_DEFAULT, "Yeah, we's love tiny, crampt space. It be magical. But I is a busy imp, innit? Dragons needin' ticklin', shiny relics needin' stealin', you know how it goes.").also { stage++ }
            12 -> npcl(Chathead.OLD_DEFAULT, "So, if you's know whas good for ya, you'd be lettin' me go, right?").also { stage = 2 }
            13 -> npcl(Chathead.OLD_DEFAULT, "Nah, mate. Dunno what you're chirpin' about.").also { stage++ }
            14 -> playerl(Chathead.HALF_GUILTY, "Well, you're a magical creature aren't you? Surely I get some wishes for capturing you, or releasing you, or something?").also { stage++ }
            15 -> npcl(Chathead.OLD_DEFAULT, "I'm finking dat you be a bit confoosed. I is an imp, not some namby-pamby genie or some kinda fairy. Ye can tell by the horns.").also { stage++ }
            16 -> npcl(Chathead.OLD_DEFAULT, "Sayin' dat, I don't fancy being cooped up like one of me uncle's pigeons. Tell you what, is there anything you need deliverin' to the bank?").also { stage++ }
            17 -> npcl(Chathead.OLD_DEFAULT, "I may not be no cunjerer or sommink like dat, but I can get about nice").also { stage++ }
            18 -> npcl(Chathead.OLD_DEFAULT, "an quick like. If you let me scarper, I'll take a couple of fings to the bank for ya. You game?").also { stage++ }
            19 -> options("Okay, that sounds fair.", "Surely it should be three items?", "I've got nothing I need banking right now.").also { stage++ }
            20 -> when (buttonID) {
                1 -> playerl(Chathead.HALF_GUILTY, "Okay, that sounds fair.").also { stage = 23 }
                2 -> playerl(Chathead.HALF_GUILTY, "Surely it should be three items? Then it's one item per wish.").also { stage++ }
                3 -> playerl(Chathead.ASKING, "I've got nothing I need banking right now.").also { stage = 22 }
            }
            21 -> npcl(Chathead.OLD_DEFAULT, "I've already told ya, I ain't no bloomin' fairy. Besides, you know wot dey say, three's a crowd innit? I don't fink I can hop about carryin' more dan 2 fings.").also { stage = 19 }
            22 -> npcl(Chathead.OLD_DEFAULT, "Great, just blinkin great, dat is. I'll just sit about countin' zombie sheep then. One...two...two and a bit...three and a bit more... I don't fink sheep 'ave dat many legs...").also { stage = END_DIALOGUE }
            23 -> {
                end()
                ImpBoxPlugin.open(player!!, box)
            }
        }
    }
}

class ImpDialogueExtension(private val box: Item) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.IMP_708)
        when (stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hey imp, can you hear me?").also { stage++ }
            1 -> npcl(Chathead.OLD_DEFAULT, "An who's fault is that, eh? EH? I got betta fings to do dan sit ere waitin' for ya. 'Ave ya made up ya mind what else I'm luggin about?").also { stage++ }
            2 -> options("Yes I have.", "No, I'm afraid you're going to have to wait a bit longer.").also { stage++ }
            3 -> when (buttonID) {
                1 -> playerl(Chathead.HAPPY, "Yes I have.").also { stage = 5 }
                2 -> playerl(Chathead.FRIENDLY, "No, I'm afraid you're going to have to wait a bit longer.").also { stage++ }
            }
            4 -> npcl(Chathead.OLD_DEFAULT, "Dat's alright guv'nor. I'll get back to me luvverly dream about beads. Big shiny beads. Love it!").also { stage = END_DIALOGUE }
            5 -> {
                end()
                ImpBoxPlugin.open(player!!, box)
            }
        }
    }
}
