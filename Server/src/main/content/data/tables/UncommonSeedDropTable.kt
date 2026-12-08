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
class UncommonSeedDropTable : StartupListener {
    override fun startup() {
        if (ServerConstants.USDT_DATA_PATH != null && !File(ServerConstants.USDT_DATA_PATH!!).exists()) {
            log(this.javaClass, Log.ERR, "Can't locate USDT file at " + ServerConstants.USDT_DATA_PATH)
            return
        }
        parse(ServerConstants.USDT_DATA_PATH)
        log(this.javaClass, Log.FINE, "Initialized Uncommon Seed Drop Table from " + ServerConstants.USDT_DATA_PATH)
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
