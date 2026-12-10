package core.net.registry;

import core.ServerConstants;
import core.auth.UserAccountInfo;
import core.cache.crypto.XTEACryption;
import core.cache.misc.buffer.ByteBufferUtils;
import core.game.world.GameWorld;
import core.net.IoSession;
import core.net.packet.in.Login;
import core.tools.StringUtils;

import java.nio.ByteBuffer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Handles account registration using the revision 578 protocol.
 * @author Vexia
 */
public class AccountRegister {
    private static final Pattern PATTERN = Pattern.compile("[a-z0-9_]{1,12}");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("[a-zA-Z0-9]{5,20}");
    private static final String INVALID_EMAIL_CHARS = "()[]<\">,:;\\";
    private static final int MAX_SUGGESTIONS = 5;
    private static final long BASE37_LIMIT = 6582952005840035281L;

    public static void read(IoSession session, int opcode, ByteBuffer buffer) {
        RegistryResponse result;
        try {
            switch (opcode) {
                case 20:
                    result = validateDetails(buffer.get() & 0xFF, buffer.get() & 0xFF,
                            buffer.getShort() & 0xFFFF, buffer.getShort() & 0xFFFF);
                    break;
                case 21:
                    session.queue(checkName(buffer.getLong()));
                    return;
                case 22:
                    result = createAccount(buffer);
                    break;
                default:
                    result = RegistryResponse.CANNOT_CREATE;
                    break;
            }
        } catch (RuntimeException e) {
            // Never log decrypted credentials or email addresses.
            result = RegistryResponse.CANNOT_CREATE;
        }
        session.queue(response(result));
    }

    private static ByteBuffer checkName(long encodedName) {
        String username = decodeName(encodedName);
        if (invalidUsername(username)) return response(RegistryResponse.INVALID_USERNAME);
        UserAccountInfo info = UserAccountInfo.createDefault();
        info.setUsername(username);
        if (GameWorld.getAuthenticator().canCreateAccountWith(info))
            return response(RegistryResponse.SUCCESS);

        List<Long> suggestions = new ArrayList<>(MAX_SUGGESTIONS);
        for (int i = 1; i <= 100 && suggestions.size() < MAX_SUGGESTIONS; i++) {
            String suffix = Integer.toString(i);
            String candidate = username.substring(0, Math.min(username.length(), 12 - suffix.length())) + suffix;
            if (candidate.equals(username)) continue;
            long encodedCandidate = StringUtils.stringToLong(candidate);
            if (suggestions.contains(encodedCandidate)) continue;
            info.setUsername(candidate);
            if (GameWorld.getAuthenticator().canCreateAccountWith(info))
                suggestions.add(encodedCandidate);
        }
        ByteBuffer reply = ByteBuffer.allocate(2 + suggestions.size() * Long.BYTES);
        reply.put((byte) RegistryResponse.NAME_SUGGESTIONS.getId());
        reply.put((byte) suggestions.size());
        for (long suggestion : suggestions) reply.putLong(suggestion);
        reply.flip();
        return reply;
    }

    private static ByteBuffer response(RegistryResponse result) {
        return ByteBuffer.wrap(new byte[]{(byte) result.getId()});
    }

    private static RegistryResponse validateDetails(int day, int month, int year, int country) {
        if (year < 1 || year > 9999 || month > 11) return RegistryResponse.INVALID_BIRTH;
        LocalDate birth;
        try {
            birth = LocalDate.of(year, month + 1, day);
        } catch (DateTimeException e) {
            return RegistryResponse.INVALID_BIRTH;
        }
        LocalDate today = LocalDate.now();
        if (birth.isAfter(today)) return RegistryResponse.FUTURE_BIRTH;
        if (year == today.getYear()) return RegistryResponse.BIRTH_THIS_YEAR;
        if (year == today.getYear() - 1) return RegistryResponse.BIRTH_LAST_YEAR;
        if (country < 3 || country > 243) return RegistryResponse.INVALID_COUNTRY;
        return RegistryResponse.SUCCESS;
    }

    private static RegistryResponse validatePassword(String username, String password) {
        if (password.length() < 5 || password.length() > 20)
            return RegistryResponse.INVALID_PASS_LENGTH;
        if (!PASSWORD_PATTERN.matcher(password).matches()) return RegistryResponse.INVALID_PASS;
        if (password.equalsIgnoreCase(username)) return RegistryResponse.PASS_SIMILAR_TO_USER;
        return RegistryResponse.SUCCESS;
    }

    private static boolean invalidEmail(String email) {
        if (email.isEmpty()) return false;
        if (email.length() < 5 || email.length() > 320) return true;
        for (int i = 0; i < email.length(); i++) {
            if (INVALID_EMAIL_CHARS.indexOf(email.charAt(i)) >= 0) return true;
        }
        return false;
    }

    private static RegistryResponse createAccount(ByteBuffer buffer) {
        int length = buffer.getShort() & 0xFFFF;
        if (length != buffer.remaining()) return RegistryResponse.CANNOT_CREATE;
        if ((buffer.getShort() & 0xFFFF) != ServerConstants.REVISION)
            return RegistryResponse.CLIENT_OUT_OF_DATE;

        ByteBuffer rsa = Login.decryptRegistrationRSA(buffer);
        if ((rsa.get() & 0xFF) != 10) return RegistryResponse.CANNOT_CREATE;
        rsa.getShort(); // Newsletter opt-in flags
        String username = decodeName(rsa.getLong());
        int[] key = new int[4];
        key[0] = rsa.getInt();
        String password = ByteBufferUtils.getString(rsa);
        key[1] = rsa.getInt();
        rsa.getShort(); // Affiliate
        int day = rsa.get() & 0xFF;
        int month = rsa.get() & 0xFF;
        key[2] = rsa.getInt();
        int year = rsa.getShort() & 0xFFFF;
        int country = rsa.getShort() & 0xFFFF;
        key[3] = rsa.getInt();
        if (rsa.hasRemaining()) return RegistryResponse.CANNOT_CREATE;

        if (!buffer.hasRemaining() || buffer.remaining() % 8 != 0)
            return RegistryResponse.CANNOT_CREATE;
        ByteBuffer extra = buffer.slice();
        XTEACryption.decrypt(key, extra);
        String email = ByteBufferUtils.getString(extra);
        if (extra.remaining() < 1 || extra.remaining() > 8)
            return RegistryResponse.CANNOT_CREATE;

        if (invalidUsername(username)) return RegistryResponse.INVALID_USERNAME;
        RegistryResponse details = validateDetails(day, month, year, country);
        if (details != RegistryResponse.SUCCESS) return details;
        RegistryResponse passwordResult = validatePassword(username, password);
        if (passwordResult != RegistryResponse.SUCCESS) return passwordResult;
        if (invalidEmail(email)) return RegistryResponse.INVALID_EMAIL;

        UserAccountInfo info = UserAccountInfo.createDefault();
        info.setUsername(username);
        info.setPassword(password);
        synchronized (AccountRegister.class) {
            if (!GameWorld.getAuthenticator().canCreateAccountWith(info))
                return RegistryResponse.NOT_AVAILBLE_USER;
            return GameWorld.getAuthenticator().createAccountWith(info)
                    ? RegistryResponse.SUCCESS : RegistryResponse.CANNOT_CREATE;
        }
    }

    private static String decodeName(long value) {
        return value > 0 && value < BASE37_LIMIT && value % 37 != 0 ? StringUtils.longToString(value) : null;
    }

    public static boolean invalidUsername(String username) {
        return username == null || !PATTERN.matcher(username).matches();
    }
}
