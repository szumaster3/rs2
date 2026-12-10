package core.cache.def.impl

import core.api.log
import core.cache.Cache
import core.cache.CacheFileManager
import core.tools.Log
import java.nio.ByteBuffer

/**
 * The integer and string local and argument counts stored in a client script footer.
 */
internal data class ClientScriptSignature(
    val intLocals: Int,
    val stringLocals: Int,
    val intArgs: Int,
    val stringArgs: Int,
) {
    fun fits(ints: Int, strings: Int): Boolean = ints <= intLocals && strings <= stringLocals

    fun matches(ints: Int, strings: Int): Boolean = ints == intArgs && strings == stringArgs

    companion object {
        private var archive: CacheFileManager? = null
        private val signatures = HashMap<Int, ClientScriptSignature>()
        private val reported = HashSet<Int>()

        /**
         * Reads and caches the signature from the active client script archive.
         */
        @Synchronized
        fun get(id: Int): ClientScriptSignature? {
            val manager = Cache.getIndexes().getOrNull(12) ?: return null
            if (archive !== manager) {
                archive = manager
                signatures.clear()
                reported.clear()
            }
            signatures[id]?.let { return it }
            if (!manager.validFile(id, 0)) return null
            val data = synchronized(manager) { manager.getFileData(id, 0) } ?: return null
            return decode(data)?.also { signatures[id] = it }
        }

        /**
         * Reports a declared argument count mismatch once per script in the active archive.
         */
        @Synchronized
        fun reportMismatch(id: Int, ints: Int, strings: Int, signature: ClientScriptSignature) {
            if (reported.add(id)) {
                log(this::class.java, Log.ERR, "CS2 $id expects ${signature.intArgs} integer and ${signature.stringArgs} string arguments; received $ints and $strings")
            }
        }

        /**
         * Decodes the fixed footer preceding the switch tables.
         */
        internal fun decode(data: ByteArray): ClientScriptSignature? {
            if (data.size < 16) return null
            val buffer = ByteBuffer.wrap(data)
            val switchLength = buffer.getShort(data.size - 2).toInt() and 0xFFFF
            val footer = data.size - switchLength - 14
            if (switchLength < 1 || footer < 1) return null
            buffer.position(footer)
            if (buffer.int < 0) return null
            val intLocals = buffer.short.toInt() and 0xFFFF
            val stringLocals = buffer.short.toInt() and 0xFFFF
            val intArgs = buffer.short.toInt() and 0xFFFF
            val stringArgs = buffer.short.toInt() and 0xFFFF
            if (intArgs > intLocals || stringArgs > stringLocals) return null
            return ClientScriptSignature(intLocals, stringLocals, intArgs, stringArgs)
        }
    }
}
