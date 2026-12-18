package core.game.system.command.sets

import core.api.getVarp
import core.api.setVarp
import core.game.system.command.Privilege
import core.plugin.Initializable

@Initializable
class MinigameCommandSet : CommandSet(Privilege.ADMIN) {

    override fun defineCommands() {
        /*
         * Command for adding 500 Pest Control points to the player.
         */

        define(
            name = "addpcpoints",
            privilege = Privilege.ADMIN,
            usage = "::addpcpoints",
            description = "Adds 500 Pest Control points.",
        ) { player, _ ->
            player.savedData.activityData.pestControlPoints += 500
            notify(player, "You have been given 500 Pest Control points.")
        }


        /*
         * Command for adding 500,000 Mobilising Armies reward credits.
         */

        define(
            name = "addmacredits",
            privilege = Privilege.ADMIN,
            usage = "::addmacredits",
            description = "Adds 500 000 Mobilising Armies reward credits.",
        ) { player, _ ->
            val credits = getVarp(player, 1448)
            setVarp(player, 1448, credits + 500000, true)
            notify(player, "You have been given 500 000 Mobilising Armies reward credits.")
        }
    }
}
