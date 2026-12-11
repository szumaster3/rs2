package core.net

import java.nio.channels.Selector
import java.nio.channels.ServerSocketChannel
import java.nio.channels.SocketChannel

/**
 * Represents a server socket and its selector.
 *
 * @author Emperor
 */
class ServerSocketConnection private constructor(
    val selector: Selector,
    val channel: ServerSocketChannel?,
    val socket: SocketChannel?
) {
    constructor(selector: Selector, channel: ServerSocketChannel) : this(selector, channel, null)

    constructor(selector: Selector, channel: SocketChannel) : this(selector, null, channel)

    val isClient: Boolean get() = socket != null
}
