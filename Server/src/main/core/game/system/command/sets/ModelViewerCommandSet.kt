package core.game.system.command.sets

import content.global.plugins.iface.BookInterface
import content.global.plugins.iface.BookLine
import content.global.plugins.iface.Page
import content.global.plugins.iface.PageSet
import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.Player
import core.game.system.command.Privilege
import core.plugin.Initializable

@Initializable
class ModelViewerCommandSet : CommandSet(Privilege.ADMIN) {

    companion object {
        const val DEF_BOOK = 10216
        const val TITLE = "Model Viewer"
        const val ATTRIBUTE_MODEL_NUMBER = "modelNumber"
        const val ATTRIBUTE_ZOOM = "modelZoom"
        const val ATTRIBUTE_PITCH = "modelPitch"
        const val ATTRIBUTE_YAW = "modelYaw"

        private const val LEFT_MODEL_SLOT = 6
        private const val RIGHT_MODEL_SLOT = 21
        private const val LEFT_FACE_SLOT = 4
        private const val RIGHT_FACE_SLOT = 15

        private val buttonAdjustments = mapOf(
            114 to (ATTRIBUTE_ZOOM to -100),
            116 to (ATTRIBUTE_PITCH to -100),
            118 to (ATTRIBUTE_YAW to -100),
            122 to (ATTRIBUTE_MODEL_NUMBER to -1),
            124 to (ATTRIBUTE_MODEL_NUMBER to -10),
            126 to (ATTRIBUTE_MODEL_NUMBER to -100),
            128 to (ATTRIBUTE_MODEL_NUMBER to -1000),
            144 to (ATTRIBUTE_ZOOM to 100),
            146 to (ATTRIBUTE_PITCH to 100),
            148 to (ATTRIBUTE_YAW to 100),
            152 to (ATTRIBUTE_MODEL_NUMBER to 1),
            154 to (ATTRIBUTE_MODEL_NUMBER to 10),
            156 to (ATTRIBUTE_MODEL_NUMBER to 100),
            158 to (ATTRIBUTE_MODEL_NUMBER to 1000),
        )

        private val buttonLabels = mapOf(
            114 to "-100 zoom", 116 to "-100 pitch", 118 to "-100 yaw",
            122 to "-1", 124 to "-10", 126 to "-100", 128 to "-1000",
            144 to "+100 zoom", 146 to "+100 pitch", 148 to "+100 yaw",
            152 to "+1", 154 to "+10", 156 to "+100", 158 to "+1000"
        )

        @Suppress("UNUSED_PARAMETER")
        private fun display(player: Player, pageNum: Int, buttonID: Int): Boolean {
            buttonAdjustments[buttonID]?.let { (attr, delta) ->
                val current = getAttribute(player, attr, if (attr == ATTRIBUTE_ZOOM) 700 else if (attr == ATTRIBUTE_MODEL_NUMBER) DEF_BOOK else 0)
                val newValue = current + delta

                if (attr == ATTRIBUTE_PITCH && newValue < 0) {
                    setAttribute(player, attr, 0)
                    player.debug("Not possible.")
                } else {
                    setAttribute(player, attr, newValue)
                }
            }

            val modelNo = getAttribute(player, ATTRIBUTE_MODEL_NUMBER, DEF_BOOK)
            val zoom = getAttribute(player, ATTRIBUTE_ZOOM, 700)
            val pitch = getAttribute(player, ATTRIBUTE_PITCH, 0)
            val yaw = getAttribute(player, ATTRIBUTE_YAW, 0)

            val type = BookInterface.Type.INDEXED
            val leftLines = arrayOf(
                BookLine("No: $modelNo", BookInterface.textLineId(type, 0)),
                BookLine("Zoom: $zoom  Pitch: $pitch  Yaw: $yaw", BookInterface.textLineId(type, 1)),
            ) + buttonLabels.filterKeys { it < 130 }.map { (id, label) -> BookLine(label, id) }
            val rightLines = arrayOf(
                BookLine("No: ${modelNo + 1}", BookInterface.textLineId(type, 15)),
            ) + buttonLabels.filterKeys { it >= 130 }.map { (id, label) -> BookLine(label, id) }

            BookInterface.pageSetup(
                player,
                type.interfaceId,
                TITLE,
                arrayOf(PageSet(Page(*leftLines), Page(*rightLines))),
                hasPagination = false,
                showPageNumbers = false,
            )
            BookInterface.setModelOnPage(player, modelNo, 0, zoom, pitch, yaw, slot = LEFT_MODEL_SLOT)
            BookInterface.setModelOnPage(player, modelNo + 1, 0, zoom, pitch, yaw, slot = RIGHT_MODEL_SLOT)

            return true
        }

        private const val FEMALE_NPC_ID = 5

        private val EXPRESSIONS = enumValues<FaceAnim>()
            .filterNot { it.name.startsWith("OLD_") }
            .filterNot { it.name.startsWith("CHILD_") }
            .filterNot { it.name.startsWith("NEW_") }
            .toTypedArray()

        private val CONTENTS: Array<PageSet> = EXPRESSIONS.map { anim ->
            PageSet(
                Page(BookLine("${anim.animationId} | ${anim.name.lowercase()}", BookInterface.textLineId(BookInterface.Type.SHORT, 10))),
                Page(BookLine("NPC: $FEMALE_NPC_ID", BookInterface.textLineId(BookInterface.Type.SHORT, 21))),
            )
        }.toTypedArray()

        private fun show(player: Player, pageNum: Int, npcId: Int): Boolean {
            BookInterface.pageSetup(player, BookInterface.FANCY_BOOK_3_49, "Face expressions", CONTENTS)

            val anim = EXPRESSIONS.getOrNull(pageNum)
            if (anim != null) {
                BookInterface.setNpcOnPage(
                    player,
                    pageNum,
                    npcId,
                    anim.animationId,
                    zoom = 1200,
                    slot = LEFT_FACE_SLOT,
                )
                BookInterface.setNpcOnPage(
                    player,
                    pageNum,
                    FEMALE_NPC_ID,
                    anim.animationId,
                    zoom = 1200,
                    slot = RIGHT_FACE_SLOT,
                )
            }

            return true
        }
    }

    override fun defineCommands() {
        /*
         * Command to view raw models.
         */

        define(
            name = "models",
            privilege = Privilege.ADMIN,
            usage = "::models",
            description = "Opens the interface for viewing models.",
        ) { player, args ->
            if (args.size != 1) {
                reject(player, "Usage: ::models")
                return@define
            }
            BookInterface.openBook(player, BookInterface.FANCY_BOOK_2_27, ::display)
        }

        /*
         * Command to view NPC facial expressions.
         */

        define(
            name = "faceanim",
            privilege = Privilege.ADMIN,
            usage = "::faceanim <npcId>",
            description = "Opens the interface for viewing NPC facial expressions.",
        ) { player, args ->
            if (args.size != 2) {
                reject(player, "Usage: ::faceanim npcId")
                return@define
            }

            val id = args[1].toIntOrNull()
            if (id == null) {
                reject(player, "0-8590")
                return@define
            }

            BookInterface.openBook(player, BookInterface.FANCY_BOOK_3_49) { reader, page, _ ->
                show(reader, page, id)
            }
        }

        /*
         * Command for visualizing chathead animations.
         */

        define(
            name = "expression",
            privilege = Privilege.ADMIN,
            usage = "::expression id",
            description = "Visualizes chathead animations from ID.",
        ) { player, args ->
            if (args.size != 2) {
                reject(player, "Usage: ::expression id")
            }
            val id = args[1].toIntOrNull() ?: 9804
            player.dialogueInterpreter.sendDialogues(player, id, "Expression ID: $id")
        }

    }
}
