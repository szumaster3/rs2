package core.game.system.command.sets

import core.plugin.Initializable
import core.game.bots.GeneralBotCreator
import core.game.bots.PlayerScripts
import core.game.bots.Script
import core.game.system.command.Privilege
import core.game.world.GameWorld
import core.tools.colorize

@Initializable
class BottingCommandSet : CommandSet(Privilege.STANDARD) {
    override fun defineCommands() {

        if (GameWorld.settings?.enabled_botting != true) {
            return
        }

        define("scripts"){player, _ ->
            if(GameWorld.settings?.enabled_botting != true){
                player.sendChat("I just tried to do something silly!")
                return@define
            }
            if(!player.getAttribute("botting:warning_shown",false)){
                player.dialogueInterpreter.sendDialogue(colorize("%RWARNING: Running a bot script will permanently remove you"), colorize("%Rfrom the highscores."))
                player.dialogueInterpreter.addAction { player, buttonId -> player.setAttribute("/save:botting:warning_shown",true) }
                return@define
            }
            player.sendMessage("Available bot scripts:")
            for (script in PlayerScripts.identifierMap.values.sortedBy { it.identifier }) {
                player.sendMessage("${script.name}: ::script ${script.identifier}")
                script.description.forEach { player.sendMessage(it) }
            }
        }
        define("script") { player, args ->
            if(GameWorld.settings?.enabled_botting != true){
                player.sendChat("I just tried to do something very silly!")
                return@define
            }
            if(!player.getAttribute("botting:warning_shown",false)){
                player.dialogueInterpreter.sendDialogue(colorize("%RWARNING: Running a bot script will permanently remove you from the highscores."))
                player.dialogueInterpreter.addAction { player, buttonId -> player.setAttribute("/save:botting:warning_shown",true) }
                return@define
            }
            if(args.size < 2){
                reject(player,"Usage: ::script identifier")
                return@define
            }
            val identifier = args[1]
            val script = PlayerScripts.identifierMap[identifier]
            if(script == null){
                reject(player,"Invalid script identifier")
                return@define
            }
            player.interfaceManager.close()
            GeneralBotCreator(script.clazz.getDeclaredConstructor().newInstance() as Script,player,true)
            player.sendMessage(colorize("%RStarting script..."))
            player.sendMessage(colorize("%RTo stop the script, do ::stopscript or log out."))

        }
        define("stopscript") { player, _ ->
            val pulse: GeneralBotCreator.BotScriptPulse? = player.getAttribute("botting:script",null)
            pulse?.stop()
            player.interfaceManager.closeOverlay()
        }
    }
}
