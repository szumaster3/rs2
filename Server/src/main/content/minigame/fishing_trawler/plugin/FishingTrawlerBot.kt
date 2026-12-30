package content.minigame.fishing_trawler.plugin

import core.api.getWorldTicks
import core.game.bots.AIPBuilder
import core.game.bots.AIPlayer
import core.game.bots.GeneralBotCreator
import core.game.bots.Script
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items

/**
 * Simulates a Fishing Trawler crew member using the regular boat interactions.
 */
class FishingTrawlerBot : Script() {
    private var nextAction = 0

    override fun tick() {
        val session = bot.getAttribute<FishingTrawlerSession?>("ft-session", null)
        if (session == null || !session.isActive || bot !in session.players) {
            running = false
            return
        }
        session.releaseLeakTarget(bot)
        if (getWorldTicks() < nextAction || bot.walkingQueue.isMoving || bot.locks.isInteractionLocked()) return
        nextAction = getWorldTicks() + RandomFunction.random(2, 5)

        // One crew member prioritizes the net; another takes over if their rope runs out.
        if (session.isNetWorker(bot)) {
            val net = session.findNet(bot)
            if (net != null && (session.netRipped || session.waterAmount < 40 && session.getLeakingHoles() == 0)) {
                if (bot.location.z != net.location.z) {
                    climb(session, net.location.z > bot.location.z)
                } else if (session.netRipped) {
                    scriptAPI.interact(bot, net, "inspect")
                }
                return
            }
        }

        if (bot.location.z != 0) {
            climb(session, false)
            return
        }

        val fullBucket = bot.inventory.getItem(Item(Items.BAILING_BUCKET_585))
        val bucket = bot.inventory.getItem(Item(Items.BAILING_BUCKET_583))
        // In an emergency, remove water before travelling to another leak.
        if (session.waterAmount >= 100 && bucket != null) {
            scriptAPI.interact(bot, bucket, "bail-with")
            return
        }
        if (session.waterAmount >= 100 && fullBucket != null) {
            scriptAPI.interact(bot, fullBucket, "empty")
            return
        }
        if (bot.inventory.contains(Items.SWAMP_PASTE_1941, 1)) {
            val leak = session.claimLeak(bot)
            if (leak != null) {
                scriptAPI.interact(bot, leak, "fill")
                return
            }
        }
        if (fullBucket != null) {
            scriptAPI.interact(bot, fullBucket, "empty")
        } else if (session.waterAmount > 0 && bucket != null) {
            scriptAPI.interact(bot, bucket, "bail-with")
        }
    }

    private fun climb(session: FishingTrawlerSession, up: Boolean) {
        val ladder = session.findLadder(bot, up) ?: return
        scriptAPI.interact(bot, ladder, if (up) "climb-up" else "climb-down")
    }

    override fun newInstance(): Script = FishingTrawlerBot()

    companion object {
        const val CREW_SIZE = 5

        fun spawn(location: Location): AIPlayer {
            val bot = AIPBuilder.create(location)
            bot.isHighPriority = true
            val script = FishingTrawlerBot()
            script.skills[Skills.FISHING] = RandomFunction.random(15, 100)
            script.skills[Skills.CRAFTING] = RandomFunction.random(15, 100)
            script.inventory.add(Item(Items.SWAMP_PASTE_1941, 150))
            repeat(10) { script.inventory.add(Item(Items.ROPE_954)) }
            script.inventory.add(Item(Items.BAILING_BUCKET_583))
            GeneralBotCreator(script, bot)
            return bot
        }
    }
}
