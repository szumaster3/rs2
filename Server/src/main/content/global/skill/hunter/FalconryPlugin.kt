package content.global.skill.hunter

import core.api.*
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.NPCDefinition
import core.game.activity.ActivityPlugin
import core.game.container.impl.EquipmentContainer
import core.game.interaction.Option
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.HintIconManager
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.game.world.repository.Repository
import core.plugin.ClassScanner
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Graphics
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * @author Vexia (original FalconryActivityPlugin)
 * @author Vexia (original FalconryActivityPlugin.FalconryPlugin)
 */
class FalconryPlugin : ActivityPlugin(FALCONRY_ZONE, false, false, false), MapArea {

    companion object {
        val FALCONRY_ZONE = "falconry"

        fun removeItems(player: Player) {
            removeItem(player, Items.FALCONERS_GLOVE_10023, Container.INVENTORY)
            removeItem(player, Items.FALCONERS_GLOVE_10023, Container.EQUIPMENT)
            removeItem(player, Items.FALCONERS_GLOVE_10024, Container.INVENTORY)
            removeItem(player, Items.FALCONERS_GLOVE_10024, Container.EQUIPMENT)
        }
    }

    override fun newInstance(p: Player): ActivityPlugin = content.global.skill.hunter.FalconryPlugin()

    override fun start(player: Player, login: Boolean, vararg args: Any): Boolean {
        setAttribute(player, "/save:$FALCONRY_ZONE", true)
        return super.start(player, login, *args)
    }

    override fun leave(entity: Entity, logout: Boolean): Boolean {
        super.leave(entity, logout)
        return true
    }

    override fun interact(e: Entity, target: Node, option: Option): Boolean = false

    override fun getSpawnLocation(): Location? = null

    override fun configure() {
        register(ZoneBorders(2363, 3574, 2395, 3620))
    }

    override fun register() {
        ClassScanner.definePlugin(FalconryPlugin())
    }

    class FalconryPlugin : OptionHandler() {
        override fun newInstance(arg: Any?): Plugin<Any> {
            NPCDefinition.forId(NPCs.MATTHIAS_5093).handlers["option:quick-falconry"] = this
            NPCDefinition.forId(NPCs.HUNTING_FALCON_ONSPEEDY_5094).handlers["option:retrieve"] = this
            for (falconCatch in FalconCatch.values()) {
                NPCDefinition.forId(falconCatch.npc).handlers["option:catch"] = this
            }
            ItemDefinition.forId(Items.FALCONERS_GLOVE_10023).handlers["equipment"] = this
            ItemDefinition.forId(Items.FALCONERS_GLOVE_10024).handlers["equipment"] = this
            return this
        }

        override fun fireEvent(
            identifier: String,
            vararg args: Any,
        ): Any {
            val player = args[0] as Player
            if (identifier == "unequip") {
                if (player.zoneMonitor.isInZone(FALCONRY_ZONE)) {
                    sendDialogue(player, "Leave the area in order to remove your falcon.")
                    return false
                } else {
                    removeItems(player)
                }
            }
            return true
        }

        override fun handle(
            player: Player,
            node: Node,
            option: String,
        ): Boolean {
            val npc = node as NPC
            when (option) {
                "quick-falconry" -> {
                    player.dialogueInterpreter.open(NPCs.MATTHIAS_5093, null, true)
                }

                "catch" -> {
                    val prey = FalconCatch.forNPC(npc) ?: return true
                    player.face(npc)
                    FalconryCatchTask(player, npc, prey).start()
                }

                "retrieve" -> {
                    if (getAttribute(npc, "falcon:owner", "") != player.username) {
                        sendMessage(player, "This isn't your falcon.")
                        return true
                    } else if (freeSlots(player) < 2) {
                        sendMessage(player, "You don't have enough inventory space.")
                        return true
                    }
                    val falconCatch = npc.getAttribute<FalconCatch>("falcon:catch") ?: return true
                    if (!npc.isActive || !player.equipment.containsItem(GLOVE)) return true
                    val received = inventoryTransaction(player) {
                        addItem(falconCatch.item.id) && addItem(BONES.id)
                    }
                    if (!received) return true
                    npc.removeAttribute("falcon:catch")
                    npc.clear()
                    HintIconManager.removeHintIcon(player, 1)
                    player.getSkills().addExperience(Skills.HUNTER, falconCatch.experience, true)
                    sendMessage(player, "You retrieve the falcon as well as the fur of the dead kebbit.")
                    player.equipment.replace(Item(FALCON.id), EquipmentContainer.SLOT_WEAPON)
                }
            }
            return true
        }

        override fun isWalk(): Boolean = false

        override fun isWalk(player: Player, node: Node): Boolean {
            if (node.asNpc() is NPC) return node.id == NPCs.MATTHIAS_5093 || node.id == NPCs.HUNTING_FALCON_ONSPEEDY_5094
            return false
        }

        companion object {
            private val BONES = Item(Items.BONES_526)
            private val FALCON = Item(Items.FALCONERS_GLOVE_10024)
            private val GLOVE = Item(Items.FALCONERS_GLOVE_10023)
        }
    }

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(ZoneBorders(2363, 3574, 2395, 3620))

    override fun areaLeave(entity: Entity, logout: Boolean) {
        super.areaLeave(entity, logout)
        if (entity is Player && !entity.isArtificial) {
            val player = entity.asPlayer()
            removeAttribute(player, "falconry")
            if (anyInEquipment(player, Items.FALCONERS_GLOVE_10023, Items.FALCONERS_GLOVE_10024) ||
                anyInInventory(player, Items.FALCONERS_GLOVE_10023, Items.FALCONERS_GLOVE_10024)
            ) {
                removeItems(player)
            }
        }
    }

    override fun getRestrictions(): Array<ZoneRestriction> =
        arrayOf(ZoneRestriction.CANNON, ZoneRestriction.FIRES, ZoneRestriction.RANDOM_EVENTS)
}

/**
 * @author Vexia
 */
private enum class FalconCatch(val npc: Int, val level: Int, val experience: Double, val item: Item) {
    SPOTTED_KEBBIT(NPCs.SPOTTED_KEBBIT_5098, 43, 104.0, Item(Items.SPOTTED_KEBBIT_FUR_10125)),
    DARK_KEBBIT(NPCs.DARK_KEBBIT_5099, 57, 132.0, Item(Items.DARK_KEBBIT_FUR_10115)),
    DASHING_KEBBIT(NPCs.DASHING_KEBBIT_5100, 69, 156.0, Item(Items.DASHING_KEBBIT_FUR_10127)),
    ;

    companion object {
        @JvmStatic
        fun forNPC(npc: NPC): FalconCatch? {
            for (falconCatch in values()) {
                if (npc.id == falconCatch.npc) {
                    return falconCatch
                }
            }
            return null
        }
    }
}

/**
 * @author Vexia
 */
private class FalconryCatchTask(player: Player, node: NPC, private val falconCatch: FalconCatch) :
    SkillingTask<NPC>(
        player, node,
        cycleTicks = 1,
        resetAnimation = true,
        interactionRange = null,
    ) {
    private val originalLocation: Location = node.location
    private var launched = false
    private var resolved = false
    private var launchTick = 0
    private var flightTicks = 0

    override fun canStart(): Boolean {
        if (node!!.location.getDistance(player.location) > 15) {
            sendMessage(player, "You can't catch a kebbit that far away.")
            return false
        }
        if (getStatLevel(player, Skills.HUNTER) < falconCatch.level) {
            sendMessage(player, "You need a Hunter level of at least ${falconCatch.level} to catch this kebbit.")
            return false
        }
        if (player.equipment[EquipmentContainer.SLOT_HANDS] != null ||
            player.equipment[EquipmentContainer.SLOT_SHIELD] != null
        ) {
            sendDialogue(player, "Sorry, free your hands, weapon, and shield slot first.")
            return false
        }
        if (!player.equipment.containsItem(FALCON)) {
            sendMessage(player, "You need a falcon to catch a kebbit.")
            return false
        }
        return true
    }

    override fun onStart() {
        player.faceTemporary(node!!.asNpc(), 1)
        node!!.asNpc().walkingQueue.reset()
        player.walkingQueue.reset()
        flightTicks = distance.coerceAtLeast(1)
        if (!player.equipment.remove(FALCON)) {
            stopTask()
            return
        }
        player.equipment.add(GLOVE, true, false)
        launched = true
        launchTick = getWorldTicks()
        sendProjectile()
        lock(node!!.asNpc(), flightTicks + 1)
        lock(player, flightTicks + 1)
    }

    override fun canContinue(): Boolean {
        val target = node ?: return false
        return !target.isInvisible && !DeathTask.isDead(target) &&
            (!launched || player.equipment.containsItem(GLOVE))
    }

    override fun onStop(cancelled: Boolean) {
        if (launched && !resolved) {
            if (removeItem(player, GLOVE, Container.EQUIPMENT)) {
                player.equipment.add(FALCON, true, false)
            }
        }
        if (launched && !cancelled) unlock(player)
    }

    override fun process(): Boolean {
        if (getWorldTicks() - launchTick < flightTicks) return false
        val success = success()
        sendMessage(
            player,
            if (success) "The falcon successfully swoops down and captures the kebbit." else "The falcon swoops down on the kebbit, but just misses catching it.",
        )

        if (success) {
            node!!.asNpc().finalizeDeath(player)
            val falcon = NPC.create(NPCs.HUNTING_FALCON_ONSPEEDY_5094, node!!.asNpc().location)
            setAttribute(falcon, "falcon:owner", player.username)
            setAttribute(falcon, "falcon:catch", this.falconCatch)
            falcon.init()
            registerHintIcon(player, falcon)
            playAudio(player, Sounds.HUNTING_FALCON_SWOOP_2634, 10, 1, node!!.asNpc().location, 12)
            Pulser.submit(
                object : Pulse(100, falcon) {
                    override fun pulse(): Boolean {
                        if (!falcon.isActive) {
                            return true
                        }
                        HintIconManager.removeHintIcon(player, 1)
                        Repository.findNPC(NPCs.MATTHIAS_5093)?.let { matthias ->
                            val projectile = Projectile.create(falcon, matthias, Graphics.FALCON_LAUNCH_1_918)
                            projectile.speed = 80
                            projectile.send()
                        }
                        sendMessage(
                            player,
                            "Your falcon has left its prey. You see it heading back toward the falconer.",
                        )
                        falcon.clear()
                        return true
                    }
                },
            )
        } else {
            if (removeItem(player, GLOVE, Container.EQUIPMENT)) {
                player.equipment.add(FALCON, true, false)
            }
        }
        resolved = true
        player.face(null)
        return true
    }

    private fun sendProjectile() {
        val projectile = Projectile.create(player, node!!.asNpc(), Graphics.FALCON_LAUNCH_1_918)
        projectile.speed = 80
        projectile.startHeight = 26
        projectile.endHeight = 1
        projectile.send()
        playAudio(player, Sounds.HUNTING_FALCON_FLY_2633)
    }

    val distance: Int
        get() = (2 + player.location.getDistance(node!!.asNpc().location) * 0.5).toInt()

    fun success(): Boolean =
        if (originalLocation !== node!!.asNpc().location) {
            RandomFunction.random(1, 3) == 2
        } else {
            RandomFunction.getRandom(3) * (player.getSkills().getLevel(Skills.HUNTER) + getFamiliarBoost(player, Skills.HUNTER)) / 3 > falconCatch.level / 2
        }

    companion object {
        private val FALCON = Item(Items.FALCONERS_GLOVE_10024)
        private val GLOVE = Item(Items.FALCONERS_GLOVE_10023)
    }
}
