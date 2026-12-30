package content.region.misthalin.silvarea.quest.rag_and_bone_man.plugin

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

class RagAndBoneManPlugin : InteractionListener, LoginListener {

    override fun login(player: Player) {
        val state = getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046)
        val pot = getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0)
        if (BoneBoiler.forBoneInVinegar(pot) != null) {
            setAttribute(player, "/save:$ATTRIBUTE_ACTIVE_POT_OF_VINEGAR", pot)
            when (state) {
                3 -> finishBoiling(player, pot, 20)
                2, 4 -> setBoilerState(player, state)
                else -> setBoilerState(player, 2)
            }
        } else if (state >= 2) {
            setBoilerState(player, if (state == 2) 1 else 0)
        }
    }

    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.JUG_OF_VINEGAR_7810, Items.EMPTY_POT_1931) { player, used, with ->
            val jug = (if (used.id == Items.JUG_OF_VINEGAR_7810) used else with).asItem()
            val pot = (if (used.id == Items.EMPTY_POT_1931) used else with).asItem()
            if (inInventory(player, jug) && inInventory(player, pot)) {
                replaceSlot(player, jug.slot, Item(Items.JUG_1935))
                replaceSlot(player, pot.slot, Item(Items.POT_OF_VINEGAR_7811))
                sendMessage(player, "You pour the vinegar into the pot.")
            }
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, BoneBoiler.boneList, Items.POT_OF_VINEGAR_7811) { player, used, with ->
            val bone = (if (used.id == Items.POT_OF_VINEGAR_7811) with else used).asItem()
            val pot = (if (used.id == Items.POT_OF_VINEGAR_7811) used else with).asItem()
            val recipe = BoneBoiler.forBone(bone.id) ?: return@onUseWith true
            val success = inventoryTransaction(player) {
                removeFromSlot(bone)
                replaceItem(pot, Item(recipe.boneInVinegar))
            }
            if (success) {
                sendMessage(player, "You add the bone to the pot of vinegar.")
            }
            return@onUseWith true
        }

        onUseWith(IntType.SCENERY, LOG_IDS, Scenery.POT_BOILER_14006) { player, used, _ ->
            addLogs(player, used.asItem())
            return@onUseWith true
        }

        on(Scenery.POT_BOILER_14006, SCENERY, "add-logs") { player, _ ->
            addLogs(player, player.inventory.toArray().firstOrNull { it != null && it.id in LOG_IDS })
            return@on true
        }

        onUseWith(IntType.SCENERY, BoneBoiler.boneInVinegarList, Scenery.POT_BOILER_14005) { player, used, _ ->
            addPot(player, used.asItem())
            return@onUseWith true
        }

        on(Scenery.POT_BOILER_14005, SCENERY, "add-pot") { player, _ ->
            addPot(player, player.inventory.toArray().firstOrNull { it != null && BoneBoiler.forBoneInVinegar(it.id) != null })
            return@on true
        }

        on(Scenery.POT_BOILER_14007, SCENERY, "remove-pot") { player, _ ->
            if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) != 2) return@on true
            val potOfVinegar = getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0)
            if (BoneBoiler.forBoneInVinegar(potOfVinegar) != null) {
                removeAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR)
                setBoilerState(player, 1)
                addItemOrDrop(player, potOfVinegar)
                sendMessage(player, "You remove the pot from the pot boiler.")
            } else {
                setBoilerState(player, 1)
            }
            return@on true
        }

        onUseWith(IntType.SCENERY, Items.TINDERBOX_590, Scenery.POT_BOILER_14007) { player, _, _ ->
            light(player)
            return@onUseWith true
        }

        on(Scenery.POT_BOILER_14007, SCENERY, "light") { player, _ ->
            light(player)
            return@on true
        }

        on(Scenery.POT_BOILER_14009, SCENERY, "remove-bone") { player, _ ->
            if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) != 4) return@on true
            val potOfVinegar = getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0)
            if (BoneBoiler.forBoneInVinegar(potOfVinegar) != null) {
                val boneBoiler = BoneBoiler.forBoneInVinegar(potOfVinegar)!!
                removeAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR)
                setBoilerState(player, 0)
                addItemOrDrop(player, boneBoiler.polishedBone)
                addItemOrDrop(player, Items.EMPTY_POT_1931)
                sendMessage(player, "You retrieve a polished " + boneBoiler.boneDescription + " from the pot.")
            } else {
                setBoilerState(player, 0)
            }
            return@on true
        }
    }

    private fun setBoilerState(player: Player, state: Int) {
        setVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046, state, true)
    }

    private fun addLogs(player: Player, logs: Item?) {
        if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) != 0) return
        if (logs == null) {
            sendMessage(player, "You need some logs to put in the grate.")
            return
        }
        if (inventoryTransaction(player) { removeFromSlot(logs) }) {
            setBoilerState(player, 1)
            sendMessage(player, "You place the logs into the grate.")
        }
    }

    private fun addPot(player: Player, pot: Item?) {
        if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) != 1) return
        if (BoneBoiler.forBoneInVinegar(getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0)) != null) {
            setBoilerState(player, 2)
            sendMessage(player, "There is already a pot on the pot boiler.")
            return
        }
        if (pot == null) {
            sendMessage(player, "You need a bone in a pot of vinegar.")
            return
        }
        if (inventoryTransaction(player) { removeFromSlot(pot) }) {
            setAttribute(player, "/save:$ATTRIBUTE_ACTIVE_POT_OF_VINEGAR", pot.id)
            setBoilerState(player, 2)
            sendMessage(player, "You place the pot on the pot boiler.")
        }
    }

    private fun light(player: Player) {
        if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) != 2) return
        if (!inInventory(player, Items.TINDERBOX_590)) {
            sendMessage(player, "You need a tinderbox to light the logs.")
            return
        }
        val pot = getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0)
        if (BoneBoiler.forBoneInVinegar(pot) == null) return
        setBoilerState(player, 3)
        sendMessage(player, "You light the logs under the pot.")
        animate(player, Animations.HUMAN_CREATEFIRE_733)
        lock(player, 3)
        runTask(player, 3) { animate(player, -1, true) }
        finishBoiling(player, pot, 23)
    }

    private fun finishBoiling(player: Player, pot: Int, delay: Int) {
        val pulse = object : Pulse(delay) {
            override fun pulse(): Boolean {
                if (getVarbit(player, Vars.VARBIT_RAG_AND_BONE_POT_BOILER_2046) == 3 &&
                    getAttribute(player, ATTRIBUTE_ACTIVE_POT_OF_VINEGAR, 0) == pot) {
                    setBoilerState(player, 4)
                }
                player.logoutListeners.remove("rag-bone-boiler")
                return true
            }
        }
        player.logoutListeners["rag-bone-boiler"] = { pulse.stop() }
        GameWorld.Pulser.submit(pulse)
    }

    companion object {
        const val ATTRIBUTE_ACTIVE_POT_OF_VINEGAR = "rag:potofvinegar"
        private val LOG_IDS = intArrayOf(
            Items.LOGS_1511, Items.OAK_LOGS_1521, Items.WILLOW_LOGS_1519,
            Items.MAPLE_LOGS_1517, Items.YEW_LOGS_1515, Items.MAGIC_LOGS_1513,
        )
    }
}
