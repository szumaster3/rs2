package content.data.tables

import core.ServerConstants
import core.api.StartupListener
import core.api.log
import core.game.node.entity.Entity
import core.game.node.item.Item
import core.tools.Log
import java.io.File
import javax.xml.parsers.DocumentBuilder
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.parsers.ParserConfigurationException

/**
 * @author Ceikry
 */
class RareDropTable : StartupListener {
    override fun startup() {
        if (ServerConstants.RDT_DATA_PATH != null && !File(ServerConstants.RDT_DATA_PATH!!).exists()) {
            log(this::class.java, Log.ERR, "Can't locate RDT file at " + ServerConstants.RDT_DATA_PATH)
            return
        }
        parse(ServerConstants.RDT_DATA_PATH)
        log(this::class.java, Log.FINE, "Initialized Rare Drop Table from " + ServerConstants.RDT_DATA_PATH)
    }

    companion object {
        private val TABLE = SpecialDropTable()

        var factory: DocumentBuilderFactory = DocumentBuilderFactory.newInstance()
        var builder: DocumentBuilder? = null

        init {
            try {
                builder = factory.newDocumentBuilder()
            } catch (e: ParserConfigurationException) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun parse(file: String?) {
            try {
                TABLE.parse(builder!!, file)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun retrieve(receiver: Entity?): Item? = TABLE.roll(receiver).getOrNull(0)
    }
}
