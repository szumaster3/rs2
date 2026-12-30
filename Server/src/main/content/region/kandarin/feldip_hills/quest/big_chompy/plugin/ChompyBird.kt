package content.region.kandarin.feldip_hills.quest.big_chompy.plugin

import core.api.*
import core.game.node.entity.player.Player
import core.tools.colorize
import shared.consts.Items

enum class ChompyBird(val id: Int, val kills: Int, val rankName: String) {
    O_BOWMAN(Items.CHOMPY_BIRD_HAT_2978, 30, "an Ogre Bowman"),
    BOWMAN(Items.CHOMPY_BIRD_HAT_2979, 40, "a Bowman"),
    O_YEOMAN(Items.CHOMPY_BIRD_HAT_2980, 50, "an Ogre Yeoman"),
    YEOMAN(Items.CHOMPY_BIRD_HAT_2981, 70, "a Yeoman"),
    O_MARKSMAN(Items.CHOMPY_BIRD_HAT_2982, 95, "an Ogre Marksman"),
    MARKSMAN(Items.CHOMPY_BIRD_HAT_2983, 125, "a Marksman"),
    O_WOODSMAN(Items.CHOMPY_BIRD_HAT_2984, 170, "an Ogre Woodsman"),
    WOODSMAN(Items.CHOMPY_BIRD_HAT_2985, 225, "a Woodsman"),
    O_FORESTER(Items.CHOMPY_BIRD_HAT_2986, 300, "an Ogre Forester"),
    FORESTER(Items.CHOMPY_BIRD_HAT_2987, 400, "a Forester"),
    O_BOWMASTER(Items.CHOMPY_BIRD_HAT_2988, 550, "an Ogre Bowmaster"),
    BOWMASTER(Items.CHOMPY_BIRD_HAT_2989, 700, "a Bowmaster"),
    O_EXPERT(Items.CHOMPY_BIRD_HAT_2990, 1000, "an Ogre Expert"),
    EXPERT(Items.CHOMPY_BIRD_HAT_2991, 1300, "an Expert"),
    O_DA(Items.CHOMPY_BIRD_HAT_2992, 1700, "an Ogre Dragon Archer"),
    DA(Items.CHOMPY_BIRD_HAT_2993, 2250, "a Dragon Archer"),
    EO_DA(Items.CHOMPY_BIRD_HAT_2994, 3000, "an Expert Ogre Dragon Archer"),
    E_DA(Items.CHOMPY_BIRD_HAT_2995, 4000, "an Expert Dragon Archer"),
    ;

    companion object {
        private val hatsByRank = values()
        val killMap = hatsByRank.associateBy { it.kills }

        @JvmStatic
        fun checkForNewRank(player: Player) {
            val kills = getAttribute(player, "chompy-kills", 0)
            val newRank = killMap[kills] ?: return

            sendDialogueLines(
                player,
                colorize("%B*** Congratulations! $kills Chompies! ***"),
                colorize("%R~ You're ${newRank.rankName} ~"),
            )
        }

        @JvmStatic
        fun getApplicableHats(player: Player): List<Int> {
            val kills = getAttribute(player, "chompy-kills", 0)
            val hats = ArrayList<Int>()
            for (hat in hatsByRank) {
                if (hat.kills > kills) break
                if (inInventory(player, hat.id) || inEquipment(player, hat.id) || inBank(player, hat.id)) continue
                hats.add(hat.id)
            }
            return hats
        }
    }
}


