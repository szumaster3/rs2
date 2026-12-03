import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Read-only configuration for the standalone client. */
public final class ClientConfig {

    private static final String STRING = "\"(?:[^\"\\\\\\x00-\\x1F]|\\\\(?:[\"\\\\/bfnrt]|u[0-9a-fA-F]{4}))*\"";
    private static final Pattern ENTRY = Pattern.compile("\\s*(" + STRING + ")\\s*:\\s*(" + STRING + "|-?(?:0|[1-9][0-9]*)|true|false)\\s*");

    public final String ipManagement;
    public final String ipAddress;
    public final int world;
    /** Base game server port; the selected world ID is added to it. */
    public final int serverPort;
    public final int worldListPort;
    public final int js5Port;
    public final boolean mouseWheelZoom;
    public final boolean tween;
    public final boolean fps;

    private ClientConfig(Map<String, String> values) {
        ipManagement = hostname(values, "ip_management");
        ipAddress = hostname(values, "ip_address");
        world = number(values, "world", 1, 32767);
        serverPort = number(values, "server_port", 1, 65535);
        gamePort(world);
        worldListPort = number(values, "wl_port", 1, 65535);
        js5Port = number(values, "js5_port", 1, 65535);
        String zoom = values.get("mouseWheelZoom");
        if (!"true".equals(zoom) && !"false".equals(zoom)) {
            throw new IllegalArgumentException("mouseWheelZoom must be true or false");
        }
        mouseWheelZoom = Boolean.parseBoolean(zoom);
        tween = booleanOption(values, "tween", true);
        fps = booleanOption(values, "fps", true);
    }

    /** Resolve the TCP port for the selected game world. */
    public int gamePort(int worldId) {
        if (worldId < 1 || worldId > 32767) {
            throw new IllegalArgumentException("world must be an integer between 1 and 32767");
        }
        if (serverPort > 65535 - worldId) {
            throw new IllegalArgumentException("server_port + world must not exceed 65535");
        }
        return serverPort + worldId;
    }

    public static ClientConfig load() throws IOException {
        Path location;
        try {
            location = Paths.get(ClientConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException | RuntimeException ex) {
            throw new IOException("Cannot locate the client", ex);
        }

        Path file = (Files.isDirectory(location) ? Paths.get("") : location.getParent())
                .resolve("config.json").toAbsolutePath().normalize();
        try {
            String json = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (json.startsWith("\uFEFF")) {
                json = json.substring(1);
            }
            return new ClientConfig(parse(json.trim()));
        } catch (IOException | IllegalArgumentException ex) {
            throw new IOException("Cannot read " + file + ": " + ex.getMessage(), ex);
        }
    }

    private static Map<String, String> parse(String json) {
        if (!json.startsWith("{") || !json.endsWith("}")) {
            throw new IllegalArgumentException("Expected a JSON object");
        }
        Map<String, String> values = new HashMap<>();
        String body = json.substring(1, json.length() - 1).trim();
        Matcher matcher = ENTRY.matcher(body);
        int offset = 0;
        while (offset < body.length()) {
            matcher.region(offset, body.length());
            if (!matcher.lookingAt()) {
                throw new IllegalArgumentException("Invalid JSON at offset " + (offset + 1));
            }
            String key = decodeString(matcher.group(1));
            if (values.put(key, matcher.group(2)) != null) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }
            offset = matcher.end();
            if (offset == body.length()) {
                break;
            }
            if (body.charAt(offset++) != ',' || offset == body.length()) {
                throw new IllegalArgumentException("Expected another JSON property");
            }
        }
        return values;
    }

    private static boolean booleanOption(Map<String, String> values, String key, boolean defaultValue) {
        String value = values.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!"true".equals(value) && !"false".equals(value)) {
            throw new IllegalArgumentException(key + " must be true or false");
        }
        return Boolean.parseBoolean(value);
    }

    private static String hostname(Map<String, String> values, String key) {
        String value = values.get(key);
        if (value == null || !value.startsWith("\"")) {
            throw new IllegalArgumentException(key + " must be a hostname string");
        }
        String host = decodeString(value);
        if (host.isEmpty() || host.chars().anyMatch(c -> Character.isWhitespace(c) || Character.isISOControl(c))) {
            throw new IllegalArgumentException(key + " must be a non-empty hostname");
        }
        return host;
    }

    private static int number(Map<String, String> values, String key, int min, int max) {
        try {
            int value = Integer.parseInt(values.get(key));
            if (value >= min && value <= max) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Report the field and the valid range below.
        }
        throw new IllegalArgumentException(key + " must be an integer between " + min + " and " + max);
    }

    private static String decodeString(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 1; i < value.length() - 1; i++) {
            char c = value.charAt(i);
            if (c == '\\') {
                c = value.charAt(++i);
                switch (c) {
                    case 'b': c = '\b'; break;
                    case 'f': c = '\f'; break;
                    case 'n': c = '\n'; break;
                    case 'r': c = '\r'; break;
                    case 't': c = '\t'; break;
                    case 'u':
                        c = (char) Integer.parseInt(value.substring(i + 1, i + 5), 16);
                        i += 4;
                        break;
                    default: break;
                }
            }
            result.append(c);
        }
        return result.toString();
    }
}
