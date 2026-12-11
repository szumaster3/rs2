package content.global.skill.cooking.brewing

import content.global.skill.cooking.cookables.MatureBrews
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * @author GregF, Makar, Bishop
 */
class FermentingVat(var player: Player, private val brewingVat: BrewingVat, var theStuff: Boolean, var nextBrew: Long, var stage: BrewingStage, var brewingItem: BrewProduct?) {

    private var barrelItem: BrewProduct? = null

    constructor(player: Player, brewingVat: BrewingVat) : this(player, brewingVat, false, 0, BrewingStage.EMPTY, null)

    /**
     * Restores preparation state from the saved vat varbit, including legacy saves.
     */
    fun syncPreparation() {
        if (stage != BrewingStage.EMPTY && stage != BrewingStage.WATER && stage != BrewingStage.MALT) return
        stage = when (getVarbit(player, brewingVat.varbit)) {
            1 -> BrewingStage.WATER
            2 -> BrewingStage.MALT
            else -> BrewingStage.EMPTY
        }
        if (stage != BrewingStage.MALT) theStuff = false
    }

    fun addWater() {
        if (stage != BrewingStage.EMPTY || getVarbit(player, brewingVat.varbit) != 0) return
        if (!removeItem(player, Item(Items.BUCKET_OF_WATER_1929, 2))) {
            sendDialogue(player, "You need 2 buckets of water.")
            return
        }
        addItemOrDrop(player, Items.BUCKET_1925, 2)
        val animation = Animation(Animations.FARMING_POUR_WATER_2283)
        lock(player, animation.duration)
        animate(player, animation)
        sendMessage(player, "You add some water to the vat.")
        stage = BrewingStage.WATER
        updateVat()
    }

    fun addMalt() {
        if (stage != BrewingStage.WATER) return
        if (!removeItem(player, Item(Items.BARLEY_MALT_6008, 2))) {
            sendDialogue(player, "You need 2 barley malt.")
            return
        }
        val animation = Animation(Animations.FARMING_INGREDIENT_SPRINKLE_2295)
        lock(player, animation.duration * 2 + 2)
        animate(player, animation)
        sendMessage(player, "You add some barley malt to the vat.")
        stage = BrewingStage.MALT
        updateVat()
        queueScript(player, animation.duration + 1, QueueStrength.SOFT) {
            animate(player, animation)
            return@queueScript stopExecuting(player)
        }
    }

    fun addTheStuff() {
        if (stage != BrewingStage.MALT || theStuff) {
            sendMessage(player, "You can't add that to this vat.")
            return
        }
        if (!theStuff && removeItem(player, Item(Items.THE_STUFF_8988, 1))) {
            theStuff = true
            lock(player, Animation(Animations.FARMING_POUR_WATER_2283).duration)
            animate(player, Animation(Animations.FARMING_POUR_WATER_2283))
            sendMessage(player, "You add The Stuff to the mixture in the vat.")
        }
    }

    fun addIngredient(item: Item): Boolean {
        val ingredient = BrewProduct.getBrewable(item.id) ?: return false
        if (getDynLevel(player, Skills.COOKING) < ingredient.requiredLevel) {
            sendDialogue(
                player,
                "You need a Cooking level of at least ${ingredient.requiredLevel} in order to brew ${ingredient.displayName}."
            )
            return false
        }
        val requiredStage = if (ingredient == BrewProduct.CIDER) BrewingStage.EMPTY else BrewingStage.MALT
        if (ingredient == BrewProduct.KELDA_STOUT || stage != requiredStage ||
            (requiredStage == BrewingStage.EMPTY && getVarbit(player, brewingVat.varbit) != 0)) return false
        if (!removeItem(player, Item(item.id, ingredient.ingredientAmount))) {
            sendDialogue(player, "You need ${ingredient.ingredientAmount} ${item.name}.")
            return false
        }
        if (ingredient == BrewProduct.CIDER) addItemOrDrop(player, Items.BUCKET_1925, ingredient.ingredientAmount)

        val animation = Animation(Animations.FARMING_INGREDIENT_SPRINKLE_2295)
        stopWalk(player)
        playAudio(player, Sounds.FILL_VAT_2447)
        animate(player, animation)
        lock(player, animation.duration * ingredient.ingredientAmount + ingredient.ingredientAmount - 1)
        sendMessage(player, "You add some ${item.name} to the vat.")
        brewingItem = ingredient
        stage = BrewingStage.MIXED
        updateVat()
        if (ingredient.ingredientAmount > 1) {
            queueScript(player, animation.duration + 1, QueueStrength.SOFT) { counter ->
                animate(player, animation)
                if (counter + 1 < ingredient.ingredientAmount - 1) delayScript(player, animation.duration + 1)
                else stopExecuting(player)
            }
        }
        return true
    }

    fun addYeast() {
        if (stage != BrewingStage.MIXED || brewingItem == null) return
        if (removeItem(player, Item(Items.ALE_YEAST_5767, 1))) {
            addItemOrDrop(player, Items.EMPTY_POT_1931)

            lock(player, Animation(Animations.FARMING_POUR_WATER_2283).duration)
            animate(player, Animation(Animations.FARMING_INGREDIENT_SPRINKLE_2295))

            sendMessage(player, "You add a pot of ale yeast to the vat.")
            sendMessage(player, "The contents of the vat have begun to ferment.")

            stage = BrewingStage.BREWING1
            nextBrew = System.currentTimeMillis() + (brewCycleTime * 600L) // ticks to ms
            updateVat()
        } else {
            sendMessage(player, "Nothing interesting happens.")
        }
    }

    fun brew(
        forceStep: Boolean = false, forceGood: Boolean = false, forceMature: Boolean = false, forceBad: Boolean = false
    ): Boolean {
        val resp = internalBrew(forceStep, forceGood, forceMature, forceBad)
        updateVat()
        return resp
    }

    fun canBrew(): Boolean {
        return stage == BrewingStage.BREWING1 || stage == BrewingStage.BREWING2
    }

    /**
     * Advances only this vat for each elapsed fermentation cycle.
     */
    fun advanceDue(now: Long) {
        if (canBrew() && nextBrew <= 0L) nextBrew = now + brewCycleTime * 600L
        while (canBrew() && nextBrew <= now) {
            val deadline = nextBrew
            brew()
            nextBrew = if (canBrew()) deadline + brewCycleTime * 600L else 0L
        }
    }

    /**
     * The meat of the brewing mechanic lives in the following internalBrew function
     * No one has clearly documented how this should work
     * Period sources are vague, unaccountable, and/or vary wildly in their claims
     * https://x.com/JagexAsh/status/994867369460813824
     * Ash states that it was challenging to follow when he was trying to do it in OSRS
     *
     * If a good source is uncovered, this section can easily be configured to match it
     *
     * Current config results in the following behavior:
     * Cooking level does not play a factor
     * Chance to advance a step (or go bad) - 20%
     * Chance to go bad when advancing      - 25%
     * Chance to mature (w/o The Stuff)     - 05%
     * Chance to mature (w/ The Stuff)      - 50%
     * Time per cycle (in BrewGrowth.kt)    - 6 hours, or 36000 ticks
     */

    private fun internalBrew(forceStep: Boolean, forceGood: Boolean, forceMature: Boolean, forceBad: Boolean): Boolean {
        nextBrew = System.currentTimeMillis() + (brewCycleTime * 600L) // Ticks to ms
        if (!canBrew()) {
            return false
        }

        // Step advancement check
        if (RandomFunction.random(5) == 0 || forceStep || forceGood || forceMature || forceBad) {
            if ((RandomFunction.random(4) == 0 || forceBad) && !forceGood && !forceMature) {
                stage = BrewingStage.BAD
                return false
            }
            stage = if (stage == BrewingStage.BREWING1) BrewingStage.BREWING2 else BrewingStage.DONE
        }

        // Maturity check
        if (stage == BrewingStage.DONE) {
            sendMessage(player, "Perhaps I should have a look and see if my ${brewingItem!!.displayName} has brewed...")
            val roll = MatureBrews.rollBound(theStuff)
            if ((RandomFunction.random(roll) == 0 || forceMature) && !forceGood) {
                stage = BrewingStage.MATURE
            }
            return false
        }
        return true
    }

    fun turnValve() {
        if (stage == BrewingStage.EMPTY) {
            queueScript(player, 1) {
                sendMessage(player, "Nothing interesting happens.")
                return@queueScript stopExecuting(player)
            }
            return
        }
        if (getVarbit(player, this.brewingVat.varbit + 2) > 0) {
            queueScript(player, 1) {
                sendMessage(player, "The barrel is already full.")
                return@queueScript stopExecuting(player)
            }
            return
        }
        if (stage != BrewingStage.DONE && stage != BrewingStage.MATURE && stage != BrewingStage.BAD) {
            val previousStage = stage
            val previousItem = brewingItem
            val previousDeadline = nextBrew
            sendOptions(player, "Are you sure you want to drain the vat?", "Yes", "No")
            addDialogueAction(player) { _, buttonId ->
                closeDialogue(player)
                if (buttonId == 2 && stage == previousStage && brewingItem == previousItem &&
                    nextBrew == previousDeadline && isBarrelEmpty()) {
                    lock(player, Animation(Animations.HUMAN_GNOME_TACKLE_FAIL_780).duration)
                    animate(player, Animation(Animations.HUMAN_GNOME_TACKLE_FAIL_780))
                    emptyVat()
                    sendMessage(player, "You drain the vat.")
                }
            }
            return
        }
        lock(player, Animation(Animations.HUMAN_GNOME_TACKLE_FAIL_780).duration)
        animate(player, Animation(Animations.HUMAN_GNOME_TACKLE_FAIL_780))

        sendMessage(player, "You turn the valve.")

        if (stage == BrewingStage.MATURE || stage == BrewingStage.DONE) {
            val product = brewingItem ?: return
            rewardXP(player, Skills.COOKING, product.levelXP)
            fillBarrel()
            emptyVat()
            queueScript(player, 2, QueueStrength.SOFT) {
                sendMessage(player, "The barrel now contains 8 pints of ${product.displayName}.")
                return@queueScript stopExecuting(player)
            }
        } else {
            fillBarrel()
            emptyVat()
        }
    }

    private fun emptyVat() {
        brewingItem = null
        theStuff = false
        nextBrew = 0L
        stage = BrewingStage.EMPTY
        updateVat()
    }

    private fun fillBarrel() {
        var varbitValue = 0
        when (stage) {
            BrewingStage.EMPTY -> Unit
            BrewingStage.WATER, BrewingStage.MALT, BrewingStage.MIXED, BrewingStage.BREWING1, BrewingStage.BREWING2 -> {
                varbitValue = 4
            }

            BrewingStage.DONE, BrewingStage.MATURE -> {
                barrelItem = brewingItem
                val barrelAmount = 8

                varbitValue = barrelItem?.barrelVarBitOffset ?: 0

                if (barrelItem != null) {
                    varbitValue += (barrelAmount - 1)
                    if (stage == BrewingStage.MATURE) {
                        varbitValue += 128
                    }
                }
            }

            BrewingStage.BAD -> {
                varbitValue = if (brewingItem == BrewProduct.CIDER) 2 else 1
            }
        }
        setVarbit(player, this.brewingVat.varbit + 2, varbitValue, true)
    }

    fun levelBarrel(container: Int): Boolean {
        var value = getVarbit(player, this.brewingVat.varbit + 2)
        if (value == 0) return false

        // Check for mature bit (128) and strip it for calculations
        val isMature = value >= 128
        val baseValue = if (isMature) value - 128 else value
        var servingsLeft = if (baseValue == 3) 1 else (baseValue % 8) + 1

        val brewProduct = if (value == 3) BrewProduct.KELDA_STOUT
        else if (baseValue in 8..87) BrewProduct.forOrdinalOrNull((baseValue / 8) - 1) ?: return false
        else return false

        val product = brewProduct.productID

        if (container == Items.BEER_GLASS_1919) {
            if (removeItem(player, container)) {
                animate(player, Animation(Animations.FARMING_FILL_GLASS_2285))
                value--
                servingsLeft--
                val productIndex = if (isMature) 2 else 0
                sendMessage(player, "You pour a glass of ${brewProduct.displayName}.")
                addItemOrDrop(player, product[productIndex])
            } else return false
        } else if (brewProduct == BrewProduct.KELDA_STOUT) {
            sendDialogue(player, "You must use a glass to level Kelda Stout.")
            return false
        } else if (container == Items.CALQUAT_KEG_5769) {
            if (removeItem(player, container)) {
                animate(player, Animation(Animations.FARMING_FILL_KEG_2284))
                val servingsToTake = minOf(servingsLeft, 4)
                value -= servingsToTake
                servingsLeft -= servingsToTake
                val filledKeg = CalquatKegDecant.calquatDrinks[brewProduct]!!
                addItemOrDrop(player, CalquatKegDecant.getKegByDose(filledKeg, servingsToTake, isMature))
            } else return false
        } else return false
        if (servingsLeft == 0) {
            sendMessage(player, "The barrel is now empty.")
            value = 0
        }
        setVarbit(player, this.brewingVat.varbit + 2, value, true)
        return servingsLeft != 0
    }

    fun drainBarrel() {
        sendMessage(player, "You drain the barrel.")
        setVarbit(player, this.brewingVat.varbit + 2, 0, true)

    }

    fun isVatEmpty(): Boolean {
        return stage == BrewingStage.EMPTY
    }

    fun isBarrelEmpty(): Boolean {
        return getVarbit(player, (this.brewingVat.varbit + 2)) == 0
    }

    private fun getVatDisplay(): Int {
        return when (stage) {
            BrewingStage.EMPTY -> 0
            BrewingStage.WATER -> 1
            BrewingStage.MALT -> 2
            BrewingStage.MIXED -> brewingItem?.vatVarBitOffset ?: run { 0 }
            BrewingStage.BREWING1 -> (brewingItem?.vatVarBitOffset?.plus(1)) ?: run { 0 }
            BrewingStage.BREWING2 -> (brewingItem?.vatVarBitOffset?.plus(2)) ?: run { 0 }
            BrewingStage.DONE -> (brewingItem?.vatVarBitOffset?.plus(3)) ?: run { 0 }
            BrewingStage.MATURE -> (brewingItem?.vatVarBitOffset?.plus(4)) ?: run { 0 }
            BrewingStage.BAD -> if (brewingItem == BrewProduct.CIDER) 65 else 64
        }
    }

    fun updateVat() {
        setVarbit(player, this.brewingVat.varbit, this.getVatDisplay(), true)
    }

}


enum class BrewingStage {
    EMPTY, WATER, MALT, MIXED, BREWING1, BREWING2, DONE, MATURE, BAD;
}


enum class BrewingVat(val varbit: Int) {
    KELDAGRIM(736), PORT_PHAS(737);

    fun getVat(player: Player): FermentingVat {
        val vat = getOrStartTimer<BrewGrowth>(player)
        return vat.getVat(this, true)
    }

}