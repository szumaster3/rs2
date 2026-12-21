package content.global.skill.construction.decoration.skillhall

import content.global.skill.construction.decoration.skillhall.dialogue.*
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Scenery

class HeadPlugin : InteractionListener {
    override fun defineListeners() {
        on(Scenery.CRAWLING_HAND_13481, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, CrawlingHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.COCKATRICE_HEAD_13482, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, CockatriceHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.BASILISK_HEAD_13483, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, BasiliskHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.KURASK_HEAD_13484, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, KuraskHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.ABYSSAL_DEMON_HEAD_13485, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, AbyssalHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.KBD_HEADS_13486, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, KBDHeadDialogue(), node.asScenery())
            return@on true
        }

        on(Scenery.KQ_HEAD_13487, IntType.SCENERY, "talk-to") { player, node ->
            openDialogue(player, KalphiteHeadDialogue(), node.asScenery())
            return@on true
        }
    }
}
