package content.global.skill.summoning.familiar.dialogue.spirit

import core.api.inEquipment
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Spirit Guthatrice familiar dialogue.
 */
@Initializable
class SpiritGuthatriceDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = SpiritGuthatriceDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (inEquipment(player, Items.MIRROR_SHIELD_4156, 1)) {
            npcl(Chathead.OLD_NORMAL, "You know, I'm sensing some trust issues here.")
            stage = 0
            branch = 0
            return true
        }

        branch = (Math.random() * 4).toInt()
        stage = when (branch) {
            0 -> 11
            1 -> 15
            2 -> 23
            3 -> 27
            else -> 11
        }

        when (branch) {
            0 -> npcl(Chathead.OLD_NORMAL, "Is this what you do for fun?")
            1 -> playerl(Chathead.FRIENDLY, "You know, I think I might train as a hypnotist.")
            2 -> npcl(Chathead.OLD_NORMAL, "Come on, let's have a staring contest!")
            3 -> npcl(Chathead.OLD_NORMAL, "You know, sometimes I don't think we're good friends.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "I'm not sure I know what you are talking about."); stage++ }
                    1 -> { npcl(Chathead.OLD_NORMAL, "What are you holding?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "A mirror shield."); stage++ }
                    3 -> { npcl(Chathead.OLD_NORMAL, "And what do those do?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Mumblemumble..."); stage++ }
                    5 -> { npcl(Chathead.OLD_NORMAL, "What was that?"); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "It protects me from your gaze attack."); stage++ }
                    7 -> { npcl(Chathead.OLD_NORMAL, "See! Why would you need one unless you didn't trust me?"); stage++ }
                    8 -> { playerl(Chathead.FRIENDLY, "Who keeps demanding that we stop and have staring contests?"); stage++ }
                    9 -> { npcl(Chathead.OLD_NORMAL, "How about we drop this and call it even?"); stage++ }
                    10 -> { playerl(Chathead.FRIENDLY, "Fine by me."); stage = END_DIALOGUE }
                    11 -> { npcl(Chathead.HALF_ASKING, "Is this what you do for fun?"); stage++ }
                    12 -> { playerl(Chathead.FRIENDLY, "Sometimes. Why, what do you do for fun?"); stage++ }
                    13 -> { npcl(Chathead.FRIENDLY, "I find things and glare at them until they die!"); stage++ }
                    14 -> { playerl(Chathead.FRIENDLY, "Well...everyone needs a hobby, I suppose."); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    15 -> { playerl(Chathead.FRIENDLY, "You know, I think I might train as a hypnotist."); stage++ }
                    16 -> { playerl(Chathead.HALF_ASKING, "Isn't that an odd profession for a cockatrice?"); stage++ }
                    17 -> { npcl(Chathead.FRIENDLY, "Not at all! I've already been practicing!"); stage++ }
                    18 -> { playerl(Chathead.FRIENDLY, "Oh, really? How is that going?"); stage++ }
                    19 -> { npcl(Chathead.FRIENDLY, "Not good. I tell them to look in my eyes and that they are feeling sleepy."); stage++ }
                    20 -> { playerl(Chathead.FRIENDLY, "I think I can see where this is headed."); stage++ }
                    21 -> { npcl(Chathead.FRIENDLY, "And then they just lie there and stop moving."); stage++ }
                    22 -> { playerl(Chathead.FRIENDLY, "I hate being right sometimes."); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    23 -> { npcl(Chathead.FRIENDLY, "Come on, let's have a staring contest!"); stage++ }
                    24 -> { playerl(Chathead.FRIENDLY, "You win!"); stage++ }
                    25 -> { npcl(Chathead.FRIENDLY, "Yay! I win again!"); stage++ }
                    26 -> { playerl(Chathead.FRIENDLY, "Oh, it's no contest alright."); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    27 -> { npcl(Chathead.FRIENDLY, "You know, sometimes I don't think we're good friends."); stage++ }
                    28 -> { playerl(Chathead.HALF_ASKING, "What do you mean?"); stage++ }
                    29 -> { npcl(Chathead.FRIENDLY, "Well, you never make eye contact with me for a start."); stage++ }
                    30 -> { playerl(Chathead.HALF_ASKING, "What happened the last time someone made eye contact with you?"); stage++ }
                    31 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh, I petrified them really good! Ooooh, okay, point taken."); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SPIRIT_GUTHATRICE_6877, NPCs.SPIRIT_GUTHATRICE_6878)
}