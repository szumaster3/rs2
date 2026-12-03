package core.game.world.objectparser

import core.ServerConstants
import core.api.StartupListener
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.build.LandscapeParser
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ObjectParser : StartupListener {

    fun parseObjects() {
        if (ServerConstants.OBJECT_PARSER_PATH == null) return
        val f = File(ServerConstants.OBJECT_PARSER_PATH)
        if (!f.exists()) {
            return
        }

        try {
            val factory = DocumentBuilderFactory.newInstance()
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(f)

            val parseList = doc.getElementsByTagName("ObjectAction")

            for (i in 0 until parseList.length) {
                val parseNode = parseList.item(i)
                if (parseNode.nodeType == Node.ELEMENT_NODE) {
                    val parseElement = parseNode as Element
                    val type = parseElement.getAttribute("mode")
                    when (type) {
                        "add" -> {
                            val id = parseElement.getAttribute("id").toInt()
                            val x = parseElement.getAttribute("x").toInt()
                            val y = parseElement.getAttribute("y").toInt()
                            val z = parseElement.getAttribute("z").toInt()
                            var objType = 10
                            if (parseElement.hasAttribute("type")) {
                                objType = parseElement.getAttribute("type").toInt()
                            }
                            val direction = when (parseElement.getAttribute("direction")) {
                                "nw" -> Direction.NORTH_WEST
                                "ne" -> Direction.NORTH_EAST
                                "w" -> Direction.WEST
                                "e" -> Direction.EAST
                                "sw" -> Direction.SOUTH_WEST
                                "s" -> Direction.SOUTH
                                "se" -> Direction.SOUTH_EAST
                                else -> Direction.NORTH
                            }
                            LandscapeParser.addScenery(Scenery(id, x, y, z, objType, direction.toSceneryRotation()))
                        }
                        "remove" -> {
                            val id = parseElement.getAttribute("id").toInt()
                            val x = parseElement.getAttribute("x").toInt()
                            val y = parseElement.getAttribute("y").toInt()
                            val z = parseElement.getAttribute("z").toInt()
                            var objType = 10
                            if (parseElement.hasAttribute("type")) {
                                objType = parseElement.getAttribute("type").toInt()
                            }
                            LandscapeParser.removeScenery(Scenery(id, x, y, z, objType, 0))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun startup() {
        parseObjects()
    }
}
