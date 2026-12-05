package content.global.bots

import core.game.bots.*
import core.game.interaction.DestinationFlag
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.interaction.MovementPulse
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.path.Pathfinder
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.Items
import kotlin.random.Random
import shared.consts.Animations
import shared.consts.Graphics as Gfx

@PlayerCompatible
@ScriptName("Catherby Lobs")
@ScriptDescription("Start in Catherby bank with a lobster pot in your inventory.")
@ScriptIdentifier("cath_lobs")
class LobsterCatcher : Script() {
    private val ANIMATION = Animation(Animations.ECO_VINE_CREATURE_RUNAWAY_PROJ_714)
    val offers = HashMap<Int, Int>()
    val limit = 2000
    var myCounter = 0
    /**
     * Represents the graphics to use.
     */
    private val GRAPHICS = Graphics(Gfx.PICKAXE_PROJECTILE_SUMMON_SPOTANIM_308, 100, 50)
    internal enum class Sets(val equipment: List<Item>) {
        SET_1(listOf(Item(Items.BLACK_CAVALIER_2643), Item(Items.GNOME_SCARF_9470), Item(Items.ELEGANT_SHIRT_10756), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.MINING_CAPE_T_9793))),
        SET_2(listOf(Item(Items.BLACK_CAVALIER_2643), Item(Items.AMULET_OF_FURY_6585), Item(Items.ELEGANT_SHIRT_10750), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.MINING_CAPE_T_9793))),
        SET_3(listOf(Item(Items.GNOME_GOGGLES_9472), Item(Items.GNOME_SCARF_9470), Item(Items.ELEGANT_SHIRT_10750), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.SLAYER_CAPE_9786))),
        SET_4(listOf(Item(Items.TAN_CAVALIER_2639), Item(Items.AMULET_OF_FURY_6585), Item(Items.ELEGANT_SHIRT_10752), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.SLAYER_CAPE_9786))),
        SET_5(listOf(Item(Items.TAN_CAVALIER_2639), Item(Items.GNOME_SCARF_9470), Item(Items.ELEGANT_SHIRT_10750), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.FLETCHING_CAPE_T_9784))),
        SET_6(listOf(Item(Items.TAN_CAVALIER_2639), Item(Items.AMULET_OF_FURY_6585), Item(Items.ELEGANT_SHIRT_10750), Item(Items.FLARED_TROUSERS_10394), Item(Items.BOOTS_OF_LIGHTNESS_88), Item(Items.FLETCHING_CAPE_T_9784)));

    }

    private var bots = 0
    private var lobstopper = false
    var overlay: ScriptAPI.BottingOverlay?= null
    var fishCounter = 0

    private var state = State.INIT
    private var tick = 0
    override fun tick() {
        when(state){

            State.INIT -> {
                overlay = scriptAPI.getOverlay()
                overlay!!.init()
                overlay!!.setTitle("Fishing")
                overlay!!.setTaskLabel("Lobs Caught:")
                overlay!!.setAmount(0)
                state = State.FIND_SPOT
            }


            State.BANKING -> {
                fishCounter += bot.inventory.getAmount(Items.RAW_LOBSTER_377)
                scriptAPI.bankItem(Items.RAW_LOBSTER_377)
                state = State.IDLE
            }


            State.FISHING -> {
                bot.interfaceManager.close()
                val spot = scriptAPI.getNearestNode(333, false)
                if(spot == null){
                    state = State.IDLE
                } else {
                    InteractionListeners.run(spot.id, IntType.NPC,"cage",bot,spot)
                }
                if(bot.inventory.isFull){
                    state = State.FIND_BANK
                }
                overlay!!.setAmount(fishCounter + bot.inventory.getAmount(Items.RAW_LOBSTER_377))
            }

            State.IDLE -> {
                if (Random.nextBoolean()){
                    state = State.FIND_SPOT
                }
                else if(myCounter++ >= RandomFunction.random(1,25)){
                    state = State.FIND_SPOT
                }
            }

            State.FIND_SPOT -> {
                val spot = scriptAPI.getNearestNode(333, false)
                if (spot != null) {
                    bot.walkingQueue.reset()
                    state = State.FISHING
                } else {
                    if (bot.location.x < 2837) {
                        scriptAPI.walkTo(Location.create(2837, 3435, 0))
                    } else {
                        scriptAPI.walkTo(Location.create(2854, 3427, 0))
                    }
                }
            }


            State.FIND_BANK -> {
                val bank = scriptAPI.getNearestGameObject(bot.location, 2213)
                class BankingPulse : MovementPulse(bot, bank, DestinationFlag.OBJECT) {
                    override fun pulse(): Boolean {
                        bot.faceLocation(bank!!.location)
                        state = State.BANKING
                        return true
                    }
                }
                if(bank != null){
                    bot.pulseManager.run(BankingPulse())
                } else {
                    if (bot.location.x > 2837) {
                        Pathfinder.find(bot, Location.create(2837, 3435, 0)).walkValidated(bot)
                    } else if (bot.location.x > 2821) {
                        Pathfinder.find(bot, Location.create(2821, 3435, 0)).walkValidated(bot)
                    } else if (bot.location.x > 2809){
                        Pathfinder.find(bot,Location.create(2809, 3436, 0)).walkValidated(bot)
                    }
                }
            }


            State.TELEPORT_GE -> {
                scriptAPI.teleportToGE()
                state = State.SELL_GE
            }


            State.SELL_GE -> {
                scriptAPI.sellOnGE(Items.RAW_LOBSTER_377)
                state = State.TELE_CATH
            }

            State.TELE_CATH -> {
                if(tick++ == 10) {
                    bot.lock()
                    bot.visualize(ANIMATION, GRAPHICS)
                    bot.impactHandler.disabledTicks = 4
                    val location = Location.create(2819, 3437, 0)
                    GameWorld.Pulser.submit(object : Pulse(4, bot) {
                        override fun pulse(): Boolean {
                            bot.unlock()
                            bot.properties.teleportLocation = location
                            bot.animator.reset()
                            state = State.IDLE
                            return true
                        }
                    })
                }
            }


        }
    }


    init {
        val setUp = RandomFunction.random(Sets.values().size)
        equipment.addAll(Sets.values()[setUp].equipment)
        inventory.add(Item(Items.LOBSTER_POT_301))
        skills[Skills.FISHING] = 40
    }

    enum class State{
        FISHING,
        BANKING,
        FIND_BANK,
        FIND_SPOT,
        TELEPORT_GE,
        SELL_GE,
        TELE_CATH,
        IDLE,
        INIT
    }

    override fun newInstance(): Script {
        if (!lobstopper && bots <= 0) {
            val script = LobsterCatcher()
            script.bot = AIPlayer(bot.startLocation)
            script.state = State.FIND_SPOT
            bots = 1
            return script
        }else if (tick++ == 6000 && lobstopper) {
            tick = 0
            lobstopper = false
        }
        return newInstance()
    }
}
