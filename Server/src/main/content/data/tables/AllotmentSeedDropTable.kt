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
 * @author Von Hresvelg
 */
class AllotmentSeedDropTable : StartupListener {
    override fun startup() {
        if (ServerConstants.ASDT_DATA_PATH != null && !File(ServerConstants.ASDT_DATA_PATH!!).exists()) {
            log(this.javaClass, Log.ERR, "Can't locate ASDT file at " + ServerConstants.ASDT_DATA_PATH)
            return
        }

        parse(ServerConstants.ASDT_DATA_PATH)

        log(this.javaClass, Log.FINE, "Initialized Allotment Seed Drop Table from " + ServerConstants.ASDT_DATA_PATH)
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
