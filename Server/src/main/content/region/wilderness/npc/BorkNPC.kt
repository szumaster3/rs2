package content.region.wilderness.npc

import content.region.wilderness.plugin.chaos_tunnel.ChaosTunnelPlugin
import core.api.setMinimapState
import core.game.activity.ActivityPlugin
import core.game.activity.CutscenePlugin
import core.game.component.Component
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueInterpreter
import core.game.dialogue.Chathead
import core.game.interaction.Option
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.ChanceItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import core.game.world.map.build.DynamicRegion
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.CameraContext
import core.plugin.ClassScanner.definePlugin
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Graphics as Gfx
import java.util.Locale

/**
 * @author Vexia
 */
@Initializable
class BorkNPC : AbstractNPC {
    private val legions: MutableList<NPC> = ArrayList(20)
    private var spawnedLegion = false
    private var player: Player? = null
    private var cutscene: BorkCutscene? = null

    constructor() : super(-1, null)
    constructor(id: Int, location: Location?) : super(id, location)

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = BorkNPC(id, location)

    override fun handleTickActions() {
        if (player == null) {
            return
        }
        super.handleTickActions()
        if (!locks.isMovementLocked() && player != null) {
            if (!properties.combatPulse.isAttacking) {
                properties.combatPulse.attack(player)
            }
        }
    }

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
    }

    override fun commenceDeath(killer: Entity) {
        super.commenceDeath(killer)
        for (l in legions) {
            l.clear()
        }
        if (player == null || cutscene?.wizard == null) return
        player!!.lock()
        cutscene!!.wizard!!.clear()
        cutscene!!.wizard!!.lock()
        player!!.interfaceManager.removeTabs(0, 1, 2, 3, 4, 5, 6, 11, 12)
        setMinimapState(player!!, 2)
        player!!.interfaceManager.open(Component(Components.DSD_ORK_BOSS_DEATH_693))
        if (player!!.dialogueInterpreter.dialogue != null) {
            player!!.dialogueInterpreter.dialogue.end()
        }
        Pulser.submit(
            object : Pulse(10, player) {
                override fun pulse(): Boolean {
                    player!!.unlock()
                    player!!.dialogueInterpreter.sendDialogues(player, Chathead.FURIOUS, "That monk - he called to Zamorak for revenge!")
                    /*
                     * player!!.dialogueInterpreter.sendDialogues(player, Chathead.SCARED, "What, th-? This power again! It must be Zamorak! I can't fight something this strong! I better loot what I can and get out of here!")
                     */

                    /*
                     * Wait
                     */
                    player!!.sendMessage("Something is shaking the whole cavern! You should get out of here quick!")
                    /*
                     * Wait 1
                     * player!!.sendMessage("You are hit by falling rocks! Look out!")
                     */

                    /*
                     * Wait 2
                     * sendPlayerDialogue(player, "I better loot what I can and get out of here!")
                     */

                    /*
                     * Wait 3
                     * sendChat(player, "I'm getting out of here!")
                     * sendMessage(player, "I'm getting out of here!")
                     */

                    PacketRepository.send(
                        Encoders578.CAMERA_VIEW_PACKET,
                        CameraContext(player!!, CameraContext.CameraType.SHAKE, 3, 2, 2, 2, 2),
                    )
                    player!!.interfaceManager.restoreTabs()
                    setMinimapState(player!!, 0)
                    player!!.interfaceManager.close()
                    return true
                }
            },
        )
    }

    override fun handleDrops(p: Player, killer: Entity) {
        val owner = player ?: p
        val activityData = owner.savedData.activityData
        if (!activityData.hasKilledBork()) {
            owner.removeAttribute("first-bork")
            owner.getSkills().addExperience(Skills.SLAYER, 5000.0, true)
        } else {
            owner.getSkills().addExperience(Skills.SLAYER, 1500.0, true)
        }
        activityData.lastBorkActivity = System.currentTimeMillis()
        if (activityData.borkKillCount < Byte.MAX_VALUE) activityData.borkKillCount++
        ChaosTunnelPlugin.getBorkStoreFile().addProperty(owner.username.lowercase(Locale.getDefault()), true)
        val drops = if (Item(owner.equipment.getId(12)).name.lowercase().contains("ring of wealth")) {
            RING_DROPS
        } else {
            DROPS
        }
        for (i in drops.indices) {
            val item = Item(drops[i].id, RandomFunction.random(drops[i].minimumAmount, drops[i].maximumAmount))
            GroundItemManager.create(item, getLocation(), owner)
        }
        if (RandomFunction.random(5) == 1) {
            super.handleDrops(p, killer)
        }
    }

    override fun checkImpact(state: BattleState) {
        super.checkImpact(state)
        if (player != null && cutscene?.wizard != null && !spawnedLegion && getSkills().lifepoints < (getSkills().getStaticLevel(Skills.HITPOINTS) / 2)) {
            spawnLegion()
        }
    }

    /**
     * Spawn legion npc.
     */
    private fun spawnLegion() {
        player!!.interfaceManager.removeTabs(0, 1, 2, 3, 4, 5, 6, 11, 12)
        setMinimapState(player!!, 2)
        spawnedLegion = true
        player!!.lock()
        player!!.impactHandler.disabledTicks = 14
        lock()
        cutscene!!.wizard!!.lock()
        properties.combatPulse.stop()
        player!!.properties.combatPulse.stop()
        animator.forceAnimation(Animation.create(Animations.QUEST_DSD_ORK_BOSS_SUMMON_8757))
        Pulser.submit(
            object : Pulse(1, player, this) {
                override fun pulse(): Boolean {
                    if (!this@BorkNPC.isActive || DeathTask.isDead(this@BorkNPC)) return true
                    animator.forceAnimation(Animation.create(Animations.QUEST_DSD_ORK_BOSS_SUMMON_8757))
                    sendChat("Come to my aid, brothers!")
                    player!!.sendMessage("Bork strikes the ground with his axe.")
                    Pulser.submit(
                        object : Pulse(4, player) {
                            override fun pulse(): Boolean {
                                if (!this@BorkNPC.isActive || DeathTask.isDead(this@BorkNPC)) return true
                                player!!.interfaceManager.open(Component(691))
                                return true
                            }
                        },
                    )
                    Pulser.submit(
                        object : Pulse(13, player) {
                            override fun pulse(): Boolean {
                                if (!this@BorkNPC.isActive || DeathTask.isDead(this@BorkNPC)) return true
                                player!!.interfaceManager.close()
                                for (i in 0..2) {
                                    val legion = create(
                                        7135,
                                        getLocation().transform(
                                            RandomFunction.random(1, 3),
                                            RandomFunction.random(1, 3),
                                            0,
                                        ),
                                        player,
                                    )
                                    legion.init()
                                    legion.graphics(Graphics.create(Gfx.LORE_SUMMON_SPOT_1_1314))
                                    legion.isAggressive = true
                                    legion.isRespawn = false
                                    legion.attack(player)
                                    legions.add(legion)
                                    legion.sendChat(RandomFunction.getRandomElement(LEGION_CHATS))
                                }
                                player!!.unlock()
                                cutscene!!.wizard!!.unlock()
                                unlock()
                                if (player != null) {
                                    attack(player)
                                    player!!.interfaceManager.restoreTabs()
                                    setMinimapState(player!!, 0)
                                }
                                for (n in legions) {
                                    n.properties.combatPulse.attack(player)
                                }
                                return true
                            }
                        },
                    )
                    return true
                }
            },
        )
    }

    fun setPlayer(player: Player?) {
        this.player = player
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        definePlugin(BorkCutscene())
        definePlugin(DagonDialogue())
        definePlugin(OrkLegion())
        definePlugin(DagonElite())
        return super.newInstance(arg)
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DSD_BORK_CUTSCENE_ONLY_7133)

    /**
     * Represents the Ork Legion NPC.
     * @author Vexia
     */
    inner class OrkLegion : AbstractNPC {
        private var player: Player? = null

        private var lastTalk = ticks + 30

        constructor(id: Int, location: Location?) : super(id, location) {
            super.setAggressive(true)
        }

        constructor() : super(-1, null)

        override fun handleTickActions() {
            if (player == null) {
                return
            }

            if (lastTalk < ticks) {
                sendChat(LEGION_CHATS[RandomFunction.random(LEGION_CHATS.size)])
                lastTalk = ticks + 30
            }
        }

        override fun isIgnoreMultiBoundaries(victim: Entity): Boolean = true

        override fun canAttack(e: Entity): Boolean = true

        override fun construct(
            id: Int,
            location: Location,
            vararg objects: Any,
        ): AbstractNPC {
            val legion = OrkLegion(id, location)
            legion.player = objects[0] as Player
            return legion
        }

        override fun getIds(): IntArray = intArrayOf(NPCs.DSD_MINI_ORKS_7135)
    }

    /**
     * Represents the Dagon elite NPC.
     * @author Vexia
     */
    inner class DagonElite : AbstractNPC {
        private var player: Player? = null

        constructor(id: Int, location: Location?) : super(id, location)

        constructor() : super(-1, null)

        override fun checkImpact(state: BattleState) {
            state.neutralizeHits()
        }

        override fun isIgnoreMultiBoundaries(victim: Entity): Boolean = true

        override fun canAttack(e: Entity): Boolean = true

        override fun isAttackable(
            e: Entity,
            style: CombatStyle,
            message: Boolean,
        ): Boolean = false

        override fun handleTickActions() {
            if (player == null) {
                return
            }
            super.handleTickActions()
            if (!properties.combatPulse.isAttacking) {
                properties.combatPulse.attack(player)
            }
        }

        override fun construct(
            id: Int,
            location: Location,
            vararg objects: Any,
        ): AbstractNPC {
            val elite = DagonElite(id, location)
            elite.player = objects[0] as Player
            return elite
        }

        override fun getIds(): IntArray = intArrayOf(NPCs.DAGONHAI_ELITE_7137)
    }

    /**
     * Represents the Bork cutscene.
     * @author Vexia
     */
    inner class BorkCutscene() : CutscenePlugin("Bork cutscene") {
        private var bork: BorkNPC? = null
        var wizard: NPC? = null

        init {
            this.isMulticombat = true
        }

        constructor(player: Player?) : this() {
            this.player = player
        }

        override fun interact(e: Entity, target: Node, option: Option): Boolean {
            if (e is Player) {
                when (target.id) {
                    29537 -> {
                        e.asPlayer().graphics(Graphics.create(Gfx.CURSE_IMPACT_110))
                        e.asPlayer().teleport(Location.create(3143, 5545, 0))
                        return true
                    }
                }
            }
            return super.interact(e, target, option)
        }

        override fun leave(entity: Entity, logout: Boolean): Boolean {
            if (entity is Player) {
                PacketRepository.send(
                    Encoders578.CAMERA_VIEW_PACKET,
                    CameraContext(entity.asPlayer(), CameraContext.CameraType.RESET, 3, 2, 2, 2, 2),
                )
            }
            return super.leave(entity, logout)
        }

        override fun start(player: Player, login: Boolean, vararg args: Any): Boolean {
            player.lock()
            bork = BorkNPC(NPCs.DSD_BORK_CUTSCENE_ONLY_7133, base.transform(26, 33, 0))
            bork!!.init()
            bork!!.setPlayer(player)
            bork!!.isRespawn = false
            bork!!.lock()
            bork!!.cutscene = this
            wizard = create(NPCs.DAGONHAI_ELITE_7137, base.transform(38, 29, 0), player)
            wizard!!.init()
            wizard!!.lock()
            wizard!!.faceTemporary(player, 2)
            player.impactHandler.disabledTicks = 5
            player.faceTemporary(wizard, 2)
            return super.start(player, login, *args)
        }

        override fun stop(fade: Boolean) {
            end()
        }

        fun commenceFight() {
            bork!!.unlock()
            wizard!!.unlock()
            player.unlock()
            wizard!!.attack(player)
            bork!!.attack(player)
            wizard!!.isRespawn = false
            player.interfaceManager.restoreTabs()
            setMinimapState(player, 0)
        }

        override fun open() {
            super.open()
            bork!!.cutscene!!.player = player
            player.lock()
            player.interfaceManager.open(Component(Components.DSD_ORK_BOSS_REVEAL_692))
            Pulser.submit(
                object : Pulse(13, player) {
                    override fun pulse(): Boolean {
                        commenceFight()
                        player.interfaceManager.close()
                        player.dialogueInterpreter.open("dagon-dialogue", wizard, this@BorkCutscene)
                        return true
                    }
                },
            )
        }

        override fun newInstance(p: Player?): ActivityPlugin = BorkCutscene(player)

        override fun getStartLocation(): Location = base.transform(36, 33, 0)

        override fun getSpawnLocation(): Location? = null

        override fun configure() {
            region = DynamicRegion.create(BORK_CAVE_REGION)
            region.isMulticombat = true
            setRegionBase()
            registerRegion(region.id)
        }
    }

    /**
     * Represents the Dagon dialogue.
     * @author Vexia
     */
    inner class DagonDialogue : Dialogue {
        private var cutscene: BorkCutscene? = null

        constructor()

        constructor(player: Player?) : super(player)

        override fun newInstance(player: Player?): Dialogue = DagonDialogue(player)

        override fun open(vararg args: Any?): Boolean {
            npc = args[0] as NPC
            cutscene = args[1] as BorkCutscene
            npc("Our Lord Zamorak has power over life and death,", player.username + "! He has seen fit to resurrect Bork to", "continue his great work...and now you will fall before him")
            return true
        }

        override fun handle(interfaceId: Int, buttonId: Int): Boolean {
            when (stage) {
                0 -> {
                    val played = player.getSavedData().activityData.hasKilledBork()
                    player(if (played) "Uh -oh! Here we go again." else "Oh boy...")
                    stage++
                }

                1 -> {
                    end()
                    cutscene!!.commenceFight()
                }
            }
            return true
        }

        override fun getIds(): IntArray = intArrayOf(DialogueInterpreter.getDialogueKey("dagon-dialogue"))
    }

    companion object {
        private val BORK_CAVE_REGION = 12374
        private val LEGION_CHATS = arrayOf(
            "For Bork!",
            "Die, human!",
            "Resistance is futile!",
            "We are the collective!",
            "Form a triangle!!",
            "To the attack!",
            "Hup! 2... 3... 4!!",
        )

        private val DROPS = arrayOf(
            ChanceItem(Items.BIG_BONES_532, 1, 1, 0.0),
            ChanceItem(Items.BLUE_CHARM_12163, 5, 5, 0.0),
            ChanceItem(Items.CRIMSON_CHARM_12160, 7, 7, 0.0),
            ChanceItem(Items.GREEN_CHARM_12159, 2, 2, 0.0),
            ChanceItem(Items.COINS_995, 2000, 10000, 0.0),
            ChanceItem(Items.UNCUT_RUBY_1619, 1, 1, 0.0),
            ChanceItem(Items.UNCUT_EMERALD_1621, 1, 1, 0.0),
            ChanceItem(Items.UNCUT_SAPPHIRE_1623, 1, 1, 0.0),
        )

        private val RING_DROPS = arrayOf(
            ChanceItem(Items.BIG_BONES_532, 1, 1, 0.0),
            ChanceItem(Items.BLUE_CHARM_12163, 5, 5, 0.0),
            ChanceItem(Items.CRIMSON_CHARM_12160, 10, 10, 0.0),
            ChanceItem(Items.GREEN_CHARM_12159, 3, 3, 0.0),
            ChanceItem(Items.DIAMOND_1601, 1, 1, 0.0),
            ChanceItem(Items.COINS_995, 2000, 10000, 0.0),
            ChanceItem(Items.UNCUT_RUBY_1619, 2, 2, 0.0),
            ChanceItem(Items.UNCUT_EMERALD_1621, 3, 3, 0.0),
        )
    }
}
