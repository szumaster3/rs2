package core.cache.def.impl

import core.cache.Cache
import core.cache.misc.buffer.ByteBufferUtils
import core.tools.StringUtils
import java.nio.ByteBuffer

class DataMap(val id: Int) {
    @JvmField var keyType = '\u0000'
    @JvmField var valueType = '\u0000'
    @JvmField var defaultString: String? = "null"
    @JvmField var defaultInt = 0
    @JvmField val dataStore = HashMap<Int, Any>()
    fun getInt(key: Int): Int = dataStore[key] as? Int ?: defaultInt

    fun getString(key: Int): String? = dataStore[key] as? String ?: defaultString

    internal fun indexedIntValues(): IntArray = IntArray(dataStore.size) { dataStore.getValue(it) as Int }

    override fun toString(): String =
        "DataMap{id=$id, keyType=$keyType, valueType=$valueType, defaultString='$defaultString', defaultInt=$defaultInt, dataStore=$dataStore}"

    companion object {
        private val definitions = HashMap<Int, DataMap>()

        @JvmStatic
        fun get(id: Int): DataMap = definitions.getOrPut(id) {
            parse(id, Cache.getIndexes()[17]!!.getFileData(id ushr 8, id and 0xFF))
        }

        @JvmStatic
        fun parse(id: Int, data: ByteArray?): DataMap {
            return if (data == null) DataMap(id) else decode(id, ByteBuffer.wrap(data))
        }

        internal fun decode(id: Int, buffer: ByteBuffer): DataMap {
            val definition = DataMap(id)
            while (true) {
                when (val opcode = buffer.get().toInt() and 0xFF) {
                    0 -> return definition
                    1 -> definition.keyType = StringUtils.getFromByte(buffer.get())
                    2 -> definition.valueType = StringUtils.getFromByte(buffer.get())
                    3 -> definition.defaultString = ByteBufferUtils.getString(buffer)
                    4 -> definition.defaultInt = buffer.int
                    5, 6 -> {
                        definition.dataStore.clear()
                        repeat(buffer.short.toInt() and 0xFFFF) {
                            val key = buffer.int
                            definition.dataStore[key] = if (opcode == 5) ByteBufferUtils.getString(buffer) else buffer.int
                        }
                    }
                    else -> error("Unknown DataMap opcode $opcode at ${buffer.position() - 1}")
                }
            }
        }
    }
}
