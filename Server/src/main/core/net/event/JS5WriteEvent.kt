package core.net.event

import core.cache.Cache
import core.net.IoSession
import core.net.IoWriteEvent

/**
 * Handles JS-5 writing events.
 *
 * @author Emperor
 */
class JS5WriteEvent(session: IoSession, context: Any) : IoWriteEvent(session, context) {
    override fun write(session: IoSession, context: Any) {
        val request = context as IntArray
        Cache.getArchiveData(request[0], request[1], request[2] == 1, session.js5Encryption)?.let(session::queue)
    }
}
