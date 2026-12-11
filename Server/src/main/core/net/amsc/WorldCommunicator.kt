package core.net.amsc

import core.game.node.entity.player.info.login.LoginParser
import core.game.world.GameWorld
import core.net.EventProducer
import core.net.IoSession
import core.net.NioReactor
import core.net.producer.MSHSEventProducer
import java.util.concurrent.ConcurrentHashMap

/**
 * Handles world communication.
 *
 * @author Emperor
 */
object WorldCommunicator {
    private val HANDSHAKE_PRODUCER: EventProducer = MSHSEventProducer()
    private val WORLDS = arrayOfNulls<WorldStatistics>(10)
    private val loginAttempts = ConcurrentHashMap<String, LoginParser>()
    private var state = ManagementServerState.CONNECTING
    private var session: IoSession? = null
    private var reactor: NioReactor? = null

    @JvmStatic
    fun register(session: IoSession) {
        this.session = session
        session.producer = HANDSHAKE_PRODUCER
        session.write(true)
        val id = GameWorld.settings!!.worldId
        val world = WorldStatistics(id)
        WORLDS[id - 1] = world
        session.setObject(world)
    }

    @JvmStatic
    fun connect() {
        try {
            setState(ManagementServerState.CONNECTING)
            reactor = NioReactor.connect(GameWorld.settings!!.msAddress, 5555)
            reactor!!.start()
        } catch (e: Throwable) {
            e.printStackTrace()
            terminate()
        }
    }

    @JvmStatic
    fun terminate() {
        setState(ManagementServerState.NOT_AVAILABLE)
        reactor?.terminate()
        reactor = null
    }

    @JvmStatic fun finishLoginAttempt(username: String): LoginParser? = loginAttempts.remove(username)

    @JvmStatic fun getLocalWorld(): WorldStatistics? = getWorld(GameWorld.settings!!.worldId)

    @JvmStatic
    fun getWorld(playerName: String): Int {
        for (i in WORLDS.indices) {
            if (playerName in WORLDS[i]!!.players) return i
        }
        return -1
    }

    @JvmStatic fun getWorld(id: Int): WorldStatistics? = WORLDS[id - 1]

    @JvmStatic fun getSession(): IoSession? = session

    @JvmStatic fun isEnabled(): Boolean = state == ManagementServerState.AVAILABLE

    @JvmStatic fun getLoginAttempts(): MutableMap<String, LoginParser> = loginAttempts

    @JvmStatic fun getState(): ManagementServerState = state

    @JvmStatic
    fun setState(state: ManagementServerState) {
        if (this.state != state) {
            this.state = state
            state.set()
        }
    }

    @JvmStatic fun getReactor(): NioReactor? = reactor

    @JvmStatic
    fun setReactor(reactor: NioReactor?) {
        this.reactor = reactor
    }
}
