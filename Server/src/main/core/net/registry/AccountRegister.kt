package core.net.registry

import core.ServerConstants
import core.auth.UserAccountInfo
import core.cache.crypto.XTEACryption
import core.cache.misc.buffer.ByteBufferUtils
import core.game.world.GameWorld
import core.net.IoSession
import core.net.packet.`in`.Login
import core.tools.StringUtils

import java.nio.ByteBuffer
import java.time.DateTimeException
import java.time.LocalDate
import java.util.regex.Pattern

/**
 * Handles account registration using the revision 578 protocol.
 * @author Vexia
 */
object AccountRegister {
    private val PATTERN = Pattern.compile("[a-z0-9_]{1,12}")
    private val PASSWORD_PATTERN = Pattern.compile("[a-zA-Z0-9]{5,20}")
    private const val INVALID_EMAIL_CHARS = "()[]<\">,:;\\"
    private const val MAX_SUGGESTIONS = 5
    private const val BASE37_LIMIT = 6582952005840035281L

    @JvmStatic
    fun read(session: IoSession, opcode: Int, buffer: ByteBuffer) {
        val result = try {
            when (opcode) {
                20 -> validateDetails(buffer.get().toInt() and 0xFF, buffer.get().toInt() and 0xFF,
                    buffer.short.toInt() and 0xFFFF, buffer.short.toInt() and 0xFFFF)
                21 -> return session.queue(checkName(buffer.long))
                22 -> createAccount(buffer)
                else -> RegistryResponse.CANNOT_CREATE
            }
        } catch (e: RuntimeException) {
            RegistryResponse.CANNOT_CREATE
        }
        session.queue(response(result))
    }

    private fun checkName(encodedName: Long): ByteBuffer {
        val username = decodeName(encodedName)
        if (username == null || invalidUsername(username)) return response(RegistryResponse.INVALID_USERNAME)
        val info = UserAccountInfo.createDefault()
        info.username = username
        if (GameWorld.authenticator.canCreateAccountWith(info)) return response(RegistryResponse.SUCCESS)

        val suggestions = ArrayList<Long>(MAX_SUGGESTIONS)
        for (i in 1..100) {
            if (suggestions.size == MAX_SUGGESTIONS) break
            val suffix = i.toString()
            val candidate = username.take(12 - suffix.length) + suffix
            if (candidate == username) continue
            val encodedCandidate = StringUtils.stringToLong(candidate)
            if (encodedCandidate in suggestions) continue
            info.username = candidate
            if (GameWorld.authenticator.canCreateAccountWith(info)) suggestions.add(encodedCandidate)
        }
        val reply = ByteBuffer.allocate(2 + suggestions.size * Long.SIZE_BYTES)
        reply.put(RegistryResponse.NAME_SUGGESTIONS.id.toByte())
        reply.put(suggestions.size.toByte())
        for (suggestion in suggestions) reply.putLong(suggestion)
        return reply.flip()
    }

    private fun response(result: RegistryResponse): ByteBuffer = ByteBuffer.wrap(byteArrayOf(result.id.toByte()))

    private fun validateDetails(day: Int, month: Int, year: Int, country: Int): RegistryResponse {
        if (year !in 1..9999 || month > 11) return RegistryResponse.INVALID_BIRTH
        val birth = try {
            LocalDate.of(year, month + 1, day)
        } catch (e: DateTimeException) {
            return RegistryResponse.INVALID_BIRTH
        }
        val today = LocalDate.now()
        return when {
            birth.isAfter(today) -> RegistryResponse.FUTURE_BIRTH
            year == today.year -> RegistryResponse.BIRTH_THIS_YEAR
            year == today.year - 1 -> RegistryResponse.BIRTH_LAST_YEAR
            country !in 3..243 -> RegistryResponse.INVALID_COUNTRY
            else -> RegistryResponse.SUCCESS
        }
    }

    private fun validatePassword(username: String, password: String): RegistryResponse = when {
        password.length !in 5..20 -> RegistryResponse.INVALID_PASS_LENGTH
        !PASSWORD_PATTERN.matcher(password).matches() -> RegistryResponse.INVALID_PASS
        password.equals(username, ignoreCase = true) -> RegistryResponse.PASS_SIMILAR_TO_USER
        else -> RegistryResponse.SUCCESS
    }

    private fun invalidEmail(email: String): Boolean =
        email.isNotEmpty() && (email.length !in 5..320 || email.any { it in INVALID_EMAIL_CHARS })

    private fun createAccount(buffer: ByteBuffer): RegistryResponse {
        val length = buffer.short.toInt() and 0xFFFF
        if (length != buffer.remaining()) return RegistryResponse.CANNOT_CREATE
        if ((buffer.short.toInt() and 0xFFFF) != ServerConstants.REVISION) return RegistryResponse.CLIENT_OUT_OF_DATE
        val rsa = Login.decryptRegistrationRSA(buffer)
        if ((rsa.get().toInt() and 0xFF) != 10) return RegistryResponse.CANNOT_CREATE
        rsa.short // Newsletter opt-in flags
        val username = decodeName(rsa.long)
        val key = IntArray(4)
        key[0] = rsa.int
        val password = ByteBufferUtils.getString(rsa)
        key[1] = rsa.int
        rsa.short // Affiliate
        val day = rsa.get().toInt() and 0xFF
        val month = rsa.get().toInt() and 0xFF
        key[2] = rsa.int
        val year = rsa.short.toInt() and 0xFFFF
        val country = rsa.short.toInt() and 0xFFFF
        key[3] = rsa.int
        if (rsa.hasRemaining() || !buffer.hasRemaining() || buffer.remaining() % 8 != 0)
            return RegistryResponse.CANNOT_CREATE

        val extra = buffer.slice()
        XTEACryption.decrypt(key, extra)
        val email = ByteBufferUtils.getString(extra)
        if (extra.remaining() !in 1..8) return RegistryResponse.CANNOT_CREATE
        if (username == null || invalidUsername(username)) return RegistryResponse.INVALID_USERNAME
        val details = validateDetails(day, month, year, country)
        if (details != RegistryResponse.SUCCESS) return details
        val passwordResult = validatePassword(username, password)
        if (passwordResult != RegistryResponse.SUCCESS) return passwordResult
        if (invalidEmail(email)) return RegistryResponse.INVALID_EMAIL

        val info = UserAccountInfo.createDefault()
        info.username = username
        info.password = password
        synchronized(AccountRegister::class.java) {
            if (!GameWorld.authenticator.canCreateAccountWith(info)) return RegistryResponse.NOT_AVAILBLE_USER
            return if (GameWorld.authenticator.createAccountWith(info)) RegistryResponse.SUCCESS else RegistryResponse.CANNOT_CREATE
        }
    }

    private fun decodeName(value: Long): String? =
        if (value in 1 until BASE37_LIMIT && value % 37 != 0L) StringUtils.longToString(value) else null

    @JvmStatic
    fun invalidUsername(username: String?): Boolean = username == null || !PATTERN.matcher(username).matches()
}
