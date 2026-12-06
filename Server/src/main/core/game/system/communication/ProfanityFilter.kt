package core.game.system.communication

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec


/**
 * Masks prohibited words and website references in free-form player text.
 *
 * - https://runescape.fandom.com/wiki/Chat#Profanity_filter
 * - https://youtu.be/YZbEH0DlcLQ?si=_itkY_tmZSEOwaNA&t=79 (08.07.2009)
 * - 594:156
 */
object ProfanityFilter {
    private const val TOP_LEVEL_DOMAINS = "com|net|org|edu|gov|mil|int|biz|info|name|mobi|tv|uk|us|au|at|be|br|ca|ch|cn|de|dk|eu|fi|fr|ie|in|it|mx|nl|no|nz|pt|se|es|ru|jp|co|me|io|pl|ac|cc|ws"

    private val website = Regex(
        """\b(?:https?://|ftp://|www\.)[^\s<>"']*""",
        RegexOption.IGNORE_CASE,
    )
    private val ipAddress = Regex("""(?<![\d.])\d{1,3}(?:\.\d{1,3}){3}(?!\d|\.\d)""")
    private val domain = Regex(
        """(?<![\p{L}\p{N}_-])(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\.)+(?:$TOP_LEVEL_DOMAINS)(?![\p{L}\p{N}_-])(?:/[^\s<>"']*)?""",
        RegexOption.IGNORE_CASE,
    )
    private val separatedDomain = Regex(
        """(?<=[.,])[ \t]*(?:$TOP_LEVEL_DOMAINS)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val words = Regex(
        """\b(?:motherfuck(?:er(?:s)?|ing)?|fuck(?:s|ed|ing|ers?)?|shit(?:s|ty|ting|head(?:s)?)?|bullshit|bitch(?:es|ing|ed)?|cunts?|assholes?|ass(?:es)?|bastards?|dicks?|dickheads?|cocks?|piss(?:es|ed|ing)?|whores?|sluts?|wank(?:s|ed|ing|ers?)?|bollocks|nigg(?:er|a)s?|faggots?|fags?|kikes?|chinks?|spics?|retard(?:s|ed)?|trann(?:y|ies)|passwords?|pw|pwn(?:s|ed|ing)?|http|https|ftp|www|com|net|org|yahoo|bing|altavista|lycos|ask[ \t]+jeeves|webcrawler|alltheweb|dogpile)\b""",
        RegexOption.IGNORE_CASE,
    )

    private val random = SecureRandom()

    @JvmStatic
    fun filter(text: String): String {
        var filtered = website.replace(text) { match -> maskWebsite(match.value) }
        filtered = ipAddress.replace(filtered) { mask(it.value) }
        filtered = domain.replace(filtered) { maskWebsite(it.value) }
        filtered = separatedDomain.replace(filtered) { mask(it.value) }
        return words.replace(filtered) { mask(it.value) }
    }

    private fun mask(text: String): String = text.map { if (it.isWhitespace()) it else '*' }.joinToString("")

    private fun maskWebsite(text: String): String {
        val address = text.trimEnd('.', ',', '!', '?', ';', ')', ']', '}')
        return mask(address) + text.substring(address.length)
    }

    /**
     * Creates a session-local password verifier without retaining the password itself.
     */
    @JvmStatic
    fun passwordGuard(password: String): PasswordGuard? =
        if (password.isEmpty()) null else PasswordGuard(password)

    class PasswordGuard internal constructor(password: String) {
        private val length = password.length
        private val key = SecretKeySpec(ByteArray(32).also { random.nextBytes(it) }, "HmacSHA256")
        private val fingerprint = createMac().doFinal(password.toByteArray(Charsets.UTF_8))

        private fun createMac(): Mac = Mac.getInstance("HmacSHA256").apply { init(key) }

        /**
         * Checks the exact spelling anywhere in the message before it is sent or logged.
         */
        fun matches(text: String): Boolean {
            if (text.length < length) return false
            val mac = createMac()
            for (start in 0..text.length - length) {
                val candidate = text.substring(start, start + length).toByteArray(Charsets.UTF_8)
                if (MessageDigest.isEqual(fingerprint, mac.doFinal(candidate))) return true
            }
            return false
        }
    }
}
