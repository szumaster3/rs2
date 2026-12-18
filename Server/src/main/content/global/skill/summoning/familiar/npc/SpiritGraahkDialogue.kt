package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.api.sendMessage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import core.game.world.map.Location
import core.game.world.map.zone.impl.WildernessZone
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author Splinter
 * @author Bishop
 */
@Initializable
class SpiritGraahkDialogue : Dialogue {
    constructor()

    constructor(player: Player?) : super(player)

    override fun newInstance(player: Player): Dialogue {
        return SpiritGraahkDialogue(player)
    }

    override fun open(vararg args: Any): Boolean {
        npc = args[0] as NPC
        if (npc !is Familiar) {
            return false
        }
        val fam = npc as Familiar
        if (fam.owner !== player) {
            sendMessage(player, "This is not your familiar.")
            return true
        } else {
            options("Chat", "Teleport")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (buttonId) {
            1 -> {
                val randomIndex = (Math.random() * 4).toInt()
                when (randomIndex) {
                    0 -> {
                        playerl(Chathead.FRIENDLY, "Your spikes are looking particularly spiky today.")
                        stage = 10
                    }

                    1 -> {
                        npcl(Chathead.OLD_DEFAULT, "My spikes hurt, could you pet them for me?")
                        stage = 16
                    }

                    2 -> {
                        npcl(Chathead.OLD_DEFAULT, "Hi!")
                        stage = 17
                    }

                    3 -> {
                        playerl(Chathead.FRIENDLY, "How's your day going?")
                        stage = 24
                    }
                }
            }

            2 -> {
                end()
                if (!WildernessZone.checkTeleport(player, 20)) {
                    sendMessage(player, "You cannot teleport with the Graahk above level 20 wilderness.")
                } else {
                    player.teleporter.send(Location(2786, 3002), TeleportType.NORMAL)
                }
            }

            10 -> {
                npcl(Chathead.OLD_DEFAULT, "Really, you think so?")
                stage++
            }

            11 -> {
                playerl(Chathead.FRIENDLY, "Yes. Most pointy, indeed.")
                stage++
            }

            12 -> {
                npcl(Chathead.OLD_DEFAULT, "That's really kind of you to say. I was going to spike you but I won't now...")
                stage++
            }

            13 -> {
                playerl(Chathead.FRIENDLY, "Thanks?")
                stage++
            }

            14 -> {
                npcl(Chathead.OLD_DEFAULT, "...I'll do it later instead.")
                stage++
            }

            15 -> {
                playerl(Chathead.FRIENDLY, "*sigh!*")
                stage = END_DIALOGUE
            }

            16 -> {
                playerl(Chathead.FRIENDLY, "Aww, of course I can I'll just... Oww! I think you drew blood that time.")
                stage = END_DIALOGUE
            }

            17 -> {
                playerl(Chathead.FRIENDLY, "Hello. Are you going to spike me again?")
                stage++
            }

            18 -> {
                npcl(Chathead.OLD_DEFAULT, "No, I got a present to apologise for last time.")
                stage++
            }

            19 -> {
                playerl(Chathead.FRIENDLY, "That's really sweet, thank you.")
                stage++
            }

            20 -> {
                npcl(Chathead.OLD_DEFAULT, "Here you go, it's a special cushion to make you comfortable.")
                stage++
            }

            21 -> {
                playerl(Chathead.FRIENDLY, "It's made of spikes!")
                stage++
            }

            22 -> {
                npcl(Chathead.OLD_DEFAULT, "Yes, but they're therapeutic spikes.")
                stage++
            }

            23 -> {
                playerl(Chathead.FRIENDLY, "...")
                stage = END_DIALOGUE
            }

            24 -> {
                npcl(Chathead.OLD_DEFAULT, "It's great! Actually I've got something to show you!")
                stage++
            }

            25 -> {
                playerl(Chathead.FRIENDLY, "Oh? What's that?")
                stage++
            }

            26 -> {
                npcl(Chathead.OLD_DEFAULT, "You'll need to get closer!")
                stage++
            }

            27 -> {
                playerl(Chathead.FRIENDLY, "I can't see anything...")
                stage++
            }

            28 -> {
                npcl(Chathead.OLD_DEFAULT, "It's really small - even closer.")
                stage++
            }

            29 -> {
                playerl(Chathead.FRIENDLY, "Oww! I'm going to have your spikes trimmed!")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_GRAAHK_7363, NPCs.LORE_GRAAHK_COMBAT_7364)
    }
}