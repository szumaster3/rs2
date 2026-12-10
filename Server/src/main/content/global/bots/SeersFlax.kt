package content.global.bots

import content.global.skill.crafting.CraftingDefinition
import content.global.skill.crafting.SpinningPlugin
import core.api.walkTo
import core.game.bots.*
import core.game.interaction.DestinationFlag
import core.game.interaction.MovementPulse
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import shared.consts.Items

@PlayerCompatible
@ScriptName("Seers' Village Flax Spinning")
@ScriptDescription("Pick flax and spin it into string. Start in the flax field near Seers' Village.")
@ScriptIdentifier("seers_flax")
class SeersFlax : Script(){
    val waypoint1 = Location(2730, 3460, 0) // South of Seers' Village
    val waypoint2 = Location(2737, 3441, 0)  // Outside flax field
    var state = State.PICKING
    var stage = 0
    var doorOpen = false
    override fun tick() {

        when(state){
            State.PICKING -> {
                if (bot.inventory.freeSlots() == 0) {
                    state = State.TO_SPINNER
                    return
                }

                val flax = scriptAPI.getNearestNode("Flax", true)
                scriptAPI.interact(bot, flax, "Pick")
            }

            State.TO_SPINNER -> {
                if (stage == 0 && walkTo(bot, Location.create(2736, 3442, 0), near = false)) {
                    stage++
                }
                when(bot.location){
                    Location.create(2736, 3442, 0) -> walkTo(bot, Location.create(2722, 3456, 0), near = true)
                    Location.create(2722, 3456, 0) -> walkTo(bot, Location.create(2716, 3472, 0), near = true)
                    Location.create(2716, 3472, 0) -> {
                        val door = scriptAPI.getNearestNode(25819,true)
                        if(door != null && door.location?.withinDistance(bot.location,2)!!){
                            door.interaction?.handle(bot, door.interaction[0])
                            doorOpen = true
                        } else {
                            val ladder = scriptAPI.getNearestNode(25938,true)
                            ladder?.interaction?.handle(bot,ladder.interaction[0])                        }
                    }
                    Location.create(2714, 3470, 1) -> {
                        val spinner = scriptAPI.getNearestNode(25824,true) ?: return
                        bot.faceLocation(spinner?.location)
                        bot.pulseManager.run(object: MovementPulse(bot,spinner, DestinationFlag.OBJECT){
                            override fun pulse(): Boolean {
                                bot.faceLocation(spinner?.location)
                                state = State.SPINNING.also { stage = 0; doorOpen = false }
                                return true
                            }
                        })
                    }
                }
            }

            State.SPINNING -> {
                val amount = bot.inventory.getAmount(Items.FLAX_1779)
                if (amount > 0) {
                    val wheel = scriptAPI.getNearestNode("Spinning wheel", true) as? Scenery ?: return
                    SpinningPlugin().handleSpinning(bot, CraftingDefinition.Spinning.FLAX, wheel, amount)
                    return
                }
                state = State.FIND_BANK
            }

            State.FIND_BANK -> {
                when(bot.location){
                    Location.create(2711, 3471, 1) -> {
                        val ladder = scriptAPI.getNearestNode(25939,true) ?: return
                        ladder.interaction?.handle(bot,ladder.interaction[0])
                    }
                    Location.create(2714, 3470, 0) -> walkTo(bot, Location.create(2715, 3472, 0), near = true)
                    Location.create(2715, 3472, 0) -> {
                        val door = scriptAPI.getNearestNode(25819,true)
                        if(door != null && door.location?.withinDistance(bot.location,2)!!){
                            door.interaction?.handle(bot, door.interaction[0])
                            doorOpen = true
                        } else {
                            walkTo(bot, Location.create(2726, 3481, 0), near = true)
                        }
                    }
                    Location.create(2726, 3481, 0) -> walkTo(bot, Location.create(2724, 3491, 0), near = true)
                    Location.create(2724, 3491, 0) -> state = State.BANKING
                }
            }

            State.BANKING -> {
                val bank = scriptAPI.getNearestNode(25808,true)
                if(bank != null)
                    bot.pulseManager.run(object: MovementPulse(bot,bank, DestinationFlag.OBJECT){
                        override fun pulse(): Boolean {
                            bot.faceLocation(bank.location)
                            scriptAPI.bankItem(Items.BOW_STRING_1777)
                            if(bot.bank.getAmount(Items.BOW_STRING_1777) > 500){
                                state = State.TELE_GE
                                return true
                            }
                            state = State.RETURN_TO_FLAX
                            return true
                        }
                    })
            }

            State.RETURN_TO_FLAX -> {
                val flax = scriptAPI.getNearestNode("Flax", true)
                if (flax != null) {
                    state = State.PICKING
                } else if (bot.location.withinMaxnormDistance(waypoint1, 5)) {
                    walkTo(bot, waypoint2, near = true)
                } else {
                    walkTo(bot, waypoint1, near = true)
                }
            }

            State.TELE_GE -> {
                scriptAPI.teleportToGE()
                state = State.SELL_GE
            }

            State.SELL_GE -> {
                scriptAPI.sellOnGE(Items.BOW_STRING_1777)
                state = State.TELE_CAMELOT
            }

            State.TELE_CAMELOT -> {
                scriptAPI.teleport(Location.create(2756, 3478, 0))
                state = State.RETURN_TO_FLAX
            }

        }
    }

    enum class State {
        PICKING,
        SPINNING,
        TO_SPINNER,
        FIND_BANK,
        BANKING,
        TELE_GE,
        SELL_GE,
        RETURN_TO_FLAX,
        TELE_CAMELOT
    }

    init {
        skills[Skills.CRAFTING] = 10
    }

    override fun newInstance(): Script {
        val script = SeersFlax()
        script.bot = SkillingBotAssembler().produce(SkillingBotAssembler.Wealth.POOR,bot.startLocation)
        return script
    }
}